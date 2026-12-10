package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.SahlimApplication

class SahlimAudioService : Service() {

    companion object {
        const val CHANNEL_ID = "sahlim_media_playback"
        const val NOTIFICATION_ID = 4401

        const val ACTION_SYNC = "com.example.audio.ACTION_SYNC"
        const val ACTION_PLAY_PAUSE = "com.example.audio.ACTION_PLAY_PAUSE"
        const val ACTION_NEXT = "com.example.audio.ACTION_NEXT"
        const val ACTION_PREV = "com.example.audio.ACTION_PREV"
        const val ACTION_STOP = "com.example.audio.ACTION_STOP"
    }

    private val audioPlayer: QuranAudioPlayer
        get() = (application as SahlimApplication).quranAudioPlayer

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PLAY_PAUSE -> {
                audioPlayer.onTogglePlayPauseRequested?.invoke() ?: audioPlayer.togglePlayPause()
                updateForegroundNotification()
            }
            ACTION_NEXT -> {
                audioPlayer.onNextRequested?.invoke()
                updateForegroundNotification()
            }
            ACTION_PREV -> {
                audioPlayer.onPreviousRequested?.invoke()
                updateForegroundNotification()
            }
            ACTION_STOP -> {
                audioPlayer.onStopRequested?.invoke() ?: audioPlayer.stop()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                } else {
                    @Suppress("DEPRECATION")
                    stopForeground(true)
                }
                stopSelf()
            }
            else -> updateForegroundNotification()
        }
        return START_NOT_STICKY
    }

    private fun updateForegroundNotification() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(): Notification {
        val st = audioPlayer.state.value
        val title = st.currentTitle.ifBlank { "Murottal Al-Qur'an SAHLIM" }
        val statusPrefix = when {
            st.isBuffering -> "Memuat"
            st.isPlaying -> "Sedang Diputar"
            else -> "Dijeda"
        }
        val subtitle = "$statusPrefix • ${st.qariName} (${st.playbackSpeed}x)"

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            100,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        fun actionPending(action: String, code: Int): PendingIntent {
            val i = Intent(this, SahlimAudioService::class.java).apply { this.action = action }
            return PendingIntent.getService(
                this,
                code,
                i,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val toggleLabel = if (st.isPlaying) "Jeda" else "Putar"
        val toggleIcon = if (st.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setContentIntent(openPending)
            .setOngoing(st.isPlaying || st.isBuffering)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_media_previous, "Sebelumnya", actionPending(ACTION_PREV, 101))
            .addAction(toggleIcon, toggleLabel, actionPending(ACTION_PLAY_PAUSE, 102))
            .addAction(android.R.drawable.ic_media_next, "Berikutnya", actionPending(ACTION_NEXT, 103))
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Berhenti", actionPending(ACTION_STOP, 104))
            .build()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = nm.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Pemutar Audio Al-Qur'an",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Kontrol pemutaran murottal Al-Qur'an di latar belakang dan layar kunci"
                    setShowBadge(false)
                }
                nm.createNotificationChannel(channel)
            }
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (!audioPlayer.state.value.isPlaying) {
            audioPlayer.stop()
            stopSelf()
        }
        super.onTaskRemoved(rootIntent)
    }
}
