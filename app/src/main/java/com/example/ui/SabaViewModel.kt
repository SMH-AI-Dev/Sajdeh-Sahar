package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.PersonalAlarmEntity
import com.example.data.db.SabaDatabase
import com.example.data.db.ShiftAssignmentEntity
import com.example.data.db.ShiftTemplateEntity
import com.example.data.db.TasbihItemEntity
import com.example.data.db.UserEventEntity
import com.example.data.prefs.SabaPreferences
import com.example.data.prefs.SabaPreferencesStore
import com.example.data.prefs.UserGender
import com.example.data.repo.SabaRepository
import com.example.domain.BackupPayload
import com.example.domain.CalendarEventLogic
import com.example.domain.CitiesCatalog
import com.example.domain.DailyMessageRepository
import com.example.domain.DailyMessageResult
import com.example.domain.DailyMessageRotationState
import com.example.domain.DailyPrayerTimes
import com.example.domain.FullDateInfo
import com.example.domain.NextPrayerStatus
import com.example.domain.PersianCalendarEngine
import com.example.domain.PrayerTimesEngine
import com.example.service.AzanAlarmScheduler
import com.example.service.EventReminderScheduler
import com.example.service.PersistentStatusService
import com.example.service.PersonalAlarmScheduler
import com.example.service.SabaNotificationHelper
import com.example.widget.SajdehWidgetUpdater
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.TimeZone

enum class MainTab(val titleFa: String) {
    TODAY("امروز"),
    CALENDAR("تقویم"),
    SHIFTS("شیفت‌ها"),
    TOOLS("ابزارها"),
    ABOUT("درباره")
}

enum class ToolsSubScreen {
    NONE,
    QIBLA,
    TASBIH,
    DEVOTIONAL,
    RELIGIOUS_LIBRARY,
    CLOCK_ALARMS,
    CLOCK_THEMES,
    PERSONAL_ALARMS,
    FONT_SETTINGS,
    PERMISSION_GUIDE,
    BACKUP_EXPORT,
    PROFILE,
    NOTIFICATIONS,
    SETTINGS,
    CONVERTER
}

data class SabaUiState(
    val todayJdn: Int = PersianCalendarEngine.todayJdn(),
    val selectedJdn: Int = PersianCalendarEngine.todayJdn(),
    val displayedPersianYear: Int = PersianCalendarEngine.jdnToPersian(PersianCalendarEngine.todayJdn()).year,
    val displayedPersianMonth: Int = PersianCalendarEngine.jdnToPersian(PersianCalendarEngine.todayJdn()).month,
    val nowSecondsOfDay: Int = currentSecondsOfDay(),
    val prefs: SabaPreferences = SabaPreferences(),
    val isPrefsLoaded: Boolean = false,
    val shiftTemplates: List<ShiftTemplateEntity> = emptyList(),
    val shiftAssignments: Map<String, ShiftAssignmentEntity> = emptyMap(),
    val userEvents: List<UserEventEntity> = emptyList(),
    val tasbihItems: List<TasbihItemEntity> = emptyList(),
    val personalAlarms: List<PersonalAlarmEntity> = emptyList(),
    val snackMessage: String? = null
) {
    val todayInfo: FullDateInfo
        get() = PersianCalendarEngine.getFullDate(todayJdn, prefs.hijriOffset)

    val selectedInfo: FullDateInfo
        get() = PersianCalendarEngine.getFullDate(selectedJdn, prefs.hijriOffset)

    val selectedCity
        get() = CitiesCatalog.byId(prefs.cityId)

    val todayDailyMessage: DailyMessageResult
        get() = DailyMessageRepository.selectNextMessage(
            jdn = todayJdn,
            todayPersian = todayInfo.persian,
            displayName = prefs.profileDisplayName,
            birthJalali = if (prefs.birthdayReminderEnabled) prefs.profileBirthJalali else "",
            gender = prefs.profileGender,
            rotationState = DailyMessageRotationState(
                lastMessageId = prefs.lastDailyMessageId,
                lastJdn = prefs.lastDailyMessageJdn,
                shownIds = prefs.shownDailyMessageIds,
                cycleSeed = prefs.dailyMessageCycleSeed
            )
        ).first

    val todayPrayers: DailyPrayerTimes
        get() = PrayerTimesEngine.calculateForZone(
            date = todayInfo.gregorian,
            latitude = selectedCity.latitude,
            longitude = selectedCity.longitude,
            timeZoneId = selectedCity.timeZoneId,
            method = prefs.calculationMethod,
            asrMethod = prefs.asrMethod,
            adjustments = prefs.prayerAdjustments
        )

    val cityNowSecondsOfDay: Int
        get() = nowSecondsOfDay

    val nextPrayer: NextPrayerStatus
        get() = PrayerTimesEngine.getNextPrayer(todayPrayers, cityNowSecondsOfDay)

    fun shiftForJdn(jdn: Int): Pair<ShiftAssignmentEntity, ShiftTemplateEntity>? {
        val iso = PersianCalendarEngine.formatIsoKey(jdn)
        val assignment = shiftAssignments[iso] ?: return null
        val tmpl = shiftTemplates.find { it.id == assignment.templateId } ?: return null
        return assignment to tmpl
    }

    fun eventsForJdn(jdn: Int): List<UserEventEntity> =
        CalendarEventLogic.eventsForJdn(userEvents, jdn)
}

private fun currentSecondsOfDay(timeZoneId: String = TimeZone.getDefault().id): Int =
    PrayerTimesEngine.currentLocalSeconds(timeZoneId)

class SabaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SabaDatabase.getInstance(application)
    private val repo = SabaRepository(db)
    private val prefsStore = SabaPreferencesStore(application)

    private val initialToday = PersianCalendarEngine.todayJdn()
    private val initialPersian = PersianCalendarEngine.jdnToPersian(initialToday)

    private val _todayJdn = MutableStateFlow(initialToday)
    private val _selectedJdn = MutableStateFlow(initialToday)
    private val _displayedYear = MutableStateFlow(initialPersian.year)
    private val _displayedMonth = MutableStateFlow(initialPersian.month)
    private val _nowSeconds = MutableStateFlow(currentSecondsOfDay())
    private val _snackMessage = MutableStateFlow<String?>(null)

    private val _activeTab = MutableStateFlow(MainTab.TODAY)
    val activeTab: StateFlow<MainTab> = _activeTab

    private val _toolsSubScreen = MutableStateFlow(ToolsSubScreen.NONE)
    val toolsSubScreen: StateFlow<ToolsSubScreen> = _toolsSubScreen

    private val calendarMeta = combine(
        _todayJdn,
        _selectedJdn,
        _displayedYear,
        _displayedMonth,
        _nowSeconds
    ) { today, selected, year, month, nowSec ->
        CalendarMeta(today, selected, year, month, nowSec)
    }

    private val dbData = combine(
        repo.shiftTemplates,
        repo.shiftAssignments,
        repo.userEvents,
        repo.tasbihItems,
        repo.personalAlarms
    ) { templates, assignments, events, tasbih, alarms ->
        DbBundle(templates, assignments.associateBy { it.isoDate }, events, tasbih, alarms)
    }

    val uiState: StateFlow<SabaUiState> = combine(
        calendarMeta,
        prefsStore.preferencesFlow,
        dbData,
        _snackMessage
    ) { meta, prefs, bundle, snack ->
        SabaUiState(
            todayJdn = meta.today,
            selectedJdn = meta.selected,
            displayedPersianYear = meta.year,
            displayedPersianMonth = meta.month,
            nowSecondsOfDay = meta.nowSec,
            prefs = prefs,
            isPrefsLoaded = true,
            shiftTemplates = bundle.templates,
            shiftAssignments = bundle.assignments,
            userEvents = bundle.events,
            tasbihItems = bundle.tasbih,
            personalAlarms = bundle.alarms,
            snackMessage = snack
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SabaUiState()
    )

    init {
        CitiesCatalog.init(application)
        viewModelScope.launch {
            repo.ensureSeedData()
            val prefs = prefsStore.getSnapshot()
            val cityTzId = CitiesCatalog.byId(prefs.cityId).timeZoneId
            val cityToday = PersianCalendarEngine.todayJdn(TimeZone.getTimeZone(cityTzId))
            _todayJdn.value = cityToday
            _selectedJdn.value = cityToday
            val p = PersianCalendarEngine.jdnToPersian(cityToday)
            _displayedYear.value = p.year
            _displayedMonth.value = p.month
            _nowSeconds.value = currentSecondsOfDay(cityTzId)
            if (prefs.persistentNotifEnabled) {
                PersistentStatusService.startOrUpdate(getApplication())
            }
            persistDailyMessageIfNeeded(cityToday, prefs)
            scheduleAllAlarmsAndWidgets(prefs)
            PersonalAlarmScheduler.rescheduleAll(getApplication(), repo.getAllAlarmsOnce())
            EventReminderScheduler.rescheduleAll(getApplication(), repo.getAllEventsOnce())
        }
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cityTzId = uiState.value.selectedCity.timeZoneId
                _nowSeconds.value = currentSecondsOfDay(cityTzId)
                val newToday = PersianCalendarEngine.todayJdn(TimeZone.getTimeZone(cityTzId))
                if (newToday != _todayJdn.value) {
                    _todayJdn.value = newToday
                    persistDailyMessageIfNeeded(newToday, prefsStore.getSnapshot())
                    syncNotificationIfEnabled()
                }
            }
        }
    }

    private suspend fun persistDailyMessageIfNeeded(jdn: Int, prefs: SabaPreferences) {
        if (!prefs.dailyMessageEnabled) return
        val info = PersianCalendarEngine.getFullDate(jdn, prefs.hijriOffset)
        val prevState = DailyMessageRotationState(
            lastMessageId = prefs.lastDailyMessageId,
            lastJdn = prefs.lastDailyMessageJdn,
            shownIds = prefs.shownDailyMessageIds,
            cycleSeed = prefs.dailyMessageCycleSeed
        )
        val (_, nextState) = DailyMessageRepository.selectNextMessage(
            jdn = jdn,
            todayPersian = info.persian,
            displayName = prefs.profileDisplayName,
            birthJalali = if (prefs.birthdayReminderEnabled) prefs.profileBirthJalali else "",
            gender = prefs.profileGender,
            rotationState = prevState
        )
        if (nextState != prevState) {
            prefsStore.update { cur ->
                cur.copy(
                    lastDailyMessageId = nextState.lastMessageId,
                    lastDailyMessageJdn = nextState.lastJdn,
                    shownDailyMessageIds = nextState.shownIds,
                    dailyMessageCycleSeed = nextState.cycleSeed
                )
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _activeTab.value = tab
        if (tab != MainTab.TOOLS) {
            _toolsSubScreen.value = ToolsSubScreen.NONE
        }
    }

    fun openToolsSubScreen(screen: ToolsSubScreen) {
        _activeTab.value = MainTab.TOOLS
        _toolsSubScreen.value = screen
    }

    fun selectDate(jdn: Int) {
        _selectedJdn.value = jdn
        val p = PersianCalendarEngine.jdnToPersian(jdn)
        _displayedYear.value = p.year
        _displayedMonth.value = p.month
    }

    fun goToToday() {
        selectDate(_todayJdn.value)
    }

    fun shiftDisplayedMonth(delta: Int) {
        var y = _displayedYear.value
        var m = _displayedMonth.value + delta
        while (m > 12) {
            m -= 12
            y += 1
        }
        while (m < 1) {
            m += 12
            y -= 1
        }
        _displayedYear.value = y
        _displayedMonth.value = m
    }

    fun consumeSnack() {
        _snackMessage.value = null
    }

    fun showSnack(msg: String) {
        _snackMessage.value = msg
    }

    private fun postSnack(msg: String) {
        _snackMessage.value = msg
    }

    fun updatePreferences(transform: (SabaPreferences) -> SabaPreferences) {
        viewModelScope.launch {
            prefsStore.update(transform)
            val updated = prefsStore.getSnapshot()
            scheduleAllAlarmsAndWidgets(updated)
            if (updated.persistentNotifEnabled) {
                PersistentStatusService.startOrUpdate(getApplication())
            } else {
                PersistentStatusService.stop(getApplication())
            }
        }
    }

    fun selectCity(cityId: String) {
        updatePreferences { current ->
            val nextRecents = (listOf(cityId) + current.recentCityIds).distinct().take(6)
            current.copy(cityId = cityId, recentCityIds = nextRecents)
        }
        val tzId = CitiesCatalog.byId(cityId).timeZoneId
        val cityToday = PersianCalendarEngine.todayJdn(TimeZone.getTimeZone(tzId))
        _todayJdn.value = cityToday
        _nowSeconds.value = currentSecondsOfDay(tzId)
    }

    fun completeOnboarding(
        cityId: String,
        displayName: String,
        birthJalali: String,
        gender: UserGender,
        birthdayReminderOptIn: Boolean,
        azanFajr: Boolean = true,
        azanDhuhr: Boolean = true,
        azanAsr: Boolean = false,
        azanMaghrib: Boolean = true,
        azanIsha: Boolean = false,
        notifThemeId: String = com.example.domain.NotificationThemesCatalog.DEFAULT_THEME_ID,
        enablePersistentNotif: Boolean = false,
        hijriOffset: Int = 0
    ) {
        viewModelScope.launch {
            prefsStore.update { current ->
                val nextRecents = (listOf(cityId) + current.recentCityIds).distinct().take(6)
                current.copy(
                    cityId = cityId,
                    recentCityIds = nextRecents,
                    hasCompletedOnboarding = true,
                    profileDisplayName = displayName.trim(),
                    profileBirthJalali = birthJalali.trim(),
                    profileGender = gender,
                    birthdayReminderEnabled = birthdayReminderOptIn && birthJalali.isNotBlank(),
                    azanFajrEnabled = azanFajr,
                    azanDhuhrEnabled = azanDhuhr,
                    azanAsrEnabled = azanAsr,
                    azanMaghribEnabled = azanMaghrib,
                    azanIshaEnabled = azanIsha,
                    notifThemeId = notifThemeId,
                    persistentNotifEnabled = enablePersistentNotif,
                    hijriOffset = hijriOffset.coerceIn(-2, 2)
                )
            }
            val updated = prefsStore.getSnapshot()
            val tzId = CitiesCatalog.byId(updated.cityId).timeZoneId
            val cityToday = PersianCalendarEngine.todayJdn(TimeZone.getTimeZone(tzId))
            _todayJdn.value = cityToday
            _selectedJdn.value = cityToday
            _nowSeconds.value = currentSecondsOfDay(tzId)
            if (updated.persistentNotifEnabled) {
                PersistentStatusService.startOrUpdate(getApplication())
            }
            scheduleAllAlarmsAndWidgets(updated)
            postSnack("خوش آمدید؛ تنظیمات اولیه روی دستگاه ذخیره شد")
        }
    }

    fun saveProfile(
        displayName: String,
        birthJalali: String,
        gender: UserGender,
        birthdayReminderOptIn: Boolean
    ) {
        viewModelScope.launch {
            prefsStore.update { current ->
                current.copy(
                    profileDisplayName = displayName.trim(),
                    profileBirthJalali = birthJalali.trim(),
                    profileGender = gender,
                    birthdayReminderEnabled = birthdayReminderOptIn && birthJalali.isNotBlank()
                )
            }
            postSnack("اطلاعات اختیاری پروفایل به‌صورت محلی ذخیره شد")
        }
    }

    fun deleteProfile() {
        viewModelScope.launch {
            prefsStore.update { current ->
                current.copy(
                    profileDisplayName = "",
                    profileBirthJalali = "",
                    profileGender = UserGender.UNSPECIFIED,
                    birthdayReminderEnabled = false
                )
            }
            postSnack("اطلاعات پروفایل شخصی از دستگاه حذف شد")
        }
    }

    private suspend fun findUpcomingShift(cityId: String): Pair<Int, Pair<ShiftAssignmentEntity, ShiftTemplateEntity>>? {
        val tz = TimeZone.getTimeZone(CitiesCatalog.byId(cityId).timeZoneId)
        val today = PersianCalendarEngine.todayJdn(tz)
        for (offset in 0..1) {
            val iso = PersianCalendarEngine.formatIsoKey(today + offset)
            val pair = repo.getShiftForDateOnce(iso)
            if (pair != null && pair.second.durationMinutes > 0) {
                return offset to pair
            }
        }
        return null
    }

    private suspend fun scheduleAllAlarmsAndWidgets(prefs: SabaPreferences) {
        AzanAlarmScheduler.scheduleDailyAlarms(getApplication(), prefs, findUpcomingShift(prefs.cityId))
        SajdehWidgetUpdater.updateAll(getApplication())
    }

    fun buildMonthlyShiftReport(persianYear: Int, persianMonth: Int): String {
        val state = uiState.value
        val pDigits = state.prefs.usePersianDigits
        val monthName = PersianCalendarEngine.persianMonths.getOrElse(persianMonth - 1) { "" }
        val yearStr = PersianCalendarEngine.formatDigits(persianYear.toString(), pDigits)
        val firstJdn = PersianCalendarEngine.persianToJdn(persianYear, persianMonth, 1)
        val days = PersianCalendarEngine.persianDaysInMonth(persianYear, persianMonth)

        var totalMins = 0
        val counts = mutableMapOf<Long, Int>()
        val dayLines = mutableListOf<String>()
        for (d in 1..days) {
            val jdn = firstJdn + d - 1
            val pair = state.shiftForJdn(jdn) ?: continue
            val (assign, tmpl) = pair
            counts[tmpl.id] = (counts[tmpl.id] ?: 0) + 1
            totalMins += tmpl.durationMinutes
            val info = PersianCalendarEngine.getFullDate(jdn, state.prefs.hijriOffset)
            val dow = PersianCalendarEngine.persianWeekDays.getOrElse(info.dayOfWeekIndex) { "" }
            val dayStr = PersianCalendarEngine.formatDigits(d.toString(), pDigits)
            val timeSpan = if (tmpl.durationMinutes > 0) {
                " (${PersianCalendarEngine.formatDigits("${tmpl.startTime}-${tmpl.endTime}", pDigits)})"
            } else ""
            val notePart = assign.note.takeIf { it.isNotBlank() }?.let { " — یادداشت: $it" } ?: ""
            dayLines.add("• $dayStr $monthName ($dow): ${tmpl.name}$timeSpan$notePart")
        }

        val hoursStr = PersianCalendarEngine.formatDigits((totalMins / 60).toString(), pDigits)
        val sb = StringBuilder()
        sb.appendLine("گزارش شیفت کاری ماه $monthName $yearStr")
        sb.appendLine("اپلیکیشن سجده سحر Sajdeh Sahar — The Dawn of Devotion")
        sb.appendLine("──────────────────")
        sb.appendLine("مجموع ساعات کاری: $hoursStr ساعت")
        state.shiftTemplates.forEach { tmpl ->
            val c = counts[tmpl.id] ?: 0
            if (c > 0) {
                sb.appendLine("- ${tmpl.name}: ${PersianCalendarEngine.formatDigits(c.toString(), pDigits)} روز")
            }
        }
        if (dayLines.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine("جزئیات روزانه:")
            dayLines.forEach { sb.appendLine(it) }
        }
        return sb.toString().trim()
    }

    fun setPersistentNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsStore.update { it.copy(persistentNotifEnabled = enabled) }
            if (enabled) {
                PersistentStatusService.startOrUpdate(getApplication())
                postSnack("نوار اعلان و صفحه قفل فعال شد")
            } else {
                PersistentStatusService.stop(getApplication())
                postSnack("نوار اعلان دائمی غیرفعال شد")
            }
        }
    }

    fun refreshPersistentNotificationNow() {
        viewModelScope.launch {
            val prefs = prefsStore.getSnapshot()
            if (prefs.persistentNotifEnabled) {
                PersistentStatusService.startOrUpdate(getApplication())
                postSnack("اعلان با اطلاعات امروز به‌روزرسانی شد")
            }
        }
    }

    private fun syncNotificationIfEnabled() {
        viewModelScope.launch {
            val prefs = prefsStore.getSnapshot()
            if (prefs.persistentNotifEnabled) {
                PersistentStatusService.startOrUpdate(getApplication())
            }
            scheduleAllAlarmsAndWidgets(prefs)
        }
    }

    // Shift Template CRUD
    fun saveShiftTemplate(template: ShiftTemplateEntity) {
        viewModelScope.launch {
            if (template.id == 0L) {
                repo.saveTemplate(template)
                postSnack("الگوی «${template.name}» ذخیره شد")
            } else {
                repo.updateTemplate(template)
                postSnack("الگوی «${template.name}» ویرایش شد")
            }
            syncNotificationIfEnabled()
        }
    }

    fun deleteShiftTemplate(template: ShiftTemplateEntity) {
        viewModelScope.launch {
            repo.deleteTemplate(template)
            postSnack("الگوی «${template.name}» حذف شد")
            syncNotificationIfEnabled()
        }
    }

    // Shift Assignment CRUD
    fun assignShiftToDate(jdn: Int, templateId: Long, note: String = "") {
        viewModelScope.launch {
            val iso = PersianCalendarEngine.formatIsoKey(jdn)
            repo.assignShift(iso, templateId, note)
            syncNotificationIfEnabled()
        }
    }

    fun clearShiftForDate(jdn: Int) {
        viewModelScope.launch {
            val iso = PersianCalendarEngine.formatIsoKey(jdn)
            repo.clearShift(iso)
            postSnack("شیفت این روز حذف شد")
            syncNotificationIfEnabled()
        }
    }

    fun applyShiftCycle(startJdn: Int, totalDays: Int, patternIds: List<Long>) {
        viewModelScope.launch {
            repo.applyCyclicPattern(startJdn, totalDays, patternIds)
            val dStr = PersianCalendarEngine.formatDigits(totalDays.toString(), uiState.value.prefs.usePersianDigits)
            postSnack("چرخه شیفت برای $dStr روز اعمال شد")
            syncNotificationIfEnabled()
        }
    }

    fun clearMonthShifts(persianYear: Int, persianMonth: Int) {
        viewModelScope.launch {
            val startJdn = PersianCalendarEngine.persianToJdn(persianYear, persianMonth, 1)
            val days = PersianCalendarEngine.persianDaysInMonth(persianYear, persianMonth)
            repo.clearShiftRange(startJdn, startJdn + days - 1)
            postSnack("شیفت‌های این ماه پاک شدند")
            syncNotificationIfEnabled()
        }
    }

    // User Events CRUD
    fun saveUserEvent(event: UserEventEntity) {
        viewModelScope.launch {
            val saved = if (event.id == 0L) {
                val id = repo.addEvent(event.copy(title = event.title.trim(), timeText = event.timeText.trim(), note = event.note.trim()))
                event.copy(id = id, title = event.title.trim(), timeText = event.timeText.trim(), note = event.note.trim())
            } else {
                val cleaned = event.copy(title = event.title.trim(), timeText = event.timeText.trim(), note = event.note.trim())
                repo.updateEvent(cleaned)
                cleaned
            }
            if (saved.reminderEnabled) {
                EventReminderScheduler.scheduleEvent(getApplication(), saved)
            } else {
                EventReminderScheduler.cancelEvent(getApplication(), saved.id)
            }
            postSnack("یادآور «${saved.title}» ذخیره شد")
        }
    }

    fun deleteUserEvent(event: UserEventEntity) {
        viewModelScope.launch {
            EventReminderScheduler.cancelEvent(getApplication(), event.id)
            repo.deleteEvent(event)
            postSnack("یادآور حذف شد")
        }
    }

    fun markBackupCompleted(timestampMillis: Long) {
        viewModelScope.launch {
            prefsStore.update { it.copy(lastBackupAtMillis = timestampMillis) }
        }
    }

    fun restoreBackup(payload: BackupPayload, replaceExisting: Boolean) {
        viewModelScope.launch {
            runCatching {
                repo.restoreSnapshot(
                    templates = payload.shiftTemplates,
                    assignments = payload.shiftAssignments,
                    events = payload.userEvents,
                    tasbihItems = payload.tasbihItems,
                    alarms = payload.personalAlarms,
                    replaceExisting = replaceExisting
                )
                payload.preferences?.let { restored ->
                    prefsStore.update { current ->
                        restored.copy(
                            hasCompletedOnboarding = current.hasCompletedOnboarding,
                            recentCityIds = current.recentCityIds,
                            persistentNotifEnabled = current.persistentNotifEnabled,
                            showOnLockScreen = current.showOnLockScreen,
                            lastBackupAtMillis = current.lastBackupAtMillis
                        )
                    }
                }
                val latestPrefs = prefsStore.getSnapshot()
                scheduleAllAlarmsAndWidgets(latestPrefs)
                PersonalAlarmScheduler.rescheduleAll(getApplication(), repo.getAllAlarmsOnce())
                EventReminderScheduler.rescheduleAll(getApplication(), repo.getAllEventsOnce())
            }.onSuccess {
                postSnack(if (replaceExisting) "بازیابی کامل با موفقیت انجام شد" else "داده‌های پشتیبان با موفقیت ادغام شدند")
            }.onFailure {
                postSnack("خطا در بازیابی اطلاعات پشتیبان")
            }
        }
    }

    // Tasbih CRUD
    fun incrementTasbih(item: TasbihItemEntity) {
        viewModelScope.launch {
            val next = item.currentCount + 1
            val completed = if (item.targetCount > 0 && next >= item.targetCount) {
                item.totalCompleted + 1
            } else {
                item.totalCompleted
            }
            val resetCount = if (item.targetCount > 0 && next >= item.targetCount) 0 else next
            repo.updateTasbih(item.copy(currentCount = resetCount, totalCompleted = completed))
        }
    }

    fun resetTasbih(item: TasbihItemEntity) {
        viewModelScope.launch {
            repo.updateTasbih(item.copy(currentCount = 0))
        }
    }

    fun addTasbih(arabic: String, meaning: String, target: Int) {
        viewModelScope.launch {
            repo.addTasbih(
                TasbihItemEntity(
                    arabicText = arabic.trim(),
                    meaningFa = meaning.trim(),
                    targetCount = target.coerceAtLeast(1)
                )
            )
            postSnack("ذکر جدید اضافه شد")
        }
    }

    fun deleteTasbih(item: TasbihItemEntity) {
        viewModelScope.launch {
            repo.deleteTasbih(item)
            postSnack("ذکر حذف شد")
        }
    }

    // Unlimited Personal Alarms CRUD
    fun savePersonalAlarm(alarm: PersonalAlarmEntity) {
        viewModelScope.launch {
            val saved = if (alarm.id == 0L) {
                val created = alarm.copy(createdAtMillis = System.currentTimeMillis())
                val id = repo.insertAlarm(created)
                created.copy(id = id)
            } else {
                repo.updateAlarm(alarm)
                alarm
            }
            if (saved.enabled) {
                PersonalAlarmScheduler.scheduleAlarm(getApplication(), saved)
            } else {
                PersonalAlarmScheduler.cancelAlarm(getApplication(), saved.id)
            }
            postSnack("زنگ «${saved.title.ifBlank { "شخصی" }}» ذخیره شد")
        }
    }

    fun togglePersonalAlarm(alarm: PersonalAlarmEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = alarm.copy(enabled = enabled)
            repo.updateAlarm(updated)
            if (enabled) {
                PersonalAlarmScheduler.scheduleAlarm(getApplication(), updated)
            } else {
                PersonalAlarmScheduler.cancelAlarm(getApplication(), updated.id)
            }
        }
    }

    fun duplicatePersonalAlarm(alarm: PersonalAlarmEntity) {
        viewModelScope.launch {
            val copy = alarm.copy(
                id = 0L,
                title = if (alarm.title.isBlank()) "کپی زنگ" else "${alarm.title} (کپی)",
                createdAtMillis = System.currentTimeMillis()
            )
            val newId = repo.insertAlarm(copy)
            if (copy.enabled) {
                PersonalAlarmScheduler.scheduleAlarm(getApplication(), copy.copy(id = newId))
            }
            postSnack("زنگ تکثیر شد")
        }
    }

    fun deletePersonalAlarm(alarm: PersonalAlarmEntity) {
        viewModelScope.launch {
            PersonalAlarmScheduler.cancelAlarm(getApplication(), alarm.id)
            SabaNotificationHelper.cancelPersonalAlarmNotification(getApplication(), alarm.id)
            repo.deleteAlarm(alarm)
            postSnack("زنگ حذف شد")
        }
    }

    private data class CalendarMeta(
        val today: Int,
        val selected: Int,
        val year: Int,
        val month: Int,
        val nowSec: Int
    )

    private data class DbBundle(
        val templates: List<ShiftTemplateEntity>,
        val assignments: Map<String, ShiftAssignmentEntity>,
        val events: List<UserEventEntity>,
        val tasbih: List<TasbihItemEntity>,
        val alarms: List<PersonalAlarmEntity>
    )
}
