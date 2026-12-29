# Privacy & Security — Sajdeh Sahar (سجده سحر)

> Last Updated: 2026-12-28 (aligned with `P-007`, complementing `docs/DATA_PRIVACY.md`)

## 1. Zero-Server / Local-First Guarantee
- All user data—including work shifts, shift templates, personal notes, events, tasbih counts, city selection, optional display name, optional date of birth, optional gender, daily message cycle state, clock theme, font preferences, and unlimited personal alarms—stays **100% local** in Room (`sabavaqt.db`, v3) and Jetpack DataStore (`saba_preferences`).
- There is **no cloud backend, account creation, analytics SDK, ad SDK, or billing SDK**.

## 2. Personal Profile & Respectful Language
- Date of birth and gender are **strictly optional** with clear **Skip**, **Edit**, and **Delete** controls.
- Gender is used only for respectful phrasing on a handful of curated messages—never for stereotypes, profiling, or demographic claims.
- Date of birth is validated locally (Solar Hijri range `1300..1450`, leap-year clamped) and is **never shown in public notifications or widgets**.

## 3. Lock-Screen & Widget Privacy Defaults
- `notifShowShiftNotesPublic` defaults to **`false`**: personal shift notes are excluded from public lock-screen notifications and keyguard/home-screen widgets unless the user explicitly enables it.
- Personal alarm notifications use `NotificationCompat.VISIBILITY_PRIVATE`.

## 4. Permissions & Battery Guidance
- **Notifications (`POST_NOTIFICATIONS`):** Explained contextually before requesting (Android 13+).
- **Exact Alarms (`SCHEDULE_EXACT_ALARM`):** Checked via `AlarmManager.canScheduleExactAlarms()`; gracefully falls back to `setAndAllowWhileIdle` if revoked.
- **Approximate Location (`ACCESS_COARSE_LOCATION`):** Strictly optional and user-triggered; full offline city selection (2,394 cities) works without it.
- **Battery Optimization:** The app **never** automatically requests `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`. It only provides an optional link opening Android's system settings screen with a transparent explanation.

## 5. Copyright & External Resources
- `ReligiousLibraryCatalog` stores **no** copyrighted full books or embedded PDFs.
- All 9 external links use verified `https://` URLs (HTTP 200 verified `2026-12-29 UTC`) and launch exclusively in the user's external browser (`Intent.ACTION_VIEW`).

## 6. Database Durability
- `fallbackToDestructiveMigration` is prohibited.
- Exported schemas `2.json` and `3.json` live in `app/schemas/com.example.data.db.SabaDatabase/`.
- Automated Robolectric tests verify non-destructive `v1 → v2 → v3` and `v2 → v3` upgrades.
