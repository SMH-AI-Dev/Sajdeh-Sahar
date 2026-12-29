package com.example

import com.example.domain.CalculationMethod
import com.example.domain.CalendarDate
import com.example.domain.CitiesCatalog
import com.example.domain.PersianCalendarEngine
import com.example.domain.PrayerTimesEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SabaDomainUnitTest {
    @Test
    fun jalaliGregorianRoundTrip_nowruz1405() {
        val jdn = PersianCalendarEngine.persianToJdn(1405, 1, 1)
        val g = PersianCalendarEngine.jdnToGregorian(jdn)
        val p = PersianCalendarEngine.jdnToPersian(jdn)
        assertEquals(2026, g.year)
        assertEquals(3, g.month)
        assertEquals(21, g.day)
        assertEquals(1405, p.year)
        assertEquals(1, p.month)
        assertEquals(1, p.day)
    }

    @Test
    fun jalaliRoundTrip_multipleDates() {
        val start = PersianCalendarEngine.gregorianToJdn(2020, 1, 1)
        for (jdn in start..(start + 3000)) {
            val p = PersianCalendarEngine.jdnToPersian(jdn)
            assertEquals("Mismatch for $p", jdn, PersianCalendarEngine.persianToJdn(p.year, p.month, p.day))
            val g = PersianCalendarEngine.jdnToGregorian(jdn)
            assertEquals(jdn, PersianCalendarEngine.gregorianToJdn(g.year, g.month, g.day))
        }
    }

    @Test
    fun tehranPrayerTimes_arePhysicallyOrdered() {
        val tehran = CitiesCatalog.byId("tehran")
        val times = PrayerTimesEngine.calculate(
            CalendarDate(2026, 6, 21),
            tehran.latitude,
            tehran.longitude,
            tehran.timeZoneHours,
            CalculationMethod.TEHRAN
        )
        assertTrue("Fajr (${times.fajrMinutes}) < Sunrise (${times.sunriseMinutes})", times.fajrMinutes < times.sunriseMinutes)
        assertTrue("Sunrise < Dhuhr", times.sunriseMinutes < times.dhuhrMinutes)
        assertTrue("Dhuhr < Sunset", times.dhuhrMinutes < times.sunsetMinutes)
        assertTrue("Sunset <= Maghrib", times.sunsetMinutes <= times.maghribMinutes)
        assertTrue("Maghrib < Isha", times.maghribMinutes < times.ishaMinutes)
    }

    @Test
    fun tehranQiblaBearing_isSouthWest() {
        val tehran = CitiesCatalog.byId("tehran")
        val bearing = PrayerTimesEngine.calculateQiblaBearing(tehran.latitude, tehran.longitude)
        assertTrue("Expected Tehran Qibla ~218 deg, got $bearing", bearing in 210.0..226.0)
    }
}
