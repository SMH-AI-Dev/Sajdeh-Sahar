# UI Design System — Sajdeh Sahar (سجده سحر)

**Updated:** 2026-12-29 UTC (Part 1 `P-006`)

---

## 1. Visual Direction & Brand Tokens

- **Identity:** Editorial Persian geometric sanctuary — calm, refined, readable, zero clutter, zero ad slots.
- **Typography:**
  - Display / Masthead: `LalezarFontFamily` (Persian), `PlayfairDisplayFontFamily` (English slogan `The Dawn of Devotion`).
  - Body / UI / Numerals: Project Material 3 typography scale with user-toggleable Persian/Latin digits via `PersianCalendarEngine.formatDigits(...)`.
- **Surfaces & Hairlines:** Subtle `0.8dp–0.9dp` hairline borders (`PersianHairlineFrame`, `ShamsehDivider`, `EditorialRowDivider`) replacing heavy nested shadows and repetitive filled cards.
- **Color System:** Centralized light/dark Material 3 `ColorScheme` in `ui/theme/Color.kt` and `ui/theme/Theme.kt`. No hardcoded hex colors in new Part 1 screens.

---

## 2. Navigation Hierarchy

- **Top-Level Bottom Tabs (`MainTab`):** `امروز` (Today), `تقویم` (Calendar), `شیفت‌ها` (Shifts), `ابزارها` (Tools), `درباره` (About).
- **First-Run Onboarding Flow:**
  1. **Step 1 — Welcome & City Selection (`CitySelectorPanel`)**: Explains offline city need → FA/AR/EN/alias search → optional one-tap coarse location detection → religious destinations strip → recent cities → country & province filter chips → clear confirmation box showing selected city, province/country, and IANA time zone ID & offset.
  2. **Step 2 — Optional Local Profile (`OptionalProfileOnboardingStep`, preserved per `DEC-007`)**: Completely skippable, 100% local, privacy statement prominent.
- **Settings City Picker Replacement:**
  - **Before:** Inline `FlowRow` rendering every filtered city as a `FilterChip` (unusable at 2,394 cities).
  - **After:** Compact summary card showing current city + province/country + IANA time zone, with a `48.dp` button opening a `ModalBottomSheet` hosting the reusable `CitySelectorPanel` (`LazyColumn`-backed, capped display list, instant search).

---

## 3. Accessibility, RTL & Motion Rules

- **RTL-First:** `android:supportsRtl="true"`, Persian-first copy, `Icons.AutoMirrored` directional icons.
- **Touch Targets:** All buttons, chips, and icon controls (`+`/`-` minute steppers, clear search, back buttons) enforce minimum `48.dp` interactive targets.
- **Content Descriptions & TestTags:** Meaningful Persian `contentDescription` on interactive icons and `snake_case` `Modifier.testTag(...)` on primary inputs/actions (`city_search_input`, `city_detect_location_button`, `filter_religious_chip`, `settings_change_city_button`, `onboarding_city_continue`).
- **Reduced Motion:** Transitions respect `LocalReducedMotion.current`.
- **Light & Dark Mode:** All Part 1 components rely exclusively on `MaterialTheme.colorScheme` tokens.
