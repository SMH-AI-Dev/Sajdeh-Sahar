# SAJDEH SAHAR — IMPLEMENTATION STATUS

- **Current Authorized Phase:** `P-009` — 10 Custom Notification Shade Themes, Lock-Screen & Pull-Down Shift Display, 6-Step Onboarding w/ `1361-09-24` Default Birthdate, 20 Rotating Shift Presets, Calendar Shift Toggle & Birthday Countdown
- **Status:** IMPLEMENTATION COMPLETE (All JVM & Robolectric unit tests PASS incl. `SabaP009Test`; `compile_applet` succeeded; device/emulator shade/UI visual QA `NOT_TESTED`)
- **Last Updated:** 2026-12-28T21:27:00-08:00
- **Preserved Constraints:** `applicationId`, `namespace`, `signingConfigs`, `AboutDeveloperScreen.kt` (9 exact lines), zero ads/billing/paywalls, zero destructive migrations, zero prohibited `SYSTEM_ALERT_WINDOW` or `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` permissions.

## `P-009` Checklist
- [x] `NotificationThemesCatalog` (10 distinct color & badge styles) + custom `RemoteViews` layouts (`notif_sajdeh_compact.xml`, `notif_sajdeh_expanded.xml`) and 30 dedicated drawables rendering Jalali/Hijri/Gregorian dates, today's work shift pill & hours, and 6-column prayer strip in the pull-down notification shade and lock screen (protecting personal shift notes unless `notifShowShiftNotesPublic = true`).
- [x] Live `LockScreenPreviewCard` + `NotificationThemePickerSection` in `NotificationSettingsScreen` and Onboarding Step 4; `AzanAlarmScheduler` & `AppSettingsScreen` expanded to all 5 Azan times (`صبح، ظهر، عصر، مغرب، عشاء`).
- [x] 6-step `FirstRunOnboardingScreen` (`1/6` auto/manual city horizon, `2/6` city date/time/Hijri verification, `3/6` 5 visual Azan sky cards, `4/6` notification permission + 10-theme picker + skip, `5/6` device model/Android version & Play-compliant reliability settings + skip, `6/6` optional profile with pre-populated default birthdate `چهارشنبه ۲۴ آذر ۱۳۶۱` / `1361-09-24`, Skip & Delete).
- [x] `ShiftPresetsCatalog` (20 standard rotating shift presets + birthday countdown math), `ShiftsScreen` (`نمایش شیفت کاری در تقویم` toggle, `روز/ماه/سال` start date selector, 20 radio presets), `CalendarScreen` shift badge visibility toggle + Birthday Countdown banner, and `TodayScreen` 8-prayer view + Birthday Countdown card.
- [x] Execute `./gradlew :app:testDebugUnitTest` and `compile_applet` (**PASS**).
- [x] Update `AI_PROJECT_CONTROL/` with honest `NOT_TESTED` visual/emulator QA notes.
