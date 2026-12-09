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

data class VerifiedLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float?,
    val addressLabel: String,
    val updatedAtFormatted: String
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
    val statusExplanation: String = "Awaiting authorized Apple Find My verification. Live coordinates, battery percentage, and online status are shown only when verified."
)

data class RefreshAttemptResult(
    val icloudReachable: Boolean,
    val checkedAtText: String,
    val statusMessage: String,
    val refreshedSearchArea: SearchAreaReference?
)
