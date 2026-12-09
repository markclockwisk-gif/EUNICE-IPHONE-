package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.model.DeviceTelemetry
import com.example.data.model.MapStyleMode
import com.example.data.model.SearchAreaReference
import com.example.ui.state.MapNavigationCommand
import com.example.ui.theme.AmberStatus
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import java.io.File
import java.util.Locale

@Composable
fun PhilippinesMapCard(
    searchArea: SearchAreaReference,
    telemetry: DeviceTelemetry,
    mapStyle: MapStyleMode,
    currentZoom: Double,
    isRefreshing: Boolean,
    isResolvingSearchArea: Boolean,
    mapCommand: MapNavigationCommand?,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onCenterIphoneOrSearchArea: () -> Unit,
    onOverviewPhilippines: () -> Unit,
    onToggleMapStyle: () -> Unit,
    onMapZoomChanged: (Double) -> Unit,
    onRefreshLocation: () -> Unit,
    onOpenSearchAreaInMaps: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val greenMarkerColor = android.graphics.Color.rgb(16, 185, 129)

    val greenPinDrawable = remember(context) {
        createIphonePinDrawable(context, greenMarkerColor, "iP")
    }

    val mapView = remember {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidBasePath = File(context.cacheDir, "osmdroid")
            osmdroidTileCache = File(context.cacheDir, "osmdroid/tiles")
        }
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 4.5
            maxZoomLevel = 19.0
            isHorizontalMapRepetitionEnabled = false
            isVerticalMapRepetitionEnabled = false
            controller.setZoom(currentZoom)
            controller.setCenter(GeoPoint(searchArea.latitude, searchArea.longitude))
        }
    }

    var lastAppliedCommandId by remember { mutableLongStateOf(0L) }

    DisposableEffect(lifecycleOwner, mapView) {
        val listener = object : MapListener {
            override fun onScroll(event: ScrollEvent?): Boolean = false
            override fun onZoom(event: ZoomEvent?): Boolean {
                event?.zoomLevel?.let { onMapZoomChanged(it) }
                return false
            }
        }
        mapView.addMapListener(listener)
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.removeMapListener(listener)
            mapView.onDetach()
        }
    }

    LaunchedEffect(mapCommand) {
        if (mapCommand != null && mapCommand.commandId != lastAppliedCommandId) {
            lastAppliedCommandId = mapCommand.commandId
            when (mapCommand) {
                is MapNavigationCommand.CenterAt -> {
                    mapView.controller.animateTo(
                        GeoPoint(mapCommand.latitude, mapCommand.longitude),
                        mapCommand.zoomLevel,
                        650L
                    )
                }
                is MapNavigationCommand.SetZoom -> {
                    mapView.controller.setZoom(mapCommand.zoomLevel)
                }
            }
        }
    }

    LaunchedEffect(mapStyle) {
        if (mapStyle == MapStyleMode.NIGHT_NAVY) {
            val nightMatrix = ColorMatrix(
                floatArrayOf(
                    -0.88f, 0f, 0f, 0f, 232f,
                    0f, -0.85f, 0f, 0f, 238f,
                    0f, 0f, -0.72f, 0f, 245f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            mapView.overlayManager.tilesOverlay.setColorFilter(ColorMatrixColorFilter(nightMatrix))
        } else {
            mapView.overlayManager.tilesOverlay.setColorFilter(null)
        }
        mapView.invalidate()
    }

    LaunchedEffect(searchArea, telemetry.verifiedLocation) {
        mapView.overlays.clear()

        // Search area reference ring shown only when no verified iPhone pin exists
        if (telemetry.verifiedLocation == null) {
            val areaPoint = GeoPoint(searchArea.latitude, searchArea.longitude)
            val searchCircle = Polygon(mapView).apply {
                points = Polygon.pointsAsCircle(areaPoint, 650.0)
                fillPaint.apply {
                    color = android.graphics.Color.argb(34, 245, 158, 11)
                    style = Paint.Style.FILL
                }
                outlinePaint.apply {
                    color = android.graphics.Color.argb(200, 245, 158, 11)
                    strokeWidth = 3f
                }
                title = "Requested Search Area"
                snippet = searchArea.requestedAddress
            }
            mapView.overlays.add(searchCircle)
        }

        // iPhone 11 Pro Max marker (only when verified authorized coordinates are available)
        telemetry.verifiedLocation?.let { verified ->
            val verifiedPoint = GeoPoint(verified.latitude, verified.longitude)
            val accuracyRadius = (verified.accuracyMeters ?: 25f).toDouble()
            val accuracyRing = Polygon(mapView).apply {
                points = Polygon.pointsAsCircle(verifiedPoint, accuracyRadius)
                fillPaint.color = android.graphics.Color.argb(48, 16, 185, 129)
                outlinePaint.color = android.graphics.Color.argb(230, 16, 185, 129)
                outlinePaint.strokeWidth = 3f
            }
            val deviceMarker = Marker(mapView).apply {
                position = verifiedPoint
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = greenPinDrawable
                title = telemetry.deviceName
                snippet = "${verified.addressLabel} • ${verified.updatedAtFormatted}"
            }
            mapView.overlays.add(accuracyRing)
            mapView.overlays.add(deviceMarker)
        }

        mapView.invalidate()
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(1.dp, NavyBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Map Header Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(EmeraldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = EmeraldBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "iPhone 11 Pro Max Map",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Philippines • OpenStreetMap • ${String.format(Locale.US, "%.1f", currentZoom)}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (telemetry.verifiedLocation != null) {
                        EmeraldContainer
                    } else {
                        AmberStatus.copy(alpha = 0.14f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (telemetry.verifiedLocation != null) {
                            EmeraldPrimary.copy(alpha = 0.6f)
                        } else {
                            AmberStatus.copy(alpha = 0.45f)
                        }
                    )
                ) {
                    Text(
                        text = if (telemetry.verifiedLocation != null) "IPHONE PIN" else "NO PIN",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (telemetry.verifiedLocation != null) EmeraldBright else AmberStatus,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Interactive OpenStreetMap Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, NavyBorder, RoundedCornerShape(18.dp))
            ) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize()
                )

                // Top-left iPhone Marker / Search Area Pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = NavyDeep.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, NavyBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (telemetry.verifiedLocation != null) EmeraldBright else AmberStatus
                                )
                        )
                        Spacer(modifier = Modifier.width(7.dp))
                        Text(
                            text = when {
                                telemetry.verifiedLocation != null -> "iPhone 11 Pro Max (Last Verified)"
                                isResolvingSearchArea -> "Locating Tacurong City…"
                                else -> "Tacurong City Search Area"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Right-side Map Controls (Zoom & Navigation)
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MapControlIconButton(
                        icon = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.cd_zoom_in),
                        testTag = "map_zoom_in_button",
                        onClick = onZoomIn
                    )
                    MapControlIconButton(
                        icon = Icons.Filled.Remove,
                        contentDescription = stringResource(R.string.cd_zoom_out),
                        testTag = "map_zoom_out_button",
                        onClick = onZoomOut
                    )
                    MapControlIconButton(
                        icon = Icons.Filled.CenterFocusStrong,
                        contentDescription = stringResource(R.string.cd_center_search_area),
                        testTag = "map_center_search_button",
                        tint = EmeraldBright,
                        onClick = onCenterIphoneOrSearchArea
                    )
                    MapControlIconButton(
                        icon = Icons.Filled.Public,
                        contentDescription = stringResource(R.string.cd_overview_philippines),
                        testTag = "map_overview_ph_button",
                        onClick = onOverviewPhilippines
                    )
                    MapControlIconButton(
                        icon = if (mapStyle == MapStyleMode.NIGHT_NAVY) {
                            Icons.Outlined.LightMode
                        } else {
                            Icons.Outlined.DarkMode
                        },
                        contentDescription = stringResource(R.string.cd_toggle_map_style),
                        testTag = "map_style_toggle_button",
                        onClick = onToggleMapStyle
                    )
                }

                // Bottom-left Coordinate Reference Badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = NavyDeep.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, NavyBorder)
                ) {
                    val activeLat = telemetry.verifiedLocation?.latitude ?: searchArea.latitude
                    val activeLon = telemetry.verifiedLocation?.longitude ?: searchArea.longitude
                    val prefix = if (telemetry.verifiedLocation != null) "VERIFIED" else "REF"
                    Text(
                        text = String.format(Locale.US, "%s %.4f°N, %.4f°E", prefix, activeLat, activeLon),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search Area Banner when unverified
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(14.dp),
                color = NavySurfaceElevated,
                border = BorderStroke(1.dp, NavyBorder)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Place,
                                contentDescription = null,
                                tint = if (telemetry.verifiedLocation != null) EmeraldBright else AmberStatus,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (telemetry.verifiedLocation != null) {
                                    "Location Address"
                                } else {
                                    stringResource(R.string.search_area_title)
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = if (telemetry.verifiedLocation != null) EmeraldBright else AmberStatus
                            )
                        }
                        Text(
                            text = if (telemetry.verifiedLocation != null) "AUTHORIZED" else "REFERENCE ONLY",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = telemetry.verifiedLocation?.addressLabel ?: searchArea.requestedAddress,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (telemetry.verifiedLocation != null) {
                            "Last verified iPhone 11 Pro Max location • ${telemetry.verifiedLocation.updatedAtFormatted}"
                        } else {
                            "${searchArea.sourceLabel} • ${stringResource(R.string.search_area_disclaimer)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // iPhone-only Telemetry Indicators
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryInfoRow(
                    icon = Icons.Filled.LocationSearching,
                    label = "Last Verified iPhone Location",
                    value = telemetry.verifiedLocation?.let {
                        "${String.format(Locale.US, "%.5f, %.5f", it.latitude, it.longitude)} • ${it.addressLabel}"
                    } ?: "Unavailable (No verified iPhone coordinates)"
                )
                HorizontalDivider(color = NavyBorder.copy(alpha = 0.55f))
                TelemetryInfoRow(
                    icon = Icons.Outlined.Schedule,
                    label = "Last Updated Timestamp",
                    value = telemetry.verifiedLocation?.updatedAtFormatted
                        ?: telemetry.lastRefreshCheckText?.let { "Unverified • Last check $it" }
                        ?: "Unavailable (Not yet verified)"
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons: REFRESH LOCATION + Map Navigation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onRefreshLocation,
                    enabled = !isRefreshing,
                    modifier = Modifier
                        .weight(1.35f)
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_location_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = NavyDeep,
                        disabledContainerColor = EmeraldContainer,
                        disabledContentColor = EmeraldBright
                    )
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = EmeraldBright
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CHECKING…",
                            style = MaterialTheme.typography.labelLarge
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.refresh_location_cta),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenSearchAreaInMaps,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("open_external_maps_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                        tint = EmeraldBright
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Open Maps",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            AnimatedVisibility(visible = telemetry.lastRefreshCheckText != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = NavyDeep,
                    border = BorderStroke(1.dp, NavyBorder)
                ) {
                    Text(
                        text = telemetry.statusExplanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MapControlIconButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    tint: Color = TextPrimary,
    onClick: () -> Unit
) {
    FilledTonalIconButton(
        onClick = onClick,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = NavyDeep.copy(alpha = 0.90f),
            contentColor = tint
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun TelemetryInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(17.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }
}

private fun createIphonePinDrawable(
    context: Context,
    fillColor: Int,
    badgeText: String
): BitmapDrawable {
    val density = context.resources.displayMetrics.density
    val widthPx = (36 * density).toInt().coerceAtLeast(72)
    val heightPx = (44 * density).toInt().coerceAtLeast(88)
    val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val centerX = widthPx / 2f
    val circleRadius = widthPx * 0.38f
    val circleCenterY = circleRadius + 4f

    val pointerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColor
        style = Paint.Style.FILL
    }
    val pointerPath = android.graphics.Path().apply {
        moveTo(centerX - circleRadius * 0.55f, circleCenterY + circleRadius * 0.55f)
        lineTo(centerX + circleRadius * 0.55f, circleCenterY + circleRadius * 0.55f)
        lineTo(centerX, heightPx - 2f)
        close()
    }
    canvas.drawPath(pointerPath, pointerPaint)

    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        style = Paint.Style.FILL
    }
    canvas.drawCircle(centerX, circleCenterY, circleRadius + 3f, borderPaint)

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fillColor
        style = Paint.Style.FILL
    }
    canvas.drawCircle(centerX, circleCenterY, circleRadius - 1f, fillPaint)

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = circleRadius * 0.78f
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    val textY = circleCenterY - (textPaint.descent() + textPaint.ascent()) / 2f
    canvas.drawText(badgeText, centerX, textY, textPaint)

    return BitmapDrawable(context.resources, bitmap)
}
