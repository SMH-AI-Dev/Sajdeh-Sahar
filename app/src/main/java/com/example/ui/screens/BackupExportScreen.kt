package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.BackupAndExportEngine
import com.example.domain.BackupParseResult
import com.example.domain.BackupPayload
import com.example.domain.PersianCalendarEngine
import com.example.ui.SabaUiState
import com.example.ui.components.EditorialRowDivider
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.PersianHairlineFrame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupExportScreen(
    state: SabaUiState,
    onRestoreBackup: (BackupPayload, Boolean) -> Unit,
    onBackupSucceeded: (Long) -> Unit,
    onNotify: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = state.prefs

    var includeProfile by remember { mutableStateOf(false) }
    var includeShiftNotes by remember { mutableStateOf(true) }
    var pendingRestore by remember { mutableStateOf<BackupPayload?>(null) }
    var replaceMode by remember { mutableStateOf(false) }

    val dateTag = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    val lastBackupLabel = remember(prefs.lastBackupAtMillis, prefs.usePersianDigits) {
        if (prefs.lastBackupAtMillis <= 0L) "هنوز پشتیبان‌گیری انجام نشده"
        else {
            val formatted = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(prefs.lastBackupAtMillis))
            PersianCalendarEngine.formatDigits(formatted, prefs.usePersianDigits)
        }
    }

    val saveJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val now = System.currentTimeMillis()
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val json = BackupAndExportEngine.encodeBackupJson(
                        templates = state.shiftTemplates,
                        assignments = state.shiftAssignments.values.toList(),
                        events = state.userEvents,
                        tasbihItems = state.tasbihItems,
                        alarms = state.personalAlarms,
                        preferences = prefs,
                        includeProfile = includeProfile,
                        includeShiftNotes = includeShiftNotes,
                        exportedAtMillis = now
                    )
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open output stream")
                }.isSuccess
            }
            if (ok) {
                onBackupSucceeded(now)
                onNotify("فایل پشتیبان آفلاین ذخیره شد")
            } else {
                onNotify("خطا در ذخیره فایل پشتیبان")
            }
        }
    }

    val openJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                }.getOrNull()
            }
            if (text == null) {
                onNotify("امکان خواندن فایل انتخاب‌شده وجود ندارد")
                return@launch
            }
            when (val parsed = BackupAndExportEngine.parseBackupJson(text, prefs)) {
                is BackupParseResult.Success -> {
                    replaceMode = false
                    pendingRestore = parsed.payload
                }
                is BackupParseResult.Error -> onNotify(parsed.messageFa)
            }
        }
    }

    val saveIcsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/calendar")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val ics = BackupAndExportEngine.exportIcs(
                        templates = state.shiftTemplates,
                        assignments = state.shiftAssignments.values.toList(),
                        events = state.userEvents,
                        includeShiftNotes = includeShiftNotes
                    )
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(ics.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open output stream")
                }.isSuccess
            }
            onNotify(if (ok) "فایل تقویم ICS ذخیره شد" else "خطا در خروجی ICS")
        }
    }

    val saveCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val csv = BackupAndExportEngine.exportCsv(
                        templates = state.shiftTemplates,
                        assignments = state.shiftAssignments.values.toList(),
                        events = state.userEvents,
                        includeShiftNotes = includeShiftNotes
                    )
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open output stream")
                }.isSuccess
            }
            onNotify(if (ok) "فایل اکسل CSV ذخیره شد" else "خطا در خروجی CSV")
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        SubScreenHeader(
            title = "پشتیبان‌گیری و خروجی",
            subtitle = "آفلاین، بدون نیاز به حساب کاربری یا فضای ابری",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.CloudOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "ذخیره‌سازی ۱۰۰٪ روی دستگاه",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "آخرین پشتیبان: $lastBackupLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                EditorialSectionHeader(title = "خلاصه داده‌های موجود")
                Spacer(Modifier.height(6.dp))
                PersianHairlineFrame {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        DataStatRow("الگوهای شیفت", state.shiftTemplates.size, prefs.usePersianDigits)
                        EditorialRowDivider()
                        DataStatRow("روزهای شیفت ثبت‌شده", state.shiftAssignments.size, prefs.usePersianDigits)
                        EditorialRowDivider()
                        DataStatRow("یادآورها و رویدادهای تقویم", state.userEvents.size, prefs.usePersianDigits)
                        EditorialRowDivider()
                        DataStatRow("زنگ‌های شخصی", state.personalAlarms.size, prefs.usePersianDigits)
                        EditorialRowDivider()
                        DataStatRow("ذکرها و شمارنده‌ها", state.tasbihItems.size, prefs.usePersianDigits)
                    }
                }
            }

            item {
                EditorialSectionHeader(title = "تنظیمات حریم خصوصی خروجی")
                Spacer(Modifier.height(6.dp))
                PersianHairlineFrame {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("شامل یادداشت‌های شخصی شیفت", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "در فایل پشتیبان، ICS و CSV ذخیره شود",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = includeShiftNotes, onCheckedChange = { includeShiftNotes = it })
                        }
                        EditorialRowDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("شامل پروفایل اختیاری (نام، تولد، جنسیت)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "به‌صورت پیش‌فرض خاموش برای حفظ حریم خصوصی",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(checked = includeProfile, onCheckedChange = { includeProfile = it })
                        }
                    }
                }
            }

            item {
                EditorialSectionHeader(title = "پشتیبان کامل آفلاین (JSON)")
                Spacer(Modifier.height(6.dp))
                PersianHairlineFrame {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "برای انتقال به گوشی جدید یا نگهداری امن روی حافظه دستگاه/کامپیوتر، یک فایل JSON بسازید و هر زمان خواستید بازیابی کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = { saveJsonLauncher.launch("sajdeh_sahar_backup_$dateTag.json") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("backup_export_json_btn")
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("ساخت و ذخیره فایل پشتیبان")
                        }
                        OutlinedButton(
                            onClick = { openJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("backup_restore_json_btn")
                        ) {
                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("بازیابی از فایل پشتیبان")
                        }
                    }
                }
            }

            item {
                EditorialSectionHeader(title = "خروجی تقویم و اکسل")
                Spacer(Modifier.height(6.dp))
                PersianHairlineFrame {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { saveIcsLauncher.launch("sajdeh_sahar_calendar_$dateTag.ics") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("export_ics_btn")
                        ) {
                            Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("خروجی تقویم استاندارد (.ics)")
                        }
                        OutlinedButton(
                            onClick = { saveCsvLauncher.launch("sajdeh_sahar_shifts_$dateTag.csv") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("export_csv_btn")
                        ) {
                            Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("خروجی جدول اکسل فارسی (.csv)")
                        }
                        TextButton(
                            onClick = {
                                val csvSummary = BackupAndExportEngine.exportCsv(
                                    templates = state.shiftTemplates,
                                    assignments = state.shiftAssignments.values.toList(),
                                    events = state.userEvents,
                                    includeShiftNotes = includeShiftNotes
                                ).removePrefix("\uFEFF")
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "خروجی شیفت‌ها و یادآورهای سجده سحر")
                                    putExtra(Intent.EXTRA_TEXT, csvSummary)
                                }
                                context.startActivity(Intent.createChooser(share, "اشتراک‌گذاری داده‌ها"))
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("اشتراک‌گذاری متنی جدول")
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }

    pendingRestore?.let { payload ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text("تأیید بازیابی پشتیبان") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "محتوای فایل: ${PersianCalendarEngine.formatDigits(payload.summaryLabel, prefs.usePersianDigits)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (payload.exportedAtMillis > 0L) {
                        val stamp = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date(payload.exportedAtMillis))
                        Text(
                            text = "زمان ساخت پشتیبان: ${PersianCalendarEngine.formatDigits(stamp, prefs.usePersianDigits)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text("روش بازیابی:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !replaceMode,
                            onClick = { replaceMode = false },
                            label = { Text("ادغام با داده‌های فعلی") }
                        )
                        FilterChip(
                            selected = replaceMode,
                            onClick = { replaceMode = true },
                            label = { Text("جایگزینی کامل") }
                        )
                    }
                    if (replaceMode) {
                        Text(
                            "هشدار: تمام شیفت‌ها، یادآورها، ذکرها و زنگ‌های فعلی با این فایل جایگزین می‌شوند.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingRestore = null }) { Text("انصراف") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreBackup(payload, replaceMode)
                        pendingRestore = null
                    },
                    modifier = Modifier.testTag("confirm_restore_btn")
                ) {
                    Text("بازیابی")
                }
            }
        )
    }
}

@Composable
private fun DataStatRow(label: String, count: Int, usePersianDigits: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = PersianCalendarEngine.formatDigits(count.toString(), usePersianDigits),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
