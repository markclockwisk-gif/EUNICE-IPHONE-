package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AuthorizedIphoneLocationStore
import com.example.data.local.OwnerPrivacyProfileStore
import com.example.data.model.DeviceConnectionStatus
import com.example.data.model.MapStyleMode
import com.example.data.model.OwnerPrivacyProfile
import com.example.data.model.ProfileAccessRole
import com.example.data.model.VerifiedLocation
import com.example.data.repository.DefaultDeviceLocatorRepository
import com.example.data.repository.DeviceLocatorRepository
import com.example.ui.state.AppDestination
import com.example.ui.state.DeviceTrackerUiState
import com.example.ui.state.MapNavigationCommand
import com.example.util.LocationShareParser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DeviceTrackerViewModel(
    private val repository: DeviceLocatorRepository = DefaultDeviceLocatorRepository(),
    private val authorizedIphoneStore: AuthorizedIphoneLocationStore? = null,
    private val ownerPrivacyProfileStore: OwnerPrivacyProfileStore? = null
) : ViewModel() {

    companion object {
        const val MIN_ZOOM = 5.0
        const val MAX_ZOOM = 19.0
        const val SEARCH_AREA_ZOOM = 14.5
        const val DEVICE_FOCUS_ZOOM = 15.5
        const val PHILIPPINES_OVERVIEW_LAT = 12.8797
        const val PHILIPPINES_OVERVIEW_LON = 121.7740
        const val PHILIPPINES_OVERVIEW_ZOOM = 5.8
        const val MIN_OWNER_PASSCODE_LENGTH = 4
    }

    private val _uiState = MutableStateFlow(DeviceTrackerUiState())
    val uiState: StateFlow<DeviceTrackerUiState> = _uiState.asStateFlow()

    private var commandCounter = 1L

    init {
        val savedIphone = authorizedIphoneStore?.loadSavedLocation()
        val savedProfile = ownerPrivacyProfileStore?.loadProfile() ?: OwnerPrivacyProfile()
        val passcodeConfigured = ownerPrivacyProfileStore?.hasOwnerPasscode() == true

        _uiState.update { state ->
            state.copy(
                ownerProfile = savedProfile,
                hasOwnerPasscode = passcodeConfigured,
                profileAccessRole = ProfileAccessRole.AUTHORIZED_VIEWER,
                telemetry = if (savedIphone != null) {
                    state.telemetry.copy(
                        verifiedLocation = savedIphone,
                        lastLocationUpdateText = savedIphone.updatedAtFormatted,
                        connectionStatus = DeviceConnectionStatus.VERIFIED_OFFLINE,
                        statusExplanation = "Showing last verified authorized iPhone location (${savedIphone.updatedAtFormatted}). Live telemetry requires Apple Find My."
                    )
                } else {
                    state.telemetry
                }
            )
        }
        resolveSearchArea()
    }

    private fun resolveSearchArea() {
        viewModelScope.launch {
            _uiState.update { it.copy(isResolvingSearchArea = true) }
            val resolved = repository.resolveInitialSearchArea()
            _uiState.update { state ->
                val iphoneLoc = state.telemetry.verifiedLocation
                val targetLat = iphoneLoc?.latitude ?: resolved.latitude
                val targetLon = iphoneLoc?.longitude ?: resolved.longitude
                val targetZoom = if (iphoneLoc != null) DEVICE_FOCUS_ZOOM else SEARCH_AREA_ZOOM

                state.copy(
                    searchArea = resolved,
                    isResolvingSearchArea = false,
                    currentZoom = targetZoom,
                    mapCommand = MapNavigationCommand.CenterAt(
                        latitude = targetLat,
                        longitude = targetLon,
                        zoomLevel = targetZoom,
                        commandId = nextCommandId()
                    )
                )
            }
        }
    }

    fun refreshLocation() {
        if (_uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isRefreshing = true,
                    telemetry = state.telemetry.copy(
                        connectionStatus = DeviceConnectionStatus.CHECKING,
                        statusExplanation = "Checking official Apple Find My portal for iPhone 11 Pro Max…"
                    )
                )
            }

            val result = repository.refreshAuthorizedLocation(_uiState.value.searchArea)

            _uiState.update { state ->
                val updatedArea = result.refreshedSearchArea ?: state.searchArea
                val iphoneLoc = state.telemetry.verifiedLocation
                val statusMessage = if (iphoneLoc != null) {
                    "Last verified authorized iPhone location retained (${iphoneLoc.updatedAtFormatted}). ${result.statusMessage}"
                } else {
                    result.statusMessage
                }

                val targetLat = iphoneLoc?.latitude ?: updatedArea.latitude
                val targetLon = iphoneLoc?.longitude ?: updatedArea.longitude
                val targetZoom = if (iphoneLoc != null) DEVICE_FOCUS_ZOOM else SEARCH_AREA_ZOOM

                state.copy(
                    isRefreshing = false,
                    searchArea = updatedArea,
                    mapCommand = MapNavigationCommand.CenterAt(
                        latitude = targetLat,
                        longitude = targetLon,
                        zoomLevel = targetZoom,
                        commandId = nextCommandId()
                    ),
                    telemetry = state.telemetry.copy(
                        connectionStatus = if (iphoneLoc != null) {
                            DeviceConnectionStatus.VERIFIED_OFFLINE
                        } else {
                            DeviceConnectionStatus.UNAVAILABLE
                        },
                        verifiedBatteryPercent = null,
                        verifiedStorageCapacity = null,
                        lastRefreshCheckText = result.checkedAtText,
                        icloudPortalReachable = result.icloudReachable,
                        statusExplanation = statusMessage
                    )
                )
            }
        }
    }

    fun openImportIphoneDialog() {
        _uiState.update { it.copy(showImportIphoneDialog = true, importIphoneError = null) }
    }

    fun dismissImportIphoneDialog() {
        _uiState.update { it.copy(showImportIphoneDialog = false, importIphoneError = null) }
    }

    fun saveAuthorizedIphoneLocation(
        rawCoordinatesOrLink: String,
        labelInput: String,
        accuracyInput: String
    ) {
        val parsed = LocationShareParser.parse(rawCoordinatesOrLink)
        if (parsed == null) {
            _uiState.update {
                it.copy(
                    importIphoneError = "Enter valid coordinates (e.g., 6.6915, 124.6780) or paste an Apple Maps / Google Maps share link."
                )
            }
            return
        }

        val nowMillis = System.currentTimeMillis()
        val formattedTime = SimpleDateFormat("MMM dd, yyyy • hh:mm:ss a", Locale.getDefault())
            .format(Date(nowMillis))
        val parsedAccuracy = accuracyInput.trim().toFloatOrNull()?.takeIf { it > 0f }
        val resolvedLabel = labelInput.trim().ifEmpty { "Authorized Find My / Maps Share" }

        val authorizedLocation = VerifiedLocation(
            latitude = parsed.latitude,
            longitude = parsed.longitude,
            accuracyMeters = parsedAccuracy,
            addressLabel = resolvedLabel,
            updatedAtFormatted = formattedTime,
            updatedAtMillis = nowMillis,
            isLive = false
        )

        authorizedIphoneStore?.saveAuthorizedLocation(authorizedLocation)

        _uiState.update { state ->
            state.copy(
                showImportIphoneDialog = false,
                importIphoneError = null,
                currentZoom = DEVICE_FOCUS_ZOOM,
                mapCommand = MapNavigationCommand.CenterAt(
                    latitude = authorizedLocation.latitude,
                    longitude = authorizedLocation.longitude,
                    zoomLevel = DEVICE_FOCUS_ZOOM,
                    commandId = nextCommandId()
                ),
                telemetry = state.telemetry.copy(
                    verifiedLocation = authorizedLocation,
                    lastLocationUpdateText = formattedTime,
                    connectionStatus = DeviceConnectionStatus.VERIFIED_OFFLINE,
                    statusExplanation = "Last verified authorized iPhone location updated at $formattedTime."
                )
            )
        }
    }

    fun clearAuthorizedIphoneLocation() {
        authorizedIphoneStore?.clearAuthorizedLocation()
        _uiState.update { state ->
            state.copy(
                currentZoom = SEARCH_AREA_ZOOM,
                telemetry = state.telemetry.copy(
                    verifiedLocation = null,
                    lastLocationUpdateText = null,
                    connectionStatus = DeviceConnectionStatus.UNAVAILABLE,
                    statusExplanation = "Cleared saved iPhone location. No live or stored iPhone coordinates active."
                ),
                mapCommand = MapNavigationCommand.CenterAt(
                    latitude = state.searchArea.latitude,
                    longitude = state.searchArea.longitude,
                    zoomLevel = SEARCH_AREA_ZOOM,
                    commandId = nextCommandId()
                )
            )
        }
    }

    fun openOwnerAuthDialog() {
        _uiState.update {
            it.copy(
                showOwnerAuthDialog = true,
                ownerAuthError = null
            )
        }
    }

    fun dismissOwnerAuthDialog() {
        _uiState.update {
            it.copy(
                showOwnerAuthDialog = false,
                ownerAuthError = null
            )
        }
    }

    fun setupOwnerPasscodeAndUnlock(passcode: String, confirmPasscode: String) {
        val trimmed = passcode.trim()
        val confirmTrimmed = confirmPasscode.trim()
        when {
            trimmed.length < MIN_OWNER_PASSCODE_LENGTH -> {
                _uiState.update {
                    it.copy(
                        ownerAuthError = "Owner passcode must be at least $MIN_OWNER_PASSCODE_LENGTH characters."
                    )
                }
            }
            trimmed != confirmTrimmed -> {
                _uiState.update {
                    it.copy(ownerAuthError = "Passcodes do not match.")
                }
            }
            else -> {
                ownerPrivacyProfileStore?.setOwnerPasscode(trimmed)
                _uiState.update {
                    it.copy(
                        hasOwnerPasscode = true,
                        profileAccessRole = ProfileAccessRole.OWNER,
                        showOwnerAuthDialog = false,
                        ownerAuthError = null,
                        profileStatusMessage = "Owner Access unlocked. You can now add, edit, or delete the Owner Profile."
                    )
                }
            }
        }
    }

    fun unlockOwnerMode(passcode: String) {
        val trimmed = passcode.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(ownerAuthError = "Enter your Owner passcode.") }
            return
        }
        val verified = ownerPrivacyProfileStore?.verifyOwnerPasscode(trimmed) == true
        if (verified) {
            _uiState.update {
                it.copy(
                    profileAccessRole = ProfileAccessRole.OWNER,
                    showOwnerAuthDialog = false,
                    ownerAuthError = null,
                    profileStatusMessage = "Owner Access unlocked."
                )
            }
        } else {
            _uiState.update {
                it.copy(ownerAuthError = "Incorrect Owner passcode. Profile remains View-Only.")
            }
        }
    }

    fun lockToAuthorizedViewerMode() {
        _uiState.update {
            it.copy(
                profileAccessRole = ProfileAccessRole.AUTHORIZED_VIEWER,
                showEditProfileDialog = false,
                showDeleteProfileConfirmDialog = false,
                profileDialogError = null,
                profileStatusMessage = "Switched to Authorized User (View Only) mode."
            )
        }
    }

    fun openEditProfileDialog() {
        if (_uiState.value.profileAccessRole != ProfileAccessRole.OWNER) {
            _uiState.update {
                it.copy(
                    showOwnerAuthDialog = true,
                    ownerAuthError = null,
                    profileStatusMessage = "View-Only mode: Verify Owner Access before adding or editing."
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                showEditProfileDialog = true,
                profileDialogError = null
            )
        }
    }

    fun dismissEditProfileDialog() {
        _uiState.update {
            it.copy(
                showEditProfileDialog = false,
                profileDialogError = null
            )
        }
    }

    fun saveOwnerProfile(updatedProfile: OwnerPrivacyProfile) {
        if (_uiState.value.profileAccessRole != ProfileAccessRole.OWNER) {
            _uiState.update {
                it.copy(
                    showEditProfileDialog = false,
                    profileDialogError = null,
                    profileStatusMessage = "View-Only mode: Only the Owner can add or edit the Owner Profile."
                )
            }
            return
        }

        val nowFormatted = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
            .format(Date(System.currentTimeMillis()))

        val sanitized = OwnerPrivacyProfile(
            name = updatedProfile.name.trim(),
            lastName = updatedProfile.lastName.trim(),
            address = updatedProfile.address.trim(),
            contactNumber = updatedProfile.contactNumber.trim(),
            facebook = updatedProfile.facebook.trim(),
            region = updatedProfile.region.trim(),
            country = updatedProfile.country.trim(),
            timezone = updatedProfile.timezone.trim(),
            gender = updatedProfile.gender.trim(),
            updatedAtFormatted = nowFormatted
        )

        if (!sanitized.hasRequiredFields) {
            _uiState.update {
                it.copy(
                    profileDialogError = "Please enter actual values for Name, Last Name, Address, and Contact Number."
                )
            }
            return
        }

        ownerPrivacyProfileStore?.saveProfile(sanitized)
        _uiState.update {
            it.copy(
                ownerProfile = sanitized,
                showEditProfileDialog = false,
                profileDialogError = null,
                profileStatusMessage = "Owner Profile saved ($nowFormatted)."
            )
        }
    }

    fun requestDeleteOwnerProfile() {
        if (_uiState.value.profileAccessRole != ProfileAccessRole.OWNER) {
            _uiState.update {
                it.copy(
                    profileStatusMessage = "View-Only mode: Only the Owner can delete the Owner Profile."
                )
            }
            return
        }
        _uiState.update { it.copy(showDeleteProfileConfirmDialog = true) }
    }

    fun dismissDeleteOwnerProfileDialog() {
        _uiState.update { it.copy(showDeleteProfileConfirmDialog = false) }
    }

    fun confirmDeleteOwnerProfile() {
        if (_uiState.value.profileAccessRole != ProfileAccessRole.OWNER) {
            _uiState.update {
                it.copy(
                    showDeleteProfileConfirmDialog = false,
                    profileStatusMessage = "View-Only mode: Only the Owner can delete the Owner Profile."
                )
            }
            return
        }
        ownerPrivacyProfileStore?.clearProfile()
        _uiState.update {
            it.copy(
                ownerProfile = OwnerPrivacyProfile(),
                showDeleteProfileConfirmDialog = false,
                profileStatusMessage = "Owner Profile deleted."
            )
        }
    }

    fun selectDestination(destination: AppDestination) {
        _uiState.update { it.copy(selectedDestination = destination) }
    }

    fun zoomIn() {
        val nextZoom = (_uiState.value.currentZoom + 1.2).coerceAtMost(MAX_ZOOM)
        _uiState.update { state ->
            state.copy(
                currentZoom = nextZoom,
                mapCommand = MapNavigationCommand.SetZoom(nextZoom, nextCommandId())
            )
        }
    }

    fun zoomOut() {
        val nextZoom = (_uiState.value.currentZoom - 1.2).coerceAtLeast(MIN_ZOOM)
        _uiState.update { state ->
            state.copy(
                currentZoom = nextZoom,
                mapCommand = MapNavigationCommand.SetZoom(nextZoom, nextCommandId())
            )
        }
    }

    fun centerOnIphoneOrSearchArea() {
        val state = _uiState.value
        val iphone = state.telemetry.verifiedLocation
        val lat = iphone?.latitude ?: state.searchArea.latitude
        val lon = iphone?.longitude ?: state.searchArea.longitude
        val zoom = if (iphone != null) DEVICE_FOCUS_ZOOM else SEARCH_AREA_ZOOM
        _uiState.update {
            it.copy(
                currentZoom = zoom,
                mapCommand = MapNavigationCommand.CenterAt(lat, lon, zoom, nextCommandId())
            )
        }
    }

    fun overviewPhilippines() {
        _uiState.update { state ->
            state.copy(
                currentZoom = PHILIPPINES_OVERVIEW_ZOOM,
                mapCommand = MapNavigationCommand.CenterAt(
                    latitude = PHILIPPINES_OVERVIEW_LAT,
                    longitude = PHILIPPINES_OVERVIEW_LON,
                    zoomLevel = PHILIPPINES_OVERVIEW_ZOOM,
                    commandId = nextCommandId()
                )
            )
        }
    }

    fun onMapZoomChanged(zoom: Double) {
        _uiState.update { it.copy(currentZoom = zoom.coerceIn(MIN_ZOOM, MAX_ZOOM)) }
    }

    fun toggleMapStyle() {
        _uiState.update { state ->
            val next = if (state.mapStyle == MapStyleMode.NIGHT_NAVY) {
                MapStyleMode.STANDARD_OSM
            } else {
                MapStyleMode.NIGHT_NAVY
            }
            state.copy(mapStyle = next)
        }
    }

    fun setSecuritySheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showSecuritySheet = visible) }
    }

    private fun nextCommandId(): Long = ++commandCounter
}

class DeviceTrackerViewModelFactory(
    private val repository: DeviceLocatorRepository,
    private val authorizedIphoneStore: AuthorizedIphoneLocationStore,
    private val ownerPrivacyProfileStore: OwnerPrivacyProfileStore
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DeviceTrackerViewModel(
            repository = repository,
            authorizedIphoneStore = authorizedIphoneStore,
            ownerPrivacyProfileStore = ownerPrivacyProfileStore
        ) as T
    }
}
