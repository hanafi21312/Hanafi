package com.example.ui

import android.app.Application
import android.content.Context
import android.location.Geocoder
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SahlimApplication
import com.example.audio.AudioPlaybackState
import com.example.audio.QuranAudioPlayer
import com.example.audio.QuranAudioQueueItem
import com.example.audio.QuranPlaybackMode
import com.example.audio.QuranRepeatMode
import com.example.data.content.ArticlesData
import com.example.data.content.DuasAndDhikrData
import com.example.data.content.EducationAndSunnahData
import com.example.data.content.HadithItem
import com.example.data.content.HadithSeedData
import com.example.data.content.IslamicArticle
import com.example.data.content.PrayerGuideData
import com.example.data.content.QuranSeedData
import com.example.data.content.StoriesAndHistoryData
import com.example.data.content.SurahMeta
import com.example.data.local.AppPreferencesState
import com.example.data.local.BookmarkEntity
import com.example.data.local.LastReadQuranEntity
import com.example.data.local.PrayerStreakEntity
import com.example.data.local.TasbihHistoryEntity
import com.example.data.local.UserEntity
import com.example.data.local.WorshipLogEntity
import com.example.data.local.WorshipTargetEntity
import com.example.data.repository.AiChatMessage
import com.example.data.repository.AuthResult
import com.example.data.repository.MarkPrayerResult
import com.example.data.repository.PrayerStreakStats
import com.example.data.repository.SurahDetailLoaded
import com.example.data.repository.WorshipCategory
import com.example.domain.AsarMadhhab
import com.example.domain.DailyPrayerSchedule
import com.example.domain.HijriCalendarHelper
import com.example.domain.HijriDateInfo
import com.example.domain.JuzSegment
import com.example.domain.PrayerCalcMethod
import com.example.domain.PrayerName
import com.example.domain.PrayerTimeCalculator
import com.example.domain.QiblaCalculator
import com.example.domain.QuranJuzHelper
import com.example.notifications.SahlimNotificationHelper
import com.example.ui.navigation.SahlimRoutes
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CustomThemeConfig
import com.example.ui.theme.SahlimThemeCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed interface SurahLoadState {
    data object Idle : SurahLoadState
    data object Loading : SurahLoadState
    data class Success(val detail: SurahDetailLoaded) : SurahLoadState
    data class Error(val message: String) : SurahLoadState
}

data class NextPrayerCountdown(
    val nextPrayer: PrayerName,
    val timeFormatted: String,
    val countdownText: String
)

data class GlobalSearchResult(
    val category: String,
    val title: String,
    val subtitle: String,
    val route: String
)

@OptIn(ExperimentalCoroutinesApi::class)
class SahlimViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as SahlimApplication
    private val prefsStore = app.preferences
    private val authRepo = app.authRepository
    private val streakRepo = app.prayerStreakRepository
    private val worshipRepo = app.worshipTrackerRepository
    private val quranRepo = app.quranRepository
    private val hadithRepo = app.hadithRepository
    private val aiRepo = app.aiRepository
    private val bookmarkDao = app.database.bookmarkDao()

    val audioPlayer: QuranAudioPlayer = app.quranAudioPlayer
    val audioState: StateFlow<AudioPlaybackState> = audioPlayer.state

    val preferences: StateFlow<AppPreferencesState> = prefsStore.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppPreferencesState())

    val currentUser: StateFlow<UserEntity?> = authRepo.currentUser
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private var audioPlayJob: Job? = null
    private var juzRemainingSegments: List<JuzSegment> = emptyList()
    private var lastFailedTrackAction: (() -> Unit)? = null

    init {
        audioPlayer.onNextRequested = { playNextInQueue() }
        audioPlayer.onPreviousRequested = { playPreviousInQueue() }
        audioPlayer.onTogglePlayPauseRequested = { audioPlayer.togglePlayPause() }
        audioPlayer.onStopRequested = { stopAudio() }
        audioPlayer.onPositionTick = { surah, ayah, posMs ->
            viewModelScope.launch {
                prefsStore.saveLastAudioProgress(surah, ayah, posMs)
            }
        }
        viewModelScope.launch {
            preferences.collect { p ->
                val qariName = QuranSeedData.qariOptions.firstOrNull { it.id == p.selectedQariId }?.name
                    ?: "Misyari Rasyid Al-Afasi"
                audioPlayer.updateQariName(qariName)
                audioPlayer.setVolume(p.audioVolume)
                audioPlayer.setAutoContinueNextSurah(p.audioAutoNextSurah)
            }
        }
    }

    // Live 1-second ticker for prayer countdown and date transitions
    private val clockTicker = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(1000L)
        }
    }

    val todaySchedule: StateFlow<DailyPrayerSchedule> = combine(preferences, clockTicker) { p, now ->
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val tz = if (p.useManualTimezone) p.timezoneHours else PrayerTimeCalculator.defaultTimezoneOffsetHours()
        PrayerTimeCalculator.calculate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = p.latitude,
            longitude = p.longitude,
            timezoneHours = tz,
            method = p.calcMethod,
            madhhab = p.asarMadhhab
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        PrayerTimeCalculator.calculate(2026, 12, 10, -6.2088, 106.8456, 7.0)
    )

    val nextPrayerCountdown: StateFlow<NextPrayerCountdown> = combine(todaySchedule, clockTicker) { sched, now ->
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val nowSeconds = cal.get(Calendar.HOUR_OF_DAY) * 3600 +
            cal.get(Calendar.MINUTE) * 60 +
            cal.get(Calendar.SECOND)
        val wajib = sched.wajibTimes()
        val upcoming = wajib.firstOrNull { (_, min) -> min * 60 > nowSeconds }
        val (targetPrayer, targetSec) = if (upcoming != null) {
            upcoming.first to (upcoming.second * 60)
        } else {
            PrayerName.SUBUH to (sched.subuhMinutes * 60 + 24 * 3600)
        }
        val diff = (targetSec - nowSeconds).coerceAtLeast(0)
        val h = diff / 3600
        val m = (diff % 3600) / 60
        val s = diff % 60
        NextPrayerCountdown(
            nextPrayer = targetPrayer,
            timeFormatted = sched.formatTime(if (upcoming != null) upcoming.second else sched.subuhMinutes),
            countdownText = "%02d:%02d:%02d".format(h, m, s)
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        NextPrayerCountdown(PrayerName.SUBUH, "04:20", "00:00:00")
    )

    val hijriToday: StateFlow<HijriDateInfo> = clockTicker.flatMapLatest {
        flowOf(HijriCalendarHelper.toHijri(Date(it)))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, HijriCalendarHelper.toHijri())

    val streakStats: StateFlow<PrayerStreakStats> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(PrayerStreakStats()) else streakRepo.observeStreakStats(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PrayerStreakStats())

    private val _celebratedPrayer = MutableStateFlow<PrayerName?>(null)
    val celebratedPrayer: StateFlow<PrayerName?> = _celebratedPrayer.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val worshipLogs: StateFlow<List<WorshipLogEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else worshipRepo.observeLogs(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val worshipTargets: StateFlow<List<WorshipTargetEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else worshipRepo.observeTargets(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihHistory: StateFlow<List<TasbihHistoryEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else worshipRepo.observeTasbihHistory(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val lastReadQuran: StateFlow<LastReadQuranEntity?> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(null) else quranRepo.observeLastRead(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allBookmarks: StateFlow<List<BookmarkEntity>> = currentUser.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else bookmarkDao.observeAll(user.id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Quran detail state
    private val _surahLoadState = MutableStateFlow<SurahLoadState>(SurahLoadState.Idle)
    val surahLoadState: StateFlow<SurahLoadState> = _surahLoadState.asStateFlow()

    // Hadith state
    private val _hadithList = MutableStateFlow(HadithSeedData.verifiedHadiths)
    val hadithList: StateFlow<List<HadithItem>> = _hadithList.asStateFlow()

    private val _hadithLoading = MutableStateFlow(false)
    val hadithLoading: StateFlow<Boolean> = _hadithLoading.asStateFlow()

    // SAHLIM AI chat state
    private val _aiMessages = MutableStateFlow(
        listOf(
            AiChatMessage(
                id = "welcome",
                isUser = false,
                text = "Assalamu'alaikum warahmatullahi wabarakatuh. Saya SAHLIM AI, sahabat belajar Islam Anda.\n\nSilakan tanyakan seputar Al-Qur'an, hadis, tata cara salat, fikih ibadah, tajwid, atau sejarah Islam.",
                isSampleMode = true
            )
        )
    )
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    val isLiveGeminiEnabled: Boolean get() = aiRepo.isLiveGeminiEnabled

    fun clearAuthMessage() {
        _authMessage.value = null
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun dismissCelebration() {
        _celebratedPrayer.value = null
    }

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authMessage.value = null
            when (val res = authRepo.login(username, password)) {
                is AuthResult.Success -> _authMessage.value = null
                is AuthResult.Error -> _authMessage.value = res.message
            }
            _authLoading.value = false
        }
    }

    fun register(username: String, displayName: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authMessage.value = null
            when (val res = authRepo.register(username, displayName, password)) {
                is AuthResult.Success -> _authMessage.value = null
                is AuthResult.Error -> _authMessage.value = res.message
            }
            _authLoading.value = false
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            _authLoading.value = true
            authRepo.continueAsGuest()
            _authLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            stopAudio()
            authRepo.logout()
        }
    }

    fun markPrayerCompleted(prayer: PrayerName) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            when (val res = streakRepo.markPrayerCompleted(user.id, prayer)) {
                is MarkPrayerResult.Marked -> {
                    _celebratedPrayer.value = prayer
                    _statusBanner.value = "Alhamdulillah! Salat ${prayer.label} tercatat (+1 streak • ${res.newTodayCount}/5 hari ini)."
                }
                is MarkPrayerResult.AlreadyMarked -> {
                    _statusBanner.value = "Salat ${prayer.label} sudah ditandai untuk hari ini."
                }
            }
        }
    }

    fun loadSurah(surahNumber: Int) {
        viewModelScope.launch {
            _surahLoadState.value = SurahLoadState.Loading
            val res = quranRepo.loadSurahDetail(surahNumber)
            _surahLoadState.value = res.fold(
                onSuccess = { SurahLoadState.Success(it) },
                onFailure = { SurahLoadState.Error(it.localizedMessage ?: "Gagal memuat surah.") }
            )
        }
    }

    // ==================== CONTINUOUS QURAN AUDIO ENGINE ====================

    private suspend fun loadSurahWithAudio(surahNumber: Int): Result<SurahDetailLoaded> {
        val initial = quranRepo.loadSurahDetail(surahNumber)
        val loaded = initial.getOrNull()
        if (loaded != null && loaded.verses.any { it.audioUrls.isNotEmpty() }) {
            return Result.success(loaded)
        }
        return quranRepo.loadSurahDetail(surahNumber, forceRefresh = true)
    }

    private fun toQueueItems(detail: SurahDetailLoaded, fromAyah: Int = 1, toAyah: Int = detail.meta.verseCount): List<QuranAudioQueueItem> =
        detail.verses
            .filter { it.number in fromAyah..toAyah }
            .map { ayah ->
                QuranAudioQueueItem(
                    surahNumber = detail.meta.number,
                    surahName = detail.meta.latinName,
                    ayahNumber = ayah.number,
                    arabicPreview = ayah.arabic,
                    audioUrls = ayah.audioUrls
                )
            }

    fun playSingleAyah(surahMeta: SurahMeta, ayahNumber: Int) {
        juzRemainingSegments = emptyList()
        startQueueFromSurah(
            surahNumber = surahMeta.number,
            fromAyah = ayahNumber,
            toAyah = ayahNumber,
            mode = QuranPlaybackMode.SINGLE_AYAH
        )
    }

    fun playFromAyahToEnd(surahMeta: SurahMeta, startAyahNumber: Int) {
        juzRemainingSegments = emptyList()
        startQueueFromSurah(
            surahNumber = surahMeta.number,
            fromAyah = startAyahNumber,
            toAyah = surahMeta.verseCount,
            mode = QuranPlaybackMode.FROM_AYAH_TO_END
        )
    }

    fun playFullSurah(surahNumber: Int) {
        val meta = QuranSeedData.all114Surahs.firstOrNull { it.number == surahNumber } ?: return
        juzRemainingSegments = emptyList()
        startQueueFromSurah(
            surahNumber = surahNumber,
            fromAyah = 1,
            toAyah = meta.verseCount,
            mode = QuranPlaybackMode.FULL_SURAH
        )
    }

    fun playFullJuz(juzNumber: Int) {
        val segments = QuranJuzHelper.segmentsForJuz(juzNumber)
        if (segments.isEmpty()) return
        val first = segments.first()
        juzRemainingSegments = segments.drop(1)
        startQueueFromSurah(
            surahNumber = first.surahNumber,
            fromAyah = first.startAyah,
            toAyah = first.endAyah,
            mode = QuranPlaybackMode.FULL_JUZ,
            juzNumber = juzNumber
        )
    }

    fun enqueueSurah(surahNumber: Int) {
        viewModelScope.launch {
            val res = loadSurahWithAudio(surahNumber)
            res.onSuccess { detail ->
                val newItems = toQueueItems(detail)
                val st = audioPlayer.state.value
                if (st.queue.isEmpty()) {
                    audioPlayer.updateQueueMetadata(
                        queue = newItems,
                        queueIndex = 0,
                        playbackMode = QuranPlaybackMode.FULL_SURAH,
                        autoContinueNextSurah = preferences.value.audioAutoNextSurah
                    )
                    playQueueIndexInternal(0)
                } else {
                    audioPlayer.updateQueueMetadata(
                        queue = st.queue + newItems,
                        queueIndex = st.queueIndex,
                        playbackMode = st.playbackMode,
                        autoContinueNextSurah = st.autoContinueNextSurah,
                        juzNumber = st.currentJuzNumber
                    )
                    _statusBanner.value = "Surah ${detail.meta.latinName} ditambahkan ke antrean pemutaran."
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Gagal memuat audio surah."
            }
        }
    }

    fun enqueueAyah(surahMeta: SurahMeta, ayah: com.example.data.content.AyahItem) {
        val item = QuranAudioQueueItem(
            surahNumber = surahMeta.number,
            surahName = surahMeta.latinName,
            ayahNumber = ayah.number,
            arabicPreview = ayah.arabic,
            audioUrls = ayah.audioUrls
        )
        val st = audioPlayer.state.value
        if (st.queue.isEmpty()) {
            audioPlayer.updateQueueMetadata(
                queue = listOf(item),
                queueIndex = 0,
                playbackMode = QuranPlaybackMode.SINGLE_AYAH,
                autoContinueNextSurah = preferences.value.audioAutoNextSurah
            )
            playQueueIndexInternal(0)
        } else {
            audioPlayer.updateQueueMetadata(
                queue = st.queue + item,
                queueIndex = st.queueIndex,
                playbackMode = st.playbackMode,
                autoContinueNextSurah = st.autoContinueNextSurah,
                juzNumber = st.currentJuzNumber
            )
            _statusBanner.value = "${surahMeta.latinName} ayat ${ayah.number} ditambahkan ke antrean."
        }
    }

    fun resumeLastAudio() {
        val p = preferences.value
        if (p.lastAudioSurah <= 0) return
        val meta = QuranSeedData.all114Surahs.firstOrNull { it.number == p.lastAudioSurah } ?: return
        startQueueFromSurah(
            surahNumber = meta.number,
            fromAyah = p.lastAudioAyah.coerceIn(1, meta.verseCount),
            toAyah = meta.verseCount,
            mode = QuranPlaybackMode.FROM_AYAH_TO_END,
            initialSeekMs = p.lastAudioPositionMs
        )
    }

    private fun startQueueFromSurah(
        surahNumber: Int,
        fromAyah: Int,
        toAyah: Int,
        mode: QuranPlaybackMode,
        juzNumber: Int? = null,
        initialSeekMs: Int = 0
    ) {
        val action: () -> Unit = {
            startQueueFromSurah(surahNumber, fromAyah, toAyah, mode, juzNumber, initialSeekMs)
        }
        lastFailedTrackAction = action
        audioPlayJob?.cancel()
        audioPlayJob = viewModelScope.launch {
            val meta = QuranSeedData.all114Surahs.firstOrNull { it.number == surahNumber }
            audioPlayer.setBufferingTrack(
                title = "${meta?.latinName ?: "Surah $surahNumber"} : Ayat $fromAyah",
                surahNumber = surahNumber,
                surahName = meta?.latinName ?: "",
                ayahNumber = fromAyah
            )
            val res = loadSurahWithAudio(surahNumber)
            res.onSuccess { detail ->
                val items = toQueueItems(detail, fromAyah, toAyah)
                if (items.isEmpty()) {
                    audioPlayer.setError("Ayat tidak ditemukan untuk diputar.", surahNumber, detail.meta.latinName, fromAyah)
                    return@onSuccess
                }
                audioPlayer.updateQueueMetadata(
                    queue = items,
                    queueIndex = 0,
                    playbackMode = mode,
                    autoContinueNextSurah = preferences.value.audioAutoNextSurah,
                    juzNumber = juzNumber
                )
                playQueueIndexInternal(0, seekMs = initialSeekMs)
                // If playing Juz, lazily append remaining segments in background
                if (mode == QuranPlaybackMode.FULL_JUZ && juzRemainingSegments.isNotEmpty()) {
                    appendRemainingJuzSegmentsInBackground()
                }
            }.onFailure { err ->
                audioPlayer.setError(
                    err.localizedMessage ?: "Gagal memuat audio Al-Qur'an. Periksa koneksi internet.",
                    surahNumber,
                    meta?.latinName ?: "",
                    fromAyah
                )
            }
        }
    }

    private fun appendRemainingJuzSegmentsInBackground() {
        val pendingSegments = juzRemainingSegments
        juzRemainingSegments = emptyList()
        if (pendingSegments.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            for (seg in pendingSegments) {
                val res = loadSurahWithAudio(seg.surahNumber)
                val detail = res.getOrNull() ?: continue
                val extra = toQueueItems(detail, seg.startAyah, seg.endAyah)
                if (extra.isNotEmpty()) {
                    withContext(Dispatchers.Main) {
                        val st = audioPlayer.state.value
                        if (st.playbackMode == QuranPlaybackMode.FULL_JUZ && st.queue.isNotEmpty()) {
                            audioPlayer.updateQueueMetadata(
                                queue = st.queue + extra,
                                queueIndex = st.queueIndex,
                                playbackMode = st.playbackMode,
                                autoContinueNextSurah = st.autoContinueNextSurah,
                                juzNumber = st.currentJuzNumber
                            )
                        }
                    }
                }
            }
        }
    }

    private fun playQueueIndexInternal(index: Int, seekMs: Int = 0) {
        val st = audioPlayer.state.value
        val item = st.queue.getOrNull(index) ?: return
        val prefs = preferences.value
        val qariId = prefs.selectedQariId
        val url = item.audioUrls[qariId] ?: item.audioUrls.values.firstOrNull().orEmpty()

        lastFailedTrackAction = { playQueueIndexInternal(index, 0) }
        audioPlayer.updateQueueMetadata(
            queue = st.queue,
            queueIndex = index,
            playbackMode = st.playbackMode,
            autoContinueNextSurah = st.autoContinueNextSurah,
            juzNumber = st.currentJuzNumber
        )
        viewModelScope.launch {
            prefsStore.saveLastAudioProgress(item.surahNumber, item.ayahNumber, seekMs)
        }

        if (url.isBlank()) {
            // Try refreshing from network if audioUrls were empty from offline seed
            audioPlayJob?.cancel()
            audioPlayJob = viewModelScope.launch {
                audioPlayer.setBufferingTrack(
                    title = "${item.surahName} : Ayat ${item.ayahNumber}",
                    surahNumber = item.surahNumber,
                    surahName = item.surahName,
                    ayahNumber = item.ayahNumber
                )
                val refreshed = quranRepo.loadSurahDetail(item.surahNumber, forceRefresh = true)
                val refreshedItem = refreshed.getOrNull()?.verses?.firstOrNull { it.number == item.ayahNumber }
                val freshUrl = refreshedItem?.audioUrls?.get(qariId)
                    ?: refreshedItem?.audioUrls?.values?.firstOrNull().orEmpty()
                if (freshUrl.isNotBlank()) {
                    val updatedQueue = audioPlayer.state.value.queue.map { q ->
                        if (q.surahNumber == item.surahNumber) {
                            val freshVerse = refreshed.getOrNull()?.verses?.firstOrNull { it.number == q.ayahNumber }
                            if (freshVerse != null) q.copy(audioUrls = freshVerse.audioUrls) else q
                        } else q
                    }
                    audioPlayer.updateQueueMetadata(
                        queue = updatedQueue,
                        queueIndex = index,
                        playbackMode = st.playbackMode,
                        autoContinueNextSurah = st.autoContinueNextSurah,
                        juzNumber = st.currentJuzNumber
                    )
                    audioPlayer.playUrl(
                        url = freshUrl,
                        title = "${item.surahName} : Ayat ${item.ayahNumber}",
                        surahNumber = item.surahNumber,
                        surahName = item.surahName,
                        ayahNumber = item.ayahNumber,
                        speed = prefs.audioSpeed,
                        volume = prefs.audioVolume,
                        seekToMs = seekMs,
                        onComplete = { handleTrackCompleted() }
                    )
                } else {
                    audioPlayer.setError(
                        "Audio murottal belum tersedia offline. Pastikan internet aktif lalu ketuk Coba Lagi.",
                        item.surahNumber,
                        item.surahName,
                        item.ayahNumber
                    )
                }
            }
            return
        }

        audioPlayer.playUrl(
            url = url,
            title = "${item.surahName} : Ayat ${item.ayahNumber}",
            surahNumber = item.surahNumber,
            surahName = item.surahName,
            ayahNumber = item.ayahNumber,
            speed = prefs.audioSpeed,
            volume = prefs.audioVolume,
            seekToMs = seekMs,
            onComplete = { handleTrackCompleted() }
        )
    }

    private fun handleTrackCompleted() {
        val st = audioPlayer.state.value
        val nextIdx = st.queueIndex + 1
        if (nextIdx < st.queue.size) {
            playQueueIndexInternal(nextIdx)
            return
        }
        // End of current queue
        when {
            st.repeatMode == QuranRepeatMode.REPEAT_SURAH && st.queue.isNotEmpty() -> {
                playQueueIndexInternal(0)
            }
            (st.playbackMode == QuranPlaybackMode.FULL_SURAH || st.playbackMode == QuranPlaybackMode.FROM_AYAH_TO_END) &&
                st.autoContinueNextSurah &&
                st.currentSurahNumber in 1..113 -> {
                val nextSurah = st.currentSurahNumber + 1
                playFullSurah(nextSurah)
            }
            else -> {
                // Finished cleanly
                _statusBanner.value = "Pemutaran ${st.currentTitle} selesai."
            }
        }
    }

    fun playNextInQueue() {
        val st = audioPlayer.state.value
        if (st.queue.isEmpty()) return
        val nextIdx = st.queueIndex + 1
        if (nextIdx < st.queue.size) {
            playQueueIndexInternal(nextIdx)
        } else if (st.autoContinueNextSurah && st.currentSurahNumber in 1..113) {
            playFullSurah(st.currentSurahNumber + 1)
        }
    }

    fun playPreviousInQueue() {
        val st = audioPlayer.state.value
        if (st.queue.isEmpty()) return
        if (st.currentPositionMs > 3500) {
            audioPlayer.seekTo(0)
            return
        }
        val prevIdx = (st.queueIndex - 1).coerceAtLeast(0)
        playQueueIndexInternal(prevIdx)
    }

    fun jumpToQueueIndex(index: Int) {
        val st = audioPlayer.state.value
        if (index in st.queue.indices) {
            playQueueIndexInternal(index)
        }
    }

    fun removeFromQueue(index: Int) {
        val st = audioPlayer.state.value
        if (index !in st.queue.indices) return
        val mutable = st.queue.toMutableList()
        mutable.removeAt(index)
        if (mutable.isEmpty()) {
            stopAudio()
            return
        }
        val newIndex = when {
            index < st.queueIndex -> st.queueIndex - 1
            index == st.queueIndex -> st.queueIndex.coerceAtMost(mutable.lastIndex)
            else -> st.queueIndex
        }
        audioPlayer.updateQueueMetadata(
            queue = mutable,
            queueIndex = newIndex,
            playbackMode = st.playbackMode,
            autoContinueNextSurah = st.autoContinueNextSurah,
            juzNumber = st.currentJuzNumber
        )
        if (index == st.queueIndex) {
            playQueueIndexInternal(newIndex)
        }
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val st = audioPlayer.state.value
        if (fromIndex !in st.queue.indices || toIndex !in st.queue.indices || fromIndex == toIndex) return
        val mutable = st.queue.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        val newCurrentIdx = when (st.queueIndex) {
            fromIndex -> toIndex
            in (minOf(fromIndex, toIndex)..maxOf(fromIndex, toIndex)) -> {
                if (fromIndex < toIndex) st.queueIndex - 1 else st.queueIndex + 1
            }
            else -> st.queueIndex
        }
        audioPlayer.updateQueueMetadata(
            queue = mutable,
            queueIndex = newCurrentIdx,
            playbackMode = st.playbackMode,
            autoContinueNextSurah = st.autoContinueNextSurah,
            juzNumber = st.currentJuzNumber
        )
    }

    fun setAudioVolume(volume: Float) {
        audioPlayer.setVolume(volume)
        viewModelScope.launch {
            prefsStore.setAudioVolumeAndAutoNext(volume, preferences.value.audioAutoNextSurah)
        }
    }

    fun setAutoContinueNextSurah(enabled: Boolean) {
        audioPlayer.setAutoContinueNextSurah(enabled)
        viewModelScope.launch {
            prefsStore.setAudioVolumeAndAutoNext(preferences.value.audioVolume, enabled)
        }
    }

    fun retryAudio() {
        lastFailedTrackAction?.invoke()
    }

    fun stopAudio() {
        audioPlayJob?.cancel()
        juzRemainingSegments = emptyList()
        audioPlayer.stop()
    }

    // ==================== BOOKMARKS, HADITH, WORSHIP, AI ====================

    fun saveLastRead(surah: SurahMeta, ayahNumber: Int) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            quranRepo.saveLastRead(user.id, surah.number, surah.latinName, ayahNumber)
            _statusBanner.value = "Penanda bacaan terakhir disimpan: ${surah.latinName} ayat $ayahNumber."
        }
    }

    fun toggleQuranBookmark(surah: SurahMeta, ayahNumber: Int, arabic: String, translation: String, isBookmarked: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            val item = com.example.data.content.AyahItem(ayahNumber, arabic, "", translation)
            quranRepo.toggleAyahBookmark(user.id, surah, item, isBookmarked)
        }
    }

    fun toggleHadithBookmark(hadith: HadithItem, isBookmarked: Boolean) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            hadithRepo.toggleBookmark(user.id, hadith, isBookmarked)
        }
    }

    fun toggleGenericBookmark(
        type: String,
        refId: String,
        title: String,
        subtitle: String,
        arabic: String,
        translation: String,
        isBookmarked: Boolean
    ) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            if (isBookmarked) {
                bookmarkDao.delete(user.id, type, refId)
            } else {
                bookmarkDao.insert(
                    BookmarkEntity(
                        userId = user.id,
                        type = type,
                        refId = refId,
                        title = title,
                        subtitle = subtitle,
                        arabicText = arabic,
                        translation = translation
                    )
                )
            }
        }
    }

    fun loadHadithsByBook(bookId: String, pageStart: Int = 1) {
        viewModelScope.launch {
            _hadithLoading.value = true
            val res = hadithRepo.fetchRemoteHadiths(bookId, pageStart, pageStart + 19)
            res.onSuccess { items ->
                val verified = HadithSeedData.verifiedHadiths.filter { it.bookId == bookId }
                val merged = (verified + items).distinctBy { "${it.bookId}-${it.number}" }
                _hadithList.value = merged
            }
            _hadithLoading.value = false
        }
    }

    fun logWorship(category: WorshipCategory, title: String, valueInt: Int, note: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            worshipRepo.logWorship(user.id, category, title, valueInt, note)
            _statusBanner.value = "Aktivitas ${category.label} berhasil dicatat."
        }
    }

    fun addWorshipTarget(title: String, category: WorshipCategory, targetCount: Int) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            worshipRepo.addTarget(user.id, title, category, targetCount)
        }
    }

    fun incrementWorshipTarget(target: WorshipTargetEntity) {
        viewModelScope.launch {
            worshipRepo.incrementTarget(target)
        }
    }

    fun deleteWorshipLog(id: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch { worshipRepo.deleteLog(id, user.id) }
    }

    fun deleteWorshipTarget(id: Long) {
        val user = currentUser.value ?: return
        viewModelScope.launch { worshipRepo.deleteTarget(id, user.id) }
    }

    fun saveTasbihSession(title: String, arabic: String, count: Int, target: Int) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            worshipRepo.saveTasbihSession(user.id, title, arabic, count, target)
            _statusBanner.value = "Sesi tasbih '$title' ($count kali) tersimpan ke riwayat."
        }
    }

    fun askAi(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank()) return
        val userMsg = AiChatMessage(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = trimmed
        )
        _aiMessages.value = _aiMessages.value + userMsg
        viewModelScope.launch {
            _aiLoading.value = true
            val reply = aiRepo.askSahlimAi(trimmed, _aiMessages.value)
            _aiMessages.value = _aiMessages.value + AiChatMessage(
                id = UUID.randomUUID().toString(),
                isUser = false,
                text = reply,
                isSampleMode = !aiRepo.isLiveGeminiEnabled
            )
            _aiLoading.value = false
        }
    }

    // ==================== THEME STORE & PREFERENCES ====================

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsStore.setThemeMode(mode) }
    }

    fun selectThemePreset(themeId: String) {
        val preset = SahlimThemeCatalog.presetById(themeId)
        viewModelScope.launch {
            prefsStore.setSelectedTheme(preset.id)
            _statusBanner.value = "Tema '${preset.name}' berhasil diterapkan."
        }
    }

    fun saveCustomTheme(config: CustomThemeConfig) {
        viewModelScope.launch {
            prefsStore.setCustomTheme(config, applyImmediately = true)
            _statusBanner.value = "Tema kustom '${config.name}' disimpan dan diterapkan."
        }
    }

    fun resetDefaultTheme() {
        viewModelScope.launch {
            prefsStore.setSelectedTheme(SahlimThemeCatalog.DEFAULT_ID)
            _statusBanner.value = "Tampilan dikembalikan ke Tema Default SAHLIM."
        }
    }

    fun setQuranDisplay(fontSizeSp: Float, showLatin: Boolean, showTranslation: Boolean) {
        viewModelScope.launch { prefsStore.setQuranDisplay(fontSizeSp, showLatin, showTranslation) }
    }

    fun setAudioSettings(qariId: String, speed: Float) {
        val previousQari = preferences.value.selectedQariId
        audioPlayer.setSpeed(speed)
        viewModelScope.launch { prefsStore.setAudioSettings(qariId, speed) }
        val st = audioPlayer.state.value
        if (qariId != previousQari && st.queueIndex in st.queue.indices && st.currentSurahNumber > 0) {
            val item = st.queue[st.queueIndex]
            val newUrl = item.audioUrls[qariId]
            if (!newUrl.isNullOrBlank()) {
                audioPlayer.playUrl(
                    url = newUrl,
                    title = "${item.surahName} : Ayat ${item.ayahNumber}",
                    surahNumber = item.surahNumber,
                    surahName = item.surahName,
                    ayahNumber = item.ayahNumber,
                    speed = speed,
                    volume = preferences.value.audioVolume,
                    onComplete = { handleTrackCompleted() }
                )
            }
        }
    }

    fun setPrayerCalculation(method: PrayerCalcMethod, madhhab: AsarMadhhab) {
        viewModelScope.launch { prefsStore.setPrayerCalculation(method, madhhab) }
    }

    fun setLocation(city: String, lat: Double, lon: Double, tzHours: Double, manualTz: Boolean) {
        viewModelScope.launch {
            prefsStore.setLocation(city, lat, lon, tzHours, manualTz)
            currentUser.value?.let { authRepo.updateUserLocation(it.id, city, lat, lon) }
        }
    }

    fun updateLocationFromCoordinates(context: Context, lat: Double, lon: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val cityName = runCatching {
                @Suppress("DEPRECATION")
                val addresses = Geocoder(context, Locale("id", "ID")).getFromLocation(lat, lon, 1)
                addresses?.firstOrNull()?.let { addr ->
                    addr.locality ?: addr.subAdminArea ?: addr.adminArea
                }
            }.getOrNull() ?: "Lokasi GPS (%.2f, %.2f)".format(lat, lon)
            val tz = PrayerTimeCalculator.defaultTimezoneOffsetHours()
            withContext(Dispatchers.Main) {
                setLocation(cityName, lat, lon, tz, false)
                _statusBanner.value = "Lokasi diperbarui: $cityName"
            }
        }
    }

    fun updateNotificationToggle(key: String, enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.updateNotificationToggle(key, enabled)
            val ctx = getApplication<Application>()
            if (enabled) {
                SahlimNotificationHelper.scheduleDailyReminder(
                    ctx,
                    requestCode = key.hashCode(),
                    hour = if (key == "dhikr") 16 else 5,
                    minute = 30,
                    channelId = if (key == "prayer" || key == "adhan") {
                        SahlimNotificationHelper.CHANNEL_PRAYER
                    } else {
                        SahlimNotificationHelper.CHANNEL_WORSHIP
                    },
                    title = "Pengingat SAHLIM ($key)",
                    body = "Waktunya menjaga konsistensi ibadah harian Anda."
                )
            } else {
                SahlimNotificationHelper.cancelReminder(ctx, key.hashCode())
            }
        }
    }

    fun sendTestNotification() {
        SahlimNotificationHelper.showNotification(
            getApplication(),
            SahlimNotificationHelper.CHANNEL_PRAYER,
            9999,
            "Pengingat Ibadah SAHLIM",
            "Notifikasi pengingat waktu salat & ibadah aktif dan berfungsi dengan baik."
        )
    }

    fun updateDisplayName(name: String) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            authRepo.updateDisplayName(user.id, name)
                .onSuccess { _statusBanner.value = "Nama profil berhasil diperbarui." }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun updateAvatarUri(uri: String?) {
        val user = currentUser.value ?: return
        viewModelScope.launch {
            authRepo.updateAvatar(user.id, uri)
            _statusBanner.value = "Foto profil diperbarui."
        }
    }

    suspend fun exportUserBackupJson(): String = withContext(Dispatchers.IO) {
        val user = currentUser.value ?: return@withContext "{}"
        val prefs = preferences.value
        val streaks = streakRepo.exportUserStreaks(user.id)
        val logs = app.database.worshipDao().getLogsOnce(user.id)
        val bookmarks = bookmarkDao.getAllOnce(user.id)

        val root = JSONObject().apply {
            put("app", "SAHLIM")
            put("version", 2)
            put("username", user.username)
            put("displayName", user.displayName)
            put("exportedAt", System.currentTimeMillis())
            put("theme", JSONObject().apply {
                put("activeThemeId", prefs.activeThemeId)
                put("themeMode", prefs.themeMode.name)
                put("customThemeJson", prefs.customThemeJson)
            })
            put("audio", JSONObject().apply {
                put("selectedQariId", prefs.selectedQariId)
                put("audioSpeed", prefs.audioSpeed.toDouble())
                put("lastAudioSurah", prefs.lastAudioSurah)
                put("lastAudioAyah", prefs.lastAudioAyah)
                put("lastAudioPositionMs", prefs.lastAudioPositionMs)
            })
            put("streaks", JSONArray().apply {
                streaks.forEach { s ->
                    put(JSONObject().apply {
                        put("dateIso", s.dateIso)
                        put("prayerName", s.prayerName)
                        put("completedAtMillis", s.completedAtMillis)
                    })
                }
            })
            put("worshipLogsCount", logs.size)
            put("bookmarksCount", bookmarks.size)
        }
        root.toString(2)
    }

    suspend fun importUserBackupJson(rawJson: String): Result<String> = withContext(Dispatchers.IO) {
        val user = currentUser.value
            ?: return@withContext Result.failure(IllegalStateException("Masuk ke akun terlebih dahulu."))
        runCatching {
            val root = JSONObject(rawJson)
            if (root.optString("app") != "SAHLIM") {
                throw IllegalArgumentException("File bukan cadangan SAHLIM yang valid.")
            }

            // Restore Theme settings
            root.optJSONObject("theme")?.let { tObj ->
                val customJson = tObj.optString("customThemeJson", "")
                if (customJson.isNotBlank()) {
                    CustomThemeConfig.fromJson(customJson)?.let { cfg ->
                        prefsStore.setCustomTheme(cfg, applyImmediately = false)
                    }
                }
                val themeId = tObj.optString("activeThemeId", SahlimThemeCatalog.DEFAULT_ID)
                prefsStore.setSelectedTheme(themeId)
                val modeName = tObj.optString("themeMode", AppThemeMode.SYSTEM.name)
                val mode = runCatching { AppThemeMode.valueOf(modeName) }.getOrDefault(AppThemeMode.SYSTEM)
                prefsStore.setThemeMode(mode)
            }

            // Restore Audio settings & resume position
            root.optJSONObject("audio")?.let { aObj ->
                val qari = aObj.optString("selectedQariId", "05")
                val speed = aObj.optDouble("audioSpeed", 1.0).toFloat().coerceIn(0.75f, 1.5f)
                prefsStore.setAudioSettings(qari, speed)
                val lastS = aObj.optInt("lastAudioSurah", 0)
                val lastA = aObj.optInt("lastAudioAyah", 0)
                val lastPos = aObj.optInt("lastAudioPositionMs", 0)
                if (lastS > 0 && lastA > 0) {
                    prefsStore.saveLastAudioProgress(lastS, lastA, lastPos)
                }
            }

            // Restore prayer streak entries cleanly without duplicating
            var restoredStreaks = 0
            val streakDao = app.database.prayerStreakDao()
            val arr = root.optJSONArray("streaks")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val dateIso = item.optString("dateIso")
                    val prayerName = item.optString("prayerName")
                    val ts = item.optLong("completedAtMillis", System.currentTimeMillis())
                    if (dateIso.isNotBlank() && prayerName.isNotBlank()) {
                        val rowId = streakDao.insertIgnore(
                            PrayerStreakEntity(
                                userId = user.id,
                                dateIso = dateIso,
                                prayerName = prayerName,
                                completedAtMillis = ts
                            )
                        )
                        if (rowId > 0) restoredStreaks++
                    }
                }
            }
            "Tema & $restoredStreaks catatan streak berhasil dipulihkan."
        }.onSuccess { msg ->
            withContext(Dispatchers.Main) { _statusBanner.value = msg }
        }
    }

    fun globalSearch(query: String): List<GlobalSearchResult> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return emptyList()
        val results = mutableListOf<GlobalSearchResult>()

        QuranSeedData.all114Surahs.filter {
            it.latinName.lowercase().contains(q) || it.indonesianMeaning.lowercase().contains(q)
        }.take(6).forEach { s ->
            results.add(
                GlobalSearchResult(
                    "Al-Qur'an",
                    "${s.number}. ${s.latinName} (${s.arabicName})",
                    "${s.indonesianMeaning} • ${s.verseCount} Ayat",
                    SahlimRoutes.surahDetail(s.number)
                )
            )
        }

        DuasAndDhikrData.allDuas.filter {
            it.title.lowercase().contains(q) || it.translation.lowercase().contains(q) || it.category.lowercase().contains(q)
        }.take(5).forEach { d ->
            results.add(
                GlobalSearchResult("Doa & Zikir", d.title, d.source, SahlimRoutes.DUAS)
            )
        }

        HadithSeedData.verifiedHadiths.filter {
            it.translationId.lowercase().contains(q) || it.bookName.lowercase().contains(q) || it.category.lowercase().contains(q)
        }.take(5).forEach { h ->
            results.add(
                GlobalSearchResult("Hadis", "${h.bookName} No. ${h.number}", h.translationId.take(75) + "...", SahlimRoutes.HADITH)
            )
        }

        StoriesAndHistoryData.allStories.filter {
            it.title.lowercase().contains(q) || it.summary.lowercase().contains(q)
        }.take(4).forEach { st ->
            results.add(
                GlobalSearchResult("Kisah & Sejarah", st.title, st.category, SahlimRoutes.STORIES)
            )
        }

        EducationAndSunnahData.educationLessons.filter {
            it.title.lowercase().contains(q) || it.category.lowercase().contains(q)
        }.take(4).forEach { ed ->
            results.add(
                GlobalSearchResult("Edukasi Islam", ed.title, "${ed.category} • ${ed.level}", SahlimRoutes.EDUCATION)
            )
        }

        EducationAndSunnahData.sunnahGuides.filter {
            it.title.lowercase().contains(q) || it.type.lowercase().contains(q)
        }.take(4).forEach { sg ->
            results.add(
                GlobalSearchResult("Ibadah Sunah", sg.title, sg.ruling, SahlimRoutes.SUNNAH)
            )
        }

        PrayerGuideData.allSteps.filter {
            it.title.lowercase().contains(q) || it.explanation.lowercase().contains(q)
        }.take(4).forEach { pg ->
            results.add(
                GlobalSearchResult("Panduan Salat", pg.title, pg.section, SahlimRoutes.PRAYER_GUIDE)
            )
        }

        ArticlesData.allArticles.filter {
            it.title.lowercase().contains(q) || it.summary.lowercase().contains(q)
        }.take(4).forEach { ar ->
            results.add(
                GlobalSearchResult("Artikel", ar.title, ar.source, SahlimRoutes.ARTICLES)
            )
        }

        return results
    }

    fun getDailyHadith(): HadithItem {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val list = HadithSeedData.verifiedHadiths
        return list[dayOfYear % list.size]
    }

    fun getDailyAyah(): Triple<String, String, String> {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val list = QuranSeedData.dailyAyatList
        return list[dayOfYear % list.size]
    }

    fun getDailyDua() = DuasAndDhikrData.allDuas[Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % DuasAndDhikrData.allDuas.size]

    fun getFeaturedArticles(): List<IslamicArticle> = ArticlesData.allArticles

    fun getQiblaInfo(prefs: AppPreferencesState): Pair<Double, Double> {
        val bearing = QiblaCalculator.calculateQiblaBearing(prefs.latitude, prefs.longitude)
        val dist = QiblaCalculator.calculateDistanceKm(prefs.latitude, prefs.longitude)
        return bearing to dist
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayJob?.cancel()
    }
}
