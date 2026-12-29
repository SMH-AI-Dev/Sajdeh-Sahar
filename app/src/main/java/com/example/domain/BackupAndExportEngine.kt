package com.example.domain

import com.example.data.db.PersonalAlarmEntity
import com.example.data.db.ShiftAssignmentEntity
import com.example.data.db.ShiftTemplateEntity
import com.example.data.db.TasbihItemEntity
import com.example.data.db.UserEventEntity
import com.example.data.prefs.AppThemeMode
import com.example.data.prefs.AzanSoundMode
import com.example.data.prefs.SabaPreferences
import com.example.data.prefs.UserGender
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val schemaVersion: Int,
    val exportedAtMillis: Long,
    val appId: String,
    val shiftTemplates: List<ShiftTemplateEntity>,
    val shiftAssignments: List<ShiftAssignmentEntity>,
    val userEvents: List<UserEventEntity>,
    val tasbihItems: List<TasbihItemEntity>,
    val personalAlarms: List<PersonalAlarmEntity>,
    val preferences: SabaPreferences?,
    val includesProfile: Boolean
) {
    val summaryLabel: String
        get() = "${shiftTemplates.size} الگوی شیفت، ${shiftAssignments.size} روز شیفت، ${userEvents.size} یادآور، ${personalAlarms.size} زنگ شخصی، ${tasbihItems.size} ذکر"
}

sealed interface BackupParseResult {
    data class Success(val payload: BackupPayload) : BackupParseResult
    data class Error(val messageFa: String) : BackupParseResult
}

/**
 * Offline JSON backup/restore codec + RFC 5545 ICS & UTF-8 BOM CSV calendar exporters.
 * Uses Android's built-in org.json with zero extra dependencies and strict schema validation.
 */
object BackupAndExportEngine {
    const val CURRENT_SCHEMA_VERSION = 1
    const val APP_SIGNATURE = "sajdeh_sahar"

    fun encodeBackupJson(
        templates: List<ShiftTemplateEntity>,
        assignments: List<ShiftAssignmentEntity>,
        events: List<UserEventEntity>,
        tasbihItems: List<TasbihItemEntity>,
        alarms: List<PersonalAlarmEntity>,
        preferences: SabaPreferences,
        includeProfile: Boolean,
        includeShiftNotes: Boolean,
        exportedAtMillis: Long = System.currentTimeMillis()
    ): String {
        val root = JSONObject().apply {
            put("app", APP_SIGNATURE)
            put("schemaVersion", CURRENT_SCHEMA_VERSION)
            put("exportedAtMillis", exportedAtMillis)
            put("includesProfile", includeProfile)
            put("includesShiftNotes", includeShiftNotes)

            put("shiftTemplates", JSONArray().apply {
                templates.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("name", t.name)
                        put("shortCode", t.shortCode)
                        put("startTime", t.startTime)
                        put("endTime", t.endTime)
                        put("durationMinutes", t.durationMinutes)
                        put("colorHex", t.colorHex)
                        put("iconKey", t.iconKey)
                        put("isBuiltIn", t.isBuiltIn)
                    })
                }
            })

            put("shiftAssignments", JSONArray().apply {
                assignments.forEach { a ->
                    put(JSONObject().apply {
                        put("isoDate", a.isoDate)
                        put("templateId", a.templateId)
                        put("note", if (includeShiftNotes) a.note else "")
                    })
                }
            })

            put("userEvents", JSONArray().apply {
                events.forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id)
                        put("isoDate", e.isoDate)
                        put("title", e.title)
                        put("timeText", e.timeText)
                        put("note", e.note)
                        put("colorHex", e.colorHex)
                        put("category", e.category)
                        put("repeatYearlyJalali", e.repeatYearlyJalali)
                        put("reminderEnabled", e.reminderEnabled)
                        put("reminderMinutesBefore", e.reminderMinutesBefore)
                    })
                }
            })

            put("tasbihItems", JSONArray().apply {
                tasbihItems.forEach { item ->
                    put(JSONObject().apply {
                        put("id", item.id)
                        put("arabicText", item.arabicText)
                        put("meaningFa", item.meaningFa)
                        put("targetCount", item.targetCount)
                        put("currentCount", item.currentCount)
                        put("totalCompleted", item.totalCompleted)
                    })
                }
            })

            put("personalAlarms", JSONArray().apply {
                alarms.forEach { alarm ->
                    put(JSONObject().apply {
                        put("id", alarm.id)
                        put("title", alarm.title)
                        put("hour", alarm.hour)
                        put("minute", alarm.minute)
                        put("enabled", alarm.enabled)
                        put("repeatMode", alarm.repeatMode)
                        put("repeatDaysMask", alarm.repeatDaysMask)
                        put("intervalDays", alarm.intervalDays)
                        put("specificIsoDate", alarm.specificIsoDate)
                        put("soundKey", alarm.soundKey)
                        put("vibrate", alarm.vibrate)
                        put("snoozeMinutes", alarm.snoozeMinutes)
                        put("gradualVolume", alarm.gradualVolume)
                        put("createdAtMillis", alarm.createdAtMillis)
                    })
                }
            })

            put("preferences", JSONObject().apply {
                put("cityId", preferences.cityId)
                put("calculationMethod", preferences.calculationMethod.name)
                put("asrMethod", preferences.asrMethod.name)
                put("adjustFajrMin", preferences.adjustFajrMin)
                put("adjustDhuhrMin", preferences.adjustDhuhrMin)
                put("adjustMaghribMin", preferences.adjustMaghribMin)
                put("hijriOffset", preferences.hijriOffset)
                put("usePersianDigits", preferences.usePersianDigits)
                put("themeMode", preferences.themeMode.name)
                put("bodyFontId", preferences.bodyFontId)
                put("titleFontId", preferences.titleFontId)
                put("fontScaleFactor", preferences.fontScaleFactor.toDouble())
                put("clockThemeId", preferences.clockThemeId)
                put("clockUse24Hour", preferences.clockUse24Hour)
                put("clockShowSeconds", preferences.clockShowSeconds)
                put("clockShowDate", preferences.clockShowDate)
                put("clockShowHijri", preferences.clockShowHijri)
                put("clockShowNextPrayer", preferences.clockShowNextPrayer)
                put("clockUseCityTimeZone", preferences.clockUseCityTimeZone)
                put("dailyMessageEnabled", preferences.dailyMessageEnabled)
                put("dailyMessageDisplayHour", preferences.dailyMessageDisplayHour)
                put("dailyMessageDisplayMinute", preferences.dailyMessageDisplayMinute)
                put("azanFajrEnabled", preferences.azanFajrEnabled)
                put("azanDhuhrEnabled", preferences.azanDhuhrEnabled)
                put("azanMaghribEnabled", preferences.azanMaghribEnabled)
                put("preAzanEnabled", preferences.preAzanEnabled)
                put("preAzanMinutes", preferences.preAzanMinutes)
                put("azanSoundMode", preferences.azanSoundMode.name)
                put("azanFullScreenAlarm", preferences.azanFullScreenAlarm)
                put("shiftReminderEnabled", preferences.shiftReminderEnabled)
                put("shiftReminderMinutes", preferences.shiftReminderMinutes)
                put("notifShowJalali", preferences.notifShowJalali)
                put("notifShowHijri", preferences.notifShowHijri)
                put("notifShowGregorian", preferences.notifShowGregorian)
                put("notifShowShift", preferences.notifShowShift)
                put("notifShowNextPrayer", preferences.notifShowNextPrayer)
                put("notifShowOccasion", preferences.notifShowOccasion)
                put("notifShowShiftNotesPublic", preferences.notifShowShiftNotesPublic)
                if (includeProfile) {
                    put("profileDisplayName", preferences.profileDisplayName)
                    put("profileBirthJalali", preferences.profileBirthJalali)
                    put("profileGender", preferences.profileGender.name)
                    put("birthdayReminderEnabled", preferences.birthdayReminderEnabled)
                }
            })
        }
        return root.toString(2)
    }

    fun parseBackupJson(rawJson: String, currentPrefs: SabaPreferences = SabaPreferences()): BackupParseResult {
        if (rawJson.isBlank()) {
            return BackupParseResult.Error("فایل پشتیبان خالی است.")
        }
        return try {
            val root = JSONObject(rawJson)
            val app = root.optString("app", "")
            if (app != APP_SIGNATURE) {
                return BackupParseResult.Error("این فایل مربوط به اپلیکیشن سجده سحر نیست.")
            }
            val schemaVersion = root.optInt("schemaVersion", -1)
            if (schemaVersion !in 1..CURRENT_SCHEMA_VERSION) {
                return BackupParseResult.Error("نسخه فایل پشتیبان پشتیبانی نمی‌شود.")
            }
            val exportedAt = root.optLong("exportedAtMillis", 0L)
            val includesProfile = root.optBoolean("includesProfile", false)

            val templates = buildList {
                val arr = root.optJSONArray("shiftTemplates") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val name = o.optString("name", "").trim()
                    if (name.isEmpty()) continue
                    add(
                        ShiftTemplateEntity(
                            id = o.optLong("id", 0L).coerceAtLeast(0L),
                            name = name.take(60),
                            shortCode = o.optString("shortCode", "ش").take(3),
                            startTime = o.optString("startTime", "08:00").take(5),
                            endTime = o.optString("endTime", "16:00").take(5),
                            durationMinutes = o.optInt("durationMinutes", 480).coerceIn(0, 1440),
                            colorHex = o.optLong("colorHex", 0xFF0E7C76),
                            iconKey = o.optString("iconKey", "sun"),
                            isBuiltIn = o.optBoolean("isBuiltIn", false)
                        )
                    )
                }
            }

            val assignments = buildList {
                val arr = root.optJSONArray("shiftAssignments") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val iso = o.optString("isoDate", "").trim()
                    if (CalendarEventLogic.parseIsoToJdn(iso) == null) continue
                    add(
                        ShiftAssignmentEntity(
                            isoDate = iso,
                            templateId = o.optLong("templateId", 0L),
                            note = o.optString("note", "").take(300)
                        )
                    )
                }
            }

            val events = buildList {
                val arr = root.optJSONArray("userEvents") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val iso = o.optString("isoDate", "").trim()
                    val title = o.optString("title", "").trim()
                    if (CalendarEventLogic.parseIsoToJdn(iso) == null || title.isEmpty()) continue
                    add(
                        UserEventEntity(
                            id = 0L,
                            isoDate = iso,
                            title = title.take(100),
                            timeText = o.optString("timeText", "").take(10),
                            note = o.optString("note", "").take(500),
                            colorHex = o.optLong("colorHex", 0xFF0E7C76),
                            category = o.optString("category", "PERSONAL"),
                            repeatYearlyJalali = o.optBoolean("repeatYearlyJalali", false),
                            reminderEnabled = o.optBoolean("reminderEnabled", false),
                            reminderMinutesBefore = o.optInt("reminderMinutesBefore", 0).coerceIn(0, 10_080)
                        )
                    )
                }
            }

            val tasbihItems = buildList {
                val arr = root.optJSONArray("tasbihItems") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val arabic = o.optString("arabicText", "").trim()
                    if (arabic.isEmpty()) continue
                    add(
                        TasbihItemEntity(
                            id = 0L,
                            arabicText = arabic.take(200),
                            meaningFa = o.optString("meaningFa", "").take(200),
                            targetCount = o.optInt("targetCount", 33).coerceIn(1, 100_000),
                            currentCount = o.optInt("currentCount", 0).coerceAtLeast(0),
                            totalCompleted = o.optInt("totalCompleted", 0).coerceAtLeast(0)
                        )
                    )
                }
            }

            val alarms = buildList {
                val arr = root.optJSONArray("personalAlarms") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        PersonalAlarmEntity(
                            id = 0L,
                            title = o.optString("title", "").take(60),
                            hour = o.optInt("hour", 7).coerceIn(0, 23),
                            minute = o.optInt("minute", 0).coerceIn(0, 59),
                            enabled = o.optBoolean("enabled", true),
                            repeatMode = o.optString("repeatMode", "ONCE"),
                            repeatDaysMask = o.optInt("repeatDaysMask", 0).coerceIn(0, 127),
                            intervalDays = o.optInt("intervalDays", 1).coerceIn(1, 365),
                            specificIsoDate = o.optString("specificIsoDate", ""),
                            soundKey = o.optString("soundKey", "chime"),
                            vibrate = o.optBoolean("vibrate", true),
                            snoozeMinutes = o.optInt("snoozeMinutes", 10).coerceIn(1, 60),
                            gradualVolume = o.optBoolean("gradualVolume", true),
                            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                }
            }

            val prefsObj = root.optJSONObject("preferences")
            val restoredPrefs = prefsObj?.let { p ->
                val method = runCatching {
                    CalculationMethod.valueOf(p.optString("calculationMethod", currentPrefs.calculationMethod.name))
                }.getOrDefault(currentPrefs.calculationMethod)
                val asr = runCatching {
                    AsrMethod.valueOf(p.optString("asrMethod", currentPrefs.asrMethod.name))
                }.getOrDefault(currentPrefs.asrMethod)
                val theme = runCatching {
                    AppThemeMode.valueOf(p.optString("themeMode", currentPrefs.themeMode.name))
                }.getOrDefault(currentPrefs.themeMode)
                val sound = runCatching {
                    AzanSoundMode.valueOf(p.optString("azanSoundMode", currentPrefs.azanSoundMode.name))
                }.getOrDefault(currentPrefs.azanSoundMode)
                val gender = if (includesProfile) {
                    runCatching {
                        UserGender.valueOf(p.optString("profileGender", currentPrefs.profileGender.name))
                    }.getOrDefault(currentPrefs.profileGender)
                } else currentPrefs.profileGender

                currentPrefs.copy(
                    cityId = p.optString("cityId", currentPrefs.cityId).ifBlank { currentPrefs.cityId },
                    calculationMethod = method,
                    asrMethod = asr,
                    adjustFajrMin = p.optInt("adjustFajrMin", currentPrefs.adjustFajrMin).coerceIn(-60, 60),
                    adjustDhuhrMin = p.optInt("adjustDhuhrMin", currentPrefs.adjustDhuhrMin).coerceIn(-60, 60),
                    adjustMaghribMin = p.optInt("adjustMaghribMin", currentPrefs.adjustMaghribMin).coerceIn(-60, 60),
                    hijriOffset = p.optInt("hijriOffset", currentPrefs.hijriOffset).coerceIn(-2, 2),
                    usePersianDigits = p.optBoolean("usePersianDigits", currentPrefs.usePersianDigits),
                    themeMode = theme,
                    bodyFontId = p.optString("bodyFontId", currentPrefs.bodyFontId),
                    titleFontId = p.optString("titleFontId", currentPrefs.titleFontId),
                    fontScaleFactor = p.optDouble("fontScaleFactor", currentPrefs.fontScaleFactor.toDouble()).toFloat().coerceIn(0.85f, 1.35f),
                    clockThemeId = p.optString("clockThemeId", currentPrefs.clockThemeId),
                    clockUse24Hour = p.optBoolean("clockUse24Hour", currentPrefs.clockUse24Hour),
                    clockShowSeconds = p.optBoolean("clockShowSeconds", currentPrefs.clockShowSeconds),
                    clockShowDate = p.optBoolean("clockShowDate", currentPrefs.clockShowDate),
                    clockShowHijri = p.optBoolean("clockShowHijri", currentPrefs.clockShowHijri),
                    clockShowNextPrayer = p.optBoolean("clockShowNextPrayer", currentPrefs.clockShowNextPrayer),
                    clockUseCityTimeZone = p.optBoolean("clockUseCityTimeZone", currentPrefs.clockUseCityTimeZone),
                    dailyMessageEnabled = p.optBoolean("dailyMessageEnabled", currentPrefs.dailyMessageEnabled),
                    dailyMessageDisplayHour = p.optInt("dailyMessageDisplayHour", currentPrefs.dailyMessageDisplayHour).coerceIn(0, 23),
                    dailyMessageDisplayMinute = p.optInt("dailyMessageDisplayMinute", currentPrefs.dailyMessageDisplayMinute).coerceIn(0, 59),
                    azanFajrEnabled = p.optBoolean("azanFajrEnabled", currentPrefs.azanFajrEnabled),
                    azanDhuhrEnabled = p.optBoolean("azanDhuhrEnabled", currentPrefs.azanDhuhrEnabled),
                    azanMaghribEnabled = p.optBoolean("azanMaghribEnabled", currentPrefs.azanMaghribEnabled),
                    preAzanEnabled = p.optBoolean("preAzanEnabled", currentPrefs.preAzanEnabled),
                    preAzanMinutes = p.optInt("preAzanMinutes", currentPrefs.preAzanMinutes).coerceIn(5, 60),
                    azanSoundMode = sound,
                    azanFullScreenAlarm = p.optBoolean("azanFullScreenAlarm", currentPrefs.azanFullScreenAlarm),
                    shiftReminderEnabled = p.optBoolean("shiftReminderEnabled", currentPrefs.shiftReminderEnabled),
                    shiftReminderMinutes = p.optInt("shiftReminderMinutes", currentPrefs.shiftReminderMinutes).coerceIn(5, 120),
                    notifShowJalali = p.optBoolean("notifShowJalali", currentPrefs.notifShowJalali),
                    notifShowHijri = p.optBoolean("notifShowHijri", currentPrefs.notifShowHijri),
                    notifShowGregorian = p.optBoolean("notifShowGregorian", currentPrefs.notifShowGregorian),
                    notifShowShift = p.optBoolean("notifShowShift", currentPrefs.notifShowShift),
                    notifShowNextPrayer = p.optBoolean("notifShowNextPrayer", currentPrefs.notifShowNextPrayer),
                    notifShowOccasion = p.optBoolean("notifShowOccasion", currentPrefs.notifShowOccasion),
                    notifShowShiftNotesPublic = p.optBoolean("notifShowShiftNotesPublic", currentPrefs.notifShowShiftNotesPublic),
                    profileDisplayName = if (includesProfile) p.optString("profileDisplayName", currentPrefs.profileDisplayName) else currentPrefs.profileDisplayName,
                    profileBirthJalali = if (includesProfile) p.optString("profileBirthJalali", currentPrefs.profileBirthJalali) else currentPrefs.profileBirthJalali,
                    profileGender = gender,
                    birthdayReminderEnabled = if (includesProfile) p.optBoolean("birthdayReminderEnabled", currentPrefs.birthdayReminderEnabled) else currentPrefs.birthdayReminderEnabled
                )
            }

            BackupParseResult.Success(
                BackupPayload(
                    schemaVersion = schemaVersion,
                    exportedAtMillis = exportedAt,
                    appId = app,
                    shiftTemplates = templates,
                    shiftAssignments = assignments,
                    userEvents = events,
                    tasbihItems = tasbihItems,
                    personalAlarms = alarms,
                    preferences = restoredPrefs,
                    includesProfile = includesProfile
                )
            )
        } catch (ex: Exception) {
            BackupParseResult.Error("ساختار فایل پشتیبان نامعتبر است.")
        }
    }

    /**
     * Generates an RFC 5545 compliant iCalendar (.ics) file containing shifts and personal events.
     */
    fun exportIcs(
        templates: List<ShiftTemplateEntity>,
        assignments: List<ShiftAssignmentEntity>,
        events: List<UserEventEntity>,
        includeShiftNotes: Boolean
    ): String {
        val tmplById = templates.associateBy { it.id }
        val sb = StringBuilder()
        fun line(text: String) {
            sb.append(text).append("\r\n")
        }

        line("BEGIN:VCALENDAR")
        line("VERSION:2.0")
        line("PRODID:-//Sajdeh Sahar//The Dawn of Devotion//FA")
        line("CALSCALE:GREGORIAN")
        line("METHOD:PUBLISH")
        line("X-WR-CALNAME:${escapeIcs("سجده سحر — شیفت‌ها و یادآورها")}")

        assignments.sortedBy { it.isoDate }.forEach { a ->
            val tmpl = tmplById[a.templateId] ?: return@forEach
            val jdn = CalendarEventLogic.parseIsoToJdn(a.isoDate) ?: return@forEach
            val g = PersianCalendarEngine.jdnToGregorian(jdn)
            val dateStamp = "%04d%02d%02d".format(g.year, g.month, g.day)
            val nextG = PersianCalendarEngine.jdnToGregorian(jdn + 1)
            val nextStamp = "%04d%02d%02d".format(nextG.year, nextG.month, nextG.day)
            line("BEGIN:VEVENT")
            line("UID:shift-${a.isoDate}-${tmpl.id}@sajdehsahar.local")
            line("DTSTAMP:${dateStamp}T000000Z")
            if (tmpl.durationMinutes > 0) {
                val startMin = CalendarEventLogic.parseTimeMinutes(tmpl.startTime) ?: (8 * 60)
                val endMin = CalendarEventLogic.parseTimeMinutes(tmpl.endTime) ?: (startMin + tmpl.durationMinutes)
                val sH = "%02d".format(startMin / 60)
                val sM = "%02d".format(startMin % 60)
                val eDate = if (endMin <= startMin) nextStamp else dateStamp
                val eH = "%02d".format(endMin / 60)
                val eM = "%02d".format(endMin % 60)
                line("DTSTART:${dateStamp}T${sH}${sM}00")
                line("DTEND:${eDate}T${eH}${eM}00")
            } else {
                line("DTSTART;VALUE=DATE:$dateStamp")
                line("DTEND;VALUE=DATE:$nextStamp")
            }
            line("SUMMARY:${escapeIcs("شیفت: ${tmpl.name}")}")
            val desc = buildString {
                val p = PersianCalendarEngine.jdnToPersian(jdn)
                append("تاریخ شمسی: ${PersianCalendarEngine.formatPersianFull(p, false)}")
                if (tmpl.durationMinutes > 0) {
                    append("\nساعت: ${tmpl.startTime} تا ${tmpl.endTime}")
                }
                if (includeShiftNotes && a.note.isNotBlank()) {
                    append("\nیادداشت: ${a.note}")
                }
            }
            line("DESCRIPTION:${escapeIcs(desc)}")
            line("END:VEVENT")
        }

        events.sortedBy { it.isoDate }.forEachIndexed { idx, ev ->
            val jdn = CalendarEventLogic.parseIsoToJdn(ev.isoDate) ?: return@forEachIndexed
            val g = PersianCalendarEngine.jdnToGregorian(jdn)
            val dateStamp = "%04d%02d%02d".format(g.year, g.month, g.day)
            val nextG = PersianCalendarEngine.jdnToGregorian(jdn + 1)
            val nextStamp = "%04d%02d%02d".format(nextG.year, nextG.month, nextG.day)
            line("BEGIN:VEVENT")
            line("UID:event-${ev.id}-$idx-${ev.isoDate}@sajdehsahar.local")
            line("DTSTAMP:${dateStamp}T000000Z")
            val mins = CalendarEventLogic.parseTimeMinutes(ev.timeText)
            if (mins != null) {
                val sH = "%02d".format(mins / 60)
                val sM = "%02d".format(mins % 60)
                val endMins = (mins + 60).coerceAtMost(23 * 60 + 59)
                val eH = "%02d".format(endMins / 60)
                val eM = "%02d".format(endMins % 60)
                line("DTSTART:${dateStamp}T${sH}${sM}00")
                line("DTEND:${dateStamp}T${eH}${eM}00")
            } else {
                line("DTSTART;VALUE=DATE:$dateStamp")
                line("DTEND;VALUE=DATE:$nextStamp")
            }
            line("SUMMARY:${escapeIcs(ev.title)}")
            val desc = buildString {
                val cat = CalendarEventLogic.categoryFor(ev.category)
                append("دسته: ${cat.titleFa}")
                if (ev.repeatYearlyJalali) {
                    val p = PersianCalendarEngine.jdnToPersian(jdn)
                    append("\nتکرار سالانه شمسی: ${p.day} ${PersianCalendarEngine.persianMonths.getOrElse(p.month - 1) { "" }}")
                }
                if (ev.note.isNotBlank()) append("\n${ev.note}")
            }
            line("DESCRIPTION:${escapeIcs(desc)}")
            line("END:VEVENT")
        }

        line("END:VCALENDAR")
        return sb.toString()
    }

    /**
     * Generates a UTF-8 BOM CSV spreadsheet so Microsoft Excel renders Persian text cleanly.
     */
    fun exportCsv(
        templates: List<ShiftTemplateEntity>,
        assignments: List<ShiftAssignmentEntity>,
        events: List<UserEventEntity>,
        includeShiftNotes: Boolean
    ): String {
        val tmplById = templates.associateBy { it.id }
        val allDates = (assignments.map { it.isoDate } + events.map { it.isoDate }).distinct().sorted()
        val sb = StringBuilder()
        sb.append('\uFEFF') // UTF-8 BOM for Excel Persian support
        sb.appendLine("تاریخ شمسی,تاریخ میلادی,روز هفته,شیفت,ساعت شروع,ساعت پایان,مدت (ساعت),یادداشت شیفت,یادآورها و رویدادها")

        allDates.forEach { iso ->
            val jdn = CalendarEventLogic.parseIsoToJdn(iso) ?: return@forEach
            val info = PersianCalendarEngine.getFullDate(jdn, 0)
            val jalali = PersianCalendarEngine.formatPersianFull(info.persian, false)
            val dow = PersianCalendarEngine.persianWeekDays.getOrElse(info.dayOfWeekIndex) { "" }
            val a = assignments.find { it.isoDate == iso }
            val tmpl = a?.let { tmplById[it.templateId] }
            val note = if (includeShiftNotes) (a?.note ?: "") else ""
            val hrs = if (tmpl != null && tmpl.durationMinutes > 0) "%.1f".format(tmpl.durationMinutes / 60.0) else ""
            val dayEvents = CalendarEventLogic.eventsForJdn(events, jdn).joinToString(" | ") { ev ->
                if (ev.timeText.isNotBlank()) "${ev.title} (${ev.timeText})" else ev.title
            }
            sb.appendLine(
                listOf(
                    jalali,
                    iso,
                    dow,
                    tmpl?.name ?: "",
                    if (tmpl != null && tmpl.durationMinutes > 0) tmpl.startTime else "",
                    if (tmpl != null && tmpl.durationMinutes > 0) tmpl.endTime else "",
                    hrs,
                    note,
                    dayEvents
                ).joinToString(",") { escapeCsv(it) }
            )
        }
        return sb.toString()
    }

    internal fun escapeIcs(raw: String): String = raw
        .replace("\\", "\\\\")
        .replace("\r\n", "\\n")
        .replace("\n", "\\n")
        .replace(";", "\\;")
        .replace(",", "\\,")

    internal fun escapeCsv(raw: String): String {
        val needsQuote = raw.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        val escaped = raw.replace("\"", "\"\"")
        return if (needsQuote) "\"$escaped\"" else escaped
    }
}
