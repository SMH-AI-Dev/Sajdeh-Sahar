package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.ClockLayoutStyle
import com.example.domain.ClockThemeSpec
import com.example.domain.PersianCalendarEngine
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SaffronBright
import com.example.ui.theme.TurquoiseBright
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class ClockRenderData(
    val hour24: Int,
    val minute: Int,
    val second: Int,
    val secondaryHour24: Int,
    val secondaryMinute: Int,
    val cityLabel: String,
    val secondaryZoneLabel: String,
    val jalaliShort: String,
    val jalaliDayNumber: String,
    val jalaliMonthName: String,
    val weekdayName: String,
    val weekdayIndex: Int, // 0=Sat .. 6=Fri
    val hijriShort: String,
    val nextPrayerLabel: String,
    val nextPrayerTime: String,
    val fajrTime: String,
    val dhuhrTime: String,
    val maghribTime: String,
    val daylightProgress: Float, // 0..1 sunrise..sunset
    val use24Hour: Boolean,
    val showSeconds: Boolean,
    val showDate: Boolean,
    val showHijri: Boolean,
    val showNextPrayer: Boolean,
    val usePersianDigits: Boolean
)

/**
 * Renders 20 genuinely distinct original clock compositions (geometry, dial, typography, hierarchy).
 */
@Composable
fun ClockThemeSurface(
    spec: ClockThemeSpec,
    data: ClockRenderData,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val displayHour = if (data.use24Hour) data.hour24 else {
        val h12 = data.hour24 % 12
        if (h12 == 0) 12 else h12
    }
    val amPm = if (data.hour24 < 12) "ق.ظ" else "ب.ظ"
    val hh = PersianCalendarEngine.formatDigits("%02d".format(displayHour), data.usePersianDigits)
    val mm = PersianCalendarEngine.formatDigits("%02d".format(data.minute), data.usePersianDigits)
    val ss = PersianCalendarEngine.formatDigits("%02d".format(data.second), data.usePersianDigits)
    val timeSize = if (compact) 20.sp else 44.sp
    val shape = RoundedCornerShape(if (compact) 14.dp else 22.dp)

    when (spec.style) {
        ClockLayoutStyle.MINIMAL_ANALOG -> AnalogClockFace(
            data = data,
            bg = Color(0xFFF8F6F1),
            dial = Color(0xFF143835),
            accent = Color(0xFF0E7C76),
            mode = 0,
            compact = compact,
            modifier = modifier.clip(shape).border(0.8.dp, Color(0xFFDAD5C8), shape)
        )
        ClockLayoutStyle.CLASSIC_ANALOG -> AnalogClockFace(
            data = data,
            bg = Color(0xFFFFFDF8),
            dial = Color(0xFF2B241D),
            accent = Color(0xFFB57B27),
            mode = 1,
            compact = compact,
            modifier = modifier.clip(shape).border(1.2.dp, Color(0xFFB57B27).copy(alpha = 0.5f), shape)
        )
        ClockLayoutStyle.PERSIAN_NUMERAL_ANALOG -> AnalogClockFace(
            data = data,
            bg = Color(0xFFF3EFE6),
            dial = Color(0xFF0E534F),
            accent = Color(0xFFD99A4E),
            mode = 2,
            compact = compact,
            modifier = modifier.clip(shape).border(1.dp, Color(0xFF0E534F).copy(alpha = 0.4f), shape)
        )
        ClockLayoutStyle.ELEGANT_GOLD -> AnalogClockFace(
            data = data,
            bg = Color(0xFF0D1D1B),
            dial = Color(0xFFF5D08A),
            accent = Color(0xFFD99A4E),
            mode = 3,
            compact = compact,
            modifier = modifier.clip(shape).border(1.dp, Color(0xFFD99A4E).copy(alpha = 0.55f), shape)
        )
        ClockLayoutStyle.PERSIAN_GEOMETRIC -> AnalogClockFace(
            data = data,
            bg = Color(0xFFECF3F2),
            dial = Color(0xFF183661),
            accent = Color(0xFF0E7C76),
            mode = 4,
            compact = compact,
            modifier = modifier.clip(shape).border(1.dp, Color(0xFF183661).copy(alpha = 0.35f), shape)
        )
        ClockLayoutStyle.DIGITAL_MODERN -> Box(
            modifier = modifier
                .clip(shape)
                .background(Color(0xFFF7FAF9))
                .border(0.9.dp, Color(0xFF0E7C76).copy(alpha = 0.3f), shape)
                .padding(if (compact) 10.dp else 20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                if (data.showDate) {
                    Text(
                        text = if (compact) data.jalaliShort else "${data.weekdayName} • ${data.jalaliShort}",
                        style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                        color = Color(0xFF0E7C76),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$hh:$mm",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = timeSize,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0A2422)
                    )
                    if (data.showSeconds) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = ss,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = if (compact) 11.sp else 20.sp,
                            color = Color(0xFFD99A4E),
                            modifier = Modifier.padding(bottom = if (compact) 2.dp else 6.dp)
                        )
                    }
                    if (!data.use24Hour) {
                        Spacer(Modifier.width(4.dp))
                        Text(amPm, fontSize = if (compact) 9.sp else 13.sp, color = Color(0xFF556B69))
                    }
                }
                val dayFraction = ((data.hour24 * 60 + data.minute) / 1440f).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (compact) 4.dp else 6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD8E6E4))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(dayFraction)
                            .height(if (compact) 4.dp else 6.dp)
                            .background(Color(0xFF0E7C76))
                    )
                }
            }
        }
        ClockLayoutStyle.DIGITAL_MINIMAL -> Box(
            modifier = modifier
                .clip(shape)
                .background(Color(0xFFFAF9F6))
                .border(0.6.dp, Color(0xFFE2DFD7), shape)
                .padding(if (compact) 10.dp else 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$hh:$mm",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontSize = if (compact) 24.sp else 54.sp,
                    color = Color(0xFF1A1E1D)
                )
                if (!compact && data.showDate) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = data.cityLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF6B7371)
                    )
                }
            }
        }
        ClockLayoutStyle.SPLIT_FLAP -> Box(
            modifier = modifier
                .clip(shape)
                .background(Color(0xFF181A1C))
                .padding(if (compact) 8.dp else 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    FlapCard(hh, compact)
                    Text(":", color = SaffronBright, fontSize = if (compact) 16.sp else 32.sp, fontWeight = FontWeight.Bold)
                    FlapCard(mm, compact)
                    if (data.showSeconds && !compact) {
                        FlapCard(ss, true)
                    }
                }
                if (!compact && data.showNextPrayer) {
                    Text(
                        text = "${data.nextPrayerLabel} • ${data.nextPrayerTime}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                }
            }
        }
        ClockLayoutStyle.TYPOGRAPHY_HERO -> Box(
            modifier = modifier
                .clip(shape)
                .background(Color(0xFFF6F1E7))
                .border(0.8.dp, Color(0xFFD5CCB8), shape)
                .padding(if (compact) 8.dp else 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(
                    text = hh,
                    fontFamily = LalezarFontFamily,
                    fontSize = if (compact) 24.sp else 64.sp,
                    lineHeight = if (compact) 24.sp else 62.sp,
                    color = Color(0xFF0E534F)
                )
                Text(
                    text = mm,
                    fontFamily = LalezarFontFamily,
                    fontSize = if (compact) 24.sp else 64.sp,
                    lineHeight = if (compact) 24.sp else 62.sp,
                    color = Color(0xFFB57B27)
                )
                if (!compact && data.showDate) {
                    Text(data.jalaliShort, style = MaterialTheme.typography.labelMedium, color = Color(0xFF425250))
                }
            }
        }
        ClockLayoutStyle.DEEP_EMERALD -> Box(
            modifier = modifier
                .clip(shape)
                .background(Brush.linearGradient(listOf(Color(0xFF093A37), Color(0xFF061E1C))))
                .border(0.9.dp, TurquoiseBright.copy(alpha = 0.35f), shape)
                .padding(if (compact) 10.dp else 22.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = data.cityLabel,
                    style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                    color = SaffronBright
                )
                Text(
                    text = if (data.showSeconds && !compact) "$hh:$mm:$ss" else "$hh:$mm",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = if (compact) 21.sp else 46.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                if (data.showHijri && !compact) {
                    Text(data.hijriShort, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.72f))
                }
            }
        }
        ClockLayoutStyle.NIGHT_SKY -> Box(
            modifier = modifier
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFF0B1430), Color(0xFF1A254B))))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stars = listOf(
                    0.15f to 0.22f, 0.28f to 0.14f, 0.74f to 0.18f, 0.86f to 0.30f,
                    0.20f to 0.75f, 0.80f to 0.70f, 0.50f to 0.12f, 0.62f to 0.82f
                )
                stars.forEachIndexed { idx, (fx, fy) ->
                    drawCircle(
                        color = Color.White.copy(alpha = if (idx % 2 == 0) 0.75f else 0.45f),
                        radius = if (compact) 1.5.dp.toPx() else 2.2.dp.toPx(),
                        center = Offset(size.width * fx, size.height * fy)
                    )
                }
                val moonCenter = Offset(size.width * 0.18f, size.height * 0.26f)
                val moonR = if (compact) 7.dp.toPx() else 16.dp.toPx()
                drawCircle(Color(0xFFF6E6B4), radius = moonR, center = moonCenter)
                drawCircle(Color(0xFF0E1838), radius = moonR * 0.82f, center = Offset(moonCenter.x + moonR * 0.4f, moonCenter.y - moonR * 0.18f))
            }
            Column(
                modifier = Modifier.fillMaxSize().padding(if (compact) 10.dp else 20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$hh:$mm",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontSize = if (compact) 22.sp else 48.sp,
                    color = Color(0xFFF6E6B4)
                )
                if (!compact && data.showDate) {
                    Text(data.jalaliShort, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.75f))
                }
            }
        }
        ClockLayoutStyle.MONOCHROME_INK -> Box(
            modifier = modifier
                .clip(shape)
                .background(Color.White)
                .border(1.8.dp, Color.Black, shape)
                .padding(if (compact) 10.dp else 22.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "$hh.$mm",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = if (compact) 22.sp else 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.Black
                )
                HorizontalDivider(thickness = 1.5.dp, color = Color.Black)
                Text(
                    text = if (compact) data.weekdayName else "${data.weekdayName}  |  ${data.jalaliShort}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1
                )
            }
        }
        ClockLayoutStyle.MODERN_DASHBOARD -> Box(
            modifier = modifier
                .clip(shape)
                .background(Color(0xFF102026))
                .border(0.8.dp, Color(0xFF284852), shape)
                .padding(if (compact) 9.dp else 18.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("$hh:$mm", fontFamily = JetBrainsMonoFontFamily, fontSize = if (compact) 18.sp else 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${((data.hour24 * 60 + data.minute) * 100 / 1440)}%", fontFamily = JetBrainsMonoFontFamily, fontSize = if (compact) 10.sp else 14.sp, color = TurquoiseBright)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MiniMetric(label = "اذان بعدی", value = data.nextPrayerTime, compact = compact, modifier = Modifier.weight(1f))
                    if (!compact && data.showHijri) {
                        MiniMetric(label = "قمری", value = data.hijriShort.take(12), compact = false, modifier = Modifier.weight(1f))
                    }
                }
            }
        }
        ClockLayoutStyle.AMBIENT_GRADIENT -> Box(
            modifier = modifier
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF134E5E), Color(0xFF2B5876), Color(0xFFC58A4A))
                    )
                )
                .padding(if (compact) 10.dp else 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$hh:$mm", fontFamily = JetBrainsMonoFontFamily, fontSize = if (compact) 23.sp else 50.sp, color = Color.White)
                if (!compact && data.showDate) {
                    Text("${data.weekdayName}، ${data.jalaliShort}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }
        ClockLayoutStyle.SOLAR_HORIZON -> Box(
            modifier = modifier
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFF152A3B), Color(0xFF3E4B52), Color(0xFFB37940))))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = data.daylightProgress.coerceIn(0f, 1f)
                val arcRect = Size(size.width * 0.78f, size.height * 0.9f)
                val left = size.width * 0.11f
                val top = size.height * 0.34f
                drawArc(
                    color = Color.White.copy(alpha = 0.35f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(left, top),
                    size = arcRect,
                    style = Stroke(width = if (compact) 1.5.dp.toPx() else 2.5.dp.toPx())
                )
                val angleRad = PI * (1.0 - p)
                val sx = left + arcRect.width / 2f + (arcRect.width / 2f) * cos(angleRad).toFloat()
                val sy = top + arcRect.height / 2f - (arcRect.height / 2f) * sin(angleRad).toFloat()
                drawCircle(Color(0xFFFFD875), radius = if (compact) 4.dp.toPx() else 8.dp.toPx(), center = Offset(sx, sy))
            }
            Column(
                modifier = Modifier.fillMaxSize().padding(if (compact) 10.dp else 18.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("$hh:$mm", fontFamily = JetBrainsMonoFontFamily, fontSize = if (compact) 19.sp else 40.sp, fontWeight = FontWeight.Bold, color = Color.White)
                if (!compact) {
                    Text("طلوع تا غروب • ${data.cityLabel}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                }
            }
        }
        ClockLayoutStyle.DUAL_TIMEZONE -> Box(
            modifier = modifier
                .clip(shape)
                .background(Color(0xFFF6F8F8))
                .border(0.9.dp, Color(0xFFCAD4D3), shape)
                .padding(if (compact) 8.dp else 18.dp),
            contentAlignment = Alignment.Center
        ) {
            val sh = PersianCalendarEngine.formatDigits("%02d".format(data.secondaryHour24), data.usePersianDigits)
            val sm = PersianCalendarEngine.formatDigits("%02d".format(data.secondaryMinute), data.usePersianDigits)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(data.cityLabel, style = MaterialTheme.typography.labelSmall, color = Color(0xFF0E7C76), maxLines = 1)
                    Text("$hh:$mm", fontFamily = JetBrainsMonoFontFamily, fontSize = if (compact) 15.sp else 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F2625))
                }
                Box(modifier = Modifier.width(1.dp).height(if (compact) 34.dp else 64.dp).background(Color(0xFFCFD9D8)))
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(data.secondaryZoneLabel, style = MaterialTheme.typography.labelSmall, color = Color(0xFF5D6A68), maxLines = 1)
                    Text("$sh:$sm", fontFamily = JetBrainsMonoFontFamily, fontSize = if (compact) 15.sp else 28.sp, fontWeight = FontWeight.Medium, color = Color(0xFF425250))
                }
            }
        }
        ClockLayoutStyle.DATE_FOCUSED -> Box(
            modifier = modifier
                .clip(shape)
                .background(Color(0xFFFFFBF4))
                .border(1.dp, Color(0xFFE3D3B3), shape)
                .padding(if (compact) 8.dp else 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = data.jalaliDayNumber,
                    fontFamily = LalezarFontFamily,
                    fontSize = if (compact) 30.sp else 64.sp,
                    lineHeight = if (compact) 30.sp else 62.sp,
                    color = Color(0xFF0E7C76)
                )
                Text(
                    text = "${data.jalaliMonthName} • $hh:$mm",
                    style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.titleMedium,
                    color = Color(0xFF2B2A27),
                    maxLines = 1
                )
            }
        }
        ClockLayoutStyle.PRAYER_INTEGRATED -> Box(
            modifier = modifier
                .clip(shape)
                .background(Color(0xFF0B2E2C))
                .border(0.9.dp, SaffronBright.copy(alpha = 0.4f), shape)
                .padding(if (compact) 9.dp else 18.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("$hh:$mm", fontFamily = JetBrainsMonoFontFamily, fontSize = if (compact) 19.sp else 38.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(data.nextPrayerLabel, style = MaterialTheme.typography.labelSmall, color = SaffronBright)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("صبح ${data.fajrTime}", fontSize = if (compact) 8.sp else 12.sp, color = Color.White.copy(alpha = 0.8f))
                    Text("ظهر ${data.dhuhrTime}", fontSize = if (compact) 8.sp else 12.sp, color = Color.White.copy(alpha = 0.8f))
                    Text("مغرب ${data.maghribTime}", fontSize = if (compact) 8.sp else 12.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }
        }
        ClockLayoutStyle.CALENDAR_INTEGRATED -> Box(
            modifier = modifier
                .clip(shape)
                .background(Color(0xFFF9F7F2))
                .border(0.9.dp, Color(0xFFDAD5C8), shape)
                .padding(if (compact) 9.dp else 18.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$hh:$mm", fontFamily = JetBrainsMonoFontFamily, fontSize = if (compact) 20.sp else 40.sp, fontWeight = FontWeight.Bold, color = Color(0xFF102A28))
                val letters = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    letters.forEachIndexed { idx, letter ->
                        val active = idx == data.weekdayIndex
                        Box(
                            modifier = Modifier
                                .size(if (compact) 16.dp else 28.dp)
                                .clip(CircleShape)
                                .background(if (active) Color(0xFF0E7C76) else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letter,
                                fontSize = if (compact) 9.sp else 12.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                color = if (active) Color.White else Color(0xFF5D6A68)
                            )
                        }
                    }
                }
            }
        }
        ClockLayoutStyle.ALWAYS_VISIBLE_OLED -> Box(
            modifier = modifier
                .clip(shape)
                .background(Color.Black)
                .border(0.5.dp, Color(0xFF262626), shape)
                .padding(if (compact) 10.dp else 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$hh:$mm",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = if (compact) 22.sp else 52.sp,
                    color = Color(0xFFBDBDBD)
                )
                if (!compact && data.showDate) {
                    Text(data.jalaliShort, style = MaterialTheme.typography.labelMedium, color = Color(0xFF707070))
                }
            }
        }
    }
}

@Composable
private fun FlapCard(digits: String, compact: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(if (compact) 6.dp else 10.dp))
            .background(Color(0xFF262A2E))
            .padding(horizontal = if (compact) 7.dp else 14.dp, vertical = if (compact) 5.dp else 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = digits,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = if (compact) 18.sp else 40.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF3F3EF)
        )
        HorizontalDivider(
            thickness = if (compact) 0.8.dp else 1.4.dp,
            color = Color(0xFF111214),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun MiniMetric(label: String, value: String, compact: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 8.dp, vertical = if (compact) 4.dp else 8.dp)
    ) {
        Text(label, fontSize = if (compact) 8.sp else 11.sp, color = Color.White.copy(alpha = 0.65f))
        Text(value, fontFamily = JetBrainsMonoFontFamily, fontSize = if (compact) 10.sp else 14.sp, color = SaffronBright, maxLines = 1)
    }
}

@Composable
private fun AnalogClockFace(
    data: ClockRenderData,
    bg: Color,
    dial: Color,
    accent: Color,
    mode: Int,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(bg)
            .padding(if (compact) 6.dp else 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f * 0.90f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outer frame / Shamsa octagon for mode 4
            if (mode == 4) {
                val path = Path()
                for (i in 0 until 8) {
                    val a = i * (PI / 4.0)
                    val pt = Offset(center.x + radius * 1.02f * cos(a).toFloat(), center.y + radius * 1.02f * sin(a).toFloat())
                    if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
                }
                path.close()
                drawPath(path, color = accent.copy(alpha = 0.35f), style = Stroke(width = 2.dp.toPx()))
            }

            drawCircle(
                color = dial.copy(alpha = 0.25f),
                radius = radius,
                center = center,
                style = Stroke(width = if (mode == 1) 2.2.dp.toPx() else 1.2.dp.toPx())
            )
            if (mode == 1 || mode == 3) {
                drawCircle(
                    color = accent.copy(alpha = 0.45f),
                    radius = radius * 0.88f,
                    center = center,
                    style = Stroke(width = 0.9.dp.toPx())
                )
            }

            // Hour ticks
            val tickCount = if (mode == 2 || mode == 3) 12 else 12
            for (i in 0 until tickCount) {
                val angle = (i * 30.0 - 90.0) * PI / 180.0
                val major = i % 3 == 0
                val outerR = radius * 0.92f
                val innerR = radius * (if (major) 0.74f else 0.82f)
                val sx = center.x + innerR * cos(angle).toFloat()
                val sy = center.y + innerR * sin(angle).toFloat()
                val ex = center.x + outerR * cos(angle).toFloat()
                val ey = center.y + outerR * sin(angle).toFloat()
                if (mode == 3 && major) {
                    drawCircle(accent, radius = if (compact) 2.dp.toPx() else 4.dp.toPx(), center = Offset(sx, sy))
                } else {
                    drawLine(
                        color = if (major) accent else dial.copy(alpha = 0.55f),
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = (if (major) 2.2f else 1.1f) * (if (compact) 0.7f else 1f).dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            val hourAngle = ((data.hour24 % 12) * 30.0 + data.minute * 0.5 - 90.0) * PI / 180.0
            val minAngle = (data.minute * 6.0 + data.second * 0.1 - 90.0) * PI / 180.0
            val secAngle = (data.second * 6.0 - 90.0) * PI / 180.0

            // Hour hand
            drawLine(
                color = dial,
                start = center,
                end = Offset(center.x + radius * 0.50f * cos(hourAngle).toFloat(), center.y + radius * 0.50f * sin(hourAngle).toFloat()),
                strokeWidth = (if (compact) 2.6f else 4.5f).dp.toPx(),
                cap = StrokeCap.Round
            )
            // Minute hand
            drawLine(
                color = dial,
                start = center,
                end = Offset(center.x + radius * 0.70f * cos(minAngle).toFloat(), center.y + radius * 0.70f * sin(minAngle).toFloat()),
                strokeWidth = (if (compact) 1.8f else 3.0f).dp.toPx(),
                cap = StrokeCap.Round
            )
            // Optional second hand
            if (data.showSeconds) {
                drawLine(
                    color = accent,
                    start = center,
                    end = Offset(center.x + radius * 0.78f * cos(secAngle).toFloat(), center.y + radius * 0.78f * sin(secAngle).toFloat()),
                    strokeWidth = (if (compact) 1.0f else 1.6f).dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            drawCircle(accent, radius = (if (compact) 2.5f else 5f).dp.toPx(), center = center)
        }
        if (mode == 2 && !compact) {
            Text(
                text = "۱۲",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = dial,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp)
            )
            Text(
                text = "۶",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = dial,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp)
            )
        }
    }
}
