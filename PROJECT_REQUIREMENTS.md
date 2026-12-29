# Project Requirements — Sajdeh Sahar (سجده سحر)

> Master single-source-of-truth registry is maintained in `AI_PROJECT_CONTROL/PROJECT_REQUIREMENTS.md`.
> This root document mirrors the current Phase 1-A baseline for quick developer access.

## Product Identity
- **Persian Name:** سجده سحر
- **English Brand:** Sajdeh Sahar
- **Tagline:** The Dawn of Devotion
- **Application ID:** `com.aistudio.sabavaqt.mhrkpt` (fixed)
- **Namespace:** `com.example` (fixed)

## Phase Scope
- **Active Phase:** `P-007` — Interactive Persian DOB Picker, Non-Repeating Daily Messages, 20 Clock Themes, 10 Verified Persian Fonts, Unlimited Custom Alarms (Room v3), Religious Library & Permission/Battery Guidance
- **Completed Prior Phases:** Free Edition Part 1 (`P-006`) & Phase 1-A (`P-005`)

## Core Non-Negotiables
1. Zero destructive Room migrations (`fallbackToDestructiveMigration` prohibited); schemas `2.json` and `3.json` exported.
2. 100% local-first privacy: no mandatory GPS, no cloud sync, login, ads, billing SDKs, or automatic battery exemption requests. Lock-screen shift notes hidden by default (`notifShowShiftNotesPublic = false`).
3. Optional personal profile fields (display name, Jalali birth date w/ live Gregorian preview, gender w/ Skip) — skippable, editable, deletable.
4. Verified offline GeoNames city database (**2,394** cities, CC BY 4.0) with IANA `timeZoneId`.
5. 10 `cmap`-verified full SIL OFL 1.1 Persian fonts (Readex Pro excluded) with layered font scaling (`0.85x..1.35x`).
6. 20 genuinely distinct clock compositions + native `TextClock` home-screen widget.
7. Curated religious library containing only HTTP-200 verified external HTTPS links (zero embedded copyrighted PDFs).
8. Preserved Developer About cosmic motion-graphics showcase with all 9 exact developer lines.
9. Honest status tracking (`IMPLEMENTED`, `TESTED`, `VERIFIED`, `NOT_TESTED`) across all `AI_PROJECT_CONTROL/` logs.

For the full requirement ID matrix (`REQ-001`..`REQ-036`), see [`AI_PROJECT_CONTROL/PROJECT_REQUIREMENTS.md`](AI_PROJECT_CONTROL/PROJECT_REQUIREMENTS.md).
