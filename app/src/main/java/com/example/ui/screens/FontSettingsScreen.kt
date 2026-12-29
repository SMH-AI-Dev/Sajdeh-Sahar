package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prefs.SabaPreferences
import com.example.domain.PersianCalendarEngine
import com.example.ui.SabaUiState
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.PersianBadgeTag
import com.example.ui.components.PersianHairlineFrame
import com.example.ui.theme.PersianFontCatalog
import kotlin.math.roundToInt

@Composable
fun FontSettingsScreen(
    state: SabaUiState,
    onUpdatePrefs: ((SabaPreferences) -> SabaPreferences) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val prefs = state.prefs
    var targetSlot by remember { mutableIntStateOf(0) } // 0 = body, 1 = title
    val selectedBody = remember(prefs.bodyFontId) { PersianFontCatalog.byId(prefs.bodyFontId) }
    val selectedTitle = remember(prefs.titleFontId) { PersianFontCatalog.byId(prefs.titleFontId) }
    val systemScale = LocalDensity.current.fontScale
    val scalePercent = (prefs.fontScaleFactor * 100f).roundToInt()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader(
            title = "فونت و خوانایی فارسی",
            subtitle = "۱۰ قلم تأییدشده آفلاین با پوشش کامل حروف و ارقام فارسی",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live combined preview
            item {
                PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.surface) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PersianBadgeTag(
                            label = "پیش‌نمایش زنده (${selectedTitle.nameFa} / ${selectedBody.nameFa})",
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "سجده سحر — آرامشِ آغاز روز",
                            fontFamily = selectedTitle.family,
                            fontSize = (24f * prefs.fontScaleFactor).sp,
                            lineHeight = (32f * prefs.fontScaleFactor * selectedTitle.lineHeightBoost).sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "پژوهش و گشت‌وگذار در تقویم شمسی، قمری و میلادی با حروف گ، چ، پ، ژ و ارقام ۰۱۲۳۴۵۶۷۸۹.",
                            fontFamily = selectedBody.family,
                            fontSize = (14f * prefs.fontScaleFactor).sp,
                            lineHeight = (22f * prefs.fontScaleFactor * selectedBody.lineHeightBoost).sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Global font scale layered on Android accessibility fontScale
            item {
                PersianHairlineFrame {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("اندازه نوشته‌ها در کل برنامه", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                text = PersianCalendarEngine.formatDigits("$scalePercent%", prefs.usePersianDigits),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "این تنظیم روی مقیاس فونت سیستم گوشی (${PersianCalendarEngine.formatDigits("%.1fx".format(systemScale), prefs.usePersianDigits)}) اعمال می‌شود تا دسترس‌پذیری اندروید حفظ گردد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = prefs.fontScaleFactor,
                            onValueChange = { v ->
                                val snapped = ((v * 20f).roundToInt() / 20f).coerceIn(
                                    PersianFontCatalog.MIN_SCALE,
                                    PersianFontCatalog.MAX_SCALE
                                )
                                onUpdatePrefs { it.copy(fontScaleFactor = snapped) }
                            },
                            valueRange = PersianFontCatalog.MIN_SCALE..PersianFontCatalog.MAX_SCALE,
                            steps = 9,
                            modifier = Modifier.testTag("font_scale_slider")
                        )
                        OutlinedButton(
                            onClick = {
                                onUpdatePrefs {
                                    it.copy(
                                        bodyFontId = PersianFontCatalog.DEFAULT_BODY_FONT_ID,
                                        titleFontId = PersianFontCatalog.DEFAULT_TITLE_FONT_ID,
                                        fontScaleFactor = 1.0f
                                    )
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("font_reset_btn")
                        ) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("بازگردانی فونت و اندازه به پیش‌فرض")
                        }
                    }
                }
            }

            // Body vs Title slot selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditorialSectionHeader(title = "انتخاب فونت از میان ۱۰ قلم تأییدشده")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = targetSlot == 0,
                            onClick = { targetSlot = 0 },
                            label = { Text("فونت متن (${selectedBody.nameFa})") },
                            modifier = Modifier.testTag("font_slot_body")
                        )
                        FilterChip(
                            selected = targetSlot == 1,
                            onClick = { targetSlot = 1 },
                            label = { Text("فونت تیتر (${selectedTitle.nameFa})") },
                            modifier = Modifier.testTag("font_slot_title")
                        )
                    }
                }
            }

            items(PersianFontCatalog.fonts, key = { it.id }) { opt ->
                val isSelected = if (targetSlot == 0) prefs.bodyFontId == opt.id else prefs.titleFontId == opt.id
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(
                            width = if (isSelected) 1.6.dp else 0.8.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable {
                            onUpdatePrefs {
                                if (targetSlot == 0) it.copy(bodyFontId = opt.id)
                                else it.copy(titleFontId = opt.id)
                            }
                        }
                        .padding(14.dp)
                        .testTag("font_item_${opt.id}"),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${opt.nameFa}  (${opt.nameEn})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${opt.categoryFa} • ${opt.license} • ${PersianCalendarEngine.formatDigits(opt.sizeKb.toString(), prefs.usePersianDigits)} KB",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isSelected) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "انتخاب شده",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = "گنجشکِ سپیدِ صبحگاه، چشم‌انداز روشنِ امروز: ۰۱۲۳۴۵۶۷۸۹",
                        fontFamily = opt.family,
                        fontSize = 15.sp,
                        lineHeight = (24f * opt.lineHeightBoost).sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "همه ۱۰ قلم بالا به‌صورت آفلاین همراه برنامه قرار دارند و از نظر پوشش حروف فارسی (پ، چ، ژ، ک، گ، ی) و ارقام فارسی (۰ تا ۹) بررسی شده‌اند. قلم Readex Pro به دلیل نداشتن برخی حروف فارسی از فهرست حذف شده است.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
