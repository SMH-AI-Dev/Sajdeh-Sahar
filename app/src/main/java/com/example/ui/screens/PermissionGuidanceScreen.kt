package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.service.PersonalAlarmScheduler
import com.example.service.SabaNotificationHelper
import com.example.ui.SabaUiState
import com.example.ui.components.PersianBadgeTag
import com.example.ui.components.PersianHairlineFrame

@Composable
fun PermissionGuidanceScreen(
    state: SabaUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var refreshTick by remember { mutableIntStateOf(0) }

    val notifGranted = remember(refreshTick) {
        val osEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            osEnabled && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else osEnabled
    }
    val exactAlarmGranted = remember(refreshTick) { PersonalAlarmScheduler.canScheduleExact(context) }
    val fullScreenGranted = remember(refreshTick) { SabaNotificationHelper.canUseFullScreen(context) }
    val locationGranted = remember(refreshTick) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }
    val batteryUnrestricted = remember(refreshTick) {
        val pm = context.getSystemService(PowerManager::class.java)
        pm?.isIgnoringBatteryOptimizations(context.packageName) ?: false
    }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        refreshTick++
    }
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        refreshTick++
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader(
            title = "مرکز مجوزها، اعلان و باتری",
            subtitle = "توضیح شفاف قبل از هر درخواست و وضعیت زنده مجوزها",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "سجده سحر هیچ مجوزی را بدون توضیح و اختیار شما درخواست نمی‌کند. در اعلان‌های عمومی صفحه قفل، یادداشت‌های شخصی شیفت و تاریخ تولد به‌صورت پیش‌فرض پنهان نگه داشته می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                PermissionCard(
                    icon = Icons.Rounded.NotificationsActive,
                    title = "اعلان‌ها و نوار وضعیت دائمی",
                    explanation = "برای نمایش تاریخ شمسی/قمری، شیفت کاری امروز، اذان‌گو و زنگ‌های شخصی لازم است.",
                    granted = notifGranted,
                    primaryLabel = if (notifGranted) "باز کردن تنظیمات اعلان" else "درخواست مجوز اعلان",
                    onPrimaryClick = {
                        if (!notifGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            openAppNotificationSettings(context)
                        }
                    },
                    secondaryLabel = "بررسی مجدد",
                    onSecondaryClick = { refreshTick++ },
                    testTag = "perm_notif_btn"
                )
            }

            item {
                PermissionCard(
                    icon = Icons.Rounded.Schedule,
                    title = "زنگ دقیق (Exact Alarms)",
                    explanation = "برای به صدا درآمدن سر ساعت اذان‌گو و زنگ‌های شخصی در اندروید ۱۲ و بالاتر کاربرد دارد. در صورت غیرفعال بودن، برنامه از حالت جایگزین استفاده می‌کند.",
                    granted = exactAlarmGranted,
                    primaryLabel = "باز کردن تنظیمات زنگ دقیق",
                    onPrimaryClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                )
                            }.onFailure { openAppDetails(context) }
                        } else openAppDetails(context)
                    },
                    secondaryLabel = "بررسی مجدد",
                    onSecondaryClick = { refreshTick++ },
                    testTag = "perm_exact_alarm_btn"
                )
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                item {
                    PermissionCard(
                        icon = Icons.Rounded.NotificationsActive,
                        title = "نمایش تمام‌صفحه زنگ روی صفحه قفل",
                        explanation = "در اندروید ۱۴ و بالاتر، این مجوز باعث باز شدن صفحه آرام زنگ شخصی و اذان روی صفحه قفل می‌شود. در صورت غیرفعال بودن، هشدار به‌صورت اعلان بالای صفحه نمایش داده می‌شود.",
                        granted = fullScreenGranted,
                        primaryLabel = "باز کردن تنظیمات نمایش تمام‌صفحه",
                        onPrimaryClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                                        data = Uri.parse("package:${context.packageName}")
                                    }
                                )
                            }.onFailure { openAppDetails(context) }
                        },
                        secondaryLabel = "بررسی مجدد",
                        onSecondaryClick = { refreshTick++ },
                        testTag = "perm_fullscreen_btn"
                    )
                }
            }

            item {
                PermissionCard(
                    icon = Icons.Rounded.LocationOn,
                    title = "موقعیت مکانی تقریبی (کاملاً اختیاری)",
                    explanation = "بدون نیاز به GPS، پایگاه آفلاین ۲٬۳۹۴ شهر در دسترس است. تنها اگر بخواهید شهر خود را خودکار تشخیص دهید می‌توانید این مجوز را فعال کنید.",
                    granted = locationGranted,
                    primaryLabel = if (locationGranted) "تنظیمات دسترسی در گوشی" else "فعال‌سازی اختیاری موقعیت",
                    onPrimaryClick = {
                        if (!locationGranted) locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        else openAppDetails(context)
                    },
                    secondaryLabel = "بررسی مجدد",
                    onSecondaryClick = { refreshTick++ },
                    testTag = "perm_location_btn"
                )
            }

            item {
                PermissionCard(
                    icon = Icons.Rounded.BatteryChargingFull,
                    title = "راهنمای باتری و اجرای پایدار پس‌زمینه (اختیاری)",
                    explanation = "سجده سحر هرگز به‌صورت خودکار درخواست استثنای بهینه‌سازی باتری نمی‌کند. اگر در گوشی‌های شیائومی، سامسونگ یا هواوی زنگ‌ها یا نوار اعلان متوقف می‌شوند، می‌توانید به‌صورت دستی تنظیمات باتری سیستم را باز کرده و محدودیت پس‌زمینه را برای برنامه بردارید.",
                    granted = batteryUnrestricted,
                    grantedText = "بدون محدودیت",
                    deniedText = "تحت مدیریت باتری",
                    primaryLabel = "باز کردن تنظیمات باتری سیستم",
                    onPrimaryClick = {
                        runCatching {
                            context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                        }.onFailure { openAppDetails(context) }
                    },
                    secondaryLabel = "باز کردن صفحه برنامه",
                    onSecondaryClick = { openAppDetails(context) },
                    testTag = "perm_battery_btn"
                )
            }

            item {
                PersianHairlineFrame {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        val publicNotesState = if (state.prefs.notifShowShiftNotesPublic) "فعال" else "پنهان (پیشنهادی)"
                        Text(
                            text = "حریم خصوصی صفحه قفل: نمایش یادداشت شخصی شیفت در صفحه قفل هم‌اکنون «$publicNotesState» است. تاریخ تولد شما هرگز در اعلان عمومی قرار نمی‌گیرد.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    explanation: String,
    granted: Boolean,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String,
    onSecondaryClick: () -> Unit,
    testTag: String,
    grantedText: String = "فعال",
    deniedText: String = "نیاز به بررسی"
) {
    PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                if (granted) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Text(grantedText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                } else {
                    PersianBadgeTag(label = deniedText, color = MaterialTheme.colorScheme.secondary)
                }
            }
            Text(explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPrimaryClick,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.4f).height(48.dp).testTag(testTag)
                ) {
                    Text(primaryLabel, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSecondaryClick,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(0.8f).height(48.dp)
                ) {
                    Text(secondaryLabel, maxLines = 1)
                }
            }
        }
    }
}

private fun openAppNotificationSettings(context: android.content.Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
    }
    runCatching { context.startActivity(intent) }.onFailure { openAppDetails(context) }
}

private fun openAppDetails(context: android.content.Context) {
    runCatching {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        )
    }
}
