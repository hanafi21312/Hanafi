package com.example.domain

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class PrayerCalcMethod(
    val displayName: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaFixedMinutes: Int? = null
) {
    KEMENAG("Kemenag RI (20° / 18°)", 20.0, 18.0),
    MWL("Muslim World League (18° / 17°)", 18.0, 17.0),
    ISNA("ISNA Amerika Utara (15° / 15°)", 15.0, 15.0),
    UMM_AL_QURA("Umm Al-Qura Makkah (18.5° / 90m)", 18.5, 0.0, 90),
    EGYPTIAN("Mesir (19.5° / 17.5°)", 19.5, 17.5),
    KARACHI("Karachi (18° / 18°)", 18.0, 18.0)
}

enum class AsarMadhhab(val displayName: String, val shadowFactor: Double) {
    SYAFII("Syafi'i, Maliki, Hanbali (Jumhur)", 1.0),
    HANAFI("Hanafi", 2.0)
}

enum class PrayerName(val label: String, val order: Int) {
    SUBUH("Subuh", 0),
    ZUHUR("Zuhur", 1),
    ASAR("Asar", 2),
    MAGRIB("Magrib", 3),
    ISYA("Isya", 4)
}

data class DailyPrayerSchedule(
    val dateLabel: String,
    val imsakMinutes: Int,
    val subuhMinutes: Int,
    val terbitMinutes: Int,
    val zuhurMinutes: Int,
    val asarMinutes: Int,
    val magribMinutes: Int,
    val isyaMinutes: Int
) {
    fun formatTime(minutesFromMidnight: Int): String {
        val normalized = ((minutesFromMidnight % 1440) + 1440) % 1440
        val h = normalized / 60
        val m = normalized % 60
        return "%02d:%02d".format(h, m)
    }

    fun wajibTimes(): List<Pair<PrayerName, Int>> = listOf(
        PrayerName.SUBUH to subuhMinutes,
        PrayerName.ZUHUR to zuhurMinutes,
        PrayerName.ASAR to asarMinutes,
        PrayerName.MAGRIB to magribMinutes,
        PrayerName.ISYA to isyaMinutes
    )
}

data class IndonesianCity(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneOffsetHours: Double
)

object PrayerTimeCalculator {
    val presetCities: List<IndonesianCity> = listOf(
        IndonesianCity("Jakarta", -6.2088, 106.8456, 7.0),
        IndonesianCity("Bandung", -6.9175, 107.6191, 7.0),
        IndonesianCity("Surabaya", -7.2575, 112.7521, 7.0),
        IndonesianCity("Yogyakarta", -7.7956, 110.3695, 7.0),
        IndonesianCity("Semarang", -6.9667, 110.4167, 7.0),
        IndonesianCity("Medan", 3.5952, 98.6722, 7.0),
        IndonesianCity("Palembang", -2.9761, 104.7754, 7.0),
        IndonesianCity("Banda Aceh", 5.5483, 95.3238, 7.0),
        IndonesianCity("Padang", -0.9471, 100.4172, 7.0),
        IndonesianCity("Makassar", -5.1477, 119.4327, 8.0),
        IndonesianCity("Balikpapan", -1.2379, 116.8529, 8.0),
        IndonesianCity("Denpasar", -8.6705, 115.2126, 8.0),
        IndonesianCity("Mataram", -8.5833, 116.1167, 8.0),
        IndonesianCity("Pontianak", -0.0263, 109.3425, 7.0),
        IndonesianCity("Jayapura", -2.5916, 140.6690, 9.0),
        IndonesianCity("Ambon", -3.6954, 128.1814, 9.0),
        IndonesianCity("Makkah", 21.4225, 39.8262, 3.0),
        IndonesianCity("Madinah", 24.4672, 39.6111, 3.0),
        IndonesianCity("Kuala Lumpur", 3.1390, 101.6869, 8.0),
        IndonesianCity("Singapura", 1.3521, 103.8198, 8.0)
    )

    fun calculate(
        year: Int,
        month: Int, // 1..12
        day: Int,
        latitude: Double,
        longitude: Double,
        timezoneHours: Double,
        method: PrayerCalcMethod = PrayerCalcMethod.KEMENAG,
        madhhab: AsarMadhhab = AsarMadhhab.SYAFII
    ): DailyPrayerSchedule {
        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)

        var fajr = 5.0
        var sunrise = 6.0
        var dhuhr = 12.0
        var asr = 15.0
        var maghrib = 18.0
        var isha = 19.5

        // Two-pass iterative refinement for solar position at each prayer's approximate time
        for (pass in 0..1) {
            fajr = sunAngleTime(jd + fajr / 24.0, latitude, method.fajrAngle, isMorning = true)
            sunrise = sunAngleTime(jd + sunrise / 24.0, latitude, 0.833, isMorning = true)
            dhuhr = midDay(jd + dhuhr / 24.0)
            asr = asrTime(jd + asr / 24.0, latitude, madhhab.shadowFactor)
            maghrib = sunAngleTime(jd + maghrib / 24.0, latitude, 0.833, isMorning = false)
            isha = if (method.ishaFixedMinutes != null) {
                maghrib + method.ishaFixedMinutes / 60.0
            } else {
                sunAngleTime(jd + isha / 24.0, latitude, method.ishaAngle, isMorning = false)
            }
        }

        val shift = timezoneHours - longitude / 15.0
        // Kemenag RI adds 2 minutes ihtiyat (precaution) for safety margin
        val ihtiyatMin = if (method == PrayerCalcMethod.KEMENAG) 2 else 0

        val subuhMin = hoursToMinutes(fajr + shift) + ihtiyatMin
        val terbitMin = hoursToMinutes(sunrise + shift)
        val zuhurMin = hoursToMinutes(dhuhr + shift) + ihtiyatMin
        val asarMin = hoursToMinutes(asr + shift) + ihtiyatMin
        val magribMin = hoursToMinutes(maghrib + shift) + ihtiyatMin
        val isyaMin = hoursToMinutes(isha + shift) + ihtiyatMin
        val imsakMin = subuhMin - 10

        val dateLabel = "%02d/%02d/%04d".format(day, month, year)
        return DailyPrayerSchedule(
            dateLabel = dateLabel,
            imsakMinutes = imsakMin,
            subuhMinutes = subuhMin,
            terbitMinutes = terbitMin,
            zuhurMinutes = zuhurMin,
            asarMinutes = asarMin,
            magribMinutes = magribMin,
            isyaMinutes = isyaMin
        )
    }

    fun calculateMonthly(
        year: Int,
        month: Int,
        latitude: Double,
        longitude: Double,
        timezoneHours: Double,
        method: PrayerCalcMethod,
        madhhab: AsarMadhhab
    ): List<DailyPrayerSchedule> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val days = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..days).map { d ->
            calculate(year, month, d, latitude, longitude, timezoneHours, method, madhhab)
        }
    }

    fun defaultTimezoneOffsetHours(): Double {
        val tz = TimeZone.getDefault()
        return tz.getOffset(System.currentTimeMillis()) / 3_600_000.0
    }

    private fun hoursToMinutes(hours: Double): Int {
        val fixed = fixHour(hours)
        return kotlin.math.round(fixed * 60.0).toInt()
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private data class SunPosition(val declination: Double, val equationOfTime: Double)

    private fun sunPosition(jd: Double): SunPosition {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = datan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = dasin(dsin(e) * dsin(l))
        return SunPosition(decl, eqt)
    }

    private fun midDay(jd: Double): Double {
        val eqt = sunPosition(jd).equationOfTime
        return fixHour(12.0 - eqt)
    }

    private fun sunAngleTime(jd: Double, lat: Double, angle: Double, isMorning: Boolean): Double {
        val decl = sunPosition(jd).declination
        val noon = midDay(jd)
        val num = -dsin(angle) - dsin(decl) * dsin(lat)
        val den = dcos(decl) * dcos(lat)
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        val t = (1.0 / 15.0) * dacos(ratio)
        return noon + if (isMorning) -t else t
    }

    private fun asrTime(jd: Double, lat: Double, factor: Double): Double {
        val decl = sunPosition(jd).declination
        val angle = -datan(1.0 / (factor + dtan(abs(lat - decl))))
        // Note: angle is negative elevation -> depression angle is -angle, so sunAngleTime takes -angle?
        // Using standard formula: sin(altitude) where altitude = arccot(factor + tan(|lat - decl|))
        val noon = midDay(jd)
        val alt = datan(1.0 / (factor + dtan(abs(lat - decl))))
        val ratio = ((dsin(alt) - dsin(decl) * dsin(lat)) / (dcos(decl) * dcos(lat))).coerceIn(-1.0, 1.0)
        val t = (1.0 / 15.0) * dacos(ratio)
        return noon + t
    }

    private fun dtr(d: Double) = d * PI / 180.0
    private fun rtd(r: Double) = r * 180.0 / PI
    private fun dsin(d: Double) = sin(dtr(d))
    private fun dcos(d: Double) = cos(dtr(d))
    private fun dtan(d: Double) = tan(dtr(d))
    private fun dasin(x: Double) = rtd(asin(x))
    private fun dacos(x: Double) = rtd(acos(x))
    private fun datan(x: Double) = rtd(atan(x))
    private fun datan2(y: Double, x: Double) = rtd(atan2(y, x))
    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double): Double = a - 24.0 * floor(a / 24.0)
}
