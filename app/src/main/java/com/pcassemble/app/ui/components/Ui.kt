package com.pcassemble.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.pcassemble.app.ui.theme.levelColor
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.util.levelLabel
import com.pcassemble.app.util.money

/** 分区标题：品牌色小竖条 + 标题 + 右侧可选跟随内容 */
@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = Sp.sm, bottom = Sp.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .height(16.dp)
                .width(3.dp)
                .background(MaterialTheme.palette.brand, RoundedCornerShape(2.dp)),
        )
        Spacer(Modifier.width(Sp.sm))
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.palette.text,
            modifier = Modifier.weight(1f),
        )
        trailing?.invoke()
    }
}

/** 卡片容器：统一圆角 + 细描边（科技浅色风格） */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val base = modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.palette.surface),
        border = BorderStroke(1.dp, MaterialTheme.palette.border),
        modifier = if (onClick != null) base.clickable(onClick = onClick) else base,
    ) {
        Column(content = content)
    }
}

/** 价格文本：强调色 + 加粗 */
@Composable
fun PriceText(
    price: Double,
    modifier: Modifier = Modifier,
    size: TextUnit = MaterialTheme.typography.titleMedium.fontSize,
) {
    Text(
        text = com.pcassemble.app.util.money(price),
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        fontSize = size,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.palette.price,
    )
}

/** 价位段标签：彩色圆点 + 文案 */
@Composable
fun LevelTag(level: String) {
    val color = levelColor(level)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, RoundedCornerShape(4.dp)))
        Spacer(Modifier.width(5.dp))
        Text(
            text = levelLabel(level),
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** 状态胶囊：圆角胶囊 + 浅色底 + 语义色文字 */
@Composable
fun StatusPill(text: String, color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(999.dp))
            .padding(horizontal = Sp.sm, vertical = 3.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

/** 通用标签（浅底彩色小字） */
@Composable
fun Tag(text: String, color: Color = MaterialTheme.palette.brand, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(color.copy(alpha = 0.10f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

/** 通用底部滑动入口（大按钮） */
@Composable
fun SlideButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Text(text)
    }
}

/** 主按钮 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(onClick = onClick, modifier = modifier.fillMaxWidth(), enabled = enabled) {
        Text(text)
    }
}

/** 次按钮（描边） */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(onClick = onClick, modifier = modifier.fillMaxWidth(), enabled = enabled) {
        Text(text)
    }
}

/** 空状态：图标 + 主文案 + 可选按钮 */
@Composable
fun EmptyState(
    title: String,
    description: String? = null,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Filled.Inbox,
            contentDescription = null,
            tint = MaterialTheme.palette.textFaint,
            modifier = Modifier.size(56.dp).alpha(0.4f),
        )
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.palette.text)
        description?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.textFaint)
        }
        if (actionText != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAction) { Text(actionText) }
        }
    }
}

/** 全屏加载态（居中转圈） */
@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = MaterialTheme.palette.brand)
    }
}

/** 骨架屏占位块 */
@Composable
fun Skeleton(modifier: Modifier = Modifier, height: Int = 16) {
    Box(
        modifier = modifier
            .height(height.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.palette.surfaceAlt),
    )
}

/** 统一顶栏（返回 + 标题 + 可选操作） */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.palette.surface,
            titleContentColor = MaterialTheme.palette.text,
            navigationIconContentColor = MaterialTheme.palette.text,
            actionIconContentColor = MaterialTheme.palette.text,
        ),
    )
}

/** 筛选标签（单选 chip） */
@Composable
fun Chip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) MaterialTheme.palette.brand else MaterialTheme.palette.surfaceAlt
    val fg = if (selected) MaterialTheme.palette.onBrand else MaterialTheme.palette.textMuted
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = fg, fontWeight = FontWeight.Medium)
    }
}

/** 首页功能入口大卡片：渐变底 + 图标 + 标题 + 副标题 */
@Composable
fun NavEntryCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color,
    background: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(
                brush = Brush.linearGradient(background),
                shape = RoundedCornerShape(16.dp),
            )
            .padding(16.dp),
    ) {
        // 右侧大图标淡化作为视觉装饰
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.18f),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(84.dp),
        )
        Column {
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.palette.onBrand, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.palette.onBrand.copy(alpha = 0.85f),
                maxLines = 1,
            )
        }
    }
}
