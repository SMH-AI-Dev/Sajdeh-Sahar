package com.example.domain

import com.example.data.db.PersonalAlarmEntity
import java.util.Calendar
import java.util.TimeZone

enum class AlarmRepeatMode(val titleFa: String) {
    ONCE("یک‌بار"),
    DAILY("هر روز"),
    WEEKDAYS("روزهای منتخب هفته"),
    INTERVAL_DAYS("هر چند روز یک‌بار")
}

enum class AlarmSoundOption(val key: String, val titleFa: String) {
    CHIME("chime", "زنگ ملایم سجده سحر"),
    DEFAULT_ALARM("default_alarm", "زنگ پیش‌فرض گوشی"),
    NOTIFICATION_TONE("notification", "صدای کوتاه اعلان"),
    VIBRATE_ONLY("silent", "بی‌صدا (فقط لرزش)")
}

object PersonalAlarmLogic {
    const val CUSTOM_URI_PREFIX = "uri:"

    fun isCustomRingtoneUri(soundKey: String): Boolean = soundKey.startsWith(CUSTOM_URI_PREFIX) && soundKey.length > CUSTOM_URI_PREFIX.length

    fun extractCustomRingtoneUri(soundKey: String): String? =
        soundKey.takeIf { isCustomRingtoneUri(it) }?.removePrefix(CUSTOM_URI_PREFIX)

    fun encodeCustomRingtoneUri(uriString: String): String = "$CUSTOM_URI_PREFIX$uriString"

    /**
     * Bit indices for weekday selection mask:
     * matches `Calendar.DAY_OF_WEEK - 1` (0=Sun, 1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri, 6=Sat).
     */
    val orderedPersianWeekDays: List<Pair<Int, String>> = listOf(
        (Calendar.SATURDAY - 1) to "ش",
        (Calendar.SUNDAY - 1) to "ی",
        (Calendar.MONDAY - 1) to "د",
        (Calendar.TUESDAY - 1) to "س",
        (Calendar.WEDNESDAY - 1) to "چ",
        (Calendar.THURSDAY - 1) to "پ",
        (Calendar.FRIDAY - 1) to "ج"
    )

    val orderedPersianWeekDaysFull: List<Pair<Int, String>> = listOf(
        (Calendar.SATURDAY - 1) to "شنبه",
        (Calendar.SUNDAY - 1) to "یکشنبه",
        (Calendar.MONDAY - 1) to "دوشنبه",
        (Calendar.TUESDAY - 1) to "سه‌شنبه",
        (Calendar.WEDNESDAY - 1) to "چهارشنبه",
        (Calendar.THURSDAY - 1) to "پنجشنبه",
        (Calendar.FRIDAY - 1) to "جمعه"
    )

    fun parseRepeatMode(raw: String): AlarmRepeatMode =
        runCatching { AlarmRepeatMode.valueOf(raw) }.getOrDefault(AlarmRepeatMode.ONCE)

    fun soundOptionFor(key: String): AlarmSoundOption =
        if (isCustomRingtoneUri(key)) AlarmSoundOption.DEFAULT_ALARM
        else AlarmSoundOption.entries.find { it.key == key } ?: AlarmSoundOption.CHIME

    fun formatRepeatSummary(alarm: PersonalAlarmEntity, usePersianDigits: Boolean): String {
        return when (parseRepeatMode(alarm.repeatMode)) {
            AlarmRepeatMode.ONCE -> {
                if (alarm.specificIsoDate.isNotBlank()) {
                    val parts = alarm.specificIsoDate.split("-")
                    if (parts.size == 3) {
                        val y = parts[0].toIntOrNull()
                        val m = parts[1].toIntOrNull()
                        val d = parts[2].toIntOrNull()
                        if (y != null && m != null && d != null) {
                            val jdn = PersianCalendarEngine.gregorianToJdn(y, m, d)
                            val p = PersianCalendarEngine.jdnToPersian(jdn)
                            return "یک‌بار • ${PersianCalendarEngine.formatPersianFull(p, usePersianDigits)}"
                        }
                    }
                }
                "یک‌بار"
            }
            AlarmRepeatMode.DAILY -> "هر روز"
            AlarmRepeatMode.WEEKDAYS -> {
                val active = orderedPersianWeekDaysFull
                    .filter { (bit, _) -> (alarm.repeatDaysMask and (1 shl bit)) != 0 }
                    .map { it.second }
                when {
                    active.isEmpty() -> "یک‌بار"
                    active.size == 7 -> "هر روز"
                    else -> active.joinToString("، ")
                }
            }
            AlarmRepeatMode.INTERVAL_DAYS -> {
                val days = alarm.intervalDays.coerceAtLeast(1)
                "هر ${PersianCalendarEngine.formatDigits(days.toString(), usePersianDigits)} روز یک‌بار"
            }
        }
    }

    /**
     * Computes the next trigger timestamp (UTC epoch millis) for [alarm] evaluated strictly
     * against [nowMillis] and [timeZone]. Returns `null` if disabled or if a dated ONE-TIME
     * alarm is already in the past.
     */
    fun computeNextTriggerMillis(
        alarm: PersonalAlarmEntity,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long? {
        if (!alarm.enabled) return null
        val h = alarm.hour.coerceIn(0, 23)
        val m = alarm.minute.coerceIn(0, 59)

        return when (parseRepeatMode(alarm.repeatMode)) {
            AlarmRepeatMode.ONCE -> {
                if (alarm.specificIsoDate.isNotBlank()) {
                    val parts = alarm.specificIsoDate.split("-")
                    val y = parts.getOrNull(0)?.toIntOrNull()
                    val mo = parts.getOrNull(1)?.toIntOrNull()
                    val d = parts.getOrNull(2)?.toIntOrNull()
                    if (y != null && mo != null && d != null) {
                        val cal = Calendar.getInstance(timeZone).apply {
                            clear()
                            set(y, mo - 1, d, h, m, 0)
                        }
                        return cal.timeInMillis.takeIf { it > nowMillis }
                    }
                }
                val cal = Calendar.getInstance(timeZone).apply {
                    timeInMillis = nowMillis
                    set(Calendar.HOUR_OF_DAY, h)
                    set(Calendar.MINUTE, m)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    if (timeInMillis <= nowMillis) add(Calendar.DAY_OF_YEAR, 1)
                }
                cal.timeInMillis
            }

            AlarmRepeatMode.DAILY -> {
                val cal = Calendar.getInstance(timeZone).apply {
                    timeInMillis = nowMillis
                    set(Calendar.HOUR_OF_DAY, h)
                    set(Calendar.MINUTE, m)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    if (timeInMillis <= nowMillis) add(Calendar.DAY_OF_YEAR, 1)
                }
                cal.timeInMillis
            }

            AlarmRepeatMode.WEEKDAYS -> {
                val mask = alarm.repeatDaysMask
                if (mask == 0) {
                    val cal = Calendar.getInstance(timeZone).apply {
                        timeInMillis = nowMillis
                        set(Calendar.HOUR_OF_DAY, h)
                        set(Calendar.MINUTE, m)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                        if (timeInMillis <= nowMillis) add(Calendar.DAY_OF_YEAR, 1)
                    }
                    return cal.timeInMillis
                }
                for (offset in 0..7) {
                    val cal = Calendar.getInstance(timeZone).apply {
                        timeInMillis = nowMillis
                        add(Calendar.DAY_OF_YEAR, offset)
                        set(Calendar.HOUR_OF_DAY, h)
                        set(Calendar.MINUTE, m)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val bit = cal.get(Calendar.DAY_OF_WEEK) - 1
                    if ((mask and (1 shl bit)) != 0 && cal.timeInMillis > nowMillis) {
                        return cal.timeInMillis
                    }
                }
                null
            }

            AlarmRepeatMode.INTERVAL_DAYS -> {
                val step = alarm.intervalDays.coerceAtLeast(1)
                val cal = Calendar.getInstance(timeZone).apply {
                    timeInMillis = if (alarm.createdAtMillis > 0L) alarm.createdAtMillis else nowMillis
                    set(Calendar.HOUR_OF_DAY, h)
                    set(Calendar.MINUTE, m)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                var guard = 0
                while (cal.timeInMillis <= nowMillis && guard < 10_000) {
                    cal.add(Calendar.DAY_OF_YEAR, step)
                    guard++
                }
                if (cal.timeInMillis > nowMillis) cal.timeInMillis else null
            }
        }
    }

    fun formatRemainingLabel(triggerMillis: Long, nowMillis: Long, usePersianDigits: Boolean): String {
        val diffMin = ((triggerMillis - nowMillis) / 60_000L).coerceAtLeast(0L)
        val days = diffMin / (60 * 24)
        val hours = (diffMin % (60 * 24)) / 60
        val mins = diffMin % 60
        val raw = when {
            days > 0 -> "$days روز و $hours ساعت دیگر"
            hours > 0 && mins > 0 -> "$hours ساعت و $mins دقیقه دیگر"
            hours > 0 -> "$hours ساعت دیگر"
            mins > 0 -> "$mins دقیقه دیگر"
            else -> "کمتر از یک دقیقه دیگر"
        }
        return PersianCalendarEngine.formatDigits(raw, usePersianDigits)
    }
}
