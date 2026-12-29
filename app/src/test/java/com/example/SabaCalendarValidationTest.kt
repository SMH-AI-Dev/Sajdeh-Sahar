package com.example

import com.example.domain.CalendarDate
import com.example.domain.PersianCalendarEngine
import com.example.domain.PersianDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

/**
 * Validates Solar Hijri (Jalali) leap years, Nowruz boundaries, month lengths,
 * 10,000-day bidirectional round-trips, Tabular Hijri offsets, and timezone-aware todayJdn().
 */
class SabaCalendarValidationTest {

    @Test
    fun leapYears_matchAuthoritativeIranianCalendar() {
        assertTrue(PersianCalendarEngine.isPersianLeapYear(1399))
        assertFalse(PersianCalendarEngine.isPersianLeapYear(1400))
        assertFalse(PersianCalendarEngine.isPersianLeapYear(1401))
        assertFalse(PersianCalendarEngine.isPersianLeapYear(1402))
        assertTrue(PersianCalendarEngine.isPersianLeapYear(1403))
        assertFalse(PersianCalendarEngine.isPersianLeapYear(1404))
        assertFalse(PersianCalendarEngine.isPersianLeapYear(1405))
        assertFalse(PersianCalendarEngine.isPersianLeapYear(1406))
        assertFalse(PersianCalendarEngine.isPersianLeapYear(1407))
        assertTrue(PersianCalendarEngine.isPersianLeapYear(1408))

        assertEquals(30, PersianCalendarEngine.persianDaysInMonth(1403, 12))
        assertEquals(29, PersianCalendarEngine.persianDaysInMonth(1404, 12))
        assertEquals(30, PersianCalendarEngine.persianDaysInMonth(1408, 12))
    }

    @Test
    fun nowruzAndYearEndTransitions_matchExpectedGregorianDates() {
        // Nowruz 1403 = 2024-03-20 (leap year)
        val n1403 = PersianCalendarEngine.persianToJdn(1403, 1, 1)
        assertEquals(CalendarDate(2024, 3, 20), PersianCalendarEngine.jdnToGregorian(n1403))

        // Esfand 30, 1403 = 2025-03-20 -> next day is Nowruz 1404 = 2025-03-21
        val end1403 = PersianCalendarEngine.persianToJdn(1403, 12, 30)
        assertEquals(CalendarDate(2025, 3, 20), PersianCalendarEngine.jdnToGregorian(end1403))
        assertEquals(PersianDate(1404, 1, 1), PersianCalendarEngine.jdnToPersian(end1403 + 1))
        assertEquals(CalendarDate(2025, 3, 21), PersianCalendarEngine.jdnToGregorian(end1403 + 1))

        // Esfand 29, 1404 = 2026-03-20 -> next day is Nowruz 1405 = 2026-03-21
        val end1404 = PersianCalendarEngine.persianToJdn(1404, 12, 29)
        assertEquals(CalendarDate(2026, 3, 20), PersianCalendarEngine.jdnToGregorian(end1404))
        assertEquals(PersianDate(1405, 1, 1), PersianCalendarEngine.jdnToPersian(end1404 + 1))
        assertEquals(CalendarDate(2026, 3, 21), PersianCalendarEngine.jdnToGregorian(end1404 + 1))
    }

    @Test
    fun monthEndBoundaries_allTwelveMonthsHaveCorrectLengths() {
        for (year in listOf(1403, 1404, 1405, 1408)) {
            for (month in 1..12) {
                val expectedLen = when {
                    month <= 6 -> 31
                    month <= 11 -> 30
                    PersianCalendarEngine.isPersianLeapYear(year) -> 30
                    else -> 29
                }
                assertEquals(expectedLen, PersianCalendarEngine.persianDaysInMonth(year, month))
                val lastDayJdn = PersianCalendarEngine.persianToJdn(year, month, expectedLen)
                val nextDay = PersianCalendarEngine.jdnToPersian(lastDayJdn + 1)
                if (month < 12) {
                    assertEquals(PersianDate(year, month + 1, 1), nextDay)
                } else {
                    assertEquals(PersianDate(year + 1, 1, 1), nextDay)
                }
            }
        }
    }

    @Test
    fun roundTripConversions_holdOverTenThousandConsecutiveDays() {
        val startJdn = PersianCalendarEngine.gregorianToJdn(2015, 1, 1)
        for (offset in 0 until 10_000) {
            val jdn = startJdn + offset
            val g = PersianCalendarEngine.jdnToGregorian(jdn)
            assertEquals("Gregorian round-trip failed at jdn=$jdn", jdn, PersianCalendarEngine.gregorianToJdn(g.year, g.month, g.day))

            val p = PersianCalendarEngine.jdnToPersian(jdn)
            assertEquals("Persian round-trip failed at jdn=$jdn", jdn, PersianCalendarEngine.persianToJdn(p.year, p.month, p.day))

            val h = PersianCalendarEngine.jdnToHijri(jdn)
            assertEquals("Hijri round-trip failed at jdn=$jdn", jdn, PersianCalendarEngine.hijriToJdn(h.year, h.month, h.day))
        }
    }

    @Test
    fun hijriOffset_shiftsExactlyByRequestedDays() {
        val baseJdn = PersianCalendarEngine.gregorianToJdn(2026, 3, 21)
        val base = PersianCalendarEngine.getFullDate(baseJdn, hijriOffset = 0)
        for (delta in -2..2) {
            val shifted = PersianCalendarEngine.getFullDate(baseJdn, hijriOffset = delta)
            val baseHijriJdn = PersianCalendarEngine.hijriToJdn(base.hijri.year, base.hijri.month, base.hijri.day)
            val shiftedHijriJdn = PersianCalendarEngine.hijriToJdn(shifted.hijri.year, shifted.hijri.month, shifted.hijri.day)
            assertEquals(delta, shiftedHijriJdn - baseHijriJdn)
        }
    }

    @Test
    fun todayJdn_acceptsExplicitTimeZonesWithoutError() {
        val tehran = PersianCalendarEngine.todayJdn(TimeZone.getTimeZone("Asia/Tehran"))
        val toronto = PersianCalendarEngine.todayJdn(TimeZone.getTimeZone("America/Toronto"))
        val diff = kotlin.math.abs(tehran - toronto)
        assertTrue("Expected date difference <= 1 day between Tehran and Toronto, got $diff", diff <= 1)
    }
}
