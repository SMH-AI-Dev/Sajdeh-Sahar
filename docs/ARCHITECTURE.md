# Architecture — Sajdeh Sahar (سجده سحر)

## 1. Overview
Single-module Kotlin + Jetpack Compose Android app following **MVVM + Unidirectional State Flow**:
- **`ui/`**: Compose screens, reusable editorial motifs (`SajdehMotifs.kt`), `PersianDatePickerDialog`, `ClockThemeRenderers` (20 compositions), theme (`Color.kt`, `Theme.kt`, `Type.kt` with 10 verified Persian fonts & lazy `SabaTypography`), and `SabaViewModel` (`AndroidViewModel`).
- **`domain/`**: Pure Kotlin engines with zero Android UI dependencies — `PersianCalendarEngine`, `PersianOccasions`, `PrayerTimesEngine`, `CitiesCatalog`, `DailyMessageRepository` (non-repeating cycle tracking), `ClockThemeCatalog` (20 specs), `PersonalAlarmLogic` (`ONCE`/`DAILY`/`WEEKDAYS`/`INTERVAL_DAYS`), `ReligiousLibraryCatalog` (9 verified HTTPS links), `DevotionalCatalog`.
- **`data/db/`**: Room database (`SabaDatabase`, name `sabavaqt.db`, **version 3**, `exportSchema = true`), non-destructive `MIGRATION_1_2` + `MIGRATION_2_3`, entities, and DAOs.
- **`data/prefs/`**: Jetpack DataStore (`saba_preferences`) via `SabaPreferencesStore`.
- **`data/repo/`**: `SabaRepository` mediating Room persistence and seed data.
- **`service/` & `widget/`**: `PersistentStatusService`, `AzanAlarmScheduler`, `PersonalAlarmScheduler`, `SabaNotificationHelper`, `SabaSystemReceiver` (`BOOT_COMPLETED`, `DATE_CHANGED`, `TIME_SET`, `TIMEZONE_CHANGED`, `MY_PACKAGE_REPLACED`), and compact/full/live-`TextClock` `AppWidgetProvider`s.

## 2. Database Schema & Safe Migration Policy
- **Database name:** `sabavaqt.db`
- **Schema export:** `ksp { arg("room.schemaLocation", "$projectDir/schemas") }` (`2.json` and `3.json` exported)
- **Destructive migrations:** Strictly prohibited (`fallbackToDestructiveMigration` removed in Phase 1-A).
- **Tables (v3):**
  1. `shift_templates` (`id`, `name`, `shortCode`, `startTime`, `endTime`, `durationMinutes`, `colorHex`, `iconKey`, `isBuiltIn`)
  2. `shift_assignments` (`isoDate` PK, `templateId` **indexed**, `note`)
  3. `user_events` (`id` PK, `isoDate` **indexed**, `title`, `timeText`, `note`, `colorHex`)
  4. `tasbih_items` (`id` PK, `arabicText`, `meaningFa`, `targetCount`, `currentCount`, `totalCompleted`)
  5. `personal_alarms` (`id` PK, `title`, `hour`, `minute`, `enabled` **indexed**, `repeatMode`, `repeatDaysMask`, `intervalDays`, `specificIsoDate`, `soundKey`, `vibrate`, `snoozeMinutes`, `gradualVolume`, `createdAtMillis`)
- **`MIGRATION_1_2`:** Creates `index_shift_assignments_templateId` and `index_user_events_isoDate` while preserving 100% of existing user rows.
- **`MIGRATION_2_3`:** Creates `personal_alarms` table and `index_personal_alarms_enabled` while preserving 100% of existing user rows.

## 3. Navigation Structure
- First-run gate in `MainActivity`: renders quiet background while `isPrefsLoaded == false`, shows `FirstRunOnboardingScreen` (City selection → Optional profile w/ interactive `PersianDatePickerDialog` & skip) when `!prefs.hasCompletedOnboarding`, then routes to the main `Scaffold`.
- Primary tabs (`MainTab`): `TODAY`, `CALENDAR`, `SHIFTS`, `TOOLS`, `ABOUT`.
- Secondary sub-screens (`ToolsSubScreen`) with `BackHandler`: `QIBLA`, `TASBIH`, `DEVOTIONAL`, `RELIGIOUS_LIBRARY`, `CLOCK_ALARMS`, `CLOCK_THEMES`, `PERSONAL_ALARMS`, `FONT_SETTINGS`, `PERMISSION_GUIDE`, `PROFILE`, `NOTIFICATIONS`, `SETTINGS`, `CONVERTER`.

## 4. City Catalog Scalability
`CityOption` carries `id`, `nameFa`, `nameAr`, `nameEn`, `provinceFa`, `countryFa`, `countryEn`, `aliases`, coordinates, and IANA `timeZoneId`. `CitiesCatalog` loads **2,394** offline GeoNames cities from `app/src/main/assets/cities.json`.

## 5. Verification Boundaries
- Unit & Robolectric tests run in the cloud Linux JVM environment (`@Config(sdk = [36])`, **35/35 PASS**).
- Physical Android emulator/ADB/hardware sensors/audio playback/AlarmManager wake-up/lock-screen rendering/battery settings are unavailable in this container and are explicitly tracked as `NOT_TESTED` in `AI_PROJECT_CONTROL/TEST_REPORT.md`.
