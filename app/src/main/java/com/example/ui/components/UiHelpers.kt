package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import com.example.domain.NotificationBarTheme
import com.example.domain.NotificationThemesCatalog
import com.example.domain.PersianCalendarEngine
import com.example.domain.PersianOccasions
import com.example.domain.PrayerTimesEngine
import com.example.ui.SabaUiState
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicMidnight
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TurquoiseBright

val ShiftColorPalette: List<Long> = listOf(
    0xFF0E7C76,
    0xFFD99A4E,
    0xFF39509A,
    0xFF4A9D6F,
    0xFFC83E4D,
    0xFF7B4DA8,
    0xFF1F8EC2,
    0xFFB35C2A
)

val ShiftIconOptions: List<Pair<String, String>> = listOf(
    "sun" to "صبح",
    "twilight" to "عصر",
    "moon" to "شب",
    "rest" to "استراحت",
    "bolt" to "اضافه",
    "work" to "کاری"
)

fun shiftIconForKey(key: String): ImageVector = when (key) {
    "sun" -> Icons.Rounded.WbSunny
    "twilight" -> Icons.Rounded.Brightness4
    "moon" -> Icons.Rounded.Bedtime
    "rest" -> Icons.Rounded.SelfImprovement
    "bolt" -> Icons.Rounded.Bolt
    else -> Icons.Rounded.WorkOutline
}

/**
 * Live preview card showing how the persistent notification looks on the Android lock screen
 * and pulled-down notification shade using the chosen [NotificationBarTheme].
 */
@Composable
fun LockScreenPreviewCard(
    state: SabaUiState,
    modifier: Modifier = Modifier
) {
    val prefs = state.prefs
    val info = state.todayInfo
    val theme = remember(prefs.notifThemeId) { NotificationThemesCatalog.byId(prefs.notifThemeId) }
    var previewExpanded by remember { mutableStateOf(true) }

    val weekday = PersianCalendarEngine.persianWeekDays.getOrElse(info.dayOfWeekIndex) { "" }
    val jalaliText = "$weekday ${PersianCalendarEngine.formatPersianFull(info.persian, prefs.usePersianDigits)}"
    val dayStr = PersianCalendarEngine.formatDigits(info.persian.day.toString(), prefs.usePersianDigits)
    val hijriText = PersianCalendarEngine.formatHijriFull(info.hijri, prefs.usePersianDigits)
    val gregorianText = PersianCalendarEngine.formatGregorianFull(info.gregorian, prefs.usePersianDigits)
    val todayShift = state.shiftForJdn(state.todayJdn)
    val prayers = state.todayPrayers
    val nextPrayer = state.nextPrayer
    val nextTime = PrayerTimesEngine.formatMinutes(nextPrayer.targetMinutes, prefs.usePersianDigits)
    val occasions = PersianOccasions.getOccasions(info)

    val clockH = (state.nowSecondsOfDay / 3600)
    val clockM = (state.nowSecondsOfDay % 3600) / 60
    val clockStr = PersianCalendarEngine.formatDigits("%02d:%02d".format(clockH, clockM), prefs.usePersianDigits)

    val includePublicNote = prefs.notifShowShiftNotesPublic || !prefs.showOnLockScreen
    val noteSuffix = if (includePublicNote) {
        todayShift?.first?.note?.takeIf { it.isNotBlank() }?.let { " — $it" } ?: ""
    } else ""

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(CosmicMidnight, EmeraldDeep, Color(0xFF0A242E))
                )
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = CosmicGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "پیش‌نمایش صفحه قفل و منوی بالای گوشی",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = { previewExpanded = !previewExpanded },
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (previewExpanded) "نمای باز" else "نمای بسته",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                            Spacer(Modifier.width(2.dp))
                            Icon(
                                imageVector = if (previewExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "تغییر نمای بسته و باز",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (prefs.persistentNotifEnabled) TurquoiseBright.copy(alpha = 0.22f)
                        else Color.White.copy(alpha = 0.10f)
                    ) {
                        Text(
                            text = if (prefs.persistentNotifEnabled) "فعال" else "خاموش",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (prefs.persistentNotifEnabled) TurquoiseBright else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = clockStr,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 32.sp,
                color = Color.White,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(10.dp))

            // Simulated Notification Card matching RemoteViews theme
            val badgeShape = if (theme.isCircularBadge) CircleShape else RoundedCornerShape(10.dp)
            val isDarkOuter = theme.outerBgHex in listOf(0xFF0C181CL, 0xFF121417L)
            val footerColor = if (isDarkOuter) Color(0xFFD0D8DC) else Color(0xFF3A4954)

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(theme.outerBgHex),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = Color(theme.accentHex),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "سجده سحر • ${theme.nameFa}",
                                style = MaterialTheme.typography.labelSmall,
                                color = footerColor
                            )
                        }
                        Text(
                            text = state.selectedCity.nameFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = footerColor
                        )
                    }
                    Spacer(Modifier.height(6.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(theme.bannerBgHex))
                            .border(1.dp, Color(theme.bannerBorderHex), RoundedCornerShape(14.dp))
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(badgeShape)
                                    .background(Color(theme.dayBadgeBgHex))
                                    .border(1.2.dp, Color(theme.dayBadgeBorderHex), badgeShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayStr,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(theme.dayBadgeTextHex)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (prefs.notifShowJalali) jalaliText else "سجده سحر",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(theme.primaryTextHex),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (prefs.notifShowShift) {
                                        Spacer(Modifier.width(6.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(theme.shiftPillBgHex)
                                        ) {
                                            Text(
                                                text = todayShift?.second?.name ?: "بدون شیفت",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(theme.shiftPillTextHex),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(3.dp))
                                val subLine = buildList {
                                    if (prefs.notifShowGregorian) add(gregorianText)
                                    if (prefs.notifShowHijri) add(hijriText)
                                    if (!previewExpanded && prefs.notifShowNextPrayer) {
                                        add("${nextPrayer.key.labelFa} $nextTime")
                                    }
                                    if (isEmpty()) add(gregorianText)
                                }.joinToString(" ، ")
                                Text(
                                    text = subLine,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(theme.secondaryTextHex),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (previewExpanded && prefs.notifShowShift) {
                            Spacer(Modifier.height(6.dp))
                            val shiftDetail = if (todayShift != null) {
                                val tmpl = todayShift.second
                                val timePart = if (tmpl.durationMinutes > 0) {
                                    " • ${PersianCalendarEngine.formatDigits("${tmpl.startTime} تا ${tmpl.endTime}", prefs.usePersianDigits)}"
                                } else " • استراحت"
                                "شیفت کاری امروز: ${tmpl.name}$timePart$noteSuffix"
                            } else {
                                "شیفت کاری امروز: ثبت‌نشده"
                            }
                            Text(
                                text = shiftDetail,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(theme.accentHex),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (previewExpanded && prefs.notifShowNextPrayer) {
                        Spacer(Modifier.height(6.dp))
                        val columns = listOf(
                            "صبح" to prayers.fajrMinutes,
                            "طلوع" to prayers.sunriseMinutes,
                            "ظهر" to prayers.dhuhrMinutes,
                            "غروب" to prayers.sunsetMinutes,
                            "مغرب" to prayers.maghribMinutes,
                            "نیمه‌شب" to prayers.midnightMinutes
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(theme.bannerBgHex))
                                .border(1.dp, Color(theme.bannerBorderHex), RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            columns.forEachIndexed { idx, (lbl, mins) ->
                                val isHighlight = idx == 2 || idx == 4
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = lbl,
                                        fontSize = 10.sp,
                                        color = Color(theme.secondaryTextHex),
                                        maxLines = 1
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = PrayerTimesEngine.formatMinutes(mins, prefs.usePersianDigits),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isHighlight) Color(theme.accentHex) else Color(theme.primaryTextHex),
                                        maxLines = 1
                                    )
                                }
                                if (idx < columns.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .width(0.8.dp)
                                            .height(24.dp)
                                            .background(Color(theme.primaryTextHex).copy(alpha = 0.22f))
                                    )
                                }
                            }
                        }
                    }

                    if (previewExpanded && prefs.notifShowOccasion && occasions.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "مناسبت: ${occasions.first().title}",
                            style = MaterialTheme.typography.labelSmall,
                            color = footerColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable 10-theme selector strip for Android notification bar & lock-screen appearance.
 */
@Composable
fun NotificationThemePickerSection(
    selectedThemeId: String,
    usePersianDigits: Boolean,
    onSelectTheme: (NotificationBarTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "طرح و رنگ نوار اعلان بالایی گوشی (۱۰ مدل متنوع)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "هنگام پایین کشیدن نوار اعلان بالای گوشی، تاریخ، شیفت کاری و ۶ وقت شرعی با این طرح نمایش داده می‌شوند.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(NotificationThemesCatalog.themes, key = { it.id }) { theme ->
                val selected = theme.id == selectedThemeId
                val numStr = PersianCalendarEngine.formatDigits(theme.indexNumber.toString(), usePersianDigits)
                val badgeShape = if (theme.isCircularBadge) CircleShape else RoundedCornerShape(8.dp)

                Surface(
                    onClick = { onSelectTheme(theme) },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .width(154.dp)
                        .border(
                            width = if (selected) 2.dp else 0.9.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .testTag("notif_theme_card_${theme.id}")
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(theme.outerBgHex))
                                .padding(6.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(Color(theme.bannerBgHex))
                                        .border(0.8.dp, Color(theme.bannerBorderHex), RoundedCornerShape(7.dp))
                                        .padding(5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(badgeShape)
                                            .background(Color(theme.dayBadgeBgHex))
                                            .border(0.8.dp, Color(theme.dayBadgeBorderHex), badgeShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = PersianCalendarEngine.formatDigits("24", usePersianDigits),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(theme.dayBadgeTextHex)
                                        )
                                    }
                                    Spacer(Modifier.width(5.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "سجده سحر",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(theme.primaryTextHex),
                                            maxLines = 1
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color(theme.shiftPillBgHex)
                                        ) {
                                            Text(
                                                text = "شیفت صبح",
                                                fontSize = 7.sp,
                                                color = Color(theme.shiftPillTextHex),
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(theme.bannerBgHex))
                                        .padding(vertical = 3.dp, horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    repeat(6) { idx ->
                                        Box(
                                            modifier = Modifier
                                                .size(width = 12.dp, height = 4.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (idx == 2 || idx == 4) Color(theme.accentHex)
                                                    else Color(theme.secondaryTextHex).copy(alpha = 0.7f)
                                                )
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "$numStr. ${theme.nameFa}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "انتخاب‌شده",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = theme.styleLabelFa,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Start
                        )
                    }
                }
            }
        }
    }
}
