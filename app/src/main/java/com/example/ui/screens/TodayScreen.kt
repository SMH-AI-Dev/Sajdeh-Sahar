package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.db.ShiftTemplateEntity
import com.example.domain.DevotionalCatalog
import com.example.domain.PersianCalendarEngine
import com.example.domain.PersianOccasions
import com.example.domain.PrayerTimesEngine
import com.example.ui.SabaUiState
import com.example.ui.components.AstrolabeArcHeader
import com.example.ui.components.EditorialRowDivider
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.LockScreenPreviewCard
import com.example.ui.components.PersianBadgeTag
import com.example.ui.components.PersianHairlineFrame
import com.example.ui.components.ShamsehDivider
import com.example.ui.components.shiftIconForKey
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SaffronBright
import com.example.ui.theme.TurquoiseBright

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    state: SabaUiState,
    onToggleNotification: (Boolean) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenCitySettings: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenDevotional: () -> Unit,
    onAssignShiftToday: (Long, String) -> Unit,
    onClearShiftToday: () -> Unit,
    onOpenDailyMessageSettings: () -> Unit = onOpenCitySettings,
    modifier: Modifier = Modifier
) {
    var showShiftPicker by remember { mutableStateOf(false) }

    val info = state.todayInfo
    val prefs = state.prefs
    val weekday = PersianCalendarEngine.persianWeekDays.getOrElse(info.dayOfWeekIndex) { "" }
    val monthName = PersianCalendarEngine.persianMonths.getOrElse(info.persian.month - 1) { "" }
    val jalaliDayStr = PersianCalendarEngine.formatDigits(info.persian.day.toString(), prefs.usePersianDigits)
    val jalaliYearStr = PersianCalendarEngine.formatDigits(info.persian.year.toString(), prefs.usePersianDigits)
    val hijriFull = PersianCalendarEngine.formatHijriFull(info.hijri, prefs.usePersianDigits)
    val gregorianFull = PersianCalendarEngine.formatGregorianFull(info.gregorian, prefs.usePersianDigits)
    val todayShift = state.shiftForJdn(state.todayJdn)
    val occasions = PersianOccasions.getOccasions(info)
    val events = state.eventsForJdn(state.todayJdn)
    val dailyMessage = state.todayDailyMessage
    val todayDhikr = remember(info.dayOfWeekIndex) {
        DevotionalCatalog.dhikrForDayIndex(info.dayOfWeekIndex)
    }
    val birthdayCountdown = remember(prefs.profileBirthJalali, state.todayJdn, state.nowSecondsOfDay / 60) {
        if (prefs.profileBirthJalali.isNotBlank()) {
            com.example.domain.ShiftPresetsCatalog.computeBirthdayCountdown(
                birthJalali = prefs.profileBirthJalali,
                todayJdn = state.todayJdn,
                nowSecondsOfDay = state.nowSecondsOfDay
            )
        } else null
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 0. Editorial Masthead
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "سجده سحر",
                        fontFamily = LalezarFontFamily,
                        fontSize = 26.sp,
                        lineHeight = 28.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "The Dawn of Devotion",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Surface(
                    onClick = onOpenCitySettings,
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .border(0.8.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                        .testTag("today_city_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = "انتخاب شهر",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = state.selectedCity.nameFa,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // 1. Asymmetric Nocturnal Horizon Hero with Astrolabe Prayer Arc
        item {
            val next = state.nextPrayer
            val reducedMotion = LocalReducedMotion.current
            val arcProgress by animateFloatAsState(
                targetValue = next.progress,
                animationSpec = if (reducedMotion) snap() else spring(),
                label = "hero_arc_progress"
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(226.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(0.8.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                    .background(EmeraldDeep)
            ) {
                val previewPainter = if (LocalInspectionMode.current) {
                    painterResource(R.drawable.img_calendar_hero)
                } else null
                AsyncImage(
                    model = R.drawable.img_calendar_hero,
                    contentDescription = "تصویر افق سحر",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    EmeraldDeep.copy(alpha = 0.72f),
                                    EmeraldDeep.copy(alpha = 0.86f),
                                    Color(0xFF061615).copy(alpha = 0.94f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "تا ${next.key.labelFa} (${PrayerTimesEngine.formatMinutes(next.targetMinutes, prefs.usePersianDigits)})",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                            Text(
                                text = PrayerTimesEngine.formatCountdown(next.remainingSeconds, prefs.usePersianDigits),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = SaffronBright
                            )
                        }
                        Surface(
                            onClick = { onToggleNotification(!prefs.persistentNotifEnabled) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (prefs.persistentNotifEnabled) {
                                TurquoiseBright.copy(alpha = 0.25f)
                            } else {
                                Color.White.copy(alpha = 0.12f)
                            },
                            modifier = Modifier
                                .border(
                                    0.8.dp,
                                    if (prefs.persistentNotifEnabled) TurquoiseBright.copy(alpha = 0.6f)
                                    else Color.White.copy(alpha = 0.24f),
                                    RoundedCornerShape(8.dp)
                                )
                                .testTag("hero_notif_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (prefs.persistentNotifEnabled) {
                                        Icons.Rounded.NotificationsActive
                                    } else {
                                        Icons.Rounded.NotificationsOff
                                    },
                                    contentDescription = "نوار اعلان دائمی",
                                    tint = if (prefs.persistentNotifEnabled) SaffronBright else Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (prefs.persistentNotifEnabled) "اعلان فعال" else "فعال‌سازی اعلان",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    AstrolabeArcHeader(
                        progress = arcProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = weekday,
                                style = MaterialTheme.typography.labelLarge,
                                color = SaffronBright
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = jalaliDayStr,
                                    fontFamily = LalezarFontFamily,
                                    fontSize = 48.sp,
                                    lineHeight = 50.sp,
                                    color = Color.White
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.padding(bottom = 6.dp)) {
                                    Text(
                                        text = "$monthName $jalaliYearStr",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "$hijriFull  •  $gregorianFull",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.78f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Daily Human-Centered Persian Message (Editorial Typographic Band — respects disable toggle)
        if (prefs.dailyMessageEnabled || dailyMessage.isBirthdayGreeting) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDailyMessageSettings() }
                        .padding(horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ShamsehDivider(
                        starColor = if (dailyMessage.isBirthdayGreeting) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                        }
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (dailyMessage.isBirthdayGreeting) {
                            Icon(
                                imageVector = Icons.Rounded.Cake,
                                contentDescription = "تبریک زادروز",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        PersianBadgeTag(
                            label = dailyMessage.themeLabel,
                            color = if (dailyMessage.isBirthdayGreeting) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = dailyMessage.text,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp),
                        fontWeight = if (dailyMessage.isBirthdayGreeting) FontWeight.Bold else FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(horizontal = 10.dp)
                            .testTag("today_daily_message")
                    )
                    Spacer(Modifier.height(12.dp))
                    ShamsehDivider()
                }
            }
        }

        // 2b. Birthday Countdown Card when DOB is configured (ad-free & local-only)
        if (birthdayCountdown != null) {
            item {
                PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenCalendar() }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("today_birthday_countdown"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cake,
                            contentDescription = "روزشمار تولد",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        val text = if (birthdayCountdown.isTodayBirthday) {
                            "امروز زادروز شماست؛ روزتان مبارک و سرشار از آرامش"
                        } else {
                            val d = PersianCalendarEngine.formatDigits(birthdayCountdown.daysLeft.toString(), prefs.usePersianDigits)
                            val h = PersianCalendarEngine.formatDigits(birthdayCountdown.hoursLeft.toString(), prefs.usePersianDigits)
                            val m = PersianCalendarEngine.formatDigits(birthdayCountdown.minutesLeft.toString(), prefs.usePersianDigits)
                            "روز تولد شما: $d روز و $h ساعت و $m دقیقه مانده"
                        }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 3. Hairline-Framed Prayer Timetable (All 8 key times incl. Asr & Isha)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorialSectionHeader(
                    title = "اوقات شرعی امروز",
                    subtitle = "افق ${state.selectedCity.nameFa} • ${prefs.calculationMethod.titleFa}"
                )
                PersianHairlineFrame {
                    val prayers = state.todayPrayers
                    val rows = listOf(
                        Triple("اذان صبح", prayers.fajrMinutes, state.nextPrayer.key == com.example.domain.PrayerKey.FAJR),
                        Triple("طلوع آفتاب", prayers.sunriseMinutes, state.nextPrayer.key == com.example.domain.PrayerKey.SUNRISE),
                        Triple("اذان ظهر", prayers.dhuhrMinutes, state.nextPrayer.key == com.example.domain.PrayerKey.DHUHR),
                        Triple("اذان عصر", prayers.asrMinutes, false),
                        Triple("غروب آفتاب", prayers.sunsetMinutes, state.nextPrayer.key == com.example.domain.PrayerKey.SUNSET),
                        Triple("اذان مغرب", prayers.maghribMinutes, state.nextPrayer.key == com.example.domain.PrayerKey.MAGHRIB),
                        Triple("اذان عشاء", prayers.ishaMinutes, false),
                        Triple("نیمه‌شب شرعی", prayers.midnightMinutes, state.nextPrayer.key == com.example.domain.PrayerKey.MIDNIGHT)
                    )
                    Column(modifier = Modifier.fillMaxWidth()) {
                        rows.chunked(2).forEachIndexed { rowIdx, pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                pair.forEachIndexed { colIdx, (label, mins, isNext) ->
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(
                                                if (isNext) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                                else Color.Transparent
                                            )
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(if (isNext) 7.dp else 5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isNext) MaterialTheme.colorScheme.secondary
                                                        else MaterialTheme.colorScheme.outline
                                                    )
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isNext) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onBackground
                                            )
                                        }
                                        Text(
                                            text = PrayerTimesEngine.formatMinutes(mins, prefs.usePersianDigits),
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 14.sp,
                                            fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isNext) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (colIdx == 0 && pair.size == 2) {
                                        Box(
                                            modifier = Modifier
                                                .width(0.8.dp)
                                                .height(26.dp)
                                                .background(MaterialTheme.colorScheme.outlineVariant)
                                        )
                                    }
                                }
                            }
                            if (rowIdx < (rows.size + 1) / 2 - 1) {
                                EditorialRowDivider()
                            }
                        }
                    }
                }
            }
        }

        // 4. Today Work Shift Strip (Open editorial accent bar)
        item {
            val accent = todayShift?.second?.let { Color(it.colorHex) }
                ?: MaterialTheme.colorScheme.primary
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EditorialSectionHeader(
                    title = "شیفت کاری امروز",
                    trailing = {
                        TextButton(
                            onClick = { showShiftPicker = true },
                            modifier = Modifier.testTag("today_shift_card")
                        ) {
                            Text(if (todayShift != null) "تغییر / یادداشت" else "انتخاب شیفت")
                        }
                    }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(0.8.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                        .clickable { showShiftPicker = true }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(42.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(accent)
                    )
                    Spacer(Modifier.width(12.dp))
                    Icon(
                        imageVector = todayShift?.second?.let { shiftIconForKey(it.iconKey) }
                            ?: Icons.Rounded.AddCircleOutline,
                        contentDescription = "شیفت کاری امروز",
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = todayShift?.second?.name ?: "هنوز شیفتی برای امروز ثبت نشده",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        val subtitle = when {
                            todayShift != null && todayShift.second.durationMinutes > 0 -> {
                                val span = PersianCalendarEngine.formatDigits(
                                    "${todayShift.second.startTime} تا ${todayShift.second.endTime}",
                                    prefs.usePersianDigits
                                )
                                val note = todayShift.first.note.takeIf { it.isNotBlank() }?.let { " • $it" } ?: ""
                                "$span$note"
                            }
                            todayShift != null -> "روز استراحت" + (todayShift.first.note.takeIf { it.isNotBlank() }?.let { " • $it" } ?: "")
                            else -> "برای انتخاب از الگوهای ذخیره‌شده لمس کنید"
                        }
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 5. Daily Dhikr Editorial Line
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                    .clickable { onOpenDevotional() }
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("today_devotional_card"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.MenuBook,
                    contentDescription = "ذکر و ادعیه روزانه",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ذکر روز ${todayDhikr.dayNameFa}: ${todayDhikr.arabicText}",
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${todayDhikr.meaningFa} • مشاهده دعاها و سوره‌های کوتاه",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 6. Occasions & Personal Events (Open hairline list)
        if (occasions.isNotEmpty() || events.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditorialSectionHeader(
                        title = "مناسبت‌ها و یادآورهای امروز",
                        trailing = {
                            TextButton(
                                onClick = onOpenCalendar,
                                modifier = Modifier.testTag("open_calendar_btn")
                            ) {
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("تقویم")
                            }
                        }
                    )
                    Column(modifier = Modifier.fillMaxWidth()) {
                        occasions.forEach { occ ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (occ.isHoliday) MaterialTheme.colorScheme.error
                                            else MaterialTheme.colorScheme.primary
                                        )
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = occ.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (occ.isHoliday) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onBackground
                                )
                            }
                            EditorialRowDivider()
                        }
                        events.forEach { ev ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(Color(ev.colorHex))
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = if (ev.timeText.isNotBlank()) "${ev.title} (${ev.timeText})" else ev.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            EditorialRowDivider()
                        }
                    }
                }
            }
        }

        // 7. Lock Screen Preview & Quick Controls
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorialSectionHeader(title = "نوار اعلان و صفحه قفل")
                LockScreenPreviewCard(state = state)
                PersianHairlineFrame {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "نمایش دائمی در نوار اعلان",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "تاریخ، شیفت کاری و اذان بعدی روی صفحه قفل",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Switch(
                                checked = prefs.persistentNotifEnabled,
                                onCheckedChange = onToggleNotification,
                                modifier = Modifier.testTag("today_notif_switch")
                            )
                        }
                        EditorialRowDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenNotificationSettings() }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "شخصی‌سازی اقلام نوار اعلان و ویجت‌ها",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showShiftPicker) {
        var noteText by remember(todayShift?.first?.note) {
            mutableStateOf(todayShift?.first?.note ?: "")
        }
        var pickedTemplateId by remember(todayShift?.second?.id) {
            mutableStateOf(todayShift?.second?.id ?: state.shiftTemplates.firstOrNull()?.id)
        }
        ModalBottomSheet(onDismissRequest = { showShiftPicker = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "انتخاب شیفت و یادداشت امروز",
                        style = MaterialTheme.typography.titleLarge
                    )
                    IconButton(onClick = { showShiftPicker = false }) {
                        Icon(Icons.Rounded.Close, contentDescription = "بستن")
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(state.shiftTemplates, key = { it.id }) { tmpl ->
                        ShiftQuickChip(
                            template = tmpl,
                            isSelected = pickedTemplateId == tmpl.id,
                            onClick = { pickedTemplateId = tmpl.id }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("یادداشت امروز (مرخصی ساعتی، تعویض شیفت...)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (todayShift != null) {
                        TextButton(
                            onClick = {
                                onClearShiftToday()
                                showShiftPicker = false
                            }
                        ) {
                            Text("حذف شیفت", color = MaterialTheme.colorScheme.error)
                        }
                    } else {
                        Spacer(Modifier.width(8.dp))
                    }
                    Button(
                        onClick = {
                            pickedTemplateId?.let { onAssignShiftToday(it, noteText.trim()) }
                            showShiftPicker = false
                        },
                        enabled = pickedTemplateId != null,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("ثبت شیفت امروز")
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun ShiftQuickChip(
    template: ShiftTemplateEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color = Color(template.colorHex)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) color else color.copy(alpha = 0.10f),
        modifier = modifier.border(
            width = if (isSelected) 1.5.dp else 0.9.dp,
            color = color.copy(alpha = if (isSelected) 1f else 0.35f),
            shape = RoundedCornerShape(12.dp)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = shiftIconForKey(template.iconKey),
                contentDescription = template.name,
                tint = if (isSelected) Color.White else color,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = template.name,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground
            )
        }
    }
}
