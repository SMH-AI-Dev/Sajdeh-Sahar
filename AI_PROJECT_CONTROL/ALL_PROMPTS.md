# SAJDEH SAHAR — COMPLETE PROMPT ARCHIVE (ALL_PROMPTS.md)

> Single source of truth for all project prompts received across the lifecycle of **سجده سحر (Sajdeh Sahar — The Dawn of Devotion)**. Earlier prompts are never shortened, rewritten, or deleted.

---

## Prompt ID: P-001
- **Phase / Section:** Initial Build (Foundation MVP)
- **Date Received:** 2026-12-28T14:02:04-08:00
- **Execution Status:** COMPLETED (superseded visually by P-005 Phase 1-A redesign; functional requirements preserved)
- **Verification Status:** PARTIALLY_VERIFIED (unit tests passed for calendar/prayer math; UI/device tests NOT_TESTED)
- **Related Files:** `STRUCTURED_PROMPT.md`, `DEVELOPER_ABOUT_PROFILE.md`, `app/src/main/java/com/example/...`

### Full Original Text
```text
اپ هایی مثل باد صبا و شمیم یاس و اذان گو و نمونه های شبیه به این اپ را بطور کامل بررسی کن با استفاده از ریپوهایی مثل REA و ریپوهای مشابه که کارشون بررسی کامل یک نرم افزار بطور کامل و مهندسی معکوس هر نرم افزار و ساخت ان هستن استفاده کن و یک اپ شبیه نمونه هایی که گفتم بساز قبل از هر کاری مواردی که گفتم و نمونه های بیشتر را کامل بررسی کن و این پرامپت را از اول با ساختار درست و کامل بساز ، پرامپت ساخته شده رادر یک فایل ذخیره کن و مراحل کارت بر اساس ان فایل باشد ، بعضی مواردی که برام مهم هست یکیش این اپ باید در گوشی در نوار اعلان و صفحه قفل و مابقی تنظیمات امکان اضافه شدن باشه ، در خود اپ ها قابلیت های زیادی وجود دارد و مواردی که برام مهمترن قابلیت اضافه کردن شیفت کاری و تنظیم ان با نمونه های ذخیره شده و امکان اضافه و حذف ، شیفت کاری امکان نمایش در نوار اعلان و صفحه قفل همراه با تاریخ و تاریخ قمری و اوقات شرعی و مابقی موارد وجود داشته باشه ، در ادامه مشخصات خودم را برای ساخت صفحه about برات میزارم ازت میخوام بطور دایمی در کل اپ هایی که میسازم بصورت خودکار ساخته و اضافه بشن و مشخصات دایمی ذخیره بشن ، یک صفحه About در برنامه ایجاد کن ، صفحه باید فوق العاده زیبا باشد ، دارای موشن گرافی ، یک متن زیبا و روحیه دهنده برای کاربرانی که به این صفحه مراجعه می کنند اضافه کن همچنین این متن باید با موشن گرافی ملایم باشد  ، 
در ادامه مشخصات را برای اضافه کردن در این صفحه برات میزارم ، قسمت مشخصات هر خط را در یک کادر جداگانه قرار بده و فونت و اندازه فونت رنگ های فونت ها مختلف باشد 


سید مهدی حسینی مهندس نرم افزار کامپیوتر و متخصص هوش مصنوعی    

       👤 Seyed Mehdi Hosseini
💻 Computer Software Engineer and AI specialist
📧 dev.smh.ai@gmail.com
📱 +98 902 491 2785
🤗 https://huggingface.co/SMH-DEV-AI/
💻 https://github.com/SMH-AI-Dev/   
💻www.linkedin.com/in/SMH-DEV-AI

💻💻
```

---

## Prompt ID: P-002
- **Phase / Section:** Brand Name Research
- **Date Received:** 2026-12-28T14:14:00-08:00
- **Execution Status:** COMPLETED
- **Verification Status:** PRELIMINARY_WEB_CHECK_ONLY (official trademark registry check remains manual action)

### Full Original Text
```text
لطفا 10 اسم پیشنهادی با فارسی و انگلیسی بده تا یکیش انتخاب کنم برای اپ و ضمننا این نام ها را از نظر ثبت حقوقی بررسی کن مشکلی نداشته باشن
```

---

## Prompt ID: P-003
- **Phase / Section:** Official Brand Selection & Rename
- **Date Received:** 2026-12-28T18:01:26-08:00
- **Execution Status:** COMPLETED
- **Verification Status:** VERIFIED_BUILD
- **Related Files:** `app/src/main/res/values/strings.xml`, `metadata.json`, `settings.gradle.kts`, `STRUCTURED_PROMPT.md`, `AboutDeveloperScreen.kt`

### Full Original Text
```text
عنوان فارسی اپ : سجده سحر ،
عنوان انگلیسی : The Dawn of Devotion ،
معرفی برند و وب‌سایت : سجده سحر Sajdeh Sahar ،
شعار انگلیسی : The Dawn of Devotion
```

---

## Prompt ID: P-004
- **Phase / Section:** Grill-Me Feature Upgrade (Widgets, Chime, Pre-Azan, Shift Notes/Export, Devotional, Splash)
- **Date Received:** 2026-12-28T18:07:49-08:00 (answers at 2026-12-28T18:08:48-08:00)
- **Execution Status:** COMPLETED
- **Verification Status:** IMPLEMENTED_BUILD_VERIFIED (runtime alarm/widget behavior NOT_TESTED on emulator)
- **Related Files:** `app/src/main/res/raw/sajdeh_soft_chime.wav`, `widget/SajdehWidgetProviders.kt`, `domain/DevotionalCatalog.kt`, `ui/screens/DevotionalScreen.kt`, `ui/components/SajdehSplashOverlay.kt`

### Full Original Text
```text
Grill me on this app to plan what to improve next
Answers:
- Priority upgrades: ادعیه روزانه، ذکر ایام هفته و قرآن کوتاه, ویجت صفحه اصلی با تاریخ و شیفت, هشدار قبل از شیفت و خروجی اشتراک گذاری, یادآور قبل از اذان و تنظیم صدای هشدار, صفحه آغازین متحرک با برند سجده سحر
- Shift scheduler: همه موارد: یادداشت روزانه، هشدار و اشتراک گذاری
- Home widgets: دو ویجت: افقی کوچک و کامل با اوقات شرعی
- Spiritual & Azan: ذکر ایام هفته، دعاهای منتخب و زنگ ملایم پیش از اذان
- Brand & Opening: افزودن هدر برند سجده سحر و صفحه خوشامدگویی کوتاه
```

---

## Prompt ID: P-005
- **Phase / Section:** SAJDEH SAHAR — PHASE 1-A (Product Foundation, Unique UI Redesign & First-Run Experience) + Permanent Project Control Protocol
- **Date Received:** 2026-12-28T19:13:39-08:00
- **Execution Status:** IN_PROGRESS
- **Verification Status:** IN_PROGRESS

### Full Original Text
```text
# SAJDEH SAHAR — PHASE 1-A

# PRODUCT FOUNDATION, UNIQUE UI REDESIGN & FIRST-RUN EXPERIENCE

Act as a principal Android product designer, senior Kotlin/Jetpack Compose architect, UX researcher, and accessibility engineer.

MANDATORY PRE-EXECUTION:
Before doing anything else, execute the PERMANENT PROJECT CONTROL PROTOCOL.

Archive this complete prompt in AI_PROJECT_CONTROL/ALL_PROMPTS.md.

Read all previous prompts and project requirements.

Reconcile this phase with the complete project instruction history.

Do not start implementation until the archive, requirements registry, and execution checklist are updated.

# PERMANENT PROJECT CONTROL PROTOCOL

# MANDATORY FOR EVERY PHASE AND EVERY PROMPT

You are working on an existing software project under continuous development.

This protocol applies to:
- The current prompt
- All previous prompts
- All future prompts
- Every implementation phase
- Every bug fix
- Every redesign
- Every technical change

These instructions are mandatory and must remain active throughout the project.

## 1. CENTRAL PROMPT ARCHIVE — SINGLE SOURCE OF TRUTH
Create and maintain this directory in the project root: AI_PROJECT_CONTROL/
Create these files:
- MASTER_PROMPT.md
- ALL_PROMPTS.md
- PROJECT_REQUIREMENTS.md
- IMPLEMENTATION_STATUS.md
- TEST_REPORT.md
- DECISION_LOG.md
- CHANGE_HISTORY.md

## 2. REQUIREMENT TRACEABILITY
PROJECT_REQUIREMENTS.md is the authoritative requirement registry with Unique ID, Source Prompt ID, Description, Priority, Implementation status (NOT_STARTED, IN_PROGRESS, IMPLEMENTED, TESTED, VERIFIED, BLOCKED, DEFERRED), Relevant source files, Acceptance criteria, Verification method, Test result.

## 3. PROMPT EXECUTION ORDER
Execute only the currently authorized phase. Do not automatically start later phases (Phase 1-B or Phase 1-C).

## 4. NO FALSE COMPLETION
Never declare a feature complete merely because code has been written. If a test cannot be executed, mark it NOT_TESTED and explain why.

## 5. DATABASE AND USER-DATA PROTECTION
Remove fallbackToDestructiveMigration(dropAllTables = true). Enable Room schema export. Add migration tests. Preserve all existing records. Create versioned migrations. Test upgrade from the current database version.

## 6. FUNCTIONAL ACCEPTANCE CRITERIA
Verify actual behavior rather than visual appearance.

## 7. UI/UX QUALITY CONTROL
Do not produce generic AI-generated interfaces. Avoid repetitive cards, repetitive layouts, unnecessary gradients, excessive glassmorphism, decorative elements without purpose, inconsistent typography, broken RTL layouts, generic dashboard templates.

## 8. PHASE COMPLETION GATE
Complete required reports and wait for explicit developer approval before starting the next phase.

## 9. CONTINUOUS CONSISTENCY CHECK
Compare ALL_PROMPTS.md, MASTER_PROMPT.md, PROJECT_REQUIREMENTS.md, IMPLEMENTATION_STATUS.md, TEST_REPORT.md, and actual source code.

## 10. FINAL RULE
Develop according to complete approved instruction history.

# PHASE 1-A SCOPE
Existing Android application: سجده سحر / Sajdeh Sahar — The Dawn of Devotion
applicationId: com.aistudio.sabavaqt.mhrkpt
namespace: com.example
Do NOT implement billing, Premium purchases, advertisements, or marketplace-specific SDKs in this phase.

1. Inspect before changing. Create/update PROJECT_REQUIREMENTS.md, docs/PRODUCT_DESIGN.md, docs/ARCHITECTURE.md, docs/DATA_PRIVACY.md, docs/CHANGELOG.md.
2. Competitor research as product reference only (BadeSaba, Shamim Yas, Azangoo). Unique design language for Sajdeh Sahar.
3. Substantial UI redesign: Persian geometric art, contemporary editorial design, astronomical/celestial visual language, elegant typography, restrained Islamic architectural motifs, deep emerald/turquoise/warm ivory/subtle gold, light & dark themes, asymmetric layouts, custom-drawn Compose components, reduced-motion support.
4. First-run onboarding: city selection first (search by Persian, Arabic, English, aliases, country/province labels, selected state, recent cities, manual path, NO mandatory GPS permission on launch). Designed to scale to Phase 1-B larger city DB.
5. Optional personal profile after city selection: display name, date of birth, gender (Male / Female / Prefer not to specify), skip allowed, local-only, privacy explanation, edit/delete allowed, no cloud account/login.
6. Daily human-centered message on Today screen: one daily Persian message, warm/natural/non-cliché/non-preachy, offline curated repository, non-repetitive, gender-neutral default and respectful non-stereotyped variants where specified, optional birthday greeting and opt-in birthday reminder.
7. Navigation & IA review keeping Today, Calendar, Work Shifts, Prayer & Islamic Tools, Clock & Alarms (discoverable entry point), and Settings/Personalization clear and uncrowded.
8. Persistence & Database safety: remove fallbackToDestructiveMigration(dropAllTables = true), enable Room schema export, add versioned migration foundation and automated migration tests preserving all existing records.
9. Implementation rules: Kotlin/Compose, MVVM, business logic outside Composables, local-first, no cloud/analytics/payments/ads, keep applicationId & signingConfigs intact.
10. Deliverables & completion gate: do NOT start Phase 1-B or Phase 1-C automatically.
```

---

## Prompt ID: P-006
- **Phase / Section:** SAJDEH SAHAR — FREE EDITION DEVELOPMENT, PART 1: PROJECT AUDIT, CITY DATABASE, CALENDAR VALIDATION & FIRST-RUN EXPERIENCE
- **Date Received:** 2026-12-28T19:30:05-08:00
- **Execution Status:** IN_PROGRESS
- **Verification Status:** NOT_STARTED

### Full Original Text
```text
# SAJDEH SAHAR — FREE EDITION DEVELOPMENT

## PART 1: PROJECT AUDIT, CITY DATABASE, CALENDAR VALIDATION & FIRST-RUN EXPERIENCE

MANDATORY PRE-EXECUTION:
Before doing anything else, execute the PERMANENT PROJECT CONTROL PROTOCOL.
Archive this complete prompt in AI_PROJECT_CONTROL/ALL_PROMPTS.md.
Read all previous prompts and project requirements.
Reconcile this phase with the complete project instruction history.
Do not start implementation until the archive, requirements registry, and execution checklist are updated.

# PERMANENT PROJECT CONTROL PROTOCOL
(Rules 1-10 remain active exactly as archived in P-005 and MASTER_PROMPT.md: Central Prompt Archive, Requirement Traceability, Prompt Execution Order, No False Completion, Database & User-Data Protection, Functional Acceptance Criteria, UI/UX Quality Control, Phase Completion Gate, Continuous Consistency Check, Final Rule.)

# PART 1 TECHNICAL SCOPE
Existing Android application:
- Persian name: سجده سحر
- English title: The Dawn of Devotion
- Searchable transliteration: Sajdeh Sahar
- Existing application ID: com.aistudio.sabavaqt.mhrkpt
- Existing namespace: com.example
Do not implement Premium billing, advertisements, or Premium feature gating in this part.

1. REQUIRED PROJECT INSPECTION:
   Inspect STRUCTURED_PROMPT.md, app/build.gradle.kts, app/src/main/AndroidManifest.xml, MainActivity.kt, domain/PersianCalendarEngine.kt, domain/PersianOccasions.kt, domain/CitiesCatalog.kt, domain/PrayerTimesEngine.kt, data/db/Entities.kt, data/db/Daos.kt, data/db/SabaDatabase.kt, data/prefs/SabaPreferencesStore.kt, data/repo/SabaRepository.kt, ui/SabaViewModel.kt, all existing Compose screens and theme files.
   Create or update: PROJECT_REQUIREMENTS.md, docs/PROJECT_AUDIT.md, docs/CITY_DATA_SOURCES.md, docs/CALENDAR_VALIDATION.md, docs/UI_DESIGN_SYSTEM.md.

2. COMPETITOR RESEARCH (reference only, never copy):
   Bad Saba, Shamim Yas, Azangoo, Persian Calendar (byagowi).
   Sources: https://www.azangoo.com/fa/app/, https://www.azangoo.com/fa/app/more, https://www.azangoo.com/fa/app/widgets, https://play.google.com/store/apps/details?id=com.byagowi.persiancalendar, https://github.com/persian-calendar/persian-calendar.
   Comparison matrix covering: calendar, prayer times, city database, adhan/reminders, widgets, clock themes, Qibla, Tasbih, personal events, daily content, offline support, customization, free/paid where verifiable. Label every cell: Verified from an official source / Reported by a third-party source / Historical/possibly outdated / Not verified.

3. CITY DATABASE — HIGH PRIORITY:
   Replace limited CitiesCatalog.kt with searchable offline city database.
   Required coverage:
   - Iran: all officially recognized Iranian cities (not only provincial capitals)
   - Iraq: all officially recognized Iraqi cities (not only major cities or governorate capitals)
   - Important religious cities outside Iran and Iraq: at minimum Mecca, Medina, Jerusalem, Damascus, Istanbul, Mashhad, Qom, Najaf, Karbala, Kufa, Kadhimayn, Samarra.
   Record structure: stable unique ID, Persian display name, Arabic display name where relevant, English/Latin display name, country, province/governorate, latitude, longitude, IANA time-zone ID, optional search aliases.
   Use java.time.ZoneId and daylight-saving rules (never store only fixed UTC offset).
   Document source URL, license, attribution, retrieval date, normalization/filtering. Do not invent coordinates, time zones, city names, or claim complete coverage unless source justifies it.
   Bundle locally in compact JSON or appropriate format; fast offline search for thousands of records; province/country filtering, recent cities, important religious destinations section, clear selected-city state.

4. FIRST-RUN ONBOARDING:
   1. Brief welcome screen.
   2. Searchable city selector.
   3. User selects a city.
   4. Explain city selection is needed for accurate prayer times and Qibla.
   5. Offer optional current-location detection as alternative (never force GPS).
   6. Confirm selected city.
   7. Continue to personal-profile step (Part 3; note: existing Phase 1-A optional local profile step retained per permanent requirement preservation rule).
   Manual selection works perfectly if location denied/skipped. Persist locally. Easy city change in Settings. Never show onboarding again on every launch.

5. CALENDAR VALIDATION:
   Audit PersianCalendarEngine.kt, PersianOccasions.kt, all date conversion call sites, Hijri offset handling, month boundaries, leap years, formatting, navigation, current-day calculations.
   Verify Solar Hijri leap years (1399, 1403, 1408), Esfand boundaries, Farvardin transitions, Gregorian conversions, round-trips, known historical/future dates.
   Document Hijri calculation method as calculated tabular/civil calendar with -2..+2 offset, distinct from local official moon-sighting.
   Automated tests for known conversions, leap-year boundaries, month-end transitions, Gregorian/Jalali round-trips, Hijri offset behavior, date navigation, time-zone changes, year transitions.

6. PRAYER-TIME LOCATION CORRECTNESS:
   Ensure calculation uses latitude, longitude, correct local date, correct IANA time zone (ZoneId), selected calculation method, selected Asr method (Shafi'i / Hanafi), and user minute adjustments.
   Do not hardcode UTC offsets. Verify Najaf, Karbala, Tehran, Berlin, Mecca. Add regression tests before modifying calculation logic.

7. UI DESIGN — NO GENERIC AI-GENERATED TEMPLATE PATTERNS:
   Screen-by-screen visual audit, design tokens, navigation/hierarchy, identify repetitive components to replace, implement and verify redesign foundations without repetitive cards/gradients/glassmorphism. Preserve accessibility, contrast, RTL, light/dark themes.

8. IMPLEMENTATION BOUNDARIES:
   Implement only Part 1 items. Do NOT implement multi-person shift profiles, Premium, billing, ads, paywalls, or subscription logic.

9. VERIFICATION:
   Run Gradle build, unit tests, calendar tests, city-data validation (duplicate IDs, coordinate bounds, IANA ZoneId validation), RTL checks, onboarding persistence tests, regression tests. Do not claim complete city coverage unless source justifies it. Update PROJECT_REQUIREMENTS.md, CHANGELOG.md, and all AI_PROJECT_CONTROL/ files. Stop after Part 1.
```

---

## Prompt ID: P-007
- **Phase / Section:** Personal Profile, Daily Message Rotation, 20 Clock Themes, 10 Verified Persian Fonts, Unlimited Custom Alarms, Religious Library & Permission/Battery Guidance
- **Date Received:** 2026-12-28T19:44:47-08:00
- **Execution Status:** IMPLEMENTED
- **Verification Status:** UNIT_AND_BUILD_VERIFIED (35/35 JVM & Robolectric tests PASS; device/emulator runtime UI, audio, AlarmManager wake-up, widgets & battery NOT_TESTED)

### Structured Scope Summary (verbatim source truncated after resumption)
```text
1. Personal Profile & First-Run Flow: Optional DOB (Persian calendar date picker + live Gregorian equivalent + range validation) and respectful Gender options (Male / Female / Prefer not to say / Skip). 100% local, editable/deletable, zero server transmission.
2. Daily Human-Centered Message: Curated offline Persian library with non-repeating rotation tracking last message ID, date, shown IDs set (exhaustion reshuffle without immediate back-to-back repeat), enable/disable toggle, and preferred display time.
3. Clock Module — 20 Original Themes: 20 genuinely distinct compositions (analog, Shamsa geometric, split-flap, typographic stack, night sky, solar horizon, dual TZ, OLED calm, prayer/calendar integrated), mini previews, full preview, 12/24h, optional seconds (ticks every 1s only when enabled), Jalali/Hijri/next-prayer toggles, city vs. device TZ, native TextClock home-screen widget with honest difference note.
4. Typography — 10 Verified Persian Fonts: Full SIL OFL 1.1 TTFs verified via cmap for all 32 Persian letters & digits ۰-۹ (Readex Pro excluded for missing glyphs), separate body/title pickers, global font scaling layered on Android fontScale, reset to default.
5. Unlimited Custom Alarm Clock: Room v2 -> v3 non-destructive MIGRATION_2_3 (personal_alarms table), CRUD + duplicate + preview sound + next occurrence, ONCE (optional Persian date), DAILY, WEEKDAYS, INTERVAL_DAYS, sound/vibrate/snooze/dismiss/gradual volume, reschedule on boot/date/time/timezone/MY_PACKAGE_REPLACED, graceful exact-alarm fallback.
6. Religious Books & External Resource Library (کتابخانه و منابع مذهبی): Zero copyrighted embedded books/PDFs; 9 curated HTTPS portals verified HTTP 200 on 2026-12-29 UTC opening in external browser.
7. Notifications, Lock Screen & Battery Experience: Contextual pre-request permission center (Notifications, Exact Alarms, Optional Location, non-intrusive Battery Optimization settings link), privacy default hiding personal shift notes on lock screen (notifShowShiftNotesPublic = false), never expose DOB publicly.
8. UI Quality, Testing & Documentation updates.
```

