package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val displayName: String,
    val passwordHash: String,
    val salt: String,
    val avatarUri: String? = null,
    val city: String = "Jakarta",
    val latitude: Double = -6.2088,
    val longitude: Double = 106.8456,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "prayer_streaks",
    indices = [
        Index(value = ["userId", "dateIso", "prayerName"], unique = true),
        Index(value = ["userId", "dateIso"])
    ]
)
data class PrayerStreakEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val dateIso: String, // yyyy-MM-dd
    val prayerName: String, // SUBUH, ZUHUR, ASAR, MAGRIB, ISYA
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "worship_logs",
    indices = [Index(value = ["userId", "dateIso"])]
)
data class WorshipLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val dateIso: String,
    val category: String, // QURAN, ZIKIR, SEDEKAH, PUASA_SUNAH, SALAT_SUNAH
    val title: String,
    val valueInt: Int,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "worship_targets",
    indices = [Index(value = ["userId"])]
)
data class WorshipTargetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val title: String,
    val category: String,
    val targetCount: Int,
    val currentCount: Int = 0,
    val dateIso: String
)

@Entity(
    tableName = "bookmarks",
    indices = [Index(value = ["userId", "type", "refId"], unique = true)]
)
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val type: String, // QURAN, HADITH, DOA, ARTICLE
    val refId: String,
    val title: String,
    val subtitle: String,
    val arabicText: String = "",
    val translation: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "last_read_quran")
data class LastReadQuranEntity(
    @PrimaryKey val userId: String,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "tasbih_history",
    indices = [Index(value = ["userId", "completedAtMillis"])]
)
data class TasbihHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val dhikrTitle: String,
    val dhikrArabic: String,
    val count: Int,
    val target: Int,
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val surahNumber: Int,
    val versesJson: String,
    val tafsirJson: String? = null,
    val cachedAtMillis: Long = System.currentTimeMillis()
)
