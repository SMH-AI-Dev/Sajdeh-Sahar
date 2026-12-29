package com.example.domain

import java.util.Calendar
import java.util.TimeZone

data class CalendarDate(val year: Int, val month: Int, val day: Int) {
    fun toEpochKey(): Int = PersianCalendarEngine.gregorianToJdn(year, month, day)

    override fun toString(): String = "%04d-%02d-%02d".format(year, month, day)
}

data class PersianDate(val year: Int, val month: Int, val day: Int)
data class HijriDate(val year: Int, val month: Int, val day: Int)

data class FullDateInfo(
    val gregorian: CalendarDate,
    val persian: PersianDate,
    val hijri: HijriDate,
    val jdn: Int,
    val dayOfWeekIndex: Int // 0 = Saturday (شنبه) ... 6 = Friday (جمعه)
)

object PersianCalendarEngine {
    val persianMonths = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    val hijriMonths = listOf(
        "محرم", "صفر", "ربیع‌الاول", "ربیع‌الثانی",
        "جمادی‌الاول", "جمادی‌الثانی", "رجب", "شعبان",
        "رمضان", "شوال", "ذی‌القعده", "ذی‌الحجه"
    )

    val gregorianMonthsFa = listOf(
        "ژانویه", "فوریه", "مارس", "آوریل", "مه", "ژوئن",
        "جولای", "آگوست", "سپتامبر", "اکتبر", "نوامبر", "دسامبر"
    )

    val persianWeekDays = listOf(
        "شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"
    )

    val persianWeekDaysShort = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")

    fun todayJdn(timeZone: TimeZone = TimeZone.getDefault()): Int {
        val cal = Calendar.getInstance(timeZone)
        return gregorianToJdn(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun getFullDate(jdn: Int, hijriOffset: Int = 0): FullDateInfo {
        val g = jdnToGregorian(jdn)
        val p = jdnToPersian(jdn)
        val h = jdnToHijri(jdn + hijriOffset)
        // Monday is JDN % 7 == 0, so Saturday is (jdn + 2) % 7 == 0
        val dowSaturdayFirst = (jdn + 2) % 7
        return FullDateInfo(g, p, h, jdn, dowSaturdayFirst)
    }

    fun gregorianToJdn(gy: Int, gm: Int, gd: Int): Int {
        val a = (14 - gm) / 12
        val y = gy + 4800 - a
        val m = gm + 12 * a - 3
        return gd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun jdnToGregorian(jdn: Int): CalendarDate {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - (146097 * b) / 4
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + m / 10
        return CalendarDate(year, month, day)
    }

    // Kazimierz M. Borkowski algorithm for Solar Hijri (Jalali/Iranian) calendar
    private val breaks = intArrayOf(
        -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
        1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
    )

    private data class JalCalResult(val leap: Int, val gy: Int, val march: Int)

    private fun jalCal(jy: Int): JalCalResult {
        val gy = jy + 621
        var leapJ = -14
        var jp = breaks[0]
        var jump = 0
        for (i in 1 until breaks.size) {
            val jm = breaks[i]
            jump = jm - jp
            if (jy < jm) break
            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            jp = jm
        }
        var n = jy - jp
        leapJ += (n / 33) * 8 + ((n % 33) + 3) / 4
        if ((jump % 33) == 4 && jump - n == 4) leapJ += 1
        val leapG = gy / 4 - ((gy / 100 + 1) * 3) / 4 - 150
        val march = 20 + leapJ - leapG
        if (jump - n < 6) n = n - jump + ((jump + 4) / 33) * 33
        var leap = (((n + 1) % 33) - 1) % 4
        if (leap == -1) leap = 4
        return JalCalResult(leap, gy, march)
    }

    fun isPersianLeapYear(jy: Int): Boolean {
        return jalCal(jy).leap == 0
    }

    fun persianDaysInMonth(jy: Int, jm: Int): Int {
        return when {
            jm <= 6 -> 31
            jm <= 11 -> 30
            isPersianLeapYear(jy) -> 30
            else -> 29
        }
    }

    fun persianToJdn(jy: Int, jm: Int, jd: Int): Int {
        val r = jalCal(jy)
        return gregorianToJdn(r.gy, 3, r.march) + (jm - 1) * 31 - (jm / 7) * (jm - 7) + jd - 1
    }

    fun jdnToPersian(jdn: Int): PersianDate {
        val gy = jdnToGregorian(jdn).year
        var jy = gy - 621
        val r = jalCal(jy)
        val jdn1f = gregorianToJdn(gy, 3, r.march)
        var k = jdn - jdn1f
        if (k >= 0) {
            if (k <= 185) {
                val jm = 1 + k / 31
                val jd = (k % 31) + 1
                return PersianDate(jy, jm, jd)
            } else {
                k -= 186
            }
        } else {
            jy -= 1
            k += 179
            if (r.leap == 1) k += 1
        }
        val jm = 7 + k / 30
        val jd = (k % 30) + 1
        return PersianDate(jy, jm, jd)
    }

    // Islamic Civil (Tabular) calendar conversion via JDN
    fun hijriToJdn(hy: Int, hm: Int, hd: Int): Int {
        return ((11 * hy + 3) / 30) + 354 * hy + 30 * hm - ((hm - 1) / 2) + hd + 1948440 - 385
    }

    fun jdnToHijri(jdn: Int): HijriDate {
        var l = jdn - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val hm = (24 * l) / 709
        val hd = l - (709 * hm) / 24
        val hy = 30 * n + j - 30
        return HijriDate(hy, hm, hd)
    }

    fun formatDigits(input: String, usePersianDigits: Boolean): String {
        if (!usePersianDigits) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            sb.append(
                when (ch) {
                    in '0'..'9' -> ('۰' + (ch - '0'))
                    else -> ch
                }
            )
        }
        return sb.toString()
    }

    fun formatPersianFull(p: PersianDate, usePersianDigits: Boolean): String {
        val monthName = persianMonths.getOrElse(p.month - 1) { "" }
        return formatDigits("${p.day} $monthName ${p.year}", usePersianDigits)
    }

    fun formatHijriFull(h: HijriDate, usePersianDigits: Boolean): String {
        val monthName = hijriMonths.getOrElse(h.month - 1) { "" }
        return formatDigits("${h.day} $monthName ${h.year}", usePersianDigits)
    }

    fun formatGregorianFull(g: CalendarDate, usePersianDigits: Boolean): String {
        val monthName = gregorianMonthsFa.getOrElse(g.month - 1) { "" }
        return formatDigits("${g.day} $monthName ${g.year}", usePersianDigits)
    }

    fun formatIsoKey(jdn: Int): String {
        val g = jdnToGregorian(jdn)
        return "%04d-%02d-%02d".format(g.year, g.month, g.day)
    }
}
