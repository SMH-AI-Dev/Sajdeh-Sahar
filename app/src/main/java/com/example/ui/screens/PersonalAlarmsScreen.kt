package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.PersonalAlarmEntity
import com.example.domain.AlarmRepeatMode
import com.example.domain.AlarmSoundOption
import com.example.domain.PersianCalendarEngine
import com.example.domain.PersonalAlarmLogic
import com.example.service.AlarmRingingActivity
import com.example.service.PersonalAlarmScheduler
import com.example.ui.SabaUiState
import com.example.ui.components.PersianDatePickerDialog
import com.example.ui.components.PersianHairlineFrame
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun PersonalAlarmsScreen(
    state: SabaUiState,
    onSaveAlarm: (PersonalAlarmEntity) -> Unit,
    onToggleAlarm: (PersonalAlarmEntity, Boolean) -> Unit,
    onDuplicateAlarm: (PersonalAlarmEntity) -> Unit,
    onDeleteAlarm: (PersonalAlarmEntity) -> Unit,
    onOpenPermissionGuide: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val prefs = state.prefs
    var editingAlarm by remember { mutableStateOf<PersonalAlarmEntity?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    val canExact = remember { PersonalAlarmScheduler.canScheduleExact(context) }

    DisposableEffect(Unit) {
        onDispose { PersonalAlarmScheduler.stopPreview() }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingAlarm = PersonalAlarmEntity(
                        title = "",
                        hour = 7,
                        minute = 0,
                        enabled = true
                    )
                    showEditor = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag("personal_alarm_add_fab")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "افزودن زنگ جدید")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            SubScreenHeader(
                title = "زنگ‌های شخصی (نامحدود)",
                subtitle = "کاملاً مستقل از اذان‌گو و هشدار شیفت کاری",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!canExact) {
                    item {
                        PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "مجوز زنگ دقیق غیرفعال است",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "زنگ‌ها با حالت جایگزین تقریبی زمان‌بندی می‌شوند. برای دقت ثانیه‌ای راهنمای مجوزها را باز کنید.",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                TextButton(onClick = onOpenPermissionGuide) {
                                    Text("تنظیم")
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = {
                            val testIntent = AlarmRingingActivity.createIntent(
                                context = context,
                                title = "آزمایش زنگ تمام‌صفحه",
                                subtitle = "پیش‌نمایش نمایش زنگ روی صفحه قفل",
                                soundKey = "chime",
                                vibrate = false,
                                snoozeMinutes = 10,
                                gradualVolume = true,
                                isAzan = false,
                                isTestPreview = true,
                                usePersianDigits = prefs.usePersianDigits
                            )
                            context.startActivity(testIntent)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("test_fullscreen_alarm_btn")
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("پیش‌نمایش صفحه تمام‌صفحه زنگ")
                    }
                }

                if (state.personalAlarms.isEmpty()) {
                    item {
                        PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Alarm,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    "هنوز زنگ شخصی ثبت نشده است",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    "دکمه + را لمس کنید تا هر تعداد زنگ بیداری، دارو، ورزش یا یادآور دلخواه با تکرار روزانه، هفتگی یا چندروزه بسازید.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(state.personalAlarms, key = { it.id }) { alarm ->
                        PersonalAlarmCard(
                            alarm = alarm,
                            usePersianDigits = prefs.usePersianDigits,
                            onToggle = { onToggleAlarm(alarm, it) },
                            onEdit = {
                                editingAlarm = alarm
                                showEditor = true
                            },
                            onDuplicate = { onDuplicateAlarm(alarm) },
                            onDelete = { onDeleteAlarm(alarm) },
                            onPreviewSound = { PersonalAlarmScheduler.previewSound(context, alarm.soundKey) }
                        )
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }
    }

    if (showEditor && editingAlarm != null) {
        AlarmEditorDialog(
            initial = editingAlarm!!,
            todayJdn = state.todayJdn,
            usePersianDigits = prefs.usePersianDigits,
            onPreviewSound = { key -> PersonalAlarmScheduler.previewSound(context, key) },
            onDismiss = {
                PersonalAlarmScheduler.stopPreview()
                showEditor = false
                editingAlarm = null
            },
            onSave = { updated ->
                PersonalAlarmScheduler.stopPreview()
                onSaveAlarm(updated)
                showEditor = false
                editingAlarm = null
            }
        )
    }
}

@Composable
private fun PersonalAlarmCard(
    alarm: PersonalAlarmEntity,
    usePersianDigits: Boolean,
    onToggle: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onPreviewSound: () -> Unit
) {
    val timeText = PersianCalendarEngine.formatDigits(
        "%02d:%02d".format(alarm.hour, alarm.minute),
        usePersianDigits
    )
    val repeatSummary = PersonalAlarmLogic.formatRepeatSummary(alarm, usePersianDigits)
    val nowMs = System.currentTimeMillis()
    val nextTrigger = PersonalAlarmLogic.computeNextTriggerMillis(alarm, nowMs)
    val nextLabel = nextTrigger?.let { PersonalAlarmLogic.formatRemainingLabel(it, nowMs, usePersianDigits) }
    val context = LocalContext.current
    val soundLabel = remember(alarm.soundKey) {
        PersonalAlarmScheduler.resolveRingtoneTitle(context, alarm.soundKey)
    }

    PersianHairlineFrame(
        containerColor = if (alarm.enabled) MaterialTheme.colorScheme.surface
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).clickable { onEdit() }) {
                    Text(
                        text = timeText,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (alarm.enabled) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = alarm.title.ifBlank { "زنگ بدون عنوان" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$repeatSummary • $soundLabel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (nextLabel != null && alarm.enabled) {
                        Text(
                            text = "زمان زنگ بعدی: $nextLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Switch(
                    checked = alarm.enabled,
                    onCheckedChange = onToggle,
                    modifier = Modifier.testTag("alarm_toggle_${alarm.id}")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPreviewSound) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = "پخش آزمایشی صدا", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDuplicate) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "تکثیر زنگ", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onEdit) {
                    Icon(Icons.Rounded.Edit, contentDescription = "ویرایش زنگ", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "حذف زنگ",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AlarmEditorDialog(
    initial: PersonalAlarmEntity,
    todayJdn: Int,
    usePersianDigits: Boolean,
    onPreviewSound: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (PersonalAlarmEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var hour by remember { mutableIntStateOf(initial.hour) }
    var minute by remember { mutableIntStateOf(initial.minute) }
    var repeatMode by remember { mutableStateOf(PersonalAlarmLogic.parseRepeatMode(initial.repeatMode)) }
    var repeatMask by remember { mutableIntStateOf(initial.repeatDaysMask) }
    var intervalDays by remember { mutableIntStateOf(initial.intervalDays.coerceAtLeast(1)) }
    var specificIsoDate by remember { mutableStateOf(initial.specificIsoDate) }
    var soundKey by remember { mutableStateOf(initial.soundKey) }
    var vibrate by remember { mutableStateOf(initial.vibrate) }
    var snoozeMin by remember { mutableIntStateOf(initial.snoozeMinutes.coerceIn(5, 30)) }
    var gradualVolume by remember { mutableStateOf(initial.gradualVolume) }
    var showDatePicker by remember { mutableStateOf(false) }

    val todayP = remember(todayJdn) { PersianCalendarEngine.jdnToPersian(todayJdn) }
    val selectedPersianDateLabel = remember(specificIsoDate, usePersianDigits) {
        val parts = specificIsoDate.split("-")
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val d = parts[2].toIntOrNull()
            if (y != null && m != null && d != null) {
                val p = PersianCalendarEngine.jdnToPersian(PersianCalendarEngine.gregorianToJdn(y, m, d))
                PersianCalendarEngine.formatPersianFull(p, usePersianDigits)
            } else null
        } else null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initial.id == 0L) "زنگ شخصی جدید" else "ویرایش زنگ",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Time stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NumberStepperBox(
                        label = "دقیقه",
                        value = minute,
                        usePersianDigits = usePersianDigits,
                        onInc = { minute = (minute + 1) % 60 },
                        onDec = { minute = (minute + 59) % 60 }
                    )
                    Text(":", fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp))
                    NumberStepperBox(
                        label = "ساعت",
                        value = hour,
                        usePersianDigits = usePersianDigits,
                        onInc = { hour = (hour + 1) % 24 },
                        onDec = { hour = (hour + 23) % 24 }
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(50) },
                    label = { Text("عنوان زنگ (اختیاری)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("alarm_title_input")
                )

                Text("الگوی تکرار", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AlarmRepeatMode.entries.forEach { mode ->
                        FilterChip(
                            selected = repeatMode == mode,
                            onClick = { repeatMode = mode },
                            label = { Text(mode.titleFa) }
                        )
                    }
                }

                when (repeatMode) {
                    AlarmRepeatMode.ONCE -> {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text(selectedPersianDateLabel ?: "انتخاب تاریخ مشخص (اختیاری)")
                        }
                    }
                    AlarmRepeatMode.WEEKDAYS -> {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            PersonalAlarmLogic.orderedPersianWeekDays.forEach { (bit, label) ->
                                val active = (repeatMask and (1 shl bit)) != 0
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                                        .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                                        .clickable { repeatMask = repeatMask xor (1 shl bit) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onBackground,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                    AlarmRepeatMode.INTERVAL_DAYS -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(onClick = { if (intervalDays > 1) intervalDays-- }) { Text("-") }
                            Text(
                                text = "هر ${PersianCalendarEngine.formatDigits(intervalDays.toString(), usePersianDigits)} روز",
                                style = MaterialTheme.typography.titleSmall
                            )
                            OutlinedButton(onClick = { if (intervalDays < 365) intervalDays++ }) { Text("+") }
                        }
                    }
                    AlarmRepeatMode.DAILY -> Unit
                }

                Text("صدای زنگ", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                val ctx = LocalContext.current
                val ringtonePickerLauncher = rememberLauncherForActivityResult(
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
                            soundKey = PersonalAlarmLogic.encodeCustomRingtoneUri(picked.toString())
                            PersonalAlarmScheduler.previewUri(ctx, picked.toString())
                        }
                    }
                }
                val currentToneTitle = remember(soundKey) {
                    PersonalAlarmScheduler.resolveRingtoneTitle(ctx, soundKey)
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AlarmSoundOption.entries.forEach { opt ->
                        FilterChip(
                            selected = soundKey == opt.key,
                            onClick = {
                                soundKey = opt.key
                                onPreviewSound(opt.key)
                            },
                            label = { Text(opt.titleFa) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        val existingUri = PersonalAlarmLogic.extractCustomRingtoneUri(soundKey)?.let {
                            runCatching { Uri.parse(it) }.getOrNull()
                        }
                        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM or RingtoneManager.TYPE_NOTIFICATION)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "انتخاب آهنگ زنگ")
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, existingUri)
                        }
                        ringtonePickerLauncher.launch(intent)
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        if (PersonalAlarmLogic.isCustomRingtoneUri(soundKey)) "آهنگ انتخابی: $currentToneTitle"
                        else "انتخاب از آهنگ‌های گوشی"
                    )
                }

                Text("زمان تعویق (چرت)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(5, 10, 15, 20).forEach { m ->
                        FilterChip(
                            selected = snoozeMin == m,
                            onClick = { snoozeMin = m },
                            label = { Text(PersianCalendarEngine.formatDigits("$m د", usePersianDigits)) }
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("لرزش", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = vibrate, onCheckedChange = { vibrate = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("افزایش تدریجی صدا", style = MaterialTheme.typography.bodyMedium)
                        Text("در دستگاه‌های پشتیبانی‌شده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = gradualVolume, onCheckedChange = { gradualVolume = it })
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        initial.copy(
                            title = title.trim(),
                            hour = hour,
                            minute = minute,
                            enabled = true,
                            repeatMode = repeatMode.name,
                            repeatDaysMask = if (repeatMode == AlarmRepeatMode.WEEKDAYS) repeatMask else 0,
                            intervalDays = intervalDays.coerceAtLeast(1),
                            specificIsoDate = if (repeatMode == AlarmRepeatMode.ONCE) specificIsoDate else "",
                            soundKey = soundKey,
                            vibrate = vibrate,
                            snoozeMinutes = snoozeMin,
                            gradualVolume = gradualVolume
                        )
                    )
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("alarm_save_btn")
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("ذخیره زنگ")
            }
        }
    )

    if (showDatePicker) {
        PersianDatePickerDialog(
            title = "تاریخ اجرای زنگ یک‌بار",
            initialYear = todayP.year,
            initialMonth = todayP.month,
            initialDay = todayP.day,
            minYear = todayP.year,
            maxYear = todayP.year + 5,
            usePersianDigits = usePersianDigits,
            onDismiss = { showDatePicker = false },
            onClear = { specificIsoDate = "" },
            onConfirm = { y, m, d ->
                val jdn = PersianCalendarEngine.persianToJdn(y, m, d)
                specificIsoDate = PersianCalendarEngine.formatIsoKey(jdn)
                showDatePicker = false
            }
        )
    }
}

@Composable
private fun NumberStepperBox(
    label: String,
    value: Int,
    usePersianDigits: Boolean,
    onInc: () -> Unit,
    onDec: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedButton(onClick = onInc, modifier = Modifier.height(48.dp)) { Text("+") }
        Text(
            text = PersianCalendarEngine.formatDigits("%02d".format(value), usePersianDigits),
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 4.dp)
        )
        OutlinedButton(onClick = onDec, modifier = Modifier.height(48.dp)) { Text("-") }
    }
}
