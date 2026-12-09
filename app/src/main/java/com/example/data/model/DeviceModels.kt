package com.example.data.model

enum class DeviceConnectionStatus {
    UNAVAILABLE,
    CHECKING,
    VERIFIED_ONLINE,
    VERIFIED_OFFLINE
}

enum class MapStyleMode {
    NIGHT_NAVY,
    STANDARD_OSM
}

enum class ProfileAccessRole {
    OWNER,
    AUTHORIZED_VIEWER
}

data class OwnerPrivacyProfile(
    val name: String = "",
    val lastName: String = "",
    val address: String = "",
    val contactNumber: String = "",
    val facebook: String = "",
    val region: String = "",
    val country: String = "",
    val timezone: String = "",
    val gender: String = "",
    val updatedAtFormatted: String = ""
) {
    val hasAnyData: Boolean
        get() = name.isNotBlank() ||
            lastName.isNotBlank() ||
            address.isNotBlank() ||
            contactNumber.isNotBlank() ||
            facebook.isNotBlank() ||
            region.isNotBlank() ||
            country.isNotBlank() ||
            timezone.isNotBlank() ||
            gender.isNotBlank()

    val hasRequiredFields: Boolean
        get() = name.isNotBlank() &&
            lastName.isNotBlank() &&
            address.isNotBlank() &&
            contactNumber.isNotBlank()
}

data class VerifiedLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float?,
    val addressLabel: String,
    val updatedAtFormatted: String,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val isLive: Boolean = false
)

data class SearchAreaReference(
    val requestedAddress: String,
    val resolvedDisplayName: String,
    val latitude: Double,
    val longitude: Double,
    val isExactAddressMatch: Boolean,
    val sourceLabel: String
)

data class DeviceTelemetry(
    val deviceName: String = "iPhone 11 Pro Max",
    val modelIdentifier: String = "iPhone 11 Pro Max (A2161 / A2218)",
    val targetStorageCapacity: String = "256 GB",
    val verifiedStorageCapacity: String? = null,
    val verifiedBatteryPercent: Int? = null,
    val connectionStatus: DeviceConnectionStatus = DeviceConnectionStatus.UNAVAILABLE,
    val verifiedLocation: VerifiedLocation? = null,
    val lastLocationUpdateText: String? = null,
    val lastRefreshCheckText: String? = null,
    val icloudPortalReachable: Boolean? = null,
    val statusExplanation: String = "Awaiting authorized Apple Find My verification or shared iPhone location. Live coordinates are never invented."
)

data class RefreshAttemptResult(
    val icloudReachable: Boolean,
    val checkedAtText: String,
    val statusMessage: String,
    val refreshedSearchArea: SearchAreaReference?
)
