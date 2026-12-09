package com.example.util

data class ParsedCoordinates(
    val latitude: Double,
    val longitude: Double
)

object LocationShareParser {
    private val coordinateRegex = Regex("""(-?\d{1,3}(?:\.\d+)?)\s*,\s*(-?\d{1,3}(?:\.\d+)?)""")

    fun parse(rawInput: String): ParsedCoordinates? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null

        // Match Apple Maps (?ll=lat,lon / &sll=lat,lon), Google Maps (?q=lat,lon / @lat,lon), geo:lat,lon, or plain "lat, lon"
        val prioritizedPatterns = listOf(
            Regex("""(?:ll|sll|q|query)=([+-]?\d{1,3}(?:\.\d+)?),([+-]?\d{1,3}(?:\.\d+)?)"""),
            Regex("""@([+-]?\d{1,3}(?:\.\d+)?),([+-]?\d{1,3}(?:\.\d+)?)"""),
            Regex("""geo:([+-]?\d{1,3}(?:\.\d+)?),([+-]?\d{1,3}(?:\.\d+)?)"""),
            coordinateRegex
        )

        for (pattern in prioritizedPatterns) {
            val match = pattern.find(trimmed) ?: continue
            val lat = match.groupValues[1].toDoubleOrNull() ?: continue
            val lon = match.groupValues[2].toDoubleOrNull() ?: continue
            if (isValidCoordinate(lat, lon)) {
                return ParsedCoordinates(latitude = lat, longitude = lon)
            }
        }
        return null
    }

    fun isValidCoordinate(lat: Double, lon: Double): Boolean {
        return !lat.isNaN() && !lon.isNaN() &&
            lat in -90.0..90.0 &&
            lon in -180.0..180.0 &&
            !(lat == 0.0 && lon == 0.0)
    }
}
