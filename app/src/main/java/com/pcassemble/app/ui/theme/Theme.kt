package com.pcassemble.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** 浅色配色：全部从 [LightPalette] 派生，避免两套值漂移 */
private val LightColors = lightColorScheme(
    primary = LightPalette.brand,
    onPrimary = LightPalette.onBrand,
    primaryContainer = LightPalette.brandSoft,
    onPrimaryContainer = LightPalette.text,
    secondary = LightPalette.brand,
    onSecondary = LightPalette.onBrand,
    secondaryContainer = LightPalette.brandSoft,
    onSecondaryContainer = LightPalette.text,
    tertiary = LightPalette.warning,
    tertiaryContainer = LightPalette.brandSoft,
    onTertiaryContainer = LightPalette.warning,
    background = LightPalette.canvas,
    onBackground = LightPalette.text,
    surface = LightPalette.surface,
    onSurface = LightPalette.text,
    surfaceVariant = LightPalette.surfaceAlt,
    onSurfaceVariant = LightPalette.textMuted,
    outline = LightPalette.textFaint,
    outlineVariant = LightPalette.border,
    error = LightPalette.price,
    onError = LightPalette.onBrand,
)

/** 深色配色：全部从 [DarkPalette] 派生 */
private val DarkColors = darkColorScheme(
    primary = DarkPalette.brand,
    onPrimary = DarkPalette.onBrand,
    primaryContainer = DarkPalette.brandSoft,
    onPrimaryContainer = DarkPalette.text,
    secondary = DarkPalette.brand,
    onSecondary = DarkPalette.onBrand,
    secondaryContainer = DarkPalette.brandSoft,
    onSecondaryContainer = DarkPalette.text,
    tertiary = DarkPalette.warning,
    tertiaryContainer = DarkPalette.brandSoft,
    onTertiaryContainer = DarkPalette.warning,
    background = DarkPalette.canvas,
    onBackground = DarkPalette.text,
    surface = DarkPalette.surface,
    onSurface = DarkPalette.text,
    surfaceVariant = DarkPalette.surfaceAlt,
    onSurfaceVariant = DarkPalette.textMuted,
    outline = DarkPalette.textFaint,
    outlineVariant = DarkPalette.border,
    error = DarkPalette.price,
    onError = DarkPalette.onBrand,
)

/** 统一圆角：小 / 中 / 大 */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

/** 统一排版：标题加粗，正文字重适中 */
private val AppTypography = Typography().run {
    copy(
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.Bold),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontWeight = FontWeight.SemiBold),
        labelLarge = labelLarge.copy(fontWeight = FontWeight.SemiBold),
        labelMedium = labelMedium.copy(fontWeight = FontWeight.Medium),
    )
}

@Composable
fun PcAssembleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            shapes = AppShapes,
            typography = AppTypography,
            content = content,
        )
    }
}
