package com.example.domain

import com.example.data.db.ShiftTemplateEntity

enum class ShiftRole {
    DAY,
    EVENING,
    NIGHT,
    REST,
    DUAL
}

data class ShiftCyclePreset(
    val id: String,
    val titleFa: String,
    val sequence: List<ShiftRole>
)

data class BirthdayCountdown(
    val daysLeft: Int,
    val hoursLeft: Int,
    val minutesLeft: Int,
    val isTodayBirthday: Boolean,
    val nextBirthdayJdn: Int
)

object ShiftPresetsCatalog {
    const val DEFAULT_BIRTH_YEAR = 1361
    const val DEFAULT_BIRTH_MONTH = 9
    const val DEFAULT_BIRTH_DAY = 24
    const val DEFAULT_BIRTH_JALALI = "1361-09-24"

    /**
     * Standard rotating work shift patterns observed in Iranian shift schedules.
     */
    val presets: List<ShiftCyclePreset> = listOf(
        ShiftCyclePreset(
            id = "p_1d_3r",
            titleFa = "۱ روزکار ۳ استراحت",
            sequence = listOf(ShiftRole.DAY, ShiftRole.REST, ShiftRole.REST, ShiftRole.REST)
        ),
        ShiftCyclePreset(
            id = "p_1d_2r",
            titleFa = "۱ روزکار ۲ استراحت",
            sequence = listOf(ShiftRole.DAY, ShiftRole.REST, ShiftRole.REST)
        ),
        ShiftCyclePreset(
            id = "p_1d_1r",
            titleFa = "۱ روزکار ۱ استراحت",
            sequence = listOf(ShiftRole.DAY, ShiftRole.REST)
        ),
        ShiftCyclePreset(
            id = "p_1d_1e_1n_2r",
            titleFa = "۱ روزکار ۱ عصرکار ۱ شبکار ۲ استراحت",
            sequence = listOf(ShiftRole.DAY, ShiftRole.EVENING, ShiftRole.NIGHT, ShiftRole.REST, ShiftRole.REST)
        ),
        ShiftCyclePreset(
            id = "p_1d_1n_2r",
            titleFa = "۱ روزکار ۱ شبکار ۲ استراحت",
            sequence = listOf(ShiftRole.DAY, ShiftRole.NIGHT, ShiftRole.REST, ShiftRole.REST)
        ),
        ShiftCyclePreset(
            id = "p_1d_1n_1r",
            titleFa = "۱ روزکار ۱ شبکار ۱ استراحت",
            sequence = listOf(ShiftRole.DAY, ShiftRole.NIGHT, ShiftRole.REST)
        ),
        ShiftCyclePreset(
            id = "p_2d_2r_2n_2r",
            titleFa = "۲ روزکار ۲ استراحت ۲ شبکار ۲ استراحت",
            sequence = listOf(
                ShiftRole.DAY, ShiftRole.DAY,
                ShiftRole.REST, ShiftRole.REST,
                ShiftRole.NIGHT, ShiftRole.NIGHT,
                ShiftRole.REST, ShiftRole.REST
            )
        ),
        ShiftCyclePreset(
            id = "p_2d_2r",
            titleFa = "۲ روزکار ۲ استراحت",
            sequence = listOf(ShiftRole.DAY, ShiftRole.DAY, ShiftRole.REST, ShiftRole.REST)
        ),
        ShiftCyclePreset(
            id = "p_2d_1r_2e_1r_2n_3r",
            titleFa = "۲ روزکار ۱ استراحت ۲ عصرکار ۱ استراحت ۲ شبکار ۳ استراحت",
            sequence = listOf(
                ShiftRole.DAY, ShiftRole.DAY, ShiftRole.REST,
                ShiftRole.EVENING, ShiftRole.EVENING, ShiftRole.REST,
                ShiftRole.NIGHT, ShiftRole.NIGHT, ShiftRole.REST, ShiftRole.REST, ShiftRole.REST
            )
        ),
        ShiftCyclePreset(
            id = "p_2d_1r_2e_1r_2n_1r",
            titleFa = "۲ روزکار ۱ استراحت ۲ عصرکار ۱ استراحت ۲ شبکار ۱ استراحت",
            sequence = listOf(
                ShiftRole.DAY, ShiftRole.DAY, ShiftRole.REST,
                ShiftRole.EVENING, ShiftRole.EVENING, ShiftRole.REST,
                ShiftRole.NIGHT, ShiftRole.NIGHT, ShiftRole.REST
            )
        ),
        ShiftCyclePreset(
            id = "p_2d_1r_2n_3r",
            titleFa = "۲ روزکار ۱ استراحت ۲ شبکار ۳ استراحت",
            sequence = listOf(
                ShiftRole.DAY, ShiftRole.DAY, ShiftRole.REST,
                ShiftRole.NIGHT, ShiftRole.NIGHT,
                ShiftRole.REST, ShiftRole.REST, ShiftRole.REST
            )
        ),
        ShiftCyclePreset(
            id = "p_2d_1r",
            titleFa = "۲ روزکار ۱ استراحت",
            sequence = listOf(ShiftRole.DAY, ShiftRole.DAY, ShiftRole.REST)
        ),
        ShiftCyclePreset(
            id = "p_2d_2e_2r",
            titleFa = "۲ روزکار ۲ عصرکار ۲ استراحت",
            sequence = listOf(
                ShiftRole.DAY, ShiftRole.DAY,
                ShiftRole.EVENING, ShiftRole.EVENING,
                ShiftRole.REST, ShiftRole.REST
            )
        ),
        ShiftCyclePreset(
            id = "p_2d_2e_2n_4r",
            titleFa = "۲ روزکار ۲ عصرکار ۲ شبکار ۴ استراحت",
            sequence = listOf(
                ShiftRole.DAY, ShiftRole.DAY,
                ShiftRole.EVENING, ShiftRole.EVENING,
                ShiftRole.NIGHT, ShiftRole.NIGHT,
                ShiftRole.REST, ShiftRole.REST, ShiftRole.REST, ShiftRole.REST
            )
        ),
        ShiftCyclePreset(
            id = "p_2d_2e_2n_2r",
            titleFa = "۲ روزکار ۲ عصرکار ۲ شبکار ۲ استراحت",
            sequence = listOf(
                ShiftRole.DAY, ShiftRole.DAY,
                ShiftRole.EVENING, ShiftRole.EVENING,
                ShiftRole.NIGHT, ShiftRole.NIGHT,
                ShiftRole.REST, ShiftRole.REST
            )
        ),
        ShiftCyclePreset(
            id = "p_2d_2n_4r",
            titleFa = "۲ روزکار ۲ شبکار ۴ استراحت",
            sequence = listOf(
                ShiftRole.DAY, ShiftRole.DAY,
                ShiftRole.NIGHT, ShiftRole.NIGHT,
                ShiftRole.REST, ShiftRole.REST, ShiftRole.REST, ShiftRole.REST
            )
        ),
        ShiftCyclePreset(
            id = "p_2d_2n_2r",
            titleFa = "۲ روزکار ۲ شبکار ۲ استراحت",
            sequence = listOf(
                ShiftRole.DAY, ShiftRole.DAY,
                ShiftRole.NIGHT, ShiftRole.NIGHT,
                ShiftRole.REST, ShiftRole.REST
            )
        ),
        ShiftCyclePreset(
            id = "p_2d_2e_1r_2n_1r",
            titleFa = "۲ روزکار ۲ عصرکار ۱ استراحت ۲ شبکار ۱ استراحت",
            sequence = listOf(
                ShiftRole.DAY, ShiftRole.DAY,
                ShiftRole.EVENING, ShiftRole.EVENING, ShiftRole.REST,
                ShiftRole.NIGHT, ShiftRole.NIGHT, ShiftRole.REST
            )
        ),
        ShiftCyclePreset(
            id = "p_3d_3r_3n_3r",
            titleFa = "۳ روزکار ۳ استراحت ۳ شبکار ۳ استراحت",
            sequence = listOf(
                ShiftRole.DAY, ShiftRole.DAY, ShiftRole.DAY,
                ShiftRole.REST, ShiftRole.REST, ShiftRole.REST,
                ShiftRole.NIGHT, ShiftRole.NIGHT, ShiftRole.NIGHT,
                ShiftRole.REST, ShiftRole.REST, ShiftRole.REST
            )
        ),
        ShiftCyclePreset(
            id = "p_24_48",
            titleFa = "۲۴ ساعت کار ۴۸ ساعت استراحت",
            sequence = listOf(ShiftRole.DUAL, ShiftRole.REST, ShiftRole.REST)
        )
    )

    fun resolveTemplateIds(
        preset: ShiftCyclePreset,
        templates: List<ShiftTemplateEntity>
    ): List<Long>? {
        val day = templates.find { it.iconKey == "sun" } ?: templates.firstOrNull { it.durationMinutes > 0 }
        val evening = templates.find { it.iconKey == "twilight" } ?: day
        val night = templates.find { it.iconKey == "moon" } ?: day
        val rest = templates.find { it.iconKey == "rest" } ?: templates.firstOrNull { it.durationMinutes == 0 }
        val dual = templates.find { it.iconKey == "work" } ?: day

        val resolved = preset.sequence.mapNotNull { role ->
            when (role) {
                ShiftRole.DAY -> day?.id
                ShiftRole.EVENING -> evening?.id
                ShiftRole.NIGHT -> night?.id
                ShiftRole.REST -> rest?.id
                ShiftRole.DUAL -> dual?.id
            }
        }
        return if (resolved.size == preset.sequence.size && resolved.isNotEmpty()) resolved else null
    }

    /**
     * Computes exact Jalali birthday countdown (clamping Esfand 30 on non-leap years).
     */
    fun computeBirthdayCountdown(
        birthJalali: String,
        todayJdn: Int,
        nowSecondsOfDay: Int
    ): BirthdayCountdown? {
        val parts = birthJalali.trim().split("-")
        if (parts.size != 3) return null
        val bMonth = parts[1].toIntOrNull()?.takeIf { it in 1..12 } ?: return null
        val bDayRaw = parts[2].toIntOrNull()?.takeIf { it in 1..31 } ?: return null

        val todayP = PersianCalendarEngine.jdnToPersian(todayJdn)
        val maxThisYear = PersianCalendarEngine.persianDaysInMonth(todayP.year, bMonth)
        val thisYearJdn = PersianCalendarEngine.persianToJdn(todayP.year, bMonth, bDayRaw.coerceAtMost(maxThisYear))

        if (thisYearJdn == todayJdn) {
            return BirthdayCountdown(
                daysLeft = 0,
                hoursLeft = 0,
                minutesLeft = 0,
                isTodayBirthday = true,
                nextBirthdayJdn = thisYearJdn
            )
        }

        val targetJdn = if (thisYearJdn > todayJdn) {
            thisYearJdn
        } else {
            val nextYear = todayP.year + 1
            val maxNext = PersianCalendarEngine.persianDaysInMonth(nextYear, bMonth)
            PersianCalendarEngine.persianToJdn(nextYear, bMonth, bDayRaw.coerceAtMost(maxNext))
        }

        val totalSecondsRemaining = ((targetJdn - todayJdn).toLong() * 86400L) - nowSecondsOfDay.coerceIn(0, 86399)
        val safeSecs = totalSecondsRemaining.coerceAtLeast(0L)
        val days = (safeSecs / 86400L).toInt()
        val remAfterDays = safeSecs % 86400L
        val hours = (remAfterDays / 3600L).toInt()
        val minutes = ((remAfterDays % 3600L) / 60L).toInt()
        return BirthdayCountdown(
            daysLeft = days,
            hoursLeft = hours,
            minutesLeft = minutes,
            isTodayBirthday = false,
            nextBirthdayJdn = targetJdn
        )
    }
}
