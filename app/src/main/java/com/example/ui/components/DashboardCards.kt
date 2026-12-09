package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.OwnerPrivacyProfile
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NavyBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavySurface
import com.example.ui.theme.RoseError
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ImportAuthorizedIphoneDialog(
    errorText: String?,
    onDismiss: () -> Unit,
    onSave: (rawInput: String, label: String, accuracyMeters: String) -> Unit
) {
    var coordinatesOrLink by rememberSaveable { mutableStateOf("") }
    var locationLabel by rememberSaveable { mutableStateOf("Authorized Find My / Maps Share") }
    var accuracyText by rememberSaveable { mutableStateOf("15") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = "Set Authorized iPhone Location",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Paste a verified Apple Maps / Google Maps share link or GPS coordinates from Find My. This app never asks for your Apple ID password.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                OutlinedTextField(
                    value = coordinatesOrLink,
                    onValueChange = { coordinatesOrLink = it },
                    label = { Text("Share Link or Coordinates (lat, lon)") },
                    placeholder = { Text("e.g. 6.6915, 124.6780 or maps.apple.com/?ll=...") },
                    singleLine = false,
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = NavyBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = EmeraldBright,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("iphone_coords_input")
                )

                OutlinedTextField(
                    value = locationLabel,
                    onValueChange = { locationLabel = it },
                    label = { Text("Location Address / Label") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = NavyBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = EmeraldBright,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = accuracyText,
                    onValueChange = { accuracyText = it },
                    label = { Text("Accuracy (meters, optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = NavyBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedLabelColor = EmeraldBright,
                        unfocusedLabelColor = TextMuted
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = RoseError
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(coordinatesOrLink, locationLabel, accuracyText) },
                modifier = Modifier.testTag("save_iphone_location_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = NavyDeep
                )
            ) {
                Text("Save Location")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
fun EditOwnerProfileDialog(
    currentProfile: OwnerPrivacyProfile,
    errorText: String?,
    onDismiss: () -> Unit,
    onSave: (OwnerPrivacyProfile) -> Unit
) {
    var name by rememberSaveable(currentProfile) { mutableStateOf(currentProfile.name) }
    var lastName by rememberSaveable(currentProfile) { mutableStateOf(currentProfile.lastName) }
    var address by rememberSaveable(currentProfile) { mutableStateOf(currentProfile.address) }
    var contactNumber by rememberSaveable(currentProfile) { mutableStateOf(currentProfile.contactNumber) }
    var facebook by rememberSaveable(currentProfile) { mutableStateOf(currentProfile.facebook) }
    var region by rememberSaveable(currentProfile) { mutableStateOf(currentProfile.region) }
    var country by rememberSaveable(currentProfile) { mutableStateOf(currentProfile.country) }
    var timezone by rememberSaveable(currentProfile) { mutableStateOf(currentProfile.timezone) }
    var gender by rememberSaveable(currentProfile) { mutableStateOf(currentProfile.gender) }
    var isAuthorizedConfirmed by rememberSaveable { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EmeraldPrimary,
        unfocusedBorderColor = NavyBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = EmeraldBright,
        unfocusedLabelColor = TextMuted
    )

    val isEditingExisting = currentProfile.hasAnyData

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = if (isEditingExisting) "Edit Owner Profile" else "Add Owner Profile",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Enter actual Owner details. No placeholder or demo values are generated.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_name_input")
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text("Last Name *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_last_name_input")
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Address *") },
                    singleLine = false,
                    maxLines = 2,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_address_input")
                )
                OutlinedTextField(
                    value = contactNumber,
                    onValueChange = { contactNumber = it },
                    label = { Text("Contact Number *") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("edit_profile_contact_input")
                )

                Text(
                    text = "Optional Details",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldBright
                )

                OutlinedTextField(
                    value = facebook,
                    onValueChange = { facebook = it },
                    label = { Text("Facebook (Optional)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = region,
                    onValueChange = { region = it },
                    label = { Text("Region (Optional)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country (Optional)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = timezone,
                    onValueChange = { timezone = it },
                    label = { Text("Timezone (Optional)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = gender,
                    onValueChange = { gender = it },
                    label = { Text("Gender (Optional)") },
                    singleLine = true,
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = RoseError,
                        modifier = Modifier.testTag("edit_profile_error_text")
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isAuthorizedConfirmed,
                        onCheckedChange = { isAuthorizedConfirmed = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = EmeraldPrimary,
                            uncheckedColor = TextMuted,
                            checkmarkColor = NavyDeep
                        ),
                        modifier = Modifier.testTag("authorize_profile_edit_checkbox")
                    )
                    Text(
                        text = "I confirm I am the Owner saving these details.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        OwnerPrivacyProfile(
                            name = name,
                            lastName = lastName,
                            address = address,
                            contactNumber = contactNumber,
                            facebook = facebook,
                            region = region,
                            country = country,
                            timezone = timezone,
                            gender = gender
                        )
                    )
                },
                enabled = isAuthorizedConfirmed,
                modifier = Modifier.testTag("save_privacy_profile_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = NavyDeep
                )
            ) {
                Text("Save Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
fun OwnerAuthDialog(
    hasOwnerPasscode: Boolean,
    errorText: String?,
    onDismiss: () -> Unit,
    onSetupPasscode: (passcode: String, confirmPasscode: String) -> Unit,
    onUnlockOwner: (passcode: String) -> Unit
) {
    var passcode by rememberSaveable { mutableStateOf("") }
    var confirmPasscode by rememberSaveable { mutableStateOf("") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EmeraldPrimary,
        unfocusedBorderColor = NavyBorder,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedLabelColor = EmeraldBright,
        unfocusedLabelColor = TextMuted
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = if (hasOwnerPasscode) "Unlock Owner Access" else "Set Up Owner Passcode",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (hasOwnerPasscode) {
                        "Enter the Owner passcode to add, edit, or delete the Owner Profile. Authorized users remain View-Only."
                    } else {
                        "Create an Owner passcode (minimum 4 characters). Only the Owner with this passcode can add, edit, or delete profile information."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )

                OutlinedTextField(
                    value = passcode,
                    onValueChange = { passcode = it },
                    label = { Text(if (hasOwnerPasscode) "Owner Passcode" else "New Owner Passcode") },
                    singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("owner_passcode_input")
                )

                if (!hasOwnerPasscode) {
                    OutlinedTextField(
                        value = confirmPasscode,
                        onValueChange = { confirmPasscode = it },
                        label = { Text("Confirm Owner Passcode") },
                        singleLine = true,
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("owner_passcode_confirm_input")
                    )
                }

                if (!errorText.isNullOrBlank()) {
                    Text(
                        text = errorText,
                        style = MaterialTheme.typography.bodySmall,
                        color = RoseError,
                        modifier = Modifier.testTag("owner_auth_error_text")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (hasOwnerPasscode) {
                        onUnlockOwner(passcode)
                    } else {
                        onSetupPasscode(passcode, confirmPasscode)
                    }
                },
                modifier = Modifier.testTag("confirm_owner_auth_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = NavyDeep
                )
            ) {
                Text(if (hasOwnerPasscode) "Unlock Owner" else "Set Passcode & Unlock")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
fun DeleteProfileConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavySurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = "Delete Owner Profile?",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Text(
                text = "This permanently removes the saved Owner Profile information from this device. Only the Owner can perform this action.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmDelete,
                modifier = Modifier.testTag("confirm_delete_profile_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = RoseError,
                    contentColor = TextPrimary
                )
            ) {
                Text("Delete Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}
