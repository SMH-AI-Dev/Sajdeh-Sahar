package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.db.ShiftAssignmentEntity
import com.example.data.db.ShiftTemplateEntity
import com.example.data.prefs.SabaPreferences
import com.example.domain.CitiesCatalog
import com.example.domain.PersianCalendarEngine
import com.example.domain.PrayerKey
import com.example.domain.PrayerTimesEngine
import java.util.Calendar
import java.util.TimeZone

object AzanAlarmScheduler {
    fun scheduleDailyAlarms(
        context: Context,
        prefs: SabaPreferences,
        upcomingShift: Pair<Int, Pair<ShiftAssignmentEntity, ShiftTemplateEntity>>? = null
    ) {
        CitiesCatalog.init(context)
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val city = CitiesCatalog.byId(prefs.cityId)
        val cityTz = TimeZone.getTimeZone(city.timeZoneId)
        val todayJdn = PersianCalendarEngine.todayJdn(cityTz)
        val info = PersianCalendarEngine.getFullDate(todayJdn, prefs.hijriOffset)
        val times = PrayerTimesEngine.calculateForZone(
            date = info.gregorian,
            latitude = city.latitude,
            longitude = city.longitude,
            timeZoneId = city.timeZoneId,
            method = prefs.calculationMethod,
            asrMethod = prefs.asrMethod,
            adjustments = prefs.prayerAdjustments
        )

        val entries = listOf(
            Triple("اذان صبح", times.fajrMinutes, prefs.azanFajrEnabled),
            Triple("اذان ظهر", times.dhuhrMinutes, prefs.azanDhuhrEnabled),
            Triple("اذان عصر", times.asrMinutes, prefs.azanAsrEnabled),
            Triple("اذان مغرب", times.maghribMinutes, prefs.azanMaghribEnabled),
            Triple("اذان عشاء", times.ishaMinutes, prefs.azanIshaEnabled)
        )

        val nowMs = System.currentTimeMillis()
        entries.forEachIndexed { idx, (labelFa, minutes, enabled) ->
            // 1. Exact Azan alarm
            val azanIntent = Intent(context, SabaSystemReceiver::class.java).apply {
                action = SabaNotificationHelper.ACTION_AZAN_ALARM
                putExtra(SabaNotificationHelper.EXTRA_PRAYER_LABEL, labelFa)
                putExtra(SabaNotificationHelper.EXTRA_CITY_NAME, city.nameFa)
            }
            val azanPi = PendingIntent.getBroadcast(
                context,
                300 + idx,
                azanIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(azanPi)
            if (enabled) {
                val cal = nextOccurrenceMillis(minutes, cityTz, nowMs)
                scheduleSafe(alarmManager, cal, azanPi)
            }

            // 2. Pre-Azan reminder alarm
            val preIntent = Intent(context, SabaSystemReceiver::class.java).apply {
                action = SabaNotificationHelper.ACTION_PRE_AZAN_ALARM
                putExtra(SabaNotificationHelper.EXTRA_PRAYER_LABEL, labelFa)
                putExtra(SabaNotificationHelper.EXTRA_CITY_NAME, city.nameFa)
                putExtra(SabaNotificationHelper.EXTRA_MINUTES_LEFT, prefs.preAzanMinutes)
            }
            val prePi = PendingIntent.getBroadcast(
                context,
                400 + idx,
                preIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(prePi)
            if (enabled && prefs.preAzanEnabled) {
                val preMin = (minutes - prefs.preAzanMinutes + 1440) % 1440
                val cal = nextOccurrenceMillis(preMin, cityTz, nowMs)
                scheduleSafe(alarmManager, cal, prePi)
            }
        }

        // 3. Work Shift reminder alarm
        val shiftIntent = Intent(context, SabaSystemReceiver::class.java).apply {
            action = SabaNotificationHelper.ACTION_SHIFT_ALARM
        }
        val oldShiftPi = PendingIntent.getBroadcast(
            context,
            500,
            shiftIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(oldShiftPi)

        if (prefs.shiftReminderEnabled && upcomingShift != null) {
            val (dayOffset, pair) = upcomingShift
            val tmpl = pair.second
            if (tmpl.durationMinutes > 0) {
                val parts = tmpl.startTime.split(":")
                val sh = parts.getOrNull(0)?.toIntOrNull()
                val sm = parts.getOrNull(1)?.toIntOrNull()
                if (sh != null && sm != null) {
                    val cal = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, dayOffset)
                        set(Calendar.HOUR_OF_DAY, sh)
                        set(Calendar.MINUTE, sm)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                        add(Calendar.MINUTE, -prefs.shiftReminderMinutes)
                    }
                    if (cal.timeInMillis > nowMs) {
                        val filledIntent = Intent(context, SabaSystemReceiver::class.java).apply {
                            action = SabaNotificationHelper.ACTION_SHIFT_ALARM
                            putExtra(SabaNotificationHelper.EXTRA_SHIFT_NAME, tmpl.name)
                            putExtra(SabaNotificationHelper.EXTRA_SHIFT_TIME, tmpl.startTime)
                            putExtra(SabaNotificationHelper.EXTRA_MINUTES_LEFT, prefs.shiftReminderMinutes)
                        }
                        val filledPi = PendingIntent.getBroadcast(
                            context,
                            500,
                            filledIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        scheduleSafe(alarmManager, cal.timeInMillis, filledPi)
                    }
                }
            }
        }
    }

    private fun nextOccurrenceMillis(minuteOfDay: Int, timeZone: TimeZone, nowMs: Long): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, minuteOfDay / 60)
            set(Calendar.MINUTE, minuteOfDay % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMs) add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun scheduleSafe(alarmManager: AlarmManager, triggerAtMillis: Long, pi: PendingIntent) {
        runCatching {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        }
    }
}
