package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.EuniceFindDeviceApp
import com.example.ui.theme.EuniceFindDeviceTheme
import com.example.ui.viewmodel.DeviceTrackerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            EuniceFindDeviceTheme {
                val viewModel: DeviceTrackerViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                EuniceFindDeviceApp(
                    uiState = uiState,
                    onSelectDestination = viewModel::selectDestination,
                    onRefreshLocation = viewModel::refreshLocation,
                    onZoomIn = viewModel::zoomIn,
                    onZoomOut = viewModel::zoomOut,
                    onCenterSearchArea = viewModel::centerOnSearchArea,
                    onOverviewPhilippines = viewModel::overviewPhilippines,
                    onToggleMapStyle = viewModel::toggleMapStyle,
                    onMapZoomChanged = viewModel::onMapZoomChanged,
                    onSetSecuritySheetVisible = viewModel::setSecuritySheetVisible
                )
            }
        }
    }
}
