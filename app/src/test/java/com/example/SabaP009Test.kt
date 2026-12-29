package com.example

import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import com.example.data.db.ShiftAssignmentEntity
import com.example.data.db.ShiftTemplateEntity
import com.example.data.prefs.SabaPreferences
import com.example.data.prefs.SabaPreferencesStore
import com.example.domain.NotificationThemesCatalog
import com.example.domain.PersianCalendarEngine
import com.example.domain.ShiftPresetsCatalog
import com.example.service.SabaNotificationHelper
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SabaP009Test {

    private fun collectAllText(view: View): List<String> {
        val result = mutableListOf<String>()
        if (view is TextView && view.visibility == View.VISIBLE) {
            result.add(view.text.toString())
        } else if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                result.addAll(collectAllText(view.getChildAt(i)))
            }
        }
        return result
    }

    @Test
    fun notificationThemesCatalog_has10UniqueThemesWithDistinctDrawables() {
        val themes = NotificationThemesCatalog.themes
        assertEquals(10, themes.size)
        assertEquals(10, themes.map { it.id }.toSet().size)
        assertEquals(10, themes.map { it.nameFa }.toSet().size)
        assertEquals((1..10).toList(), themes.map { it.indexNumber })
        assertEquals(10, themes.map { it.bannerBgRes }.toSet().size)
        assertEquals(10, themes.map { it.badgeBgRes }.toSet().size)
        // Verify fallback returns first theme
        assertEquals(NotificationThemesCatalog.DEFAULT_THEME_ID, NotificationThemesCatalog.byId("nonexistent").id)
    }

    @Test
    fun persistentNotification_rendersAll10ThemesWithWorkShiftAndProtectsPrivateNotes() {
        val app = RuntimeEnvironment.getApplication()
        val shiftTemplate = ShiftTemplateEntity(
            id = 1L,
            name = "شیفت صبح",
            shortCode = "ص",
            startTime = "07:00",
            endTime = "15:00",
            durationMinutes = 480,
            colorHex = 0xFF0E7C76,
            iconKey = "sun"
        )
        val assignment = ShiftAssignmentEntity(
            isoDate = "2026-12-29",
            templateId = 1L,
            note = "یادداشت خصوصی شیفت"
        )

        // All 10 themes inflate cleanly in both compact & expanded views, display shift publicly, and hide private note when disabled
        NotificationThemesCatalog.themes.forEach { theme ->
            val prefs = SabaPreferences(
                notifThemeId = theme.id,
                persistentNotifEnabled = true,
                showOnLockScreen = true,
                notifShowShift = true,
                notifShowShiftNotesPublic = false,
                usePersianDigits = true
            )
            val notif = SabaNotificationHelper.buildPersistentNotification(
                context = app,
                prefs = prefs,
                todayShift = assignment to shiftTemplate
            )
            assertNotNull(notif.contentView)
            assertNotNull(notif.bigContentView)

            val compactHost = FrameLayout(app)
            val compactView = notif.contentView.apply(app, compactHost)
            val compactTexts = collectAllText(compactView).joinToString(" | ")
            assertTrue("Theme ${theme.id} compact view missing shift name", compactTexts.contains("شیفت صبح"))
            assertFalse("Theme ${theme.id} compact view leaked private note", compactTexts.contains("یادداشت خصوصی شیفت"))

            val expandedHost = FrameLayout(app)
            val expandedView = notif.bigContentView.apply(app, expandedHost)
            val expandedTexts = collectAllText(expandedView).joinToString(" | ")
            assertTrue("Theme ${theme.id} expanded view missing shift name", expandedTexts.contains("شیفت صبح"))
            assertTrue("Theme ${theme.id} expanded view missing fajr column label", expandedTexts.contains("صبح"))
            assertTrue("Theme ${theme.id} expanded view missing maghrib column label", expandedTexts.contains("مغرب"))
            assertFalse("Theme ${theme.id} expanded view leaked private note", expandedTexts.contains("یادداشت خصوصی شیفت"))
        }

        // When user explicitly enables public shift notes, expanded view shows note
        val publicNotesPrefs = SabaPreferences(
            notifThemeId = "sajdeh_emerald",
            persistentNotifEnabled = true,
            showOnLockScreen = true,
            notifShowShift = true,
            notifShowShiftNotesPublic = true
        )
        val publicNotif = SabaNotificationHelper.buildPersistentNotification(
            context = app,
            prefs = publicNotesPrefs,
            todayShift = assignment to shiftTemplate
        )
        val expandedPublic = collectAllText(publicNotif.bigContentView.apply(app, FrameLayout(app))).joinToString(" | ")
        assertTrue(expandedPublic.contains("یادداشت خصوصی شیفت"))
    }

    @Test
    fun defaultBirthDate1361Azar24_matchesWednesdayInScreenshot() {
        assertEquals("1361-09-24", ShiftPresetsCatalog.DEFAULT_BIRTH_JALALI)
        val jdn = PersianCalendarEngine.persianToJdn(
            ShiftPresetsCatalog.DEFAULT_BIRTH_YEAR,
            ShiftPresetsCatalog.DEFAULT_BIRTH_MONTH,
            ShiftPresetsCatalog.DEFAULT_BIRTH_DAY
        )
        val info = PersianCalendarEngine.getFullDate(jdn, 0)
        val weekday = PersianCalendarEngine.persianWeekDays[info.dayOfWeekIndex]
        assertEquals("چهارشنبه", weekday)
        assertEquals(1982, info.gregorian.year)
        assertEquals(12, info.gregorian.month)
        assertEquals(15, info.gregorian.day)
    }

    @Test
    fun shiftPresetsCatalog_has20ValidPresetsThatResolveToTemplates() {
        assertEquals(20, ShiftPresetsCatalog.presets.size)
        assertEquals(20, ShiftPresetsCatalog.presets.map { it.id }.toSet().size)
        assertEquals(20, ShiftPresetsCatalog.presets.map { it.titleFa }.toSet().size)

        val templates = listOf(
            ShiftTemplateEntity(id = 1L, name = "صبح", shortCode = "ص", startTime = "07:00", endTime = "15:00", durationMinutes = 480, colorHex = 0xFF0E7C76, iconKey = "sun"),
            ShiftTemplateEntity(id = 2L, name = "عصر", shortCode = "ع", startTime = "15:00", endTime = "23:00", durationMinutes = 480, colorHex = 0xFFD99A4E, iconKey = "twilight"),
            ShiftTemplateEntity(id = 3L, name = "شب", shortCode = "ش", startTime = "23:00", endTime = "07:00", durationMinutes = 480, colorHex = 0xFF39509A, iconKey = "moon"),
            ShiftTemplateEntity(id = 4L, name = "استراحت", shortCode = "آف", startTime = "00:00", endTime = "00:00", durationMinutes = 0, colorHex = 0xFF4A9D6F, iconKey = "rest"),
            ShiftTemplateEntity(id = 5L, name = "۲۴ ساعته", shortCode = "۲۴", startTime = "07:00", endTime = "07:00", durationMinutes = 1440, colorHex = 0xFFC83E4D, iconKey = "work")
        )

        ShiftPresetsCatalog.presets.forEach { preset ->
            val resolved = ShiftPresetsCatalog.resolveTemplateIds(preset, templates)
            assertNotNull("Preset ${preset.id} failed to resolve", resolved)
            assertEquals(preset.sequence.size, resolved!!.size)
        }
    }

    @Test
    fun birthdayCountdown_handlesSameDayUpcomingAndLeapEsfand30() {
        val birthdayJdn = PersianCalendarEngine.persianToJdn(1405, 9, 24)
        val sameDay = ShiftPresetsCatalog.computeBirthdayCountdown("1361-09-24", birthdayJdn, 10 * 3600)
        assertNotNull(sameDay)
        assertTrue(sameDay!!.isTodayBirthday)
        assertEquals(0, sameDay.daysLeft)

        val twoDaysBefore = birthdayJdn - 2
        // 12:00 noon -> 1 day and 12 hours left
        val upcoming = ShiftPresetsCatalog.computeBirthdayCountdown("1361-09-24", twoDaysBefore, 12 * 3600)
        assertNotNull(upcoming)
        assertFalse(upcoming!!.isTodayBirthday)
        assertEquals(1, upcoming.daysLeft)
        assertEquals(12, upcoming.hoursLeft)
        assertEquals(0, upcoming.minutesLeft)

        // Esfand 30 in leap year 1399 clamps safely to Esfand 29 in non-leap year 1404
        val esfand29Year1404 = PersianCalendarEngine.persianToJdn(1404, 12, 29)
        val leapBirthdayToday = ShiftPresetsCatalog.computeBirthdayCountdown("1399-12-30", esfand29Year1404, 9 * 3600)
        assertNotNull(leapBirthdayToday)
        assertTrue(leapBirthdayToday!!.isTodayBirthday)
    }

    @Test
    fun preferencesStore_persistsNotifThemeCalendarToggleAndAsrIshaFlags() = runBlocking {
        val app = RuntimeEnvironment.getApplication()
        val store = SabaPreferencesStore(app)
        store.update {
            it.copy(
                notifThemeId = "nocturnal_sahar",
                showShiftsInCalendar = false,
                azanAsrEnabled = true,
                azanIshaEnabled = true
            )
        }
        val loaded = store.getSnapshot()
        assertEquals("nocturnal_sahar", loaded.notifThemeId)
        assertFalse(loaded.showShiftsInCalendar)
        assertTrue(loaded.azanAsrEnabled)
        assertTrue(loaded.azanIshaEnabled)
        assertNotEquals(NotificationThemesCatalog.DEFAULT_THEME_ID, loaded.notifThemeId)
    }
}
