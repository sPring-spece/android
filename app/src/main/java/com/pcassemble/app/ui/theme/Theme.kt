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
    primary = GH.accent,                // 装机蓝主色，克制小面积
    onPrimary = Color.White,
    primaryContainer = GH.accentSoft,
    onPrimaryContainer = Color(0xFF123066),
    secondary = BrandTeal,
    secondaryContainer = Color(0xFFC9E8E3),
    tertiary = BrandOrange,
    tertiaryContainer = Color(0xFFFFE0B2),
    background = GH.bgCanvas,           // 页面画布：微冷浅灰
    onBackground = Color(0xFF1F2328),
    surface = GH.bgElevated,            // 浮层/顶栏表面
    onSurface = Color(0xFF1F2328),
    surfaceVariant = Color(0xFFEDF1F6),
    onSurfaceVariant = GH.muted,        // 次要文字（正文灰）
    outlineVariant = GH.divider,        // 细分隔线
    error = GH.price,                   // 价格/致命用同一个理性红
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF6AA4FF),
    onPrimary = Color(0xFF132A4D),
    primaryContainer = Color(0xFF1B3A5F),
    onPrimaryContainer = Color(0xFFD7E4FF),
    secondary = Color(0xFF80CBC4),
    secondaryContainer = Color(0xFF0E3B37),
    tertiary = Color(0xFFFFAB91),
    tertiaryContainer = Color(0xFF5C2E00),
    background = GHDark.surface,        // GitHub 深背景
    onBackground = GHDark.text,
    surface = GHDark.card,
    onSurface = GHDark.text,
    surfaceVariant = Color(0xFF1E2833),
    onSurfaceVariant = GHDark.muted,
    outlineVariant = GHDark.border,
    error = Color(0xFFFF7B72),
    onError = Color(0xFF1F2328),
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
