# Data & Privacy Policy — Sajdeh Sahar (سجده سحر)

## 1. Local-First Principle
Sajdeh Sahar operates **100% locally on the user's device**. There is no backend server, no cloud sync, no login, no analytics SDK, no advertising SDK, and no billing or marketplace SDK in Phase 1-A.

## 2. Optional Personal Profile Fields
All personal profile fields are **strictly optional** and stored solely in local DataStore (`saba_preferences`):

| Field | Purpose | Required? | Editable/Deletable? |
|---|---|---|---|
| Display Name | Warm optional greeting in daily message & birthday wish | No | Yes (Profile & Privacy screen) |
| Jalali Birth Date | Optional local birthday greeting on Today screen (only when opt-in switch is enabled) | No | Yes |
| Gender (`آقا` / `خانم` / `ترجیح می‌دهم نگویم`) | Optional respectful tone variety in curated offline daily messages (neutral default) | No | Yes |
| Birthday Greeting Opt-In | Explicit user toggle controlling whether the birthday greeting appears | No (defaults `false`) | Yes |

Users can skip onboarding profile entry completely and can delete all personal profile fields in one confirmation step from **ابزارها ← پروفایل و حریم خصوصی**.

## 3. Location & GPS Policy
- First-run onboarding **never requests GPS or location permissions**.
- Users select their city manually via offline search (`FA` / `AR` / `EN` / aliases).

## 4. Permissions & Hardware Minimalism
- **No broad storage permissions** (`READ_EXTERNAL_STORAGE`, `READ_MEDIA_IMAGES`, etc.).
- **Notification permission (`POST_NOTIFICATIONS`)** is requested only when the user explicitly toggles persistent notifications on Android 13+.
- Compass/Qibla screen reads device orientation sensors only while the screen is open.

## 5. Data Durability
Room database migrations are strictly non-destructive (`fallbackToDestructiveMigration` removed). User work shifts, templates, personal events, and tasbih counters are preserved across schema updates.
