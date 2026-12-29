package com.example.ui.about

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicMidnight
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.VazirmatnFontFamily
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class StarParticle(
    val xFrac: Float,
    val baseY: Float,
    val speed: Float,
    val radius: Float,
    val color: Color
)

@Composable
fun AboutDeveloperScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val infinite = rememberInfiniteTransition(label = "about_motion")

    val mandalaRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(42000, easing = LinearEasing)),
        label = "mandala_rot"
    )
    val particlePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(14000, easing = LinearEasing)),
        label = "particle_phase"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_pulse"
    )
    val messageFloat by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            tween(3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "msg_float"
    )
    val shimmerShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "border_shimmer"
    )

    val particles = remember {
        listOf(
            StarParticle(0.10f, 0.25f, 1.0f, 3.2f, CosmicGold),
            StarParticle(0.22f, 0.72f, 0.7f, 2.4f, CosmicTeal),
            StarParticle(0.36f, 0.44f, 1.3f, 2.0f, Color.White),
            StarParticle(0.51f, 0.85f, 0.9f, 3.6f, CosmicTeal),
            StarParticle(0.68f, 0.31f, 1.1f, 2.6f, CosmicGold),
            StarParticle(0.79f, 0.62f, 0.8f, 2.2f, Color(0xFFC4B5FD)),
            StarParticle(0.90f, 0.19f, 1.4f, 3.0f, CosmicGold),
            StarParticle(0.15f, 0.90f, 0.6f, 2.8f, Color.White),
            StarParticle(0.62f, 0.10f, 1.2f, 2.4f, CosmicTeal),
            StarParticle(0.84f, 0.88f, 1.0f, 2.5f, Color(0xFF60D5FF))
        )
    }

    val revealedCards = remember { mutableStateListOf<Boolean>().apply { repeat(DeveloperProfile.lines.size + 1) { add(false) } } }
    LaunchedEffect(Unit) {
        revealedCards[0] = true
        delay(120)
        for (i in 1 until revealedCards.size) {
            revealedCards[i] = true
            delay(95)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CosmicMidnight)
    ) {
        // Generated Cosmic Persian Aurora Backdrop
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_about_bg)
        } else null
        AsyncImage(
            model = R.drawable.img_about_bg,
            contentDescription = "پس‌زمینه کیهانی صفحه درباره سازنده",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            alpha = 0.72f,
            modifier = Modifier.fillMaxSize()
        )

        // Motion Graphics Layer: Rotating Shamseh Geometry + Floating Light Particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft aurora radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CosmicTeal.copy(alpha = 0.22f * shimmerShift + 0.08f), Color.Transparent),
                    center = Offset(w * (0.25f + 0.45f * shimmerShift), h * 0.20f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * (0.25f + 0.45f * shimmerShift), h * 0.20f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(CosmicGold.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(w * (0.75f - 0.35f * shimmerShift), h * 0.75f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * (0.75f - 0.35f * shimmerShift), h * 0.75f)
            )

            // Rotating Persian 8-point Shamseh Star Mandala
            rotate(degrees = mandalaRotation, pivot = Offset(w / 2f, h * 0.16f)) {
                val rOuter = 130.dp.toPx()
                val rInner = 64.dp.toPx()
                val path = Path()
                val points = 16
                for (i in 0 until points) {
                    val angle = (i * 360.0 / points) * PI / 180.0
                    val r = if (i % 2 == 0) rOuter else rInner
                    val x = w / 2f + (cos(angle) * r).toFloat()
                    val y = h * 0.16f + (sin(angle) * r).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, color = CosmicGold.copy(alpha = 0.14f), style = Stroke(width = 1.6.dp.toPx()))
                drawCircle(
                    color = CosmicTeal.copy(alpha = 0.12f),
                    radius = 148.dp.toPx(),
                    center = Offset(w / 2f, h * 0.16f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            // Drifting Luminous Particles
            particles.forEach { p ->
                val yFrac = (p.baseY - particlePhase * p.speed + 2f) % 1f
                val alpha = sin(yFrac * PI).toFloat().coerceIn(0.1f, 0.85f)
                drawCircle(
                    color = p.color.copy(alpha = alpha * 0.7f),
                    radius = p.radius.dp.toPx(),
                    center = Offset(w * p.xFrac, h * yFrac)
                )
            }
        }

        // Scrollable Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Animated Header Emblem
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(94.dp)
                            .graphicsLayer {
                                scaleX = pulse
                                scaleY = pulse
                            }
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(CosmicTeal.copy(alpha = 0.45f), CosmicGold.copy(alpha = 0.25f), Color.Transparent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(CosmicMidnight.copy(alpha = 0.85f))
                                .border(
                                    width = 2.dp,
                                    brush = Brush.sweepGradient(listOf(CosmicGold, CosmicTeal, Color(0xFFC4B5FD), CosmicGold)),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "درباره سازنده",
                                tint = CosmicGold,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "درباره سازنده",
                        fontFamily = LalezarFontFamily,
                        fontSize = 30.sp,
                        color = Color.White
                    )
                    Text(
                        text = "سجده سحر Sajdeh Sahar • نسخه ۱.۰",
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 13.sp,
                        color = CosmicTeal.copy(alpha = 0.92f)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "The Dawn of Devotion",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontSize = 14.sp,
                        color = CosmicGold.copy(alpha = 0.90f)
                    )
                }
            }

            // Gentle Motion-Graphic Inspiring Message Box
            item {
                AnimatedVisibility(
                    visible = revealedCards[0],
                    enter = fadeIn(tween(700)) + slideInVertically(
                        animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
                    ) { it / 3 }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { translationY = messageFloat }
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        Color(0xFF0C2B33).copy(alpha = 0.84f),
                                        Color(0xFF1A1F3D).copy(alpha = 0.86f)
                                    )
                                )
                            )
                            .border(
                                width = 1.4.dp,
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        CosmicGold.copy(alpha = 0.4f + 0.4f * shimmerShift),
                                        CosmicTeal.copy(alpha = 0.8f - 0.3f * shimmerShift),
                                        CosmicGold.copy(alpha = 0.4f + 0.4f * shimmerShift)
                                    )
                                ),
                                shape = RoundedCornerShape(24.dp)
                            )
                            .padding(18.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "« ${DeveloperProfile.INSPIRING_MESSAGE_FA} »",
                                fontFamily = AmiriFontFamily,
                                fontSize = 19.sp,
                                lineHeight = 32.sp,
                                textAlign = TextAlign.Center,
                                color = Color(0xFFFFF8E7),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = CircleShape,
                                color = CosmicGold.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = DeveloperProfile.INSPIRING_FOOTER_FA,
                                    fontFamily = VazirmatnFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CosmicGold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Individual Separate Styled Box for EACH Developer Detail Line
            itemsIndexed(DeveloperProfile.lines, key = { _, line -> line.id }) { idx, spec ->
                val isVisible = revealedCards.getOrElse(idx + 1) { true }
                AnimatedVisibility(
                    visible = isVisible,
                    enter = fadeIn(tween(420)) + slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) { 40 }
                ) {
                    val dir = if (spec.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
                    val isClickable = spec.actionType != ProfileActionType.NONE

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(spec.cardTint.copy(alpha = 0.86f))
                            .border(
                                width = 1.25.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        spec.borderColor.copy(alpha = 0.35f + 0.5f * shimmerShift),
                                        spec.borderColor.copy(alpha = 0.25f)
                                    )
                                ),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .then(
                                if (isClickable) {
                                    Modifier.clickable {
                                        runCatching {
                                            val intent = when (spec.actionType) {
                                                ProfileActionType.EMAIL -> Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${spec.actionValue}"))
                                                ProfileActionType.PHONE -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:${spec.actionValue}"))
                                                ProfileActionType.URL -> Intent(Intent.ACTION_VIEW, Uri.parse(spec.actionValue))
                                                ProfileActionType.NONE -> null
                                            }
                                            intent?.let { context.startActivity(it) }
                                        }
                                    }
                                } else Modifier
                            )
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("about_card_${spec.id}")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides dir) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = spec.text,
                                    fontFamily = spec.fontFamily,
                                    fontSize = spec.fontSize,
                                    lineHeight = (spec.fontSize.value + 9f).sp,
                                    color = spec.textColor,
                                    textAlign = TextAlign.Center,
                                    modifier = if (isClickable) Modifier.weight(1f) else Modifier.fillMaxWidth()
                                )
                                if (isClickable) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.OpenInNew,
                                        contentDescription = "باز کردن لینک",
                                        tint = spec.textColor.copy(alpha = 0.78f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Sajdeh Sahar — The Dawn of Devotion",
                    fontFamily = OutfitFontFamily,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.50f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
