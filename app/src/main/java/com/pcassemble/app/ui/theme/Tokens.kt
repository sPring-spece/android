package com.pcassemble.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 语义化设计令牌（Design Tokens）—— 科技浅色 / 深色 两套取值。
 *
 * <p>所有页面只引用语义名（canvas / surface / text / brand …），不写死 Color(0x…)：
 * 这样深色模式只需切换令牌，不需要逐页改颜色。
 */
@Immutable
data class AppPalette(
    /** 页面画布（浅灰） */
    val canvas: Color,
    /** 卡片 / 顶栏 / 底栏主表面 */
    val surface: Color,
    /** 次级表面（输入框、chip、占位块） */
    val surfaceAlt: Color,
    /** 细分隔线 / 描边 */
    val border: Color,
    /** 主文字 */
    val text: Color,
    /** 次要文字 */
    val textMuted: Color,
    /** 弱提示文字 */
    val textFaint: Color,
    /** 品牌主色（装机蓝） */
    val brand: Color,
    /** 品牌弱底色（选中标签 / 浅底强调） */
    val brandSoft: Color,
    /** 品牌渐变起点 / 终点（入口卡片） */
    val brandGradientStart: Color,
    val brandGradientEnd: Color,
    /** 价格 / 致命错误（同一理性红） */
    val price: Color,
    /** 成功（有货 / 已完成 / 兼容） */
    val success: Color,
    /** 警告（待验收 / 电源不足提示） */
    val warning: Color,
    /** 危险 / 错误 */
    val danger: Color,
    /** 品牌色上的文字（白字） */
    val onBrand: Color,
    /** 深色遮罩（图片底部渐变信息层） */
    val imageScrim: Color,
    /** 叠在图片遮罩上的文字色（深浅主题均为白） */
    val onImage: Color,
)

/** 科技浅色：浅灰画布 + 白卡片 + 细描边 + 品牌蓝 */
val LightPalette = AppPalette(
    canvas = Color(0xFFF5F7FA),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFEEF2F7),
    border = Color(0xFFE3E8F0),
    text = Color(0xFF111827),
    textMuted = Color(0xFF5B6472),
    textFaint = Color(0xFF8C95A3),
    brand = Color(0xFF2563EB),
    brandSoft = Color(0xFFEAF1FE),
    brandGradientStart = Color(0xFF2563EB),
    brandGradientEnd = Color(0xFF1E40AF),
    price = Color(0xFFC93B3B),
    success = Color(0xFF1A7F37),
    warning = Color(0xFFB45309),
    danger = Color(0xFFC62828),
    onBrand = Color(0xFFFFFFFF),
    imageScrim = Color(0xCC000000),
    onImage = Color(0xFFFFFFFF),
)

/** 深色：深灰画布 + 略浅卡片 + 降饱和品牌色 */
val DarkPalette = AppPalette(
    canvas = Color(0xFF0D1117),
    surface = Color(0xFF161B22),
    surfaceAlt = Color(0xFF1F2630),
    border = Color(0xFF30363D),
    text = Color(0xFFE6EDF3),
    textMuted = Color(0xFF9BA7B4),
    textFaint = Color(0xFF6E7A89),
    brand = Color(0xFF6AA4FF),
    brandSoft = Color(0xFF1B3A5F),
    brandGradientStart = Color(0xFF1E3A8A),
    brandGradientEnd = Color(0xFF172554),
    price = Color(0xFFFF7B72),
    success = Color(0xFF3FB950),
    warning = Color(0xFFD29922),
    danger = Color(0xFFF85149),
    onBrand = Color(0xFF0D1117),
    imageScrim = Color(0xCC000000),
    onImage = Color(0xFFFFFFFF),
)

/** 当前主题的调色板（由 Theme 提供，页面通过 MaterialTheme.palette 读取）。 */
val LocalAppPalette = staticCompositionLocalOf { LightPalette }

/** 语法糖：`MaterialTheme.palette.brand` */
val MaterialTheme.palette: AppPalette
    @Composable
    @ReadOnlyComposable
    get() = LocalAppPalette.current

/** 间距刻度（8dp 网格） */
object Sp {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
}

/** 圆角刻度 */
object Rad {
    val xs = 6.dp
    val sm = 10.dp
    val md = 14.dp
    val lg = 18.dp
    val xl = 24.dp
}

/** 配件类型配色（用于选配器类目标记，深浅模式通用，饱和度适中） */
fun partTypeColor(type: String): Color = when (type) {
    "cpu" -> Color(0xFF2563EB)
    "motherboard" -> Color(0xFF0891B2)
    "gpu" -> Color(0xFF7C3AED)
    "memory" -> Color(0xFF16A34A)
    "storage" -> Color(0xFFEA580C)
    "psu" -> Color(0xFF92400E)
    "case" -> Color(0xFF475569)
    "cooler" -> Color(0xFF0F766E)
    else -> Color(0xFF64748B)
}

/** 价位段 → 展示色（深浅模式通用） */
fun levelColor(level: String): Color = when (level) {
    "entry" -> Color(0xFF64748B)
    "mainstream" -> Color(0xFF0D9488)
    "high" -> Color(0xFF2563EB)
    "flagship" -> Color(0xFFEA580C)
    else -> Color(0xFF64748B)
}

/** 工单状态 → (文案, 颜色) */
fun workOrderStatusColor(status: String, palette: AppPalette): Pair<String, Color> = when (status) {
    "assigned" -> "已指派" to palette.textMuted
    "in_progress" -> "装机中" to palette.brand
    "pending_accept" -> "待验收" to palette.warning
    "completed" -> "已完成" to palette.success
    "cancelled" -> "已取消" to palette.textMuted
    else -> status to palette.textMuted
}

/** 订单状态 → (文案, 颜色) */
fun orderStatusColor(status: String, palette: AppPalette): Pair<String, Color> = when (status) {
    "pending" -> "待支付" to palette.warning
    "paid" -> "装机中" to palette.brand
    "shipped" -> "已发货" to palette.brand
    "completed" -> "已完成" to palette.success
    "cancelled" -> "已取消" to palette.textMuted
    else -> status to palette.textMuted
}
