package com.pcassemble.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pcassemble.app.ui.theme.BrandBlue
import com.pcassemble.app.ui.theme.PriceRed
import com.pcassemble.app.util.levelColor
import com.pcassemble.app.util.money

/** 分区标题：小竖条强调 + 标题 + 右侧可选跟随内容 */
@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .height(18.dp)
                .width(4.dp)
                .background(BrandBlue, RoundedCornerShape(2.dp)),
        )
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}

/** 价格文本：强调色 + 加粗，价格向下取整到元（避免 .00 视觉噪音） */
@Composable
fun PriceText(price: Double, modifier: Modifier = Modifier, size: androidx.compose.ui.unit.TextUnit = MaterialTheme.typography.titleMedium.fontSize) {
    Text(
        text = money(price),
        modifier = modifier,
        style = MaterialTheme.typography.titleMedium,
        fontSize = size,
        fontWeight = FontWeight.Bold,
        color = PriceRed,
    )
}

/** 兼容级别标签：桌面彩色小圆点 + 文字 */
@Composable
fun LevelTag(level: String) {
    val color = levelColor(level)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, RoundedCornerShape(4.dp)))
        Spacer(Modifier.width(5.dp))
        Text(
            text = if (level == "entry") "入门" else if (level == "mainstream") "主流"
            else if (level == "high") "高端" else if (level == "flagship") "发烧" else level,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Medium,
        )
    }
}

/** 通用底部滑动入口（大按钮）*/
@Composable
fun SlideButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = onClick, modifier = modifier.fillMaxWidth()) {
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
        modifier = modifier.fillMaxWidth().padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Filled.Inbox, contentDescription = null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(56.dp).alpha(0.4f))
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        description?.let {
            Spacer(Modifier.height(6.dp))
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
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
        CircularProgressIndicator()
    }
}

/** 首页功能入口大卡片：渐变底 + 图标 + 标题 + 副标题，简洁醒目 */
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
    androidx.compose.foundation.layout.Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(brush = androidx.compose.ui.graphics.Brush.linearGradient(background), shape = RoundedCornerShape(16.dp))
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
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
        }
    }
}
