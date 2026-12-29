package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.db.SabaDatabase
import com.example.data.prefs.SabaPreferencesStore
import com.example.data.repo.SabaRepository
import com.example.domain.CitiesCatalog
import com.example.domain.PersianCalendarEngine
import com.example.widget.SajdehWidgetUpdater
import java.util.TimeZone
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SabaSystemReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                CitiesCatalog.init(context)
                val prefs = SabaPreferencesStore(context).getSnapshot()
                val repo = SabaRepository(SabaDatabase.getInstance(context))
                val cityTz = TimeZone.getTimeZone(CitiesCatalog.byId(prefs.cityId).timeZoneId)
                val todayJdn = PersianCalendarEngine.todayJdn(cityTz)
                val upcomingShift = findUpcomingShift(repo, todayJdn)
                val personalAlarms = repo.getAllAlarmsOnce()
                val calendarEvents = repo.getAllEventsOnce()
                when (action) {
                    Intent.ACTION_BOOT_COMPLETED,
                    Intent.ACTION_DATE_CHANGED,
                    Intent.ACTION_TIME_CHANGED,
                    Intent.ACTION_TIMEZONE_CHANGED,
                    Intent.ACTION_MY_PACKAGE_REPLACED,
                    SabaNotificationHelper.ACTION_REFRESH_STATUS -> {
                        if (prefs.persistentNotifEnabled) {
                            PersistentStatusService.startOrUpdate(context)
                        }
                        AzanAlarmScheduler.scheduleDailyAlarms(context, prefs, upcomingShift)
                        PersonalAlarmScheduler.rescheduleAll(context, personalAlarms)
                        EventReminderScheduler.rescheduleAll(context, calendarEvents)
                        SajdehWidgetUpdater.updateAll(context)
                    }
                    SabaNotificationHelper.ACTION_AZAN_ALARM -> {
                        val prayerLabel = intent.getStringExtra(SabaNotificationHelper.EXTRA_PRAYER_LABEL) ?: "اوقات شرعی"
                        val cityName = intent.getStringExtra(SabaNotificationHelper.EXTRA_CITY_NAME) ?: "تهران"
                        SabaNotificationHelper.showAzanNotification(
                            context = context,
                            prayerLabel = prayerLabel,
                            cityName = cityName,
                            soundMode = prefs.azanSoundMode,
                            customRingtoneUri = prefs.azanCustomRingtoneUri,
                            enableFullScreen = prefs.azanFullScreenAlarm,
                            usePersianDigits = prefs.usePersianDigits
                        )
                        AzanAlarmScheduler.scheduleDailyAlarms(context, prefs, upcomingShift)
                        SajdehWidgetUpdater.updateAll(context)
                    }
                    SabaNotificationHelper.ACTION_PRE_AZAN_ALARM -> {
                        val prayerLabel = intent.getStringExtra(SabaNotificationHelper.EXTRA_PRAYER_LABEL) ?: "اوقات شرعی"
                        val cityName = intent.getStringExtra(SabaNotificationHelper.EXTRA_CITY_NAME) ?: "تهران"
                        val minsLeft = intent.getIntExtra(SabaNotificationHelper.EXTRA_MINUTES_LEFT, prefs.preAzanMinutes)
                        SabaNotificationHelper.showPreAzanNotification(
                            context,
                            prayerLabel,
                            cityName,
                            minsLeft,
                            prefs.azanSoundMode,
                            prefs.usePersianDigits
                        )
                    }
                    SabaNotificationHelper.ACTION_SHIFT_ALARM -> {
                        val name = intent.getStringExtra(SabaNotificationHelper.EXTRA_SHIFT_NAME) ?: "شیفت کاری"
                        val startTime = intent.getStringExtra(SabaNotificationHelper.EXTRA_SHIFT_TIME) ?: ""
                        val minsLeft = intent.getIntExtra(SabaNotificationHelper.EXTRA_MINUTES_LEFT, prefs.shiftReminderMinutes)
                        SabaNotificationHelper.showShiftReminderNotification(
                            context,
                            name,
                            startTime,
                            minsLeft,
                            prefs.usePersianDigits
                        )
                        AzanAlarmScheduler.scheduleDailyAlarms(context, prefs, findUpcomingShift(repo, todayJdn))
                    }
                    SabaNotificationHelper.ACTION_PERSONAL_ALARM -> {
                        val alarmId = intent.getLongExtra(SabaNotificationHelper.EXTRA_ALARM_ID, -1L)
                        val title = intent.getStringExtra(SabaNotificationHelper.EXTRA_ALARM_TITLE) ?: "زنگ شخصی"
                        val soundKey = intent.getStringExtra(SabaNotificationHelper.EXTRA_ALARM_SOUND_KEY) ?: "chime"
                        val vibrate = intent.getBooleanExtra(SabaNotificationHelper.EXTRA_ALARM_VIBRATE, true)
                        val snoozeMin = intent.getIntExtra(SabaNotificationHelper.EXTRA_ALARM_SNOOZE_MIN, 10)
                        val gradualVolume = intent.getBooleanExtra(SabaNotificationHelper.EXTRA_ALARM_GRADUAL_VOLUME, true)
                        SabaNotificationHelper.showPersonalAlarmNotification(
                            context = context,
                            alarmId = alarmId,
                            title = title,
                            soundKey = soundKey,
                            vibrate = vibrate,
                            snoozeMinutes = snoozeMin,
                            gradualVolume = gradualVolume,
                            usePersianDigits = prefs.usePersianDigits
                        )
                        if (alarmId > 0L) {
                            val alarm = repo.getAlarmById(alarmId)
                            if (alarm != null) {
                                if (alarm.repeatMode == "ONCE") {
                                    repo.updateAlarm(alarm.copy(enabled = false))
                                } else {
                                    PersonalAlarmScheduler.scheduleAlarm(context, alarm)
                                }
                            }
                        }
                    }
                    SabaNotificationHelper.ACTION_EVENT_ALARM -> {
                        val eventId = intent.getLongExtra(SabaNotificationHelper.EXTRA_EVENT_ID, -1L)
                        val title = intent.getStringExtra(SabaNotificationHelper.EXTRA_EVENT_TITLE) ?: "یادآور تقویم"
                        val timeText = intent.getStringExtra(SabaNotificationHelper.EXTRA_EVENT_TIME) ?: ""
                        val note = intent.getStringExtra(SabaNotificationHelper.EXTRA_EVENT_NOTE) ?: ""
                        SabaNotificationHelper.showEventReminderNotification(
                            context = context,
                            eventId = eventId,
                            title = title,
                            timeText = timeText,
                            note = note,
                            usePersianDigits = prefs.usePersianDigits
                        )
                        if (eventId > 0L) {
                            val ev = repo.getEventById(eventId)
                            if (ev != null) {
                                if (ev.repeatYearlyJalali) {
                                    EventReminderScheduler.scheduleEvent(context, ev)
                                } else {
                                    repo.updateEvent(ev.copy(reminderEnabled = false))
                                }
                            }
                        }
                    }
                    SabaNotificationHelper.ACTION_PERSONAL_ALARM_SNOOZE -> {
                        val alarmId = intent.getLongExtra(SabaNotificationHelper.EXTRA_ALARM_ID, -1L)
                        if (alarmId > 0L) {
                            SabaNotificationHelper.cancelPersonalAlarmNotification(context, alarmId)
                            val alarm = repo.getAlarmById(alarmId)
                            if (alarm != null) {
                                PersonalAlarmScheduler.scheduleSnooze(context, alarm)
                            }
                        }
                    }
                    SabaNotificationHelper.ACTION_PERSONAL_ALARM_DISMISS -> {
                        val alarmId = intent.getLongExtra(SabaNotificationHelper.EXTRA_ALARM_ID, -1L)
                        if (alarmId > 0L) {
                            SabaNotificationHelper.cancelPersonalAlarmNotification(context, alarmId)
                        }
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun findUpcomingShift(
        repo: SabaRepository,
        todayJdn: Int
    ): Pair<Int, Pair<com.example.data.db.ShiftAssignmentEntity, com.example.data.db.ShiftTemplateEntity>>? {
        for (offset in 0..1) {
            val iso = PersianCalendarEngine.formatIsoKey(todayJdn + offset)
            val pair = repo.getShiftForDateOnce(iso)
            if (pair != null && pair.second.durationMinutes > 0) {
                return offset to pair
            }
        }
        return null
    }
}
