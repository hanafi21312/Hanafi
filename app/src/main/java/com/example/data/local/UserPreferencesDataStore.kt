package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AsarMadhhab
import com.example.domain.PrayerCalcMethod
import com.example.domain.PrayerTimeCalculator
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CustomThemeConfig
import com.example.ui.theme.SahlimThemeCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sahlim_prefs")

data class AppPreferencesState(
    val activeUserId: String? = null,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val activeThemeId: String = SahlimThemeCatalog.DEFAULT_ID,
    val customThemeJson: String = "",
    val arabicFontSizeSp: Float = 26f,
    val showLatin: Boolean = true,
    val showTranslation: Boolean = true,
    val selectedQariId: String = "05", // Misyari Rasyid Al-Afasi
    val audioSpeed: Float = 1.0f,
    val audioVolume: Float = 1.0f,
    val audioAutoNextSurah: Boolean = true,
    val lastAudioSurah: Int = 0,
    val lastAudioAyah: Int = 0,
    val lastAudioPositionMs: Int = 0,
    val calcMethod: PrayerCalcMethod = PrayerCalcMethod.KEMENAG,
    val asarMadhhab: AsarMadhhab = AsarMadhhab.SYAFII,
    val locationCity: String = "Jakarta",
    val latitude: Double = -6.2088,
    val longitude: Double = 106.8456,
    val timezoneHours: Double = 7.0,
    val useManualTimezone: Boolean = false,
    val notifPrayer: Boolean = true,
    val notifAdhanReminder: Boolean = true,
    val notifQuran: Boolean = true,
    val notifDhikr: Boolean = true,
    val notifSunnahFast: Boolean = true,
    val notifDailyHadith: Boolean = true,
    val notifDailyAyah: Boolean = true,
    val notifWorshipTarget: Boolean = true
) {
    val parsedCustomTheme: CustomThemeConfig?
        get() = CustomThemeConfig.fromJson(customThemeJson)
}

class UserPreferencesDataStore(private val context: Context) {
    private object Keys {
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACTIVE_THEME_ID = stringPreferencesKey("active_theme_id")
        val CUSTOM_THEME_JSON = stringPreferencesKey("custom_theme_json")
        val ARABIC_FONT_SIZE = floatPreferencesKey("arabic_font_size")
        val SHOW_LATIN = booleanPreferencesKey("show_latin")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SELECTED_QARI = stringPreferencesKey("selected_qari")
        val AUDIO_SPEED = floatPreferencesKey("audio_speed")
        val AUDIO_VOLUME = floatPreferencesKey("audio_volume")
        val AUDIO_AUTO_NEXT_SURAH = booleanPreferencesKey("audio_auto_next_surah")
        val LAST_AUDIO_SURAH = intPreferencesKey("last_audio_surah")
        val LAST_AUDIO_AYAH = intPreferencesKey("last_audio_ayah")
        val LAST_AUDIO_POS_MS = intPreferencesKey("last_audio_pos_ms")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASAR_MADHHAB = stringPreferencesKey("asar_madhhab")
        val LOCATION_CITY = stringPreferencesKey("location_city")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_HOURS = doublePreferencesKey("timezone_hours")
        val USE_MANUAL_TZ = booleanPreferencesKey("use_manual_tz")
        val NOTIF_PRAYER = booleanPreferencesKey("notif_prayer")
        val NOTIF_ADHAN = booleanPreferencesKey("notif_adhan")
        val NOTIF_QURAN = booleanPreferencesKey("notif_quran")
        val NOTIF_DHIKR = booleanPreferencesKey("notif_dhikr")
        val NOTIF_SUNNAH_FAST = booleanPreferencesKey("notif_sunnah_fast")
        val NOTIF_DAILY_HADITH = booleanPreferencesKey("notif_daily_hadith")
        val NOTIF_DAILY_AYAH = booleanPreferencesKey("notif_daily_ayah")
        val NOTIF_WORSHIP_TARGET = booleanPreferencesKey("notif_worship_target")

        fun userThemeId(uid: String) = stringPreferencesKey("user_${uid}_theme_id")
        fun userThemeMode(uid: String) = stringPreferencesKey("user_${uid}_theme_mode")
        fun userCustomTheme(uid: String) = stringPreferencesKey("user_${uid}_custom_theme_json")
        fun userLastAudioSurah(uid: String) = intPreferencesKey("user_${uid}_last_audio_surah")
        fun userLastAudioAyah(uid: String) = intPreferencesKey("user_${uid}_last_audio_ayah")
        fun userLastAudioPosMs(uid: String) = intPreferencesKey("user_${uid}_last_audio_pos_ms")
    }

    val preferencesFlow: Flow<AppPreferencesState> = context.dataStore.data.map { prefs ->
        AppPreferencesState(
            activeUserId = prefs[Keys.ACTIVE_USER_ID],
            themeMode = prefs[Keys.THEME_MODE]?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
                ?: AppThemeMode.SYSTEM,
            activeThemeId = prefs[Keys.ACTIVE_THEME_ID] ?: SahlimThemeCatalog.DEFAULT_ID,
            customThemeJson = prefs[Keys.CUSTOM_THEME_JSON] ?: "",
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 26f,
            showLatin = prefs[Keys.SHOW_LATIN] ?: true,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: true,
            selectedQariId = prefs[Keys.SELECTED_QARI] ?: "05",
            audioSpeed = prefs[Keys.AUDIO_SPEED] ?: 1.0f,
            audioVolume = prefs[Keys.AUDIO_VOLUME] ?: 1.0f,
            audioAutoNextSurah = prefs[Keys.AUDIO_AUTO_NEXT_SURAH] ?: true,
            lastAudioSurah = prefs[Keys.LAST_AUDIO_SURAH] ?: 0,
            lastAudioAyah = prefs[Keys.LAST_AUDIO_AYAH] ?: 0,
            lastAudioPositionMs = prefs[Keys.LAST_AUDIO_POS_MS] ?: 0,
            calcMethod = prefs[Keys.CALC_METHOD]?.let { runCatching { PrayerCalcMethod.valueOf(it) }.getOrNull() }
                ?: PrayerCalcMethod.KEMENAG,
            asarMadhhab = prefs[Keys.ASAR_MADHHAB]?.let { runCatching { AsarMadhhab.valueOf(it) }.getOrNull() }
                ?: AsarMadhhab.SYAFII,
            locationCity = prefs[Keys.LOCATION_CITY] ?: "Jakarta",
            latitude = prefs[Keys.LATITUDE] ?: -6.2088,
            longitude = prefs[Keys.LONGITUDE] ?: 106.8456,
            timezoneHours = prefs[Keys.TIMEZONE_HOURS] ?: PrayerTimeCalculator.defaultTimezoneOffsetHours(),
            useManualTimezone = prefs[Keys.USE_MANUAL_TZ] ?: false,
            notifPrayer = prefs[Keys.NOTIF_PRAYER] ?: true,
            notifAdhanReminder = prefs[Keys.NOTIF_ADHAN] ?: true,
            notifQuran = prefs[Keys.NOTIF_QURAN] ?: true,
            notifDhikr = prefs[Keys.NOTIF_DHIKR] ?: true,
            notifSunnahFast = prefs[Keys.NOTIF_SUNNAH_FAST] ?: true,
            notifDailyHadith = prefs[Keys.NOTIF_DAILY_HADITH] ?: true,
            notifDailyAyah = prefs[Keys.NOTIF_DAILY_AYAH] ?: true,
            notifWorshipTarget = prefs[Keys.NOTIF_WORSHIP_TARGET] ?: true
        )
    }

    suspend fun setActiveUserId(userId: String?) {
        context.dataStore.edit { prefs ->
            if (userId == null) {
                prefs.remove(Keys.ACTIVE_USER_ID)
                prefs[Keys.ACTIVE_THEME_ID] = SahlimThemeCatalog.DEFAULT_ID
                prefs[Keys.LAST_AUDIO_SURAH] = 0
                prefs[Keys.LAST_AUDIO_AYAH] = 0
                prefs[Keys.LAST_AUDIO_POS_MS] = 0
            } else {
                prefs[Keys.ACTIVE_USER_ID] = userId
                // Restore user's saved theme & audio position on login
                prefs[Keys.ACTIVE_THEME_ID] = prefs[Keys.userThemeId(userId)] ?: SahlimThemeCatalog.DEFAULT_ID
                prefs[Keys.THEME_MODE] = prefs[Keys.userThemeMode(userId)] ?: AppThemeMode.SYSTEM.name
                prefs[Keys.CUSTOM_THEME_JSON] = prefs[Keys.userCustomTheme(userId)] ?: ""
                prefs[Keys.LAST_AUDIO_SURAH] = prefs[Keys.userLastAudioSurah(userId)] ?: 0
                prefs[Keys.LAST_AUDIO_AYAH] = prefs[Keys.userLastAudioAyah(userId)] ?: 0
                prefs[Keys.LAST_AUDIO_POS_MS] = prefs[Keys.userLastAudioPosMs(userId)] ?: 0
            }
        }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
            prefs[Keys.ACTIVE_USER_ID]?.let { uid ->
                prefs[Keys.userThemeMode(uid)] = mode.name
            }
        }
    }

    suspend fun setSelectedTheme(themeId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_THEME_ID] = themeId
            prefs[Keys.ACTIVE_USER_ID]?.let { uid ->
                prefs[Keys.userThemeId(uid)] = themeId
            }
        }
    }

    suspend fun setCustomTheme(config: CustomThemeConfig, applyImmediately: Boolean = true) {
        val json = config.toJson()
        context.dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_THEME_JSON] = json
            if (applyImmediately) {
                prefs[Keys.ACTIVE_THEME_ID] = SahlimThemeCatalog.CUSTOM_ID
            }
            prefs[Keys.ACTIVE_USER_ID]?.let { uid ->
                prefs[Keys.userCustomTheme(uid)] = json
                if (applyImmediately) {
                    prefs[Keys.userThemeId(uid)] = SahlimThemeCatalog.CUSTOM_ID
                }
            }
        }
    }

    suspend fun setQuranDisplay(fontSizeSp: Float, showLatin: Boolean, showTranslation: Boolean) {
        context.dataStore.edit {
            it[Keys.ARABIC_FONT_SIZE] = fontSizeSp
            it[Keys.SHOW_LATIN] = showLatin
            it[Keys.SHOW_TRANSLATION] = showTranslation
        }
    }

    suspend fun setAudioSettings(qariId: String, speed: Float) {
        context.dataStore.edit {
            it[Keys.SELECTED_QARI] = qariId
            it[Keys.AUDIO_SPEED] = speed
        }
    }

    suspend fun setAudioVolumeAndAutoNext(volume: Float, autoNextSurah: Boolean) {
        context.dataStore.edit {
            it[Keys.AUDIO_VOLUME] = volume.coerceIn(0f, 1f)
            it[Keys.AUDIO_AUTO_NEXT_SURAH] = autoNextSurah
        }
    }

    suspend fun saveLastAudioProgress(surah: Int, ayah: Int, positionMs: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_AUDIO_SURAH] = surah
            prefs[Keys.LAST_AUDIO_AYAH] = ayah
            prefs[Keys.LAST_AUDIO_POS_MS] = positionMs
            prefs[Keys.ACTIVE_USER_ID]?.let { uid ->
                prefs[Keys.userLastAudioSurah(uid)] = surah
                prefs[Keys.userLastAudioAyah(uid)] = ayah
                prefs[Keys.userLastAudioPosMs(uid)] = positionMs
            }
        }
    }

    suspend fun setPrayerCalculation(method: PrayerCalcMethod, madhhab: AsarMadhhab) {
        context.dataStore.edit {
            it[Keys.CALC_METHOD] = method.name
            it[Keys.ASAR_MADHHAB] = madhhab.name
        }
    }

    suspend fun setLocation(city: String, lat: Double, lon: Double, timezoneHours: Double, manualTz: Boolean) {
        context.dataStore.edit {
            it[Keys.LOCATION_CITY] = city
            it[Keys.LATITUDE] = lat
            it[Keys.LONGITUDE] = lon
            it[Keys.TIMEZONE_HOURS] = timezoneHours
            it[Keys.USE_MANUAL_TZ] = manualTz
        }
    }

    suspend fun updateNotificationToggle(keyName: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            when (keyName) {
                "prayer" -> prefs[Keys.NOTIF_PRAYER] = enabled
                "adhan" -> prefs[Keys.NOTIF_ADHAN] = enabled
                "quran" -> prefs[Keys.NOTIF_QURAN] = enabled
                "dhikr" -> prefs[Keys.NOTIF_DHIKR] = enabled
                "sunnah_fast" -> prefs[Keys.NOTIF_SUNNAH_FAST] = enabled
                "daily_hadith" -> prefs[Keys.NOTIF_DAILY_HADITH] = enabled
                "daily_ayah" -> prefs[Keys.NOTIF_DAILY_AYAH] = enabled
                "worship_target" -> prefs[Keys.NOTIF_WORSHIP_TARGET] = enabled
            }
        }
    }
}
