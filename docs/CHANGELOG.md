# Changelog — Sajdeh Sahar (سجده سحر)

## Reliability & Daily Productivity (`P-008`): Offline Backup/Restore, ICS & CSV Export, Full-Screen Alarm UI, Ringtone Picker & Calendar Reminders
- Added zero-permission Storage Access Framework **Backup & Export** screen (`ui/screens/BackupExportScreen.kt`, `domain/BackupAndExportEngine.kt`) supporting validated offline JSON backup/restore (with **Merge vs. Replace** modes and privacy switches to omit profile or shift notes), **RFC 5545 `.ics`** calendar export, **UTF-8 BOM `.csv`** Excel-friendly Persian export, and instant text sharing.
- Added lock-screen capable full-screen alarm screen (`service/AlarmRingingActivity.kt`) with gradual volume fade-in, looping vibration, pulsing Shamseh visual, and large accessible Snooze/Dismiss controls for both **Personal Alarms** and **Azan** alerts (safe Android 14+ `canUseFullScreenIntent` check + permission status card + in-app full-screen test preview button).
- Added real system ringtone picker (`RingtoneManager.ACTION_RINGTONE_PICKER`) for both Personal Alarms and Azan alerts with live preview and safe fallback to the bundled soft chime.
- Upgraded Room DB `v3 → v4` via non-destructive `MIGRATION_3_4` (`4.json` exported alongside `2.json` and `3.json`), extending `user_events` with `category`, `repeatYearlyJalali` (including leap-year Esfand 30 clamping), `reminderEnabled`, and `reminderMinutesBefore`. Added `CalendarEventLogic`, `EventReminderScheduler`, `ACTION_EVENT_ALARM` reschedule on boot/time/timezone/package replace, full add/edit event dialog, and a 30-day upcoming events list on `CalendarScreen`.
- Added `SabaDatabaseMigrationV4Test` and `SabaP008Test`; updated `SabaDatabaseMigrationTest` and `SabaDatabaseMigrationV3Test` to schema v4. Verified **40/40** tests PASS and clean `compile_applet` build.

## Feature Expansion (`P-007`): Profile Picker, Daily Message Cycle, 20 Clock Themes, 10 Verified Persian Fonts, Unlimited Alarms, Library & Permissions
- Added interactive `PersianDatePickerDialog` with Solar Hijri leap-year clamping and live Gregorian equivalent preview in both `FirstRunOnboardingScreen` and `ProfilePrivacyScreen`, plus explicit **Skip** gender chip.
- Upgraded `DailyMessageRepository` with deterministic non-repeating rotation tracking (`lastDailyMessageId`, `lastDailyMessageJdn`, `shownDailyMessageIds`, `dailyMessageCycleSeed`), exhaustion reshuffle without immediate boundary repeats, same-day restart stability, enable/disable toggle, and preferred display time controls.
- Built **20 genuinely distinct clock theme compositions** (`domain/ClockThemes.kt`, `ui/components/ClockThemeRenderers.kt`, `ui/screens/ClockSuiteScreen.kt`) with mini previews, full preview sheet, 12/24h, optional seconds (battery-aware 1s/15s ticker), Jalali/Hijri/next-prayer toggles, city vs. device TZ, and a native `TextClock` home-screen widget (`SajdehClockWidgetProvider`) with honest widget distinction notes.
- Audited and installed **10 full SIL OFL 1.1 Persian fonts** verified programmatically via TTF `cmap` for all 32 Persian letters and digits `۰..۹` (excluded `Readex Pro` for missing glyphs), added `FontSettingsScreen` with separate body/title pickers, layered font scaling (`0.85x..1.35x`) preserving Android system `fontScale`, and reset button. Fixed circular static initializer crash (`SabaTypography` made lazy).
- Upgraded Room DB `v2 → v3` via non-destructive `MIGRATION_2_3` (`personal_alarms` table, exported `3.json`, preserved `2.json`) and built **unlimited custom personal alarms** (`PersonalAlarmLogic`, `PersonalAlarmScheduler`, `PersonalAlarmsScreen`) with CRUD, duplicate, sound preview, `ONCE` (optional Persian date), `DAILY`, `WEEKDAYS`, `INTERVAL_DAYS`, snooze/dismiss notification actions, and `BOOT_COMPLETED`/`DATE_CHANGED`/`TIME_SET`/`TIMEZONE_CHANGED`/`MY_PACKAGE_REPLACED` rescheduling with exact-alarm fallback.
- Built `ReligiousLibraryScreen` (`کتابخانه و منابع مذهبی`) with 9 HTTP-200 verified HTTPS portals (retrieved `2026-12-29 UTC`) opening in the external browser and zero embedded copyrighted PDFs.
- Built `PermissionGuidanceScreen` with contextual pre-request explanations, live status badges, retry buttons, and optional manual battery optimization guidance (never auto-requests exemption). Defaulted `notifShowShiftNotesPublic = false` on public lock-screen notifications and widgets.
- Added `SabaDatabaseMigrationV3Test`, `SabaP007UnitTest`, and `SabaP007FontRobolectricTest`; updated `SabaDatabaseMigrationTest` to run full `v1 → v2 → v3` chain. Verified **35/35** tests PASS and clean `compile_applet` build.
- Added `docs/PRIVACY_AND_SECURITY.md`.

## Free Edition — Part 1 (`P-006`): Project Audit, City Database, Calendar Validation & First-Run Experience
- Added comprehensive offline GeoNames city database (`app/src/main/assets/cities.json`, CC BY 4.0): **2,394** cities (**2,171** Iran across 31 provinces, **178** Iraq across 19 governorates, **45** other across 29 countries; **16** marked religious destinations; 0 duplicate IDs; 0 invalid IANA time zones).
- Upgraded `CitiesCatalog` to load `assets/cities.json` with indexed FA/AR/EN/alias search, religious/country/province filters, `featuredPopularCities()`, and Haversine `nearestCity()` lookup (keeping a seed fallback for pure JVM tests).
- Upgraded `PrayerTimesEngine` with IANA/DST-aware `calculateForZone()`, `resolveOffsetHours()`, `currentLocalSeconds()`, `AsrMethod` (`SHAFI`/`HANAFI`), `PrayerAdjustments` (`-60..+60` min), and fixed the Shia vs. Sunni midnight calculation bug (Shia: Sunset→Fajr, Sunni: Sunset→Sunrise).
- Wired city-local IANA time zones across `SabaViewModel`, `AzanAlarmScheduler`, `SabaNotificationHelper`, `SajdehWidgetProviders`, `PersistentStatusService`, and `SabaSystemReceiver`.
- Persisted `asrMethod`, `adjustFajrMin`, `adjustDhuhrMin`, and `adjustMaghribMin` in `SabaPreferencesStore`.
- Added optional `ACCESS_COARSE_LOCATION` permission in `AndroidManifest.xml` solely for the user-triggered approximate city detection button (`LocationManager.getLastKnownLocation`) with full graceful fallback.
- Created reusable `CitySelectorPanel` (`ui/components/CityPickerComponents.kt`) and integrated it into both `FirstRunOnboardingScreen` (preserving `OptionalProfileOnboardingStep` per `DEC-007`) and `AppSettingsScreen` (modal bottom sheet replacing giant `FlowRow`, plus `AsrMethod`, minute adjustment steppers, Tabular Hijri disclaimer, and GeoNames attribution).
- Added `docs/PROJECT_AUDIT.md`, `docs/CITY_DATA_SOURCES.md`, `docs/CALENDAR_VALIDATION.md`, and `docs/UI_DESIGN_SYSTEM.md`.
- Added `SabaCityDatabaseValidationTest`, `SabaCalendarValidationTest`, and `SabaPrayerTimeZoneRegressionTest`.

## Phase 1-A — Product Foundation, Unique UI Redesign & First-Run Experience
- Established `AI_PROJECT_CONTROL/` permanent archive (`MASTER_PROMPT.md`, `ALL_PROMPTS.md`, `PROJECT_REQUIREMENTS.md`, `IMPLEMENTATION_STATUS.md`, `TEST_REPORT.md`, `DECISION_LOG.md`, `CHANGE_HISTORY.md`).
- Added root `PROJECT_REQUIREMENTS.md` and `docs/{PRODUCT_DESIGN,ARCHITECTURE,DATA_PRIVACY,CHANGELOG}.md`.
- Hardened Room persistence: removed `fallbackToDestructiveMigration`, enabled schema export (`app/schemas/`), bumped schema v1 → v2 with non-destructive `MIGRATION_1_2` adding indices on `shift_assignments(templateId)` and `user_events(isoDate)`.
- Extended `CitiesCatalog` with English/Arabic names, country labels, aliases, 4 added cities (`kashan`, `nishapur`, `medina`, `dubai`), and normalized multilingual `search()`.
- Added `FirstRunOnboardingScreen` (City Selection first without GPS → Optional Personal Profile with skip & privacy notice) and `isPrefsLoaded` anti-flash gating in `MainActivity`.
- Added `ProfilePrivacyScreen` (edit/save/delete local profile + opt-in birthday greeting) and `ClockAlarmsEntryScreen` (Phase 1-A entry point transparently flagging Phase 1-C scope).
- Added `DailyMessageRepository` (48 curated neutral offline Persian messages + respectful optional variants + deterministic JDN rotation + opt-in birthday greeting).
- Redesigned core screens (`TodayScreen`, `CalendarScreen`, `ShiftsScreen`, `ToolsHubScreen`) with warm ivory (`#FAF6EE`) / nocturnal emerald (`#071817`) / turquoise (`#0E7C76`) / aged gold (`#C59B48`) editorial aesthetic, custom Persian geometric motifs (`SajdehMotifs.kt`), hairline dividers, and `LocalReducedMotion` support.
- Preserved `AboutDeveloperScreen` cosmic motion-graphics showcase with the 9 exact developer lines.
- Added automated `SabaDatabaseMigrationTest` (Robolectric) and `SabaPhase1AUnitTest` (JVM).

## Pre-Phase 1-A Baseline
- **P-004:** Added offline bell chime (`sajdeh_soft_chime.wav`), pre-Azan & shift-start reminder alarms, sound modes, compact/full home screen widgets, `DevotionalCatalog`/`DevotionalScreen`, per-day shift notes, monthly shift text export, `SajdehSplashOverlay`, and Today brand header.
- **P-003:** Rebranded user-facing identity to **سجده سحر / Sajdeh Sahar — The Dawn of Devotion**.
- **P-002:** Screened 10 Persian/English app name candidates.
- **P-001:** Initial MVP with Jalali/Hijri/Gregorian calendar, Iranian/Islamic occasions, astronomical prayer times, Qibla compass, Tasbih, Room DB, DataStore, persistent foreground notification & lock-screen status, and permanent `AboutDeveloperScreen`.
