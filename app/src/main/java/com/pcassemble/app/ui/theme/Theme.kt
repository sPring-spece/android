package com.pcassemble.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// 品牌色：科技蓝（契合"装机/硬件"主题）
val BrandBlue = Color(0xFF1565C0)
val BrandBlueAccent = Color(0xFF00B0FF)
val BrandTeal = Color(0xFF00897B)
val BrandOrange = Color(0xFFEF6C00)
val PriceRed = Color(0xFFE53935)

private val LightColors = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4FF),
    onPrimaryContainer = Color(0xFF0A2B54),
    secondary = BrandTeal,
    secondaryContainer = Color(0xFFC9E8E3),
    tertiary = BrandOrange,
    tertiaryContainer = Color(0xFFFFE0B2),
    background = Color(0xFFF7F9FC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFEDF1F6),
    error = PriceRed,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF90CAF9),
    onPrimary = Color(0xFF0A2B54),
    primaryContainer = Color(0xFF163D6B),
    onPrimaryContainer = Color(0xFFD6E4FF),
    secondary = Color(0xFF80CBC4),
    secondaryContainer = Color(0xFF0E3B37),
    tertiary = Color(0xFFFFAB91),
    tertiaryContainer = Color(0xFF5C2E00),
    background = Color(0xFF0F1419),
    surface = Color(0xFF151B22),
    surfaceVariant = Color(0xFF1E2833),
    error = Color(0xFFEF9A9A),
)

// 统一圆角：小/中/大
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

// 统一排版
private val AppTypography = Typography().run {
    copy(
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.Bold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontWeight = FontWeight.SemiBold),
        labelMedium = labelMedium.copy(fontWeight = FontWeight.Medium),
    )
}

@Composable
fun PcAssembleTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = AppShapes,
        typography = AppTypography,
        content = content,
    )
}
