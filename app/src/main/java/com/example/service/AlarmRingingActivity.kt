package com.example.service

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlarmOff
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.example.R
import com.example.domain.PersianCalendarEngine
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.SabaVaqtTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen alarm ringing UI supporting lock-screen display, gradual volume fade-in,
 * looping vibration, snooze, and dismiss for both Personal Alarms and Azan alerts.
 */
class AlarmRingingActivity : ComponentActivity() {
    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var fadeJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureLockScreenDisplay()
        enableEdgeToEdge()

        val alarmId = intent.getLongExtra(SabaNotificationHelper.EXTRA_ALARM_ID, -1L)
        val isAzan = intent.getBooleanExtra(EXTRA_IS_AZAN, false)
        val title = intent.getStringExtra(SabaNotificationHelper.EXTRA_ALARM_TITLE)
            ?: if (isAzan) "وقت اذان فرا رسید" else "زنگ شخصی سجده سحر"
        val subtitle = intent.getStringExtra(EXTRA_SUBTITLE)
            ?: if (isAzan) "سجده سحر • اوقات شرعی" else "برای توقف یا تعویق زنگ انتخاب کنید"
        val soundKey = intent.getStringExtra(SabaNotificationHelper.EXTRA_ALARM_SOUND_KEY) ?: "chime"
        val vibrate = intent.getBooleanExtra(SabaNotificationHelper.EXTRA_ALARM_VIBRATE, true)
        val snoozeMin = intent.getIntExtra(SabaNotificationHelper.EXTRA_ALARM_SNOOZE_MIN, 10).coerceIn(1, 60)
        val gradualVolume = intent.getBooleanExtra(SabaNotificationHelper.EXTRA_ALARM_GRADUAL_VOLUME, true)
        val isTestPreview = intent.getBooleanExtra(EXTRA_IS_TEST_PREVIEW, false)
        val usePersianDigits = intent.getBooleanExtra(EXTRA_USE_PERSIAN_DIGITS, true)

        startAlarmMedia(soundKey, gradualVolume, vibrate)

        setContent {
            SabaVaqtTheme(darkTheme = true) {
                AlarmRingingScreen(
                    title = title,
                    subtitle = subtitle,
                    isAzan = isAzan,
                    snoozeMinutes = snoozeMin,
                    usePersianDigits = usePersianDigits,
                    onSnooze = {
                        stopAlarmMedia()
                        if (!isTestPreview && !isAzan && alarmId > 0L) {
                            val snoozeIntent = Intent(this, SabaSystemReceiver::class.java).apply {
                                action = SabaNotificationHelper.ACTION_PERSONAL_ALARM_SNOOZE
                                putExtra(SabaNotificationHelper.EXTRA_ALARM_ID, alarmId)
                                putExtra(SabaNotificationHelper.EXTRA_ALARM_TITLE, title)
                                putExtra(SabaNotificationHelper.EXTRA_ALARM_SOUND_KEY, soundKey)
                                putExtra(SabaNotificationHelper.EXTRA_ALARM_VIBRATE, vibrate)
                                putExtra(SabaNotificationHelper.EXTRA_ALARM_SNOOZE_MIN, snoozeMin)
                            }
                            sendBroadcast(snoozeIntent)
                        }
                        finish()
                    },
                    onDismiss = {
                        stopAlarmMedia()
                        if (!isTestPreview && !isAzan && alarmId > 0L) {
                            SabaNotificationHelper.cancelPersonalAlarmNotification(this, alarmId)
                        }
                        finish()
                    }
                )
            }
        }
    }

    private fun configureLockScreenDisplay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val km = getSystemService(KeyguardManager::class.java)
            km?.requestDismissKeyguard(this, null)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun startAlarmMedia(soundKey: String, gradualVolume: Boolean, enableVibrate: Boolean) {
        if (enableVibrate) {
            vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Vibrator::class.java)
            }
            val pattern = longArrayOf(0, 600, 400, 600, 900)
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(pattern, 0)
                }
            }
        }

        val uri: Uri = PersonalAlarmScheduler.soundUriFor(this, soundKey) ?: return
        val fallbackUri = Uri.parse("android.resource://$packageName/${R.raw.sajdeh_soft_chime}")
        playUri(uri, gradualVolume) {
            playUri(fallbackUri, gradualVolume, null)
        }
    }

    private fun playUri(uri: Uri, gradualVolume: Boolean, onFallback: (() -> Unit)?) {
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(applicationContext, uri)
                isLooping = true
                prepare()
                if (gradualVolume) {
                    setVolume(0.15f, 0.15f)
                } else {
                    setVolume(1.0f, 1.0f)
                }
                start()
            }
            mediaPlayer = mp
            if (gradualVolume) {
                fadeJob?.cancel()
                fadeJob = lifecycleScope.launch {
                    val steps = 17
                    for (i in 1..steps) {
                        delay(1500L)
                        val vol = (0.15f + (0.85f * i / steps)).coerceAtMost(1.0f)
                        runCatching { mediaPlayer?.setVolume(vol, vol) }
                    }
                }
            }
        }.onFailure {
            runCatching { mediaPlayer?.release() }
            mediaPlayer = null
            onFallback?.invoke()
        }
    }

    private fun stopAlarmMedia() {
        fadeJob?.cancel()
        fadeJob = null
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
        mediaPlayer = null
        runCatching { vibrator?.cancel() }
        vibrator = null
    }

    override fun onDestroy() {
        stopAlarmMedia()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_IS_AZAN = "extra_is_azan"
        const val EXTRA_SUBTITLE = "extra_subtitle"
        const val EXTRA_IS_TEST_PREVIEW = "extra_is_test_preview"
        const val EXTRA_USE_PERSIAN_DIGITS = "extra_use_persian_digits"

        fun createIntent(
            context: Context,
            alarmId: Long = -1L,
            title: String,
            subtitle: String,
            soundKey: String,
            vibrate: Boolean,
            snoozeMinutes: Int = 10,
            gradualVolume: Boolean = true,
            isAzan: Boolean = false,
            isTestPreview: Boolean = false,
            usePersianDigits: Boolean = true
        ): Intent = Intent(context, AlarmRingingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(SabaNotificationHelper.EXTRA_ALARM_ID, alarmId)
            putExtra(SabaNotificationHelper.EXTRA_ALARM_TITLE, title)
            putExtra(EXTRA_SUBTITLE, subtitle)
            putExtra(SabaNotificationHelper.EXTRA_ALARM_SOUND_KEY, soundKey)
            putExtra(SabaNotificationHelper.EXTRA_ALARM_VIBRATE, vibrate)
            putExtra(SabaNotificationHelper.EXTRA_ALARM_SNOOZE_MIN, snoozeMinutes)
            putExtra(SabaNotificationHelper.EXTRA_ALARM_GRADUAL_VOLUME, gradualVolume)
            putExtra(EXTRA_IS_AZAN, isAzan)
            putExtra(EXTRA_IS_TEST_PREVIEW, isTestPreview)
            putExtra(EXTRA_USE_PERSIAN_DIGITS, usePersianDigits)
        }
    }
}

@Composable
private fun AlarmRingingScreen(
    title: String,
    subtitle: String,
    isAzan: Boolean,
    snoozeMinutes: Int,
    usePersianDigits: Boolean,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    var clockText by remember { mutableStateOf(formatCurrentTime(usePersianDigits)) }
    LaunchedEffect(Unit) {
        while (true) {
            clockText = formatCurrentTime(usePersianDigits)
            delay(1000L)
        }
    }

    val pulse = if (reducedMotion) 1f else {
        val transition = rememberInfiniteTransition(label = "alarm_shamseh_pulse")
        transition.animateFloat(
            initialValue = 0.88f,
            targetValue = 1.10f,
            animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
            label = "pulse_scale"
        ).value
    }

    val accent = if (isAzan) Color(0xFFD99A4E) else Color(0xFF39C4BA)
    val bgBrush = Brush.verticalGradient(
        listOf(Color(0xFF0A2422), Color(0xFF0D1E1D), Color(0xFF081413))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isAzan) "اذان‌گو • سجده سحر" else "زنگ شخصی • سجده سحر",
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = clockText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 58.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF6F1E6)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier.size(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val baseR = size.minDimension * 0.36f * pulse
                        drawCircle(accent.copy(alpha = 0.14f), baseR * 1.25f, c)
                        drawCircle(accent.copy(alpha = 0.30f), baseR, c, style = Stroke(width = 3f))
                        for (i in 0 until 8) {
                            val angle = i * Math.PI / 4.0
                            val p1 = Offset(c.x + cos(angle).toFloat() * baseR * 0.72f, c.y + sin(angle).toFloat() * baseR * 0.72f)
                            val p2 = Offset(c.x + cos(angle).toFloat() * baseR * 1.12f, c.y + sin(angle).toFloat() * baseR * 1.12f)
                            drawLine(accent.copy(alpha = 0.55f), p1, p2, strokeWidth = 2.5f)
                        }
                    }
                    Text(
                        text = if (isAzan) "اذان" else "زنگ",
                        style = MaterialTheme.typography.headlineSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFF6F1E6),
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFC6D4D0),
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isAzan) {
                    OutlinedButton(
                        onClick = onSnooze,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("ringing_snooze_btn")
                    ) {
                        Icon(Icons.Rounded.Snooze, contentDescription = null, tint = accent)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "چرت (${PersianCalendarEngine.formatDigits(snoozeMinutes.toString(), usePersianDigits)} دقیقه دیگر)",
                            color = Color(0xFFF6F1E6),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )
                    }
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF0A1D1B)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .testTag("ringing_dismiss_btn")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AlarmOff, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "توقف زنگ",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
    }
}

private fun formatCurrentTime(usePersianDigits: Boolean): String {
    val cal = Calendar.getInstance()
    val raw = "%02d:%02d".format(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    return PersianCalendarEngine.formatDigits(raw, usePersianDigits)
}
