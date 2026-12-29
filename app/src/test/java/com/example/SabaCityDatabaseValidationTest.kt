package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.prefs.SabaPreferencesStore
import com.example.domain.AsrMethod
import com.example.domain.CitiesCatalog
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.util.TimeZone

/**
 * Validates the real bundled GeoNames offline dataset (app/src/main/assets/cities.json),
 * search/filter behavior, Haversine nearestCity(), and DataStore onboarding/preferences persistence.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SabaCityDatabaseValidationTest {

    @Before
    fun setUp() {
        val assetFile = listOf(
            File("src/main/assets/cities.json"),
            File("app/src/main/assets/cities.json")
        ).firstOrNull { it.exists() }
            ?: error("Could not locate assets/cities.json from CWD=${File(".").absolutePath}")
        val json = assetFile.readText(Charsets.UTF_8)
        CitiesCatalog.loadFromJson(json)
    }

    @Test
    fun assetDataset_matchesDocumentedCountsAndIntegrity() {
        val all = CitiesCatalog.cities
        assertEquals(2394, all.size)

        // Zero duplicate IDs
        val ids = all.map { it.id }
        assertEquals("Duplicate city IDs found", ids.size, ids.toSet().size)

        // Valid coordinates & IANA time zones
        val availableTz = TimeZone.getAvailableIDs().toSet()
        for (city in all) {
            assertTrue("Invalid lat for ${city.id}: ${city.latitude}", city.latitude in -90.0..90.0)
            assertTrue("Invalid lng for ${city.id}: ${city.longitude}", city.longitude in -180.0..180.0)
            assertTrue("Invalid IANA tz for ${city.id}: ${city.timeZoneId}", availableTz.contains(city.timeZoneId))
            assertTrue("Blank nameFa for ${city.id}", city.nameFa.isNotBlank())
        }

        val irCities = all.filter { it.countryCode == "IR" }
        val iqCities = all.filter { it.countryCode == "IQ" }
        assertEquals(2171, irCities.size)
        assertEquals(178, iqCities.size)
        assertEquals(31, CitiesCatalog.provincesForCountry("IR").size)
        assertEquals(19, CitiesCatalog.provincesForCountry("IQ").size)
    }

    @Test
    fun assetDataset_containsAllRequiredReligiousAndLegacyCities() {
        val ids = CitiesCatalog.cities.map { it.id }.toSet()
        val requiredReligious = listOf(
            "mecca", "medina", "jerusalem", "damascus", "istanbul",
            "mashhad", "qom", "najaf", "karbala", "kufa", "kadhimayn", "samarra"
        )
        for (req in requiredReligious) {
            assertTrue("Missing required religious city: $req", ids.contains(req))
            assertTrue("Expected rel=true for $req", CitiesCatalog.byId(req).isReligiousDestination)
        }
        assertEquals(16, CitiesCatalog.religiousDestinations().size)
    }

    @Test
    fun searchAndFilters_supportPersianArabicEnglishAliasesAndProvinces() {
        // Arabic spelling matches Tehran
        assertTrue(CitiesCatalog.search("طهران").any { it.id == "tehran" })
        // English alias matches Isfahan
        assertTrue(CitiesCatalog.search("Esfahan").any { it.id == "isfahan" })
        // Makkah / Mecca alias
        assertTrue(CitiesCatalog.search("mecca").any { it.id == "mecca" })
        assertTrue(CitiesCatalog.search("مكه").any { it.id == "mecca" })
        // Religious filter returns only religious destinations
        val relOnly = CitiesCatalog.search("", onlyReligious = true)
        assertTrue(relOnly.isNotEmpty())
        assertTrue(relOnly.all { it.isReligiousDestination })
        // Country + province filter
        val najafProv = CitiesCatalog.search("", countryCodeFilter = "IQ", provinceFilter = "نجف")
        assertTrue(najafProv.any { it.id == "najaf" })
        assertTrue(najafProv.any { it.id == "kufa" })
        assertFalse(najafProv.any { it.id == "tehran" })
    }

    @Test
    fun nearestCity_resolvesMajorCoordinatesAccurately() {
        assertEquals("tehran", CitiesCatalog.nearestCity(35.69, 51.40).id)
        assertEquals("karbala", CitiesCatalog.nearestCity(32.61, 44.02).id)
        assertEquals("mecca", CitiesCatalog.nearestCity(21.42, 39.82).id)
        assertEquals("berlin", CitiesCatalog.nearestCity(52.52, 13.40).id)
    }

    @Test
    fun preferencesStore_persistsOnboardingCityAsrMethodAndAdjustments(): Unit = runBlocking {
        val context: Context = ApplicationProvider.getApplicationContext()
        val store = SabaPreferencesStore(context)
        store.update { current ->
            current.copy(
                cityId = "najaf",
                hasCompletedOnboarding = true,
                recentCityIds = listOf("najaf", "karbala", "tehran"),
                asrMethod = AsrMethod.HANAFI,
                adjustFajrMin = -2,
                adjustDhuhrMin = 3,
                adjustMaghribMin = 1,
                hijriOffset = -1
            )
        }
        val saved = store.getSnapshot()
        assertEquals("najaf", saved.cityId)
        assertTrue(saved.hasCompletedOnboarding)
        assertEquals(listOf("najaf", "karbala", "tehran"), saved.recentCityIds)
        assertEquals(AsrMethod.HANAFI, saved.asrMethod)
        assertEquals(-2, saved.adjustFajrMin)
        assertEquals(3, saved.adjustDhuhrMin)
        assertEquals(1, saved.adjustMaghribMin)
        assertEquals(-1, saved.hijriOffset)
    }
}
