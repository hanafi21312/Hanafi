package com.example.data.repository

import com.example.data.local.TasbihDao
import com.example.data.local.TasbihHistoryEntity
import com.example.data.local.WorshipDao
import com.example.data.local.WorshipLogEntity
import com.example.data.local.WorshipTargetEntity
import com.example.domain.HijriCalendarHelper
import kotlinx.coroutines.flow.Flow
import java.util.Date

enum class WorshipCategory(val label: String, val unit: String) {
    QURAN("Membaca Al-Qur'an", "halaman"),
    ZIKIR("Zikir Harian", "kali"),
    SEDEKAH("Sedekah", "kali"),
    PUASA_SUNAH("Puasa Sunah", "hari"),
    SALAT_SUNAH("Salat Sunah", "rakaat")
}

class WorshipTrackerRepository(
    private val worshipDao: WorshipDao,
    private val tasbihDao: TasbihDao
) {
    fun observeLogs(userId: String): Flow<List<WorshipLogEntity>> = worshipDao.observeLogs(userId)

    fun observeTargets(userId: String): Flow<List<WorshipTargetEntity>> = worshipDao.observeTargets(userId)

    fun observeTasbihHistory(userId: String): Flow<List<TasbihHistoryEntity>> = tasbihDao.observeHistory(userId)

    suspend fun logWorship(
        userId: String,
        category: WorshipCategory,
        title: String,
        valueInt: Int,
        note: String = ""
    ) {
        val todayIso = HijriCalendarHelper.formatIsoDate(Date())
        worshipDao.insertLog(
            WorshipLogEntity(
                userId = userId,
                dateIso = todayIso,
                category = category.name,
                title = title.trim().ifBlank { category.label },
                valueInt = valueInt.coerceAtLeast(1),
                note = note.trim()
            )
        )
    }

    suspend fun deleteLog(id: Long, userId: String) {
        worshipDao.deleteLog(id, userId)
    }

    suspend fun addTarget(
        userId: String,
        title: String,
        category: WorshipCategory,
        targetCount: Int
    ) {
        val todayIso = HijriCalendarHelper.formatIsoDate(Date())
        worshipDao.insertTarget(
            WorshipTargetEntity(
                userId = userId,
                title = title.trim(),
                category = category.name,
                targetCount = targetCount.coerceAtLeast(1),
                currentCount = 0,
                dateIso = todayIso
            )
        )
    }

    suspend fun incrementTarget(target: WorshipTargetEntity) {
        val next = (target.currentCount + 1).coerceAtMost(target.targetCount)
        worshipDao.updateTargetProgress(target.id, target.userId, next)
    }

    suspend fun deleteTarget(id: Long, userId: String) {
        worshipDao.deleteTarget(id, userId)
    }

    suspend fun saveTasbihSession(
        userId: String,
        dhikrTitle: String,
        dhikrArabic: String,
        count: Int,
        target: Int
    ) {
        if (count <= 0) return
        tasbihDao.insert(
            TasbihHistoryEntity(
                userId = userId,
                dhikrTitle = dhikrTitle,
                dhikrArabic = dhikrArabic,
                count = count,
                target = target
            )
        )
    }
}
