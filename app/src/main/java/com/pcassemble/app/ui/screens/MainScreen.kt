package com.pcassemble.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.palette

/**
 * 主界面：4 个一级 tab —— 首页 / 配机 / 社区 / 我的。
 *
 * - 首页：方案发现（官方方案流 + 价位筛选）
 * - 配机：配机中心 hub（DIY 组装 / 智能配机 / 当前草稿）
 * - 社区：帖子流
 * - 我的：个人中心
 */
@Composable
fun MainScreen(navController: NavHostController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    var tab by rememberSaveable { mutableIntStateOf(0) }

    // 等登录态恢复完成再决定是否跳登录页（避免已登录用户冷启动被强制重登）
    val sessionReady by repo.sessionReady.collectAsState()
    val token by repo.token.collectAsState()
    LaunchedEffect(sessionReady, token) {
        if (sessionReady && token == null) {
            navController.navigate(Routes.AUTH) { popUpTo(Routes.MAIN) { inclusive = true } }
        }
    }

    Scaffold(
        bottomBar = {
            Column {
                HorizontalDivider(color = MaterialTheme.palette.border)
                NavigationBar(containerColor = MaterialTheme.palette.surface) {
                    NavigationBarItem(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text("首页") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.palette.brand,
                            selectedTextColor = MaterialTheme.palette.brand,
                            indicatorColor = MaterialTheme.palette.brandSoft,
                            unselectedIconColor = MaterialTheme.palette.textMuted,
                            unselectedTextColor = MaterialTheme.palette.textMuted,
                        ),
                    )
                    NavigationBarItem(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        icon = { Icon(Icons.Filled.Build, contentDescription = null) },
                        label = { Text("配机") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.palette.brand,
                            selectedTextColor = MaterialTheme.palette.brand,
                            indicatorColor = MaterialTheme.palette.brandSoft,
                            unselectedIconColor = MaterialTheme.palette.textMuted,
                            unselectedTextColor = MaterialTheme.palette.textMuted,
                        ),
                    )
                    NavigationBarItem(
                        selected = tab == 2,
                        onClick = { tab = 2 },
                        icon = { Icon(Icons.Filled.Forum, contentDescription = null) },
                        label = { Text("社区") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.palette.brand,
                            selectedTextColor = MaterialTheme.palette.brand,
                            indicatorColor = MaterialTheme.palette.brandSoft,
                            unselectedIconColor = MaterialTheme.palette.textMuted,
                            unselectedTextColor = MaterialTheme.palette.textMuted,
                        ),
                    )
                    NavigationBarItem(
                        selected = tab == 3,
                        onClick = { tab = 3 },
                        icon = { Icon(Icons.Filled.Person, contentDescription = null) },
                        label = { Text("我的") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.palette.brand,
                            selectedTextColor = MaterialTheme.palette.brand,
                            indicatorColor = MaterialTheme.palette.brandSoft,
                            unselectedIconColor = MaterialTheme.palette.textMuted,
                            unselectedTextColor = MaterialTheme.palette.textMuted,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        when (tab) {
            0 -> HomeScreen(navController, Modifier.padding(padding))
            1 -> BuildHubScreen(navController, Modifier.padding(padding))
            2 -> CommunityScreen(navController, Modifier.padding(padding))
            else -> MineScreen(navController, Modifier.padding(padding))
        }
    }
}
