package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.prefs.SabaPreferences
import com.example.domain.ClockThemeCatalog
import com.example.domain.ClockThemeSpec
import com.example.domain.PersianCalendarEngine
import com.example.domain.PrayerTimesEngine
import com.example.ui.SabaUiState
import com.example.ui.components.ClockRenderData
import com.example.ui.components.ClockThemeSurface
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.PersianBadgeTag
import com.example.ui.components.PersianHairlineFrame
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClockSuiteScreen(
    state: SabaUiState,
    onUpdatePrefs: ((SabaPreferences) -> SabaPreferences) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val prefs = state.prefs
    val activeSpec = remember(prefs.clockThemeId) { ClockThemeCatalog.byId(prefs.clockThemeId) }
    var previewSpec by remember { mutableStateOf<ClockThemeSpec?>(null) }
    var showOptionsSheet by remember { mutableStateOf(false) }

    // Battery-conscious clock ticker: ticks every 1s ONLY when seconds display is enabled, else every 15s
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(prefs.clockShowSeconds) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(if (prefs.clockShowSeconds) 1000L else 15_000L)
        }
    }

    val cityTz = remember(state.selectedCity.timeZoneId) { TimeZone.getTimeZone(state.selectedCity.timeZoneId) }
    val deviceTz = remember { TimeZone.getDefault() }
    val primaryTz = if (prefs.clockUseCityTimeZone) cityTz else deviceTz
    val secondaryTz = if (prefs.clockUseCityTimeZone) deviceTz else cityTz

    val renderData = remember(
        nowMillis,
        primaryTz,
        secondaryTz,
        prefs.clockUse24Hour,
        prefs.clockShowSeconds,
        prefs.clockShowDate,
        prefs.clockShowHijri,
        prefs.clockShowNextPrayer,
        prefs.usePersianDigits,
        state.todayJdn,
        state.selectedCity.nameFa,
        state.todayPrayers,
        state.nextPrayer
    ) {
        val cal = Calendar.getInstance(primaryTz).apply { timeInMillis = nowMillis }
        val secCal = Calendar.getInstance(secondaryTz).apply { timeInMillis = nowMillis }
        val info = state.todayInfo
        val weekdayName = PersianCalendarEngine.persianWeekDays.getOrElse(info.dayOfWeekIndex) { "" }
        val monthName = PersianCalendarEngine.persianMonths.getOrElse(info.persian.month - 1) { "" }
        val dayNum = PersianCalendarEngine.formatDigits(info.persian.day.toString(), prefs.usePersianDigits)
        val curMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val span = (state.todayPrayers.maghribMinutes - state.todayPrayers.sunriseMinutes).coerceAtLeast(1)
        val daylight = ((curMins - state.todayPrayers.sunriseMinutes).toFloat() / span).coerceIn(0f, 1f)

        ClockRenderData(
            hour24 = cal.get(Calendar.HOUR_OF_DAY),
            minute = cal.get(Calendar.MINUTE),
            second = cal.get(Calendar.SECOND),
            secondaryHour24 = secCal.get(Calendar.HOUR_OF_DAY),
            secondaryMinute = secCal.get(Calendar.MINUTE),
            cityLabel = if (prefs.clockUseCityTimeZone) state.selectedCity.nameFa else "زمان گوشی",
            secondaryZoneLabel = if (prefs.clockUseCityTimeZone) "گوشی" else state.selectedCity.nameFa,
            jalaliShort = "$dayNum $monthName",
            jalaliDayNumber = dayNum,
            jalaliMonthName = monthName,
            weekdayName = weekdayName,
            weekdayIndex = info.dayOfWeekIndex,
            hijriShort = PersianCalendarEngine.formatHijriFull(info.hijri, prefs.usePersianDigits),
            nextPrayerLabel = state.nextPrayer.key.labelFa,
            nextPrayerTime = PrayerTimesEngine.formatMinutes(state.nextPrayer.targetMinutes, prefs.usePersianDigits),
            fajrTime = PrayerTimesEngine.formatMinutes(state.todayPrayers.fajrMinutes, prefs.usePersianDigits),
            dhuhrTime = PrayerTimesEngine.formatMinutes(state.todayPrayers.dhuhrMinutes, prefs.usePersianDigits),
            maghribTime = PrayerTimesEngine.formatMinutes(state.todayPrayers.maghribMinutes, prefs.usePersianDigits),
            daylightProgress = daylight,
            use24Hour = prefs.clockUse24Hour,
            showSeconds = prefs.clockShowSeconds,
            showDate = prefs.clockShowDate,
            showHijri = prefs.clockShowHijri,
            showNextPrayer = prefs.clockShowNextPrayer,
            usePersianDigits = prefs.usePersianDigits
        )
    }

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        SubScreenHeader(
            title = "ساعت و ۲۰ تم اختصاصی",
            subtitle = "پیش‌نمایش زنده، منطقه زمانی و ویجت ساعت",
            onBack = onBack
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(2) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ClockThemeSurface(
                        spec = activeSpec,
                        data = renderData,
                        compact = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(196.dp)
                            .clickable { previewSpec = activeSpec }
                            .testTag("clock_active_preview")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تم فعال: ${activeSpec.titleFa}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeSpec.descriptionFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { showOptionsSheet = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("clock_options_btn")
                        ) {
                            Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("تنظیمات")
                        }
                    }
                    PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "یادداشت ویجت صفحه اصلی: ${activeSpec.widgetFaithfulNoteFa} ویجت بومی «سجده سحر (ساعت زنده)» به دلیل محدودیت‌های RemoteViews اندروید، از TextClock استاندارد استفاده می‌کند.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    EditorialSectionHeader(title = "گالری ۲۰ تم طراحی‌شده")
                }
            }

            items(ClockThemeCatalog.themes, key = { it.id }) { spec ->
                val isSelected = spec.id == activeSpec.id
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            width = if (isSelected) 1.8.dp else 0.8.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { previewSpec = spec }
                        .padding(8.dp)
                        .testTag("clock_theme_${spec.id}"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ClockThemeSurface(
                        spec = spec,
                        data = renderData,
                        compact = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(104.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = spec.titleFa,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "تم فعال",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = if (spec.isAnalog) "آنالوگ" else "دیجیتال",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    previewSpec?.let { spec ->
        ModalBottomSheet(onDismissRequest = { previewSpec = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(spec.titleFa, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(spec.titleEn, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                    PersianBadgeTag(
                        label = if (spec.isAnalog) "آنالوگ" else "دیجیتال",
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                ClockThemeSurface(
                    spec = spec,
                    data = renderData,
                    compact = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )
                Text(spec.descriptionFa, style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = "ویجت اندروید: ${spec.widgetFaithfulNoteFa}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = {
                        onUpdatePrefs { it.copy(clockThemeId = spec.id) }
                        previewSpec = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("clock_apply_theme_btn")
                ) {
                    Text(if (spec.id == activeSpec.id) "تم فعلی شماست" else "انتخاب و اعمال این تم")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showOptionsSheet) {
        ModalBottomSheet(onDismissRequest = { showOptionsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("تنظیمات نمایش ساعت", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                ClockOptionToggle("فرمت ۲۴ ساعته", "در غیر این صورت ۱۲ ساعته (ق.ظ / ب.ظ)", prefs.clockUse24Hour) { v ->
                    onUpdatePrefs { it.copy(clockUse24Hour = v) }
                }
                ClockOptionToggle("نمایش ثانیه", "برای مصرف کمتر باتری می‌توانید خاموش کنید", prefs.clockShowSeconds) { v ->
                    onUpdatePrefs { it.copy(clockShowSeconds = v) }
                }
                ClockOptionToggle("نمایش تاریخ شمسی", null, prefs.clockShowDate) { v ->
                    onUpdatePrefs { it.copy(clockShowDate = v) }
                }
                ClockOptionToggle("نمایش تاریخ قمری", null, prefs.clockShowHijri) { v ->
                    onUpdatePrefs { it.copy(clockShowHijri = v) }
                }
                ClockOptionToggle("نمایش اذان بعدی", null, prefs.clockShowNextPrayer) { v ->
                    onUpdatePrefs { it.copy(clockShowNextPrayer = v) }
                }
                ClockOptionToggle(
                    "منطقه زمانی شهر انتخابی (${state.selectedCity.nameFa})",
                    "در غیر این صورت ساعت رسمی گوشی نمایش داده می‌شود",
                    prefs.clockUseCityTimeZone
                ) { v ->
                    onUpdatePrefs { it.copy(clockUseCityTimeZone = v) }
                }
                ClockOptionToggle("استفاده از ارقام فارسی", null, prefs.usePersianDigits) { v ->
                    onUpdatePrefs { it.copy(usePersianDigits = v) }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
    }
}

@Composable
private fun ClockOptionToggle(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
