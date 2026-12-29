package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicMidnight
import com.example.ui.theme.CosmicTeal
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LalezarFontFamily
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.SaffronBright
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Short serene animated opening splash for Sajdeh Sahar — The Dawn of Devotion.
 * Automatically dismisses after ~2.0 seconds (or quickly under reduced motion) or on tap.
 */
@Composable
fun SajdehSplashOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    val reducedMotion = LocalReducedMotion.current
    val alphaAnim = remember { Animatable(if (reducedMotion) 1f else 0f) }
    val scaleAnim = remember { Animatable(if (reducedMotion) 1f else 0.88f) }
    val infinite = rememberInfiniteTransition(label = "splash_inf")
    val spin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = if (reducedMotion) 0f else 360f,
        animationSpec = infiniteRepeatable(tween(24000, easing = LinearEasing)),
        label = "splash_spin"
    )

    LaunchedEffect(visible, reducedMotion) {
        if (visible) {
            if (reducedMotion) {
                alphaAnim.snapTo(1f)
                scaleAnim.snapTo(1f)
                delay(700)
                onDismiss()
            } else {
                alphaAnim.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
                scaleAnim.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
                delay(950)
                onDismiss()
            }
        }
    }

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(tween(if (reducedMotion) 120 else 420))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(CosmicMidnight, EmeraldDeep, Color(0xFF1A281E))
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            // Dawn Halo + Rotating Shamseh Star
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height * 0.44f)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            SaffronBright.copy(alpha = 0.24f * alphaAnim.value),
                            CosmicTeal.copy(alpha = 0.16f * alphaAnim.value),
                            Color.Transparent
                        ),
                        center = center,
                        radius = size.minDimension * 0.65f
                    ),
                    radius = size.minDimension * 0.65f,
                    center = center
                )
                rotate(degrees = spin, pivot = center) {
                    val outer = 104.dp.toPx() * scaleAnim.value
                    val inner = 52.dp.toPx() * scaleAnim.value
                    val path = Path()
                    for (i in 0 until 16) {
                        val a = (i * 360.0 / 16) * PI / 180.0
                        val r = if (i % 2 == 0) outer else inner
                        val x = center.x + (cos(a) * r).toFloat()
                        val y = center.y + (sin(a) * r).toFloat()
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(
                        path = path,
                        color = CosmicGold.copy(alpha = 0.55f * alphaAnim.value),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = CosmicTeal.copy(alpha = 0.35f * alphaAnim.value),
                        radius = outer + 18.dp.toPx(),
                        center = center,
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .graphicsLayer {
                        alpha = alphaAnim.value
                        scaleX = scaleAnim.value
                        scaleY = scaleAnim.value
                    }
            ) {
                Spacer(Modifier.size(86.dp))
                Text(
                    text = "سجده سحر",
                    fontFamily = LalezarFontFamily,
                    fontSize = 46.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Sajdeh Sahar",
                    fontFamily = OutfitFontFamily,
                    fontSize = 16.sp,
                    color = CosmicTeal,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "The Dawn of Devotion",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontSize = 19.sp,
                    color = CosmicGold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
