package com.example

import com.example.data.local.AuthorizedIphoneLocationStore
import com.example.data.local.OwnerPrivacyProfileStore
import com.example.data.model.DeviceConnectionStatus
import com.example.data.model.MapStyleMode
import com.example.data.model.OwnerPrivacyProfile
import com.example.data.model.ProfileAccessRole
import com.example.data.model.RefreshAttemptResult
import com.example.data.model.SearchAreaReference
import com.example.data.model.VerifiedLocation
import com.example.data.repository.DefaultDeviceLocatorRepository
import com.example.data.repository.DeviceLocatorRepository
import com.example.ui.state.AppDestination
import com.example.ui.viewmodel.DeviceTrackerViewModel
import com.example.util.LocationShareParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DeviceTrackerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private class FakeLocatorRepository(
        private val reachable: Boolean = true
    ) : DeviceLocatorRepository {
        override suspend fun resolveInitialSearchArea(): SearchAreaReference {
            return SearchAreaReference(
                requestedAddress = DefaultDeviceLocatorRepository.REQUESTED_SEARCH_ADDRESS,
                resolvedDisplayName = "Tacurong City, Sultan Kudarat, Philippines",
                latitude = 6.6908,
                longitude = 124.6766,
                isExactAddressMatch = false,
                sourceLabel = "OpenStreetMap Nominatim municipal boundary"
            )
        }

        override suspend fun refreshAuthorizedLocation(
            currentArea: SearchAreaReference
        ): RefreshAttemptResult {
            return RefreshAttemptResult(
                icloudReachable = reachable,
                checkedAtText = "Dec 09, 2026 • 05:40:00 AM",
                statusMessage = "Apple Find My portal reachable; no direct API session paired.",
                refreshedSearchArea = null
            )
        }
    }

    private class InMemoryIphoneStore : AuthorizedIphoneLocationStore {
        var saved: VerifiedLocation? = null
        override fun loadSavedLocation(): VerifiedLocation? = saved
        override fun saveAuthorizedLocation(location: VerifiedLocation) {
            saved = location
        }

        override fun clearAuthorizedLocation() {
            saved = null
        }
    }

    private class InMemoryProfileStore : OwnerPrivacyProfileStore {
        var profile = OwnerPrivacyProfile()
        private var storedPasscode: String? = null

        override fun loadProfile(): OwnerPrivacyProfile = profile

        override fun saveProfile(profile: OwnerPrivacyProfile) {
            this.profile = profile
        }

        override fun clearProfile() {
            this.profile = OwnerPrivacyProfile()
        }

        override fun hasOwnerPasscode(): Boolean = storedPasscode != null

        override fun setOwnerPasscode(passcode: String) {
            storedPasscode = passcode
        }

        override fun verifyOwnerPasscode(passcode: String): Boolean = storedPasscode == passcode
    }

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state shows no demo profile values and starts in view-only mode`() = runTest {
        val viewModel = DeviceTrackerViewModel(
            repository = FakeLocatorRepository(),
            authorizedIphoneStore = InMemoryIphoneStore(),
            ownerPrivacyProfileStore = InMemoryProfileStore()
        )
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("iPhone 11 Pro Max", state.telemetry.deviceName)
        assertEquals("256 GB", state.telemetry.targetStorageCapacity)
        assertNull(state.telemetry.verifiedBatteryPercent)
        assertNull(state.telemetry.verifiedLocation)
        assertEquals(DeviceConnectionStatus.UNAVAILABLE, state.telemetry.connectionStatus)

        assertEquals(ProfileAccessRole.AUTHORIZED_VIEWER, state.profileAccessRole)
        assertFalse(state.ownerProfile.hasAnyData)
        assertEquals("", state.ownerProfile.name)
        assertEquals("", state.ownerProfile.lastName)
        assertEquals("", state.ownerProfile.address)
        assertEquals("", state.ownerProfile.contactNumber)
    }

    @Test
    fun `view-only authorized user cannot add edit or delete owner profile`() = runTest {
        val profileStore = InMemoryProfileStore()
        profileStore.saveProfile(
            OwnerPrivacyProfile(
                name = "Eunice",
                lastName = "Reyes",
                address = "Poblacion, Tacurong City",
                contactNumber = "09171234567"
            )
        )
        profileStore.setOwnerPasscode("2468")

        val viewModel = DeviceTrackerViewModel(
            repository = FakeLocatorRepository(),
            authorizedIphoneStore = InMemoryIphoneStore(),
            ownerPrivacyProfileStore = profileStore
        )
        advanceUntilIdle()

        assertEquals(ProfileAccessRole.AUTHORIZED_VIEWER, viewModel.uiState.value.profileAccessRole)

        viewModel.openEditProfileDialog()
        assertFalse(viewModel.uiState.value.showEditProfileDialog)
        assertTrue(viewModel.uiState.value.showOwnerAuthDialog)
        viewModel.dismissOwnerAuthDialog()

        viewModel.saveOwnerProfile(
            OwnerPrivacyProfile(
                name = "Tampered",
                lastName = "User",
                address = "Fake Address",
                contactNumber = "09000000000"
            )
        )
        assertEquals("Eunice", viewModel.uiState.value.ownerProfile.name)

        viewModel.requestDeleteOwnerProfile()
        assertFalse(viewModel.uiState.value.showDeleteProfileConfirmDialog)
        viewModel.confirmDeleteOwnerProfile()
        assertTrue(viewModel.uiState.value.ownerProfile.hasAnyData)
    }

    @Test
    fun `owner can setup passcode, save actual values, edit, and delete profile`() = runTest {
        val profileStore = InMemoryProfileStore()
        val viewModel = DeviceTrackerViewModel(
            repository = FakeLocatorRepository(),
            authorizedIphoneStore = InMemoryIphoneStore(),
            ownerPrivacyProfileStore = profileStore
        )
        advanceUntilIdle()

        viewModel.setupOwnerPasscodeAndUnlock("4321", "4321")
        assertEquals(ProfileAccessRole.OWNER, viewModel.uiState.value.profileAccessRole)
        assertTrue(viewModel.uiState.value.hasOwnerPasscode)

        viewModel.openEditProfileDialog()
        assertTrue(viewModel.uiState.value.showEditProfileDialog)

        // Reject incomplete required fields
        viewModel.saveOwnerProfile(OwnerPrivacyProfile(name = "Maria", lastName = "", address = "", contactNumber = ""))
        assertTrue(viewModel.uiState.value.showEditProfileDialog)
        assertNotNull(viewModel.uiState.value.profileDialogError)

        // Save actual entered fields without masking or demo defaults
        viewModel.saveOwnerProfile(
            OwnerPrivacyProfile(
                name = "  Maria Clara  ",
                lastName = "  Santos  ",
                address = "  Block 2, New Lagao, Tacurong City  ",
                contactNumber = "  09181112233  "
            )
        )

        val savedState = viewModel.uiState.value
        assertFalse(savedState.showEditProfileDialog)
        assertEquals("Maria Clara", savedState.ownerProfile.name)
        assertEquals("Santos", savedState.ownerProfile.lastName)
        assertEquals("Block 2, New Lagao, Tacurong City", savedState.ownerProfile.address)
        assertEquals("09181112233", savedState.ownerProfile.contactNumber)
        assertEquals("Maria Clara", profileStore.loadProfile().name)

        // Lock to View-Only and verify wrong passcode stays View-Only
        viewModel.lockToAuthorizedViewerMode()
        assertEquals(ProfileAccessRole.AUTHORIZED_VIEWER, viewModel.uiState.value.profileAccessRole)

        viewModel.unlockOwnerMode("9999")
        assertEquals(ProfileAccessRole.AUTHORIZED_VIEWER, viewModel.uiState.value.profileAccessRole)
        assertNotNull(viewModel.uiState.value.ownerAuthError)

        // Unlock with valid passcode and delete profile
        viewModel.unlockOwnerMode("4321")
        assertEquals(ProfileAccessRole.OWNER, viewModel.uiState.value.profileAccessRole)

        viewModel.requestDeleteOwnerProfile()
        assertTrue(viewModel.uiState.value.showDeleteProfileConfirmDialog)
        viewModel.confirmDeleteOwnerProfile()

        assertFalse(viewModel.uiState.value.showDeleteProfileConfirmDialog)
        assertFalse(viewModel.uiState.value.ownerProfile.hasAnyData)
        assertEquals("", profileStore.loadProfile().name)
    }

    @Test
    fun `saving and clearing authorized iphone location updates telemetry truthfully`() = runTest {
        val iphoneStore = InMemoryIphoneStore()
        val viewModel = DeviceTrackerViewModel(
            repository = FakeLocatorRepository(),
            authorizedIphoneStore = iphoneStore,
            ownerPrivacyProfileStore = InMemoryProfileStore()
        )
        advanceUntilIdle()

        viewModel.saveAuthorizedIphoneLocation("https://maps.apple.com/?ll=6.6915,124.6780", "Tacurong Share", "15")
        val savedState = viewModel.uiState.value
        assertNotNull(savedState.telemetry.verifiedLocation)
        assertEquals(6.6915, savedState.telemetry.verifiedLocation?.latitude ?: 0.0, 0.0001)
        assertFalse(savedState.telemetry.verifiedLocation?.isLive ?: true)

        viewModel.refreshLocation()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.telemetry.lastRefreshCheckText)

        viewModel.clearAuthorizedIphoneLocation()
        assertNull(viewModel.uiState.value.telemetry.verifiedLocation)
        assertEquals(DeviceConnectionStatus.UNAVAILABLE, viewModel.uiState.value.telemetry.connectionStatus)
    }

    @Test
    fun `location share parser handles map links and rejects invalid coordinates`() {
        val apple = LocationShareParser.parse("https://maps.apple.com/?ll=6.6915,124.6780&q=iPhone")
        assertNotNull(apple)
        assertEquals(6.6915, apple!!.latitude, 0.0001)

        assertNull(LocationShareParser.parse("invalid input"))
    }

    @Test
    fun `map zoom and navigation state controls behave as expected`() = runTest {
        val viewModel = DeviceTrackerViewModel(FakeLocatorRepository())
        advanceUntilIdle()

        val startZoom = viewModel.uiState.value.currentZoom
        viewModel.zoomIn()
        assertTrue(viewModel.uiState.value.currentZoom > startZoom)
        viewModel.zoomOut()
        assertEquals(startZoom, viewModel.uiState.value.currentZoom, 0.01)

        viewModel.toggleMapStyle()
        assertEquals(MapStyleMode.STANDARD_OSM, viewModel.uiState.value.mapStyle)

        viewModel.selectDestination(AppDestination.FIND_MY_CONNECT)
        assertEquals(AppDestination.FIND_MY_CONNECT, viewModel.uiState.value.selectedDestination)
    }
}
