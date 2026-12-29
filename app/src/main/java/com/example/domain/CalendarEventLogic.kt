package com.example.domain

import com.example.data.db.UserEventEntity
import java.util.Calendar
import java.util.TimeZone

enum class EventCategory(val key: String, val titleFa: String, val defaultColorHex: Long) {
    PERSONAL("PERSONAL", "شخصی", 0xFF0E7C76),
    BIRTHDAY("BIRTHDAY", "تولد و سالگرد", 0xFFC83E4D),
    WORK("WORK", "کاری", 0xFF39509A),
    SPIRITUAL("SPIRITUAL", "معنوی و مذهبی", 0xFFD99A4E),
    MEDICAL("MEDICAL", "پزشکی و سلامت", 0xFF4A9D6F),
    BILL("BILL", "مالی و قبض", 0xFF7B4DA8)
}

object CalendarEventLogic {
    val reminderOffsetOptions: List<Pair<Int, String>> = listOf(
        0 to "همان‌زمان",
        15 to "۱۵ دقیقه قبل",
        30 to "۳۰ دقیقه قبل",
        60 to "۱ ساعت قبل",
        1440 to "۱ روز قبل"
    )

    fun categoryFor(key: String): EventCategory =
        EventCategory.entries.find { it.key.equals(key, ignoreCase = true) } ?: EventCategory.PERSONAL

    fun parseIsoToJdn(isoDate: String): Int? {
        val parts = isoDate.trim().split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        return PersianCalendarEngine.gregorianToJdn(y, m, d)
    }

    /**
     * Checks whether [event] occurs on [targetJdn]. Supports yearly Jalali recurrence
     * including leap-year Esfand 30 clamping to Esfand 29 on common Persian years.
     */
    fun occursOnJdn(event: UserEventEntity, targetJdn: Int): Boolean {
        val anchorJdn = parseIsoToJdn(event.isoDate) ?: return false
        if (!event.repeatYearlyJalali) {
            return anchorJdn == targetJdn
        }
        val anchorP = PersianCalendarEngine.jdnToPersian(anchorJdn)
        val targetP = PersianCalendarEngine.jdnToPersian(targetJdn)
        if (targetP.month != anchorP.month) return false
        val maxDayInTarget = PersianCalendarEngine.persianDaysInMonth(targetP.year, targetP.month)
        val effectiveDay = anchorP.day.coerceAtMost(maxDayInTarget)
        return targetP.day == effectiveDay
    }

    fun eventsForJdn(events: List<UserEventEntity>, targetJdn: Int): List<UserEventEntity> =
        events.filter { occursOnJdn(it, targetJdn) }
            .sortedWith(compareBy({ parseTimeMinutes(it.timeText) ?: 1440 }, { it.title }))

    /**
     * Returns upcoming occurrences within [daysAhead] starting from [startJdn] (inclusive).
     */
    fun upcomingEvents(
        events: List<UserEventEntity>,
        startJdn: Int,
        daysAhead: Int = 30
    ): List<Pair<Int, UserEventEntity>> {
        if (events.isEmpty() || daysAhead < 0) return emptyList()
        val result = mutableListOf<Pair<Int, UserEventEntity>>()
        for (offset in 0..daysAhead) {
            val jdn = startJdn + offset
            eventsForJdn(events, jdn).forEach { ev ->
                result.add(jdn to ev)
            }
        }
        return result
    }

    fun parseTimeMinutes(raw: String): Int? {
        val normalized = normalizeDigitsToLatin(raw.trim())
        val parts = normalized.split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun formatOffsetLabel(minutesBefore: Int, usePersianDigits: Boolean): String = when (minutesBefore) {
        0 -> "همان‌زمان"
        1440 -> "۱ روز قبل".let { if (usePersianDigits) it else "1 روز قبل" }
        60 -> "۱ ساعت قبل".let { if (usePersianDigits) it else "1 ساعت قبل" }
        else -> PersianCalendarEngine.formatDigits("$minutesBefore دقیقه قبل", usePersianDigits)
    }

    /**
     * Computes next UTC trigger epoch millis for a calendar event reminder.
     * Returns null when reminders are disabled or a non-repeating event reminder is in the past.
     */
    fun computeNextReminderMillis(
        event: UserEventEntity,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long? {
        if (!event.reminderEnabled) return null
        val anchorJdn = parseIsoToJdn(event.isoDate) ?: return null
        val minutesOfDay = parseTimeMinutes(event.timeText) ?: (9 * 60)
        val h = minutesOfDay / 60
        val m = minutesOfDay % 60
        val beforeMs = event.reminderMinutesBefore.coerceIn(0, 10_080) * 60_000L

        if (!event.repeatYearlyJalali) {
            val g = PersianCalendarEngine.jdnToGregorian(anchorJdn)
            val trigger = buildTriggerMillis(g.year, g.month, g.day, h, m, timeZone) - beforeMs
            return trigger.takeIf { it > nowMillis }
        }

        val anchorP = PersianCalendarEngine.jdnToPersian(anchorJdn)
        val nowP = PersianCalendarEngine.jdnToPersian(PersianCalendarEngine.todayJdn(timeZone))
        for (yearDelta in 0..2) {
            val targetYear = nowP.year + yearDelta
            val maxDay = PersianCalendarEngine.persianDaysInMonth(targetYear, anchorP.month)
            val targetDay = anchorP.day.coerceAtMost(maxDay)
            val targetJdn = PersianCalendarEngine.persianToJdn(targetYear, anchorP.month, targetDay)
            val g = PersianCalendarEngine.jdnToGregorian(targetJdn)
            val trigger = buildTriggerMillis(g.year, g.month, g.day, h, m, timeZone) - beforeMs
            if (trigger > nowMillis) return trigger
        }
        return null
    }

    private fun buildTriggerMillis(
        gYear: Int,
        gMonth: Int,
        gDay: Int,
        hour: Int,
        minute: Int,
        timeZone: TimeZone
    ): Long = Calendar.getInstance(timeZone).apply {
        clear()
        set(gYear, gMonth - 1, gDay, hour, minute, 0)
    }.timeInMillis

    private fun normalizeDigitsToLatin(input: String): String = buildString(input.length) {
        input.forEach { ch ->
            when (ch) {
                in '۰'..'۹' -> append(('0'.code + (ch - '۰')).toChar())
                in '٠'..'٩' -> append(('0'.code + (ch - '٠')).toChar())
                else -> append(ch)
            }
        }
    }
}
