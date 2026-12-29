# SAJDEH SAHAR — TEST REPORT

> Only actually executed tests are recorded as PASS/FAIL. Anything requiring an Android emulator/device or ADB is transparently marked `NOT_TESTED`.

## Automated Builds & Tests Executed — `P-007` (2026-12-28)
| Test Suite / Check | Environment | Command | Result | Notes |
|---|---|---|---|---|
| Full Unit & Robolectric Suite | JVM / Robolectric (`sdk = 36`) | `./gradlew :app:testDebugUnitTest` | **PASS** (35/35, 0 failures, 0 errors, 0 skipped) | `BUILD SUCCESSFUL in 22s` (after fixing circular init bug caught on first run!) |
| `SabaDatabaseMigrationV3Test` (1 test) | Robolectric (`sdk = 36`) | `:app:testDebugUnitTest` | PASS | Authentic v2→v3 non-destructive migration preserving shifts + 35 unlimited alarms CRUD (insert/update/delete) |
| `SabaDatabaseMigrationTest` (1 test) | Robolectric (`sdk = 36`) | `:app:testDebugUnitTest` | PASS | Full chain v1→v2→v3 preserving all 4 original tables + all 3 indices (`index_personal_alarms_enabled`) |
| `SabaP007UnitTest` (6 tests) | JVM (JUnit) | `:app:testDebugUnitTest` | PASS | Full 48-msg non-repeating cycle, boundary reshuffle, restart stability, birthday priority, 20 distinct clock themes, `ONCE`/`DAILY`/`WEEKDAYS`/`INTERVAL_DAYS` math, HTTPS library URLs, `notifShowShiftNotesPublic=false`, Jalali DOB leap validation |
| `SabaP007FontRobolectricTest` (1 test) | Robolectric (`sdk = 36`) | `:app:testDebugUnitTest` | PASS | 10 verified OFL fonts, Readex Pro excluded, `buildSabaTypography` scaling clamped at `1.35x` |
| Prior regression suites (26 tests) | JVM / Robolectric | `:app:testDebugUnitTest` | PASS | `SabaCityDatabaseValidationTest`, `SabaCalendarValidationTest`, `SabaPrayerTimeZoneRegressionTest`, `SabaDomainUnitTest`, `SabaPhase1AUnitTest`, smoke tests |
| TTF `cmap` Glyph Audit (10 fonts) | Python TTF parser | Executed during P-007 asset install | **PASS** | 10/10 fonts cover all 32 Persian letters (`ا..ی` incl. `پ چ ژ ک گ ی`) and digits `۰..۹`; `readex_pro.ttf` deleted after failing check |
| External Religious URL Verification | Python HTTP check (`2026-12-29 UTC`) | Executed during P-007 catalog creation | **PASS** | 9/9 included URLs returned HTTP `200 OK`; 404/403 URLs excluded |
| Full Android Build | Cloud Gradle | `compile_applet` | **PASS** | `Build succeeded - the applet is compiled` (`2.json` + `3.json` exported) |

## Real Bug Caught & Fixed During Verification
- **`PersianFontCatalog.<clinit>` ↔ `TypeKt.<clinit>` circular initializer (`ExceptionInInitializerError`):** Caught by `SabaP007FontRobolectricTest` — `TypeKt`'s top-level `val SabaTypography = buildSabaTypography()` called `PersianFontCatalog.byId()` while `PersianFontCatalog.fonts` was still initializing. Fixed by changing to `val SabaTypography: Typography by lazy { buildSabaTypography() }`.

## Untested Items (`NOT_TESTED` — Environment Constraint)
- Live Android Emulator / ADB UI rendering, RTL visual inspection at large font scales, and interactive scrolling across all 20 clock themes, 10 fonts, Persian date picker, and alarm editor.
- Physical `AlarmManager.setAlarmClock` / fallback wake-up, reboot / `MY_PACKAGE_REPLACED` reschedule, snooze/dismiss notification buttons, and `RingtoneManager` audio playback.
- Live home-screen pinning of `SajdehClockWidgetProvider` (`TextClock`), lock-screen privacy display (`VISIBILITY_PUBLIC`/`PRIVATE`), external browser handoff (`Intent.ACTION_VIEW`), and OS battery optimization settings screen.

## Automated Builds & Tests Executed — `P-009` (2026-12-28)
| Test Suite / Check | Environment | Command | Result | Notes |
|---|---|---|---|---|
| Full Unit & Robolectric Suite | JVM / Robolectric (`sdk = 36`) | `./gradlew :app:testDebugUnitTest` | **PASS** (incl. 6 new `SabaP009Test` cases, 0 failures) | Verified all 10 `RemoteViews` notification themes, shift pill/time visibility, private note masking, `1361-09-24` Wednesday check, 20 shift presets, birthday countdown & leap-year clamping, and prefs persistence |
| Full Android Build | Cloud Gradle | `compile_applet` | **PASS** | `Build succeeded - the applet is compiled` |

### Untested Items (`NOT_TESTED` — Container / Hardware Constraint)
- Visual appearance and touch/scroll inspection of the pulled-down system notification shade and lock screen across Android OEM skins and all 10 notification themes on a live device/emulator.
- Visual walkthrough of all 6 onboarding steps, runtime `POST_NOTIFICATIONS` / `ACCESS_COARSE_LOCATION` / system settings deep links, and calendar shift badge rendering on emulator.
