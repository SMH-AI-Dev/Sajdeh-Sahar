package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.domain.CitiesCatalog
import com.example.domain.CityOption
import com.example.domain.PersianCalendarEngine
import com.example.domain.PrayerTimesEngine
import java.util.TimeZone

/**
 * Reusable offline city selector backed by the bundled GeoNames dataset (2,394 cities).
 * Supports FA/AR/EN/alias search, important religious destinations strip, country & province
 * filters, recent selections, and optional one-tap coarse location detection (never forced).
 */
@Composable
fun CitySelectorPanel(
    selectedCityId: String,
    recentCityIds: List<String>,
    usePersianDigits: Boolean,
    onSelectCity: (CityOption) -> Unit,
    modifier: Modifier = Modifier,
    headerContent: @Composable (() -> Unit)? = null
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var selectedCountryCode by remember { mutableStateOf<String?>(null) }
    var selectedProvince by remember { mutableStateOf<String?>(null) }
    var onlyReligious by remember { mutableStateOf(false) }
    var locationFeedback by remember { mutableStateOf<String?>(null) }

    val selectedCity = remember(selectedCityId) { CitiesCatalog.byId(selectedCityId) }
    val religiousCities = remember { CitiesCatalog.religiousDestinations() }
    val countries = remember { CitiesCatalog.countries().take(12) }
    val provinces = remember(selectedCountryCode) {
        selectedCountryCode?.let { CitiesCatalog.provincesForCountry(it) }.orEmpty()
    }
    val recentCities = remember(recentCityIds) {
        recentCityIds.mapNotNull { id -> CitiesCatalog.cities.find { it.id == id } }
    }
    val filtered = remember(query, selectedCountryCode, selectedProvince, onlyReligious) {
        CitiesCatalog.search(
            query = query,
            countryCodeFilter = selectedCountryCode,
            provinceFilter = selectedProvince,
            onlyReligious = onlyReligious,
            limit = 100
        )
    }

    val selectedTzOffsetLabel = remember(selectedCity.timeZoneId, usePersianDigits) {
        formatZoneOffsetLabel(selectedCity.timeZoneId, usePersianDigits)
    }

    val detectAndSelect = {
        val found = resolveApproximateCity(context)
        if (found != null) {
            onSelectCity(found)
            query = ""
            selectedCountryCode = null
            selectedProvince = null
            onlyReligious = false
            locationFeedback = "نزدیک‌ترین شهر شناسایی‌شده: ${found.nameFa} (${found.provinceFa})"
        } else {
            locationFeedback = "موقعیت تقریبی در دسترس نبود؛ لطفاً شهر خود را از فهرست انتخاب کنید."
        }
    }

    val coarsePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            detectAndSelect()
        } else {
            locationFeedback = "مجوز موقعیت داده نشد؛ بدون هیچ محدودیتی می‌توانید شهر را دستی انتخاب کنید."
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            if (headerContent != null) {
                headerContent()
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("جست‌وجوی شهر (فارسی، عربی یا انگلیسی)") },
                placeholder = { Text("مثلاً مشهد، طهران، Esfahan، کربلا، Berlin...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "جست‌وجوی شهر") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "پاک کردن جست‌وجو")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input")
            )

            Spacer(Modifier.height(8.dp))

            // Optional coarse location button (never forced on launch)
            OutlinedButton(
                onClick = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        detectAndSelect()
                    } else {
                        coarsePermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("city_detect_location_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("تشخیص تقریبی شهر (اختیاری)")
            }

            if (!locationFeedback.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = locationFeedback!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Spacer(Modifier.height(10.dp))

            // Selected city confirmation box with IANA time zone info
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        0.9.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        RoundedCornerShape(10.dp)
                    )
                    .background(
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "شهر انتخاب‌شده",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "افق انتخابی: ${selectedCity.nameFa} — ${listOf(selectedCity.provinceFa, selectedCity.countryFa).filter { it.isNotBlank() }.joinToString("، ")}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "منطقه زمانی: ${selectedCity.timeZoneId} ($selectedTzOffsetLabel)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Quick religious destinations & recents when query is empty
            if (query.isBlank()) {
                Text(
                    text = "مقاصد مذهبی و زیارتی",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item(key = "filter_all_rel") {
                        FilterChip(
                            selected = onlyReligious,
                            onClick = {
                                onlyReligious = !onlyReligious
                                if (onlyReligious) {
                                    selectedCountryCode = null
                                    selectedProvince = null
                                }
                            },
                            label = { Text("همه زیارتی‌ها") },
                            modifier = Modifier.testTag("filter_religious_chip")
                        )
                    }
                    items(religiousCities.take(10), key = { "rel_${it.id}" }) { city ->
                        FilterChip(
                            selected = city.id == selectedCityId,
                            onClick = { onSelectCity(city) },
                            label = { Text(city.nameFa) }
                        )
                    }
                }

                if (recentCities.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "انتخاب‌های اخیر",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(recentCities, key = { "recent_${it.id}" }) { city ->
                            FilterChip(
                                selected = city.id == selectedCityId,
                                onClick = { onSelectCity(city) },
                                label = { Text(city.nameFa) }
                            )
                        }
                    }
                }
            }

            // Country filter chips
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item(key = "cc_all") {
                    FilterChip(
                        selected = selectedCountryCode == null && !onlyReligious,
                        onClick = {
                            selectedCountryCode = null
                            selectedProvince = null
                            onlyReligious = false
                        },
                        label = { Text("همه کشورها") }
                    )
                }
                items(countries, key = { "cc_${it.code}" }) { c ->
                    FilterChip(
                        selected = selectedCountryCode == c.code,
                        onClick = {
                            selectedCountryCode = if (selectedCountryCode == c.code) null else c.code
                            selectedProvince = null
                            onlyReligious = false
                        },
                        label = { Text(c.nameFa) }
                    )
                }
            }

            // Province filter chips when a country with multiple provinces is selected
            if (provinces.size > 1) {
                Spacer(Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item(key = "prov_all") {
                        FilterChip(
                            selected = selectedProvince == null,
                            onClick = { selectedProvince = null },
                            label = { Text("همه استان‌ها") }
                        )
                    }
                    items(provinces, key = { "prov_$it" }) { prov ->
                        FilterChip(
                            selected = selectedProvince == prov,
                            onClick = { selectedProvince = if (selectedProvince == prov) null else prov },
                            label = { Text(prov) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))
            val totalStr = PersianCalendarEngine.formatDigits(CitiesCatalog.cities.size.toString(), usePersianDigits)
            val shownStr = PersianCalendarEngine.formatDigits(filtered.size.toString(), usePersianDigits)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (query.isBlank() && filtered.size >= 100) {
                        "نمایش $shownStr مورد از $totalStr شهر آفلاین (برای دسترسی سریع جست‌وجو کنید)"
                    } else {
                        "$shownStr شهر یافت شد (از $totalStr شهر)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "شهری با این عبارت پیدا نشد.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "نام استان، کشور یا املای انگلیسی شهر را امتحان کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { city ->
                    CitySelectionRow(
                        city = city,
                        isSelected = city.id == selectedCityId,
                        usePersianDigits = usePersianDigits,
                        onClick = { onSelectCity(city) }
                    )
                    EditorialRowDivider()
                }
            }
        }
    }
}

@Composable
private fun CitySelectionRow(
    city: CityOption,
    isSelected: Boolean,
    usePersianDigits: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.LocationCity,
            contentDescription = null,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = city.nameFa,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground
                )
                if (city.isReligiousDestination) {
                    PersianBadgeTag(label = "زیارتی", color = MaterialTheme.colorScheme.secondary)
                }
            }
            Text(
                text = listOf(city.provinceFa, city.countryFa, city.nameEn)
                    .filter { it.isNotBlank() }
                    .joinToString(" • "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${city.timeZoneId} (${formatZoneOffsetLabel(city.timeZoneId, usePersianDigits)})",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
            )
        }
        if (isSelected) {
            PersianBadgeTag(label = "انتخاب‌شده", color = MaterialTheme.colorScheme.primary)
        }
    }
}

fun formatZoneOffsetLabel(timeZoneId: String, usePersianDigits: Boolean): String {
    val today = PersianCalendarEngine.jdnToGregorian(
        PersianCalendarEngine.todayJdn(TimeZone.getTimeZone(timeZoneId))
    )
    val offsetHours = PrayerTimesEngine.resolveOffsetHours(timeZoneId, today)
    val sign = if (offsetHours >= 0) "+" else "-"
    val absMins = kotlin.math.abs((offsetHours * 60.0).toInt())
    val h = absMins / 60
    val m = absMins % 60
    val raw = if (m == 0) "UTC$sign$h" else "UTC$sign$h:%02d".format(m)
    return PersianCalendarEngine.formatDigits(raw, usePersianDigits)
}

@SuppressLint("MissingPermission")
private fun resolveApproximateCity(context: Context): CityOption? {
    val granted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!granted) return null

    val lm = context.getSystemService(LocationManager::class.java) ?: return null
    val providers = listOf(
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER,
        LocationManager.GPS_PROVIDER
    )
    val bestLoc = providers.mapNotNull { provider ->
        runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
    }.maxByOrNull { it.time } ?: return null

    return CitiesCatalog.nearestCity(bestLoc.latitude, bestLoc.longitude)
}
