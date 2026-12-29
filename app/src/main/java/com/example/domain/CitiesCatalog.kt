package com.example.domain

import android.content.Context
import org.json.JSONArray
import java.util.TimeZone
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class CityOption(
    val id: String,
    val nameFa: String,
    val provinceFa: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String,
    val nameEn: String = "",
    val nameAr: String = "",
    val countryCode: String = "IR",
    val countryFa: String = "ایران",
    val countryEn: String = "Iran",
    val provinceEn: String = "",
    val isReligiousDestination: Boolean = false,
    val aliases: List<String> = emptyList()
) {
    /**
     * Resolves the effective UTC offset in hours on a specific calendar date using the city's
     * IANA time zone (DST-aware across API 24–37+).
     */
    fun timeZoneOffsetHours(date: CalendarDate): Double =
        PrayerTimesEngine.resolveOffsetHours(timeZoneId, date)

    /**
     * Backward-compatible property resolving today's offset in this city's IANA time zone.
     */
    val timeZoneHours: Double
        get() = PrayerTimesEngine.resolveOffsetHours(
            timeZoneId,
            PersianCalendarEngine.jdnToGregorian(
                PersianCalendarEngine.todayJdn(TimeZone.getTimeZone(timeZoneId))
            )
        )
}

data class CountrySummary(
    val code: String,
    val nameFa: String,
    val nameEn: String,
    val count: Int
)

private data class IndexedCity(
    val city: CityOption,
    val normNameFa: String,
    val normNameAr: String,
    val normNameEn: String,
    val normProvinceFa: String,
    val normProvinceEn: String,
    val normCountryFa: String,
    val normCountryEn: String,
    val normAliases: List<String>
)

object CitiesCatalog {
    /**
     * Minimal built-in seed list used only as a fallback before [init] is called (e.g., in pure
     * JVM tests that don't pass an Android Context).
     */
    private val seedCities: List<CityOption> = listOf(
        CityOption("tehran", "تهران", "تهران", 35.6944, 51.4215, "Asia/Tehran", "Tehran", "طهران", "IR", "ایران", "Iran", "Tehran", false, listOf("thr", "تهران بزرگ")),
        CityOption("mashhad", "مشهد", "خراسان رضوی", 36.2981, 59.6057, "Asia/Tehran", "Mashhad", "مشهد المقدسة", "IR", "ایران", "Iran", "Razavi Khorasan", true, listOf("mhd", "مشهد مقدس", "طوس", "tus")),
        CityOption("qom", "قم", "قم", 34.6401, 50.8764, "Asia/Tehran", "Qom", "قم المقدسة", "IR", "ایران", "Iran", "Qom", true, listOf("ghom", "قم مقدس")),
        CityOption("isfahan", "اصفهان", "اصفهان", 32.6525, 51.6746, "Asia/Tehran", "Isfahan", "أصفهان", "IR", "ایران", "Iran", "Isfahan", false, listOf("esfahan", "اسپهان")),
        CityOption("shiraz", "شیراز", "فارس", 29.6103, 52.5311, "Asia/Tehran", "Shiraz", "شيراز", "IR", "ایران", "Iran", "Fars", true, listOf("syz", "پارس")),
        CityOption("tabriz", "تبریز", "آذربایجان شرقی", 38.0800, 46.2919, "Asia/Tehran", "Tabriz", "تبريز", "IR", "ایران", "Iran", "East Azerbaijan", false, listOf("tbz")),
        CityOption("najaf", "نجف اشرف", "نجف", 32.0259, 44.3463, "Asia/Baghdad", "Najaf", "النجف الأشرف", "IQ", "عراق", "Iraq", "Najaf", true, listOf("نجف")),
        CityOption("karbala", "کربلای معلی", "کربلا", 32.6160, 44.0249, "Asia/Baghdad", "Karbala", "كربلاء المقدسة", "IQ", "عراق", "Iraq", "Karbala", true, listOf("کربلا", "kerbala")),
        CityOption("kufa", "کوفه", "نجف", 32.0511, 44.4402, "Asia/Baghdad", "Kufa", "الكوفة", "IQ", "عراق", "Iraq", "Najaf", true, listOf("الكوفة")),
        CityOption("kadhimayn", "کاظمین", "بغداد", 33.3802, 44.3401, "Asia/Baghdad", "Al Kazimiyah", "الكاظمية", "IQ", "عراق", "Iraq", "Baghdad", true, listOf("kadhimiya", "کاظمیه")),
        CityOption("samarra", "سامرا", "صلاح‌الدین", 34.1959, 43.8857, "Asia/Baghdad", "Samarra'", "سامراء", "IQ", "عراق", "Iraq", "Saladin", true, listOf("samarra")),
        CityOption("mecca", "مکه مکرمه", "مکه", 21.4266, 39.8256, "Asia/Riyadh", "Makkah", "مكة المكرمة", "SA", "عربستان سعودی", "Saudi Arabia", "Makkah", true, listOf("mecca", "makkah", "مکه")),
        CityOption("medina", "مدینه منوره", "مدینه", 24.4686, 39.6142, "Asia/Riyadh", "Madinah", "المدينة المنورة", "SA", "عربستان سعودی", "Saudi Arabia", "Madinah", true, listOf("medina", "madinah", "مدینه")),
        CityOption("jerusalem", "قدس شریف", "قدس", 31.7690, 35.2163, "Asia/Jerusalem", "Jerusalem", "القدس الشريف", "IL", "فلسطین", "Palestine", "Jerusalem", true, listOf("بیت المقدس", "al quds")),
        CityOption("damascus", "دمشق", "دمشق", 33.5102, 36.2913, "Asia/Damascus", "Damascus", "دمشق", "SY", "سوریه", "Syria", "Damascus", true, listOf("شام")),
        CityOption("istanbul", "استانبول", "استانبول", 41.0138, 28.9497, "Europe/Istanbul", "Istanbul", "إسطنبول", "TR", "ترکیه", "Turkey", "Istanbul", true, listOf("ist")),
        CityOption("berlin", "برلین", "برلین", 52.5244, 13.4105, "Europe/Berlin", "Berlin", "برلين", "DE", "آلمان", "Germany", "Berlin", false, listOf("germany")),
        CityOption("london", "لندن", "لندن", 51.5085, -0.1257, "Europe/London", "London", "لندن", "GB", "انگلستان", "United Kingdom", "England", false, listOf("uk")),
        CityOption("dubai", "دبی", "دبی", 25.0772, 55.3093, "Asia/Dubai", "Dubai", "دبي", "AE", "امارات", "UAE", "Dubai", false, listOf("دوبی", "dxb")),
        CityOption("toronto", "تورنتو", "انتاریو", 43.7001, -79.4163, "America/Toronto", "Toronto", "تورونتو", "CA", "کانادا", "Canada", "Ontario", false, listOf("yyz"))
    )

    @Volatile
    private var loadedFromAssets = false

    @Volatile
    private var indexedCities: List<IndexedCity> = seedCities.map(::indexCity)

    @Volatile
    private var cityById: Map<String, CityOption> = seedCities.associateBy { it.id }

    @Volatile
    private var cachedCities: List<CityOption> = seedCities

    val cities: List<CityOption>
        get() = cachedCities

    val isAssetLoaded: Boolean
        get() = loadedFromAssets

    @Synchronized
    fun init(context: Context) {
        if (loadedFromAssets) return
        val json = runCatching {
            context.assets.open("cities.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrNull() ?: return
        val parsed = runCatching { parseCitiesJson(json) }.getOrNull()
        if (!parsed.isNullOrEmpty()) {
            applyCities(parsed, fromAssets = true)
        }
    }

    /**
     * Loads cities from a raw JSON string matching the `assets/cities.json` schema.
     * Exposed for automated validation tests against the real asset file.
     */
    @Synchronized
    fun loadFromJson(json: String): List<CityOption> {
        val parsed = parseCitiesJson(json)
        require(parsed.isNotEmpty()) { "Parsed cities list is empty" }
        applyCities(parsed, fromAssets = true)
        return parsed
    }

    private fun applyCities(list: List<CityOption>, fromAssets: Boolean) {
        cachedCities = list
        cityById = list.associateBy { it.id }
        indexedCities = list.map(::indexCity)
        loadedFromAssets = fromAssets
    }

    fun parseCitiesJson(json: String): List<CityOption> {
        val arr = JSONArray(json)
        val result = ArrayList<CityOption>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val aliasesArr = obj.optJSONArray("al")
            val aliases = if (aliasesArr != null && aliasesArr.length() > 0) {
                List(aliasesArr.length()) { idx -> aliasesArr.getString(idx) }
            } else {
                emptyList()
            }
            val tz = obj.optString("tz", "Asia/Tehran").ifBlank { "Asia/Tehran" }
            result.add(
                CityOption(
                    id = obj.getString("id"),
                    nameFa = obj.getString("fa"),
                    nameAr = obj.optString("ar", ""),
                    nameEn = obj.optString("en", ""),
                    countryCode = obj.optString("cc", "IR"),
                    countryFa = obj.optString("cFa", "ایران"),
                    countryEn = obj.optString("cEn", "Iran"),
                    provinceFa = obj.optString("pFa", ""),
                    provinceEn = obj.optString("pEn", ""),
                    latitude = obj.getDouble("lat"),
                    longitude = obj.getDouble("lng"),
                    timeZoneId = tz,
                    isReligiousDestination = obj.optBoolean("rel", false),
                    aliases = aliases
                )
            )
        }
        return result
    }

    private fun indexCity(city: CityOption): IndexedCity = IndexedCity(
        city = city,
        normNameFa = normalize(city.nameFa),
        normNameAr = normalize(city.nameAr),
        normNameEn = normalize(city.nameEn),
        normProvinceFa = normalize(city.provinceFa),
        normProvinceEn = normalize(city.provinceEn),
        normCountryFa = normalize(city.countryFa),
        normCountryEn = normalize(city.countryEn),
        normAliases = city.aliases.map(::normalize)
    )

    fun byId(id: String): CityOption =
        cityById[id] ?: cityById["tehran"] ?: cachedCities.first()

    fun religiousDestinations(): List<CityOption> {
        val preferredOrder = listOf(
            "mecca", "medina", "mashhad", "qom", "najaf", "karbala",
            "kufa", "kadhimayn", "samarra", "jerusalem", "damascus",
            "istanbul", "shiraz", "rey", "balad", "mazar"
        )
        val orderMap = preferredOrder.withIndex().associate { it.value to it.index }
        return cachedCities
            .filter { it.isReligiousDestination }
            .sortedBy { orderMap[it.id] ?: Int.MAX_VALUE }
    }

    fun featuredPopularCities(): List<CityOption> {
        val ids = listOf(
            "tehran", "mashhad", "qom", "isfahan", "shiraz", "tabriz",
            "karaj", "ahvaz", "kermanshah", "urmia", "rasht", "yazd",
            "najaf", "karbala", "mecca", "medina", "istanbul", "berlin", "london", "toronto"
        )
        return ids.mapNotNull { cityById[it] }
    }

    fun countries(): List<CountrySummary> {
        val preferredOrder = listOf("IR", "IQ", "SA", "SY", "TR", "AF", "AE", "DE", "GB", "CA", "US")
        val orderMap = preferredOrder.withIndex().associate { it.value to it.index }
        return cachedCities
            .groupBy { it.countryCode }
            .map { (cc, list) ->
                val sample = list.first()
                CountrySummary(cc, sample.countryFa, sample.countryEn, list.size)
            }
            .sortedWith(compareBy({ orderMap[it.code] ?: 100 }, { -it.count }))
    }

    fun provincesForCountry(countryCode: String): List<String> =
        cachedCities
            .asSequence()
            .filter { it.countryCode == countryCode && it.provinceFa.isNotBlank() }
            .map { it.provinceFa }
            .distinct()
            .sorted()
            .toList()

    /**
     * Normalizes Persian, Arabic, and Latin text so searches like "طهران", "أصفهان",
     * "Esfahan", "تهران", "مكه", or aliases match cleanly across 2,300+ records.
     */
    fun normalize(text: String): String {
        return text.trim().lowercase()
            .replace('ي', 'ی')
            .replace('ى', 'ی')
            .replace('ك', 'ک')
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ؤ', 'و')
            .replace('ئ', 'ی')
            .replace('ھ', 'ه')
            .replace('ہ', 'ه')
            .replace("\u200c", " ")
            .replace("-", " ")
            .replace("'", "")
            .replace("’", "")
            .replace(Regex("\\s+"), " ")
    }

    fun search(
        query: String,
        countryCodeFilter: String? = null,
        provinceFilter: String? = null,
        onlyReligious: Boolean = false,
        limit: Int = 80
    ): List<CityOption> {
        val q = normalize(query)
        val filtered = indexedCities.asSequence()
            .filter { countryCodeFilter == null || it.city.countryCode == countryCodeFilter }
            .filter { provinceFilter == null || it.city.provinceFa == provinceFilter }
            .filter { !onlyReligious || it.city.isReligiousDestination }

        if (q.isEmpty()) {
            return if (onlyReligious) {
                filtered.map { it.city }.toList()
            } else {
                filtered.take(limit).map { it.city }.toList()
            }
        }

        val scored = ArrayList<Pair<Int, CityOption>>()
        for (item in filtered) {
            val score = when {
                item.normNameFa == q || item.normNameEn == q || item.normNameAr == q -> 0
                item.normAliases.any { it == q } -> 1
                item.normNameFa.startsWith(q) || item.normNameEn.startsWith(q) -> 2
                item.normAliases.any { it.startsWith(q) } -> 3
                item.normNameFa.contains(q) || item.normNameEn.contains(q) || item.normNameAr.contains(q) -> 4
                item.normAliases.any { it.contains(q) } -> 5
                item.normProvinceFa.contains(q) || item.normProvinceEn.contains(q) -> 6
                item.normCountryFa.contains(q) || item.normCountryEn.contains(q) -> 7
                else -> -1
            }
            if (score >= 0) {
                scored.add(score to item.city)
            }
        }
        return scored
            .sortedWith(compareBy({ it.first }, { if (it.second.isReligiousDestination) 0 else 1 }, { it.second.nameFa.length }))
            .take(limit)
            .map { it.second }
    }

    /**
     * Backward-compatible search overload filtering a specific list.
     */
    fun search(query: String, source: List<CityOption>): List<CityOption> {
        val q = normalize(query)
        if (q.isEmpty()) return source
        return source.filter { city ->
            normalize(city.nameFa).contains(q) ||
                normalize(city.nameAr).contains(q) ||
                normalize(city.nameEn).contains(q) ||
                normalize(city.provinceFa).contains(q) ||
                normalize(city.provinceEn).contains(q) ||
                normalize(city.countryFa).contains(q) ||
                normalize(city.countryEn).contains(q) ||
                city.aliases.any { normalize(it).contains(q) }
        }
    }

    /**
     * Finds the nearest city in the offline database to the supplied WGS84 coordinates using
     * the Haversine formula (for optional coarse-location detection).
     */
    fun nearestCity(latitude: Double, longitude: Double): CityOption {
        var best = cachedCities.first()
        var bestDist = Double.MAX_VALUE
        for (city in cachedCities) {
            val d = haversineKm(latitude, longitude, city.latitude, city.longitude)
            if (d < bestDist) {
                bestDist = d
                best = city
            }
        }
        return best
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
