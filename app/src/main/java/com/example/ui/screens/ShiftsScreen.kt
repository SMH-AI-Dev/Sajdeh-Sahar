package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.db.ShiftTemplateEntity
import com.example.data.prefs.SabaPreferences
import com.example.domain.PersianCalendarEngine
import com.example.domain.ShiftPresetsCatalog
import com.example.ui.SabaUiState
import com.example.ui.components.EditorialRowDivider
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.PersianBadgeTag
import com.example.ui.components.PersianDatePickerDialog
import com.example.ui.components.PersianHairlineFrame
import com.example.ui.components.ShamsehDivider
import com.example.ui.components.ShiftColorPalette
import com.example.ui.components.ShiftIconOptions
import com.example.ui.components.shiftIconForKey

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShiftsScreen(
    state: SabaUiState,
    onSaveTemplate: (ShiftTemplateEntity) -> Unit,
    onDeleteTemplate: (ShiftTemplateEntity) -> Unit,
    onApplyCycle: (Int, Int, List<Long>) -> Unit,
    onClearMonth: (Int, Int) -> Unit,
    onUpdatePrefs: ((SabaPreferences) -> SabaPreferences) -> Unit,
    onBuildMonthlyReport: (Int, Int) -> String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var editingTemplate by remember { mutableStateOf<ShiftTemplateEntity?>(null) }
    var showTemplateDialog by remember { mutableStateOf(false) }
    var confirmClearMonth by remember { mutableStateOf(false) }

    val customSequence = remember { mutableStateListOf<Long>() }
    var cycleDays by remember { mutableIntStateOf(90) }
    var cycleStartJdn by remember(state.todayJdn) { mutableIntStateOf(state.todayJdn) }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var selectedPresetId by remember { mutableStateOf<String?>(null) }

    val prefs = state.prefs
    val year = state.displayedPersianYear
    val month = state.displayedPersianMonth
    val monthName = PersianCalendarEngine.persianMonths.getOrElse(month - 1) { "" }
    val daysInMonth = PersianCalendarEngine.persianDaysInMonth(year, month)
    val firstOfMonthJdn = PersianCalendarEngine.persianToJdn(year, month, 1)

    val countsByTemplate = remember(state.shiftAssignments, state.shiftTemplates, year, month) {
        val map = mutableMapOf<Long, Int>()
        for (d in 0 until daysInMonth) {
            val tmpl = state.shiftForJdn(firstOfMonthJdn + d)?.second ?: continue
            map[tmpl.id] = (map[tmpl.id] ?: 0) + 1
        }
        map
    }
    val totalWorkMinutes = remember(countsByTemplate, state.shiftTemplates) {
        countsByTemplate.entries.sumOf { (tid, count) ->
            val mins = state.shiftTemplates.find { it.id == tid }?.durationMinutes ?: 0
            mins * count
        }
    }
    val totalAssignedDays = countsByTemplate.values.sum()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Editorial Monthly Summary Strip (Open layout)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "شیفت‌های کاری",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "آمار و برنامه‌ریزی ماه $monthName",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                val report = onBuildMonthlyReport(year, month)
                                runCatching {
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "برنامه شیفت $monthName")
                                        putExtra(Intent.EXTRA_TEXT, report)
                                    }
                                    context.startActivity(Intent.createChooser(share, "اشتراک‌گذاری برنامه شیفت"))
                                }
                            },
                            modifier = Modifier.testTag("share_month_shifts_btn")
                        ) {
                            Icon(
                                Icons.Rounded.Share,
                                contentDescription = "اشتراک‌گذاری برنامه شیفت ماهانه",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (totalAssignedDays > 0) {
                            IconButton(
                                onClick = { confirmClearMonth = true },
                                modifier = Modifier.testTag("clear_month_shifts_btn")
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteSweep,
                                    contentDescription = "پاک کردن شیفت‌های ماه",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }

                val hoursStr = PersianCalendarEngine.formatDigits(
                    (totalWorkMinutes / 60).toString(),
                    prefs.usePersianDigits
                )
                val daysStr = PersianCalendarEngine.formatDigits(
                    totalAssignedDays.toString(),
                    prefs.usePersianDigits
                )
                PersianHairlineFrame {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("مجموع ساعات کاری", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(2.dp))
                                Text("$hoursStr ساعت", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            Box(
                                modifier = Modifier
                                    .width(0.8.dp)
                                    .height(36.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Text("روزهای ثبت‌شده", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(2.dp))
                                Text("$daysStr روز", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                            }
                        }

                        if (totalAssignedDays > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                state.shiftTemplates.forEach { tmpl ->
                                    val c = countsByTemplate[tmpl.id] ?: 0
                                    if (c > 0) {
                                        Box(
                                            modifier = Modifier
                                                .weight(c.toFloat())
                                                .fillMaxHeight()
                                                .background(Color(tmpl.colorHex))
                                        )
                                    }
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                state.shiftTemplates.forEach { tmpl ->
                                    val c = countsByTemplate[tmpl.id] ?: 0
                                    if (c > 0) {
                                        val cStr = PersianCalendarEngine.formatDigits(c.toString(), prefs.usePersianDigits)
                                        PersianBadgeTag(label = "${tmpl.name}: $cStr روز", color = Color(tmpl.colorHex))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Shift Display in Calendar + Start Reminder
        item {
            PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("نمایش شیفت کاری در تقویم", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "نمایش نشان رنگی شیفت روی خانه‌های تقویم ماهانه",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.showShiftsInCalendar,
                            onCheckedChange = { show -> onUpdatePrefs { it.copy(showShiftsInCalendar = show) } },
                            modifier = Modifier.testTag("show_shifts_in_calendar_switch")
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    EditorialRowDivider()
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("یادآور شروع شیفت کاری", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "هشدار خودکار پیش از آغاز شیفت روزانه",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.shiftReminderEnabled,
                            onCheckedChange = { en -> onUpdatePrefs { it.copy(shiftReminderEnabled = en) } },
                            modifier = Modifier.testTag("shift_reminder_switch")
                        )
                    }
                    if (prefs.shiftReminderEnabled) {
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 45, 60).forEach { mins ->
                                FilterChip(
                                    selected = prefs.shiftReminderMinutes == mins,
                                    onClick = { onUpdatePrefs { it.copy(shiftReminderMinutes = mins) } },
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

        // 3. Saved Shift Templates (Hairline-divided rows)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EditorialSectionHeader(
                    title = "نمونه‌های ذخیره‌شده شیفت",
                    subtitle = "افزودن، ویرایش و حذف الگوهای کاری",
                    trailing = {
                        Surface(
                            onClick = {
                                editingTemplate = null
                                showTemplateDialog = true
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("add_shift_template_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "نمونه جدید", tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("جدید", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                    }
                )
                PersianHairlineFrame {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        state.shiftTemplates.forEachIndexed { idx, tmpl ->
                            val color = Color(tmpl.colorHex)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(color)
                                )
                                Spacer(Modifier.width(12.dp))
                                Icon(
                                    imageVector = shiftIconForKey(tmpl.iconKey),
                                    contentDescription = tmpl.name,
                                    tint = color,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${tmpl.name} (${tmpl.shortCode})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val detail = if (tmpl.durationMinutes > 0) {
                                        PersianCalendarEngine.formatDigits(
                                            "${tmpl.startTime} تا ${tmpl.endTime}  •  ${tmpl.durationMinutes / 60} ساعت",
                                            prefs.usePersianDigits
                                        )
                                    } else {
                                        "استراحت (بدون ساعت کاری)"
                                    }
                                    Text(
                                        text = detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingTemplate = tmpl
                                        showTemplateDialog = true
                                    }
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "ویرایش نمونه", tint = color)
                                }
                                IconButton(onClick = { onDeleteTemplate(tmpl) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف نمونه", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            if (idx < state.shiftTemplates.lastIndex) EditorialRowDivider()
                        }
                    }
                }
            }
        }

        // 4. Cyclic Rotation Generator with 20 Standard Presets & Jalali Start Date
        item {
            ShamsehDivider()
            Spacer(Modifier.height(10.dp))
            val cycleStartPersian = remember(cycleStartJdn) { PersianCalendarEngine.jdnToPersian(cycleStartJdn) }
            val startMonthName = PersianCalendarEngine.persianMonths.getOrElse(cycleStartPersian.month - 1) { "" }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EditorialSectionHeader(
                    title = "تعیین شیفت کاری و الگوی چرخشی",
                    subtitle = "تاریخ شروع را انتخاب کرده و از ۲۰ الگوی استاندارد یا ترکیب دلخواه استفاده کنید"
                )

                // Start Date (Day / Month / Year)
                PersianHairlineFrame {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تاریخ شروع شیفت", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { cycleStartJdn = firstOfMonthJdn }) {
                                Text("اول $monthName")
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showStartDatePicker = true },
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.weight(0.9f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("روز", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        PersianCalendarEngine.formatDigits(cycleStartPersian.day.toString(), prefs.usePersianDigits),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1.3f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("ماه", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(startMonthName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("سال", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        PersianCalendarEngine.formatDigits(cycleStartPersian.year.toString(), prefs.usePersianDigits),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // 20 Standard Presets List
                Text("الگوهای آماده چرخش شیفت (۲۰ مدل):", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                PersianHairlineFrame {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        ShiftPresetsCatalog.presets.forEachIndexed { idx, preset ->
                            val isSelected = selectedPresetId == preset.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val resolved = ShiftPresetsCatalog.resolveTemplateIds(preset, state.shiftTemplates)
                                        if (resolved != null) {
                                            selectedPresetId = preset.id
                                            customSequence.clear()
                                            customSequence.addAll(resolved)
                                        }
                                    }
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                        else Color.Transparent
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("shift_preset_${preset.id}"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        val resolved = ShiftPresetsCatalog.resolveTemplateIds(preset, state.shiftTemplates)
                                        if (resolved != null) {
                                            selectedPresetId = preset.id
                                            customSequence.clear()
                                            customSequence.addAll(resolved)
                                        }
                                    }
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = if (prefs.usePersianDigits) preset.titleFa else PersianCalendarEngine.formatDigits(preset.titleFa, false),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (idx < ShiftPresetsCatalog.presets.lastIndex) EditorialRowDivider()
                        }
                    }
                }

                // Custom Sequence Builder
                Text("یا ساخت الگوی ترکیبی دلخواه:", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    state.shiftTemplates.forEach { tmpl ->
                        val c = Color(tmpl.colorHex)
                        Surface(
                            onClick = {
                                selectedPresetId = null
                                customSequence.add(tmpl.id)
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = c.copy(alpha = 0.12f),
                            modifier = Modifier.border(0.8.dp, c.copy(alpha = 0.35f), RoundedCornerShape(8.dp))
                        ) {
                            Text(
                                text = "+ ${tmpl.name}",
                                style = MaterialTheme.typography.labelMedium,
                                color = c,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                if (customSequence.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "چرخه انتخاب‌شده (${PersianCalendarEngine.formatDigits(customSequence.size.toString(), prefs.usePersianDigits)} روز):",
                            style = MaterialTheme.typography.labelLarge
                        )
                        TextButton(onClick = {
                            selectedPresetId = null
                            customSequence.clear()
                        }) {
                            Text("پاک کردن", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(customSequence.size) { idx ->
                            val tmpl = state.shiftTemplates.find { it.id == customSequence[idx] }
                            if (tmpl != null) {
                                Surface(
                                    onClick = {
                                        selectedPresetId = null
                                        customSequence.removeAt(idx)
                                    },
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(tmpl.colorHex)
                                ) {
                                    Text(
                                        text = "${PersianCalendarEngine.formatDigits((idx + 1).toString(), prefs.usePersianDigits)}:${tmpl.shortCode}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 60, 90, 180, 365).forEach { d ->
                        FilterChip(
                            selected = cycleDays == d,
                            onClick = { cycleDays = d },
                            label = {
                                Text("${PersianCalendarEngine.formatDigits(d.toString(), prefs.usePersianDigits)} روز")
                            }
                        )
                    }
                }

                Button(
                    onClick = {
                        onApplyCycle(cycleStartJdn, cycleDays, customSequence.toList())
                    },
                    enabled = customSequence.isNotEmpty(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("apply_shift_cycle_btn")
                ) {
                    Text("ثبت و اعمال شیفت روی تقویم")
                }
            }
        }
    }

    if (showStartDatePicker) {
        val p = PersianCalendarEngine.jdnToPersian(cycleStartJdn)
        PersianDatePickerDialog(
            title = "تاریخ شروع شیفت کاری",
            initialYear = p.year,
            initialMonth = p.month,
            initialDay = p.day,
            minYear = 1390,
            maxYear = 1420,
            usePersianDigits = prefs.usePersianDigits,
            onDismiss = { showStartDatePicker = false },
            onConfirm = { y, m, d ->
                cycleStartJdn = PersianCalendarEngine.persianToJdn(y, m, d)
                showStartDatePicker = false
            }
        )
    }

    if (showTemplateDialog) {
        ShiftTemplateDialog(
            existing = editingTemplate,
            onDismiss = { showTemplateDialog = false },
            onSave = { tmpl ->
                onSaveTemplate(tmpl)
                showTemplateDialog = false
            }
        )
    }

    if (confirmClearMonth) {
        AlertDialog(
            onDismissRequest = { confirmClearMonth = false },
            title = { Text("پاک کردن شیفت‌های $monthName") },
            text = { Text("آیا مطمئن هستید که تمام شیفت‌های ثبت‌شده در این ماه پاک شوند؟") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        onClearMonth(year, month)
                        confirmClearMonth = false
                    }
                ) { Text("بله، پاک کن") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearMonth = false }) { Text("انصراف") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShiftTemplateDialog(
    existing: ShiftTemplateEntity?,
    onDismiss: () -> Unit,
    onSave: (ShiftTemplateEntity) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var shortCode by remember { mutableStateOf(existing?.shortCode ?: "") }
    var startTime by remember { mutableStateOf(existing?.startTime ?: "07:00") }
    var endTime by remember { mutableStateOf(existing?.endTime ?: "15:00") }
    var hoursText by remember { mutableStateOf(((existing?.durationMinutes ?: 480) / 60).toString()) }
    var colorHex by remember { mutableStateOf(existing?.colorHex ?: ShiftColorPalette.first()) }
    var iconKey by remember { mutableStateOf(existing?.iconKey ?: "sun") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "افزودن نمونه شیفت جدید" else "ویرایش نمونه شیفت") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام شیفت (مثلاً شیفت صبح)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = shortCode,
                        onValueChange = { if (it.length <= 2) shortCode = it },
                        label = { Text("کد کوتاه") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = hoursText,
                        onValueChange = { hoursText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("مدت (ساعت)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startTime,
                        onValueChange = { startTime = it },
                        label = { Text("شروع") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endTime,
                        onValueChange = { endTime = it },
                        label = { Text("پایان") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("رنگ:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShiftColorPalette.take(6).forEach { hex ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (colorHex == hex) 3.dp else 0.dp,
                                    color = if (colorHex == hex) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { colorHex = hex }
                        )
                    }
                }
                Text("آیکون:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShiftIconOptions.forEach { (key, label) ->
                        FilterChip(
                            selected = iconKey == key,
                            onClick = { iconKey = key },
                            label = { Text(label) },
                            leadingIcon = {
                                Icon(
                                    shiftIconForKey(key),
                                    contentDescription = label,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val mins = (hoursText.toIntOrNull() ?: 0) * 60
                    val code = shortCode.ifBlank { name.take(1).ifBlank { "ش" } }
                    onSave(
                        ShiftTemplateEntity(
                            id = existing?.id ?: 0L,
                            name = name.trim(),
                            shortCode = code.trim(),
                            startTime = startTime.trim(),
                            endTime = endTime.trim(),
                            durationMinutes = mins,
                            colorHex = colorHex,
                            iconKey = iconKey,
                            isBuiltIn = existing?.isBuiltIn ?: false
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) { Text("ذخیره") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
