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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.UserOut
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.GH
import com.pcassemble.app.ui.viewmodel.MineViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel

/**
 * “我的” —— GitHub App 风格个人中心：
 * 白 surface 资料区 + 分组列表（图标/标题/右 chevron + 细分隔），不用逐张浮起卡片。
 */
@Composable
fun MineScreen(navController: NavHostController, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: MineViewModel = appViewModel { MineViewModel(repo) }
    val user by repo.currentUser.collectAsState()

    Scaffold(modifier = modifier) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState()),
        ) {
            // —— 资料区（白 surface，GitHub 个人头）——
            Column(Modifier.background(MaterialTheme.colorScheme.surface).fillMaxWidth()) {
                Row(
                    Modifier.padding(horizontal = GH.sp3, vertical = GH.sp2),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    // 初始头像
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            (user?.nickname?.take(1) ?: user?.username?.take(1) ?: "@"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(GH.sp2))
                    Column {
                        Text(
                            user?.nickname ?: user?.username ?: "装机用户",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "@${user?.username ?: "-"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GH.muted,
                        )
                    }
                }
                HorizontalDivider(color = GH.divider, modifier = Modifier.padding(horizontal = GH.sp3))
            }

            Spacer(Modifier.height(GH.sp1))

            // —— “我的装机” 分组 ——
            GroupTitle("装机与配置")
            MenuGroup(Modifier.padding(horizontal = GH.sp2)) {
                RowItem(Icons.Filled.AutoAwesome, "智能配机", "按预算与用途快速搭配", onClick = { navController.navigate(Routes.RECOMMEND) })
                RowItem(Icons.Filled.ReceiptLong, "我的订单", "查看进度、物流与评价", onClick = { navController.navigate(Routes.ORDER_LIST) })
                RowItem(Icons.Filled.Build, "装机进度", "工单节点与实拍留痕", onClick = { navController.navigate(Routes.WORK_ORDERS) })
                RowItem(Icons.Filled.Favorite, "我的收藏", "收藏过的配置清单", onClick = { navController.navigate(Routes.FAVORITES) })
            }

            Spacer(Modifier.height(GH.sp1))

            // —— “服务” 分组 ——
            GroupTitle("服务与账号")
            MenuGroup(Modifier.padding(horizontal = GH.sp2)) {
                RowItem(Icons.Filled.Headset, "在线咨询", "装机问题联系工程师", onClick = { navController.navigate(Routes.CONSULT) })
                RowItem(Icons.Filled.Settings, "服务器设置", "后端地址变更，无需重装", onClick = { navController.navigate(Routes.SETTINGS) })
            }

            Spacer(Modifier.height(GH.sp3))
            // 登出（GitHub 风格，红字居中）
            Box(
                Modifier
                    .clickable {
                        vm.logout {
                            Toast.makeText(context, "已退出登录", Toast.LENGTH_SHORT).show()
                            navController.navigate(Routes.AUTH) { popUpTo(Routes.MAIN) { inclusive = true } }
                        }
                    }
                    .fillMaxWidth()
                    .padding(vertical = GH.sp2),
                contentAlignment = Alignment.Center,
            ) {
                Text("退出登录", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(GH.sp4))
        }
    }
}

@Composable
private fun GroupTitle(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelMedium,
        color = GH.muted,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = GH.sp3, bottom = GH.sp0, top = GH.sp0),
    )
}

/** GitHub 列表行容器：白底 + 细分隔，单元包裹成一组 */
@Composable
private fun MenuGroup(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.background(MaterialTheme.colorScheme.surface).fillMaxWidth()) {
        content()
    }
}

@Composable
private fun RowItem(icon: ImageVector, title: String, desc: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = GH.sp3, vertical = GH.sp2),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon, contentDescription = null,
            tint = GH.muted.copy(alpha = 1f),
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(GH.sp2))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface)
            if (desc.isNotBlank()) {
                Text(desc, style = MaterialTheme.typography.bodySmall, color = GH.muted)
            }
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null,
            tint = GH.faint, modifier = Modifier.size(18.dp))
    }
    // 行间细分隔，GitHub 轻分割
    HorizontalDivider(color = GH.divider, modifier = Modifier.padding(horizontal = GH.sp3))
}
