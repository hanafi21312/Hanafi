package com.example.domain

import android.icu.util.IslamicCalendar
import android.icu.util.ULocale
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HijriDateInfo(
    val day: Int,
    val month: Int, // 1..12
    val monthName: String,
    val year: Int,
    val formatted: String
)

data class IslamicHoliday(
    val title: String,
    val hijriDay: Int,
    val hijriMonth: Int,
    val description: String,
    val isMajorHoliday: Boolean = true
)

data class CalendarDayCell(
    val gregorianDay: Int,
    val gregorianMonth: Int,
    val gregorianYear: Int,
    val hijri: HijriDateInfo,
    val isToday: Boolean,
    val isSeninKamis: Boolean,
    val isAyyamulBidh: Boolean,
    val holiday: IslamicHoliday?
)

object HijriCalendarHelper {
    val hijriMonthNames = listOf(
        "Muharam",
        "Safar",
        "Rabiulawal",
        "Rabiulakhir",
        "Jumadilawal",
        "Jumadilakhir",
        "Rajab",
        "Syakban",
        "Ramadan",
        "Syawal",
        "Zulkaidah",
        "Zulhijah"
    )

    val importantHolidays: List<IslamicHoliday> = listOf(
        IslamicHoliday("Tahun Baru Islam 1 Muharam", 1, 1, "Awal tahun penanggalan Hijriah dan momentum hijrah menuju kebaikan."),
        IslamicHoliday("Puasa Tasu'a", 9, 1, "Puasa sunah sehari sebelum Asyura yang dianjurkan Rasulullah SAW.", isMajorHoliday = false),
        IslamicHoliday("Hari Asyura", 10, 1, "Puasa sunah Asyura yang menghapus dosa setahun yang lalu (HR. Muslim).", isMajorHoliday = false),
        IslamicHoliday("Maulid Nabi Muhammad SAW", 12, 3, "Peringatan kelahiran Baginda Nabi Muhammad SAW sebagai rahmat bagi semesta alam."),
        IslamicHoliday("Isra Mikraj Nabi Muhammad SAW", 27, 7, "Peristiwa agung perjalanan malam dan turunnya perintah salat lima waktu."),
        IslamicHoliday("Nisfu Syakban", 15, 8, "Pertengahan bulan Syakban, momentum memperbanyak istighfar dan amal kebaikan.", isMajorHoliday = false),
        IslamicHoliday("Awal Bulan Ramadan", 1, 9, "Permulaan bulan suci Ramadan dan dimulainya ibadah puasa wajib."),
        IslamicHoliday("Nuzulul Qur'an", 17, 9, "Peringatan turunnya wahyu pertama Al-Qur'an kepada Nabi Muhammad SAW."),
        IslamicHoliday("10 Malam Terakhir & Lailatul Qadar", 21, 9, "Malam-malam ganjil penuh kemuliaan yang lebih baik dari seribu bulan.", isMajorHoliday = false),
        IslamicHoliday("Hari Raya Idulfitri", 1, 10, "Hari kemenangan setelah menunaikan puasa Ramadan selama sebulan penuh."),
        IslamicHoliday("Puasa Sunah 6 Hari Syawal", 2, 10, "Berpuasa 6 hari di bulan Syawal pahalanya seperti berpuasa setahun penuh (HR. Muslim).", isMajorHoliday = false),
        IslamicHoliday("Hari Arafah", 9, 12, "Puasa sunah Arafah bagi yang tidak berhaji, menghapus dosa setahun lalu & akan datang.", isMajorHoliday = false),
        IslamicHoliday("Hari Raya Iduladha", 10, 12, "Hari raya kurban dan puncak ibadah haji di Tanah Suci."),
        IslamicHoliday("Hari Tasyrik", 11, 12, "Hari-hari mulia (11, 12, 13 Zulhijah) untuk menyembelih kurban dan berzikir; diharamkan berpuasa.", isMajorHoliday = false)
    )

    fun toHijri(date: Date = Date()): HijriDateInfo {
        val cal = IslamicCalendar(ULocale("en@calendar=islamic-umalqura"))
        cal.time = date
        val day = cal.get(IslamicCalendar.DAY_OF_MONTH)
        val monthIdx = cal.get(IslamicCalendar.MONTH).coerceIn(0, 11)
        val year = cal.get(IslamicCalendar.YEAR)
        val monthName = hijriMonthNames[monthIdx]
        return HijriDateInfo(
            day = day,
            month = monthIdx + 1,
            monthName = monthName,
            year = year,
            formatted = "$day $monthName $year H"
        )
    }

    fun formatGregorianIndonesian(date: Date = Date()): String {
        val localeId = Locale("id", "ID")
        val sdf = SimpleDateFormat("EEEE, d MMMM yyyy", localeId)
        return sdf.format(date)
    }

    fun formatIsoDate(date: Date = Date()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(date)
    }

    fun timeGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..10 -> "Assalamu'alaikum, Selamat Pagi"
            in 11..14 -> "Assalamu'alaikum, Selamat Siang"
            in 15..17 -> "Assalamu'alaikum, Selamat Sore"
            else -> "Assalamu'alaikum, Selamat Malam"
        }
    }

    fun buildMonthGrid(year: Int, month1to12: Int): List<CalendarDayCell> {
        val todayCal = Calendar.getInstance()
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month1to12 - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 12)
        }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..maxDay).map { day ->
            cal.set(Calendar.DAY_OF_MONTH, day)
            val dow = cal.get(Calendar.DAY_OF_WEEK)
            val hijri = toHijri(cal.time)
            val isToday = todayCal.get(Calendar.YEAR) == year &&
                todayCal.get(Calendar.MONTH) == (month1to12 - 1) &&
                todayCal.get(Calendar.DAY_OF_MONTH) == day
            val isSeninKamis = (dow == Calendar.MONDAY || dow == Calendar.THURSDAY) &&
                hijri.month != 9 &&
                !(hijri.month == 10 && hijri.day == 1) &&
                !(hijri.month == 12 && hijri.day in 10..13)
            val isAyyamulBidh = hijri.day in 13..15 && hijri.month != 9 && !(hijri.month == 12 && hijri.day == 13)
            val holiday = importantHolidays.firstOrNull { it.hijriMonth == hijri.month && it.hijriDay == hijri.day }
            CalendarDayCell(
                gregorianDay = day,
                gregorianMonth = month1to12,
                gregorianYear = year,
                hijri = hijri,
                isToday = isToday,
                isSeninKamis = isSeninKamis,
                isAyyamulBidh = isAyyamulBidh,
                holiday = holiday
            )
        }
    }
}
