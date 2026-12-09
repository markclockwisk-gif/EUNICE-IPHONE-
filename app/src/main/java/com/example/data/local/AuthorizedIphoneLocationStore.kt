package com.example.data.local

import android.content.Context
import com.example.data.model.VerifiedLocation

interface AuthorizedIphoneLocationStore {
    fun loadSavedLocation(): VerifiedLocation?
    fun saveAuthorizedLocation(location: VerifiedLocation)
    fun clearAuthorizedLocation()
}

class SharedPrefsAuthorizedIphoneStore(
    context: Context
) : AuthorizedIphoneLocationStore {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun loadSavedLocation(): VerifiedLocation? {
        if (!prefs.contains(KEY_LAT) || !prefs.contains(KEY_LON)) return null
        val lat = Double.fromBits(prefs.getLong(KEY_LAT, 0L))
        val lon = Double.fromBits(prefs.getLong(KEY_LON, 0L))
        val hasAcc = prefs.contains(KEY_ACC)
        val accuracy = if (hasAcc) prefs.getFloat(KEY_ACC, 0f) else null
        val address = prefs.getString(KEY_LABEL, null) ?: "Authorized iPhone Share"
        val updatedAtFormatted = prefs.getString(KEY_UPDATED_TEXT, null) ?: "Saved"
        val updatedAtMillis = prefs.getLong(KEY_UPDATED_MILLIS, 0L)
        return VerifiedLocation(
            latitude = lat,
            longitude = lon,
            accuracyMeters = accuracy,
            addressLabel = address,
            updatedAtFormatted = updatedAtFormatted,
            updatedAtMillis = updatedAtMillis,
            isLive = false
        )
    }

    override fun saveAuthorizedLocation(location: VerifiedLocation) {
        prefs.edit().apply {
            putLong(KEY_LAT, location.latitude.toRawBits())
            putLong(KEY_LON, location.longitude.toRawBits())
            if (location.accuracyMeters != null) {
                putFloat(KEY_ACC, location.accuracyMeters)
            } else {
                remove(KEY_ACC)
            }
            putString(KEY_LABEL, location.addressLabel)
            putString(KEY_UPDATED_TEXT, location.updatedAtFormatted)
            putLong(KEY_UPDATED_MILLIS, location.updatedAtMillis)
            apply()
        }
    }

    override fun clearAuthorizedLocation() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val PREFS_NAME = "eunice_authorized_iphone_prefs"
        const val KEY_LAT = "iphone_lat_bits"
        const val KEY_LON = "iphone_lon_bits"
        const val KEY_ACC = "iphone_acc"
        const val KEY_LABEL = "iphone_label"
        const val KEY_UPDATED_TEXT = "iphone_updated_text"
        const val KEY_UPDATED_MILLIS = "iphone_updated_millis"
    }
}
