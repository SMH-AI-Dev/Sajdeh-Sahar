package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.data.prefs.AppThemeMode
import com.example.data.prefs.AzanSoundMode
import com.example.data.prefs.SabaPreferences
import com.example.domain.AsrMethod
import com.example.domain.CalculationMethod
import com.example.domain.CitiesCatalog
import com.example.domain.PersianCalendarEngine
import com.example.domain.PersonalAlarmLogic
import com.example.service.PersonalAlarmScheduler
import com.example.ui.SabaUiState
import com.example.ui.components.CitySelectorPanel
import com.example.ui.components.LockScreenPreviewCard
import com.example.ui.components.NotificationThemePickerSection
import com.example.ui.components.formatZoneOffsetLabel
import kotlin.math.roundToInt

@Composable
fun NotificationSettingsScreen(
    state: SabaUiState,
    onToggleNotification: (Boolean) -> Unit,
    onUpdatePrefs: ((SabaPreferences) -> SabaPreferences) -> Unit,
    onRefreshNow: () -> Unit,
    onBack: () -> Unit,
    onOpenPermissionGuide: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val prefs = state.prefs

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "نوار اعلان و صفحه قفل",
            subtitle = "شخصی‌سازی کامل نمایش تاریخ، شیفت کاری و اذان",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { LockScreenPreviewCard(state = state) }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    NotificationThemePickerSection(
                        selectedThemeId = prefs.notifThemeId,
                        usePersianDigits = prefs.usePersianDigits,
                        onSelectTheme = { picked -> onUpdatePrefs { it.copy(notifThemeId = picked.id) } },
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SettingSwitchRow(
                            title = "فعال‌سازی نوار اعلان دائمی",
                            subtitle = "نمایش پیوسته در نوار اعلان بالای گوشی",
                            checked = prefs.persistentNotifEnabled,
                            onCheckedChange = onToggleNotification,
                            testTag = "notif_master_switch"
                        )
                        SettingSwitchRow(
                            title = "نمایش روی صفحه قفل (Lock Screen)",
                            subtitle = "قرار دادن محتوای کامل اعلان در حالت عمومی (Public)",
                            checked = prefs.showOnLockScreen,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(showOnLockScreen = v) } }
                        )
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = onRefreshNow,
                            enabled = prefs.persistentNotifEnabled,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("به‌روزرسانی فوری اعلان")
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("موارد قابل نمایش در اعلان و صفحه قفل", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        SettingSwitchRow(
                            title = "تاریخ هجری شمسی",
                            checked = prefs.notifShowJalali,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(notifShowJalali = v) } }
                        )
                        SettingSwitchRow(
                            title = "تاریخ هجری قمری",
                            checked = prefs.notifShowHijri,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(notifShowHijri = v) } }
                        )
                        SettingSwitchRow(
                            title = "تاریخ میلادی",
                            checked = prefs.notifShowGregorian,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(notifShowGregorian = v) } }
                        )
                        SettingSwitchRow(
                            title = "شیفت کاری امروز و ساعت شیفت",
                            subtitle = "نمایش خودکار شیفت کاری روی صفحه قفل",
                            checked = prefs.notifShowShift,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(notifShowShift = v) } }
                        )
                        SettingSwitchRow(
                            title = "نمایش یادداشت شخصی شیفت در صفحه قفل",
                            subtitle = "به‌صورت پیش‌فرض خاموش است تا یادداشت‌های خصوصی شما در صفحه قفل دیده نشوند",
                            checked = prefs.notifShowShiftNotesPublic,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(notifShowShiftNotesPublic = v) } },
                            testTag = "notif_shift_notes_public_switch"
                        )
                        SettingSwitchRow(
                            title = "اوقات شرعی و اذان بعدی",
                            checked = prefs.notifShowNextPrayer,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(notifShowNextPrayer = v) } }
                        )
                        SettingSwitchRow(
                            title = "مناسبت روز",
                            checked = prefs.notifShowOccasion,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(notifShowOccasion = v) } }
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedButton(
                            onClick = onOpenPermissionGuide,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("مرکز مجوزها، زنگ دقیق و راهنمای باتری")
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("ویجت‌های صفحه اصلی گوشی", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "سه ویجت آماده اضافه شده‌اند: «سجده سحر (فشرده)»، «سجده سحر (کامل + اوقات شرعی)» و «سجده سحر (ساعت زنده)». برای افزودن، روی فضای خالی صفحه اصلی گوشی نگه دارید و از بخش Widgets آن‌ها را انتخاب کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("راهنمای نمایش پایدار در گوشی‌های مختلف", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "در برخی گوشی‌ها (مثل شیائومی، هواوی و سامسونگ) برای جلوگیری از بسته شدن اعلان در صفحه قفل، در تنظیمات گوشی مجوز «شروع خودکار (Auto-start)» و «عدم محدودیت باتری» را برای «سجده سحر» فعال کنید و نمایش اعلان‌ها روی Lock Screen را روی حالت Show all content بگذارید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppSettingsScreen(
    state: SabaUiState,
    onUpdatePrefs: ((SabaPreferences) -> SabaPreferences) -> Unit,
    onBack: () -> Unit,
    onOpenFonts: () -> Unit = {},
    onOpenClockThemes: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val prefs = state.prefs
    var showCityPickerSheet by remember { mutableStateOf(false) }
    val selectedCity = state.selectedCity
    val tzLabel = remember(selectedCity.timeZoneId, prefs.usePersianDigits) {
        formatZoneOffsetLabel(selectedCity.timeZoneId, prefs.usePersianDigits)
    }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "تنظیمات، شهر و اذان",
            subtitle = "افق شهر، روش محاسبه، آفست قمری و ظاهر برنامه",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("ظاهر برنامه", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppThemeMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = prefs.themeMode == mode,
                                    onClick = { onUpdatePrefs { it.copy(themeMode = mode) } },
                                    label = { Text(mode.titleFa) }
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        SettingSwitchRow(
                            title = "نمایش اعداد فارسی",
                            checked = prefs.usePersianDigits,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(usePersianDigits = v) } }
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onOpenFonts,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("۱۰ فونت فارسی")
                            }
                            OutlinedButton(
                                onClick = onOpenClockThemes,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("۲۰ تم ساعت")
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        SettingSwitchRow(
                            title = "نمایش پیام انسانی روزانه",
                            subtitle = "چرخش خودکار بدون تکرار تا پایان مجموعه",
                            checked = prefs.dailyMessageEnabled,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(dailyMessageEnabled = v) } },
                            testTag = "settings_daily_msg_switch"
                        )
                        if (prefs.dailyMessageEnabled) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("ساعت ترجیحی نمایش", style = MaterialTheme.typography.bodyMedium)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = {
                                        onUpdatePrefs { it.copy(dailyMessageDisplayHour = (it.dailyMessageDisplayHour + 23) % 24) }
                                    }) { Icon(Icons.Rounded.Remove, contentDescription = "کاهش ساعت") }
                                    Text(
                                        text = PersianCalendarEngine.formatDigits(
                                            "%02d:%02d".format(prefs.dailyMessageDisplayHour, prefs.dailyMessageDisplayMinute),
                                            prefs.usePersianDigits
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(onClick = {
                                        onUpdatePrefs { it.copy(dailyMessageDisplayHour = (it.dailyMessageDisplayHour + 1) % 24) }
                                    }) { Icon(Icons.Rounded.Add, contentDescription = "افزایش ساعت") }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("هشدار اوقات شرعی (اذان‌گو)", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        SettingSwitchRow(
                            title = "هشدار اذان صبح",
                            checked = prefs.azanFajrEnabled,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(azanFajrEnabled = v) } }
                        )
                        SettingSwitchRow(
                            title = "هشدار اذان ظهر",
                            checked = prefs.azanDhuhrEnabled,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(azanDhuhrEnabled = v) } }
                        )
                        SettingSwitchRow(
                            title = "هشدار اذان عصر",
                            checked = prefs.azanAsrEnabled,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(azanAsrEnabled = v) } }
                        )
                        SettingSwitchRow(
                            title = "هشدار اذان مغرب",
                            checked = prefs.azanMaghribEnabled,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(azanMaghribEnabled = v) } }
                        )
                        SettingSwitchRow(
                            title = "هشدار اذان عشاء",
                            checked = prefs.azanIshaEnabled,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(azanIshaEnabled = v) } }
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("نوع صدای هشدار", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AzanSoundMode.entries.forEach { mode ->
                                FilterChip(
                                    selected = prefs.azanSoundMode == mode,
                                    onClick = { onUpdatePrefs { it.copy(azanSoundMode = mode) } },
                                    label = { Text(mode.titleFa) }
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        val ctx = LocalContext.current
                        val azanToneLauncher = rememberLauncherForActivityResult(
                            contract = ActivityResultContracts.StartActivityForResult()
                        ) { result ->
                            if (result.resultCode == Activity.RESULT_OK) {
                                val picked: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI, Uri::class.java)
                                } else {
                                    @Suppress("DEPRECATION")
                                    result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
                                }
                                if (picked != null) {
                                    onUpdatePrefs { it.copy(azanCustomRingtoneUri = picked.toString(), azanSoundMode = AzanSoundMode.SOFT_CHIME) }
                                    PersonalAlarmScheduler.previewUri(ctx, picked.toString())
                                }
                            }
                        }
                        val azanToneTitle = remember(prefs.azanCustomRingtoneUri) {
                            if (prefs.azanCustomRingtoneUri.isBlank()) "زنگ ملایم پیش‌فرض سجده سحر"
                            else PersonalAlarmScheduler.resolveRingtoneTitle(
                                ctx,
                                PersonalAlarmLogic.encodeCustomRingtoneUri(prefs.azanCustomRingtoneUri)
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                val existingUri = prefs.azanCustomRingtoneUri.takeIf { it.isNotBlank() }?.let {
                                    runCatching { Uri.parse(it) }.getOrNull()
                                }
                                val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM or RingtoneManager.TYPE_NOTIFICATION)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "انتخاب صدای اذان یا زنگ")
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                    putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
                                }
                                azanToneLauncher.launch(intent)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("آهنگ اذان: $azanToneTitle", maxLines = 1)
                        }
                        SettingSwitchRow(
                            title = "نمایش تمام‌صفحه هنگام اذان",
                            subtitle = "باز شدن صفحه آرام و خوانای اذان روی صفحه قفل",
                            checked = prefs.azanFullScreenAlarm,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(azanFullScreenAlarm = v) } }
                        )
                        SettingSwitchRow(
                            title = "یادآور پیش از اذان",
                            subtitle = "اعلان آمادگی پیش از زمان شرعی",
                            checked = prefs.preAzanEnabled,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(preAzanEnabled = v) } }
                        )
                        if (prefs.preAzanEnabled) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(5, 10, 15, 30).forEach { mins ->
                                    FilterChip(
                                        selected = prefs.preAzanMinutes == mins,
                                        onClick = { onUpdatePrefs { it.copy(preAzanMinutes = mins) } },
                                        label = {
                                            Text("${PersianCalendarEngine.formatDigits(mins.toString(), prefs.usePersianDigits)} دقیقه قبل")
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        val offsetStr = PersianCalendarEngine.formatDigits(
                            (if (prefs.hijriOffset > 0) "+" else "") + prefs.hijriOffset.toString(),
                            prefs.usePersianDigits
                        )
                        Text("تنظیم دستی تاریخ قمری: $offsetStr روز", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "تقویم قمری داخلی بر پایه محاسبه جدولی (Civil/Tabular) است؛ برای تطبیق با رؤیت هلال محل خود می‌توانید آن را تا ±۲ روز تنظیم کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = prefs.hijriOffset.toFloat(),
                            onValueChange = { f ->
                                val rounded = f.roundToInt().coerceIn(-2, 2)
                                onUpdatePrefs { it.copy(hijriOffset = rounded) }
                            },
                            valueRange = -2f..2f,
                            steps = 3
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("روش محاسبه اوقات شرعی", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CalculationMethod.entries.forEach { method ->
                                FilterChip(
                                    selected = prefs.calculationMethod == method,
                                    onClick = { onUpdatePrefs { it.copy(calculationMethod = method) } },
                                    label = { Text(method.titleFa) }
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("روش محاسبه نماز عصر", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AsrMethod.entries.forEach { mode ->
                                FilterChip(
                                    selected = prefs.asrMethod == mode,
                                    onClick = { onUpdatePrefs { it.copy(asrMethod = mode) } },
                                    label = { Text(mode.titleFa) }
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("تنظیم دقیقه‌ای دلخواه (±۶۰ دقیقه)", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        MinuteAdjustmentRow(
                            label = "اذان صبح",
                            value = prefs.adjustFajrMin,
                            usePersianDigits = prefs.usePersianDigits,
                            onChange = { next -> onUpdatePrefs { it.copy(adjustFajrMin = next) } }
                        )
                        MinuteAdjustmentRow(
                            label = "اذان ظهر",
                            value = prefs.adjustDhuhrMin,
                            usePersianDigits = prefs.usePersianDigits,
                            onChange = { next -> onUpdatePrefs { it.copy(adjustDhuhrMin = next) } }
                        )
                        MinuteAdjustmentRow(
                            label = "اذان مغرب",
                            value = prefs.adjustMaghribMin,
                            usePersianDigits = prefs.usePersianDigits,
                            onChange = { next -> onUpdatePrefs { it.copy(adjustMaghribMin = next) } }
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("انتخاب شهر (افق اوقات شرعی)", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationCity,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedCity.nameFa,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${selectedCity.provinceFa} • ${selectedCity.countryFa}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "منطقه زمانی: ${selectedCity.timeZoneId} ($tzLabel)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { showCityPickerSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_change_city_button")
                        ) {
                            Text("جست‌وجو و تغییر شهر (${PersianCalendarEngine.formatDigits(CitiesCatalog.cities.size.toString(), prefs.usePersianDigits)} شهر آفلاین)")
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "منبع داده‌های آفلاین شهرها و مناطق زمانی: GeoNames (CC BY 4.0) — بدون نیاز به اینترنت.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showCityPickerSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCityPickerSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.88f)
            ) {
                CitySelectorPanel(
                    selectedCityId = prefs.cityId,
                    recentCityIds = prefs.recentCityIds,
                    usePersianDigits = prefs.usePersianDigits,
                    onSelectCity = { city ->
                        onUpdatePrefs { current ->
                            val nextRecents = (listOf(city.id) + current.recentCityIds).distinct().take(6)
                            current.copy(cityId = city.id, recentCityIds = nextRecents)
                        }
                        showCityPickerSheet = false
                    },
                    headerContent = {
                        Text(
                            text = "انتخاب شهر و افق شرعی",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                )
            }
        }
    }
}

@Composable
private fun MinuteAdjustmentRow(
    label: String,
    value: Int,
    usePersianDigits: Boolean,
    onChange: (Int) -> Unit
) {
    val valText = PersianCalendarEngine.formatDigits(
        (if (value > 0) "+" else "") + value.toString() + " دقیقه",
        usePersianDigits
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { onChange((value - 1).coerceIn(-60, 60)) }
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "کاهش یک دقیقه برای $label")
            }
            Text(
                text = valText,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(
                onClick = { onChange((value + 1).coerceIn(-60, 60)) }
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "افزایش یک دقیقه برای $label")
            }
        }
    }
}

@Composable
fun DateConverterScreen(
    state: SabaUiState,
    onJumpToCalendar: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val todayP = state.todayInfo.persian
    var jyText by remember { mutableStateOf(todayP.year.toString()) }
    var jmText by remember { mutableStateOf(todayP.month.toString()) }
    var jdText by remember { mutableStateOf(todayP.day.toString()) }

    val converted = remember(jyText, jmText, jdText, state.prefs.hijriOffset) {
        val y = jyText.toIntOrNull()
        val m = jmText.toIntOrNull()
        val d = jdText.toIntOrNull()
        if (y != null && m != null && d != null && y in 1200..1550 && m in 1..12) {
            val maxD = PersianCalendarEngine.persianDaysInMonth(y, m)
            if (d in 1..maxD) {
                val jdn = PersianCalendarEngine.persianToJdn(y, m, d)
                PersianCalendarEngine.getFullDate(jdn, state.prefs.hijriOffset)
            } else null
        } else null
    }

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "مبدل تاریخ سه‌گانه",
            subtitle = "تبدیل دقیق شمسی به قمری و میلادی",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("تاریخ هجری شمسی را وارد کنید:", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = jdText,
                            onValueChange = { jdText = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("روز") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = jmText,
                            onValueChange = { jmText = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("ماه") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = jyText,
                            onValueChange = { jyText = it.filter { c -> c.isDigit() }.take(4) },
                            label = { Text("سال") },
                            singleLine = true,
                            modifier = Modifier.weight(1.3f)
                        )
                    }
                }
            }

            if (converted != null) {
                val pDigits = state.prefs.usePersianDigits
                val weekday = PersianCalendarEngine.persianWeekDays.getOrElse(converted.dayOfWeekIndex) { "" }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(weekday, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("شمسی: ${PersianCalendarEngine.formatPersianFull(converted.persian, pDigits)}", style = MaterialTheme.typography.bodyLarge)
                        Text("قمری: ${PersianCalendarEngine.formatHijriFull(converted.hijri, pDigits)}", style = MaterialTheme.typography.bodyLarge)
                        Text("میلادی: ${PersianCalendarEngine.formatGregorianFull(converted.gregorian, pDigits)}", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = { onJumpToCalendar(converted.jdn) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("مشاهده این روز در تقویم")
                        }
                    }
                }
            } else {
                Text(
                    "لطفاً یک تاریخ شمسی معتبر وارد کنید.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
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
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}
