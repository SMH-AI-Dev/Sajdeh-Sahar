package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WorkHistory
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.WorkHistory
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.prefs.AppThemeMode
import com.example.ui.MainTab
import com.example.ui.SabaViewModel
import com.example.ui.ToolsSubScreen
import com.example.ui.about.AboutDeveloperScreen
import com.example.ui.components.SajdehSplashOverlay
import com.example.ui.screens.AppSettingsScreen
import com.example.ui.screens.BackupExportScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.ClockAlarmsEntryScreen
import com.example.ui.screens.ClockSuiteScreen
import com.example.ui.screens.DateConverterScreen
import com.example.ui.screens.DevotionalScreen
import com.example.ui.screens.FirstRunOnboardingScreen
import com.example.ui.screens.FontSettingsScreen
import com.example.ui.screens.NotificationSettingsScreen
import com.example.ui.screens.PermissionGuidanceScreen
import com.example.ui.screens.PersonalAlarmsScreen
import com.example.ui.screens.ProfilePrivacyScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.ReligiousLibraryScreen
import com.example.ui.screens.ShiftsScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.SabaVaqtTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SabaVaqtAppRoot()
        }
    }
}

@Composable
fun SabaVaqtAppRoot(vm: SabaViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val activeTab by vm.activeTab.collectAsStateWithLifecycle()
    val toolsSub by vm.toolsSubScreen.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingEnableNotif by remember { mutableStateOf(false) }
    var showSplash by remember { mutableStateOf(true) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && pendingEnableNotif) {
            vm.setPersistentNotificationEnabled(true)
        }
        pendingEnableNotif = false
    }

    val requestNotificationToggle: (Boolean) -> Unit = { enable ->
        if (!enable) {
            vm.setPersistentNotificationEnabled(false)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                vm.setPersistentNotificationEnabled(true)
            } else {
                pendingEnableNotif = true
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            vm.setPersistentNotificationEnabled(true)
        }
    }

    LaunchedEffect(state.snackMessage) {
        val msg = state.snackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.consumeSnack()
    }

    val darkTheme = when (state.prefs.themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    SabaVaqtTheme(
        darkTheme = darkTheme,
        bodyFontId = state.prefs.bodyFontId,
        titleFontId = state.prefs.titleFontId,
        userFontScale = state.prefs.fontScaleFactor
    ) {
        val reducedMotion = LocalReducedMotion.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (!state.isPrefsLoaded) {
                // Keep quiet background while DataStore emits initial snapshot so returning users never see onboarding flash.
                Box(modifier = Modifier.fillMaxSize())
            } else if (!state.prefs.hasCompletedOnboarding) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
                ) { innerPadding ->
                    FirstRunOnboardingScreen(
                        initialCityId = state.prefs.cityId,
                        recentCityIds = state.prefs.recentCityIds,
                        usePersianDigits = state.prefs.usePersianDigits,
                        onComplete = { cityId, name, birth, gender, bdayOptIn, fajr, dhuhr, asr, maghrib, isha, notifThemeId, enableNotif, hijriOffset ->
                            vm.completeOnboarding(
                                cityId = cityId,
                                displayName = name,
                                birthJalali = birth,
                                gender = gender,
                                birthdayReminderOptIn = bdayOptIn,
                                azanFajr = fajr,
                                azanDhuhr = dhuhr,
                                azanAsr = asr,
                                azanMaghrib = maghrib,
                                azanIsha = isha,
                                notifThemeId = notifThemeId,
                                enablePersistentNotif = enableNotif,
                                hijriOffset = hijriOffset
                            )
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            } else {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        Column {
                            HorizontalDivider(
                                thickness = 0.8.dp,
                                color = MaterialTheme.colorScheme.outline
                            )
                            NavigationBar(
                                windowInsets = WindowInsets.navigationBars,
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 0.dp
                            ) {
                                MainTab.entries.forEach { tab ->
                                    val selected = activeTab == tab
                                    val icon = when (tab) {
                                        MainTab.TODAY -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                                        MainTab.CALENDAR -> if (selected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth
                                        MainTab.SHIFTS -> if (selected) Icons.Rounded.WorkHistory else Icons.Outlined.WorkHistory
                                        MainTab.TOOLS -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
                                        MainTab.ABOUT -> if (selected) Icons.Rounded.AutoAwesome else Icons.Outlined.AutoAwesome
                                    }
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { vm.selectTab(tab) },
                                        icon = { Icon(icon, contentDescription = tab.titleFa) },
                                        label = { Text(tab.titleFa, maxLines = 1) },
                                        modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Crossfade(
                            targetState = activeTab to toolsSub,
                            animationSpec = tween(if (reducedMotion) 1 else 220),
                            label = "tab_crossfade"
                        ) { (tab, sub) ->
                            when (tab) {
                                MainTab.TODAY -> TodayScreen(
                                    state = state,
                                    onToggleNotification = requestNotificationToggle,
                                    onOpenNotificationSettings = { vm.openToolsSubScreen(ToolsSubScreen.NOTIFICATIONS) },
                                    onOpenCitySettings = { vm.openToolsSubScreen(ToolsSubScreen.SETTINGS) },
                                    onOpenCalendar = { vm.selectTab(MainTab.CALENDAR) },
                                    onOpenDevotional = { vm.openToolsSubScreen(ToolsSubScreen.DEVOTIONAL) },
                                    onAssignShiftToday = { tid, note -> vm.assignShiftToDate(state.todayJdn, tid, note) },
                                    onClearShiftToday = { vm.clearShiftForDate(state.todayJdn) }
                                )
                                MainTab.CALENDAR -> CalendarScreen(
                                    state = state,
                                    onSelectDate = vm::selectDate,
                                    onShiftMonth = vm::shiftDisplayedMonth,
                                    onGoToToday = vm::goToToday,
                                    onAssignShift = vm::assignShiftToDate,
                                    onClearShift = vm::clearShiftForDate,
                                    onSaveEvent = vm::saveUserEvent,
                                    onDeleteEvent = vm::deleteUserEvent
                                )
                                MainTab.SHIFTS -> ShiftsScreen(
                                    state = state,
                                    onSaveTemplate = vm::saveShiftTemplate,
                                    onDeleteTemplate = vm::deleteShiftTemplate,
                                    onApplyCycle = vm::applyShiftCycle,
                                    onClearMonth = vm::clearMonthShifts,
                                    onUpdatePrefs = vm::updatePreferences,
                                    onBuildMonthlyReport = vm::buildMonthlyShiftReport
                                )
                                MainTab.TOOLS -> when (sub) {
                                    ToolsSubScreen.NONE -> ToolsHubScreen(
                                        state = state,
                                        onOpenSubScreen = vm::openToolsSubScreen,
                                        onOpenAbout = { vm.selectTab(MainTab.ABOUT) }
                                    )
                                    ToolsSubScreen.QIBLA -> QiblaScreen(
                                        state = state,
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.TASBIH -> TasbihScreen(
                                        state = state,
                                        onIncrement = vm::incrementTasbih,
                                        onReset = vm::resetTasbih,
                                        onAddTasbih = vm::addTasbih,
                                        onDeleteTasbih = vm::deleteTasbih,
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.DEVOTIONAL -> DevotionalScreen(
                                        state = state,
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.RELIGIOUS_LIBRARY -> ReligiousLibraryScreen(
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.CLOCK_ALARMS -> ClockAlarmsEntryScreen(
                                        state = state,
                                        onOpenClockThemes = { vm.openToolsSubScreen(ToolsSubScreen.CLOCK_THEMES) },
                                        onOpenPersonalAlarms = { vm.openToolsSubScreen(ToolsSubScreen.PERSONAL_ALARMS) },
                                        onOpenSettings = { vm.openToolsSubScreen(ToolsSubScreen.SETTINGS) },
                                        onOpenNotifications = { vm.openToolsSubScreen(ToolsSubScreen.NOTIFICATIONS) },
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.CLOCK_THEMES -> ClockSuiteScreen(
                                        state = state,
                                        onUpdatePrefs = vm::updatePreferences,
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.PERSONAL_ALARMS -> PersonalAlarmsScreen(
                                        state = state,
                                        onSaveAlarm = vm::savePersonalAlarm,
                                        onToggleAlarm = vm::togglePersonalAlarm,
                                        onDuplicateAlarm = vm::duplicatePersonalAlarm,
                                        onDeleteAlarm = vm::deletePersonalAlarm,
                                        onOpenPermissionGuide = { vm.openToolsSubScreen(ToolsSubScreen.PERMISSION_GUIDE) },
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.FONT_SETTINGS -> FontSettingsScreen(
                                        state = state,
                                        onUpdatePrefs = vm::updatePreferences,
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.PERMISSION_GUIDE -> PermissionGuidanceScreen(
                                        state = state,
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.BACKUP_EXPORT -> BackupExportScreen(
                                        state = state,
                                        onRestoreBackup = vm::restoreBackup,
                                        onBackupSucceeded = vm::markBackupCompleted,
                                        onNotify = vm::showSnack,
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.PROFILE -> ProfilePrivacyScreen(
                                        state = state,
                                        onSaveProfile = vm::saveProfile,
                                        onDeleteProfile = vm::deleteProfile,
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.NOTIFICATIONS -> NotificationSettingsScreen(
                                        state = state,
                                        onToggleNotification = requestNotificationToggle,
                                        onUpdatePrefs = vm::updatePreferences,
                                        onRefreshNow = vm::refreshPersistentNotificationNow,
                                        onOpenPermissionGuide = { vm.openToolsSubScreen(ToolsSubScreen.PERMISSION_GUIDE) },
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.SETTINGS -> AppSettingsScreen(
                                        state = state,
                                        onUpdatePrefs = vm::updatePreferences,
                                        onOpenFonts = { vm.openToolsSubScreen(ToolsSubScreen.FONT_SETTINGS) },
                                        onOpenClockThemes = { vm.openToolsSubScreen(ToolsSubScreen.CLOCK_THEMES) },
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                    ToolsSubScreen.CONVERTER -> DateConverterScreen(
                                        state = state,
                                        onJumpToCalendar = { jdn ->
                                            vm.selectDate(jdn)
                                            vm.selectTab(MainTab.CALENDAR)
                                        },
                                        onBack = { vm.openToolsSubScreen(ToolsSubScreen.NONE) }
                                    )
                                }
                                MainTab.ABOUT -> AboutDeveloperScreen()
                            }
                        }
                    }
                }
            }
            SajdehSplashOverlay(
                visible = showSplash,
                onDismiss = { showSplash = false }
            )
        }
    }
}
