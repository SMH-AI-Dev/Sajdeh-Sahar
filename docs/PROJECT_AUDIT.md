# Project Audit — Sajdeh Sahar (سجده سحر) Free Edition Part 1

**Audit Date:** 2026-12-29 UTC
**Scope:** Part 1 (`P-006`) — Codebase inspection, prayer-time / timezone / calendar audit, city database assessment, and competitor feature comparison.

---

## 1. Existing Architecture Summary

- **Package & Build:** `namespace = "com.example"`, `applicationId = "com.aistudio.sabavaqt.mhrkpt"` (fixed), `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`, Kotlin + Jetpack Compose + Material 3.
- **Persistence:**
  - **Room v2 (`SabaDatabase`)**: non-destructive `MIGRATION_1_2` creating `index_shift_assignments_templateId` and `index_user_events_isoDate`. Exported schema at `app/schemas/com.example.data.db.SabaDatabase/2.json`. No `fallbackToDestructiveMigration`.
  - **DataStore (`SabaPreferencesStore`)**: stores city ID, onboarding flag, recent cities, optional local profile (Phase 1-A, preserved per `DEC-007`), calculation method, Asr method (added Part 1), minute adjustments (added Part 1), Hijri offset, digits, theme, notifications, alarms, and shift reminder preferences.
- **Background & Widgets:**
  - `PersistentStatusService` (`specialUse` foreground service for notification bar / lock screen status).
  - `AzanAlarmScheduler` + `SabaSystemReceiver` (`AlarmManager`, boot/time/timezone change receivers).
  - `SajdehCompactWidgetProvider` and `SajdehFullWidgetProvider`.
- **UI & Branding:**
  - Editorial Persian geometric design (`SajdehMotifs.kt`, `Color.kt`, `Theme.kt`, `SajdehSplashOverlay.kt`).
  - `AboutDeveloperScreen.kt` cosmic motion-graphics showcase with 9 exact developer lines (preserved).
  - No ads, billing, paywalls, or cloud analytics SDKs.

---

## 2. Real Issues Identified & Resolved in Part 1

| # | Area | Finding Before Part 1 | Resolution Applied in Part 1 |
|---|------|-----------------------|------------------------------|
| 1 | **City Database** | Hardcoded 42-city list with fixed `timeZoneHours: Double` offsets (no DST rules, small coverage). | Replaced with offline `app/src/main/assets/cities.json` (**2,394** GeoNames records, CC BY 4.0) using IANA `timeZoneId`, indexed FA/AR/EN/alias search, country/province filters, religious destination flags, and Haversine `nearestCity()`. |
| 2 | **Shia vs. Sunni Midnight Bug** | `PrayerTimesEngine.calculate()` had an **identical branch** for both Shia and Sunni midnight (`(fajr + 1440 - sunset) % 1440`). | Fixed: Shia midnight = midpoint `Sunset → Fajr`; Sunni midnight = midpoint `Sunset → Sunrise`. |
| 3 | **Asr Method & Adjustments** | `PrayerTimesEngine.calculate()` lacked `AsrMethod` (Shafi vs. Hanafi) and per-prayer user minute adjustments. | Added `AsrMethod` (`SHAFI` = 1.0, `HANAFI` = 2.0) and `PrayerAdjustments` (clamped `-60..+60` min), persisted in DataStore and exposed in `AppSettingsScreen`. |
| 4 | **Device vs. City Time Zone** | `SabaViewModel`, `AzanAlarmScheduler`, `SabaNotificationHelper`, `SajdehWidgetProviders`, `PersistentStatusService`, and `SabaSystemReceiver` called `PersianCalendarEngine.todayJdn()` and `Calendar.getInstance()` in the **device's local timezone** rather than the selected city's IANA timezone. | Wired `TimeZone.getTimeZone(city.timeZoneId)` and `PrayerTimesEngine.calculateForZone(...)` + `currentLocalSeconds(city.timeZoneId)` across all 6 call sites. Alarms now fire at the exact instant of the selected city's prayer time even when traveling abroad. |
| 5 | **Settings City Picker Scalability** | `AppSettingsScreen` rendered every filtered city as a `FilterChip` inside a `FlowRow`, which would lag severely with 2,394 cities. | Replaced with a summary card + `ModalBottomSheet` hosting the reusable `CitySelectorPanel` backed by a `LazyColumn` (capped display list + instant indexed search). |
| 6 | **Location Permission** | No optional coarse-location alternative existed in onboarding/settings. | Added `ACCESS_COARSE_LOCATION` strictly for the user-initiated "تشخیص تقریبی شهر (اختیاری)" button via `LocationManager.getLastKnownLocation`. Never requested on launch; full offline manual selection always available. |

---

## 3. Known Limitations Remaining After Part 1

- **High-Latitude Prayer Times:** Polar / extreme high-latitude cities (> ~48.5° in midsummer) still clamp `cos(HA)` to `[-1.0, 1.0]` without selectable high-latitude rules (Angle-Based / One-Seventh / Middle-of-Night). Documented for a future phase.
- **Hijri Moon Sighting:** Uses Civil/Tabular calculation with user `-2..+2` offset, not country-specific observed crescent tables.
- **Coarse Location Freshness:** Uses `LocationManager.getLastKnownLocation(...)` rather than requesting an active fused location fix (to avoid Google Play Services dependency). On a fresh device with no cached fix, it gracefully falls back to manual selection.
- **Physical Device Verification:** Not performed in this cloud container (no emulator / ADB / physical sensors).

---

## 4. Competitor Comparison Matrix (Free vs. Reference Apps)

Verification labels strictly follow the Part 1 honesty standard:
- **Verified from an official source**
- **Reported by a third-party source**
- **Historical/possibly outdated**
- **Not verified**

| Capability | Bad Saba (باد صبا) | Shamim Yas (شمیم یاس) | Azangoo (اذان‌گو) | Persian Calendar (OSS) | Sajdeh Sahar (Part 1) |
|---|---|---|---|---|---|
| Offline Solar Hijri / Hijri / Gregorian calendar | Reported by a third-party source | Reported by a third-party source | Verified from an official source (`azangoo.com/fa/app`) | Verified from an official source (`github.com/persian-calendar/persian-calendar`) | Implemented (Borkowski Solar Hijri + Tabular Hijri + Gregorian) |
| Offline city database & prayer times | Reported by a third-party source | Not verified (full count) | Verified from an official source (`azangoo.com/fa/app`) | Verified from an official source (`github.com/persian-calendar/persian-calendar`) | Implemented (**2,394** GeoNames cities, IANA TZ) |
| DST / IANA time zone handling | Not verified | Not verified | Not verified | Verified from an official source | Implemented (`java.util.TimeZone` IANA on API 24+) |
| Asr Shafi/Hanafi & minute adjustments | Not verified | Not verified | Not verified | Verified from an official source | Implemented |
| Work-shift calendar & templates | Reported by a third-party source | Not verified | Not verified | Not verified | Implemented (single-user Room v2, preserved) |
| Persistent notification / lock screen | Reported by a third-party source | Not verified | Not verified | Verified from an official source | Implemented (device test `NOT_TESTED`) |
| Exact Free vs. Paid feature boundary | **Not verified** (official pricing page not confirmed in session) | **Not verified** (official pricing page not confirmed in session) | **Not verified** (free app documented, in-app items not confirmed) | Verified from an official source (GPLv3 open-source, free, no ads) | Free, zero ads, zero billing, zero paywalls |

*Note:* Multi-person shift profiles, Premium, billing, and subscription features are **out of scope** for Part 1 (`P-006`).
