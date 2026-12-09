package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DeviceConnectionStatus
import com.example.data.model.MapStyleMode
import com.example.data.repository.DefaultDeviceLocatorRepository
import com.example.data.repository.DeviceLocatorRepository
import com.example.ui.state.AppDestination
import com.example.ui.state.DeviceTrackerUiState
import com.example.ui.state.MapNavigationCommand
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DeviceTrackerViewModel(
    private val repository: DeviceLocatorRepository = DefaultDeviceLocatorRepository()
) : ViewModel() {

    companion object {
        const val MIN_ZOOM = 5.0
        const val MAX_ZOOM = 19.0
        const val SEARCH_AREA_ZOOM = 14.5
        const val PHILIPPINES_OVERVIEW_LAT = 12.8797
        const val PHILIPPINES_OVERVIEW_LON = 121.7740
        const val PHILIPPINES_OVERVIEW_ZOOM = 5.8
    }

    private val _uiState = MutableStateFlow(DeviceTrackerUiState())
    val uiState: StateFlow<DeviceTrackerUiState> = _uiState.asStateFlow()

    private var commandCounter = 1L

    init {
        resolveSearchArea()
    }

    private fun resolveSearchArea() {
        viewModelScope.launch {
            _uiState.update { it.copy(isResolvingSearchArea = true) }
            val resolved = repository.resolveInitialSearchArea()
            _uiState.update { state ->
                state.copy(
                    searchArea = resolved,
                    isResolvingSearchArea = false,
                    currentZoom = SEARCH_AREA_ZOOM,
                    mapCommand = MapNavigationCommand.CenterAt(
                        latitude = resolved.latitude,
                        longitude = resolved.longitude,
                        zoomLevel = SEARCH_AREA_ZOOM,
                        commandId = nextCommandId()
                    )
                )
            }
        }
    }

    fun selectDestination(destination: AppDestination) {
        _uiState.update { it.copy(selectedDestination = destination) }
    }

    fun refreshLocation() {
        if (_uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isRefreshing = true,
                    telemetry = state.telemetry.copy(
                        connectionStatus = DeviceConnectionStatus.CHECKING,
                        statusExplanation = "Requesting authorized Apple Find My status…"
                    )
                )
            }

            val result = repository.refreshAuthorizedLocation(_uiState.value.searchArea)

            _uiState.update { state ->
                val updatedArea = result.refreshedSearchArea ?: state.searchArea
                state.copy(
                    isRefreshing = false,
                    searchArea = updatedArea,
                    telemetry = state.telemetry.copy(
                        // Never fabricate verified coordinates, battery (e.g. 57%), or online status
                        connectionStatus = DeviceConnectionStatus.UNAVAILABLE,
                        verifiedBatteryPercent = null,
                        verifiedStorageCapacity = null,
                        verifiedLocation = null,
                        lastRefreshCheckText = result.checkedAtText,
                        icloudPortalReachable = result.icloudReachable,
                        statusExplanation = result.statusMessage
                    )
                )
            }
        }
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

    fun centerOnSearchArea() {
        val area = _uiState.value.searchArea
        _uiState.update { state ->
            state.copy(
                currentZoom = SEARCH_AREA_ZOOM,
                mapCommand = MapNavigationCommand.CenterAt(
                    latitude = area.latitude,
                    longitude = area.longitude,
                    zoomLevel = SEARCH_AREA_ZOOM,
                    commandId = nextCommandId()
                )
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
