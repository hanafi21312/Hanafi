package com.example.audio

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.speech.tts.TextToSpeech
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale

enum class QuranPlaybackMode(val label: String) {
    SINGLE_AYAH("Ayat Ini"),
    FROM_AYAH_TO_END("Dari Ayat Ini"),
    FULL_SURAH("Seluruh Surah"),
    FULL_JUZ("Seluruh Juz")
}

enum class QuranRepeatMode(val label: String) {
    OFF("Mati"),
    REPEAT_AYAH("Ulangi Ayat"),
    REPEAT_SURAH("Ulangi Surah/Antrean")
}

data class QuranAudioQueueItem(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val arabicPreview: String,
    val audioUrls: Map<String, String>
)

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentTitle: String = "",
    val currentSurahNumber: Int = 0,
    val currentSurahName: String = "",
    val currentAyahNumber: Int = 0,
    val currentPositionMs: Int = 0,
    val durationMs: Int = 0,
    val playbackSpeed: Float = 1.0f,
    val volume: Float = 1.0f,
    val repeatMode: QuranRepeatMode = QuranRepeatMode.OFF,
    val playbackMode: QuranPlaybackMode = QuranPlaybackMode.SINGLE_AYAH,
    val autoContinueNextSurah: Boolean = true,
    val currentJuzNumber: Int? = null,
    val queue: List<QuranAudioQueueItem> = emptyList(),
    val queueIndex: Int = -1,
    val qariName: String = "Misyari Rasyid Al-Afasi",
    val errorMessage: String? = null
) {
    val isRepeatOne: Boolean get() = repeatMode == QuranRepeatMode.REPEAT_AYAH
    val hasActiveTrack: Boolean get() = currentSurahNumber > 0 || isBuffering || errorMessage != null || queue.isNotEmpty()
    val progressFraction: Float
        get() = if (durationMs > 0) (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

class QuranAudioPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private var onTrackCompleted: (() -> Unit)? = null
    var onPositionTick: ((surah: Int, ayah: Int, posMs: Int) -> Unit)? = null
    var onNextRequested: (() -> Unit)? = null
    var onPreviousRequested: (() -> Unit)? = null
    var onTogglePlayPauseRequested: (() -> Unit)? = null
    var onStopRequested: (() -> Unit)? = null

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val res = tts?.setLanguage(Locale("ar"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    tts?.setLanguage(Locale("id", "ID"))
                }
                ttsReady = true
            }
        }
    }

    fun updateQueueMetadata(
        queue: List<QuranAudioQueueItem>,
        queueIndex: Int,
        playbackMode: QuranPlaybackMode,
        autoContinueNextSurah: Boolean,
        juzNumber: Int? = null,
        qariName: String = _state.value.qariName
    ) {
        _state.value = _state.value.copy(
            queue = queue,
            queueIndex = queueIndex,
            playbackMode = playbackMode,
            autoContinueNextSurah = autoContinueNextSurah,
            currentJuzNumber = juzNumber,
            qariName = qariName
        )
    }

    fun updateQariName(qariName: String) {
        _state.value = _state.value.copy(qariName = qariName)
        syncNotificationService()
    }

    fun setAutoContinueNextSurah(enabled: Boolean) {
        _state.value = _state.value.copy(autoContinueNextSurah = enabled)
    }

    fun setRepeatMode(mode: QuranRepeatMode) {
        _state.value = _state.value.copy(repeatMode = mode)
    }

    fun cycleRepeatMode(): QuranRepeatMode {
        val next = when (_state.value.repeatMode) {
            QuranRepeatMode.OFF -> QuranRepeatMode.REPEAT_AYAH
            QuranRepeatMode.REPEAT_AYAH -> QuranRepeatMode.REPEAT_SURAH
            QuranRepeatMode.REPEAT_SURAH -> QuranRepeatMode.OFF
        }
        _state.value = _state.value.copy(repeatMode = next)
        return next
    }

    fun toggleRepeat() {
        cycleRepeatMode()
    }

    fun playUrl(
        url: String,
        title: String,
        surahNumber: Int = 0,
        surahName: String = "",
        ayahNumber: Int = 0,
        speed: Float = _state.value.playbackSpeed,
        volume: Float = _state.value.volume,
        seekToMs: Int = 0,
        onComplete: (() -> Unit)? = null
    ) {
        if (url.isBlank()) {
            _state.value = _state.value.copy(
                isBuffering = false,
                isPlaying = false,
                currentTitle = title,
                currentSurahNumber = surahNumber,
                currentSurahName = surahName,
                currentAyahNumber = ayahNumber,
                errorMessage = "Audio murottal belum tersedia untuk qari/ayat ini."
            )
            return
        }
        onTrackCompleted = onComplete
        stopTts()
        releasePlayer()

        val clampedVol = volume.coerceIn(0f, 1f)
        _state.value = _state.value.copy(
            isBuffering = true,
            isPlaying = false,
            currentTitle = title,
            currentSurahNumber = surahNumber,
            currentSurahName = surahName,
            currentAyahNumber = ayahNumber,
            currentPositionMs = seekToMs,
            durationMs = 0,
            playbackSpeed = speed,
            volume = clampedVol,
            errorMessage = null
        )
        syncNotificationService()

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { player ->
                    player.setVolume(clampedVol, clampedVol)
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        runCatching {
                            player.playbackParams = player.playbackParams.setSpeed(speed)
                        }
                    }
                    if (seekToMs > 0 && seekToMs < player.duration) {
                        player.seekTo(seekToMs)
                    }
                    player.start()
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        isPlaying = true,
                        durationMs = player.duration.coerceAtLeast(0),
                        currentPositionMs = player.currentPosition.coerceAtLeast(0)
                    )
                    startProgressPolling()
                    syncNotificationService()
                }
                setOnCompletionListener { player ->
                    if (_state.value.repeatMode == QuranRepeatMode.REPEAT_AYAH) {
                        player.seekTo(0)
                        player.start()
                        _state.value = _state.value.copy(isPlaying = true, currentPositionMs = 0)
                    } else {
                        stopProgressPolling()
                        _state.value = _state.value.copy(
                            isPlaying = false,
                            currentPositionMs = _state.value.durationMs
                        )
                        onTrackCompleted?.invoke()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    stopProgressPolling()
                    _state.value = _state.value.copy(
                        isBuffering = false,
                        isPlaying = false,
                        errorMessage = "Gagal memutar audio murottal. Periksa koneksi internet Anda."
                    )
                    syncNotificationService()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            stopProgressPolling()
            _state.value = _state.value.copy(
                isBuffering = false,
                isPlaying = false,
                errorMessage = "Tidak dapat memutar audio: ${e.localizedMessage ?: "Kesalahan tidak diketahui"}"
            )
            syncNotificationService()
        }
    }

    fun setError(message: String, surahNumber: Int = 0, surahName: String = "", ayahNumber: Int = 0) {
        stopProgressPolling()
        releasePlayer()
        _state.value = _state.value.copy(
            isBuffering = false,
            isPlaying = false,
            currentSurahNumber = if (surahNumber > 0) surahNumber else _state.value.currentSurahNumber,
            currentSurahName = surahName.ifBlank { _state.value.currentSurahName },
            currentAyahNumber = if (ayahNumber > 0) ayahNumber else _state.value.currentAyahNumber,
            errorMessage = message
        )
        syncNotificationService()
    }

    fun setBufferingTrack(title: String, surahNumber: Int, surahName: String, ayahNumber: Int) {
        _state.value = _state.value.copy(
            isBuffering = true,
            isPlaying = false,
            currentTitle = title,
            currentSurahNumber = surahNumber,
            currentSurahName = surahName,
            currentAyahNumber = ayahNumber,
            errorMessage = null
        )
        syncNotificationService()
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        if (mp.isPlaying) {
            mp.pause()
            stopProgressPolling()
            _state.value = _state.value.copy(
                isPlaying = false,
                currentPositionMs = mp.currentPosition.coerceAtLeast(0)
            )
        } else {
            mp.start()
            _state.value = _state.value.copy(isPlaying = true, errorMessage = null)
            startProgressPolling()
        }
        syncNotificationService()
    }

    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        val clamped = positionMs.coerceIn(0, _state.value.durationMs.coerceAtLeast(positionMs))
        runCatching {
            mp.seekTo(clamped)
            _state.value = _state.value.copy(currentPositionMs = clamped)
        }
    }

    fun setSpeed(speed: Float) {
        _state.value = _state.value.copy(playbackSpeed = speed)
        val mp = mediaPlayer ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val wasPlaying = mp.isPlaying
                mp.playbackParams = mp.playbackParams.setSpeed(speed)
                if (!wasPlaying) mp.pause()
            }
        }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.value = _state.value.copy(volume = clamped)
        mediaPlayer?.runCatching { setVolume(clamped, clamped) }
    }

    fun speakArabicOrIndo(arabic: String, indonesianFallback: String) {
        stop()
        if (!ttsReady) return
        val arLocale = Locale("ar")
        val langAvail = tts?.isLanguageAvailable(arLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
        if (langAvail >= TextToSpeech.LANG_AVAILABLE) {
            tts?.language = arLocale
            tts?.speak(arabic, TextToSpeech.QUEUE_FLUSH, null, "sahlim_tts")
        } else {
            tts?.language = Locale("id", "ID")
            tts?.speak(indonesianFallback, TextToSpeech.QUEUE_FLUSH, null, "sahlim_tts")
        }
    }

    fun stopTts() {
        tts?.stop()
    }

    fun stop() {
        stopTts()
        stopProgressPolling()
        releasePlayer()
        _state.value = _state.value.copy(
            isPlaying = false,
            isBuffering = false,
            currentSurahNumber = 0,
            currentSurahName = "",
            currentAyahNumber = 0,
            currentTitle = "",
            currentPositionMs = 0,
            durationMs = 0,
            queue = emptyList(),
            queueIndex = -1,
            currentJuzNumber = null,
            errorMessage = null
        )
        runCatching {
            appContext.stopService(Intent(appContext, SahlimAudioService::class.java))
        }
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch {
            var tickCount = 0
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && runCatching { mp.isPlaying }.getOrDefault(false)) {
                    val pos = runCatching { mp.currentPosition }.getOrDefault(0).coerceAtLeast(0)
                    val dur = runCatching { mp.duration }.getOrDefault(0).coerceAtLeast(0)
                    _state.value = _state.value.copy(currentPositionMs = pos, durationMs = dur)
                    tickCount++
                    if (tickCount % 6 == 0) {
                        val s = _state.value
                        if (s.currentSurahNumber > 0 && s.currentAyahNumber > 0) {
                            onPositionTick?.invoke(s.currentSurahNumber, s.currentAyahNumber, pos)
                        }
                    }
                }
                delay(250L)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun syncNotificationService() {
        val st = _state.value
        if (st.currentSurahNumber <= 0 && !st.isBuffering) return
        val intent = Intent(appContext, SahlimAudioService::class.java).apply {
            action = SahlimAudioService.ACTION_SYNC
        }
        runCatching {
            ContextCompat.startForegroundService(appContext, intent)
        }
    }

    private fun releasePlayer() {
        mediaPlayer?.runCatching {
            if (isPlaying) stop()
            release()
        }
        mediaPlayer = null
    }

    fun release() {
        stopProgressPolling()
        releasePlayer()
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
