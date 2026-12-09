package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.PhoneIphone
import androidx.compose.material.icons.outlined.SdStorage
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DeviceConnectionStatus
import com.example.data.model.DeviceTelemetry
import com.example.ui.theme.AmberStatus
import com.example.ui.theme.CyanAccent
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

@Composable
fun DeviceSummaryCard(
    telemetry: DeviceTelemetry,
    modifier: Modifier = Modifier
) {
    val statusColor = when (telemetry.connectionStatus) {
        DeviceConnectionStatus.VERIFIED_ONLINE -> EmeraldBright
        DeviceConnectionStatus.CHECKING -> CyanAccent
        DeviceConnectionStatus.VERIFIED_OFFLINE,
        DeviceConnectionStatus.UNAVAILABLE -> AmberStatus
    }

    val statusText = when (telemetry.connectionStatus) {
        DeviceConnectionStatus.UNAVAILABLE -> "Unavailable"
        DeviceConnectionStatus.CHECKING -> "Checking…"
        DeviceConnectionStatus.VERIFIED_ONLINE -> "Online"
        DeviceConnectionStatus.VERIFIED_OFFLINE -> "Offline"
    }

    val batteryDisplay = telemetry.verifiedBatteryPercent?.let { "$it%" } ?: "Unavailable"
    val storageDisplay = telemetry.verifiedStorageCapacity ?: "${telemetry.targetStorageCapacity} (Spec)"
    val lastUpdatedDisplay = telemetry.verifiedLocation?.updatedAtFormatted
        ?: telemetry.lastRefreshCheckText?.let { "Checked $it" }
        ?: "Unavailable"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("device_summary_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    EmeraldPrimary.copy(alpha = 0.55f),
                    NavyBorder,
                    NavyBorder
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // iPhone 11 Pro Max studio image
                Box(
                    modifier = Modifier
                        .size(width = 96.dp, height = 104.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(NavyDeep)
                        .border(
                            1.dp,
                            EmeraldPrimary.copy(alpha = 0.35f),
                            RoundedCornerShape(16.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_iphone_11_pro_max),
                        contentDescription = stringResource(R.string.cd_iphone_image),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = statusColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(statusColor)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = statusText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor
                                )
                            }
                        }
                    }

                    Text(
                        text = telemetry.deviceName,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "Apple Find My Target • ${telemetry.targetStorageCapacity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = if (telemetry.verifiedLocation != null) EmeraldBright else TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (telemetry.verifiedLocation != null) {
                                "Authorized Find My Telemetry"
                            } else {
                                "Awaiting Official Find My Verification"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (telemetry.verifiedLocation != null) EmeraldBright else TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2x2 Metric Grid: Battery, Storage, Connection, Last Update
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    icon = if (telemetry.verifiedBatteryPercent != null) {
                        Icons.Outlined.BatteryChargingFull
                    } else {
                        Icons.Outlined.BatteryAlert
                    },
                    label = "Battery",
                    value = batteryDisplay,
                    accentColor = if (telemetry.verifiedBatteryPercent != null) {
                        EmeraldBright
                    } else {
                        AmberStatus
                    },
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Outlined.SdStorage,
                    label = "Storage Capacity",
                    value = storageDisplay,
                    accentColor = if (telemetry.verifiedStorageCapacity != null) {
                        EmeraldBright
                    } else {
                        TextPrimary
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    icon = Icons.Outlined.CloudOff,
                    label = "Connection Status",
                    value = statusText,
                    accentColor = statusColor,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Outlined.Update,
                    label = "Last Updated",
                    value = lastUpdatedDisplay,
                    accentColor = TextSecondary,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    icon: ImageVector,
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, NavyBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun DeviceSpecificationsCard(
    telemetry: DeviceTelemetry,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(1.dp, NavyBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(EmeraldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhoneIphone,
                        contentDescription = null,
                        tint = EmeraldBright,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Device Telemetry & Specifications",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Strict truth-only verification policy",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            SpecRow("Device Model", telemetry.modelIdentifier)
            SpecRow(
                "Battery Percentage",
                telemetry.verifiedBatteryPercent?.let { "$it% (Verified)" }
                    ?: "Unavailable (Requires authorized Find My telemetry)"
            )
            SpecRow(
                "Total Storage Capacity",
                telemetry.verifiedStorageCapacity?.let { "$it (Verified)" }
                    ?: "${telemetry.targetStorageCapacity} (Target profile • Unverified)"
            )
            SpecRow(
                "Online / Offline Status",
                when (telemetry.connectionStatus) {
                    DeviceConnectionStatus.VERIFIED_ONLINE -> "Online (Verified)"
                    DeviceConnectionStatus.VERIFIED_OFFLINE -> "Offline (Verified)"
                    DeviceConnectionStatus.CHECKING -> "Checking reachability…"
                    DeviceConnectionStatus.UNAVAILABLE -> "Unavailable"
                }
            )
            SpecRow(
                "Last Location Update",
                telemetry.verifiedLocation?.updatedAtFormatted ?: "Unavailable"
            )
            SpecRow(
                "Last Refresh Check",
                telemetry.lastRefreshCheckText ?: "Not checked yet"
            )
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, NavyBorder.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }
}
