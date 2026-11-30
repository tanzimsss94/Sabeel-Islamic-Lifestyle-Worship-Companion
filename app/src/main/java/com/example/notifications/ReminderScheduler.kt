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
import com.example.data.local.SettingsDataStore
import com.example.domain.AppLanguage
import com.example.domain.AppSettings
import com.example.domain.DailyPrayerSchedule
import com.example.domain.Formatters
import com.example.domain.I18n
import com.example.domain.PrayerKey
import com.example.domain.PrayerTimeCalculator
import com.example.domain.ReminderSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

data class InAppReminderBanner(
    val id: String,
    val title: String,
    val subtitle: String
)

/**
 * Isolated reminder scheduling module (native AlarmManager + NotificationManager + In-App Banner).
 * Respects Quiet Hours, before-prayer offset (5-30m), per-prayer switches, snooze, and adhkar cues.
 */
object ReminderScheduler {

    const val CHANNEL_ID = "sabeel_gentle_reminders"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"
    const val EXTRA_NOTIF_ID = "extra_notif_id"
    const val EXTRA_SNOOZE_MIN = "extra_snooze_min"
    const val ACTION_SNOOZE = "com.example.sabeel.ACTION_SNOOZE"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Sabeel Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Gentle reminders for prayers, morning/evening adhkar, and witr"
            }
            manager.createNotificationChannel(channel)
        }
    }

    fun isInQuietHours(minuteOfDay: Int, settings: ReminderSettings): Boolean {
        if (!settings.quietHoursEnabled) return false
        val start = ((settings.quietStartMinutes % 1440) + 1440) % 1440
        val end = ((settings.quietEndMinutes % 1440) + 1440) % 1440
        val m = ((minuteOfDay % 1440) + 1440) % 1440
        return if (start <= end) {
            m in start until end
        } else {
            m >= start || m < end
        }
    }

    fun scheduleAllForTodayAndTomorrow(context: Context, settings: AppSettings) {
        ensureChannel(context)
        cancelAll(context)
        if (!settings.reminders.enabled) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val strings = I18n.stringsFor(settings.language)
        val today = LocalDate.now()
        val nowMs = System.currentTimeMillis()
        val zone = ZoneId.systemDefault()

        var requestCode = 1001
        listOf(today, today.plusDays(1)).forEach { date ->
            val schedule = PrayerTimeCalculator.calculate(date, settings)
            // Before-prayer reminders
            PrayerKey.entries.forEach { key ->
                if (settings.reminders.prayerEnabled[key] == true) {
                    val prayerMin = schedule.timeFor(key)
                    val triggerMin = (prayerMin - settings.reminders.beforePrayerMinutes).coerceAtLeast(0)
                    if (!isInQuietHours(triggerMin, settings.reminders)) {
                        val triggerMs = LocalDateTime.of(date, LocalTime.of(triggerMin / 60, triggerMin % 60))
                            .atZone(zone).toInstant().toEpochMilli()
                        if (triggerMs > nowMs + 5_000) {
                            val title = strings.prayerName(key)
                            val body = if (settings.language == AppLanguage.BN) {
                                "${Formatters.formatNumber(settings.reminders.beforePrayerMinutes, AppLanguage.BN)} মিনিট পর ${strings.prayerName(key)} (${Formatters.formatTime12h(prayerMin, AppLanguage.BN)})"
                            } else {
                                "${strings.prayerName(key)} in ${settings.reminders.beforePrayerMinutes} min (${Formatters.formatTime12h(prayerMin, AppLanguage.EN)})"
                            }
                            scheduleAlarm(alarmManager, context, requestCode++, triggerMs, title, body, settings.reminders.snoozeMinutes)
                        }
                    }
                }
            }

            // Morning adhkar (after Fajr + 20m)
            if (settings.reminders.morningAdhkarEnabled) {
                val triggerMin = (schedule.fajr + 20).coerceAtMost(1435)
                if (!isInQuietHours(triggerMin, settings.reminders)) {
                    val triggerMs = LocalDateTime.of(date, LocalTime.of(triggerMin / 60, triggerMin % 60))
                        .atZone(zone).toInstant().toEpochMilli()
                    if (triggerMs > nowMs + 5_000) {
                        scheduleAlarm(
                            alarmManager,
                            context,
                            requestCode++,
                            triggerMs,
                            strings.morningAdhkarReminder,
                            if (settings.language == AppLanguage.BN) "শান্ত মনে সকালের মাসনুন জিকির পাঠ করুন" else "Take a quiet moment for morning adhkar",
                            settings.reminders.snoozeMinutes
                        )
                    }
                }
            }

            // Evening adhkar (after Asr + 30m)
            if (settings.reminders.eveningAdhkarEnabled) {
                val triggerMin = (schedule.asr + 30).coerceAtMost(1435)
                if (!isInQuietHours(triggerMin, settings.reminders)) {
                    val triggerMs = LocalDateTime.of(date, LocalTime.of(triggerMin / 60, triggerMin % 60))
                        .atZone(zone).toInstant().toEpochMilli()
                    if (triggerMs > nowMs + 5_000) {
                        scheduleAlarm(
                            alarmManager,
                            context,
                            requestCode++,
                            triggerMs,
                            strings.eveningAdhkarReminder,
                            if (settings.language == AppLanguage.BN) "সন্ধ্যার মাসনুন জিকিরের সময় হয়েছে" else "A gentle cue for evening adhkar",
                            settings.reminders.snoozeMinutes
                        )
                    }
                }
            }

            // Witr reminder (after Isha + 90m)
            if (settings.reminders.witrReminderEnabled) {
                val triggerMin = (schedule.isha + 90).coerceAtMost(1430)
                if (!isInQuietHours(triggerMin, settings.reminders)) {
                    val triggerMs = LocalDateTime.of(date, LocalTime.of(triggerMin / 60, triggerMin % 60))
                        .atZone(zone).toInstant().toEpochMilli()
                    if (triggerMs > nowMs + 5_000) {
                        scheduleAlarm(
                            alarmManager,
                            context,
                            requestCode++,
                            triggerMs,
                            strings.witrReminder,
                            if (settings.language == AppLanguage.BN) "ঘুমানোর আগে বিতর নামাজের নরম স্মরণিকা" else "Gentle reminder to pray Witr before rest",
                            settings.reminders.snoozeMinutes
                        )
                    }
                }
            }

            // Daily Amal reminder (20:30)
            if (settings.reminders.dailyAmalReminderEnabled) {
                val triggerMin = 20 * 60 + 30
                if (!isInQuietHours(triggerMin, settings.reminders)) {
                    val triggerMs = LocalDateTime.of(date, LocalTime.of(20, 30))
                        .atZone(zone).toInstant().toEpochMilli()
                    if (triggerMs > nowMs + 5_000) {
                        scheduleAlarm(
                            alarmManager,
                            context,
                            requestCode++,
                            triggerMs,
                            strings.dailyAmalReminder,
                            if (settings.language == AppLanguage.BN) "আজকের ইবাদত ও ভালো কাজ এক নজরে দেখে নিন" else "Review your daily worship and reflection",
                            settings.reminders.snoozeMinutes
                        )
                    }
                }
            }
        }
    }

    fun scheduleSnooze(context: Context, title: String, body: String, snoozeMinutes: Int) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerMs = System.currentTimeMillis() + snoozeMinutes.coerceIn(1, 60) * 60_000L
        scheduleAlarm(alarmManager, context, 1999, triggerMs, title, body, snoozeMinutes)
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        for (code in 1001..1040) {
            val intent = Intent(context, ReminderBroadcastReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        }
    }

    private fun scheduleAlarm(
        alarmManager: AlarmManager,
        context: Context,
        requestCode: Int,
        triggerAtMillis: Long,
        title: String,
        body: String,
        snoozeMinutes: Int
    ) {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_NOTIF_ID, requestCode)
            putExtra(EXTRA_SNOOZE_MIN, snoozeMinutes)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
    }

    /**
     * Pure evaluator for the in-app reminder banner when Sabeel is open.
     */
    fun evaluateInAppBanner(
        schedule: DailyPrayerSchedule,
        settings: AppSettings,
        nowMinutes: Int,
        dismissedIds: Set<String>
    ): InAppReminderBanner? {
        if (!settings.reminders.enabled) return null
        if (isInQuietHours(nowMinutes, settings.reminders)) return null

        val strings = I18n.stringsFor(settings.language)
        val offset = settings.reminders.beforePrayerMinutes
        for (key in PrayerKey.entries) {
            if (settings.reminders.prayerEnabled[key] != true) continue
            val pMin = schedule.timeFor(key)
            val diff = pMin - nowMinutes
            if (diff in 1..offset) {
                val id = "prayer_${schedule.date}_${key.id}"
                if (id !in dismissedIds) {
                    val title = if (settings.language == AppLanguage.BN) {
                        "${strings.prayerName(key)} শুরু হতে ${Formatters.formatNumber(diff, AppLanguage.BN)} মিনিট বাকি"
                    } else {
                        "${strings.prayerName(key)} starts in $diff min"
                    }
                    val subtitle = Formatters.formatTime12h(pMin, settings.language)
                    return InAppReminderBanner(id = id, title = title, subtitle = subtitle)
                }
            }
        }
        return null
    }
}

class ReminderBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Sabeel"
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: ""
        val notifId = intent.getIntExtra(ReminderScheduler.EXTRA_NOTIF_ID, 2001)
        val snoozeMin = intent.getIntExtra(ReminderScheduler.EXTRA_SNOOZE_MIN, 10)

        if (intent.action == ReminderScheduler.ACTION_SNOOZE) {
            NotificationManagerCompat.from(context).cancel(notifId)
            ReminderScheduler.scheduleSnooze(context, title, body, snoozeMin)
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        ReminderScheduler.ensureChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            action = ReminderScheduler.ACTION_SNOOZE
            putExtra(ReminderScheduler.EXTRA_TITLE, title)
            putExtra(ReminderScheduler.EXTRA_BODY, body)
            putExtra(ReminderScheduler.EXTRA_NOTIF_ID, notifId)
            putExtra(ReminderScheduler.EXTRA_SNOOZE_MIN, snoozeMin)
        }
        val snoozePi = PendingIntent.getBroadcast(
            context,
            notifId + 5000,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .addAction(0, "Snooze ${snoozeMin}m", snoozePi)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = SettingsDataStore(context).readSettingsOnce()
                ReminderScheduler.scheduleAllForTodayAndTomorrow(context, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
