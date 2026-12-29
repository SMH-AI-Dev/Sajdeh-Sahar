package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.data.prefs.UserGender
import com.example.domain.CitiesCatalog
import com.example.domain.NotificationThemesCatalog
import com.example.domain.PersianCalendarEngine
import com.example.domain.PersianDate
import com.example.domain.PrayerTimesEngine
import com.example.domain.ShiftPresetsCatalog
import com.example.service.PersonalAlarmScheduler
import com.example.service.SabaNotificationHelper
import com.example.ui.components.CitySelectorPanel
import com.example.ui.components.NotificationThemePickerSection
import com.example.ui.components.PersianBadgeTag
import com.example.ui.components.PersianDatePickerDialog
import com.example.ui.components.PersianHairlineFrame
import com.example.ui.components.ShamsehDivider
import com.example.ui.components.formatZoneOffsetLabel
import com.example.ui.components.jalaliIsoToGregorianLabel
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.PlayfairDisplayFontFamily
import kotlinx.coroutines.delay
import java.util.TimeZone

private const val TOTAL_ONBOARDING_STEPS = 6

@Composable
fun FirstRunOnboardingScreen(
    initialCityId: String,
    recentCityIds: List<String>,
    usePersianDigits: Boolean,
    onComplete: (
        cityId: String,
        displayName: String,
        birthJalali: String,
        gender: UserGender,
        birthdayReminderOptIn: Boolean,
        azanFajr: Boolean,
        azanDhuhr: Boolean,
        azanAsr: Boolean,
        azanMaghrib: Boolean,
        azanIsha: Boolean,
        notifThemeId: String,
        enablePersistentNotif: Boolean,
        hijriOffset: Int
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(0) }
    var selectedCityId by remember { mutableStateOf(initialCityId) }
    var hijriOffset by remember { mutableIntStateOf(0) }

    // Step 3 (Azan toggles)
    var azanFajr by remember { mutableStateOf(true) }
    var azanDhuhr by remember { mutableStateOf(true) }
    var azanAsr by remember { mutableStateOf(false) }
    var azanMaghrib by remember { mutableStateOf(true) }
    var azanIsha by remember { mutableStateOf(false) }

    // Step 4 (Notification permission & 10-theme picker)
    var selectedNotifThemeId by remember { mutableStateOf(NotificationThemesCatalog.DEFAULT_THEME_ID) }
    var enablePersistentNotif by remember { mutableStateOf(false) }

    val reducedMotion = LocalReducedMotion.current
    BackHandler(enabled = step > 0) { step -= 1 }

    val stepBadge = PersianCalendarEngine.formatDigits(
        "${step + 1}/$TOTAL_ONBOARDING_STEPS",
        usePersianDigits
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Editorial Masthead + 1/6..6/6 step indicator
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (step > 0) {
                        IconButton(
                            onClick = { step -= 1 },
                            modifier = Modifier.testTag("onboarding_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "مرحله قبل")
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    Column {
                        Text(
                            text = "سجده سحر",
                            fontFamily = LalezarFontFamily,
                            fontSize = 24.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "The Dawn of Devotion",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                        .border(1.2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stepBadge,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (step + 1).toFloat() / TOTAL_ONBOARDING_STEPS.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.height(8.dp))
            ShamsehDivider()
        }

        AnimatedContent(
            targetState = step,
            transitionSpec = {
                if (reducedMotion) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                else fadeIn(tween(220)) togetherWith fadeOut(tween(160))
            },
            label = "onboarding_step",
            modifier = Modifier.weight(1f)
        ) { currentStep ->
            when (currentStep) {
                0 -> HorizonCityStep(
                    selectedCityId = selectedCityId,
                    recentCityIds = recentCityIds,
                    usePersianDigits = usePersianDigits,
                    onSelectCity = { selectedCityId = it },
                    onNext = { step = 1 }
                )
                1 -> DateTimeVerificationStep(
                    selectedCityId = selectedCityId,
                    hijriOffset = hijriOffset,
                    usePersianDigits = usePersianDigits,
                    onHijriOffsetChange = { hijriOffset = it },
                    onNext = { step = 2 }
                )
                2 -> AzanVisualSelectionStep(
                    fajr = azanFajr,
                    dhuhr = azanDhuhr,
                    asr = azanAsr,
                    maghrib = azanMaghrib,
                    isha = azanIsha,
                    onToggle = { key, next ->
                        when (key) {
                            "fajr" -> azanFajr = next
                            "dhuhr" -> azanDhuhr = next
                            "asr" -> azanAsr = next
                            "maghrib" -> azanMaghrib = next
                            "isha" -> azanIsha = next
                        }
                    },
                    onNext = { step = 3 }
                )
                3 -> NotificationAndThemeStep(
                    selectedThemeId = selectedNotifThemeId,
                    enablePersistentNotif = enablePersistentNotif,
                    usePersianDigits = usePersianDigits,
                    onSelectTheme = { selectedNotifThemeId = it },
                    onEnablePersistentNotif = { enablePersistentNotif = it },
                    onNext = { step = 4 }
                )
                4 -> DisplayAndBatteryGuidanceStep(
                    onNext = { step = 5 }
                )
                else -> OptionalProfileOnboardingStep(
                    selectedCityName = CitiesCatalog.byId(selectedCityId).nameFa,
                    usePersianDigits = usePersianDigits,
                    onSkip = {
                        onComplete(
                            selectedCityId, "", "", UserGender.UNSPECIFIED, false,
                            azanFajr, azanDhuhr, azanAsr, azanMaghrib, azanIsha,
                            selectedNotifThemeId, enablePersistentNotif, hijriOffset
                        )
                    },
                    onSave = { name, birth, gender, bdayOptIn ->
                        onComplete(
                            selectedCityId, name, birth, gender, bdayOptIn,
                            azanFajr, azanDhuhr, azanAsr, azanMaghrib, azanIsha,
                            selectedNotifThemeId, enablePersistentNotif, hijriOffset
                        )
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HorizonCityStep(
    selectedCityId: String,
    recentCityIds: List<String>,
    usePersianDigits: Boolean,
    onSelectCity: (String) -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    val selectedCity = remember(selectedCityId) { CitiesCatalog.byId(selectedCityId) }
    var showLocationDisclosure by remember { mutableStateOf(false) }
    var showManualSheet by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val detectNearestCity: () -> Unit = {
        val loc = getBestLastKnownCoarseLocation(context)
        if (loc != null) {
            val nearest = CitiesCatalog.nearestCity(loc.latitude, loc.longitude)
            onSelectCity(nearest.id)
            statusMessage = "نزدیک‌ترین افق شناسایی شد: ${nearest.nameFa} (${nearest.provinceFa})"
        } else {
            statusMessage = "موقعیت تقریبی آماده نبود؛ لطفاً شهر خود را با گزینه «تنظیم دستی» انتخاب کنید."
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            detectNearestCity()
        } else {
            statusMessage = "بدون نیاز به GPS هم می‌توانید شهر را از فهرست آفلاین انتخاب کنید."
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "۱. تنظیم افق شهر",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "اوقات شرعی، قبله‌نما و ساعت رسمی شهر شما بر اساس این افق محاسبه می‌شوند. می‌توانید به‌صورت خودکار یا دستی از میان ۲٬۳۹۴ شهر آفلاین انتخاب کنید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) detectNearestCity()
                            else showLocationDisclosure = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("onboarding_auto_city_btn")
                    ) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تنظیم خودکار")
                    }
                    Button(
                        onClick = { showManualSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("onboarding_manual_city_btn")
                    ) {
                        Icon(Icons.Rounded.LocationCity, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تنظیم دستی")
                    }
                }
            }

            item {
                PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationCity,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "افق فعلی انتخاب‌شده",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${selectedCity.nameFa} (${selectedCity.provinceFa} • ${selectedCity.countryFa})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "منطقه زمانی: ${formatZoneOffsetLabel(selectedCity.timeZoneId, usePersianDigits)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (statusMessage != null) {
                item {
                    PersianBadgeTag(label = statusMessage!!, color = MaterialTheme.colorScheme.secondary)
                }
            }

            item {
                Text("شهرهای پرکاربرد:", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(CitiesCatalog.featuredPopularCities().take(12), key = { it.id }) { city ->
                        FilterChip(
                            selected = city.id == selectedCityId,
                            onClick = { onSelectCity(city.id) },
                            label = { Text(city.nameFa) }
                        )
                    }
                }
            }
        }

        OnboardingBottomButtonBar(
            primaryLabel = "تأیید افق ${selectedCity.nameFa} و ادامه",
            onPrimaryClick = onNext,
            primaryTestTag = "onboarding_city_continue"
        )
    }

    if (showLocationDisclosure) {
        AlertDialog(
            onDismissRequest = { showLocationDisclosure = false },
            title = { Text("یافتن نزدیک‌ترین افق شهر") },
            text = {
                Text("سجده سحر فقط برای انتخاب خودکار نزدیک‌ترین شهر از فهرست آفلاین، موقعیت تقریبی دستگاه را می‌خواند و هیچ داده‌ای را به بیرون ارسال یا ذخیره نمی‌کند.")
            },
            confirmButton = {
                Button(onClick = {
                    showLocationDisclosure = false
                    locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                }) { Text("ادامه") }
            },
            dismissButton = {
                TextButton(onClick = { showLocationDisclosure = false }) { Text("انصراف") }
            }
        )
    }

    if (showManualSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showManualSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.88f)
            ) {
                CitySelectorPanel(
                    selectedCityId = selectedCityId,
                    recentCityIds = recentCityIds,
                    usePersianDigits = usePersianDigits,
                    onSelectCity = { city ->
                        onSelectCity(city.id)
                        showManualSheet = false
                    },
                    headerContent = {
                        Text(
                            text = "انتخاب دستی شهر و افق شرعی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                )
            }
        }
    }
}

@Composable
private fun DateTimeVerificationStep(
    selectedCityId: String,
    hijriOffset: Int,
    usePersianDigits: Boolean,
    onHijriOffsetChange: (Int) -> Unit,
    onNext: () -> Unit
) {
    val city = remember(selectedCityId) { CitiesCatalog.byId(selectedCityId) }
    var nowSec by remember { mutableIntStateOf(PrayerTimesEngine.currentLocalSeconds(city.timeZoneId)) }
    LaunchedEffect(city.timeZoneId) {
        while (true) {
            nowSec = PrayerTimesEngine.currentLocalSeconds(city.timeZoneId)
            delay(1000L)
        }
    }
    val jdn = remember(city.timeZoneId) { PersianCalendarEngine.todayJdn(TimeZone.getTimeZone(city.timeZoneId)) }
    val info = remember(jdn, hijriOffset) { PersianCalendarEngine.getFullDate(jdn, hijriOffset) }
    val weekday = PersianCalendarEngine.persianWeekDays.getOrElse(info.dayOfWeekIndex) { "" }
    val timeStr = PersianCalendarEngine.formatDigits(
        "%02d:%02d:%02d".format(nowSec / 3600, (nowSec % 3600) / 60, nowSec % 60),
        usePersianDigits
    )

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "۲. تنظیم و بررسی تاریخ و ساعت",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "لطفاً درستی تاریخ و ساعت افق ${city.nameFa} را بررسی کنید. در صورت نیاز می‌توانید اختلاف رؤیت هلال قمری را تنظیم نمایید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.surface) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "ساعت محلی فعلی",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = timeStr,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "$weekday ${PersianCalendarEngine.formatPersianFull(info.persian, usePersianDigits)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "قمری: ${PersianCalendarEngine.formatHijriFull(info.hijri, usePersianDigits)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "میلادی: ${PersianCalendarEngine.formatGregorianFull(info.gregorian, usePersianDigits)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "منطقه زمانی: ${formatZoneOffsetLabel(city.timeZoneId, usePersianDigits)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                PersianHairlineFrame {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تطبیق تاریخ قمری", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "در صورت تفاوت یک روزه تقویم قمری از ±۲ تنظیم کنید",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { onHijriOffsetChange((hijriOffset - 1).coerceIn(-2, 2)) }) {
                                Icon(Icons.Rounded.Remove, contentDescription = "کاهش یک روز قمری")
                            }
                            Text(
                                text = PersianCalendarEngine.formatDigits(
                                    (if (hijriOffset > 0) "+" else "") + hijriOffset.toString(),
                                    usePersianDigits
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { onHijriOffsetChange((hijriOffset + 1).coerceIn(-2, 2)) }) {
                                Icon(Icons.Rounded.Add, contentDescription = "افزایش یک روز قمری")
                            }
                        }
                    }
                }
            }
        }

        OnboardingBottomButtonBar(
            primaryLabel = "تاریخ و ساعت صحیح است • مرحله بعد",
            onPrimaryClick = onNext,
            primaryTestTag = "onboarding_datetime_continue"
        )
    }
}

private data class AzanVisualCardSpec(
    val key: String,
    val titleFa: String,
    val subtitleFa: String,
    val enabled: Boolean,
    val skyColors: List<Color>,
    val sunColor: Color,
    val isNight: Boolean
)

@Composable
private fun AzanVisualSelectionStep(
    fajr: Boolean,
    dhuhr: Boolean,
    asr: Boolean,
    maghrib: Boolean,
    isha: Boolean,
    onToggle: (String, Boolean) -> Unit,
    onNext: () -> Unit
) {
    val specs = listOf(
        AzanVisualCardSpec("fajr", "اذان صبح", "طلوع فجر", fajr, listOf(Color(0xFF142D4C), Color(0xFF385170), Color(0xFF8AA8C9)), Color(0xFFFFE082), true),
        AzanVisualCardSpec("dhuhr", "اذان ظهر", "نیمروز روشن", dhuhr, listOf(Color(0xFF0A74B0), Color(0xFF35A2D6), Color(0xFF9FE0F7)), Color(0xFFFFD54F), false),
        AzanVisualCardSpec("asr", "اذان عصر", "بعدازظهر آرام", asr, listOf(Color(0xFF28748A), Color(0xFFD99A4E), Color(0xFFF5D08A)), Color(0xFFFFB74D), false),
        AzanVisualCardSpec("maghrib", "اذان مغرب", "غروب شفق", maghrib, listOf(Color(0xFF3A1C4E), Color(0xFFB8434E), Color(0xFFF2994A)), Color(0xFFFF7043), false),
        AzanVisualCardSpec("isha", "اذان عشاء", "شامگاه آرام", isha, listOf(Color(0xFF091526), Color(0xFF162D4A), Color(0xFF29486D)), Color(0xFFFCE38A), true)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "۳. تنظیم پخش اذان‌گو",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "اعلان و هشدار کدام اوقات شرعی برای شما فعال باشند؟ کارت‌های رنگی یعنی فعال و کارت‌های خاکستری یعنی غیرفعال.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(specs.chunked(2)) { rowPair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowPair.forEach { card ->
                        AzanIllustratedToggleCard(
                            spec = card,
                            onClick = { onToggle(card.key, !card.enabled) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowPair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        OnboardingBottomButtonBar(
            primaryLabel = "تأیید و ادامه",
            onPrimaryClick = onNext,
            primaryTestTag = "onboarding_azan_continue"
        )
    }
}

@Composable
private fun AzanIllustratedToggleCard(
    spec: AzanVisualCardSpec,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBrush = Brush.verticalGradient(spec.skyColors)
    val mutedBrush = Brush.verticalGradient(listOf(Color(0xFF7B8187), Color(0xFF9EA5AB)))

    Box(
        modifier = modifier
            .height(118.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (spec.enabled) activeBrush else mutedBrush)
            .border(
                width = if (spec.enabled) 2.dp else 0.8.dp,
                color = if (spec.enabled) Color(0xFFF2C14E) else Color.White.copy(alpha = 0.25f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .testTag("onboarding_azan_${spec.key}")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sunCenter = Offset(size.width * 0.22f, size.height * 0.34f)
            if (spec.enabled) {
                drawCircle(
                    color = spec.sunColor.copy(alpha = 0.24f),
                    radius = size.minDimension * 0.30f,
                    center = sunCenter
                )
                drawCircle(
                    color = spec.sunColor,
                    radius = size.minDimension * 0.14f,
                    center = sunCenter
                )
                if (spec.isNight) {
                    drawCircle(
                        color = spec.skyColors.first(),
                        radius = size.minDimension * 0.11f,
                        center = Offset(sunCenter.x + size.minDimension * 0.06f, sunCenter.y - size.minDimension * 0.04f)
                    )
                }
            } else {
                drawCircle(
                    color = Color.White.copy(alpha = 0.30f),
                    radius = size.minDimension * 0.13f,
                    center = sunCenter
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = spec.titleFa,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = spec.subtitleFa,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
            if (spec.enabled) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "فعال",
                    tint = Color(0xFFFFE082),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun NotificationAndThemeStep(
    selectedThemeId: String,
    enablePersistentNotif: Boolean,
    usePersianDigits: Boolean,
    onSelectTheme: (String) -> Unit,
    onEnablePersistentNotif: (Boolean) -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    var skipChecked by remember { mutableStateOf(false) }
    var notifGranted by remember {
        mutableStateOf(
            NotificationManagerCompat.from(context).areNotificationsEnabled() &&
                (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
        )
    }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
        if (granted) {
            skipChecked = false
            onEnablePersistentNotif(true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "۴. تنظیمات اعلان‌ها و ظاهر نوار بالا",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "برای نمایش تقویم روز، شیفت کاری و اوقات شرعی در منوی کشویی بالای گوشی و صفحه قفل، مجوز اعلان و طرح دلخواه خود را انتخاب کنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.surface) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text("نمایش دائمی در منوی بالای گوشی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            }
                            Switch(
                                checked = enablePersistentNotif,
                                onCheckedChange = { want ->
                                    if (!want) {
                                        onEnablePersistentNotif(false)
                                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        skipChecked = false
                                        onEnablePersistentNotif(true)
                                    }
                                }
                            )
                        }
                        if (!notifGranted) {
                            Button(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        openOnboardingNotificationSettings(context)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("onboarding_request_notif_btn")
                            ) {
                                Text("دریافت مجوز اعلان‌ها")
                            }
                        } else {
                            PersianBadgeTag(label = "مجوز اعلان‌های دستگاه فعال است", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            item {
                PersianHairlineFrame {
                    NotificationThemePickerSection(
                        selectedThemeId = selectedThemeId,
                        usePersianDigits = usePersianDigits,
                        onSelectTheme = { onSelectTheme(it.id) },
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            skipChecked = !skipChecked
                            if (skipChecked) onEnablePersistentNotif(false)
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = skipChecked,
                        onCheckedChange = {
                            skipChecked = it
                            if (it) onEnablePersistentNotif(false)
                        }
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "فعلاً نمی‌خواهم تنظیمات نوار اعلان را فعال کنم",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        OnboardingBottomButtonBar(
            primaryLabel = "تأیید و ادامه",
            onPrimaryClick = onNext,
            primaryTestTag = "onboarding_notif_continue"
        )
    }
}

@Composable
private fun DisplayAndBatteryGuidanceStep(
    onNext: () -> Unit
) {
    val context = LocalContext.current
    var skipChecked by remember { mutableStateOf(false) }
    var refreshTick by remember { mutableIntStateOf(0) }

    val exactAlarmGranted = remember(refreshTick) { PersonalAlarmScheduler.canScheduleExact(context) }
    val fullScreenGranted = remember(refreshTick) { SabaNotificationHelper.canUseFullScreen(context) }
    val batteryUnrestricted = remember(refreshTick) {
        val pm = context.getSystemService(PowerManager::class.java)
        pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "۵. تنظیمات نمایش و پایداری زنگ‌ها",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                PersianBadgeTag(
                    label = "دستگاه: ${Build.MODEL} • اندروید ${Build.VERSION.RELEASE}",
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "برای به صدا درآمدن دقیق اذان، زنگ‌های شخصی و نمایش پایدار نوار وضعیت و شیفت کاری در صفحه قفل، در صورت نیاز گزینه‌های زیر را بررسی کنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                ReliabilityActionCard(
                    icon = Icons.Rounded.Schedule,
                    title = "زنگ دقیق اوقات شرعی و شیفت",
                    subtitle = if (exactAlarmGranted) "هم‌اکنون فعال است" else "در اندروید ۱۲ به بالا برای دقت ثانیه‌ای پیشنهاد می‌شود",
                    isOk = exactAlarmGranted,
                    actionLabel = "تنظیم زنگ دقیق",
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                )
                            }
                        } else {
                            openOnboardingAppDetails(context)
                        }
                        refreshTick++
                    }
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                item {
                    ReliabilityActionCard(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "نمایش تمام‌صفحه هنگام زنگ روی صفحه قفل",
                        subtitle = if (fullScreenGranted) "هم‌اکنون فعال است" else "برای باز شدن صفحه آرام اذان و زنگ روی صفحه قفل",
                        isOk = fullScreenGranted,
                        actionLabel = "تنظیم نمایش تمام‌صفحه",
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                )
                            }
                            refreshTick++
                        }
                    )
                }
            }

            item {
                ReliabilityActionCard(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = "تنظیمات باتری سیستم (اختیاری)",
                    subtitle = if (batteryUnrestricted) "بدون محدودیت باتری" else "برای جلوگیری از بسته شدن ویجت و نوار اعلان در گوشی‌هایی مانند شیائومی و سامسونگ",
                    isOk = batteryUnrestricted,
                    actionLabel = "باز کردن تنظیمات باتری",
                    onClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                        }.onFailure { openOnboardingAppDetails(context) }
                        refreshTick++
                    }
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { skipChecked = !skipChecked }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = skipChecked, onCheckedChange = { skipChecked = it })
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "فعلاً نمی‌خواهم تنظیمات نمایش و باتری را انجام دهم",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        OnboardingBottomButtonBar(
            primaryLabel = "تأیید و ادامه",
            onPrimaryClick = onNext,
            primaryTestTag = "onboarding_reliability_continue"
        )
    }
}

@Composable
private fun ReliabilityActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    isOk: Boolean,
    actionLabel: String,
    onClick: () -> Unit
) {
    PersianHairlineFrame {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            if (isOk) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = "فعال", tint = MaterialTheme.colorScheme.primary)
            } else {
                OutlinedButton(
                    onClick = onClick,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(actionLabel, maxLines = 1)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionalProfileOnboardingStep(
    selectedCityName: String,
    usePersianDigits: Boolean,
    onSkip: () -> Unit,
    onSave: (String, String, UserGender, Boolean) -> Unit
) {
    var displayName by remember { mutableStateOf("") }
    // Pre-populated with screenshot default: چهارشنبه ۲۴ آذر ۱۳۶۱ (1361-09-24), cleanly editable/deletable
    var birthYear by remember { mutableStateOf(ShiftPresetsCatalog.DEFAULT_BIRTH_YEAR.toString()) }
    var birthMonth by remember { mutableStateOf(ShiftPresetsCatalog.DEFAULT_BIRTH_MONTH.toString().padStart(2, '0')) }
    var birthDay by remember { mutableStateOf(ShiftPresetsCatalog.DEFAULT_BIRTH_DAY.toString().padStart(2, '0')) }
    var gender by remember { mutableStateOf(UserGender.UNSPECIFIED) }
    var birthdayReminder by remember { mutableStateOf(true) }

    val validatedBirth = remember(birthYear, birthMonth, birthDay) {
        parseJalaliBirthInput(birthYear, birthMonth, birthDay)
    }
    val hasPartialBirth = (birthYear.isNotBlank() || birthMonth.isNotBlank() || birthDay.isNotBlank())
    val birthError = hasPartialBirth && validatedBirth == null

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "۶. مشخصات اختیاری و تاریخ تولد",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "افق شهر: $selectedCityName — این گام کاملاً اختیاری است و هر زمان قابل ویرایش یا حذف است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                PersianHairlineFrame(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "حریم خصوصی",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ذخیره‌سازی ۱۰۰٪ محلی و خصوصی",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "اطلاعات شما فقط روی گوشی می‌ماند، به هیچ سروری فرستاده نمی‌شود و در اعلان صفحه قفل نمایش داده نمی‌شود.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                var showBirthPicker by remember { mutableStateOf(false) }
                val gregLabel = validatedBirth?.let { jalaliIsoToGregorianLabel(it, usePersianDigits) }
                val fullJalaliWithWeekday = validatedBirth?.let { iso ->
                    val p = iso.split("-")
                    val jy = p[0].toInt()
                    val jm = p[1].toInt()
                    val jd = p[2].toInt()
                    val jdn = PersianCalendarEngine.persianToJdn(jy, jm, jd)
                    val dow = PersianCalendarEngine.persianWeekDays.getOrElse(
                        PersianCalendarEngine.getFullDate(jdn, 0).dayOfWeekIndex
                    ) { "" }
                    "$dow ${PersianCalendarEngine.formatPersianFull(PersianDate(jy, jm, jd), usePersianDigits)}"
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("تاریخ تولد شمسی (اختیاری)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showBirthPicker = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("onboarding_birth_picker_btn")
                        ) {
                            Text(fullJalaliWithWeekday ?: "انتخاب از تقویم شمسی", maxLines = 1)
                        }
                        if (hasPartialBirth) {
                            OutlinedButton(
                                onClick = {
                                    birthYear = ""; birthMonth = ""; birthDay = ""
                                    birthdayReminder = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("حذف")
                            }
                        }
                    }
                    if (gregLabel != null) {
                        Text(
                            text = "معادل میلادی: $gregLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = birthDay,
                            onValueChange = { birthDay = it.filter(Char::isDigit).take(2) },
                            label = { Text("روز") },
                            singleLine = true,
                            isError = birthError,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = birthMonth,
                            onValueChange = { birthMonth = it.filter(Char::isDigit).take(2) },
                            label = { Text("ماه") },
                            singleLine = true,
                            isError = birthError,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = birthYear,
                            onValueChange = { birthYear = it.filter(Char::isDigit).take(4) },
                            label = { Text("سال") },
                            singleLine = true,
                            isError = birthError,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.4f)
                        )
                    }
                    if (birthError) {
                        Text(
                            text = "لطفاً یک تاریخ شمسی معتبر بین ۱۳۰۰ تا ۱۴۵۰ وارد کنید یا هر سه خانه را خالی بگذارید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                if (showBirthPicker) {
                    PersianDatePickerDialog(
                        title = "انتخاب تاریخ تولد شمسی",
                        initialYear = birthYear.toIntOrNull() ?: ShiftPresetsCatalog.DEFAULT_BIRTH_YEAR,
                        initialMonth = birthMonth.toIntOrNull() ?: ShiftPresetsCatalog.DEFAULT_BIRTH_MONTH,
                        initialDay = birthDay.toIntOrNull() ?: ShiftPresetsCatalog.DEFAULT_BIRTH_DAY,
                        minYear = 1300,
                        maxYear = 1405,
                        usePersianDigits = usePersianDigits,
                        onDismiss = { showBirthPicker = false },
                        onClear = {
                            birthYear = ""; birthMonth = ""; birthDay = ""
                            birthdayReminder = false
                        },
                        onConfirm = { y, m, d ->
                            birthYear = y.toString()
                            birthMonth = m.toString().padStart(2, '0')
                            birthDay = d.toString().padStart(2, '0')
                            showBirthPicker = false
                        }
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("نام نمایشی (اختیاری)", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(40) },
                        label = { Text("نام یا لقب دلخواه") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("جنسیت (اختیاری)", style = MaterialTheme.typography.titleSmall)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            UserGender.MALE to "مرد",
                            UserGender.FEMALE to "زن",
                            UserGender.UNSPECIFIED to "ترجیح می‌دهم نگویم"
                        ).forEach { (opt, label) ->
                            FilterChip(
                                selected = gender == opt,
                                onClick = { gender = opt },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }

            if (validatedBirth != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("روزشمار و تبریک زادروز در تقویم", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "فقط با اختیار شما و کاملاً بدون تبلیغات",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = birthdayReminder,
                            onCheckedChange = { birthdayReminder = it }
                        )
                    }
                }
            }

            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "بدون تبلیغات، بدون ردیابی و بدون نیاز به حساب کاربری.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .border(0.8.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onSkip,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("onboarding_skip_profile")
                ) {
                    Text("رد شدن")
                }
                Button(
                    onClick = {
                        onSave(
                            displayName.trim(),
                            validatedBirth ?: "",
                            gender,
                            birthdayReminder && validatedBirth != null
                        )
                    },
                    enabled = !birthError,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("onboarding_save_profile")
                ) {
                    Text("تأیید و ورود به برنامه")
                }
            }
        }
    }
}

@Composable
private fun OnboardingBottomButtonBar(
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    primaryTestTag: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(0.8.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Button(
                onClick = onPrimaryClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag(primaryTestTag)
            ) {
                Text(primaryLabel, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@SuppressLint("MissingPermission")
private fun getBestLastKnownCoarseLocation(context: Context): Location? {
    val hasCoarse = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.ACCESS_COARSE_LOCATION
    ) == PackageManager.PERMISSION_GRANTED
    if (!hasCoarse) return null
    val lm = context.getSystemService(LocationManager::class.java) ?: return null
    val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER, LocationManager.GPS_PROVIDER)
    return providers.mapNotNull { prov ->
        runCatching { lm.getLastKnownLocation(prov) }.getOrNull()
    }.maxByOrNull { it.time }
}

private fun openOnboardingNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
    }
    runCatching { context.startActivity(intent) }.onFailure { openOnboardingAppDetails(context) }
}

private fun openOnboardingAppDetails(context: Context) {
    runCatching {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        )
    }
}

internal fun parseJalaliBirthInput(yearText: String, monthText: String, dayText: String): String? {
    if (yearText.isBlank() && monthText.isBlank() && dayText.isBlank()) return null
    val y = yearText.toIntOrNull() ?: return null
    val m = monthText.toIntOrNull() ?: return null
    val d = dayText.toIntOrNull() ?: return null
    if (y !in 1300..1450 || m !in 1..12) return null
    val maxDay = PersianCalendarEngine.persianDaysInMonth(y, m)
    if (d !in 1..maxDay) return null
    return "%04d-%02d-%02d".format(y, m, d)
}
