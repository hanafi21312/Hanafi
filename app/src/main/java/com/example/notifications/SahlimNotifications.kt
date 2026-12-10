package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import java.util.Calendar

object SahlimNotificationHelper {
    const val CHANNEL_PRAYER = "sahlim_prayer_times"
    const val CHANNEL_WORSHIP = "sahlim_worship_reminders"
    const val CHANNEL_DAILY = "sahlim_daily_inspiration"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER,
                "Waktu Salat & Azan",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifikasi pengingat waktu salat wajib dan menjelang azan"
            }
            val worshipChannel = NotificationChannel(
                CHANNEL_WORSHIP,
                "Pengingat Ibadah & Puasa",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Pengingat membaca Al-Qur'an, zikir, puasa sunah, dan target ibadah"
            }
            val dailyChannel = NotificationChannel(
                CHANNEL_DAILY,
                "Ayat & Hadis Harian",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Kajian singkat ayat dan hadis pilihan setiap hari"
            }
            nm.createNotificationChannels(listOf(prayerChannel, worshipChannel, dailyChannel))
        }
    }

    fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    fun scheduleDailyReminder(
        context: Context,
        requestCode: Int,
        hour: Int,
        minute: Int,
        channelId: String,
        title: String,
        body: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SahlimReminderReceiver::class.java).apply {
            putExtra("channel_id", channelId)
            putExtra("notif_id", requestCode)
            putExtra("title", title)
            putExtra("body", body)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    fun cancelReminder(context: Context, requestCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, SahlimReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }
}

class SahlimReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        SahlimNotificationHelper.createChannels(context)
        val channelId = intent.getStringExtra("channel_id") ?: SahlimNotificationHelper.CHANNEL_PRAYER
        val notifId = intent.getIntExtra("notif_id", 1001)
        val title = intent.getStringExtra("title") ?: "Pengingat SAHLIM"
        val body = intent.getStringExtra("body") ?: "Saatnya menunaikan ibadah."
        SahlimNotificationHelper.showNotification(context, channelId, notifId, title, body)
    }
}

class SahlimBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            SahlimNotificationHelper.createChannels(context)
            // Re-register standard daily reminders
            SahlimNotificationHelper.scheduleDailyReminder(
                context, 2001, 5, 30,
                SahlimNotificationHelper.CHANNEL_DAILY,
                "Ayat & Hadis Harian SAHLIM",
                "Awali pagi dengan membaca ayat Al-Qur'an dan hadis pilihan hari ini."
            )
            SahlimNotificationHelper.scheduleDailyReminder(
                context, 2002, 18, 15,
                SahlimNotificationHelper.CHANNEL_WORSHIP,
                "Pengingat Tilawah & Zikir Petang",
                "Luangkan waktu sejenak untuk tilawah Al-Qur'an dan zikir petang."
            )
        }
    }
}
