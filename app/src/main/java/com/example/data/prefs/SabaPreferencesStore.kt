package com.example.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AsrMethod
import com.example.domain.CalculationMethod
import com.example.domain.PrayerAdjustments
import com.example.ui.theme.PersianFontCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sabaDataStore by preferencesDataStore(name = "saba_preferences")

enum class AppThemeMode(val titleFa: String) {
    SYSTEM("هماهنگ با گوشی"),
    LIGHT("روشن"),
    DARK("تاریک")
}

enum class AzanSoundMode(val titleFa: String) {
    SOFT_CHIME("زنگ ملایم"),
    VIBRATE("فقط لرزش"),
    SILENT("بی‌صدا")
}

enum class UserGender(val titleFa: String) {
    UNSPECIFIED("ترجیح می‌دهم نگویم"),
    MALE("مرد"),
    FEMALE("زن")
}

data class SabaPreferences(
    val cityId: String = "tehran",
    val hasCompletedOnboarding: Boolean = false,
    val recentCityIds: List<String> = emptyList(),
    val profileDisplayName: String = "",
    val profileBirthJalali: String = "", // Format: yyyy-MM-dd (Persian year/month/day)
    val profileGender: UserGender = UserGender.UNSPECIFIED,
    val birthdayReminderEnabled: Boolean = false,
    // Daily human-centered message preferences & non-repeating cycle state
    val dailyMessageEnabled: Boolean = true,
    val dailyMessageDisplayHour: Int = 8,
    val dailyMessageDisplayMinute: Int = 0,
    val lastDailyMessageId: String = "",
    val lastDailyMessageJdn: Int = 0,
    val shownDailyMessageIds: Set<String> = emptySet(),
    val dailyMessageCycleSeed: Int = 1,
    // Clock suite preferences (20 distinct themes)
    val clockThemeId: String = "minimal_analog",
    val clockUse24Hour: Boolean = true,
    val clockShowSeconds: Boolean = true,
    val clockShowDate: Boolean = true,
    val clockShowHijri: Boolean = true,
    val clockShowNextPrayer: Boolean = true,
    val clockUseCityTimeZone: Boolean = true,
    // Typography preferences (10 verified Persian fonts + scaling layered on Android fontScale)
    val bodyFontId: String = PersianFontCatalog.DEFAULT_BODY_FONT_ID,
    val titleFontId: String = PersianFontCatalog.DEFAULT_TITLE_FONT_ID,
    val fontScaleFactor: Float = 1.0f,
    // Prayer times & calendar preferences
    val calculationMethod: CalculationMethod = CalculationMethod.TEHRAN,
    val asrMethod: AsrMethod = AsrMethod.SHAFI,
    val adjustFajrMin: Int = 0,
    val adjustDhuhrMin: Int = 0,
    val adjustMaghribMin: Int = 0,
    val hijriOffset: Int = 0,
    val usePersianDigits: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    // Notification & privacy preferences
    val persistentNotifEnabled: Boolean = false,
    val showOnLockScreen: Boolean = true,
    val notifThemeId: String = com.example.domain.NotificationThemesCatalog.DEFAULT_THEME_ID,
    val notifShowJalali: Boolean = true,
    val notifShowHijri: Boolean = true,
    val notifShowGregorian: Boolean = false,
    val notifShowShift: Boolean = true,
    val notifShowNextPrayer: Boolean = true,
    val notifShowOccasion: Boolean = true,
    val notifShowShiftNotesPublic: Boolean = false, // Privacy default: never expose personal notes on lock screen
    // Shift calendar toggle
    val showShiftsInCalendar: Boolean = true,
    // Prayer & shift alarms
    val azanFajrEnabled: Boolean = true,
    val azanDhuhrEnabled: Boolean = true,
    val azanAsrEnabled: Boolean = false,
    val azanMaghribEnabled: Boolean = true,
    val azanIshaEnabled: Boolean = false,
    val preAzanEnabled: Boolean = true,
    val preAzanMinutes: Int = 15,
    val azanSoundMode: AzanSoundMode = AzanSoundMode.SOFT_CHIME,
    val azanCustomRingtoneUri: String = "",
    val azanFullScreenAlarm: Boolean = true,
    val shiftReminderEnabled: Boolean = true,
    val shiftReminderMinutes: Int = 30,
    // Backup metadata
    val lastBackupAtMillis: Long = 0L
) {
    val hasPersonalProfile: Boolean
        get() = profileDisplayName.isNotBlank() ||
            profileBirthJalali.isNotBlank() ||
            profileGender != UserGender.UNSPECIFIED

    val prayerAdjustments: PrayerAdjustments
        get() = PrayerAdjustments(
            fajr = adjustFajrMin,
            dhuhr = adjustDhuhrMin,
            maghrib = adjustMaghribMin
        ).clamped()
}

class SabaPreferencesStore(private val context: Context) {
    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val RECENT_CITY_IDS = stringPreferencesKey("recent_city_ids")
        val PROFILE_NAME = stringPreferencesKey("profile_display_name")
        val PROFILE_BIRTH_JALALI = stringPreferencesKey("profile_birth_jalali")
        val PROFILE_GENDER = stringPreferencesKey("profile_gender")
        val BIRTHDAY_REMINDER = booleanPreferencesKey("birthday_reminder_opt_in")
        // Daily message
        val DAILY_MSG_ENABLED = booleanPreferencesKey("daily_msg_enabled")
        val DAILY_MSG_HOUR = intPreferencesKey("daily_msg_hour")
        val DAILY_MSG_MINUTE = intPreferencesKey("daily_msg_minute")
        val LAST_DAILY_MSG_ID = stringPreferencesKey("last_daily_msg_id")
        val LAST_DAILY_MSG_JDN = intPreferencesKey("last_daily_msg_jdn")
        val SHOWN_DAILY_MSG_IDS = stringPreferencesKey("shown_daily_msg_ids")
        val DAILY_MSG_CYCLE_SEED = intPreferencesKey("daily_msg_cycle_seed")
        // Clock
        val CLOCK_THEME_ID = stringPreferencesKey("clock_theme_id")
        val CLOCK_24H = booleanPreferencesKey("clock_24h")
        val CLOCK_SECONDS = booleanPreferencesKey("clock_seconds")
        val CLOCK_DATE = booleanPreferencesKey("clock_date")
        val CLOCK_HIJRI = booleanPreferencesKey("clock_hijri")
        val CLOCK_NEXT_PRAYER = booleanPreferencesKey("clock_next_prayer")
        val CLOCK_CITY_TZ = booleanPreferencesKey("clock_city_tz")
        // Fonts
        val BODY_FONT_ID = stringPreferencesKey("body_font_id")
        val TITLE_FONT_ID = stringPreferencesKey("title_font_id")
        val FONT_SCALE = floatPreferencesKey("font_scale_factor")
        // Prayer & calendar
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val ADJUST_FAJR_MIN = intPreferencesKey("adjust_fajr_min")
        val ADJUST_DHUHR_MIN = intPreferencesKey("adjust_dhuhr_min")
        val ADJUST_MAGHRIB_MIN = intPreferencesKey("adjust_maghrib_min")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val PERSIAN_DIGITS = booleanPreferencesKey("persian_digits")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        // Notifications & privacy
        val PERSISTENT_NOTIF = booleanPreferencesKey("persistent_notif")
        val LOCK_SCREEN = booleanPreferencesKey("lock_screen")
        val NOTIF_THEME_ID = stringPreferencesKey("notif_theme_id")
        val NOTIF_JALALI = booleanPreferencesKey("notif_jalali")
        val NOTIF_HIJRI = booleanPreferencesKey("notif_hijri")
        val NOTIF_GREGORIAN = booleanPreferencesKey("notif_gregorian")
        val NOTIF_SHIFT = booleanPreferencesKey("notif_shift")
        val NOTIF_PRAYER = booleanPreferencesKey("notif_prayer")
        val NOTIF_OCCASION = booleanPreferencesKey("notif_occasion")
        val NOTIF_SHIFT_NOTES_PUBLIC = booleanPreferencesKey("notif_shift_notes_public")
        val SHOW_SHIFTS_IN_CALENDAR = booleanPreferencesKey("show_shifts_in_calendar")
        // Azan & shift alarms
        val AZAN_FAJR = booleanPreferencesKey("azan_fajr")
        val AZAN_DHUHR = booleanPreferencesKey("azan_dhuhr")
        val AZAN_ASR = booleanPreferencesKey("azan_asr")
        val AZAN_MAGHRIB = booleanPreferencesKey("azan_maghrib")
        val AZAN_ISHA = booleanPreferencesKey("azan_isha")
        val PRE_AZAN_ENABLED = booleanPreferencesKey("pre_azan_enabled")
        val PRE_AZAN_MINUTES = intPreferencesKey("pre_azan_minutes")
        val AZAN_SOUND_MODE = stringPreferencesKey("azan_sound_mode")
        val AZAN_CUSTOM_RINGTONE_URI = stringPreferencesKey("azan_custom_ringtone_uri")
        val AZAN_FULL_SCREEN = booleanPreferencesKey("azan_full_screen")
        val SHIFT_REMINDER_ENABLED = booleanPreferencesKey("shift_reminder_enabled")
        val SHIFT_REMINDER_MINUTES = intPreferencesKey("shift_reminder_minutes")
        val LAST_BACKUP_AT = longPreferencesKey("last_backup_at")
    }

    private fun decode(p: androidx.datastore.preferences.core.Preferences): SabaPreferences {
        val method = runCatching {
            CalculationMethod.valueOf(p[Keys.CALC_METHOD] ?: CalculationMethod.TEHRAN.name)
        }.getOrDefault(CalculationMethod.TEHRAN)
        val asrMethod = runCatching {
            AsrMethod.valueOf(p[Keys.ASR_METHOD] ?: AsrMethod.SHAFI.name)
        }.getOrDefault(AsrMethod.SHAFI)
        val theme = runCatching {
            AppThemeMode.valueOf(p[Keys.THEME_MODE] ?: AppThemeMode.SYSTEM.name)
        }.getOrDefault(AppThemeMode.SYSTEM)
        val sound = runCatching {
            AzanSoundMode.valueOf(p[Keys.AZAN_SOUND_MODE] ?: AzanSoundMode.SOFT_CHIME.name)
        }.getOrDefault(AzanSoundMode.SOFT_CHIME)
        val gender = runCatching {
            UserGender.valueOf(p[Keys.PROFILE_GENDER] ?: UserGender.UNSPECIFIED.name)
        }.getOrDefault(UserGender.UNSPECIFIED)
        val recents = (p[Keys.RECENT_CITY_IDS] ?: "")
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(6)
        val shownMsgIds = (p[Keys.SHOWN_DAILY_MSG_IDS] ?: "")
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

        return SabaPreferences(
            cityId = p[Keys.CITY_ID] ?: "tehran",
            hasCompletedOnboarding = p[Keys.ONBOARDING_DONE] ?: false,
            recentCityIds = recents,
            profileDisplayName = p[Keys.PROFILE_NAME] ?: "",
            profileBirthJalali = p[Keys.PROFILE_BIRTH_JALALI] ?: "",
            profileGender = gender,
            birthdayReminderEnabled = p[Keys.BIRTHDAY_REMINDER] ?: false,
            dailyMessageEnabled = p[Keys.DAILY_MSG_ENABLED] ?: true,
            dailyMessageDisplayHour = (p[Keys.DAILY_MSG_HOUR] ?: 8).coerceIn(0, 23),
            dailyMessageDisplayMinute = (p[Keys.DAILY_MSG_MINUTE] ?: 0).coerceIn(0, 59),
            lastDailyMessageId = p[Keys.LAST_DAILY_MSG_ID] ?: "",
            lastDailyMessageJdn = p[Keys.LAST_DAILY_MSG_JDN] ?: 0,
            shownDailyMessageIds = shownMsgIds,
            dailyMessageCycleSeed = p[Keys.DAILY_MSG_CYCLE_SEED] ?: 1,
            clockThemeId = p[Keys.CLOCK_THEME_ID] ?: "minimal_analog",
            clockUse24Hour = p[Keys.CLOCK_24H] ?: true,
            clockShowSeconds = p[Keys.CLOCK_SECONDS] ?: true,
            clockShowDate = p[Keys.CLOCK_DATE] ?: true,
            clockShowHijri = p[Keys.CLOCK_HIJRI] ?: true,
            clockShowNextPrayer = p[Keys.CLOCK_NEXT_PRAYER] ?: true,
            clockUseCityTimeZone = p[Keys.CLOCK_CITY_TZ] ?: true,
            bodyFontId = p[Keys.BODY_FONT_ID] ?: PersianFontCatalog.DEFAULT_BODY_FONT_ID,
            titleFontId = p[Keys.TITLE_FONT_ID] ?: PersianFontCatalog.DEFAULT_TITLE_FONT_ID,
            fontScaleFactor = (p[Keys.FONT_SCALE] ?: 1.0f).coerceIn(PersianFontCatalog.MIN_SCALE, PersianFontCatalog.MAX_SCALE),
            calculationMethod = method,
            asrMethod = asrMethod,
            adjustFajrMin = (p[Keys.ADJUST_FAJR_MIN] ?: 0).coerceIn(-60, 60),
            adjustDhuhrMin = (p[Keys.ADJUST_DHUHR_MIN] ?: 0).coerceIn(-60, 60),
            adjustMaghribMin = (p[Keys.ADJUST_MAGHRIB_MIN] ?: 0).coerceIn(-60, 60),
            hijriOffset = (p[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
            usePersianDigits = p[Keys.PERSIAN_DIGITS] ?: true,
            themeMode = theme,
            persistentNotifEnabled = p[Keys.PERSISTENT_NOTIF] ?: false,
            showOnLockScreen = p[Keys.LOCK_SCREEN] ?: true,
            notifThemeId = p[Keys.NOTIF_THEME_ID] ?: com.example.domain.NotificationThemesCatalog.DEFAULT_THEME_ID,
            notifShowJalali = p[Keys.NOTIF_JALALI] ?: true,
            notifShowHijri = p[Keys.NOTIF_HIJRI] ?: true,
            notifShowGregorian = p[Keys.NOTIF_GREGORIAN] ?: false,
            notifShowShift = p[Keys.NOTIF_SHIFT] ?: true,
            notifShowNextPrayer = p[Keys.NOTIF_PRAYER] ?: true,
            notifShowOccasion = p[Keys.NOTIF_OCCASION] ?: true,
            notifShowShiftNotesPublic = p[Keys.NOTIF_SHIFT_NOTES_PUBLIC] ?: false,
            showShiftsInCalendar = p[Keys.SHOW_SHIFTS_IN_CALENDAR] ?: true,
            azanFajrEnabled = p[Keys.AZAN_FAJR] ?: true,
            azanDhuhrEnabled = p[Keys.AZAN_DHUHR] ?: true,
            azanAsrEnabled = p[Keys.AZAN_ASR] ?: false,
            azanMaghribEnabled = p[Keys.AZAN_MAGHRIB] ?: true,
            azanIshaEnabled = p[Keys.AZAN_ISHA] ?: false,
            preAzanEnabled = p[Keys.PRE_AZAN_ENABLED] ?: true,
            preAzanMinutes = (p[Keys.PRE_AZAN_MINUTES] ?: 15).coerceIn(5, 60),
            azanSoundMode = sound,
            azanCustomRingtoneUri = p[Keys.AZAN_CUSTOM_RINGTONE_URI] ?: "",
            azanFullScreenAlarm = p[Keys.AZAN_FULL_SCREEN] ?: true,
            shiftReminderEnabled = p[Keys.SHIFT_REMINDER_ENABLED] ?: true,
            shiftReminderMinutes = (p[Keys.SHIFT_REMINDER_MINUTES] ?: 30).coerceIn(5, 120),
            lastBackupAtMillis = p[Keys.LAST_BACKUP_AT] ?: 0L
        )
    }

    val preferencesFlow: Flow<SabaPreferences> = context.sabaDataStore.data.map(::decode)

    suspend fun getSnapshot(): SabaPreferences = preferencesFlow.first()

    suspend fun update(transform: (SabaPreferences) -> SabaPreferences) {
        context.sabaDataStore.edit { p ->
            val next = transform(decode(p))
            p[Keys.CITY_ID] = next.cityId
            p[Keys.ONBOARDING_DONE] = next.hasCompletedOnboarding
            p[Keys.RECENT_CITY_IDS] = next.recentCityIds.distinct().take(6).joinToString(",")
            p[Keys.PROFILE_NAME] = next.profileDisplayName.trim()
            p[Keys.PROFILE_BIRTH_JALALI] = next.profileBirthJalali.trim()
            p[Keys.PROFILE_GENDER] = next.profileGender.name
            p[Keys.BIRTHDAY_REMINDER] = next.birthdayReminderEnabled
            p[Keys.DAILY_MSG_ENABLED] = next.dailyMessageEnabled
            p[Keys.DAILY_MSG_HOUR] = next.dailyMessageDisplayHour.coerceIn(0, 23)
            p[Keys.DAILY_MSG_MINUTE] = next.dailyMessageDisplayMinute.coerceIn(0, 59)
            p[Keys.LAST_DAILY_MSG_ID] = next.lastDailyMessageId
            p[Keys.LAST_DAILY_MSG_JDN] = next.lastDailyMessageJdn
            p[Keys.SHOWN_DAILY_MSG_IDS] = next.shownDailyMessageIds.joinToString(",")
            p[Keys.DAILY_MSG_CYCLE_SEED] = next.dailyMessageCycleSeed
            p[Keys.CLOCK_THEME_ID] = next.clockThemeId
            p[Keys.CLOCK_24H] = next.clockUse24Hour
            p[Keys.CLOCK_SECONDS] = next.clockShowSeconds
            p[Keys.CLOCK_DATE] = next.clockShowDate
            p[Keys.CLOCK_HIJRI] = next.clockShowHijri
            p[Keys.CLOCK_NEXT_PRAYER] = next.clockShowNextPrayer
            p[Keys.CLOCK_CITY_TZ] = next.clockUseCityTimeZone
            p[Keys.BODY_FONT_ID] = next.bodyFontId
            p[Keys.TITLE_FONT_ID] = next.titleFontId
            p[Keys.FONT_SCALE] = next.fontScaleFactor.coerceIn(PersianFontCatalog.MIN_SCALE, PersianFontCatalog.MAX_SCALE)
            p[Keys.CALC_METHOD] = next.calculationMethod.name
            p[Keys.ASR_METHOD] = next.asrMethod.name
            p[Keys.ADJUST_FAJR_MIN] = next.adjustFajrMin.coerceIn(-60, 60)
            p[Keys.ADJUST_DHUHR_MIN] = next.adjustDhuhrMin.coerceIn(-60, 60)
            p[Keys.ADJUST_MAGHRIB_MIN] = next.adjustMaghribMin.coerceIn(-60, 60)
            p[Keys.HIJRI_OFFSET] = next.hijriOffset.coerceIn(-2, 2)
            p[Keys.PERSIAN_DIGITS] = next.usePersianDigits
            p[Keys.THEME_MODE] = next.themeMode.name
            p[Keys.PERSISTENT_NOTIF] = next.persistentNotifEnabled
            p[Keys.LOCK_SCREEN] = next.showOnLockScreen
            p[Keys.NOTIF_THEME_ID] = next.notifThemeId
            p[Keys.NOTIF_JALALI] = next.notifShowJalali
            p[Keys.NOTIF_HIJRI] = next.notifShowHijri
            p[Keys.NOTIF_GREGORIAN] = next.notifShowGregorian
            p[Keys.NOTIF_SHIFT] = next.notifShowShift
            p[Keys.NOTIF_PRAYER] = next.notifShowNextPrayer
            p[Keys.NOTIF_OCCASION] = next.notifShowOccasion
            p[Keys.NOTIF_SHIFT_NOTES_PUBLIC] = next.notifShowShiftNotesPublic
            p[Keys.SHOW_SHIFTS_IN_CALENDAR] = next.showShiftsInCalendar
            p[Keys.AZAN_FAJR] = next.azanFajrEnabled
            p[Keys.AZAN_DHUHR] = next.azanDhuhrEnabled
            p[Keys.AZAN_ASR] = next.azanAsrEnabled
            p[Keys.AZAN_MAGHRIB] = next.azanMaghribEnabled
            p[Keys.AZAN_ISHA] = next.azanIshaEnabled
            p[Keys.PRE_AZAN_ENABLED] = next.preAzanEnabled
            p[Keys.PRE_AZAN_MINUTES] = next.preAzanMinutes.coerceIn(5, 60)
            p[Keys.AZAN_SOUND_MODE] = next.azanSoundMode.name
            p[Keys.AZAN_CUSTOM_RINGTONE_URI] = next.azanCustomRingtoneUri
            p[Keys.AZAN_FULL_SCREEN] = next.azanFullScreenAlarm
            p[Keys.SHIFT_REMINDER_ENABLED] = next.shiftReminderEnabled
            p[Keys.SHIFT_REMINDER_MINUTES] = next.shiftReminderMinutes.coerceIn(5, 120)
            p[Keys.LAST_BACKUP_AT] = next.lastBackupAtMillis
        }
    }
}
