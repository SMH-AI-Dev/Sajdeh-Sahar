# City Data Sources & Offline Dataset Specification

**Last Updated:** 2026-12-29 UTC
**Asset Path:** `app/src/main/assets/cities.json`
**Uncompressed Size:** `544,033` bytes (~531 KB)

---

## 1. Authoritative Data Source & License

- **Source:** **GeoNames** geographical database — `https://www.geonames.org`
- **Download Dumps Used (retrieved `2026-12-29 UTC`, HTTP 200 OK):**
  - `https://download.geonames.org/export/dump/IR.zip` (Iran populated places)
  - `https://download.geonames.org/export/dump/IQ.zip` (Iraq populated places)
  - `https://download.geonames.org/export/dump/cities15000.zip` (Global cities ≥ 15,000 pop + key religious/diaspora cities)
  - `https://download.geonames.org/export/dump/admin1CodesASCII.txt` (First-level administrative divisions)
- **License:** **Creative Commons Attribution 4.0 International (CC BY 4.0)**.
- **Attribution Included In-App:** Displayed in `AppSettingsScreen` ("منبع داده‌های آفلاین شهرها و مناطق زمانی: GeoNames (CC BY 4.0) — بدون نیاز به اینترنت.").

---

## 2. Filtering & Enrichment Methodology

- **Feature class:** `P` (populated places only).
- **Iran (`IR`):** Included `PPLA` (30), `PPLA2` (393), `PPLA3` (75), `PPLA4` (93), `PPL` with population ≥ 5,000 (464), and `PPL` with population 1,000–4,999 (1,113), merged with canonical entries for major Iranian cities (`tehran`, `mashhad`, `qom`, `urmia`, `shahrekord`, etc.).
- **Iraq (`IQ`):** Included `PPLC` (1), `PPLA` (17), `PPLA2` (82), `PPLA3` (22), `PPL` ≥ 5,000 (40), `PPL` 1,000–4,999 (7), merged with key pilgrimage cities (`najaf`, `karbala`, `kufa`, `kadhimayn`, `samarra`, `balad`).
- **Global & Religious Destinations:** Verified GeoNames IDs added/preserved with canonical IDs, Persian/Arabic names, search aliases, and `rel: true` flags:
  - `mecca` (GeoNames `104515`, Makkah, `Asia/Riyadh`)
  - `medina` (GeoNames `109223`, Madinah, `Asia/Riyadh`)
  - `jerusalem` (GeoNames `281184`, Jerusalem, `Asia/Jerusalem`)
  - `damascus` (GeoNames `170654`, Damascus, `Asia/Damascus`)
  - `istanbul` (GeoNames `745044`, Istanbul, `Europe/Istanbul`)
  - `mashhad` (`124665`), `qom` (`119208`), `shiraz`, `rey`, `najaf` (`98860`), `karbala` (`94824`), `kufa` (`99135`), `kadhimayn`, `samarra` (`91597`), `balad`, `mazar`.
- **Canonical Corrections Applied (2026-12-29):**
  - Mapped `gn_121801` → `urmia` (`ارومیه`), `gn_115770` → `shahrekord` (`شهرکرد`).
  - Inserted `mecca` (`104515`) and `medina` (`109223`) which were missing from the initial draft.
  - Localized all Iranian province labels (0 remaining Latin strings) and Iraqi governorate labels (including `Al-Qadisiyah` → `قادسیه`).

---

## 3. Exact Verified Dataset Counts

| Metric | Verified Count |
|--------|----------------|
| **Total cities** | **2,394** |
| **Iran (`IR`)** | **2,171** (across all **31** provinces) |
| **Iraq (`IQ`)** | **178** (across all **19** governorates) |
| **Other countries** | **45** |
| **Total countries represented** | **31** |
| **Marked religious destinations (`rel: true`)** | **16** |
| **Duplicate IDs** | **0** |
| **Invalid lat/lng coordinates** | **0** |
| **Invalid IANA `timeZoneId` values** | **0** |
| **Missing legacy app city IDs (42)** | **0** |

---

## 4. Honest Coverage Statement

This dataset **does not** claim 100% coverage of every small village, hamlet, or newly incorporated municipality in Iran, Iraq, or worldwide. It provides comprehensive offline coverage of provincial/county capitals and populated towns ≥ 1,000 inhabitants in the GeoNames dumps as retrieved on `2026-12-29 UTC`, plus key pilgrimage and diaspora cities globally. Every record uses a verified **IANA time zone identifier** (no fixed UTC offsets), enabling DST-aware prayer-time calculation across Android API 24–37+.
