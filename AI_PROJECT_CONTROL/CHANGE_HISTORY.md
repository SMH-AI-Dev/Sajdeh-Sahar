# SAJDEH SAHAR — CHANGE HISTORY

## 2026-12-28 — Baseline (P-001 to P-004)
- Built initial Persian/Hijri/Gregorian calendar engine, offline Iranian/Islamic occasions, astronomical prayer times engine, Qibla compass, Room DB (`shift_templates`, `shift_assignments`, `user_events`, `tasbih_items`), DataStore preferences, persistent foreground notification & lock-screen display, compact & full home-screen widgets, bundled soft chime WAV, pre-Azan & shift reminders, devotional catalog, animated dawn splash, and permanent About Developer page.
- Renamed brand from صبا وقت to **سجده سحر (Sajdeh Sahar — The Dawn of Devotion)**.

## 2026-12-28 — Phase 1-A Completed (P-005)
- Initialized `AI_PROJECT_CONTROL/` central archive (7 files), root `PROJECT_REQUIREMENTS.md`, and `docs/{PRODUCT_DESIGN,ARCHITECTURE,DATA_PRIVACY,CHANGELOG}.md`.
- Removed destructive Room fallback migration; enabled KSP schema export (`app/schemas/com.example.data.db.SabaDatabase/2.json`); bumped DB v1 → v2 with `MIGRATION_1_2` creating indices on `shift_assignments(templateId)` and `user_events(isoDate)`.
- Extended `CitiesCatalog` with FA/AR/EN names, countries, aliases, 4 new cities, and normalized multilingual `search()`.
- Added `UserGender`, onboarding flag, recent cities, and optional local-only profile fields to `SabaPreferencesStore`.
- Created `DailyMessageRepository` (48 neutral + 4 optional respectful variants + opt-in birthday greeting) and honored `birthdayReminderEnabled` in `SabaViewModel`.
- Created editorial design tokens & reduced-motion support (`Color.kt`, `Theme.kt`, `SajdehMotifs.kt`), updated `SajdehSplashOverlay.kt`.
- Created `OnboardingScreens.kt` (no-GPS city selection → optional profile w/ skip & privacy notice) and `ProfileAndClockScreens.kt` (`ProfilePrivacyScreen` & `ClockAlarmsEntryScreen`).
- Redesigned `TodayScreen.kt`, `CalendarScreen.kt`, `ShiftsScreen.kt`, `ToolsScreen.kt`, `MainActivity.kt`, and upgraded city search in `NotificationAndSettingsScreens.kt`.
- Added and passed `SabaDatabaseMigrationTest` (Robolectric) and `SabaPhase1AUnitTest` (JVM). Verified clean `compile_applet` build.
- Phase 1-B and Phase 1-C remain deferred pending explicit developer approval.

## 2026-12-28 — Free Edition Part 1 Completed (P-006)
- Finalized `app/src/main/assets/cities.json` (GeoNames CC BY 4.0, `544,033` bytes): **2,394** cities (**2,171** Iran / 31 provinces, **178** Iraq / 19 governorates, **45** other / 29 countries, **16** religious destinations; canonicalized `urmia`/`shahrekord`, added `mecca`/`medina`, localized `Al-Qadisiyah` → `قادسیه`).
- Upgraded `CitiesCatalog.kt` (asset loader, indexed FA/AR/EN/alias search, religious/country/province filters, Haversine `nearestCity()`).
- Upgraded `PrayerTimesEngine.kt` (`calculateForZone()`, `resolveOffsetHours()`, `currentLocalSeconds()`, `AsrMethod`, `PrayerAdjustments`, fixed Shia vs. Sunni midnight bug).
- Extended `SabaPreferencesStore.kt` with `asrMethod`, `adjustFajrMin`, `adjustDhuhrMin`, and `adjustMaghribMin`.
- Wired city-local IANA time zones and `CitiesCatalog.init(...)` across `SabaViewModel.kt`, `AzanAlarmScheduler.kt`, `SabaNotificationHelper.kt`, `SajdehWidgetProviders.kt`, `PersistentStatusService.kt`, and `SabaSystemReceiver.kt`.
- Added optional `ACCESS_COARSE_LOCATION` to `AndroidManifest.xml`; created `ui/components/CityPickerComponents.kt`; updated `OnboardingScreens.kt` and `NotificationAndSettingsScreens.kt` (modal sheet picker, `AsrMethod`, minute steppers, Tabular Hijri disclaimer, GeoNames attribution).
- Added `docs/{PROJECT_AUDIT,CITY_DATA_SOURCES,CALENDAR_VALIDATION,UI_DESIGN_SYSTEM}.md`; updated root `PROJECT_REQUIREMENTS.md` and `docs/CHANGELOG.md`.
- Added `SabaCityDatabaseValidationTest`, `SabaCalendarValidationTest`, `SabaPrayerTimeZoneRegressionTest`. Executed `./gradlew :app:testDebugUnitTest` (27/27 PASS) and `compile_applet` (Build succeeded).
- Stopping after Part 1; waiting for explicit developer approval before Part 2 or Part 3.

## 2026-12-28 — `P-007` Completed
- Added `PersianDatePickerDialog` (Solar Hijri picker + leap-year clamping + live Gregorian label) & Skip gender chip in `OnboardingScreens.kt` and `ProfileAndClockScreens.kt`.
- Upgraded `DailyMessageRepository` & `SabaPreferencesStore` with persistent non-repeating cycle tracking, disable toggle, and preferred display hour.
- Added 20 distinct clock themes (`ClockThemes.kt`, `ClockThemeRenderers.kt`, `ClockSuiteScreen.kt`) and native `SajdehClockWidgetProvider` (`widget_sajdeh_clock.xml`).
- Verified and bundled 10 full SIL OFL 1.1 Persian fonts (excluded `Readex Pro`), added `FontSettingsScreen.kt`, and fixed `SabaTypography` lazy-init cycle bug caught by unit test.
- Upgraded Room DB v2 → v3 (`MIGRATION_2_3`, `3.json`), added `PersonalAlarmScheduler.kt`, `PersonalAlarmsScreen.kt`, snooze/dismiss notification actions, and `MY_PACKAGE_REPLACED` reschedule.
- Added `ReligiousLibraryScreen.kt` (9 HTTP-200 verified HTTPS portals) and `PermissionGuidanceScreen.kt` (pre-request explanations, exact-alarm fallback, manual battery settings, `notifShowShiftNotesPublic = false`).
- Added `docs/PRIVACY_AND_SECURITY.md`, updated `docs/{ARCHITECTURE,CHANGELOG}.md`, root `PROJECT_REQUIREMENTS.md`, and `AI_PROJECT_CONTROL/*`.
- Executed `./gradlew :app:testDebugUnitTest` (**35/35 PASS**) and `compile_applet` (**Build succeeded**).

