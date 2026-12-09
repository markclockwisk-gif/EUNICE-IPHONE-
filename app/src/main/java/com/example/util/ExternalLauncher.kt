package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.ui.graphics.toArgb
import com.example.data.remote.NetworkClientFactory
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.NavyDeep

object ExternalLauncher {
    fun openOfficialAppleFindMy(context: Context): Boolean {
        val uri = Uri.parse(NetworkClientFactory.OFFICIAL_FIND_MY_URL)
        return try {
            val colorParams = CustomTabColorSchemeParams.Builder()
                .setToolbarColor(NavyDeep.toArgb())
                .setNavigationBarColor(NavyDeep.toArgb())
                .setSecondaryToolbarColor(EmeraldPrimary.toArgb())
                .build()

            val customTabsIntent = CustomTabsIntent.Builder()
                .setDefaultColorSchemeParams(colorParams)
                .setShowTitle(true)
                .setUrlBarHidingEnabled(false)
                .build()

            customTabsIntent.launchUrl(context, uri)
            true
        } catch (_: Exception) {
            try {
                val browserIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(browserIntent)
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun openSearchAreaInExternalMaps(
        context: Context,
        latitude: Double,
        longitude: Double,
        label: String
    ): Boolean {
        val encodedLabel = Uri.encode(label)
        val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
        return try {
            val intent = Intent(Intent.ACTION_VIEW, geoUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            val osmUri = Uri.parse("https://www.openstreetmap.org/?mlat=$latitude&mlon=$longitude#map=15/$latitude/$longitude")
            try {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, osmUri).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
                true
            } catch (_: Exception) {
                false
            }
        }
    }
}
