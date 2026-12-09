package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GppGood
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NoEncryption
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Wc
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DeviceTelemetry
import com.example.data.model.OwnerPrivacyProfile
import com.example.data.model.ProfileAccessRole
import com.example.ui.theme.AmberStatus
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.NavySurfaceElevated
import com.example.ui.theme.RoseError
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PersonalProfileCard(
    profile: OwnerPrivacyProfile,
    accessRole: ProfileAccessRole,
    hasOwnerPasscode: Boolean,
    statusMessage: String?,
    onUnlockOwnerClick: () -> Unit,
    onLockViewerClick: () -> Unit,
    onAddOrEditProfile: () -> Unit,
    onDeleteProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isOwner = accessRole == ProfileAccessRole.OWNER
    val initials = buildString {
        profile.name.trim().firstOrNull()?.let { append(it.uppercaseChar()) }
        profile.lastName.trim().firstOrNull()?.let { append(it.uppercaseChar()) }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("privacy_profile_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = NavySurface),
        border = BorderStroke(
            width = 1.dp,
            color = if (isOwner) EmeraldPrimary.copy(alpha = 0.55f) else NavyBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isOwner) EmeraldContainer else NavySurfaceElevated),
                        contentAlignment = Alignment.Center
                    ) {
                        if (initials.isNotEmpty()) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldBright
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.PersonOutline,
                                contentDescription = null,
                                tint = EmeraldBright,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.profile_header_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = stringResource(R.string.profile_header_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isOwner) EmeraldContainer else AmberStatus.copy(alpha = 0.14f),
                    border = BorderStroke(
                        1.dp,
                        if (isOwner) EmeraldPrimary.copy(alpha = 0.55f) else AmberStatus.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.testTag("profile_role_badge")
                ) {
                    Text(
                        text = if (isOwner) "OWNER ACCESS" else "VIEW ONLY",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOwner) EmeraldBright else AmberStatus,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NavyDeep,
                border = BorderStroke(1.dp, AmberStatus.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = AmberStatus,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = "Single Owner Profile stored locally on this device. Cross-phone sync & server security rules require Firebase setup (currently declined).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            if (!statusMessage.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = EmeraldBright,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            if (!profile.hasAnyData) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NavySurfaceElevated,
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_owner_profile_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No Owner Profile Saved Yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                        Text(
                            text = "No placeholder or demo information is displayed. Only actual values saved by the Owner (Name, Last Name, Address, Contact Number) will appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileFieldTile(
                        icon = Icons.Outlined.PersonOutline,
                        label = "NAME",
                        value = profile.name.ifBlank { "Not provided" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_value_name")
                    )
                    ProfileFieldTile(
                        icon = Icons.Outlined.Badge,
                        label = "LAST NAME",
                        value = profile.lastName.ifBlank { "Not provided" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_value_last_name")
                    )
                }

                ProfileFieldTile(
                    icon = Icons.Outlined.Home,
                    label = "ADDRESS",
                    value = profile.address.ifBlank { "Not provided" },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_value_address")
                )

                ProfileFieldTile(
                    icon = Icons.Outlined.Phone,
                    label = "CONTACT NUMBER",
                    value = profile.contactNumber.ifBlank { "Not provided" },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_value_contact")
                )

                if (profile.facebook.isNotBlank() || profile.region.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (profile.facebook.isNotBlank()) {
                            ProfileFieldTile(
                                icon = Icons.Outlined.AlternateEmail,
                                label = "FACEBOOK",
                                value = profile.facebook,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (profile.region.isNotBlank()) {
                            ProfileFieldTile(
                                icon = Icons.Outlined.LocationCity,
                                label = "REGION",
                                value = profile.region,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (profile.country.isNotBlank() || profile.timezone.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (profile.country.isNotBlank()) {
                            ProfileFieldTile(
                                icon = Icons.Outlined.Public,
                                label = "COUNTRY",
                                value = profile.country,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (profile.timezone.isNotBlank()) {
                            ProfileFieldTile(
                                icon = Icons.Outlined.Schedule,
                                label = "TIMEZONE",
                                value = profile.timezone,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (profile.gender.isNotBlank()) {
                    ProfileFieldTile(
                        icon = Icons.Outlined.Wc,
                        label = "GENDER",
                        value = profile.gender,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (profile.updatedAtFormatted.isNotBlank()) {
                    ProfileFieldTile(
                        icon = Icons.Outlined.Update,
                        label = "LAST SAVED",
                        value = profile.updatedAtFormatted,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (isOwner) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onAddOrEditProfile,
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag(if (profile.hasAnyData) "edit_privacy_profile_button" else "add_privacy_profile_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = NavyDeep
                        )
                    ) {
                        Icon(
                            imageVector = if (profile.hasAnyData) Icons.Outlined.Edit else Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (profile.hasAnyData) "Edit Profile" else "Add Owner Profile",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (profile.hasAnyData) {
                        OutlinedButton(
                            onClick = onDeleteProfile,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("delete_privacy_profile_button"),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, RoseError.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseError)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete Owner Profile",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Delete",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onLockViewerClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("lock_viewer_mode_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NavyBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Visibility,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Switch to Authorized User (View Only)",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NavyDeep,
                    border = BorderStroke(1.dp, NavyBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("view_only_notice_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = null,
                            tint = AmberStatus,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "VIEW ONLY — Authorized users can only view this Owner Profile. Only the Owner can add, edit, or delete.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                OutlinedButton(
                    onClick = onUnlockOwnerClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("owner_unlock_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldBright)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Key,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasOwnerPasscode) {
                            "Owner Unlock (Edit / Delete)"
                        } else {
                            "Set Up Owner Access (Add / Edit / Delete)"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileFieldTile(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, NavyBorder.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmeraldBright,
                modifier = Modifier.size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
fun AppleFindMyConnectionCard(
    telemetry: DeviceTelemetry,
    onOpenOfficialFindMy: () -> Unit,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(EmeraldContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = EmeraldBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Official Apple Find My",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "Authorized HTTPS Portal • icloud.com/find",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBright
                        )
                    }
                }

                telemetry.icloudPortalReachable?.let { reachable ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (reachable) EmeraldContainer else AmberStatus.copy(alpha = 0.14f),
                        border = BorderStroke(
                            1.dp,
                            if (reachable) EmeraldPrimary.copy(alpha = 0.5f) else AmberStatus.copy(alpha = 0.45f)
                        )
                    ) {
                        Text(
                            text = if (reachable) "PORTAL UP" else "OFFLINE",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (reachable) EmeraldBright else AmberStatus,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = NavySurfaceElevated,
                border = BorderStroke(1.dp, NavyBorder)
            ) {
                Text(
                    text = "Apple's Find My network does not expose a public third-party API for Android apps. " +
                        "To protect your Apple ID security, EUNICE IPHONE never asks for or stores Apple ID passwords and instead opens Apple's official Find My interface directly.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    modifier = Modifier.padding(12.dp)
                )
            }

            Button(
                onClick = onOpenOfficialFindMy,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("open_find_my_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = NavyDeep
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.open_find_my_cta),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
fun SecurityCommitmentsCard(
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.GppGood,
                    contentDescription = null,
                    tint = EmeraldBright,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Security & Privacy Guarantees",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            SecurityBullet(
                icon = Icons.Outlined.VerifiedUser,
                title = "No Fake Tracking or Guessed Coordinates",
                description = "Map pins and battery readouts appear only when authorized telemetry is available—never simulated."
            )
            SecurityBullet(
                icon = Icons.Outlined.NoEncryption,
                title = "No Credential Harvesting",
                description = "This app never presents a custom Apple ID login screen and never collects or saves passwords."
            )
            SecurityBullet(
                icon = Icons.Outlined.Policy,
                title = "Owner-Only Profile Controls",
                description = "Add, edit, and delete actions are restricted to Owner Access via passcode verification; other users stay View-Only."
            )
        }
    }
}

@Composable
private fun SecurityBullet(
    icon: ImageVector,
    title: String,
    description: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = NavySurfaceElevated,
        border = BorderStroke(1.dp, NavyBorder.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmeraldBright,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(18.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
fun SecurityInfoDialog(
    onDismiss: () -> Unit,
    onOpenOfficialFindMy: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Outlined.GppGood,
                    contentDescription = null,
                    tint = EmeraldBright,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Security Architecture",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "• Official Apple Find My handoff opens https://www.icloud.com/find in a secure browser tab.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• No Apple ID credentials are ever requested, intercepted, or stored.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• No Android user GPS permission is requested; the map focuses exclusively on the iPhone 11 Pro Max.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onOpenOfficialFindMy()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = NavyDeep
                )
            ) {
                Text("Open Find My")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = EmeraldBright)
            }
        }
    )
}
