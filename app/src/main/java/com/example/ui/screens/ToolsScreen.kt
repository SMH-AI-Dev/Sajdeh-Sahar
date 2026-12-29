package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.SabaUiState
import com.example.ui.ToolsSubScreen
import com.example.ui.components.EditorialRowDivider
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.PersianBadgeTag
import com.example.ui.components.PersianHairlineFrame
import com.example.ui.components.ShamsehDivider

@Composable
fun ToolsHubScreen(
    state: SabaUiState,
    onOpenSubScreen: (ToolsSubScreen) -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Column {
                Text(
                    text = "ابزارها و تنظیمات",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "دسترسی یکپارچه به ابزارهای معنوی، زمان، اعلان و حریم خصوصی",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Section 1: Spiritual & Islamic Tools
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EditorialSectionHeader(title = "عبادت و ابزارهای اسلامی")
                PersianHairlineFrame {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ToolIndexRow(
                            title = "ذکر ایام هفته، ادعیه و قرآن کوتاه",
                            subtitle = "دعاهای منتخب، سوره‌های کوتاه و شمارنده روزانه",
                            icon = Icons.Rounded.MenuBook,
                            accent = MaterialTheme.colorScheme.secondary,
                            testTag = "tool_devotional_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.DEVOTIONAL) }
                        )
                        EditorialRowDivider()
                        ToolIndexRow(
                            title = "قبله‌نما",
                            subtitle = "زاویه قبله برای افق ${state.selectedCity.nameFa}",
                            icon = Icons.Rounded.Explore,
                            accent = MaterialTheme.colorScheme.primary,
                            testTag = "tool_qibla_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.QIBLA) }
                        )
                        EditorialRowDivider()
                        ToolIndexRow(
                            title = "ذکرشمار و تسبیح هوشمند",
                            subtitle = "افزودن ذکر دلخواه و ذخیره شمارش محلی",
                            icon = Icons.Rounded.Fingerprint,
                            accent = Color(0xFF2D7D5B),
                            testTag = "tool_tasbih_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.TASBIH) }
                        )
                        EditorialRowDivider()
                        ToolIndexRow(
                            title = "کتابخانه و منابع مذهبی",
                            subtitle = "قرآن، مفاتیح، صحیفه و نهج‌البلاغه در مرورگر خارجی",
                            icon = Icons.Rounded.LibraryBooks,
                            accent = MaterialTheme.colorScheme.secondary,
                            testTag = "tool_library_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.RELIGIOUS_LIBRARY) }
                        )
                    }
                }
            }
        }

        // Section 2: Time, Alarms & Lock Screen
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EditorialSectionHeader(title = "زمان، هشدارها و اعلان")
                PersianHairlineFrame {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ToolIndexRow(
                            title = "ساعت و ۲۰ تم اختصاصی",
                            subtitle = "طراحی‌های آنالوگ، دیجیتال، شمسه، آسمان شب و ویجت زنده",
                            icon = Icons.Rounded.Schedule,
                            accent = MaterialTheme.colorScheme.primary,
                            testTag = "tool_clock_themes_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.CLOCK_THEMES) }
                        )
                        EditorialRowDivider()
                        ToolIndexRow(
                            title = "زنگ‌های شخصی (نامحدود)",
                            subtitle = "ساعت بیداری مستقل با تکرار روزانه، هفتگی و چندروزه",
                            icon = Icons.Rounded.Alarm,
                            accent = MaterialTheme.colorScheme.secondary,
                            testTag = "tool_personal_alarms_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.PERSONAL_ALARMS) }
                        )
                        EditorialRowDivider()
                        ToolIndexRow(
                            title = "نوار اعلان و صفحه قفل",
                            subtitle = if (state.prefs.persistentNotifEnabled) "فعال — تاریخ، شیفت و اذان بعدی"
                            else "غیرفعال — تنظیم نمایش روی صفحه قفل",
                            icon = Icons.Rounded.NotificationsActive,
                            accent = MaterialTheme.colorScheme.primary,
                            testTag = "tool_notifications_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.NOTIFICATIONS) }
                        )
                        EditorialRowDivider()
                        ToolIndexRow(
                            title = "مبدل تاریخ سه‌گانه",
                            subtitle = "تبدیل دقیق شمسی، قمری و میلادی",
                            icon = Icons.Rounded.SwapHoriz,
                            accent = MaterialTheme.colorScheme.tertiary,
                            testTag = "tool_converter_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.CONVERTER) }
                        )
                    }
                }
            }
        }

        // Section 3: Personalization & Privacy
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EditorialSectionHeader(title = "شخصی‌سازی و حریم خصوصی")
                PersianHairlineFrame {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ToolIndexRow(
                            title = "پروفایل و حریم خصوصی",
                            subtitle = if (state.prefs.profileDisplayName.isNotBlank()) {
                                "${state.prefs.profileDisplayName} • ذخیره‌سازی ۱۰۰٪ محلی"
                            } else {
                                "اطلاعات اختیاری، ویرایش یا حذف کامل"
                            },
                            icon = Icons.Rounded.PersonOutline,
                            accent = MaterialTheme.colorScheme.primary,
                            testTag = "tool_profile_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.PROFILE) }
                        )
                        EditorialRowDivider()
                        ToolIndexRow(
                            title = "فونت و خوانایی فارسی",
                            subtitle = "۱۰ قلم تأییدشده آفلاین، مقیاس متن و پیش‌نمایش زنده",
                            icon = Icons.Rounded.FontDownload,
                            accent = MaterialTheme.colorScheme.secondary,
                            testTag = "tool_fonts_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.FONT_SETTINGS) }
                        )
                        EditorialRowDivider()
                        ToolIndexRow(
                            title = "مرکز مجوزها و راهنمای باتری",
                            subtitle = "وضعیت زنده اعلان، زنگ دقیق، تمام‌صفحه و باتری",
                            icon = Icons.Rounded.Shield,
                            accent = MaterialTheme.colorScheme.tertiary,
                            testTag = "tool_permissions_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.PERMISSION_GUIDE) }
                        )
                        EditorialRowDivider()
                        ToolIndexRow(
                            title = "پشتیبان‌گیری و خروجی",
                            subtitle = "فایل آفلاین JSON، تقویم ICS و جدول اکسل CSV",
                            icon = Icons.Rounded.Backup,
                            accent = MaterialTheme.colorScheme.primary,
                            testTag = "tool_backup_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.BACKUP_EXPORT) }
                        )
                        EditorialRowDivider()
                        ToolIndexRow(
                            title = "تنظیمات، شهر و اذان",
                            subtitle = "افق ${state.selectedCity.nameFa} • روش محاسبه و ظاهر",
                            icon = Icons.Rounded.Settings,
                            accent = MaterialTheme.colorScheme.onSurfaceVariant,
                            testTag = "tool_settings_card",
                            onClick = { onOpenSubScreen(ToolsSubScreen.SETTINGS) }
                        )
                    }
                }
            }
        }

        // About Showcase Link
        item {
            ShamsehDivider()
            Spacer(Modifier.height(10.dp))
            PersianHairlineFrame(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ) {
                ToolIndexRow(
                    title = "درباره سازنده",
                    subtitle = "معرفی طراح و برند سجده سحر با موشن‌گرافی ویژه",
                    icon = Icons.Rounded.AutoAwesome,
                    accent = MaterialTheme.colorScheme.secondary,
                    testTag = "tool_about_card",
                    onClick = onOpenAbout
                )
            }
        }
    }
}

@Composable
private fun ToolIndexRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    testTag: String,
    badge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = accent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (!badge.isNullOrBlank()) {
                    PersianBadgeTag(label = badge, color = accent)
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.size(20.dp)
        )
    }
}
