package com.pcassemble.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 设计令牌（Design Tokens）：GitHub 风格中性视觉语言。
 * App 各处统一引用这些 Token 取值，避免散落的魔法色值/圆角/间距。
 */
object GH {
    // 背景与分割 —— 低噪、细分割，对齐 GitHub UI
    val bgCanvas = Color(0xFFF2F4F7)      // 页面总背景（微冷的浅灰）
    val bgElevated = Color(0xFFFFFFFF)     // 浮起卡片/顶栏主表面
    val divider = Color(0xFFE3E7EC)        // 细分隔线
    val muted = Color(0xFF57606A)          // 次要文字（正文灰）
    val faint = Color(0xFF8C959F)          // 弱提示文字

    // 主品牌（保留装机蓝），小面积强调、避免大色块
    val accent = Color(0xFF2563EB)
    val accentSoft = Color(0xFFEAF1FE)     // 强调色弱底，用于选中 tag

    // 语义色（仅在状态/金额用，克制）
    val price = Color(0xFFC93B3B)
    val danger = Color(0xFFC93B3B)
    val ok = Color(0xFF1A7F37)

    // 圆角/间距刻度（不再散落魔法数）
    val rCard = 8.dp
    val rField = 8.dp
    val rChip = 6.dp
    val sp0 = 4.dp
    val sp1 = 8.dp
    val sp2 = 12.dp
    val sp3 = 16.dp
    val sp4 = 24.dp
}

// 深色模式常用中性（随系统切换时少量覆盖）
object GHDark {
    val surface = Color(0xFF0D1117)
    val card = Color(0xFF161B22)
    val border = Color(0xFF30363D)
    val text = Color(0xFFC9D1D9)
    val muted = Color(0xFF8B949E)
}
