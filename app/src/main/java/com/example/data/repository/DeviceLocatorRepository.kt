package com.example.data.repository

import com.example.data.model.RefreshAttemptResult
import com.example.data.model.SearchAreaReference
import com.example.data.remote.NetworkClientFactory
import com.example.data.remote.NominatimApiService
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface DeviceLocatorRepository {
    suspend fun resolveInitialSearchArea(): SearchAreaReference
    suspend fun refreshAuthorizedLocation(currentArea: SearchAreaReference): RefreshAttemptResult
}

class DefaultDeviceLocatorRepository(
    private val nominatimService: NominatimApiService = NetworkClientFactory.nominatimService,
    private val reachabilityProbe: () -> Boolean = { NetworkClientFactory.checkOfficialFindMyReachability() },
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : DeviceLocatorRepository {

    companion object {
        const val REQUESTED_SEARCH_ADDRESS =
            "NEW LAGAO ETTER BAKED BLOCK 2, Tacurong City, Sultan Kudarat, Philippines"

        private val SEARCH_FALLBACK_QUERIES = listOf(
            "NEW LAGAO ETTER BAKED BLOCK 2, Tacurong City, Sultan Kudarat, Philippines",
            "New Lagao, Tacurong City, Sultan Kudarat, Philippines",
            "Tacurong City, Sultan Kudarat, Philippines"
        )

        // Official municipal reference coordinates for Tacurong City, Sultan Kudarat (used strictly as map search area when offline)
        const val TACURONG_REF_LAT = 6.6908
        const val TACURONG_REF_LON = 124.6766
    }

    override suspend fun resolveInitialSearchArea(): SearchAreaReference = withContext(ioDispatcher) {
        for ((index, query) in SEARCH_FALLBACK_QUERIES.withIndex()) {
            try {
                val results = nominatimService.searchAddress(query = query)
                val top = results.firstOrNull()
                if (top != null) {
                    val lat = top.lat.toDoubleOrNull()
                    val lon = top.lon.toDoubleOrNull()
                    if (lat != null && lon != null) {
                        val isExact = index == 0
                        val sourceNote = if (isExact) {
                            "OpenStreetMap Nominatim exact address match"
                        } else {
                            "OpenStreetMap Nominatim municipal boundary (${query.substringBefore(",")})"
                        }
                        return@withContext SearchAreaReference(
                            requestedAddress = REQUESTED_SEARCH_ADDRESS,
                            resolvedDisplayName = top.displayName,
                            latitude = lat,
                            longitude = lon,
                            isExactAddressMatch = isExact,
                            sourceLabel = sourceNote
                        )
                    }
                }
            } catch (_: Exception) {
                // Continue to fallback query or offline reference
            }
        }

        SearchAreaReference(
            requestedAddress = REQUESTED_SEARCH_ADDRESS,
            resolvedDisplayName = "Tacurong City, Sultan Kudarat, Philippines",
            latitude = TACURONG_REF_LAT,
            longitude = TACURONG_REF_LON,
            isExactAddressMatch = false,
            sourceLabel = "Tacurong City Search Area Reference (offline boundary)"
        )
    }

    override suspend fun refreshAuthorizedLocation(
        currentArea: SearchAreaReference
    ): RefreshAttemptResult = withContext(ioDispatcher) {
        val checkedAt = formatTimestamp(System.currentTimeMillis())
        val icloudReachable = reachabilityProbe()
        val updatedArea = if (currentArea.sourceLabel.contains("offline", ignoreCase = true)) {
            resolveInitialSearchArea()
        } else {
            null
        }

        val statusMessage = if (icloudReachable) {
            "Apple Find My (icloud.com/find) is reachable. No authorized third-party API session is paired on Android, so live device coordinates and battery remain unavailable here. Open Official Apple Find My to sign in securely on apple.com/icloud."
        } else {
            "Device cannot be reached. Network connection or Apple Find My portal is currently unreachable. Live location and battery remain unavailable."
        }

        RefreshAttemptResult(
            icloudReachable = icloudReachable,
            checkedAtText = checkedAt,
            statusMessage = statusMessage,
            refreshedSearchArea = updatedArea
        )
    }

    private fun formatTimestamp(millis: Long): String {
        val formatter = SimpleDateFormat("MMM dd, yyyy • hh:mm:ss a", Locale.getDefault())
        return formatter.format(Date(millis))
    }
}
