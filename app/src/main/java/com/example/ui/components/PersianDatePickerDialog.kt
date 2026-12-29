package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.PersianCalendarEngine

/**
 * Pure Jetpack Compose Solar Hijri (Jalali) date picker dialog with leap-year clamping
 * and live Gregorian equivalent preview. Supports configurable year range for DOB or alarms.
 */
@Composable
fun PersianDatePickerDialog(
    title: String,
    initialYear: Int,
    initialMonth: Int,
    initialDay: Int,
    minYear: Int = 1300,
    maxYear: Int = 1450,
    usePersianDigits: Boolean = true,
    onDismiss: () -> Unit,
    onClear: (() -> Unit)? = null,
    onConfirm: (year: Int, month: Int, day: Int) -> Unit
) {
    var year by remember { mutableIntStateOf(initialYear.coerceIn(minYear, maxYear)) }
    var month by remember { mutableIntStateOf(initialMonth.coerceIn(1, 12)) }
    val maxDay = PersianCalendarEngine.persianDaysInMonth(year, month)
    var day by remember { mutableIntStateOf(initialDay.coerceIn(1, maxDay)) }

    // Keep day valid when month or leap year changes
    LaunchedEffect(year, month) {
        val allowed = PersianCalendarEngine.persianDaysInMonth(year, month)
        if (day > allowed) day = allowed
    }

    val safeDay = day.coerceIn(1, maxDay)
    val previewJdn = PersianCalendarEngine.persianToJdn(year, month, safeDay)
    val previewInfo = PersianCalendarEngine.getFullDate(previewJdn, 0)
    val jalaliPreview = PersianCalendarEngine.formatPersianFull(previewInfo.persian, usePersianDigits)
    val gregorianPreview = PersianCalendarEngine.formatGregorianFull(previewInfo.gregorian, usePersianDigits)

    val years = remember(minYear, maxYear) { (maxYear downTo minYear).toList() }
    val months = remember { (1..12).toList() }
    val days = remember(maxDay) { (1..maxDay).toList() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$jalaliPreview  •  $gregorianPreview",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PickerColumn(
                    label = "روز",
                    items = days,
                    selected = safeDay,
                    format = { PersianCalendarEngine.formatDigits(it.toString(), usePersianDigits) },
                    onSelect = { day = it },
                    modifier = Modifier.weight(0.85f)
                )
                PickerColumn(
                    label = "ماه",
                    items = months,
                    selected = month,
                    format = { m -> PersianCalendarEngine.persianMonths.getOrElse(m - 1) { m.toString() } },
                    onSelect = { month = it },
                    modifier = Modifier.weight(1.3f)
                )
                PickerColumn(
                    label = "سال",
                    items = years,
                    selected = year,
                    format = { PersianCalendarEngine.formatDigits(it.toString(), usePersianDigits) },
                    onSelect = { year = it },
                    modifier = Modifier.weight(1.05f)
                )
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (onClear != null) {
                    TextButton(
                        onClick = {
                            onClear()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("persian_picker_clear")
                    ) {
                        Text("پاک کردن", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text("انصراف")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(year, month, safeDay) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.testTag("persian_picker_confirm")
            ) {
                Text("تأیید")
            }
        }
    )
}

@Composable
private fun PickerColumn(
    label: String,
    items: List<Int>,
    selected: Int,
    format: (Int) -> String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIndex = items.indexOf(selected).coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (selectedIndex - 1).coerceAtLeast(0))

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .border(0.8.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
        ) {
            items(items, key = { it }) { item ->
                val isSel = item == selected
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSel) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface.copy(alpha = 0f)
                        )
                        .clickable { onSelect(item) }
                        .padding(vertical = 10.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = format(item),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSel) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

fun jalaliIsoToGregorianLabel(birthJalali: String, usePersianDigits: Boolean): String? {
    val parts = birthJalali.trim().split("-")
    if (parts.size != 3) return null
    val y = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    val d = parts[2].toIntOrNull() ?: return null
    if (y !in 1300..1450 || m !in 1..12) return null
    val maxD = PersianCalendarEngine.persianDaysInMonth(y, m)
    if (d !in 1..maxD) return null
    val jdn = PersianCalendarEngine.persianToJdn(y, m, d)
    val g = PersianCalendarEngine.jdnToGregorian(jdn)
    return PersianCalendarEngine.formatGregorianFull(g, usePersianDigits)
}
