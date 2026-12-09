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
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.BatteryAlert
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhoneIphone
import androidx.compose.material.icons.outlined.SdStorage
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import java.util.Locale

@Composable
fun DeviceSummaryCard(
    telemetry: DeviceTelemetry,
    onImportIphoneLocation: () -> Unit = {},
    onClearIphoneLocation: () -> Unit = {},
    onOpenOfficialFindMy: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val verifiedLoc = telemetry.verifiedLocation
    val statusColor = when {
        verifiedLoc != null && verifiedLoc.isLive -> EmeraldBright
        verifiedLoc != null -> EmeraldPrimary
        telemetry.connectionStatus == DeviceConnectionStatus.CHECKING -> CyanAccent
        else -> AmberStatus
    }

    val statusText = when {
        verifiedLoc != null && verifiedLoc.isLive -> "LIVE VERIFIED"
        verifiedLoc != null -> "LAST KNOWN (AUTHORIZED)"
        telemetry.connectionStatus == DeviceConnectionStatus.CHECKING -> "CHECKING…"
        else -> "UNAVAILABLE"
    }

    val batteryDisplay = telemetry.verifiedBatteryPercent?.let { "$it%" } ?: "Unavailable"
    val storageDisplay = telemetry.verifiedStorageCapacity ?: "${telemetry.targetStorageCapacity} (Spec)"
    val lastUpdatedDisplay = verifiedLoc?.updatedAtFormatted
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
                    EmeraldPrimary.copy(alpha = 0.6f),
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
                Box(
                    modifier = Modifier
                        .size(width = 92.dp, height = 102.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(NavyDeep)
                        .border(
                            1.dp,
                            EmeraldPrimary.copy(alpha = 0.4f),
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
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "MY IPHONE • GREEN PIN",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBright
                        )
                    }

                    Text(
                        text = telemetry.deviceName,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = statusColor.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f))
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

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = if (verifiedLoc != null) EmeraldBright else TextMuted,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (verifiedLoc != null) {
                                verifiedLoc.addressLabel
                            } else {
                                "No verified coordinates yet"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (verifiedLoc != null) TextSecondary else TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    icon = Icons.Outlined.LocationOn,
                    label = "iPhone Coordinates",
                    value = verifiedLoc?.let {
                        String.format(Locale.US, "%.5f, %.5f", it.latitude, it.longitude)
                    } ?: "Unavailable",
                    accentColor = if (verifiedLoc != null) EmeraldBright else AmberStatus,
                    modifier = Modifier.weight(1.25f)
                )
                MetricTile(
                    icon = Icons.Outlined.SdStorage,
                    label = "Storage",
                    value = storageDisplay,
                    accentColor = TextPrimary,
                    modifier = Modifier.weight(0.75f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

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
                    modifier = Modifier.weight(0.8f)
                )
                MetricTile(
                    icon = Icons.Outlined.Update,
                    label = if (verifiedLoc != null) "Last Known Update" else "Last Updated",
                    value = lastUpdatedDisplay,
                    accentColor = TextSecondary,
                    modifier = Modifier.weight(1.2f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onImportIphoneLocation,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("import_iphone_location_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = NavyDeep
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddLocationAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.import_iphone_location_cta),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedButton(
                    onClick = onOpenOfficialFindMy,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("device_card_find_my_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldBright)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = stringResource(R.string.open_find_my_cta),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Find My",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                if (verifiedLoc != null) {
                    IconButton(
                        onClick = onClearIphoneLocation,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("clear_iphone_location_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Clear saved iPhone location",
                            tint = TextMuted
                        )
                    }
                }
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
                "Last Verified Authorized Location",
                telemetry.verifiedLocation?.let {
                    "${String.format(Locale.US, "%.5f, %.5f", it.latitude, it.longitude)} • ${it.addressLabel}"
                } ?: "Unavailable"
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
