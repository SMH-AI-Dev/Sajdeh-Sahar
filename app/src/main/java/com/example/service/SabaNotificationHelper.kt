package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.db.ShiftAssignmentEntity
import com.example.data.db.ShiftTemplateEntity
import com.example.data.prefs.AzanSoundMode
import com.example.data.prefs.SabaPreferences
import com.example.domain.CitiesCatalog
import com.example.domain.DailyPrayerTimes
import com.example.domain.FullDateInfo
import com.example.domain.NextPrayerStatus
import com.example.domain.NotificationBarTheme
import com.example.domain.NotificationThemesCatalog
import com.example.domain.PersianCalendarEngine
import com.example.domain.PersianOccasions
import com.example.domain.PrayerTimesEngine
import java.util.TimeZone

object SabaNotificationHelper {
    const val CHANNEL_PERSISTENT = "saba_persistent_status"
    const val CHANNEL_AZAN = "saba_azan_alerts"
    const val CHANNEL_AZAN_CHIME = "saba_azan_chime_v1"
    const val CHANNEL_AZAN_SILENT = "saba_azan_silent_v1"
    const val CHANNEL_SHIFT_ALERT = "saba_shift_alert_v1"
    const val CHANNEL_PERSONAL_ALARM_CHIME = "saba_personal_alarm_chime_v1"
    const val CHANNEL_PERSONAL_ALARM_DEFAULT = "saba_personal_alarm_default_v1"
    const val CHANNEL_PERSONAL_ALARM_SILENT = "saba_personal_alarm_silent_v1"
    const val CHANNEL_EVENT_REMINDER = "saba_event_reminder_v1"

    const val NOTIFICATION_ID_PERSISTENT = 1001
    const val NOTIFICATION_ID_AZAN_BASE = 2000
    const val NOTIFICATION_ID_PRE_AZAN_BASE = 2500
    const val NOTIFICATION_ID_SHIFT_REMINDER = 3001
    const val NOTIFICATION_ID_PERSONAL_ALARM_BASE = 4000
    const val NOTIFICATION_ID_EVENT_BASE = 5000

    const val ACTION_REFRESH_STATUS = "com.aistudio.sabavaqt.ACTION_REFRESH_STATUS"
    const val ACTION_AZAN_ALARM = "com.aistudio.sabavaqt.ACTION_AZAN_ALARM"
    const val ACTION_PRE_AZAN_ALARM = "com.aistudio.sabavaqt.ACTION_PRE_AZAN_ALARM"
    const val ACTION_SHIFT_ALARM = "com.aistudio.sabavaqt.ACTION_SHIFT_ALARM"
    const val ACTION_PERSONAL_ALARM = "com.aistudio.sabavaqt.ACTION_PERSONAL_ALARM"
    const val ACTION_PERSONAL_ALARM_SNOOZE = "com.aistudio.sabavaqt.ACTION_PERSONAL_ALARM_SNOOZE"
    const val ACTION_PERSONAL_ALARM_DISMISS = "com.aistudio.sabavaqt.ACTION_PERSONAL_ALARM_DISMISS"
    const val ACTION_EVENT_ALARM = "com.aistudio.sabavaqt.ACTION_EVENT_ALARM"

    const val EXTRA_PRAYER_LABEL = "extra_prayer_label"
    const val EXTRA_CITY_NAME = "extra_city_name"
    const val EXTRA_MINUTES_LEFT = "extra_minutes_left"
    const val EXTRA_SHIFT_NAME = "extra_shift_name"
    const val EXTRA_SHIFT_TIME = "extra_shift_time"
    const val EXTRA_ALARM_ID = "extra_alarm_id"
    const val EXTRA_ALARM_TITLE = "extra_alarm_title"
    const val EXTRA_ALARM_SOUND_KEY = "extra_alarm_sound_key"
    const val EXTRA_ALARM_VIBRATE = "extra_alarm_vibrate"
    const val EXTRA_ALARM_SNOOZE_MIN = "extra_alarm_snooze_min"
    const val EXTRA_ALARM_GRADUAL_VOLUME = "extra_alarm_gradual_volume"
    const val EXTRA_EVENT_ID = "extra_event_id"
    const val EXTRA_EVENT_TITLE = "extra_event_title"
    const val EXTRA_EVENT_TIME = "extra_event_time"
    const val EXTRA_EVENT_NOTE = "extra_event_note"
    const val EXTRA_EVENT_CATEGORY = "extra_event_category"

    private fun chimeUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.sajdeh_soft_chime}")

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            val audioAttr = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val persistent = NotificationChannel(
                CHANNEL_PERSISTENT,
                context.getString(R.string.notification_channel_persistent_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notification_channel_persistent_desc)
                setShowBadge(false)
                enableLights(false)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            val azanVibrate = NotificationChannel(
                CHANNEL_AZAN,
                "هشدار اذان (لرزش)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_azan_desc)
                enableVibration(true)
                setSound(null, null)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            val azanChime = NotificationChannel(
                CHANNEL_AZAN_CHIME,
                "هشدار اذان و پیش از اذان (زنگ ملایم)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "پخش زنگ آرام هنگام اذان و یادآور پیش از اذان"
                enableVibration(true)
                setSound(chimeUri(context), audioAttr)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            val azanSilent = NotificationChannel(
                CHANNEL_AZAN_SILENT,
                "هشدار اذان (بی‌صدا)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "نمایش بی‌صدای اعلان اوقات شرعی"
                enableVibration(false)
                setSound(null, null)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            val shiftAlert = NotificationChannel(
                CHANNEL_SHIFT_ALERT,
                "یادآور شروع شیفت کاری",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "اعلان پیش از آغاز شیفت کاری روزانه"
                enableVibration(true)
                setSound(chimeUri(context), audioAttr)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }

            val alarmAttr = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val personalAlarmChime = NotificationChannel(
                CHANNEL_PERSONAL_ALARM_CHIME,
                "زنگ‌های شخصی (زنگ ملایم)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "زنگ‌های بیداری و یادآورهای شخصی با صدای ملایم"
                enableVibration(true)
                setSound(chimeUri(context), alarmAttr)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }

            val defaultAlarmUri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
                ?: chimeUri(context)
            val personalAlarmDefault = NotificationChannel(
                CHANNEL_PERSONAL_ALARM_DEFAULT,
                "زنگ‌های شخصی (پیش‌فرض گوشی)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "زنگ‌های بیداری با صدای پیش‌فرض دستگاه"
                enableVibration(true)
                setSound(defaultAlarmUri, alarmAttr)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }

            val personalAlarmSilent = NotificationChannel(
                CHANNEL_PERSONAL_ALARM_SILENT,
                "زنگ‌های شخصی (فقط لرزش)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "هشدار زنگ شخصی بدون صدا با لرزش"
                enableVibration(true)
                setSound(null, null)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }

            val eventReminderChannel = NotificationChannel(
                CHANNEL_EVENT_REMINDER,
                "یادآور رویدادهای تقویم",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "اعلان یادآورهای شخصی و سالگردهای ثبت‌شده در تقویم"
                enableVibration(true)
                setSound(chimeUri(context), audioAttr)
                lockscreenVisibility = Notification.VISIBILITY_PRIVATE
            }

            nm.createNotificationChannel(persistent)
            nm.createNotificationChannel(azanVibrate)
            nm.createNotificationChannel(azanChime)
            nm.createNotificationChannel(azanSilent)
            nm.createNotificationChannel(shiftAlert)
            nm.createNotificationChannel(personalAlarmChime)
            nm.createNotificationChannel(personalAlarmDefault)
            nm.createNotificationChannel(personalAlarmSilent)
            nm.createNotificationChannel(eventReminderChannel)
        }
    }

    private fun channelForSoundMode(mode: AzanSoundMode): String = when (mode) {
        AzanSoundMode.SOFT_CHIME -> CHANNEL_AZAN_CHIME
        AzanSoundMode.VIBRATE -> CHANNEL_AZAN
        AzanSoundMode.SILENT -> CHANNEL_AZAN_SILENT
    }

    fun buildPersistentNotification(
        context: Context,
        prefs: SabaPreferences,
        todayShift: Pair<ShiftAssignmentEntity, ShiftTemplateEntity>?
    ): Notification {
        ensureChannels(context)
        CitiesCatalog.init(context)
        val city = CitiesCatalog.byId(prefs.cityId)
        val cityTz = TimeZone.getTimeZone(city.timeZoneId)
        val todayJdn = PersianCalendarEngine.todayJdn(cityTz)
        val info = PersianCalendarEngine.getFullDate(todayJdn, prefs.hijriOffset)
        val prayerTimes = PrayerTimesEngine.calculateForZone(
            date = info.gregorian,
            latitude = city.latitude,
            longitude = city.longitude,
            timeZoneId = city.timeZoneId,
            method = prefs.calculationMethod,
            asrMethod = prefs.asrMethod,
            adjustments = prefs.prayerAdjustments
        )
        val nowSec = PrayerTimesEngine.currentLocalSeconds(city.timeZoneId)
        val nextPrayer = PrayerTimesEngine.getNextPrayer(prayerTimes, nowSec)
        val occasions = PersianOccasions.getOccasions(info)

        val weekday = PersianCalendarEngine.persianWeekDays.getOrElse(info.dayOfWeekIndex) { "" }
        val jalaliText = "$weekday ${PersianCalendarEngine.formatPersianFull(info.persian, prefs.usePersianDigits)}"
        val hijriText = PersianCalendarEngine.formatHijriFull(info.hijri, prefs.usePersianDigits)
        val gregorianText = PersianCalendarEngine.formatGregorianFull(info.gregorian, prefs.usePersianDigits)
        val theme = NotificationThemesCatalog.byId(prefs.notifThemeId)

        val shiftBadge = if (todayShift != null) {
            val tmpl = todayShift.second
            if (tmpl.durationMinutes > 0) {
                val timeSpan = PersianCalendarEngine.formatDigits(
                    "${tmpl.startTime} تا ${tmpl.endTime}",
                    prefs.usePersianDigits
                )
                "${tmpl.name} ($timeSpan)"
            } else {
                tmpl.name
            }
        } else {
            "ثبت‌نشده"
        }

        val includePublicNote = prefs.notifShowShiftNotesPublic || !prefs.showOnLockScreen
        val noteSuffix = if (includePublicNote) {
            todayShift?.first?.note?.takeIf { it.isNotBlank() }?.let { " — $it" } ?: ""
        } else ""

        val titleParts = mutableListOf<String>()
        if (prefs.notifShowJalali) titleParts.add(jalaliText)
        if (prefs.notifShowShift && todayShift != null) titleParts.add(todayShift.second.name)
        val title = if (titleParts.isNotEmpty()) titleParts.joinToString(" • ") else context.getString(R.string.app_name)

        val compactParts = mutableListOf<String>()
        if (prefs.notifShowShift) {
            compactParts.add("شیفت: $shiftBadge$noteSuffix")
        }
        if (prefs.notifShowHijri) compactParts.add(hijriText)
        if (prefs.notifShowGregorian) compactParts.add(gregorianText)
        if (prefs.notifShowNextPrayer) {
            val timeStr = PrayerTimesEngine.formatMinutes(nextPrayer.targetMinutes, prefs.usePersianDigits)
            compactParts.add("${nextPrayer.key.labelFa}: $timeStr")
        }
        val compactText = if (compactParts.isNotEmpty()) compactParts.joinToString("  |  ") else city.nameFa

        val openPending = openAppPendingIntent(context, 0)
        val refreshIntent = Intent(context, SabaSystemReceiver::class.java).apply {
            action = ACTION_REFRESH_STATUS
        }
        val refreshPending = PendingIntent.getBroadcast(
            context,
            1,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val compactRv = buildPersistentCompactRemoteViews(
            context = context,
            prefs = prefs,
            theme = theme,
            info = info,
            jalaliText = jalaliText,
            hijriText = hijriText,
            gregorianText = gregorianText,
            todayShift = todayShift,
            nextPrayer = nextPrayer,
            cityName = city.nameFa
        )

        val expandedRv = buildPersistentExpandedRemoteViews(
            context = context,
            prefs = prefs,
            theme = theme,
            info = info,
            jalaliText = jalaliText,
            hijriText = hijriText,
            gregorianText = gregorianText,
            todayShift = todayShift,
            noteSuffix = noteSuffix,
            prayerTimes = prayerTimes,
            nextPrayer = nextPrayer,
            cityName = city.nameFa,
            occasionTitle = occasions.firstOrNull()?.title,
            refreshPending = refreshPending
        )

        val visibility = if (prefs.showOnLockScreen) {
            NotificationCompat.VISIBILITY_PUBLIC
        } else {
            NotificationCompat.VISIBILITY_PRIVATE
        }

        return NotificationCompat.Builder(context, CHANNEL_PERSISTENT)
            .setSmallIcon(R.drawable.ic_stat_saba)
            .setContentTitle(title)
            .setContentText(compactText)
            .setCustomContentView(compactRv)
            .setCustomBigContentView(expandedRv)
            .setContentIntent(openPending)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(visibility)
            .setColor(theme.bannerBgHex.toInt())
            .build()
    }

    fun buildPersistentCompactRemoteViews(
        context: Context,
        prefs: SabaPreferences,
        theme: NotificationBarTheme,
        info: FullDateInfo,
        jalaliText: String,
        hijriText: String,
        gregorianText: String,
        todayShift: Pair<ShiftAssignmentEntity, ShiftTemplateEntity>?,
        nextPrayer: NextPrayerStatus,
        cityName: String
    ): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.notif_sajdeh_compact)
        rv.setInt(R.id.notif_compact_outer, "setBackgroundResource", theme.outerBgRes)
        rv.setInt(R.id.notif_compact_banner, "setBackgroundResource", theme.bannerBgRes)
        rv.setInt(R.id.notif_compact_day_badge, "setBackgroundResource", theme.badgeBgRes)
        rv.setInt(R.id.notif_compact_shift_pill, "setBackgroundResource", theme.shiftPillBgRes)

        val dayStr = PersianCalendarEngine.formatDigits(info.persian.day.toString(), prefs.usePersianDigits)
        rv.setTextViewText(R.id.notif_compact_day_badge, dayStr)
        rv.setTextColor(R.id.notif_compact_day_badge, theme.dayBadgeTextHex.toInt())

        val headline = if (prefs.notifShowJalali) jalaliText else "${context.getString(R.string.app_name)} • $cityName"
        rv.setTextViewText(R.id.notif_compact_jalali, headline)
        rv.setTextColor(R.id.notif_compact_jalali, theme.primaryTextHex.toInt())

        if (prefs.notifShowShift) {
            rv.setViewVisibility(R.id.notif_compact_shift_pill, View.VISIBLE)
            val shiftShort = if (todayShift != null) {
                val t = todayShift.second
                if (t.durationMinutes > 0) {
                    "${t.name} ${PersianCalendarEngine.formatDigits(t.startTime, prefs.usePersianDigits)}"
                } else t.name
            } else {
                "بدون شیفت"
            }
            rv.setTextViewText(R.id.notif_compact_shift_pill, shiftShort)
            rv.setTextColor(R.id.notif_compact_shift_pill, theme.shiftPillTextHex.toInt())
        } else {
            rv.setViewVisibility(R.id.notif_compact_shift_pill, View.GONE)
        }

        val subParts = mutableListOf<String>()
        if (prefs.notifShowGregorian) subParts.add(gregorianText)
        if (prefs.notifShowHijri) subParts.add(hijriText)
        if (prefs.notifShowNextPrayer) {
            val nextTime = PrayerTimesEngine.formatMinutes(nextPrayer.targetMinutes, prefs.usePersianDigits)
            subParts.add("${nextPrayer.key.labelFa} $nextTime")
        }
        val subText = if (subParts.isNotEmpty()) subParts.joinToString(" ، ") else cityName
        rv.setTextViewText(R.id.notif_compact_subline, subText)
        rv.setTextColor(R.id.notif_compact_subline, theme.secondaryTextHex.toInt())

        return rv
    }

    fun buildPersistentExpandedRemoteViews(
        context: Context,
        prefs: SabaPreferences,
        theme: NotificationBarTheme,
        info: FullDateInfo,
        jalaliText: String,
        hijriText: String,
        gregorianText: String,
        todayShift: Pair<ShiftAssignmentEntity, ShiftTemplateEntity>?,
        noteSuffix: String,
        prayerTimes: DailyPrayerTimes,
        nextPrayer: NextPrayerStatus,
        cityName: String,
        occasionTitle: String?,
        refreshPending: PendingIntent? = null
    ): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.notif_sajdeh_expanded)
        rv.setInt(R.id.notif_exp_outer, "setBackgroundResource", theme.outerBgRes)
        rv.setInt(R.id.notif_exp_top_banner, "setBackgroundResource", theme.bannerBgRes)
        rv.setInt(R.id.notif_exp_prayer_banner, "setBackgroundResource", theme.bannerBgRes)
        rv.setInt(R.id.notif_exp_day_badge, "setBackgroundResource", theme.badgeBgRes)
        rv.setInt(R.id.notif_exp_shift_pill, "setBackgroundResource", theme.shiftPillBgRes)

        val dayStr = PersianCalendarEngine.formatDigits(info.persian.day.toString(), prefs.usePersianDigits)
        rv.setTextViewText(R.id.notif_exp_day_badge, dayStr)
        rv.setTextColor(R.id.notif_exp_day_badge, theme.dayBadgeTextHex.toInt())

        rv.setTextViewText(R.id.notif_exp_jalali, if (prefs.notifShowJalali) jalaliText else context.getString(R.string.app_name))
        rv.setTextColor(R.id.notif_exp_jalali, theme.primaryTextHex.toInt())

        val subDateList = buildList {
            if (prefs.notifShowGregorian) add(gregorianText)
            if (prefs.notifShowHijri) add(hijriText)
            if (isEmpty()) add(gregorianText)
        }
        rv.setTextViewText(R.id.notif_exp_subdates, subDateList.joinToString(" ، "))
        rv.setTextColor(R.id.notif_exp_subdates, theme.secondaryTextHex.toInt())

        if (prefs.notifShowShift) {
            rv.setViewVisibility(R.id.notif_exp_shift_pill, View.VISIBLE)
            rv.setViewVisibility(R.id.notif_exp_shift_detail, View.VISIBLE)
            val pillLabel = todayShift?.second?.name ?: "بدون شیفت"
            rv.setTextViewText(R.id.notif_exp_shift_pill, pillLabel)
            rv.setTextColor(R.id.notif_exp_shift_pill, theme.shiftPillTextHex.toInt())

            val shiftDetail = if (todayShift != null) {
                val tmpl = todayShift.second
                val timePart = if (tmpl.durationMinutes > 0) {
                    " • ${PersianCalendarEngine.formatDigits("${tmpl.startTime} تا ${tmpl.endTime}", prefs.usePersianDigits)}"
                } else " • استراحت"
                "شیفت کاری امروز: ${tmpl.name}$timePart$noteSuffix"
            } else {
                "شیفت کاری امروز: ثبت‌نشده"
            }
            rv.setTextViewText(R.id.notif_exp_shift_detail, shiftDetail)
            rv.setTextColor(R.id.notif_exp_shift_detail, theme.accentHex.toInt())
        } else {
            rv.setViewVisibility(R.id.notif_exp_shift_pill, View.GONE)
            rv.setViewVisibility(R.id.notif_exp_shift_detail, View.GONE)
        }

        if (prefs.notifShowNextPrayer) {
            rv.setViewVisibility(R.id.notif_exp_prayer_banner, View.VISIBLE)
            val labels = listOf(
                R.id.notif_lbl_fajr, R.id.notif_lbl_sunrise, R.id.notif_lbl_dhuhr,
                R.id.notif_lbl_sunset, R.id.notif_lbl_maghrib, R.id.notif_lbl_midnight
            )
            labels.forEach { rv.setTextColor(it, theme.secondaryTextHex.toInt()) }

            val divColor = (theme.primaryTextHex and 0x00FFFFFFL or 0x38000000L).toInt()
            listOf(R.id.notif_div_1, R.id.notif_div_2, R.id.notif_div_3, R.id.notif_div_4, R.id.notif_div_5).forEach {
                rv.setInt(it, "setBackgroundColor", divColor)
            }

            rv.setTextViewText(R.id.notif_val_fajr, PrayerTimesEngine.formatMinutes(prayerTimes.fajrMinutes, prefs.usePersianDigits))
            rv.setTextViewText(R.id.notif_val_sunrise, PrayerTimesEngine.formatMinutes(prayerTimes.sunriseMinutes, prefs.usePersianDigits))
            rv.setTextViewText(R.id.notif_val_dhuhr, PrayerTimesEngine.formatMinutes(prayerTimes.dhuhrMinutes, prefs.usePersianDigits))
            rv.setTextViewText(R.id.notif_val_sunset, PrayerTimesEngine.formatMinutes(prayerTimes.sunsetMinutes, prefs.usePersianDigits))
            rv.setTextViewText(R.id.notif_val_maghrib, PrayerTimesEngine.formatMinutes(prayerTimes.maghribMinutes, prefs.usePersianDigits))
            rv.setTextViewText(R.id.notif_val_midnight, PrayerTimesEngine.formatMinutes(prayerTimes.midnightMinutes, prefs.usePersianDigits))

            val normColor = theme.primaryTextHex.toInt()
            val highlightColor = theme.accentHex.toInt()
            rv.setTextColor(R.id.notif_val_fajr, normColor)
            rv.setTextColor(R.id.notif_val_sunrise, normColor)
            rv.setTextColor(R.id.notif_val_dhuhr, highlightColor)
            rv.setTextColor(R.id.notif_val_sunset, normColor)
            rv.setTextColor(R.id.notif_val_maghrib, highlightColor)
            rv.setTextColor(R.id.notif_val_midnight, normColor)
        } else {
            rv.setViewVisibility(R.id.notif_exp_prayer_banner, View.GONE)
        }

        val leftMin = (nextPrayer.remainingSeconds / 60).coerceAtLeast(1)
        val leftStr = PersianCalendarEngine.formatDigits(
            if (leftMin >= 60) "${leftMin / 60} ساعت و ${leftMin % 60} دقیقه" else "$leftMin دقیقه",
            prefs.usePersianDigits
        )
        val footerText = buildList {
            add("افق $cityName")
            if (prefs.notifShowNextPrayer) add("$leftStr تا ${nextPrayer.key.labelFa}")
            if (prefs.notifShowOccasion && !occasionTitle.isNullOrBlank()) add(occasionTitle)
        }.joinToString(" • ")

        val footerTextColor = if (theme.outerBgHex in listOf(0xFF0C181CL, 0xFF121417L)) 0xFFD0D8DC.toInt() else 0xFF3A4954.toInt()
        val refreshBtnColor = if (theme.outerBgHex in listOf(0xFF0C181CL, 0xFF121417L)) theme.accentHex.toInt() else theme.bannerBgHex.takeIf { !theme.isFilledBanner }?.let { theme.accentHex.toInt() } ?: theme.bannerBgHex.toInt()
        rv.setTextViewText(R.id.notif_exp_footer, footerText)
        rv.setTextColor(R.id.notif_exp_footer, footerTextColor)
        rv.setTextColor(R.id.notif_exp_refresh_btn, refreshBtnColor)
        if (refreshPending != null) {
            rv.setOnClickPendingIntent(R.id.notif_exp_refresh_btn, refreshPending)
        }
        return rv
    }

    fun showAzanNotification(
        context: Context,
        prayerLabel: String,
        cityName: String,
        soundMode: AzanSoundMode,
        customRingtoneUri: String = "",
        enableFullScreen: Boolean = true,
        usePersianDigits: Boolean = true
    ) {
        ensureChannels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val soundKey = when {
            soundMode == AzanSoundMode.SILENT || soundMode == AzanSoundMode.VIBRATE -> "silent"
            customRingtoneUri.isNotBlank() -> com.example.domain.PersonalAlarmLogic.encodeCustomRingtoneUri(customRingtoneUri)
            else -> "chime"
        }
        val builder = NotificationCompat.Builder(context, channelForSoundMode(soundMode))
            .setSmallIcon(R.drawable.ic_stat_saba)
            .setContentTitle("زمان $prayerLabel به افق $cityName")
            .setContentText("سجده سحر • اوقات شرعی فرا رسید")
            .setPriority(if (soundMode == AzanSoundMode.SILENT) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context, 10))
            .setColor(0xFFD99A4E.toInt())
        if (enableFullScreen && soundMode != AzanSoundMode.SILENT && canUseFullScreen(context)) {
            val fsIntent = AlarmRingingActivity.createIntent(
                context = context,
                title = "زمان $prayerLabel",
                subtitle = "به افق $cityName • سجده سحر",
                soundKey = soundKey,
                vibrate = soundMode != AzanSoundMode.SILENT,
                gradualVolume = true,
                isAzan = true,
                usePersianDigits = usePersianDigits
            )
            val fsPi = PendingIntent.getActivity(
                context,
                10500 + prayerLabel.hashCode().and(0xFF),
                fsIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.setFullScreenIntent(fsPi, true)
        }
        nm.notify(NOTIFICATION_ID_AZAN_BASE + prayerLabel.hashCode().and(0xFF), builder.build())
    }

    fun showPreAzanNotification(
        context: Context,
        prayerLabel: String,
        cityName: String,
        minutesLeft: Int,
        soundMode: AzanSoundMode,
        usePersianDigits: Boolean
    ) {
        ensureChannels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val minStr = PersianCalendarEngine.formatDigits(minutesLeft.toString(), usePersianDigits)
        val notif = NotificationCompat.Builder(context, channelForSoundMode(soundMode))
            .setSmallIcon(R.drawable.ic_stat_saba)
            .setContentTitle("$minStr دقیقه تا $prayerLabel ($cityName)")
            .setContentText("آمادگی برای نماز • سجده سحر")
            .setPriority(if (soundMode == AzanSoundMode.SILENT) NotificationCompat.PRIORITY_DEFAULT else NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context, 11))
            .setColor(0xFF0E7C76.toInt())
            .build()
        nm.notify(NOTIFICATION_ID_PRE_AZAN_BASE + prayerLabel.hashCode().and(0xFF), notif)
    }

    fun showShiftReminderNotification(
        context: Context,
        shiftName: String,
        shiftTime: String,
        minutesLeft: Int,
        usePersianDigits: Boolean
    ) {
        ensureChannels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val minStr = PersianCalendarEngine.formatDigits(minutesLeft.toString(), usePersianDigits)
        val timeStr = PersianCalendarEngine.formatDigits(shiftTime, usePersianDigits)
        val notif = NotificationCompat.Builder(context, CHANNEL_SHIFT_ALERT)
            .setSmallIcon(R.drawable.ic_stat_saba)
            .setContentTitle("یادآور $shiftName • $minStr دقیقه مانده")
            .setContentText("ساعت شروع شیفت کاری: $timeStr")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context, 12))
            .setColor(0xFFD99A4E.toInt())
            .build()
        nm.notify(NOTIFICATION_ID_SHIFT_REMINDER, notif)
    }

    fun showPersonalAlarmNotification(
        context: Context,
        alarmId: Long,
        title: String,
        soundKey: String,
        vibrate: Boolean,
        snoozeMinutes: Int,
        gradualVolume: Boolean = true,
        usePersianDigits: Boolean
    ) {
        ensureChannels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val channelId = when {
            soundKey == "silent" -> CHANNEL_PERSONAL_ALARM_SILENT
            soundKey == "default_alarm" || soundKey.startsWith("uri:") -> CHANNEL_PERSONAL_ALARM_DEFAULT
            else -> CHANNEL_PERSONAL_ALARM_CHIME
        }
        val notifId = NOTIFICATION_ID_PERSONAL_ALARM_BASE + (alarmId.toInt() and 0x3FF)
        val snoozeIntent = Intent(context, SabaSystemReceiver::class.java).apply {
            action = ACTION_PERSONAL_ALARM_SNOOZE
            putExtra(EXTRA_ALARM_ID, alarmId)
            putExtra(EXTRA_ALARM_TITLE, title)
            putExtra(EXTRA_ALARM_SOUND_KEY, soundKey)
            putExtra(EXTRA_ALARM_VIBRATE, vibrate)
            putExtra(EXTRA_ALARM_SNOOZE_MIN, snoozeMinutes)
        }
        val snoozePi = PendingIntent.getBroadcast(
            context,
            9000 + (alarmId.toInt() and 0x3FF),
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val dismissIntent = Intent(context, SabaSystemReceiver::class.java).apply {
            action = ACTION_PERSONAL_ALARM_DISMISS
            putExtra(EXTRA_ALARM_ID, alarmId)
        }
        val dismissPi = PendingIntent.getBroadcast(
            context,
            11000 + (alarmId.toInt() and 0x3FF),
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozeLabel = "چرت (${PersianCalendarEngine.formatDigits(snoozeMinutes.toString(), usePersianDigits)} دقیقه)"
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_saba)
            .setContentTitle(title.ifBlank { "زنگ شخصی سجده سحر" })
            .setContentText("برای توقف یا تعویق از دکمه‌های زیر استفاده کنید")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context, 20 + (alarmId.toInt() and 0xFF)))
            .setColor(0xFFD99A4E.toInt())
            .addAction(0, snoozeLabel, snoozePi)
            .addAction(0, "بستن", dismissPi)
        if (vibrate) {
            builder.setVibrate(longArrayOf(0, 450, 250, 450))
        }
        if (canUseFullScreen(context)) {
            val fsIntent = AlarmRingingActivity.createIntent(
                context = context,
                alarmId = alarmId,
                title = title.ifBlank { "زنگ شخصی سجده سحر" },
                subtitle = "برای توقف یا تعویق انتخاب کنید",
                soundKey = soundKey,
                vibrate = vibrate,
                snoozeMinutes = snoozeMinutes,
                gradualVolume = gradualVolume,
                isAzan = false,
                usePersianDigits = usePersianDigits
            )
            val fsPi = PendingIntent.getActivity(
                context,
                13000 + (alarmId.toInt() and 0x3FF),
                fsIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.setFullScreenIntent(fsPi, true)
        }
        nm.notify(notifId, builder.build())
    }

    fun showEventReminderNotification(
        context: Context,
        eventId: Long,
        title: String,
        timeText: String,
        note: String,
        usePersianDigits: Boolean
    ) {
        ensureChannels(context)
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val content = buildList {
            if (timeText.isNotBlank()) add("ساعت ${PersianCalendarEngine.formatDigits(timeText, usePersianDigits)}")
            if (note.isNotBlank()) add(note)
        }.joinToString(" • ").ifBlank { "یادآور شخصی تقویم سجده سحر" }
        val notif = NotificationCompat.Builder(context, CHANNEL_EVENT_REMINDER)
            .setSmallIcon(R.drawable.ic_stat_saba)
            .setContentTitle(title.ifBlank { "یادآور تقویم" })
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setAutoCancel(true)
            .setContentIntent(openAppPendingIntent(context, 40 + (eventId.toInt() and 0xFF)))
            .setColor(0xFF0E7C76.toInt())
            .build()
        nm.notify(NOTIFICATION_ID_EVENT_BASE + (eventId.toInt() and 0x3FF), notif)
    }

    fun canUseFullScreen(context: Context): Boolean {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            nm.canUseFullScreenIntent()
        } else {
            true
        }
    }

    fun cancelPersonalAlarmNotification(context: Context, alarmId: Long) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val notifId = NOTIFICATION_ID_PERSONAL_ALARM_BASE + (alarmId.toInt() and 0x3FF)
        nm.cancel(notifId)
    }

    private fun openAppPendingIntent(context: Context, reqCode: Int): PendingIntent {
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            reqCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
