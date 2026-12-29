package com.example

import com.example.data.prefs.UserGender
import com.example.domain.CitiesCatalog
import com.example.domain.DailyMessageRepository
import com.example.domain.PersianCalendarEngine
import com.example.domain.PersianDate
import com.example.ui.screens.parseJalaliBirthInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SabaPhase1AUnitTest {

    @Test
    fun citySearch_matchesPersianArabicEnglishAndAliases() {
        assertTrue(CitiesCatalog.search("تهران").any { it.id == "tehran" })
        assertTrue(CitiesCatalog.search("طهران").any { it.id == "tehran" })
        assertTrue(CitiesCatalog.search("Tehran").any { it.id == "tehran" })
        assertTrue(CitiesCatalog.search("أصفهان").any { it.id == "isfahan" })
        assertTrue(CitiesCatalog.search("Esfahan").any { it.id == "isfahan" })
        assertTrue(CitiesCatalog.search("مكه").any { it.id == "mecca" })
        assertTrue(CitiesCatalog.search("tus").any { it.id == "mashhad" })
        assertTrue(CitiesCatalog.search("mhd").any { it.id == "mashhad" })
        assertTrue(CitiesCatalog.search("dxb").any { it.id == "dubai" })
        assertTrue(CitiesCatalog.search("امارات").any { it.id == "dubai" })
        assertTrue(CitiesCatalog.search("فارس").any { it.id == "shiraz" })
        assertEquals(CitiesCatalog.cities.size, CitiesCatalog.search("   ").size)
    }

    @Test
    fun dailyMessage_isDeterministicAndNonRepeatingAcross30Days() {
        val baseJdn = PersianCalendarEngine.persianToJdn(1405, 1, 1)
        val firstDay = DailyMessageRepository.messageForDate(
            jdn = baseJdn,
            todayPersian = PersianDate(1405, 1, 1),
            displayName = "",
            birthJalali = "",
            gender = UserGender.UNSPECIFIED
        )
        val firstDayAgain = DailyMessageRepository.messageForDate(
            jdn = baseJdn,
            todayPersian = PersianDate(1405, 1, 1),
            displayName = "",
            birthJalali = "",
            gender = UserGender.UNSPECIFIED
        )
        assertEquals(firstDay, firstDayAgain)
        assertFalse(firstDay.isBirthdayGreeting)

        val uniqueMessages = (0 until 30).map { offset ->
            val jdn = baseJdn + offset
            DailyMessageRepository.messageForDate(
                jdn = jdn,
                todayPersian = PersianCalendarEngine.jdnToPersian(jdn),
                displayName = "",
                birthJalali = "",
                gender = UserGender.UNSPECIFIED
            ).text
        }.toSet()
        assertEquals(30, uniqueMessages.size)
    }

    @Test
    fun dailyMessage_birthdayGreetingRespectsOptInDateAndName() {
        val date = PersianDate(1405, 4, 15)
        val jdn = PersianCalendarEngine.persianToJdn(1405, 4, 15)

        val withName = DailyMessageRepository.messageForDate(
            jdn = jdn,
            todayPersian = date,
            displayName = "علی",
            birthJalali = "1375-04-15",
            gender = UserGender.MALE
        )
        assertTrue(withName.isBirthdayGreeting)
        assertTrue(withName.text.contains("علی"))
        assertTrue(withName.text.contains("زادروز"))

        val withoutName = DailyMessageRepository.messageForDate(
            jdn = jdn,
            todayPersian = date,
            displayName = "",
            birthJalali = "1375-04-15",
            gender = UserGender.UNSPECIFIED
        )
        assertTrue(withoutName.isBirthdayGreeting)
        assertTrue(withoutName.text.contains("زادروز"))

        val nonBirthday = DailyMessageRepository.messageForDate(
            jdn = jdn,
            todayPersian = date,
            displayName = "سارا",
            birthJalali = "1375-04-16",
            gender = UserGender.FEMALE
        )
        assertFalse(nonBirthday.isBirthdayGreeting)
        assertNotEquals(withName.text, nonBirthday.text)
    }

    @Test
    fun parseJalaliBirthInput_validatesCorrectly() {
        assertNull(parseJalaliBirthInput("", "", ""))
        assertEquals("1370-04-09", parseJalaliBirthInput("1370", "4", "9"))
        assertNull(parseJalaliBirthInput("1370", "13", "1"))
        assertNull(parseJalaliBirthInput("1370", "7", "31")) // Mehr has 30 days
        assertNull(parseJalaliBirthInput("1370", "4", ""))
        assertNull(parseJalaliBirthInput("1200", "1", "1"))
    }
}
