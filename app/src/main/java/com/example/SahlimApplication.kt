package com.example

import android.app.Application
import com.example.audio.QuranAudioPlayer
import com.example.data.local.SahlimDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.network.NetworkModule
import com.example.data.repository.AiRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.HadithRepository
import com.example.data.repository.PrayerStreakRepository
import com.example.data.repository.QuranRepository
import com.example.data.repository.SampleAiRepository
import com.example.data.repository.WorshipTrackerRepository
import com.example.notifications.SahlimNotificationHelper

class SahlimApplication : Application() {
    val database: SahlimDatabase by lazy { SahlimDatabase.getInstance(this) }
    val preferences: UserPreferencesDataStore by lazy { UserPreferencesDataStore(this) }
    val quranAudioPlayer: QuranAudioPlayer by lazy { QuranAudioPlayer(this) }
    val authRepository: AuthRepository by lazy {
        AuthRepository(database.userDao(), preferences)
    }
    val prayerStreakRepository: PrayerStreakRepository by lazy {
        PrayerStreakRepository(database.prayerStreakDao())
    }
    val worshipTrackerRepository: WorshipTrackerRepository by lazy {
        WorshipTrackerRepository(database.worshipDao(), database.tasbihDao())
    }
    val quranRepository: QuranRepository by lazy {
        QuranRepository(NetworkModule.equranApi, database.quranCacheDao(), database.bookmarkDao())
    }
    val hadithRepository: HadithRepository by lazy {
        HadithRepository(NetworkModule.hadithApi, database.bookmarkDao())
    }
    val aiRepository: AiRepository by lazy { SampleAiRepository() }

    override fun onCreate() {
        super.onCreate()
        SahlimNotificationHelper.createChannels(this)
    }
}
