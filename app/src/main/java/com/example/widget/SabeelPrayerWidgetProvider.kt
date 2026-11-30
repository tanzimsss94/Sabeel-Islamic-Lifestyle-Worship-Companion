package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.QuotesAndAdhkarCorpus
import com.example.data.local.EntityMappers.toDomain
import com.example.data.local.SabeelDatabase
import com.example.data.local.SettingsDataStore
import com.example.domain.Formatters
import com.example.domain.HijriCalendarEngine
import com.example.domain.I18n
import com.example.domain.PrayerKey
import com.example.domain.PrayerTimeCalculator
import com.example.domain.ProgressAndStreakEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

class SabeelPrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        if (appWidgetIds.isEmpty()) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateWidgetsNow(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        fun requestUpdate(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val ids = manager.getAppWidgetIds(ComponentName(appContext, SabeelPrayerWidgetProvider::class.java))
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    updateWidgetsNow(appContext, manager, ids)
                }
            }
        }

        private suspend fun updateWidgetsNow(
            context: Context,
            manager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val settings = SettingsDataStore(context).readSettingsOnce()
            val dao = SabeelDatabase.getInstance(context).sabeelDao()
            val logs = dao.getAllDailyLogsOnce().associate { it.dateKey to it.toDomain() }

            val today = LocalDate.now()
            val lang = settings.language
            val strings = I18n.stringsFor(lang)
            val schedule = PrayerTimeCalculator.calculate(today, settings)
            val hijri = HijriCalendarEngine.fromGregorian(today, settings.hijriAdjustmentDays)
            val nowSec = LocalTime.now().toSecondOfDay().toLong()
            val next = PrayerTimeCalculator.nextPrayer(schedule, nowSec)

            val todayLog = logs[today.toString()]
            val progress = ProgressAndStreakEngine.calculateDailyProgress(
                todayLog,
                QuotesAndAdhkarCorpus.morningAdhkar,
                QuotesAndAdhkarCorpus.eveningAdhkar,
                QuotesAndAdhkarCorpus.afterPrayerAdhkar
            )
            val streak = ProgressAndStreakEngine.calculateStreaks(logs, today)

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPendingIntent = PendingIntent.getActivity(
                context,
                3001,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val accentColor = context.getColor(R.color.sabeel_widget_accent)
            val defaultTextColor = context.getColor(R.color.sabeel_widget_text)
            val secondaryTextColor = context.getColor(R.color.sabeel_widget_text_secondary)

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_sabeel_prayer)
                views.setOnClickPendingIntent(R.id.widget_root, openPendingIntent)

                views.setTextViewText(R.id.widget_title, "${strings.appTitle} • ${strings.appSubtitle}")
                views.setTextViewText(R.id.widget_hijri_date, hijri.formatted(lang))
                views.setTextViewText(
                    R.id.widget_streak_pill,
                    "${strings.streakLabel} ${Formatters.formatNumber(streak.currentStreak, lang)}"
                )
                views.setTextViewText(
                    R.id.widget_progress_pill,
                    Formatters.formatPercent(progress.percent, lang)
                )
                views.setTextViewText(R.id.widget_next_label, strings.nextPrayer)
                views.setTextViewText(
                    R.id.widget_next_prayer,
                    "${strings.prayerName(next.prayer)} • ${Formatters.formatTime12h(next.timeMinutes, lang)}"
                )
                views.setTextViewText(
                    R.id.widget_fard_summary,
                    "${strings.fard} ${Formatters.formatNumber(progress.fardCount, lang)}/${Formatters.formatNumber(5, lang)}"
                )

                val cells = listOf(
                    Triple(PrayerKey.FAJR, R.id.widget_fajr_name, R.id.widget_fajr_time),
                    Triple(PrayerKey.DHUHR, R.id.widget_dhuhr_name, R.id.widget_dhuhr_time),
                    Triple(PrayerKey.ASR, R.id.widget_asr_name, R.id.widget_asr_time),
                    Triple(PrayerKey.MAGHRIB, R.id.widget_maghrib_name, R.id.widget_maghrib_time),
                    Triple(PrayerKey.ISHA, R.id.widget_isha_name, R.id.widget_isha_time)
                )
                cells.forEach { (key, nameId, timeId) ->
                    val done = todayLog?.prayer(key)?.fard == true
                    val isNext = next.prayer == key && !next.isTomorrow
                    val prefix = if (done) "✓ " else ""
                    views.setTextViewText(nameId, "$prefix${strings.prayerName(key)}")
                    views.setTextViewText(timeId, Formatters.formatCompactTime(schedule.timeFor(key), lang))
                    views.setTextColor(nameId, if (done || isNext) accentColor else secondaryTextColor)
                    views.setTextColor(timeId, if (done || isNext) accentColor else defaultTextColor)
                }

                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}
