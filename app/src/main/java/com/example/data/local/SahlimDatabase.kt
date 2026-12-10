package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        PrayerStreakEntity::class,
        WorshipLogEntity::class,
        WorshipTargetEntity::class,
        BookmarkEntity::class,
        LastReadQuranEntity::class,
        TasbihHistoryEntity::class,
        CachedSurahEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SahlimDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun prayerStreakDao(): PrayerStreakDao
    abstract fun worshipDao(): WorshipDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun tasbihDao(): TasbihDao
    abstract fun quranCacheDao(): QuranCacheDao

    companion object {
        @Volatile
        private var INSTANCE: SahlimDatabase? = null

        fun getInstance(context: Context): SahlimDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SahlimDatabase::class.java,
                    "sahlim_database.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
