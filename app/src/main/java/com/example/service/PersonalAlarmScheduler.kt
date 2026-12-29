package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import com.example.R
import com.example.data.db.PersonalAlarmEntity
import com.example.domain.AlarmSoundOption
import com.example.domain.PersonalAlarmLogic
import java.util.TimeZone

/**
 * Schedules, cancels, snoozes, and previews user-created personal alarms.
 * Completely independent from prayer/azan and shift alarms.
 * Request codes use base 7000 + alarm.id (plus snooze offset 15000 + alarm.id).
 */
object PersonalAlarmScheduler {
    private const val REQ_CODE_BASE = 7000
    private const val SNOOZE_REQ_CODE_BASE = 15000

    private var activePreviewRingtone: Ringtone? = null

    fun canScheduleExact(context: Context): Boolean {
        val am = context.getSystemService(AlarmManager::class.java) ?: return false
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
    }

    fun scheduleAlarm(
        context: Context,
        alarm: PersonalAlarmEntity,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Boolean {
        val am = context.getSystemService(AlarmManager::class.java) ?: return false
        cancelAlarm(context, alarm.id)
        if (!alarm.enabled) return false

        val triggerAt = PersonalAlarmLogic.computeNextTriggerMillis(alarm, nowMillis, timeZone)
            ?: return false

        val pi = alarmPendingIntent(context, alarm, requestCodeFor(alarm.id))
        return scheduleSafe(context, am, triggerAt, pi)
    }

    fun scheduleSnooze(
        context: Context,
        alarm: PersonalAlarmEntity,
        snoozeMinutes: Int = alarm.snoozeMinutes.coerceIn(1, 60)
    ): Boolean {
        val am = context.getSystemService(AlarmManager::class.java) ?: return false
        val triggerAt = System.currentTimeMillis() + snoozeMinutes * 60_000L
        val pi = alarmPendingIntent(context, alarm, snoozeRequestCodeFor(alarm.id))
        return scheduleSafe(context, am, triggerAt, pi)
    }

    fun cancelAlarm(context: Context, alarmId: Long) {
        val am = context.getSystemService(AlarmManager::class.java) ?: return
        val dummy = Intent(context, SabaSystemReceiver::class.java).apply {
            action = SabaNotificationHelper.ACTION_PERSONAL_ALARM
        }
        PendingIntent.getBroadcast(
            context,
            requestCodeFor(alarmId),
            dummy,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let {
            am.cancel(it)
            it.cancel()
        }
        PendingIntent.getBroadcast(
            context,
            snoozeRequestCodeFor(alarmId),
            dummy,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )?.let {
            am.cancel(it)
            it.cancel()
        }
    }

    fun rescheduleAll(
        context: Context,
        alarms: List<PersonalAlarmEntity>,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Int {
        val now = System.currentTimeMillis()
        var scheduledCount = 0
        alarms.forEach { alarm ->
            if (alarm.enabled) {
                if (scheduleAlarm(context, alarm, now, timeZone)) {
                    scheduledCount++
                }
            } else {
                cancelAlarm(context, alarm.id)
            }
        }
        return scheduledCount
    }

    fun soundUriFor(context: Context, soundKey: String): Uri? {
        val customUri = PersonalAlarmLogic.extractCustomRingtoneUri(soundKey)
        if (customUri != null) {
            return runCatching { Uri.parse(customUri) }.getOrNull()
                ?: Uri.parse("android.resource://${context.packageName}/${R.raw.sajdeh_soft_chime}")
        }
        return when (PersonalAlarmLogic.soundOptionFor(soundKey)) {
            AlarmSoundOption.CHIME -> Uri.parse("android.resource://${context.packageName}/${R.raw.sajdeh_soft_chime}")
            AlarmSoundOption.DEFAULT_ALARM ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            AlarmSoundOption.NOTIFICATION_TONE ->
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            AlarmSoundOption.VIBRATE_ONLY -> null
        }
    }

    fun resolveRingtoneTitle(context: Context, soundKey: String): String {
        val customUri = PersonalAlarmLogic.extractCustomRingtoneUri(soundKey) ?: return PersonalAlarmLogic.soundOptionFor(soundKey).titleFa
        return runCatching {
            val ringtone = RingtoneManager.getRingtone(context, Uri.parse(customUri))
            ringtone?.getTitle(context)?.takeIf { it.isNotBlank() } ?: "آهنگ انتخابی گوشی"
        }.getOrDefault("آهنگ انتخابی گوشی")
    }

    fun previewSound(context: Context, soundKey: String): Boolean {
        stopPreview()
        val uri = soundUriFor(context, soundKey) ?: return false
        return runCatching {
            val ringtone = RingtoneManager.getRingtone(context, uri) ?: return false
            activePreviewRingtone = ringtone
            ringtone.play()
            true
        }.getOrDefault(false)
    }

    fun previewUri(context: Context, uriString: String): Boolean {
        stopPreview()
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return false
        return runCatching {
            val ringtone = RingtoneManager.getRingtone(context, uri) ?: return false
            activePreviewRingtone = ringtone
            ringtone.play()
            true
        }.getOrDefault(false)
    }

    fun stopPreview() {
        runCatching { activePreviewRingtone?.stop() }
        activePreviewRingtone = null
    }

    private fun alarmPendingIntent(
        context: Context,
        alarm: PersonalAlarmEntity,
        reqCode: Int
    ): PendingIntent {
        val intent = Intent(context, SabaSystemReceiver::class.java).apply {
            action = SabaNotificationHelper.ACTION_PERSONAL_ALARM
            putExtra(SabaNotificationHelper.EXTRA_ALARM_ID, alarm.id)
            putExtra(SabaNotificationHelper.EXTRA_ALARM_TITLE, alarm.title)
            putExtra(SabaNotificationHelper.EXTRA_ALARM_SOUND_KEY, alarm.soundKey)
            putExtra(SabaNotificationHelper.EXTRA_ALARM_VIBRATE, alarm.vibrate)
            putExtra(SabaNotificationHelper.EXTRA_ALARM_SNOOZE_MIN, alarm.snoozeMinutes)
            putExtra(SabaNotificationHelper.EXTRA_ALARM_GRADUAL_VOLUME, alarm.gradualVolume)
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun scheduleSafe(
        context: Context,
        am: AlarmManager,
        triggerAtMillis: Long,
        pi: PendingIntent
    ): Boolean = runCatching {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()) {
            val openIntent = Intent(context, com.example.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val showPi = PendingIntent.getActivity(
                context,
                8888,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            am.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, showPi), pi)
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
        true
    }.getOrElse {
        runCatching {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            true
        }.getOrDefault(false)
    }

    private fun requestCodeFor(id: Long): Int = REQ_CODE_BASE + (id.toInt() and 0x1FFF)
    private fun snoozeRequestCodeFor(id: Long): Int = SNOOZE_REQ_CODE_BASE + (id.toInt() and 0x1FFF)
}
