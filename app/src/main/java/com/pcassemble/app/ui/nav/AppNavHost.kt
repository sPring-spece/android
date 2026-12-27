package com.pcassemble.app.ui.nav

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pcassemble.app.ui.screens.AuthScreen
import com.pcassemble.app.ui.screens.BuildHubScreen
import com.pcassemble.app.ui.screens.BuilderScreen
import com.pcassemble.app.ui.screens.ChatScreen
import com.pcassemble.app.ui.screens.CommunityScreen
import com.pcassemble.app.ui.screens.ConfigDetailScreen
import com.pcassemble.app.ui.screens.ConsultScreen
import com.pcassemble.app.ui.screens.ConversationsScreen
import com.pcassemble.app.ui.screens.FavoritesScreen
import com.pcassemble.app.ui.screens.MainScreen
import com.pcassemble.app.ui.screens.MineScreen
import com.pcassemble.app.ui.screens.NewPostScreen
import com.pcassemble.app.ui.screens.OrderConfirmScreen
import com.pcassemble.app.ui.screens.OrderDetailScreen
import com.pcassemble.app.ui.screens.OrderListScreen
import com.pcassemble.app.data.PinStore
import com.pcassemble.app.ui.screens.PartParamsScreen
import com.pcassemble.app.ui.screens.PinLockScreen
import com.pcassemble.app.ui.screens.PostDetailScreen
import com.pcassemble.app.ui.screens.RecommendScreen
import com.pcassemble.app.ui.screens.SettingsScreen
import com.pcassemble.app.ui.screens.WorkOrderScreen

object Routes {
    const val AUTH = "auth"
    const val MAIN = "main"
    const val BUILDER = "builder"
    const val ORDER_CONFIRM = "order_confirm"
    const val ORDER_LIST = "order_list"
    const val FAVORITES = "favorites"
    const val CONSULT = "consult"
    const val NEW_POST = "new_post"
    const val RECOMMEND = "recommend"
    const val SETTINGS = "settings"
    const val WORK_ORDERS = "work_orders"
    const val PIN_LOCK = "pin_lock"
    const val CONVERSATIONS = "conversations"
    const val BUILD_HUB = "build_hub"

    // 带参数路由的注册模式（含占位符）
    const val CONFIG = "config/{configId}"
    const val ORDER = "order/{orderId}"
    const val POST = "post/{postId}"
    const val PART_PARAMS = "part_params/{partId}"
    const val CHAT = "chat/{conversationId}"

    // 实际导航路径（带真实 id）
    fun config(id: Int) = "config/$id"
    fun order(id: Int) = "order/$id"
    fun post(id: Int) = "post/$id"
    fun partParams(id: Int) = "part_params/$id"
    fun chat(id: Int) = "chat/$id"
}

@Composable
fun AppNavHost(navController: NavHostController = rememberNavController()) {
    val context = LocalContext.current
    val pinStore = remember { PinStore(context) }
    // 已设置手势密码时先进锁屏；未设置（默认）直接进主界面
    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        startDestination = if (pinStore.isPinSet()) Routes.PIN_LOCK else Routes.MAIN
    }

    val start = startDestination
    if (start == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(navController = navController, startDestination = start) {
        composable(Routes.PIN_LOCK) { PinLockScreen(navController) }
        composable(Routes.BUILD_HUB) { BuildHubScreen(navController) }
        composable(Routes.CONVERSATIONS) { ConversationsScreen(navController) }
        composable(
            Routes.CHAT,
            arguments = listOf(navArgument("conversationId") { type = NavType.IntType }),
        ) { entry ->
            ChatScreen(navController, entry.arguments?.getInt("conversationId") ?: 0)
        }
        composable(Routes.AUTH) { AuthScreen(navController) }
        composable(Routes.MAIN) { MainScreen(navController) }
        composable(Routes.BUILDER) { BuilderScreen(navController) }
        composable(Routes.ORDER_CONFIRM) { OrderConfirmScreen(navController) }
        composable(Routes.ORDER_LIST) { OrderListScreen(navController) }
        composable(Routes.FAVORITES) { FavoritesScreen(navController) }
        composable(Routes.CONSULT) { ConsultScreen(navController) }
        composable(Routes.NEW_POST) { NewPostScreen(navController) }
        composable(Routes.RECOMMEND) { RecommendScreen(navController) }
        composable(Routes.SETTINGS) { SettingsScreen(navController) }
        composable(Routes.WORK_ORDERS) { WorkOrderScreen(navController) }
        composable(
            Routes.CONFIG,
            arguments = listOf(navArgument("configId") { type = NavType.IntType }),
        ) { entry ->
            ConfigDetailScreen(navController, entry.arguments?.getInt("configId") ?: 0)
        }
        composable(
            Routes.ORDER,
            arguments = listOf(navArgument("orderId") { type = NavType.IntType }),
        ) { entry ->
            OrderDetailScreen(navController, entry.arguments?.getInt("orderId") ?: 0)
        }
        composable(
            Routes.POST,
            arguments = listOf(navArgument("postId") { type = NavType.IntType }),
        ) { entry ->
            PostDetailScreen(navController, entry.arguments?.getInt("postId") ?: 0)
        }
        composable(
            Routes.PART_PARAMS,
            arguments = listOf(navArgument("partId") { type = NavType.IntType }),
        ) { entry ->
            PartParamsScreen(navController, entry.arguments?.getInt("partId") ?: 0)
        }
    }
}
