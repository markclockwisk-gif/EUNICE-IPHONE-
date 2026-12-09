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
import com.example.data.local.SharedPrefsAuthorizedIphoneStore
import com.example.data.local.SharedPrefsOwnerPrivacyProfileStore
import com.example.data.repository.DefaultDeviceLocatorRepository
import com.example.ui.screens.EuniceFindDeviceApp
import com.example.ui.theme.EuniceFindDeviceTheme
import com.example.ui.viewmodel.DeviceTrackerViewModel
import com.example.ui.viewmodel.DeviceTrackerViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            EuniceFindDeviceTheme {
                val viewModel: DeviceTrackerViewModel = viewModel(
                    factory = DeviceTrackerViewModelFactory(
                        repository = DefaultDeviceLocatorRepository(),
                        authorizedIphoneStore = SharedPrefsAuthorizedIphoneStore(applicationContext),
                        ownerPrivacyProfileStore = SharedPrefsOwnerPrivacyProfileStore(applicationContext)
                    )
                )
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                EuniceFindDeviceApp(
                    uiState = uiState,
                    onSelectDestination = viewModel::selectDestination,
                    onRefreshLocation = viewModel::refreshLocation,
                    onOpenImportIphoneDialog = viewModel::openImportIphoneDialog,
                    onDismissImportIphoneDialog = viewModel::dismissImportIphoneDialog,
                    onSaveAuthorizedIphoneLocation = viewModel::saveAuthorizedIphoneLocation,
                    onClearAuthorizedIphoneLocation = viewModel::clearAuthorizedIphoneLocation,
                    onOpenOwnerAuthDialog = viewModel::openOwnerAuthDialog,
                    onDismissOwnerAuthDialog = viewModel::dismissOwnerAuthDialog,
                    onSetupOwnerPasscode = viewModel::setupOwnerPasscodeAndUnlock,
                    onUnlockOwnerMode = viewModel::unlockOwnerMode,
                    onLockToViewerMode = viewModel::lockToAuthorizedViewerMode,
                    onOpenEditProfileDialog = viewModel::openEditProfileDialog,
                    onDismissEditProfileDialog = viewModel::dismissEditProfileDialog,
                    onSaveOwnerProfile = viewModel::saveOwnerProfile,
                    onRequestDeleteProfile = viewModel::requestDeleteOwnerProfile,
                    onDismissDeleteProfileDialog = viewModel::dismissDeleteOwnerProfileDialog,
                    onConfirmDeleteProfile = viewModel::confirmDeleteOwnerProfile,
                    onZoomIn = viewModel::zoomIn,
                    onZoomOut = viewModel::zoomOut,
                    onCenterIphoneOrSearchArea = viewModel::centerOnIphoneOrSearchArea,
                    onOverviewPhilippines = viewModel::overviewPhilippines,
                    onToggleMapStyle = viewModel::toggleMapStyle,
                    onMapZoomChanged = viewModel::onMapZoomChanged,
                    onSetSecuritySheetVisible = viewModel::setSecuritySheetVisible
                )
            }
        }
    }
}
