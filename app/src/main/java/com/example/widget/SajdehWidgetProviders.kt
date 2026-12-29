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
import com.example.data.db.SabaDatabase
import com.example.data.prefs.SabaPreferencesStore
import com.example.data.repo.SabaRepository
import com.example.domain.CitiesCatalog
import com.example.domain.PersianCalendarEngine
import com.example.domain.PrayerTimesEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.TimeZone

object SajdehWidgetUpdater {
    fun updateAll(context: Context) {
        val manager = AppWidgetManager.getInstance(context)
        val compactIds = manager.getAppWidgetIds(ComponentName(context, SajdehCompactWidgetProvider::class.java))
        val fullIds = manager.getAppWidgetIds(ComponentName(context, SajdehFullWidgetProvider::class.java))
        val clockIds = manager.getAppWidgetIds(ComponentName(context, SajdehClockWidgetProvider::class.java))
        if (compactIds.isEmpty() && fullIds.isEmpty() && clockIds.isEmpty()) return

        CoroutineScope(Dispatchers.IO).launch {
            CitiesCatalog.init(context)
            val prefs = SabaPreferencesStore(context).getSnapshot()
            val repo = SabaRepository(SabaDatabase.getInstance(context))
            val city = CitiesCatalog.byId(prefs.cityId)
            val cityTz = TimeZone.getTimeZone(city.timeZoneId)
            val todayJdn = PersianCalendarEngine.todayJdn(cityTz)
            val info = PersianCalendarEngine.getFullDate(todayJdn, prefs.hijriOffset)
            val todayIso = PersianCalendarEngine.formatIsoKey(todayJdn)
            val shift = repo.getShiftForDateOnce(todayIso)
            val prayers = PrayerTimesEngine.calculateForZone(
                date = info.gregorian,
                latitude = city.latitude,
                longitude = city.longitude,
                timeZoneId = city.timeZoneId,
                method = prefs.calculationMethod,
                asrMethod = prefs.asrMethod,
                adjustments = prefs.prayerAdjustments
            )
            val nowSec = PrayerTimesEngine.currentLocalSeconds(city.timeZoneId)
            val next = PrayerTimesEngine.getNextPrayer(prayers, nowSec)
            val pDigits = prefs.usePersianDigits
            val weekday = PersianCalendarEngine.persianWeekDays.getOrElse(info.dayOfWeekIndex) { "" }
            val jalali = "$weekday ${PersianCalendarEngine.formatPersianFull(info.persian, pDigits)}"
            val hijri = PersianCalendarEngine.formatHijriFull(info.hijri, pDigits)
            val gregorian = PersianCalendarEngine.formatGregorianFull(info.gregorian, pDigits)
            val nextTime = PrayerTimesEngine.formatMinutes(next.targetMinutes, pDigits)
            val shiftLabel = shift?.second?.name ?: "بدون شیفت"
            val shiftSub = shift?.let { (assign, tmpl) ->
                val span = if (tmpl.durationMinutes > 0) {
                    PersianCalendarEngine.formatDigits("${tmpl.startTime}-${tmpl.endTime}", pDigits)
                } else "استراحت"
                val note = if (prefs.notifShowShiftNotesPublic) {
                    assign.note.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                } else ""
                "شیفت: ${tmpl.name} ($span)$note"
            } ?: "سجده سحر • The Dawn of Devotion"

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                90,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            if (compactIds.isNotEmpty()) {
                val views = RemoteViews(context.packageName, R.layout.widget_sajdeh_compact).apply {
                    setTextViewText(R.id.wc_jalali, jalali)
                    setTextViewText(R.id.wc_hijri_prayer, "$hijri • ${city.nameFa}")
                    setTextViewText(R.id.wc_shift, shiftLabel)
                    setTextViewText(R.id.wc_next_prayer, "${next.key.labelFa} $nextTime")
                    setOnClickPendingIntent(R.id.widget_compact_root, openPending)
                }
                compactIds.forEach { manager.updateAppWidget(it, views) }
            }

            if (fullIds.isNotEmpty()) {
                val views = RemoteViews(context.packageName, R.layout.widget_sajdeh_full).apply {
                    setTextViewText(R.id.wf_jalali, jalali)
                    setTextViewText(R.id.wf_subdates, "$hijri  •  $gregorian")
                    setTextViewText(R.id.wf_shift, shiftLabel)
                    setTextViewText(R.id.wf_fajr, PrayerTimesEngine.formatMinutes(prayers.fajrMinutes, pDigits))
                    setTextViewText(R.id.wf_sunrise, PrayerTimesEngine.formatMinutes(prayers.sunriseMinutes, pDigits))
                    setTextViewText(R.id.wf_dhuhr, PrayerTimesEngine.formatMinutes(prayers.dhuhrMinutes, pDigits))
                    setTextViewText(R.id.wf_maghrib, PrayerTimesEngine.formatMinutes(prayers.maghribMinutes, pDigits))
                    setTextViewText(R.id.wf_midnight, PrayerTimesEngine.formatMinutes(prayers.midnightMinutes, pDigits))
                    setTextViewText(R.id.wf_footer, shiftSub)
                    setTextViewText(R.id.wf_city_next, "${city.nameFa} • ${next.key.labelFa} $nextTime")
                    setOnClickPendingIntent(R.id.widget_full_root, openPending)
                }
                fullIds.forEach { manager.updateAppWidget(it, views) }
            }
            if (clockIds.isNotEmpty()) {
                val clockTzId = if (prefs.clockUseCityTimeZone) city.timeZoneId else TimeZone.getDefault().id
                val views = RemoteViews(context.packageName, R.layout.widget_sajdeh_clock).apply {
                    setString(R.id.wclk_time, "setTimeZone", clockTzId)
                    if (prefs.clockUse24Hour) {
                        setCharSequence(R.id.wclk_time, "setFormat24Hour", "HH:mm")
                        setCharSequence(R.id.wclk_time, "setFormat12Hour", "HH:mm")
                    } else {
                        setCharSequence(R.id.wclk_time, "setFormat24Hour", "h:mm a")
                        setCharSequence(R.id.wclk_time, "setFormat12Hour", "h:mm a")
                    }
                    setTextViewText(R.id.wclk_date, if (prefs.clockShowDate) jalali else city.nameFa)
                    setTextViewText(
                        R.id.wclk_sub,
                        if (prefs.clockShowHijri) "$hijri • ${city.nameFa}" else city.nameFa
                    )
                    setTextViewText(
                        R.id.wclk_prayer,
                        if (prefs.clockShowNextPrayer) {
                            "اذان بعدی: ${next.key.labelFa} ساعت $nextTime (${city.nameFa})"
                        } else {
                            "سجده سحر • The Dawn of Devotion"
                        }
                    )
                    setOnClickPendingIntent(R.id.widget_clock_root, openPending)
                }
                clockIds.forEach { manager.updateAppWidget(it, views) }
            }
        }
    }
}

class SajdehCompactWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        SajdehWidgetUpdater.updateAll(context)
    }
}

class SajdehFullWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        SajdehWidgetUpdater.updateAll(context)
    }
}

class SajdehClockWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        SajdehWidgetUpdater.updateAll(context)
    }
}
