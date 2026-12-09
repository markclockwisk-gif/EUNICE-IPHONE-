package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class NominatimPlaceDto(
    @Json(name = "lat") val lat: String,
    @Json(name = "lon") val lon: String,
    @Json(name = "display_name") val displayName: String,
    @Json(name = "type") val type: String? = null
)

interface NominatimApiService {
    @GET("search")
    suspend fun searchAddress(
        @Query("q") query: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 1,
        @Query("countrycodes") countryCodes: String = "ph"
    ): List<NominatimPlaceDto>
}

object NetworkClientFactory {
    private const val NOMINATIM_BASE_URL = "https://nominatim.openstreetmap.org/"
    const val OFFICIAL_FIND_MY_URL = "https://www.icloud.com/find"

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "EuniceFindDevice-Android/1.0")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            .build()
    }

    val nominatimService: NominatimApiService by lazy {
        Retrofit.Builder()
            .baseUrl(NOMINATIM_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(NominatimApiService::class.java)
    }

    fun checkOfficialFindMyReachability(): Boolean {
        return try {
            val request = Request.Builder()
                .url(OFFICIAL_FIND_MY_URL)
                .head()
                .build()
            okHttpClient.newCall(request).execute().use { response ->
                response.code in 200..399
            }
        } catch (_: Exception) {
            false
        }
    }
}
