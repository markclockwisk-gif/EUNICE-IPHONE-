package com.example

import com.example.data.model.DeviceConnectionStatus
import com.example.data.model.MapStyleMode
import com.example.data.model.RefreshAttemptResult
import com.example.data.model.SearchAreaReference
import com.example.data.repository.DefaultDeviceLocatorRepository
import com.example.data.repository.DeviceLocatorRepository
import com.example.ui.state.AppDestination
import com.example.ui.viewmodel.DeviceTrackerViewModel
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
                checkedAtText = "Dec 09, 2026 • 02:30:00 AM",
                statusMessage = "Apple Find My portal reachable; no direct API session paired.",
                refreshedSearchArea = null
            )
        }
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
    fun `initial telemetry never fakes battery or live coordinates`() = runTest {
        val viewModel = DeviceTrackerViewModel(FakeLocatorRepository())
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("iPhone 11 Pro Max", state.telemetry.deviceName)
        assertEquals("256 GB", state.telemetry.targetStorageCapacity)
        assertNull(state.telemetry.verifiedBatteryPercent)
        assertNull(state.telemetry.verifiedStorageCapacity)
        assertNull(state.telemetry.verifiedLocation)
        assertEquals(DeviceConnectionStatus.UNAVAILABLE, state.telemetry.connectionStatus)
        assertFalse(state.isResolvingSearchArea)
    }

    @Test
    fun `refresh location updates check timestamp without fabricating location`() = runTest {
        val viewModel = DeviceTrackerViewModel(FakeLocatorRepository(reachable = true))
        advanceUntilIdle()

        viewModel.refreshLocation()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isRefreshing)
        assertNotNull(state.telemetry.lastRefreshCheckText)
        assertEquals(true, state.telemetry.icloudPortalReachable)
        assertNull(state.telemetry.verifiedLocation)
        assertNull(state.telemetry.verifiedBatteryPercent)
        assertEquals(DeviceConnectionStatus.UNAVAILABLE, state.telemetry.connectionStatus)
    }

    @Test
    fun `map zoom and style controls stay within bounds`() = runTest {
        val viewModel = DeviceTrackerViewModel(FakeLocatorRepository())
        advanceUntilIdle()

        val startZoom = viewModel.uiState.value.currentZoom
        viewModel.zoomIn()
        assertTrue(viewModel.uiState.value.currentZoom > startZoom)

        viewModel.zoomOut()
        assertEquals(startZoom, viewModel.uiState.value.currentZoom, 0.01)

        viewModel.overviewPhilippines()
        assertEquals(DeviceTrackerViewModel.PHILIPPINES_OVERVIEW_ZOOM, viewModel.uiState.value.currentZoom, 0.01)

        viewModel.toggleMapStyle()
        assertEquals(MapStyleMode.STANDARD_OSM, viewModel.uiState.value.mapStyle)

        viewModel.selectDestination(AppDestination.FIND_MY_CONNECT)
        assertEquals(AppDestination.FIND_MY_CONNECT, viewModel.uiState.value.selectedDestination)
    }
}
