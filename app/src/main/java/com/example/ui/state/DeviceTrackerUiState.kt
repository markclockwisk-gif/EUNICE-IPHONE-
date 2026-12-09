package com.example.ui.state

import com.example.data.model.DeviceTelemetry
import com.example.data.model.MapStyleMode
import com.example.data.model.OwnerPrivacyProfile
import com.example.data.model.ProfileAccessRole
import com.example.data.model.SearchAreaReference
import com.example.data.repository.DefaultDeviceLocatorRepository

enum class AppDestination {
    TRACKER,
    DEVICE_INFO,
    FIND_MY_CONNECT
}

sealed interface MapNavigationCommand {
    val commandId: Long

    data class CenterAt(
        val latitude: Double,
        val longitude: Double,
        val zoomLevel: Double,
        override val commandId: Long
    ) : MapNavigationCommand

    data class SetZoom(
        val zoomLevel: Double,
        override val commandId: Long
    ) : MapNavigationCommand
}

data class DeviceTrackerUiState(
    val selectedDestination: AppDestination = AppDestination.TRACKER,
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    val ownerProfile: OwnerPrivacyProfile = OwnerPrivacyProfile(),
    val profileAccessRole: ProfileAccessRole = ProfileAccessRole.AUTHORIZED_VIEWER,
    val hasOwnerPasscode: Boolean = false,
    val showOwnerAuthDialog: Boolean = false,
    val ownerAuthError: String? = null,
    val showEditProfileDialog: Boolean = false,
    val profileDialogError: String? = null,
    val showDeleteProfileConfirmDialog: Boolean = false,
    val profileStatusMessage: String? = null,
    val searchArea: SearchAreaReference = SearchAreaReference(
        requestedAddress = DefaultDeviceLocatorRepository.REQUESTED_SEARCH_ADDRESS,
        resolvedDisplayName = "Tacurong City, Sultan Kudarat, Philippines",
        latitude = DefaultDeviceLocatorRepository.TACURONG_REF_LAT,
        longitude = DefaultDeviceLocatorRepository.TACURONG_REF_LON,
        isExactAddressMatch = false,
        sourceLabel = "Resolving OpenStreetMap search area…"
    ),
    val mapStyle: MapStyleMode = MapStyleMode.NIGHT_NAVY,
    val currentZoom: Double = 14.5,
    val isRefreshing: Boolean = false,
    val isResolvingSearchArea: Boolean = true,
    val mapCommand: MapNavigationCommand? = null,
    val showSecuritySheet: Boolean = false,
    val showImportIphoneDialog: Boolean = false,
    val importIphoneError: String? = null
)
