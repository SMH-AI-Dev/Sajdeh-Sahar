package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DevotionalCatalog
import com.example.domain.DevotionalReading
import com.example.domain.PersianCalendarEngine
import com.example.ui.SabaUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.SaffronBright
import com.example.ui.theme.TurquoiseBright

@Composable
fun DevotionalScreen(
    state: SabaUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val prefs = state.prefs
    var selectedTab by remember { mutableIntStateOf(0) }
    var fontScale by remember { mutableFloatStateOf(22f) }
    var todayCounter by remember { mutableIntStateOf(0) }
    var expandedId by remember { mutableStateOf<String?>("dua_salamati") }

    val todayDhikr = remember(state.todayInfo.dayOfWeekIndex) {
        DevotionalCatalog.dhikrForDayIndex(state.todayInfo.dayOfWeekIndex)
    }

    val shareText: (String, String) -> Unit = { title, body ->
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "$title\n\n$body\n\n— سجده سحر | The Dawn of Devotion")
            }
            context.startActivity(Intent.createChooser(intent, "اشتراک‌گذاری"))
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "معنویات و ادعیه",
            subtitle = "ذکر ایام هفته، نیایش‌های منتخب و سوره‌های کوتاه",
            onBack = onBack
        )

        PrimaryTabRow(selectedTabIndex = selectedTab) {
            listOf("ذکر ایام هفته", "ادعیه منتخب", "قرآن کوتاه").forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("devotional_tab_$idx")
                )
            }
        }

        if (selectedTab != 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("اندازه خط عربی:", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.width(8.dp))
                Slider(
                    value = fontScale,
                    onValueChange = { fontScale = it },
                    valueRange = 18f..32f,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = PersianCalendarEngine.formatDigits(fontScale.toInt().toString(), prefs.usePersianDigits),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        when (selectedTab) {
            0 -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Featured Today's Dhikr Card with inline tap counter
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.linearGradient(listOf(EmeraldDeep, Color(0xFF0E4B49))))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                todayCounter = (todayCounter + 1) % (todayDhikr.recommendedCount + 1)
                            }
                            .padding(20.dp)
                            .testTag("today_dhikr_counter_card")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = SaffronBright.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "ذکر امروز (${todayDhikr.dayNameFa})",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = SaffronBright,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                                Row {
                                    IconButton(onClick = { todayCounter = 0 }) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "صفر کردن", tint = Color.White)
                                    }
                                    IconButton(
                                        onClick = {
                                            shareText(
                                                "ذکر روز ${todayDhikr.dayNameFa}",
                                                "${todayDhikr.arabicText}\n${todayDhikr.meaningFa}"
                                            )
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = "اشتراک‌گذاری", tint = Color.White)
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = todayDhikr.arabicText,
                                fontFamily = AmiriFontFamily,
                                fontSize = 28.sp,
                                lineHeight = 44.sp,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = todayDhikr.meaningFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            Surface(
                                shape = CircleShape,
                                color = TurquoiseBright.copy(alpha = 0.26f)
                            ) {
                                val countStr = PersianCalendarEngine.formatDigits(todayCounter.toString(), prefs.usePersianDigits)
                                val targetStr = PersianCalendarEngine.formatDigits(todayDhikr.recommendedCount.toString(), prefs.usePersianDigits)
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = countStr,
                                        fontFamily = LalezarFontFamily,
                                        fontSize = 24.sp,
                                        color = SaffronBright
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "از $targetStr  •  برای شمارش لمس کنید",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // All 7 Days List
                items(DevotionalCatalog.weekdayDhikrs, key = { it.dayIndex }) { item ->
                    val isToday = item.dayIndex == todayDhikr.dayIndex
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isToday) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.dayNameFa,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${PersianCalendarEngine.formatDigits(item.recommendedCount.toString(), prefs.usePersianDigits)} مرتبه",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = item.arabicText,
                                fontFamily = AmiriFontFamily,
                                fontSize = 21.sp,
                                lineHeight = 32.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = item.meaningFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = item.virtueFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }

            1 -> ReadingList(
                items = DevotionalCatalog.duas,
                arabicFontSize = fontScale,
                expandedId = expandedId,
                onToggleExpand = { id -> expandedId = if (expandedId == id) null else id },
                onShare = shareText
            )

            2 -> ReadingList(
                items = DevotionalCatalog.shortSurahs,
                arabicFontSize = fontScale,
                expandedId = expandedId,
                onToggleExpand = { id -> expandedId = if (expandedId == id) null else id },
                onShare = shareText
            )
        }
    }
}

@Composable
private fun ReadingList(
    items: List<DevotionalReading>,
    arabicFontSize: Float,
    expandedId: String?,
    onToggleExpand: (String) -> Unit,
    onShare: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items, key = { it.id }) { reading ->
            val isExpanded = expandedId == reading.id
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleExpand(reading.id) }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reading.titleFa, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                reading.subtitleFa,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                onShare(
                                    reading.titleFa,
                                    reading.arabicLines.joinToString("\n") + "\n\n" + reading.reflectionFa
                                )
                            }
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = "اشتراک‌گذاری", tint = MaterialTheme.colorScheme.primary)
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (isExpanded) "بستن" else "باز کردن"
                        )
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    reading.arabicLines.forEach { line ->
                                        Text(
                                            text = line,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = arabicFontSize.sp,
                                            lineHeight = (arabicFontSize * 1.65f).sp,
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = reading.reflectionFa,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
