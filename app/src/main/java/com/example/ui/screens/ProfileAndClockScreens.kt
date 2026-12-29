package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.prefs.UserGender
import com.example.domain.PersianCalendarEngine
import com.example.domain.PrayerTimesEngine
import com.example.ui.SabaUiState
import com.example.ui.components.EditorialRowDivider
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.PersianBadgeTag
import com.example.ui.components.PersianHairlineFrame
import com.example.ui.components.ShamsehDivider
import com.example.ui.theme.JetBrainsMonoFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfilePrivacyScreen(
    state: SabaUiState,
    onSaveProfile: (String, String, UserGender, Boolean) -> Unit,
    onDeleteProfile: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val prefs = state.prefs
    val initialParts = remember(prefs.profileBirthJalali) { prefs.profileBirthJalali.split("-") }

    var displayName by remember(prefs.profileDisplayName) { mutableStateOf(prefs.profileDisplayName) }
    var birthYear by remember(prefs.profileBirthJalali) { mutableStateOf(initialParts.getOrNull(0) ?: "") }
    var birthMonth by remember(prefs.profileBirthJalali) { mutableStateOf(initialParts.getOrNull(1) ?: "") }
    var birthDay by remember(prefs.profileBirthJalali) { mutableStateOf(initialParts.getOrNull(2) ?: "") }
    var gender by remember(prefs.profileGender) { mutableStateOf(prefs.profileGender) }
    var birthdayReminder by remember(prefs.birthdayReminderEnabled) { mutableStateOf(prefs.birthdayReminderEnabled) }
    var confirmDelete by remember { mutableStateOf(false) }

    val validatedBirth = remember(birthYear, birthMonth, birthDay) {
        parseJalaliBirthInput(birthYear, birthMonth, birthDay)
    }
    val hasPartialBirth = birthYear.isNotBlank() || birthMonth.isNotBlank() || birthDay.isNotBlank()
    val birthError = hasPartialBirth && validatedBirth == null

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "پروفایل و حریم خصوصی",
            subtitle = "ویرایش یا حذف اطلاعات اختیاری ذخیره‌شده روی گوشی",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PersianHairlineFrame(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "حریم خصوصی محلی",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "داده فقط روی همین دستگاه می‌ماند",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "برنامه سجده سحر هیچ سروری ندارد، اطلاعاتی ارسال نمی‌کند و تبلیغات هدفمند ندارد. همه فیلدهای زیر کاملاً اختیاری هستند.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("نام نمایشی (اختیاری)", style = MaterialTheme.typography.titleSmall)
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(40) },
                        label = { Text("نام یا لقب دلخواه") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )
                }
            }

            item {
                var showBirthPicker by remember { mutableStateOf(false) }
                val gregLabel = validatedBirth?.let {
                    com.example.ui.components.jalaliIsoToGregorianLabel(it, prefs.usePersianDigits)
                }
                val jalaliLabel = validatedBirth?.let { iso ->
                    val p = iso.split("-")
                    PersianCalendarEngine.formatPersianFull(
                        com.example.domain.PersianDate(p[0].toInt(), p[1].toInt(), p[2].toInt()),
                        prefs.usePersianDigits
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("تاریخ تولد شمسی (اختیاری)", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showBirthPicker = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_birth_picker_btn")
                        ) {
                            Text(jalaliLabel ?: "انتخاب از تقویم شمسی")
                        }
                        if (validatedBirth != null) {
                            OutlinedButton(
                                onClick = {
                                    birthYear = ""; birthMonth = ""; birthDay = ""
                                    birthdayReminder = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("حذف")
                            }
                        }
                    }
                    if (gregLabel != null) {
                        Text(
                            text = "معادل میلادی: $gregLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = birthDay,
                            onValueChange = { birthDay = it.filter(Char::isDigit).take(2) },
                            label = { Text("روز") },
                            singleLine = true,
                            isError = birthError,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = birthMonth,
                            onValueChange = { birthMonth = it.filter(Char::isDigit).take(2) },
                            label = { Text("ماه") },
                            singleLine = true,
                            isError = birthError,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = birthYear,
                            onValueChange = { birthYear = it.filter(Char::isDigit).take(4) },
                            label = { Text("سال") },
                            singleLine = true,
                            isError = birthError,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.4f)
                        )
                    }
                    if (birthError) {
                        Text(
                            text = "تاریخ شمسی معتبر نیست یا یکی از خانه‌ها ناقص است.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                if (showBirthPicker) {
                    com.example.ui.components.PersianDatePickerDialog(
                        title = "ویرایش تاریخ تولد شمسی",
                        initialYear = birthYear.toIntOrNull() ?: com.example.domain.ShiftPresetsCatalog.DEFAULT_BIRTH_YEAR,
                        initialMonth = birthMonth.toIntOrNull() ?: com.example.domain.ShiftPresetsCatalog.DEFAULT_BIRTH_MONTH,
                        initialDay = birthDay.toIntOrNull() ?: com.example.domain.ShiftPresetsCatalog.DEFAULT_BIRTH_DAY,
                        minYear = 1300,
                        maxYear = 1405,
                        usePersianDigits = prefs.usePersianDigits,
                        onDismiss = { showBirthPicker = false },
                        onClear = {
                            birthYear = ""; birthMonth = ""; birthDay = ""
                            birthdayReminder = false
                        },
                        onConfirm = { y, m, d ->
                            birthYear = y.toString()
                            birthMonth = m.toString().padStart(2, '0')
                            birthDay = d.toString().padStart(2, '0')
                            showBirthPicker = false
                        }
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("جنسیت (اختیاری)", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "پیام‌های روزانه به‌صورت پیش‌فرض بی‌طرف هستند. انتخاب این گزینه صرفاً لحن برخی پیام‌های انسانی را متنوع می‌کند.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UserGender.entries.forEach { opt ->
                            FilterChip(
                                selected = gender == opt,
                                onClick = { gender = opt },
                                label = { Text(opt.titleFa) }
                            )
                        }
                    }
                }
            }

            if (validatedBirth != null) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تبریک زادروز در صفحه امروز", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "فقط در روز تولدتان نمایش داده می‌شود",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = birthdayReminder,
                            onCheckedChange = { birthdayReminder = it }
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        onSaveProfile(
                            displayName.trim(),
                            validatedBirth ?: "",
                            gender,
                            birthdayReminder && validatedBirth != null
                        )
                    },
                    enabled = !birthError,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("profile_save_btn")
                ) {
                    Text("ذخیره تغییرات")
                }
            }

            if (prefs.hasPersonalProfile) {
                item {
                    ShamsehDivider()
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { confirmDelete = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("profile_delete_btn")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("حذف کامل اطلاعات پروفایل از دستگاه")
                    }
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("حذف اطلاعات پروفایل") },
            text = { Text("آیا مطمئن هستید که نام، تاریخ تولد و جنسیت ذخیره‌شده از دستگاه پاک شوند؟") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        onDeleteProfile()
                        displayName = ""
                        birthYear = ""
                        birthMonth = ""
                        birthDay = ""
                        gender = UserGender.UNSPECIFIED
                        birthdayReminder = false
                        confirmDelete = false
                    }
                ) { Text("بله، حذف شود") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("انصراف") }
            }
        )
    }
}

/**
 * Clean Phase 1-A entry point for Clock & Alarms.
 * Surfaces existing live clock and active Azan/Shift alarm summary without prematurely building Phase 1-C.
 */
@Composable
fun ClockAlarmsEntryScreen(
    state: SabaUiState,
    onOpenClockThemes: () -> Unit,
    onOpenPersonalAlarms: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val prefs = state.prefs
    val h = state.nowSecondsOfDay / 3600
    val m = (state.nowSecondsOfDay % 3600) / 60
    val s = state.nowSecondsOfDay % 60
    val liveClock = PersianCalendarEngine.formatDigits("%02d:%02d:%02d".format(h, m, s), prefs.usePersianDigits)
    val nextPrayer = state.nextPrayer
    val nextTime = PrayerTimesEngine.formatMinutes(nextPrayer.targetMinutes, prefs.usePersianDigits)

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "ساعت و هشدارها",
            subtitle = "نمای زنده ساعت، اذان‌گو و یادآور شیفت کاری",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "افق ${state.selectedCity.nameFa}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = liveClock,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "اذان بعدی: ${nextPrayer.key.labelFa} ساعت $nextTime",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                EditorialSectionHeader(title = "وضعیت هشدارهای فعال فعلی")
                Spacer(Modifier.height(8.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    AlarmSummaryRow(
                        label = "اذان‌گو (صبح تا عشاء)",
                        value = listOfNotNull(
                            if (prefs.azanFajrEnabled) "صبح" else null,
                            if (prefs.azanDhuhrEnabled) "ظهر" else null,
                            if (prefs.azanAsrEnabled) "عصر" else null,
                            if (prefs.azanMaghribEnabled) "مغرب" else null,
                            if (prefs.azanIshaEnabled) "عشاء" else null
                        ).ifEmpty { listOf("خاموش") }.joinToString("، ")
                    )
                    EditorialRowDivider()
                    AlarmSummaryRow(
                        label = "یادآور پیش از اذان",
                        value = if (prefs.preAzanEnabled) {
                            "${PersianCalendarEngine.formatDigits(prefs.preAzanMinutes.toString(), prefs.usePersianDigits)} دقیقه قبل"
                        } else "خاموش"
                    )
                    EditorialRowDivider()
                    AlarmSummaryRow(
                        label = "نوع صدای هشدار",
                        value = prefs.azanSoundMode.titleFa
                    )
                    EditorialRowDivider()
                    AlarmSummaryRow(
                        label = "یادآور شروع شیفت کاری",
                        value = if (prefs.shiftReminderEnabled) {
                            "${PersianCalendarEngine.formatDigits(prefs.shiftReminderMinutes.toString(), prefs.usePersianDigits)} دقیقه قبل"
                        } else "خاموش"
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("clock_open_settings")
                    ) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تنظیم اذان")
                    }
                    OutlinedButton(
                        onClick = onOpenNotifications,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("clock_open_notifs")
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("نوار اعلان")
                    }
                }
            }

            item {
                ShamsehDivider()
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenClockThemes,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("clock_open_themes")
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("۲۰ تم ساعت")
                    }
                    Button(
                        onClick = onOpenPersonalAlarms,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("clock_open_personal_alarms")
                    ) {
                        Icon(Icons.Rounded.Alarm, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("زنگ‌های شخصی")
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "ساعت و زنگ‌های شخصی کاملاً مستقل از هشدار اذان و شیفت کاری هستند و بدون محدودیت تعداد ثبت می‌شوند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AlarmSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
