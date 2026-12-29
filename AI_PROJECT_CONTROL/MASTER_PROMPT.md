# SAJDEH SAHAR — MASTER PROMPT (PERMANENT PROJECT RULES)

## 1. Project Identity
- **Persian Name:** سجده سحر
- **English Title / Slogan:** Sajdeh Sahar — The Dawn of Devotion
- **Application ID:** `com.aistudio.sabavaqt.mhrkpt` (FIXED — never modify)
- **Namespace:** `com.example` (FIXED — never modify)
- **Developer:** Seyed Mehdi Hosseini (سید مهدی حسینی — مهندس نرم‌افزار کامپیوتر و متخصص هوش مصنوعی)
- **Permanent Developer About Profile:** Preserved in `DEVELOPER_ABOUT_PROFILE.md` and `app/src/main/java/com/example/ui/about/DeveloperProfile.kt`.

## 2. Architecture Principles
- Kotlin + Jetpack Compose + Material Design 3 + RTL-first layout.
- Strict MVVM + Repository pattern (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`).
- Business logic strictly outside Composables.
- Offline-first & local-first persistence:
  - Room Database for structured persistent user data.
  - DataStore Preferences for client-side settings, onboarding state, recent cities, and optional local profile.
- No mandatory login, no cloud account requirement, no unnecessary external SDKs.

## 3. Data Preservation & Database Safety Rules
- **NEVER** use `fallbackToDestructiveMigration(dropAllTables = true)` or any destructive shortcut.
- Room schema export (`exportSchema = true` with `ksp { arg("room.schemaLocation", ...) }`) MUST stay enabled.
- Every schema change requires a versioned `Migration` preserving all existing records and a real automated migration test.
- Preserve existing `shift_templates`, `shift_assignments`, `user_events`, and `tasbih_items` records across upgrades.

## 4. Privacy & Security Rules
- Do NOT demand GPS permission on first run or block city selection on location access.
- Optional personal profile data (display name, birthday, gender) stays 100% local on device and must never be transmitted or used for ad targeting.
- Provide clear privacy explanations and allow editing/deleting all personal profile data.
- Minimal permissions only (`POST_NOTIFICATIONS`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE`, `RECEIVE_BOOT_COMPLETED`, `VIBRATE`, `SCHEDULE_EXACT_ALARM`).
- No hardcoded API keys or secrets.
- No ads, no payment/billing SDKs, no marketplace SDKs in Phase 1-A.

## 5. UI/UX & Brand Design Principles
- Recognizable editorial + Persian geometric + celestial visual language built specifically for **سجده سحر (Sajdeh Sahar)**.
- Avoid generic AI-generated UI: no repetitive identical rounded cards everywhere, no excessive gradients, no gratuitous glassmorphism, no clutter.
- Harmonious warm ivory (`#FAF6EE`) light mode, deep nocturnal emerald (`#071817`) dark mode, refined turquoise (`#0E7C76`), subtle aged gold (`#C59B48`).
- Full RTL Persian shaping with bundled local Google Fonts (`Vazirmatn`, `Lalezar`, `Amiri`, `JetBrains Mono`, `Playfair Display`, `Space Grotesk`, `Outfit`).
- Enforce 48dp minimum touch targets, semantic content descriptions, accessible contrast, and Android reduced-motion support.

## 6. Testing & Verification Rules
- Never declare a requirement `VERIFIED` without executed tests confirming acceptance criteria.
- Distinguish clearly between `IMPLEMENTED`, `TESTED`, `VERIFIED`, `NOT_TESTED`, `BLOCKED`, and `DEFERRED`.
- Use Robolectric (pinned to `@Config(sdk = [36])`) and JUnit for JVM verification. No emulator/ADB instrumented tests.
- Run a real Gradle build (`compile_applet`) after code changes.

## 7. Phase Execution & Project Control Rules
- Maintain `AI_PROJECT_CONTROL/` permanently across every phase.
- Archive every received prompt verbatim in `ALL_PROMPTS.md` before implementation.
- Execute ONLY the currently authorized phase; do not start later phases (Phase 1-B, Phase 1-C, etc.) without explicit developer approval.
- Record every conflict/architectural choice in `DECISION_LOG.md` and every phase outcome in `IMPLEMENTATION_STATUS.md`, `TEST_REPORT.md`, and `CHANGE_HISTORY.md`.
- Preserve `signingConfigs` and `signingConfig` assignments in `app/build.gradle.kts` untouched.
