package com.pcassemble.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.OrderOut
import com.pcassemble.app.ui.components.AppCard
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.EmptyState
import com.pcassemble.app.ui.components.StatusPill
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.orderStatusColor
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.viewmodel.OrdersViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel
import com.pcassemble.app.util.money

/** 我的订单：订单列表（状态胶囊 / 件数 / 金额），点击进入订单详情。 */
@Composable
fun OrderListScreen(navController: NavHostController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: OrdersViewModel = appViewModel { OrdersViewModel(repo) }
    val orders by vm.orders.collectAsState()

    LaunchedEffect(Unit) { vm.loadOrders() }

    Scaffold(
        topBar = { AppTopBar(title = "我的订单", onBack = { navController.popBackStack() }) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        if (orders.isEmpty()) {
            EmptyState(
                title = "暂无订单",
                description = "在配机页选好配件下单后会出现在这里",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(Sp.lg),
                verticalArrangement = Arrangement.spacedBy(Sp.md),
            ) {
                items(orders, key = { it.id }) { order ->
                    OrderCard(order) { navController.navigate(Routes.order(order.id)) }
                }
            }
        }
    }
}

@Composable
fun OrderCard(order: OrderOut, onClick: () -> Unit) {
    val (statusLabel, statusColor) = orderStatusColor(order.status, MaterialTheme.palette)
    AppCard(onClick = onClick) {
        Column(Modifier.padding(Sp.lg)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "订单号 ${order.order_no}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.palette.textMuted,
                    modifier = Modifier.weight(1f),
                )
                StatusPill(statusLabel, statusColor)
            }
            Spacer(Modifier.height(Sp.sm))
            Text(
                "${order.items.size} 件配件",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.palette.text,
            )
            Spacer(Modifier.height(Sp.xs))
            Text(
                order.create_time,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.palette.textFaint,
            )
            Spacer(Modifier.height(Sp.xs))
            Text(
                money(order.total_price),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.palette.price,
            )
        }
    }
}
