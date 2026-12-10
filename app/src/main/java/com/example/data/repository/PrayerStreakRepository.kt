package com.example.data.repository

import com.example.data.local.PrayerStreakDao
import com.example.data.local.PrayerStreakEntity
import com.example.domain.HijriCalendarHelper
import com.example.domain.PrayerName
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Calendar
import java.util.Date

data class DayPrayerBar(
    val dateIso: String,
    val label: String,
    val count: Int // 0..5
)

data class PrayerStreakStats(
    val todayDateIso: String = "",
    val todayCount: Int = 0, // 0..5
    val completedToday: Set<PrayerName> = emptySet(),
    val completedTimestampsToday: Map<PrayerName, Long> = emptyMap(),
    val totalAccumulatedPrayers: Int = 0,
    val last7Days: List<DayPrayerBar> = emptyList(),
    val monthlyCompletedCount: Int = 0,
    val monthlyPossibleCount: Int = 150,
    val yearlyCompletedCount: Int = 0,
    val completedDatesMap: Map<String, Int> = emptyMap() // dateIso -> count (0..5)
)

sealed interface MarkPrayerResult {
    data class Marked(val prayer: PrayerName, val newTodayCount: Int) : MarkPrayerResult
    data class AlreadyMarked(val prayer: PrayerName) : MarkPrayerResult
}

class PrayerStreakRepository(
    private val dao: PrayerStreakDao
) {
    fun observeStreakStats(userId: String): Flow<PrayerStreakStats> {
        val todayIso = HijriCalendarHelper.formatIsoDate(Date())
        return combine(
            dao.observeAllForUser(userId),
            dao.observeTotalCount(userId)
        ) { allEntries, totalCount ->
            val currentTodayIso = HijriCalendarHelper.formatIsoDate(Date())
            val todayEntries = allEntries.filter { it.dateIso == currentTodayIso }
            val completedSet = todayEntries.mapNotNull { entry ->
                runCatching { PrayerName.valueOf(entry.prayerName) }.getOrNull()
            }.toSet()
            val timestampsMap = todayEntries.mapNotNull { entry ->
                runCatching { PrayerName.valueOf(entry.prayerName) to entry.completedAtMillis }.getOrNull()
            }.toMap()

            val byDate = allEntries.groupBy { it.dateIso }.mapValues { (_, list) ->
                list.map { it.prayerName }.distinct().size.coerceAtMost(5)
            }

            // Build last 7 days bar chart
            val cal = Calendar.getInstance()
            val dayNames = arrayOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
            val last7 = (6 downTo 0).map { offset ->
                val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
                val iso = HijriCalendarHelper.formatIsoDate(c.time)
                val dowLabel = dayNames[c.get(Calendar.DAY_OF_WEEK) - 1]
                DayPrayerBar(
                    dateIso = iso,
                    label = if (offset == 0) "Hari Ini" else dowLabel,
                    count = byDate[iso] ?: 0
                )
            }

            val monthPrefix = currentTodayIso.substring(0, 7) // yyyy-MM
            val yearPrefix = currentTodayIso.substring(0, 4) // yyyy
            val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

            val monthlyCount = byDate.filterKeys { it.startsWith(monthPrefix) }.values.sum()
            val yearlyCount = byDate.filterKeys { it.startsWith(yearPrefix) }.values.sum()

            PrayerStreakStats(
                todayDateIso = currentTodayIso,
                todayCount = completedSet.size.coerceAtMost(5),
                completedToday = completedSet,
                completedTimestampsToday = timestampsMap,
                totalAccumulatedPrayers = totalCount,
                last7Days = last7,
                monthlyCompletedCount = monthlyCount,
                monthlyPossibleCount = daysInMonth * 5,
                yearlyCompletedCount = yearlyCount,
                completedDatesMap = byDate
            )
        }
    }

    /**
     * Marks a single obligatory prayer completed for today's date.
     * Enforces: 1 prayer = +1 streak, max 5/day, no duplicate marking on the same date.
     */
    suspend fun markPrayerCompleted(userId: String, prayer: PrayerName): MarkPrayerResult {
        val todayIso = HijriCalendarHelper.formatIsoDate(Date())
        if (dao.exists(userId, todayIso, prayer.name)) {
            return MarkPrayerResult.AlreadyMarked(prayer)
        }
        val rowId = dao.insertIgnore(
            PrayerStreakEntity(
                userId = userId,
                dateIso = todayIso,
                prayerName = prayer.name,
                completedAtMillis = System.currentTimeMillis()
            )
        )
        if (rowId == -1L) {
            return MarkPrayerResult.AlreadyMarked(prayer)
        }
        val todayEntries = dao.getAllForUserOnce(userId).count { it.dateIso == todayIso }
        return MarkPrayerResult.Marked(prayer, todayEntries.coerceAtMost(5))
    }

    suspend fun exportUserStreaks(userId: String): List<PrayerStreakEntity> =
        dao.getAllForUserOnce(userId)
}
