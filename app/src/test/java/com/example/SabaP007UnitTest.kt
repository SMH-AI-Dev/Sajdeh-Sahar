package com.example

import com.example.data.db.PersonalAlarmEntity
import com.example.data.prefs.SabaPreferences
import com.example.data.prefs.UserGender
import com.example.domain.ClockThemeCatalog
import com.example.domain.DailyMessageRepository
import com.example.domain.DailyMessageRotationState
import com.example.domain.PersianCalendarEngine
import com.example.domain.PersianDate
import com.example.domain.PersonalAlarmLogic
import com.example.domain.ReligiousLibraryCatalog
import com.example.ui.components.jalaliIsoToGregorianLabel
import com.example.ui.screens.parseJalaliBirthInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class SabaP007UnitTest {

    @Test
    fun dailyMessage_fullCycleNeverRepeatsAndAvoidsBoundaryRepeat() {
        val poolSize = DailyMessageRepository.poolFor(UserGender.UNSPECIFIED).size
        assertTrue("Expected at least 40 curated messages", poolSize >= 40)

        var state = DailyMessageRotationState(lastMessageId = "", lastJdn = 0, shownIds = emptySet(), cycleSeed = 1)
        val seenIds = mutableSetOf<String>()
        val baseJdn = 2461000
        var lastId = ""

        for (i in 0 until poolSize) {
            val jdn = baseJdn + i
            val (msg, nextState) = DailyMessageRepository.selectNextMessage(
                jdn = jdn,
                todayPersian = PersianCalendarEngine.jdnToPersian(jdn),
                displayName = "",
                birthJalali = "",
                gender = UserGender.UNSPECIFIED,
                rotationState = state
            )
            assertFalse("Message ${msg.id} repeated inside cycle at day $i", seenIds.contains(msg.id))
            seenIds.add(msg.id)
            lastId = msg.id
            state = nextState
        }

        // Restart stability check on same day
        val (sameDayMsg, sameDayState) = DailyMessageRepository.selectNextMessage(
            jdn = baseJdn + poolSize - 1,
            todayPersian = PersianCalendarEngine.jdnToPersian(baseJdn + poolSize - 1),
            displayName = "",
            birthJalali = "",
            gender = UserGender.UNSPECIFIED,
            rotationState = state
        )
        assertEquals(lastId, sameDayMsg.id)
        assertEquals(state, sameDayState)

        // Next day triggers exhaustion reshuffle without immediate back-to-back repeat
        val nextJdn = baseJdn + poolSize
        val (reshuffledMsg, reshuffledState) = DailyMessageRepository.selectNextMessage(
            jdn = nextJdn,
            todayPersian = PersianCalendarEngine.jdnToPersian(nextJdn),
            displayName = "",
            birthJalali = "",
            gender = UserGender.UNSPECIFIED,
            rotationState = state
        )
        assertNotEquals("Cycle boundary must not repeat last message", lastId, reshuffledMsg.id)
        assertEquals(state.cycleSeed + 1, reshuffledState.cycleSeed)
        assertEquals(1, reshuffledState.shownIds.size)
    }

    @Test
    fun dailyMessage_birthdayGreetingRespectsOptInAndGenderPools() {
        val date = PersianDate(1405, 1, 1)
        val jdn = PersianCalendarEngine.persianToJdn(1405, 1, 1)
        val (msg, _) = DailyMessageRepository.selectNextMessage(
            jdn = jdn,
            todayPersian = date,
            displayName = "علی",
            birthJalali = "1370-01-01",
            gender = UserGender.MALE,
            rotationState = DailyMessageRotationState("", 0, emptySet(), 1)
        )
        assertTrue(msg.isBirthdayGreeting)
        assertTrue(msg.text.contains("علی"))
        assertTrue(DailyMessageRepository.poolFor(UserGender.MALE).size > DailyMessageRepository.poolFor(UserGender.UNSPECIFIED).size)
        assertTrue(DailyMessageRepository.poolFor(UserGender.FEMALE).size > DailyMessageRepository.poolFor(UserGender.UNSPECIFIED).size)
    }

    @Test
    fun clockThemes_twentyUniqueDistinctStyles() {
        val themes = ClockThemeCatalog.themes
        assertEquals(20, themes.size)
        assertEquals(20, themes.map { it.id }.toSet().size)
        assertEquals(20, themes.map { it.style }.toSet().size)
        assertTrue(themes.all { it.widgetFaithfulNoteFa.isNotBlank() })
        assertTrue(themes.any { it.isAnalog } && themes.any { !it.isAnalog })
    }

    @Test
    fun personalAlarmLogic_onceDailyWeekdaysAndIntervalMath() {
        val tz = TimeZone.getTimeZone("Asia/Tehran")
        val now = Calendar.getInstance(tz).apply {
            set(2026, Calendar.DECEMBER, 29, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        // Disabled alarm returns null
        assertNull(PersonalAlarmLogic.computeNextTriggerMillis(PersonalAlarmEntity(title = "off", hour = 12, minute = 0, enabled = false), now, tz))

        // Daily alarm later today
        val dailyLater = PersonalAlarmLogic.computeNextTriggerMillis(
            PersonalAlarmEntity(title = "daily", hour = 11, minute = 30, repeatMode = "DAILY"),
            now, tz
        )!!
        assertEquals(90L * 60_000L, dailyLater - now)

        // Daily alarm earlier today rolls to tomorrow
        val dailyNextDay = PersonalAlarmLogic.computeNextTriggerMillis(
            PersonalAlarmEntity(title = "daily", hour = 9, minute = 0, repeatMode = "DAILY"),
            now, tz
        )!!
        assertEquals(23L * 3600_000L, dailyNextDay - now)

        // Past dated ONCE returns null
        assertNull(
            PersonalAlarmLogic.computeNextTriggerMillis(
                PersonalAlarmEntity(title = "past", hour = 8, minute = 0, repeatMode = "ONCE", specificIsoDate = "2026-12-20"),
                now, tz
            )
        )

        // Weekday mask only Friday (Calendar.FRIDAY - 1 = 5)
        val friMask = 1 shl (Calendar.FRIDAY - 1)
        val friTrigger = PersonalAlarmLogic.computeNextTriggerMillis(
            PersonalAlarmEntity(title = "fri", hour = 7, minute = 0, repeatMode = "WEEKDAYS", repeatDaysMask = friMask),
            now, tz
        )!!
        val friCal = Calendar.getInstance(tz).apply { timeInMillis = friTrigger }
        assertEquals(Calendar.FRIDAY, friCal.get(Calendar.DAY_OF_WEEK))

        // Interval days (every 3 days)
        val intervalTrigger = PersonalAlarmLogic.computeNextTriggerMillis(
            PersonalAlarmEntity(title = "med", hour = 10, minute = 0, repeatMode = "INTERVAL_DAYS", intervalDays = 3, createdAtMillis = now),
            now, tz
        )!!
        assertEquals(3L * 24L * 3600_000L, intervalTrigger - now)
    }

    @Test
    fun religiousLibrary_onlyHttpsVerifiedMetadata() {
        assertTrue(ReligiousLibraryCatalog.items.size >= 8)
        ReligiousLibraryCatalog.items.forEach { item ->
            assertTrue("URL must use HTTPS: ${item.url}", item.url.startsWith("https://"))
            assertTrue(item.titleFa.isNotBlank())
            assertTrue(item.publisherFa.isNotBlank())
            assertTrue(item.verifiedDate.isNotBlank())
        }
    }

    @Test
    fun privacyDefaultAndPersianDobValidation() {
        val defaults = SabaPreferences()
        assertFalse("Shift notes must stay hidden on lock screen by default", defaults.notifShowShiftNotesPublic)
        assertTrue(defaults.dailyMessageEnabled)
        assertEquals("1370-01-15", parseJalaliBirthInput("1370", "1", "15"))
        assertNull(parseJalaliBirthInput("1200", "1", "1"))
        assertNull(parseJalaliBirthInput("1404", "12", "30")) // 1404 is not a leap year
        assertNotNull(jalaliIsoToGregorianLabel("1370-01-15", false))
    }
}
