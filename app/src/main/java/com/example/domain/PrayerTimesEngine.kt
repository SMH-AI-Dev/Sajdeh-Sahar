package com.example.domain

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

enum class CalculationMethod(
    val titleFa: String,
    val fajrAngle: Double,
    val maghribAngle: Double,
    val ishaAngle: Double,
    val isShiaMidnight: Boolean
) {
    TEHRAN("مؤسسه ژئوفیزیک دانشگاه تهران", 17.7, 4.5, 14.0, true),
    LEVA("قم (لواء)", 16.0, 4.0, 14.0, true),
    MWL("انجمن جهانی اسلامی (MWL)", 18.0, 0.0, 17.0, false),
    ISNA("آمریکای شمالی (ISNA)", 15.0, 0.0, 15.0, false),
    EGYPT("مصر", 19.5, 0.0, 17.5, false),
    KARACHI("کراچی", 18.0, 0.0, 18.0, false)
}

enum class AsrMethod(val titleFa: String, val shadowFactor: Double) {
    SHAFI("شافعی / استاندارد", 1.0),
    HANAFI("حنفی", 2.0)
}

data class PrayerAdjustments(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val sunset: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
) {
    fun clamped(): PrayerAdjustments = copy(
        fajr = fajr.coerceIn(-60, 60),
        sunrise = sunrise.coerceIn(-60, 60),
        dhuhr = dhuhr.coerceIn(-60, 60),
        asr = asr.coerceIn(-60, 60),
        sunset = sunset.coerceIn(-60, 60),
        maghrib = maghrib.coerceIn(-60, 60),
        isha = isha.coerceIn(-60, 60)
    )
}

enum class PrayerKey(val labelFa: String, val isAzan: Boolean) {
    FAJR("اذان صبح", true),
    SUNRISE("طلوع آفتاب", false),
    DHUHR("اذان ظهر", true),
    SUNSET("غروب آفتاب", false),
    MAGHRIB("اذان مغرب", true),
    MIDNIGHT("نیمه‌شب شرعی", false)
}

data class DailyPrayerTimes(
    val fajrMinutes: Int,
    val sunriseMinutes: Int,
    val dhuhrMinutes: Int,
    val asrMinutes: Int,
    val sunsetMinutes: Int,
    val maghribMinutes: Int,
    val ishaMinutes: Int,
    val midnightMinutes: Int
) {
    fun minutesFor(key: PrayerKey): Int = when (key) {
        PrayerKey.FAJR -> fajrMinutes
        PrayerKey.SUNRISE -> sunriseMinutes
        PrayerKey.DHUHR -> dhuhrMinutes
        PrayerKey.SUNSET -> sunsetMinutes
        PrayerKey.MAGHRIB -> maghribMinutes
        PrayerKey.MIDNIGHT -> midnightMinutes
    }

    fun entries(): List<Pair<PrayerKey, Int>> = listOf(
        PrayerKey.FAJR to fajrMinutes,
        PrayerKey.SUNRISE to sunriseMinutes,
        PrayerKey.DHUHR to dhuhrMinutes,
        PrayerKey.SUNSET to sunsetMinutes,
        PrayerKey.MAGHRIB to maghribMinutes,
        PrayerKey.MIDNIGHT to midnightMinutes
    )
}

data class NextPrayerStatus(
    val key: PrayerKey,
    val targetMinutes: Int,
    val remainingSeconds: Int,
    val progress: Float // 0f..1f from previous prayer to next prayer
)

object PrayerTimesEngine {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    private fun degToRad(d: Double) = d * PI / 180.0
    private fun radToDeg(r: Double) = r * 180.0 / PI
    private fun fixAngle(a: Double): Double {
        var r = a - 360.0 * floor(a / 360.0)
        if (r < 0) r += 360.0
        return r
    }

    private fun fixHour(h: Double): Double {
        var r = h - 24.0 * floor(h / 24.0)
        if (r < 0) r += 24.0
        return r
    }

    /**
     * Resolves the UTC offset in hours for an IANA time zone ID on a given Gregorian date
     * (evaluated at 12:00 local time so DST transitions are accurately reflected).
     * Works natively on Android API 24–37+ via `java.util.TimeZone`.
     */
    fun resolveOffsetHours(timeZoneId: String, date: CalendarDate): Double {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            clear()
            set(date.year, date.month - 1, date.day, 12, 0, 0)
        }
        return tz.getOffset(cal.timeInMillis) / 3_600_000.0
    }

    /**
     * Returns the current seconds elapsed since local midnight in the given IANA time zone.
     */
    fun currentLocalSeconds(timeZoneId: String, nowMillis: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(timeZoneId)).apply {
            timeInMillis = nowMillis
        }
        return cal.get(Calendar.HOUR_OF_DAY) * 3600 +
            cal.get(Calendar.MINUTE) * 60 +
            cal.get(Calendar.SECOND)
    }

    private data class SunPosition(val decl: Double, val eqTime: Double)

    private fun sunPosition(jd: Double): SunPosition {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))
        return SunPosition(decl, eqt)
    }

    private fun computeTimeForAngle(jd: Double, lat: Double, angle: Double, isMorning: Boolean): Double {
        val sp = sunPosition(jd)
        val noon = fixHour(12.0 - sp.eqTime)
        val num = -sin(degToRad(angle)) - sin(degToRad(lat)) * sin(degToRad(sp.decl))
        val den = cos(degToRad(lat)) * cos(degToRad(sp.decl))
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        val ha = radToDeg(acos(ratio)) / 15.0
        return if (isMorning) noon - ha else noon + ha
    }

    private fun computeAsrTime(jd: Double, lat: Double, factor: Double = 1.0): Double {
        val sp = sunPosition(jd)
        val noon = fixHour(12.0 - sp.eqTime)
        val angle = -radToDeg(atan2(1.0, factor + tan(degToRad(abs(lat - sp.decl)))))
        val num = -sin(degToRad(angle)) - sin(degToRad(lat)) * sin(degToRad(sp.decl))
        val den = cos(degToRad(lat)) * cos(degToRad(sp.decl))
        val ratio = (num / den).coerceIn(-1.0, 1.0)
        val ha = radToDeg(acos(ratio)) / 15.0
        return noon + ha
    }

    /**
     * Primary IANA time-zone / DST-aware prayer time calculation with Asr shadow method and
     * user minute adjustments.
     */
    fun calculateForZone(
        date: CalendarDate,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: CalculationMethod = CalculationMethod.TEHRAN,
        asrMethod: AsrMethod = AsrMethod.SHAFI,
        adjustments: PrayerAdjustments = PrayerAdjustments()
    ): DailyPrayerTimes = calculate(
        date = date,
        latitude = latitude,
        longitude = longitude,
        timeZoneHours = resolveOffsetHours(timeZoneId, date),
        method = method,
        asrMethod = asrMethod,
        adjustments = adjustments
    )

    fun calculate(
        date: CalendarDate,
        latitude: Double,
        longitude: Double,
        timeZoneHours: Double,
        method: CalculationMethod = CalculationMethod.TEHRAN,
        asrMethod: AsrMethod = AsrMethod.SHAFI,
        adjustments: PrayerAdjustments = PrayerAdjustments()
    ): DailyPrayerTimes {
        var y = date.year
        var m = date.month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        val baseJd = floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + date.day + b - 1524.5 - longitude / (15.0 * 24.0)

        fun toMinutes(utcSolarHours: Double, offsetMin: Int): Int {
            val local = fixHour(utcSolarHours + timeZoneHours - longitude / 15.0)
            return ((local * 60.0).roundToInt() + offsetMin + 1440) % 1440
        }

        val adj = adjustments.clamped()
        val fajrH = computeTimeForAngle(baseJd + 5.0 / 24.0, latitude, method.fajrAngle, isMorning = true)
        val sunriseH = computeTimeForAngle(baseJd + 6.0 / 24.0, latitude, 0.833, isMorning = true)
        val noonSp = sunPosition(baseJd + 12.0 / 24.0)
        val dhuhrH = fixHour(12.0 - noonSp.eqTime)
        val asrH = computeAsrTime(baseJd + 15.0 / 24.0, latitude, asrMethod.shadowFactor)
        val sunsetH = computeTimeForAngle(baseJd + 18.0 / 24.0, latitude, 0.833, isMorning = false)
        val maghribH = if (method.maghribAngle == 0.0) sunsetH else computeTimeForAngle(baseJd + 18.5 / 24.0, latitude, method.maghribAngle, isMorning = false)
        val ishaH = computeTimeForAngle(baseJd + 19.5 / 24.0, latitude, method.ishaAngle, isMorning = false)

        val fajr = toMinutes(fajrH, adj.fajr)
        val sunrise = toMinutes(sunriseH, adj.sunrise)
        val dhuhr = toMinutes(dhuhrH, adj.dhuhr)
        val asr = toMinutes(asrH, adj.asr)
        val sunset = toMinutes(sunsetH, adj.sunset)
        val maghrib = toMinutes(maghribH, adj.maghrib)
        val isha = toMinutes(ishaH, adj.isha)

        // Shia midnight = midpoint from Sunset to Fajr; Sunni midnight = midpoint from Sunset to Sunrise
        val midnightSpan = if (method.isShiaMidnight) {
            (fajr + 1440 - sunset) % 1440
        } else {
            (sunrise + 1440 - sunset) % 1440
        }
        val midnight = (sunset + midnightSpan / 2) % 1440

        return DailyPrayerTimes(
            fajrMinutes = fajr,
            sunriseMinutes = sunrise,
            dhuhrMinutes = dhuhr,
            asrMinutes = asr,
            sunsetMinutes = sunset,
            maghribMinutes = maghrib,
            ishaMinutes = isha,
            midnightMinutes = midnight
        )
    }

    fun getNextPrayer(times: DailyPrayerTimes, nowSecondsOfDay: Int): NextPrayerStatus {
        val entries = times.entries()
        val nowMinutes = nowSecondsOfDay / 60
        for (i in entries.indices) {
            val (key, mins) = entries[i]
            val targetSec = mins * 60
            // Special handling if midnight wraps past 00:00 (0..3:59 AM)
            if (key == PrayerKey.MIDNIGHT && mins < 240) {
                continue
            }
            if (targetSec > nowSecondsOfDay) {
                val prevSec = if (i > 0) entries[i - 1].second * 60 else 0
                val span = (targetSec - prevSec).coerceAtLeast(1)
                val progress = ((nowSecondsOfDay - prevSec).toFloat() / span).coerceIn(0f, 1f)
                return NextPrayerStatus(key, mins, targetSec - nowSecondsOfDay, progress)
            }
        }
        // Check if midnight is after 00:00 and we're between maghrib and 24:00
        if (times.midnightMinutes < 240 && nowMinutes < times.midnightMinutes + 1440) {
            val midnightSec = (times.midnightMinutes + 1440) * 60
            val maghribSec = times.maghribMinutes * 60
            val span = (midnightSec - maghribSec).coerceAtLeast(1)
            val progress = ((nowSecondsOfDay - maghribSec).toFloat() / span).coerceIn(0f, 1f)
            return NextPrayerStatus(
                PrayerKey.MIDNIGHT,
                times.midnightMinutes,
                midnightSec - nowSecondsOfDay,
                progress
            )
        }
        // Otherwise next prayer is tomorrow's Fajr
        val nextFajrSec = (times.fajrMinutes + 1440) * 60
        val prevSec = times.maghribMinutes * 60
        val span = (nextFajrSec - prevSec).coerceAtLeast(1)
        val progress = ((nowSecondsOfDay - prevSec).toFloat() / span).coerceIn(0f, 1f)
        return NextPrayerStatus(
            PrayerKey.FAJR,
            times.fajrMinutes,
            nextFajrSec - nowSecondsOfDay,
            progress
        )
    }

    fun formatMinutes(totalMinutes: Int, usePersianDigits: Boolean): String {
        val norm = ((totalMinutes % 1440) + 1440) % 1440
        val h = norm / 60
        val m = norm % 60
        return PersianCalendarEngine.formatDigits("%02d:%02d".format(h, m), usePersianDigits)
    }

    fun formatCountdown(totalSeconds: Int, usePersianDigits: Boolean): String {
        val s = totalSeconds.coerceAtLeast(0)
        val h = s / 3600
        val m = (s % 3600) / 60
        val sec = s % 60
        return PersianCalendarEngine.formatDigits("%02d:%02d:%02d".format(h, m, sec), usePersianDigits)
    }

    /**
     * Returns Qibla bearing in degrees clockwise from True North (0..360)
     */
    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val lat1 = degToRad(latitude)
        val lon1 = degToRad(longitude)
        val lat2 = degToRad(KAABA_LAT)
        val lon2 = degToRad(KAABA_LNG)
        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        return fixAngle(radToDeg(atan2(y, x)))
    }
}
