package com.example

import com.example.domain.AsrMethod
import com.example.domain.CalculationMethod
import com.example.domain.CalendarDate
import com.example.domain.PrayerAdjustments
import com.example.domain.PrayerTimesEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression tests for IANA time-zone / DST evaluation, Shia vs. Sunni midnight distinction,
 * Asr calculation method (Shafi vs. Hanafi), and per-prayer minute adjustments.
 */
class SabaPrayerTimeZoneRegressionTest {

    @Test
    fun resolveOffsetHours_iranPermanentStandardTime_andBerlinDstShift() {
        val winter = CalendarDate(2026, 1, 15)
        val summer = CalendarDate(2026, 7, 15)

        // Iran abolished DST in Sep 2022 -> Asia/Tehran is permanently UTC+3:30
        assertEquals(3.5, PrayerTimesEngine.resolveOffsetHours("Asia/Tehran", winter), 0.001)
        assertEquals(3.5, PrayerTimesEngine.resolveOffsetHours("Asia/Tehran", summer), 0.001)

        // Iraq & Saudi Arabia are permanently UTC+3:00
        assertEquals(3.0, PrayerTimesEngine.resolveOffsetHours("Asia/Baghdad", winter), 0.001)
        assertEquals(3.0, PrayerTimesEngine.resolveOffsetHours("Asia/Riyadh", summer), 0.001)

        // Europe/Berlin transitions from UTC+1 (CET) in winter to UTC+2 (CEST) in summer
        assertEquals(1.0, PrayerTimesEngine.resolveOffsetHours("Europe/Berlin", winter), 0.001)
        assertEquals(2.0, PrayerTimesEngine.resolveOffsetHours("Europe/Berlin", summer), 0.001)
    }

    @Test
    fun calculateForZone_producesOrderedSaneTimesForKeyCities() {
        val date = CalendarDate(2026, 3, 21)
        val specs = listOf(
            Triple("Tehran", 35.6944 to 51.4215, "Asia/Tehran"),
            Triple("Najaf", 32.0259 to 44.3463, "Asia/Baghdad"),
            Triple("Karbala", 32.6160 to 44.0249, "Asia/Baghdad"),
            Triple("Mecca", 21.4266 to 39.8256, "Asia/Riyadh"),
            Triple("Berlin", 52.5244 to 13.4105, "Europe/Berlin")
        )
        for ((name, coords, tz) in specs) {
            val t = PrayerTimesEngine.calculateForZone(
                date = date,
                latitude = coords.first,
                longitude = coords.second,
                timeZoneId = tz,
                method = CalculationMethod.TEHRAN
            )
            assertTrue("$name fajr < sunrise", t.fajrMinutes < t.sunriseMinutes)
            assertTrue("$name sunrise < dhuhr", t.sunriseMinutes < t.dhuhrMinutes)
            assertTrue("$name dhuhr < asr", t.dhuhrMinutes < t.asrMinutes)
            assertTrue("$name asr < sunset", t.asrMinutes < t.sunsetMinutes)
            assertTrue("$name sunset <= maghrib", t.sunsetMinutes <= t.maghribMinutes)
        }
    }

    @Test
    fun berlinSummerPrayerTimes_reflectDstHourShiftOverFixedUtcPlus1() {
        val summer = CalendarDate(2026, 7, 15)
        val fixedWinterOffset = PrayerTimesEngine.calculate(
            date = summer,
            latitude = 52.5244,
            longitude = 13.4105,
            timeZoneHours = 1.0,
            method = CalculationMethod.MWL
        )
        val dstAware = PrayerTimesEngine.calculateForZone(
            date = summer,
            latitude = 52.5244,
            longitude = 13.4105,
            timeZoneId = "Europe/Berlin",
            method = CalculationMethod.MWL
        )
        // CEST (UTC+2) must be exactly +60 minutes ahead of fixed CET (UTC+1)
        assertEquals(60, dstAware.dhuhrMinutes - fixedWinterOffset.dhuhrMinutes)
        assertEquals(60, dstAware.sunriseMinutes - fixedWinterOffset.sunriseMinutes)
    }

    @Test
    fun shiaMidnightDiffersFromSunniMidnight() {
        val date = CalendarDate(2026, 6, 21)
        // Same angles except isShiaMidnight flag: compare computed midpoint against formula
        val shia = PrayerTimesEngine.calculateForZone(date, 35.6944, 51.4215, "Asia/Tehran", CalculationMethod.TEHRAN)
        val expectedShiaSpan = (shia.fajrMinutes + 1440 - shia.sunsetMinutes) % 1440
        assertEquals((shia.sunsetMinutes + expectedShiaSpan / 2) % 1440, shia.midnightMinutes)

        val sunni = PrayerTimesEngine.calculateForZone(date, 35.6944, 51.4215, "Asia/Tehran", CalculationMethod.MWL)
        val expectedSunniSpan = (sunni.sunriseMinutes + 1440 - sunni.sunsetMinutes) % 1440
        assertEquals((sunni.sunsetMinutes + expectedSunniSpan / 2) % 1440, sunni.midnightMinutes)

        // Because sunrise is strictly later than fajr, Sunni midnight must be later than Shia midnight on same night
        val shiaOffsetFromSunset = (shia.midnightMinutes + 1440 - shia.sunsetMinutes) % 1440
        val sunniOffsetFromSunset = (sunni.midnightMinutes + 1440 - sunni.sunsetMinutes) % 1440
        assertTrue("Expected Sunni midnight span ($sunniOffsetFromSunset) > Shia ($shiaOffsetFromSunset)", sunniOffsetFromSunset > shiaOffsetFromSunset)
    }

    @Test
    fun asrHanafiIsStrictlyLaterThanShafi_andAdjustmentsClampProperly() {
        val date = CalendarDate(2026, 5, 1)
        val shafi = PrayerTimesEngine.calculateForZone(date, 35.6944, 51.4215, "Asia/Tehran", CalculationMethod.MWL, AsrMethod.SHAFI)
        val hanafi = PrayerTimesEngine.calculateForZone(date, 35.6944, 51.4215, "Asia/Tehran", CalculationMethod.MWL, AsrMethod.HANAFI)
        assertTrue("Expected Hanafi Asr (${hanafi.asrMinutes}) > Shafi Asr (${shafi.asrMinutes})", hanafi.asrMinutes > shafi.asrMinutes)

        val adjusted = PrayerTimesEngine.calculateForZone(
            date = date,
            latitude = 35.6944,
            longitude = 51.4215,
            timeZoneId = "Asia/Tehran",
            method = CalculationMethod.MWL,
            asrMethod = AsrMethod.SHAFI,
            adjustments = PrayerAdjustments(fajr = -5, dhuhr = 10, maghrib = 120) // 120 clamps to +60
        )
        assertEquals((shafi.fajrMinutes - 5 + 1440) % 1440, adjusted.fajrMinutes)
        assertEquals((shafi.dhuhrMinutes + 10) % 1440, adjusted.dhuhrMinutes)
        assertEquals((shafi.maghribMinutes + 60) % 1440, adjusted.maghribMinutes)
    }
}
