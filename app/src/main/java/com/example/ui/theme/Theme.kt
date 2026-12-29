package com.example.ui.theme

import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Reflects Android's system reduced-motion setting (`ANIMATOR_DURATION_SCALE == 0f`).
 */
val LocalReducedMotion = staticCompositionLocalOf { false }

private val SabaDarkColorScheme = darkColorScheme(
    primary = TurquoiseBright,
    onPrimary = Color(0xFF042422),
    primaryContainer = TurquoiseContainerDark,
    onPrimaryContainer = TurquoiseSoft,
    secondary = SaffronBright,
    onSecondary = Color(0xFF281D04),
    secondaryContainer = SaffronContainerDark,
    onSecondaryContainer = SaffronSoft,
    tertiary = Color(0xFF9DB8E6),
    onTertiary = Color(0xFF0E203D),
    tertiaryContainer = Color(0xFF1A2F52),
    onTertiaryContainer = LapisSoft,
    error = Color(0xFFE8828B),
    onError = Color(0xFF420A10),
    errorContainer = Color(0xFF4A1B20),
    onErrorContainer = RoseSoft,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

private val SabaLightColorScheme = lightColorScheme(
    primary = TurquoisePrimary,
    onPrimary = Color(0xFFFFFDF9),
    primaryContainer = TurquoiseSoft,
    onPrimaryContainer = EmeraldDeep,
    secondary = SaffronGold,
    onSecondary = Color(0xFFFFFDF9),
    secondaryContainer = SaffronSoft,
    onSecondaryContainer = Color(0xFF4B370E),
    tertiary = LapisAccent,
    onTertiary = Color.White,
    tertiaryContainer = LapisSoft,
    onTertiaryContainer = Color(0xFF112340),
    error = RoseHoliday,
    onError = Color.White,
    errorContainer = RoseSoft,
    onErrorContainer = Color(0xFF561017),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

// Restrained editorial architectural shapes (avoiding overly bubbly generic AI cards)
val SabaShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun SabaVaqtTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    bodyFontId: String = PersianFontCatalog.DEFAULT_BODY_FONT_ID,
    titleFontId: String = PersianFontCatalog.DEFAULT_TITLE_FONT_ID,
    userFontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SabaDarkColorScheme else SabaLightColorScheme
    val context = LocalContext.current
    val reducedMotion = remember(context) {
        runCatching {
            val scale = Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
            scale == 0f
        }.getOrDefault(false)
    }
    val typography = remember(bodyFontId, titleFontId, userFontScale) {
        buildSabaTypography(
            bodyFontId = bodyFontId,
            titleFontId = titleFontId,
            userScale = userFontScale
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalReducedMotion provides reducedMotion
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = SabaShapes,
            content = content
        )
    }
}
