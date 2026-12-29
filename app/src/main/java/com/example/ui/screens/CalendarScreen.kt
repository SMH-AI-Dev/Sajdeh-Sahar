package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.UserEventEntity
import com.example.domain.PersianCalendarEngine
import com.example.domain.PersianOccasions
import com.example.ui.SabaUiState
import com.example.ui.components.EditorialRowDivider
import com.example.ui.components.EditorialSectionHeader
import com.example.ui.components.PersianHairlineFrame
import com.example.ui.components.ShamsehDivider
import com.example.ui.components.ShiftColorPalette
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.LocalReducedMotion

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventRepeat
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.mutableIntStateOf
import com.example.domain.CalendarEventLogic
import com.example.domain.EventCategory
import com.example.domain.ShiftPresetsCatalog

@Composable
fun CalendarScreen(
    state: SabaUiState,
    onSelectDate: (Int) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onGoToToday: () -> Unit,
    onAssignShift: (Int, Long, String) -> Unit,
    onClearShift: (Int) -> Unit,
    onSaveEvent: (UserEventEntity) -> Unit,
    onDeleteEvent: (UserEventEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showEventDialog by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<UserEventEntity?>(null) }
    val reducedMotion = LocalReducedMotion.current

    val prefs = state.prefs
    val year = state.displayedPersianYear
    val month = state.displayedPersianMonth
    val monthName = PersianCalendarEngine.persianMonths.getOrElse(month - 1) { "" }
    val yearStr = PersianCalendarEngine.formatDigits(year.toString(), prefs.usePersianDigits)
    val daysInMonth = PersianCalendarEngine.persianDaysInMonth(year, month)
    val firstDayJdn = PersianCalendarEngine.persianToJdn(year, month, 1)
    val firstDayDow = PersianCalendarEngine.getFullDate(firstDayJdn, prefs.hijriOffset).dayOfWeekIndex

    val selectedInfo = state.selectedInfo
    val selectedWeekday = PersianCalendarEngine.persianWeekDays.getOrElse(selectedInfo.dayOfWeekIndex) { "" }
    val selectedShift = state.shiftForJdn(state.selectedJdn)
    val selectedOccasions = PersianOccasions.getOccasions(selectedInfo)
    val selectedEvents = state.eventsForJdn(state.selectedJdn)
    val birthdayCountdown = remember(prefs.profileBirthJalali, state.todayJdn, state.nowSecondsOfDay / 60) {
        if (prefs.profileBirthJalali.isNotBlank()) {
            ShiftPresetsCatalog.computeBirthdayCountdown(
                birthJalali = prefs.profileBirthJalali,
                todayJdn = state.todayJdn,
                nowSecondsOfDay = state.nowSecondsOfDay
            )
        } else null
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Open Editorial Month Header + Hairline Grid
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = { onShiftMonth(-1) },
                        modifier = Modifier.testTag("calendar_prev_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "ماه قبل"
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$monthName $yearStr",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val firstH = PersianCalendarEngine.getFullDate(firstDayJdn, prefs.hijriOffset).hijri
                        val lastH = PersianCalendarEngine.getFullDate(firstDayJdn + daysInMonth - 1, prefs.hijriOffset).hijri
                        val hRange = if (firstH.month == lastH.month) {
                            PersianCalendarEngine.hijriMonths.getOrElse(firstH.month - 1) { "" }
                        } else {
                            "${PersianCalendarEngine.hijriMonths.getOrElse(firstH.month - 1) { "" }} — ${PersianCalendarEngine.hijriMonths.getOrElse(lastH.month - 1) { "" }}"
                        }
                        Text(
                            text = hRange,
                            fontFamily = AmiriFontFamily,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onGoToToday,
                            modifier = Modifier.testTag("calendar_today_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Today,
                                contentDescription = "رفتن به امروز",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                        IconButton(
                            onClick = { onShiftMonth(1) },
                            modifier = Modifier.testTag("calendar_next_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                contentDescription = "ماه بعد"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                ShamsehDivider()
                Spacer(Modifier.height(10.dp))

                // Weekday Labels
                Row(modifier = Modifier.fillMaxWidth()) {
                    PersianCalendarEngine.persianWeekDaysShort.forEachIndexed { idx, label ->
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = if (idx == 6) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                EditorialRowDivider()
                Spacer(Modifier.height(8.dp))

                // Month Days Grid with calm reduced-motion-aware transition
                AnimatedContent(
                    targetState = year to month,
                    transitionSpec = {
                        if (reducedMotion) fadeIn(tween(1)) togetherWith fadeOut(tween(1))
                        else fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    },
                    label = "calendar_month_grid"
                ) { (dispYear, dispMonth) ->
                    val dInMonth = PersianCalendarEngine.persianDaysInMonth(dispYear, dispMonth)
                    val fJdn = PersianCalendarEngine.persianToJdn(dispYear, dispMonth, 1)
                    val fDow = PersianCalendarEngine.getFullDate(fJdn, prefs.hijriOffset).dayOfWeekIndex
                    val totalCells = fDow + dInMonth
                    val rows = (totalCells + 6) / 7
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                for (c in 0 until 7) {
                                    val cellIdx = r * 7 + c
                                    val dayNum = cellIdx - fDow + 1
                                    if (dayNum in 1..dInMonth) {
                                        val jdn = fJdn + dayNum - 1
                                        val dayInfo = PersianCalendarEngine.getFullDate(jdn, prefs.hijriOffset)
                                        val isToday = jdn == state.todayJdn
                                        val isSelected = jdn == state.selectedJdn
                                        val isHoliday = PersianOccasions.isHoliday(dayInfo)
                                        val shift = if (prefs.showShiftsInCalendar) state.shiftForJdn(jdn)?.second else null
                                        val hasEvent = state.eventsForJdn(jdn).isNotEmpty()

                                        val bg = when {
                                            isSelected -> MaterialTheme.colorScheme.primary
                                            isToday -> MaterialTheme.colorScheme.primaryContainer
                                            shift != null -> Color(shift.colorHex).copy(alpha = 0.14f)
                                            else -> Color.Transparent
                                        }
                                        val textColor = when {
                                            isSelected -> MaterialTheme.colorScheme.onPrimary
                                            isHoliday -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.onBackground
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.92f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(bg)
                                                .border(
                                                    width = if (isToday && !isSelected) 1.2.dp else 0.dp,
                                                    color = if (isToday && !isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .clickable { onSelectDate(jdn) }
                                                .padding(vertical = 3.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(
                                                    text = PersianCalendarEngine.formatDigits(dayNum.toString(), prefs.usePersianDigits),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = textColor
                                                )
                                                Row(
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    if (shift != null) {
                                                        Box(
                                                            modifier = Modifier
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (isSelected) Color.White.copy(alpha = 0.25f)
                                                                    else Color(shift.colorHex)
                                                                )
                                                                .padding(horizontal = 4.dp, vertical = 1.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = shift.shortCode,
                                                                fontSize = 8.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White,
                                                                maxLines = 1
                                                            )
                                                        }
                                                    } else {
                                                        Text(
                                                            text = PersianCalendarEngine.formatDigits(dayInfo.hijri.day.toString(), prefs.usePersianDigits),
                                                            fontSize = 9.sp,
                                                            color = if (isSelected) Color.White.copy(alpha = 0.8f)
                                                            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                        )
                                                    }
                                                    if (hasEvent) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(4.dp)
                                                                .clip(CircleShape)
                                                                .background(if (isSelected) Color.White else MaterialTheme.colorScheme.secondary)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f).aspectRatio(0.92f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 1b. Birthday Countdown Strip when DOB is set
        if (birthdayCountdown != null) {
            item {
                PersianHairlineFrame(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("calendar_birthday_countdown"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cake,
                            contentDescription = "روز تولد",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        val countdownLabel = if (birthdayCountdown.isTodayBirthday) {
                            "امروز زادروز شماست؛ مبارک باد"
                        } else {
                            val d = PersianCalendarEngine.formatDigits(birthdayCountdown.daysLeft.toString(), prefs.usePersianDigits)
                            val h = PersianCalendarEngine.formatDigits(birthdayCountdown.hoursLeft.toString(), prefs.usePersianDigits)
                            val m = PersianCalendarEngine.formatDigits(birthdayCountdown.minutesLeft.toString(), prefs.usePersianDigits)
                            "روز تولد شما: $d روز • $h ساعت • $m دقیقه"
                        }
                        Text(
                            text = countdownLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 2. Selected Date Details & Quick Shift (Hairline editorial frame)
        item {
            PersianHairlineFrame {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "$selectedWeekday ${PersianCalendarEngine.formatPersianFull(selectedInfo.persian, prefs.usePersianDigits)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "قمری: ${PersianCalendarEngine.formatHijriFull(selectedInfo.hijri, prefs.usePersianDigits)}   •   میلادی: ${PersianCalendarEngine.formatGregorianFull(selectedInfo.gregorian, prefs.usePersianDigits)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(Modifier.height(14.dp))
                    EditorialRowDivider()
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("ثبت سریع شیفت کاری:", style = MaterialTheme.typography.titleSmall)
                        if (selectedShift != null) {
                            TextButton(onClick = { onClearShift(state.selectedJdn) }) {
                                Text("حذف شیفت", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.shiftTemplates, key = { it.id }) { tmpl ->
                            ShiftQuickChip(
                                template = tmpl,
                                isSelected = selectedShift?.second?.id == tmpl.id,
                                onClick = { onAssignShift(state.selectedJdn, tmpl.id, selectedShift?.first?.note ?: "") }
                            )
                        }
                    }

                    if (selectedShift != null) {
                        var shiftNote by remember(state.selectedJdn, selectedShift.first.note) {
                            mutableStateOf(selectedShift.first.note)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = shiftNote,
                                onValueChange = { shiftNote = it },
                                label = { Text("یادداشت شیفت") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    onAssignShift(state.selectedJdn, selectedShift.second.id, shiftNote.trim())
                                },
                                shape = RoundedCornerShape(10.dp)
                            ) { Text("ثبت") }
                        }
                    }

                    if (selectedOccasions.isNotEmpty()) {
                        Spacer(Modifier.height(14.dp))
                        EditorialRowDivider()
                        Spacer(Modifier.height(10.dp))
                        Text("مناسبت‌های روز:", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(4.dp))
                        selectedOccasions.forEach { occ ->
                            Text(
                                text = "• ${occ.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (occ.isHoliday) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Personal Events & Reminders (Open hairline list)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EditorialSectionHeader(
                    title = "یادآورها و رویدادهای شخصی",
                    trailing = {
                        Surface(
                            onClick = {
                                editingEvent = UserEventEntity(
                                    isoDate = PersianCalendarEngine.formatIsoKey(state.selectedJdn),
                                    title = "",
                                    timeText = "09:00",
                                    colorHex = EventCategory.PERSONAL.defaultColorHex
                                )
                                showEventDialog = true
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.testTag("calendar_add_event_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = "افزودن یادآور",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "افزودن",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                )
                if (selectedEvents.isEmpty()) {
                    Text(
                        text = "برای این تاریخ یادآوری ثبت نشده است.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                } else {
                    PersianHairlineFrame {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            selectedEvents.forEachIndexed { idx, ev ->
                                val cat = CalendarEventLogic.categoryFor(ev.category)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            editingEvent = ev
                                            showEventDialog = true
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color(ev.colorHex))
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(ev.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            if (ev.repeatYearlyJalali) {
                                                Icon(
                                                    Icons.Rounded.EventRepeat,
                                                    contentDescription = "تکرار سالانه شمسی",
                                                    tint = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                            if (ev.reminderEnabled) {
                                                Icon(
                                                    Icons.Rounded.NotificationsActive,
                                                    contentDescription = "یادآور فعال",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                        val timeLabel = if (ev.timeText.isNotBlank()) PersianCalendarEngine.formatDigits(ev.timeText, prefs.usePersianDigits) else ""
                                        val reminderPart = if (ev.reminderEnabled) CalendarEventLogic.formatOffsetLabel(ev.reminderMinutesBefore, prefs.usePersianDigits) else ""
                                        val sub = listOf(cat.titleFa, timeLabel, reminderPart, ev.note)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" • ")
                                        if (sub.isNotBlank()) {
                                            Text(
                                                sub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(onClick = {
                                        editingEvent = ev
                                        showEventDialog = true
                                    }) {
                                        Icon(
                                            Icons.Rounded.Edit,
                                            contentDescription = "ویرایش یادآور",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(onClick = { onDeleteEvent(ev) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "حذف یادآور",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (idx < selectedEvents.lastIndex) EditorialRowDivider()
                            }
                        }
                    }
                }
            }
        }

        // 4. Upcoming Reminders (next 30 days)
        item {
            val upcoming = remember(state.userEvents, state.todayJdn) {
                CalendarEventLogic.upcomingEvents(state.userEvents, state.todayJdn, 30).take(8)
            }
            if (upcoming.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    EditorialSectionHeader(title = "رویدادهای پیش‌رو (۳۰ روز آینده)")
                    PersianHairlineFrame {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            upcoming.forEachIndexed { idx, (jdn, ev) ->
                                val p = PersianCalendarEngine.jdnToPersian(jdn)
                                val dLabel = if (jdn == state.todayJdn) "امروز"
                                else if (jdn == state.todayJdn + 1) "فردا"
                                else PersianCalendarEngine.formatPersianFull(p, prefs.usePersianDigits)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectDate(jdn) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(ev.colorHex))
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ev.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            text = listOf(dLabel, PersianCalendarEngine.formatDigits(ev.timeText, prefs.usePersianDigits))
                                                .filter { it.isNotBlank() }
                                                .joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (ev.repeatYearlyJalali) {
                                        Text(
                                            "سالانه",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                                if (idx < upcoming.lastIndex) EditorialRowDivider()
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEventDialog && editingEvent != null) {
        EventEditorDialog(
            initial = editingEvent!!,
            usePersianDigits = prefs.usePersianDigits,
            onDismiss = {
                showEventDialog = false
                editingEvent = null
            },
            onSave = { updated ->
                onSaveEvent(updated)
                showEventDialog = false
                editingEvent = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EventEditorDialog(
    initial: UserEventEntity,
    usePersianDigits: Boolean,
    onDismiss: () -> Unit,
    onSave: (UserEventEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial.title) }
    var time by remember { mutableStateOf(initial.timeText.ifBlank { "09:00" }) }
    var note by remember { mutableStateOf(initial.note) }
    var category by remember { mutableStateOf(CalendarEventLogic.categoryFor(initial.category)) }
    var colorHex by remember { mutableStateOf(initial.colorHex) }
    var repeatYearly by remember { mutableStateOf(initial.repeatYearlyJalali) }
    var reminderEnabled by remember { mutableStateOf(initial.reminderEnabled) }
    var reminderOffset by remember { mutableIntStateOf(initial.reminderMinutesBefore) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial.id == 0L) "افزودن یادآور جدید" else "ویرایش یادآور")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("عنوان یادآور یا رویداد") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("event_title_input")
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it.take(5) },
                    label = { Text("ساعت (مثلاً 09:30)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("دسته‌بندی", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EventCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                colorHex = cat.defaultColorHex
                            },
                            label = { Text(cat.titleFa) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("تکرار سالانه شمسی", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = repeatYearly, onCheckedChange = { repeatYearly = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("اعلان یادآور", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reminderEnabled, onCheckedChange = { reminderEnabled = it })
                }
                if (reminderEnabled) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CalendarEventLogic.reminderOffsetOptions.forEach { (mins, label) ->
                            FilterChip(
                                selected = reminderOffset == mins,
                                onClick = { reminderOffset = mins },
                                label = { Text(if (usePersianDigits) label else PersianCalendarEngine.formatDigits(label, false)) }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(300) },
                    label = { Text("توضیحات (اختیاری)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShiftColorPalette.take(6).forEach { hex ->
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(30.dp)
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
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(
                            initial.copy(
                                title = title.trim(),
                                timeText = time.trim(),
                                note = note.trim(),
                                colorHex = colorHex,
                                category = category.key,
                                repeatYearlyJalali = repeatYearly,
                                reminderEnabled = reminderEnabled,
                                reminderMinutesBefore = reminderOffset
                            )
                        )
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.testTag("event_save_btn")
            ) {
                Text("ذخیره")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("انصراف") }
        }
    )
}
