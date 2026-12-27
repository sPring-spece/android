package com.pcassemble.app.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Headset
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.viewmodel.MineViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel

/**
 * “我的” —— 个人中心：资料区（头像/昵称/@用户名）+ 分组菜单（装机与配置 / 服务与账号）+ 退出登录。
 */
@Composable
fun MineScreen(navController: NavHostController, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: MineViewModel = appViewModel { MineViewModel(repo) }
    val user by repo.currentUser.collectAsState()

    Scaffold(modifier = modifier, containerColor = MaterialTheme.palette.canvas) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            // —— 资料区 ——
            Column(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.padding(horizontal = Sp.lg, vertical = Sp.lg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // 初始头像
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.palette.brandSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            (user?.nickname?.take(1) ?: user?.username?.take(1) ?: "@"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.palette.brand,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(Sp.md))
                    Column {
                        Text(
                            user?.nickname ?: user?.username ?: "装机用户",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.palette.text,
                        )
                        Text(
                            "@${user?.username ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.palette.textMuted,
                        )
                    }
                }
            }

            Spacer(Modifier.height(Sp.sm))

            // —— “我的装机” 分组 ——
            GroupTitle("装机与配置")
            MenuGroup {
                RowItem(Icons.Filled.AutoAwesome, "智能配机", "按预算与用途快速搭配", onClick = { navController.navigate(Routes.RECOMMEND) })
                RowItem(Icons.Filled.ReceiptLong, "我的订单", "查看进度、物流与评价", onClick = { navController.navigate(Routes.ORDER_LIST) })
                RowItem(Icons.Filled.Build, "装机进度", "工单节点与实拍留痕", onClick = { navController.navigate(Routes.WORK_ORDERS) })
                RowItem(Icons.Filled.Chat, "我的消息", "与装机技术员沟通", onClick = { navController.navigate(Routes.CONVERSATIONS) })
                RowItem(Icons.Filled.Favorite, "我的收藏", "收藏过的配置清单", onClick = { navController.navigate(Routes.FAVORITES) })
            }

            Spacer(Modifier.height(Sp.sm))

            // —— “服务” 分组 ——
            GroupTitle("服务与账号")
            MenuGroup {
                RowItem(Icons.Filled.Headset, "在线咨询", "装机问题联系工程师", onClick = { navController.navigate(Routes.CONSULT) })
                RowItem(Icons.Filled.Settings, "服务器设置", "后端地址变更，无需重装", onClick = { navController.navigate(Routes.SETTINGS) })
            }

            Spacer(Modifier.height(Sp.lg))
            // 退出登录
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Sp.lg)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.palette.surface)
                    .clickable {
                        vm.logout {
                            Toast.makeText(context, "已退出登录", Toast.LENGTH_SHORT).show()
                            navController.navigate(Routes.AUTH) { popUpTo(Routes.MAIN) { inclusive = true } }
                        }
                    }
                    .padding(vertical = Sp.md),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.palette.price,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(Sp.sm))
                Text("退出登录", color = MaterialTheme.palette.price, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(Sp.xl))
        }
    }
}

@Composable
private fun GroupTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.palette.textMuted,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = Sp.lg, bottom = Sp.xs, top = Sp.sm),
    )
}

/** 列表行容器：表面色 + 细分隔 */
@Composable
private fun MenuGroup(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().background(MaterialTheme.palette.surface)) {
        content()
    }
}

@Composable
private fun RowItem(icon: ImageVector, title: String, desc: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Sp.lg, vertical = Sp.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon, contentDescription = null,
            tint = MaterialTheme.palette.brand,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(Sp.md))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.palette.text,
            )
            if (desc.isNotBlank()) {
                Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.textMuted)
            }
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.palette.textFaint,
            modifier = Modifier.size(18.dp),
        )
    }
    HorizontalDivider(color = MaterialTheme.palette.border, modifier = Modifier.padding(horizontal = Sp.lg))
}
