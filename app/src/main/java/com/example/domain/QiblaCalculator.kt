package com.example.domain

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object QiblaCalculator {
    // Coordinates of Ka'bah in Masjid al-Haram, Makkah
    const val KAABA_LAT = 21.422487
    const val KAABA_LON = 39.826206

    /**
     * Returns Qibla bearing in degrees clockwise from true North [0, 360).
     */
    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lon1 = Math.toRadians(longitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val lon2 = Math.toRadians(KAABA_LON)

        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        val bearingRad = atan2(y, x)
        val bearingDeg = Math.toDegrees(bearingRad)
        return (bearingDeg + 360.0) % 360.0
    }

    /**
     * Haversine great-circle distance in kilometers from user's location to Ka'bah.
     */
    fun calculateDistanceKm(latitude: Double, longitude: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLon = Math.toRadians(KAABA_LON - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun compassDirectionLabel(bearing: Double): String {
        val normalized = ((bearing % 360.0) + 360.0) % 360.0
        return when {
            normalized < 22.5 || normalized >= 337.5 -> "Utara"
            normalized < 67.5 -> "Timur Laut"
            normalized < 112.5 -> "Timur"
            normalized < 157.5 -> "Tenggara"
            normalized < 202.5 -> "Selatan"
            normalized < 247.5 -> "Barat Daya"
            normalized < 292.5 -> "Barat"
            else -> "Barat Laut"
        }
    }
}
