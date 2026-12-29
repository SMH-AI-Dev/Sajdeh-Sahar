package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.db.UserEventEntity
import com.example.domain.CalendarEventLogic
import java.util.TimeZone

/**
 * Schedules, cancels, and reschedules personal calendar event reminders on AlarmManager.
 * Request codes use base 25000 + event.id to avoid colliding with azan/shift/personal alarms.
 */
object EventReminderScheduler {
    private const val REQ_CODE_BASE = 25000

    fun scheduleEvent(
        context: Context,
        event: UserEventEntity,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        val am = context.getSystemService(AlarmManager::class.java) ?: return false
        cancelEvent(context, event.id)
        if (!event.reminderEnabled) return false

        val triggerAt = CalendarEventLogic.computeNextReminderMillis(event, nowMillis, timeZone)
            ?: return false

        val intent = Intent(context, SabaSystemReceiver::class.java).apply {
            action = SabaNotificationHelper.ACTION_EVENT_ALARM
            putExtra(SabaNotificationHelper.EXTRA_EVENT_ID, event.id)
            putExtra(SabaNotificationHelper.EXTRA_EVENT_TITLE, event.title)
            putExtra(SabaNotificationHelper.EXTRA_EVENT_TIME, event.timeText)
            putExtra(SabaNotificationHelper.EXTRA_EVENT_NOTE, event.note)
            putExtra(SabaNotificationHelper.EXTRA_EVENT_CATEGORY, event.category)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCodeFor(event.id),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return runCatching {
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
            if (canExact) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
            }
            true
        }.getOrDefault(false)
    }

    fun cancelEvent(context: Context, eventId: Long) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val dummy = Intent(context, SabaSystemReceiver::class.java).apply {
            action = SabaNotificationHelper.ACTION_EVENT_ALARM
        }
        PendingIntent.getBroadcast(
            context,
            requestCodeFor(eventId),
            dummy,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let {
            am.cancel(it)
            it.cancel()
        }
    }

    fun rescheduleAll(
        context: Context,
        events: List<UserEventEntity>,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        val now = System.currentTimeMillis()
        var count = 0
        events.forEach { ev ->
            if (ev.reminderEnabled) {
                if (scheduleEvent(context, ev, now, timeZone)) count++
            } else {
                cancelEvent(context, ev.id)
            }
        }
        return count
    }

    private fun requestCodeFor(id: Long): Int = REQ_CODE_BASE + (id.toInt() and 0x1FFF)
}
