package com.example

import com.example.data.db.PersonalAlarmEntity
import com.example.data.db.ShiftAssignmentEntity
import com.example.data.db.ShiftTemplateEntity
import com.example.data.db.TasbihItemEntity
import com.example.data.db.UserEventEntity
import com.example.data.prefs.SabaPreferences
import com.example.data.prefs.UserGender
import com.example.domain.BackupAndExportEngine
import com.example.domain.BackupParseResult
import com.example.domain.CalendarEventLogic
import com.example.domain.PersianCalendarEngine
import com.example.domain.PersonalAlarmLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SabaP008Test {

    @Test
    fun backupJson_roundTripAndPrivacyStripping() {
        val templates = listOf(
            ShiftTemplateEntity(id = 1, name = "شیفت صبح", shortCode = "ص", startTime = "07:00", endTime = "15:00", durationMinutes = 480, colorHex = 0xFF0E7C76, iconKey = "sun")
        )
        val assignments = listOf(
            ShiftAssignmentEntity(isoDate = "2026-12-29", templateId = 1, note = "یادداشت محرمانه")
        )
        val events = listOf(
            UserEventEntity(id = 2, isoDate = "2026-03-21", title = "نوروز", timeText = "09:00", note = "تبریک", category = "BIRTHDAY", repeatYearlyJalali = true, reminderEnabled = true, reminderMinutesBefore = 30)
        )
        val tasbih = listOf(
            TasbihItemEntity(id = 3, arabicText = "سُبْحَانَ اللّٰهِ", meaningFa = "منزه است", targetCount = 33, currentCount = 5, totalCompleted = 2)
        )
        val alarms = listOf(
            PersonalAlarmEntity(id = 4, title = "سحرخیز", hour = 5, minute = 30, repeatMode = "DAILY", soundKey = "uri:content://media/internal/audio/1")
        )
        val prefs = SabaPreferences(
            cityId = "najaf",
            profileDisplayName = "علی",
            profileBirthJalali = "1370-05-10",
            profileGender = UserGender.MALE,
            birthdayReminderEnabled = true
        )

        // Private backup strips profile and shift notes
        val privateJson = BackupAndExportEngine.encodeBackupJson(
            templates, assignments, events, tasbih, alarms, prefs,
            includeProfile = false,
            includeShiftNotes = false,
            exportedAtMillis = 123456L
        )
        assertFalse(privateJson.contains("یادداشت محرمانه"))
        assertFalse(privateJson.contains("1370-05-10"))
        val privateParsed = BackupAndExportEngine.parseBackupJson(privateJson, SabaPreferences(profileDisplayName = "پیش‌فرض"))
        assertTrue(privateParsed is BackupParseResult.Success)
        privateParsed as BackupParseResult.Success
        assertEquals("", privateParsed.payload.shiftAssignments.first().note)
        assertEquals("پیش‌فرض", privateParsed.payload.preferences?.profileDisplayName)
        assertEquals("najaf", privateParsed.payload.preferences?.cityId)
        assertEquals(1, privateParsed.payload.personalAlarms.size)
        assertTrue(PersonalAlarmLogic.isCustomRingtoneUri(privateParsed.payload.personalAlarms.first().soundKey))

        // Full backup preserves profile & notes
        val fullJson = BackupAndExportEngine.encodeBackupJson(
            templates, assignments, events, tasbih, alarms, prefs,
            includeProfile = true,
            includeShiftNotes = true,
            exportedAtMillis = 123456L
        )
        val fullParsed = BackupAndExportEngine.parseBackupJson(fullJson, SabaPreferences())
        assertTrue(fullParsed is BackupParseResult.Success)
        fullParsed as BackupParseResult.Success
        assertEquals("یادداشت محرمانه", fullParsed.payload.shiftAssignments.first().note)
        assertEquals("علی", fullParsed.payload.preferences?.profileDisplayName)
        assertEquals("1370-05-10", fullParsed.payload.preferences?.profileBirthJalali)
        assertTrue(fullParsed.payload.userEvents.first().repeatYearlyJalali)

        // Reject unrelated / corrupted JSON
        assertTrue(BackupAndExportEngine.parseBackupJson("{}") is BackupParseResult.Error)
        assertTrue(BackupAndExportEngine.parseBackupJson("not-json") is BackupParseResult.Error)
        assertTrue(BackupAndExportEngine.parseBackupJson("") is BackupParseResult.Error)
    }

    @Test
    fun icsAndCsvExport_validStructureAndEscaping() {
        val templates = listOf(
            ShiftTemplateEntity(id = 1, name = "شیفت شب", shortCode = "ش", startTime = "23:00", endTime = "07:00", durationMinutes = 480, colorHex = 0xFF39509A, iconKey = "moon")
        )
        val assignments = listOf(
            ShiftAssignmentEntity(isoDate = "2026-12-29", templateId = 1, note = "اتاق ۱, بخش ۲; فوری")
        )
        val events = listOf(
            UserEventEntity(id = 1, isoDate = "2026-12-29", title = "قرار پزشک", timeText = "11:00", note = "نسخه همراه باشد")
        )

        val icsNoNotes = BackupAndExportEngine.exportIcs(templates, assignments, events, includeShiftNotes = false)
        assertTrue(icsNoNotes.startsWith("BEGIN:VCALENDAR\r\n"))
        assertTrue(icsNoNotes.endsWith("END:VCALENDAR\r\n"))
        assertFalse(icsNoNotes.contains("فوری"))
        assertTrue(icsNoNotes.contains("SUMMARY:قرار پزشک"))

        val icsWithNotes = BackupAndExportEngine.exportIcs(templates, assignments, events, includeShiftNotes = true)
        assertTrue(icsWithNotes.contains("اتاق ۱\\, بخش ۲\\; فوری"))

        val csv = BackupAndExportEngine.exportCsv(templates, assignments, events, includeShiftNotes = true)
        assertTrue(csv.startsWith("\uFEFF"))
        assertTrue(csv.contains("\"اتاق ۱, بخش ۲; فوری\""))
        assertTrue(csv.contains("قرار پزشک (11:00)"))
    }

    @Test
    fun calendarEventLogic_yearlyJalaliAndLeapYearClamping() {
        // Esfand 30 in leap year 1403
        val esfand30Jdn = PersianCalendarEngine.persianToJdn(1403, 12, 30)
        val esfand30Iso = PersianCalendarEngine.formatIsoKey(esfand30Jdn)
        val yearlyEvent = UserEventEntity(
            id = 5,
            isoDate = esfand30Iso,
            title = "سالگرد پایان سال",
            timeText = "10:00",
            repeatYearlyJalali = true,
            reminderEnabled = true,
            reminderMinutesBefore = 30
        )

        // Common year 1404 has only 29 days in Esfand -> clamps to 1404/12/29
        val esfand29Year1404 = PersianCalendarEngine.persianToJdn(1404, 12, 29)
        assertTrue(CalendarEventLogic.occursOnJdn(yearlyEvent, esfand29Year1404))
        assertFalse(CalendarEventLogic.occursOnJdn(yearlyEvent, esfand29Year1404 - 1))

        val tz = TimeZone.getTimeZone("Asia/Tehran")
        val nowCal = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 29, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val nextTrigger = CalendarEventLogic.computeNextReminderMillis(yearlyEvent, nowCal.timeInMillis, tz)
        assertNotNull(nextTrigger)
        assertTrue(nextTrigger!! > nowCal.timeInMillis)

        // Disabled reminder returns null
        assertNull(CalendarEventLogic.computeNextReminderMillis(yearlyEvent.copy(reminderEnabled = false), nowCal.timeInMillis, tz))
    }

    @Test
    fun customRingtoneUriEncoding_roundTrip() {
        val raw = "content://media/internal/audio/media/42"
        val encoded = PersonalAlarmLogic.encodeCustomRingtoneUri(raw)
        assertTrue(PersonalAlarmLogic.isCustomRingtoneUri(encoded))
        assertEquals(raw, PersonalAlarmLogic.extractCustomRingtoneUri(encoded))
        assertFalse(PersonalAlarmLogic.isCustomRingtoneUri("chime"))
        assertNull(PersonalAlarmLogic.extractCustomRingtoneUri("chime"))
    }
}
