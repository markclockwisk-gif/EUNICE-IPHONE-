package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.PhoneIphone
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.OwnerPrivacyProfile
import com.example.ui.components.AppleFindMyConnectionCard
import com.example.ui.components.DeleteProfileConfirmDialog
import com.example.ui.components.DeviceSpecificationsCard
import com.example.ui.components.DeviceSummaryCard
import com.example.ui.components.EditOwnerProfileDialog
import com.example.ui.components.ImportAuthorizedIphoneDialog
import com.example.ui.components.OwnerAuthDialog
import com.example.ui.components.PersonalProfileCard
import com.example.ui.components.PhilippinesMapCard
import com.example.ui.components.SecurityCommitmentsCard
import com.example.ui.components.SecurityInfoDialog
import com.example.ui.state.AppDestination
import com.example.ui.state.DeviceTrackerUiState
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.util.ExternalLauncher
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EuniceFindDeviceApp(
    uiState: DeviceTrackerUiState,
    onSelectDestination: (AppDestination) -> Unit,
    onRefreshLocation: () -> Unit,
    onOpenImportIphoneDialog: () -> Unit,
    onDismissImportIphoneDialog: () -> Unit,
    onSaveAuthorizedIphoneLocation: (String, String, String) -> Unit,
    onClearAuthorizedIphoneLocation: () -> Unit,
    onOpenOwnerAuthDialog: () -> Unit,
    onDismissOwnerAuthDialog: () -> Unit,
    onSetupOwnerPasscode: (String, String) -> Unit,
    onUnlockOwnerMode: (String) -> Unit,
    onLockToViewerMode: () -> Unit,
    onOpenEditProfileDialog: () -> Unit,
    onDismissEditProfileDialog: () -> Unit,
    onSaveOwnerProfile: (OwnerPrivacyProfile) -> Unit,
    onRequestDeleteProfile: () -> Unit,
    onDismissDeleteProfileDialog: () -> Unit,
    onConfirmDeleteProfile: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onCenterIphoneOrSearchArea: () -> Unit,
    onOverviewPhilippines: () -> Unit,
    onToggleMapStyle: () -> Unit,
    onMapZoomChanged: (Double) -> Unit,
    onSetSecuritySheetVisible: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    if (uiState.selectedDestination != AppDestination.TRACKER) {
        BackHandler {
            onSelectDestination(AppDestination.TRACKER)
        }
    }

    val openFindMy: () -> Unit = {
        val launched = ExternalLauncher.openOfficialAppleFindMy(context)
        if (!launched) {
            scope.launch {
                snackbarHostState.showSnackbar("No browser available to open icloud.com/find")
            }
        }
    }

    val openExternalMaps: () -> Unit = {
        val targetLat = uiState.telemetry.verifiedLocation?.latitude ?: uiState.searchArea.latitude
        val targetLon = uiState.telemetry.verifiedLocation?.longitude ?: uiState.searchArea.longitude
        val targetLabel = uiState.telemetry.verifiedLocation?.addressLabel ?: uiState.searchArea.requestedAddress

        val launched = ExternalLauncher.openSearchAreaInExternalMaps(
            context = context,
            latitude = targetLat,
            longitude = targetLon,
            label = targetLabel
        )
        if (!launched) {
            scope.launch {
                snackbarHostState.showSnackbar("No external map application available")
            }
        }
    }

    if (uiState.showSecuritySheet) {
        SecurityInfoDialog(
            onDismiss = { onSetSecuritySheetVisible(false) },
            onOpenOfficialFindMy = openFindMy
        )
    }

    if (uiState.showImportIphoneDialog) {
        ImportAuthorizedIphoneDialog(
            errorText = uiState.importIphoneError,
            onDismiss = onDismissImportIphoneDialog,
            onSave = onSaveAuthorizedIphoneLocation
        )
    }

    if (uiState.showOwnerAuthDialog) {
        OwnerAuthDialog(
            hasOwnerPasscode = uiState.hasOwnerPasscode,
            errorText = uiState.ownerAuthError,
            onDismiss = onDismissOwnerAuthDialog,
            onSetupPasscode = onSetupOwnerPasscode,
            onUnlockOwner = onUnlockOwnerMode
        )
    }

    if (uiState.showEditProfileDialog) {
        EditOwnerProfileDialog(
            currentProfile = uiState.ownerProfile,
            errorText = uiState.profileDialogError,
            onDismiss = onDismissEditProfileDialog,
            onSave = onSaveOwnerProfile
        )
    }

    if (uiState.showDeleteProfileConfirmDialog) {
        DeleteProfileConfirmDialog(
            onDismiss = onDismissDeleteProfileDialog,
            onConfirmDelete = onConfirmDeleteProfile
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(NavyDeep, NavySurface.copy(alpha = 0.7f), NavyDeep)
                )
            )
    ) {
        val isWideScreen = maxWidth >= 720.dp

        Scaffold(
            containerColor = NavyDeep.copy(alpha = 0f),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = NavyDeep.copy(alpha = 0.94f),
                        titleContentColor = TextPrimary
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = null,
                                    tint = EmeraldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.dashboard_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = stringResource(R.string.app_subtitle),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldBright
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { onSetSecuritySheetVisible(true) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("security_info_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Security,
                                contentDescription = stringResource(R.string.cd_security_badge),
                                tint = EmeraldBright
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = NavySurface,
                        contentColor = TextPrimary,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        DestinationNavItems.forEach { item ->
                            val selected = uiState.selectedDestination == item.destination
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onSelectDestination(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = EmeraldBright,
                                    selectedTextColor = EmeraldBright,
                                    indicatorColor = EmeraldContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag("nav_${item.destination.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = NavySurface,
                        contentColor = TextPrimary,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        DestinationNavItems.forEach { item ->
                            val selected = uiState.selectedDestination == item.destination
                            NavigationRailItem(
                                selected = selected,
                                onClick = { onSelectDestination(item.destination) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = EmeraldBright,
                                    selectedTextColor = EmeraldBright,
                                    indicatorColor = EmeraldContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val scrollState = rememberScrollState()
                    if (isWideScreen && uiState.selectedDestination == AppDestination.TRACKER) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1.25f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                PhilippinesMapCard(
                                    searchArea = uiState.searchArea,
                                    telemetry = uiState.telemetry,
                                    mapStyle = uiState.mapStyle,
                                    currentZoom = uiState.currentZoom,
                                    isRefreshing = uiState.isRefreshing,
                                    isResolvingSearchArea = uiState.isResolvingSearchArea,
                                    mapCommand = uiState.mapCommand,
                                    onZoomIn = onZoomIn,
                                    onZoomOut = onZoomOut,
                                    onCenterIphoneOrSearchArea = onCenterIphoneOrSearchArea,
                                    onOverviewPhilippines = onOverviewPhilippines,
                                    onToggleMapStyle = onToggleMapStyle,
                                    onMapZoomChanged = onMapZoomChanged,
                                    onRefreshLocation = onRefreshLocation,
                                    onOpenSearchAreaInMaps = openExternalMaps
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                DeviceSummaryCard(
                                    telemetry = uiState.telemetry,
                                    onImportIphoneLocation = onOpenImportIphoneDialog,
                                    onClearIphoneLocation = onClearAuthorizedIphoneLocation,
                                    onOpenOfficialFindMy = openFindMy
                                )
                                AppleFindMyConnectionCard(
                                    telemetry = uiState.telemetry,
                                    onOpenOfficialFindMy = openFindMy
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .widthIn(max = 640.dp)
                                .fillMaxWidth()
                                .verticalScroll(scrollState)
                                .padding(PaddingValues(horizontal = 16.dp, vertical = 14.dp)),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            when (uiState.selectedDestination) {
                                AppDestination.TRACKER -> {
                                    DeviceSummaryCard(
                                        telemetry = uiState.telemetry,
                                        onImportIphoneLocation = onOpenImportIphoneDialog,
                                        onClearIphoneLocation = onClearAuthorizedIphoneLocation,
                                        onOpenOfficialFindMy = openFindMy
                                    )
                                    PhilippinesMapCard(
                                        searchArea = uiState.searchArea,
                                        telemetry = uiState.telemetry,
                                        mapStyle = uiState.mapStyle,
                                        currentZoom = uiState.currentZoom,
                                        isRefreshing = uiState.isRefreshing,
                                        isResolvingSearchArea = uiState.isResolvingSearchArea,
                                        mapCommand = uiState.mapCommand,
                                        onZoomIn = onZoomIn,
                                        onZoomOut = onZoomOut,
                                        onCenterIphoneOrSearchArea = onCenterIphoneOrSearchArea,
                                        onOverviewPhilippines = onOverviewPhilippines,
                                        onToggleMapStyle = onToggleMapStyle,
                                        onMapZoomChanged = onMapZoomChanged,
                                        onRefreshLocation = onRefreshLocation,
                                        onOpenSearchAreaInMaps = openExternalMaps
                                    )
                                    AppleFindMyConnectionCard(
                                        telemetry = uiState.telemetry,
                                        onOpenOfficialFindMy = openFindMy
                                    )
                                }

                                AppDestination.DEVICE_INFO -> {
                                    DeviceSummaryCard(
                                        telemetry = uiState.telemetry,
                                        onImportIphoneLocation = onOpenImportIphoneDialog,
                                        onClearIphoneLocation = onClearAuthorizedIphoneLocation,
                                        onOpenOfficialFindMy = openFindMy
                                    )
                                    DeviceSpecificationsCard(telemetry = uiState.telemetry)
                                }

                                AppDestination.FIND_MY_CONNECT -> {
                                    PersonalProfileCard(
                                        profile = uiState.ownerProfile,
                                        accessRole = uiState.profileAccessRole,
                                        hasOwnerPasscode = uiState.hasOwnerPasscode,
                                        statusMessage = uiState.profileStatusMessage,
                                        onUnlockOwnerClick = onOpenOwnerAuthDialog,
                                        onLockViewerClick = onLockToViewerMode,
                                        onAddOrEditProfile = onOpenEditProfileDialog,
                                        onDeleteProfile = onRequestDeleteProfile
                                    )
                                    AppleFindMyConnectionCard(
                                        telemetry = uiState.telemetry,
                                        onOpenOfficialFindMy = openFindMy
                                    )
                                    SecurityCommitmentsCard()
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

private data class NavItemSpec(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val DestinationNavItems = listOf(
    NavItemSpec(
        destination = AppDestination.TRACKER,
        label = "Dashboard",
        selectedIcon = Icons.Filled.Explore,
        unselectedIcon = Icons.Outlined.Explore
    ),
    NavItemSpec(
        destination = AppDestination.DEVICE_INFO,
        label = "My iPhone",
        selectedIcon = Icons.Filled.PhoneIphone,
        unselectedIcon = Icons.Outlined.PhoneIphone
    ),
    NavItemSpec(
        destination = AppDestination.FIND_MY_CONNECT,
        label = "PRIVACY",
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield
    )
)
