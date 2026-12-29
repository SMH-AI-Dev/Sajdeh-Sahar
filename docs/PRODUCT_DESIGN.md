# Product Design — Sajdeh Sahar (سجده سحر)

**The Dawn of Devotion**

## 1. Visual Direction
Sajdeh Sahar replaces repetitive rounded-card stacking with an **editorial Persian geometric & astronomical** aesthetic inspired by classical Iranian astrolabes, illuminated manuscripts, and warm parchment printing:

| Token | Light Mode (Warm Ivory) | Dark Mode (Nocturnal Emerald) | Role |
|---|---|---|---|
| Background | `#FAF6EE` | `#071817` | Primary canvas |
| Surface | `#FFFDF9` | `#0E2423` | Hairline-framed panels |
| Surface Variant | `#F3EDE0` | `#15302E` | Subtle tinted bands |
| Primary | `#0E7C76` | `#28B8AC` | Persian turquoise accents & actions |
| Secondary | `#C59B48` | `#E3BE6F` | Subtle aged gold motifs & highlights |
| Outline | `#DDD4C3` | `#254240` | Restrained 0.8dp editorial hairlines |
| Error / Holiday | `#B53B46` | `#E8828B` | Official holidays & destructive actions |

*Note:* The `AboutDeveloperScreen` retains its bespoke cosmic motion-graphics showcase per project decision `DEC-003`.

## 2. Custom Persian Motifs (`SajdehMotifs.kt`)
- **`ShamsehDivider`**: Hairline rule accented by a custom-drawn 8-point (16-vertex) Persian Shamseh star.
- **`AstrolabeArcHeader`**: Semi-circular celestial arc tracking real-time progress toward the next prayer time.
- **`EditorialSectionHeader`**: Gold vertical bar typographic header removing boxed section clutter.
- **`PersianHairlineFrame`**: Low-noise, shadow-free hairline-bordered frame with restrained `14dp` radius.
- **`PersianBadgeTag`**: Subtle bordered label tag for themes, statuses, and roadmap indicators.

## 3. Typography & RTL Shaping
- Local bundled fonts in `res/font/` (zero runtime downloads): `Vazirmatn` (UI body/headers), `Lalezar` (display titles & hero day number), `Amiri` (Hijri/Arabic dhikr), `JetBrains Mono` (live clock & countdowns), `Playfair Display` & `Outfit` (brand tagline).
- Full RTL layout direction enforced at root via `LocalLayoutDirection provides LayoutDirection.Rtl`.

## 4. Motion & Accessibility
- **`LocalReducedMotion`** reads `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` and disables/shortens splash rotation, arc springs, crossfades, and calendar month transitions.
- Minimum 48dp touch targets preserved on interactive controls.
- Clear `contentDescription` and `Modifier.testTag(...)` identifiers on primary actions.

## 5. First-Run Onboarding UX
1. **Step 1 — City Selection:** Offline multilingual search (`FA` / `AR` / `EN` / aliases / province / country), recent cities chips, explicit selected horizon banner, **zero GPS prompt on launch**.
2. **Step 2 — Optional Personal Profile:** Display name, Jalali birth date, gender (`آقا` / `خانم` / `ترجیح می‌دهم نگویم`), opt-in birthday greeting toggle, clear local-only privacy notice, **Skip** always visible.

## 6. Reference Study (Original Implementation — Zero Copying)
| Reference App | Strength Observed | Sajdeh Sahar Phase 1-A Approach |
|---|---|---|
| BadeSaba | Comprehensive Jalali/Hijri/Gregorian calendar & occasions | Editorial open-grid calendar with inline work-shift badges & reduced-motion transitions |
| Shamim Yas | Calm spiritual tone & devotional focus | Curated offline human-centered Persian daily messages + 7-day dhikrs & short surahs |
| Azangoo | Reliable horizon-based prayer countdown & lock-screen visibility | Astrolabe prayer-arc hero, hairline timetable, configurable lock-screen preview & persistent notification |
