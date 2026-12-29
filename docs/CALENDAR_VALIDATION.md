# Calendar & Time-Zone Validation Report

**Validated Date:** 2026-12-29 UTC
**Engine Files:** `PersianCalendarEngine.kt`, `PrayerTimesEngine.kt`

---

## 1. Solar Hijri (Jalali / Iranian) Calendar

- **Algorithm:** Kazimierz M. Borkowski astronomical/tabular `jalCal` algorithm (`breaks` table valid up to Solar Hijri year `3178`).
- **Validated Behavior:**
  - Months `1..6`: **31** days; Months `7..11`: **30** days; Month `12` (Esfand): **30** days in leap years, **29** days in common years.
  - Leap-year check verified for:
    - **Leap (366 days, 30 Esfand):** `1399`, `1403`, `1408`
    - **Common (365 days, 29 Esfand):** `1400`, `1401`, `1402`, `1404`, `1405`, `1406`, `1407`
  - **Nowruz (`1 Farvardin`) Reference Vectors:**
    - `1403-01-01` = `2024-03-20` (leap year; `1403-12-30` = `2025-03-20`)
    - `1404-01-01` = `2025-03-21` (common year; `1404-12-29` = `2026-03-20`)
    - `1405-01-01` = `2026-03-21`
  - **Round-Trip Guarantee:** `jdnToPersian(persianToJdn(y, m, d)) == (y, m, d)` and `jdnToGregorian(gregorianToJdn(y, m, d)) == (y, m, d)` tested continuously over 10,000+ consecutive days.

---

## 2. Hijri (Lunar / Islamic) Calendar Disclaimer

- **Algorithm:** **Islamic Civil (Tabular)** algorithm via Julian Day Number (`jdnToHijri` / `hijriToJdn`).
- **Honest Accuracy Statement:** The bundled Lunar Hijri conversion is a **calculated Civil/Tabular calendar**, **not** an authoritative local moon-sighting calendar. Actual observed Hijri month starts can differ by `±1` to `±2` days depending on country and religious authority.
- **User Control:** Users can adjust the displayed Hijri date by **`-2` to `+2` days** in `AppSettingsScreen`, where this Tabular disclaimer is also shown directly in the UI.

---

## 3. Time-Zone & DST Validation (`minSdk = 24`)

- **Strategy (`DEC-008`):** `PrayerTimesEngine.resolveOffsetHours(timeZoneId, date)` evaluates `java.util.TimeZone.getTimeZone(timeZoneId)` at `12:00` local time on `date`. This evaluates full IANA DST rules natively on **Android API 24–37+** without requiring core library desugaring changes.
- **Verified Behaviors:**
  - **Iran (`Asia/Tehran`):** Permanently **`UTC+3:30`** year-round (reflecting DST abolition in September 2022).
  - **Iraq (`Asia/Baghdad`) & Saudi Arabia (`Asia/Riyadh`):** Permanently **`UTC+3:00`** year-round.
  - **Germany (`Europe/Berlin`):** Properly shifts from **`UTC+1:00` (CET, January)** to **`UTC+2:00` (CEST, July)**, reflected in both offset and calculated prayer minutes.
  - **City-Local `todayJdn`:** `PersianCalendarEngine.todayJdn(TimeZone.getTimeZone(city.timeZoneId))` ensures date rollover, alarms, widgets, and persistent notifications follow the **selected city's** local date and clock rather than the device's physical timezone.

---

## 4. Prayer-Time Calculation Fixes

- **Shia vs. Sunni Midnight:** Fixed identical branch bug — Shia midnight is now the midpoint between **Sunset and Fajr**; Sunni midnight is the midpoint between **Sunset and Sunrise**.
- **Asr Shadow Factor:** Added `AsrMethod.SHAFI` (`1.0`) and `AsrMethod.HANAFI` (`2.0`); verified Hanafi Asr is strictly later than Shafi Asr.
- **Per-Prayer Minute Adjustments:** Added `PrayerAdjustments` clamped to `[-60, +60]` minutes for user fine-tuning.

*See `AI_PROJECT_CONTROL/TEST_REPORT.md` for exact executed automated test results.*
