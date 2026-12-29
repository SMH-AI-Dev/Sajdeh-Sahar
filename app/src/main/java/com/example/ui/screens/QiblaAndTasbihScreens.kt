package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.db.TasbihItemEntity
import com.example.domain.PersianCalendarEngine
import com.example.domain.PrayerTimesEngine
import com.example.ui.SabaUiState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.SaffronBright
import com.example.ui.theme.TurquoiseBright
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun SubScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("subscreen_back_btn")
        ) {
            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "بازگشت")
        }
        Spacer(Modifier.width(4.dp))
        Column {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun QiblaScreen(
    state: SabaUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val city = state.selectedCity
    val qiblaBearing = remember(city.latitude, city.longitude) {
        PrayerTimesEngine.calculateQiblaBearing(city.latitude, city.longitude).toFloat()
    }

    var azimuth by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (sm == null || accel == null || magnet == null) {
            sensorAvailable = false
            onDispose { }
        } else {
            val grav = FloatArray(3)
            val geomag = FloatArray(3)
            val rot = FloatArray(9)
            val orient = FloatArray(3)
            var hasGrav = false
            var hasMag = false

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    event ?: return
                    if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                        System.arraycopy(event.values, 0, grav, 0, 3)
                        hasGrav = true
                    } else if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
                        System.arraycopy(event.values, 0, geomag, 0, 3)
                        hasMag = true
                    }
                    if (hasGrav && hasMag && SensorManager.getRotationMatrix(rot, null, grav, geomag)) {
                        SensorManager.getOrientation(rot, orient)
                        val deg = ((Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuth = azimuth + ((deg - azimuth + 540f) % 360f - 180f) * 0.2f
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            sm.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val diff = abs(((qiblaBearing - azimuth + 540f) % 360f) - 180f)
    val aligned = sensorAvailable && diff < 8f
    val dialColor = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val gold = MaterialTheme.colorScheme.secondary

    Column(modifier = modifier.fillMaxSize()) {
        SubScreenHeader(
            title = "قبله‌نمای دقیق",
            subtitle = "افق ${city.nameFa} • زاویه قبله: ${PersianCalendarEngine.formatDigits(qiblaBearing.roundToInt().toString(), state.prefs.usePersianDigits)}°",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(280.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(-azimuth)
                ) {
                    val r = size.minDimension / 2f
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(dialColor.copy(alpha = 0.14f), dialColor.copy(alpha = 0.03f))
                        ),
                        radius = r
                    )
                    drawCircle(
                        color = if (aligned) TurquoiseBright else dialColor.copy(alpha = 0.45f),
                        radius = r - 6.dp.toPx(),
                        style = Stroke(width = if (aligned) 4.dp.toPx() else 2.dp.toPx())
                    )
                    // Degree ticks
                    for (deg in 0 until 360 step 15) {
                        val rad = deg * PI / 180.0
                        val outer = r - 12.dp.toPx()
                        val inner = outer - if (deg % 90 == 0) 18.dp.toPx() else 8.dp.toPx()
                        drawLine(
                            color = if (deg == 0) Color(0xFFC83E4D) else onSurface.copy(alpha = 0.4f),
                            start = Offset(
                                center.x + (sin(rad) * inner).toFloat(),
                                center.y - (cos(rad) * inner).toFloat()
                            ),
                            end = Offset(
                                center.x + (sin(rad) * outer).toFloat(),
                                center.y - (cos(rad) * outer).toFloat()
                            ),
                            strokeWidth = if (deg % 90 == 0) 3.dp.toPx() else 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Qibla Pointer Arrow rotated relative to current azimuth
                Canvas(
                    modifier = Modifier
                        .size(220.dp)
                        .rotate(qiblaBearing - azimuth)
                ) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val path = Path().apply {
                        moveTo(cx, 12.dp.toPx())
                        lineTo(cx - 16.dp.toPx(), cy + 16.dp.toPx())
                        lineTo(cx, cy - 6.dp.toPx())
                        lineTo(cx + 16.dp.toPx(), cy + 16.dp.toPx())
                        close()
                    }
                    drawPath(path, color = if (aligned) TurquoiseBright else gold)
                    drawCircle(color = gold, radius = 9.dp.toPx(), center = Offset(cx, cy))
                    drawCircle(color = Color.White, radius = 4.dp.toPx(), center = Offset(cx, cy))
                }
            }

            Spacer(Modifier.height(24.dp))

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (aligned) TurquoiseBright.copy(alpha = 0.16f)
                else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = when {
                        !sensorAvailable -> "سنسور قطب‌نما در این دستگاه در دسترس نیست.\nزاویه قبله نسبت به شمال جغرافیایی ${PersianCalendarEngine.formatDigits(qiblaBearing.roundToInt().toString(), state.prefs.usePersianDigits)} درجه است."
                        aligned -> "گوشی دقیقاً در راستای قبله قرار دارد ✨"
                        else -> "گوشی را به‌صورت افقی نگه دارید و بچرخانید تا پیکان طلایی به سمت بالا قرار گیرد."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    color = if (aligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
fun TasbihScreen(
    state: SabaUiState,
    onIncrement: (TasbihItemEntity) -> Unit,
    onReset: (TasbihItemEntity) -> Unit,
    onAddTasbih: (String, String, Int) -> Unit,
    onDeleteTasbih: (TasbihItemEntity) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val haptics = LocalHapticFeedback.current
    var selectedId by remember(state.tasbihItems) {
        mutableLongStateOf(state.tasbihItems.firstOrNull()?.id ?: 0L)
    }
    var showAddDialog by remember { mutableStateOf(false) }

    val activeItem = state.tasbihItems.find { it.id == selectedId } ?: state.tasbihItems.firstOrNull()
    val prefs = state.prefs

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SubScreenHeader(
                title = "ذکرشمار و تسبیح",
                subtitle = "با بازخورد لرزشی و ذخیره خودکار",
                onBack = onBack
            )
        }

        if (activeItem != null) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.tasbihItems, key = { it.id }) { item ->
                    FilterChip(
                        selected = item.id == activeItem.id,
                        onClick = { selectedId = item.id },
                        label = { Text(item.arabicText.take(18)) }
                    )
                }
                item {
                    FilterChip(
                        selected = false,
                        onClick = { showAddDialog = true },
                        label = { Text("+ ذکر جدید") },
                        leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Main Dhikr Card
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = activeItem.arabicText,
                        fontFamily = AmiriFontFamily,
                        fontSize = 26.sp,
                        lineHeight = 38.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = activeItem.meaningFa,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            // Huge Tappable Counter Ring
            val progress by animateFloatAsState(
                targetValue = (activeItem.currentCount.toFloat() / activeItem.targetCount.coerceAtLeast(1)).coerceIn(0f, 1f),
                animationSpec = spring(),
                label = "tasbih_ring"
            )
            val primaryColor = MaterialTheme.colorScheme.primary
            val trackColor = MaterialTheme.colorScheme.surfaceVariant

            Box(
                modifier = Modifier
                    .size(230.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(CircleShape)
                    .background(primaryColor.copy(alpha = 0.08f))
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onIncrement(activeItem)
                    }
                    .testTag("tasbih_tap_button"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                    val stroke = 12.dp.toPx()
                    val pad = stroke / 2
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(primaryColor, SaffronBright, primaryColor)),
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = Offset(pad, pad),
                        size = arcSize,
                        style = Stroke(stroke, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = PersianCalendarEngine.formatDigits(activeItem.currentCount.toString(), prefs.usePersianDigits),
                        fontFamily = LalezarFontFamily,
                        fontSize = 62.sp,
                        color = primaryColor
                    )
                    Text(
                        text = "از ${PersianCalendarEngine.formatDigits(activeItem.targetCount.toString(), prefs.usePersianDigits)}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "دورهای کامل: ${PersianCalendarEngine.formatDigits(activeItem.totalCompleted.toString(), prefs.usePersianDigits)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Surface(
                    onClick = { onReset(activeItem) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "صفر کردن")
                        Spacer(Modifier.width(6.dp))
                        Text("صفر کردن")
                    }
                }
                if (state.tasbihItems.size > 1) {
                    Surface(
                        onClick = { onDeleteTasbih(activeItem) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.errorContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف ذکر", tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(6.dp))
                            Text("حذف", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var arabic by remember { mutableStateOf("") }
        var meaning by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("33") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("افزودن ذکر جدید") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = arabic,
                        onValueChange = { arabic = it },
                        label = { Text("متن ذکر") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = meaning,
                        onValueChange = { meaning = it },
                        label = { Text("ترجمه یا توضیح") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it.filter { ch -> ch.isDigit() } },
                        label = { Text("تعداد هدف") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddTasbih(arabic, meaning, target.toIntOrNull() ?: 33)
                        showAddDialog = false
                    },
                    enabled = arabic.isNotBlank()
                ) { Text("ذخیره") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("انصراف") }
            }
        )
    }
}
