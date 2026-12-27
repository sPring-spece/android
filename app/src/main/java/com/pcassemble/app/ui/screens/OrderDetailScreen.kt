package com.pcassemble.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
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
import com.pcassemble.app.ui.components.AppCard
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.PrimaryButton
import com.pcassemble.app.ui.components.SecondaryButton
import com.pcassemble.app.ui.components.StatusPill
import com.pcassemble.app.ui.components.Tag
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.orderStatusColor
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.theme.partTypeColor
import com.pcassemble.app.ui.viewmodel.OrdersViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel
import com.pcassemble.app.util.money
import com.pcassemble.app.util.partTypeLabel

/** 订单详情：状态 / 收货信息 / 配件清单 / 支付·取消·确认收货操作。 */
@Composable
fun OrderDetailScreen(navController: NavHostController, orderId: Int) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: OrdersViewModel = appViewModel { OrdersViewModel(repo) }
    val order by vm.order.collectAsState()

    LaunchedEffect(Unit) { vm.loadOrder(orderId) }
    val error by vm.error.collectAsState()
    LaunchedEffect(error) { error?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() } }

    Scaffold(
        topBar = { AppTopBar(title = "订单详情", onBack = { navController.popBackStack() }) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        val o = order
        if (o == null) {
            CircularProgressIndicator(
                Modifier.padding(padding).padding(Sp.xl),
                color = MaterialTheme.palette.brand,
            )
        } else {
            val (statusLabel, statusColor) = orderStatusColor(o.status, MaterialTheme.palette)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(Sp.lg)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Sp.md),
            ) {
                // 状态与时间
                AppCard {
                    Column(Modifier.padding(Sp.lg), verticalArrangement = Arrangement.spacedBy(Sp.xs)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "订单状态",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.palette.text,
                                modifier = Modifier.weight(1f),
                            )
                            StatusPill(statusLabel, statusColor)
                        }
                        Text("订单号：${o.order_no}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.textMuted)
                        Text("下单时间：${o.create_time}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.textMuted)
                        o.pay_time?.let { Text("支付时间：$it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.textMuted) }
                        o.ship_time?.let { Text("发货时间：$it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.textMuted) }
                    }
                }
                // 收货信息
                AppCard {
                    Column(Modifier.padding(Sp.lg), verticalArrangement = Arrangement.spacedBy(Sp.xs)) {
                        Text("收货信息", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.palette.text)
                        Text("${o.receiver_name} ${o.receiver_phone}", color = MaterialTheme.palette.text)
                        Text(o.receiver_address, color = MaterialTheme.palette.textMuted)
                        o.remark?.let { Text("备注：$it", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.textMuted) }
                    }
                }
                // 配件清单
                AppCard {
                    Column(Modifier.padding(Sp.lg), verticalArrangement = Arrangement.spacedBy(Sp.xs)) {
                        Text("配件清单", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.palette.text)
                        o.items.forEach { item ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Tag(partTypeLabel(item.part_type), partTypeColor(item.part_type))
                                Text(
                                    item.part_name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.palette.text,
                                    modifier = Modifier.weight(1f).padding(start = Sp.sm),
                                )
                                Text(money(item.part_price), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.textMuted)
                            }
                        }
                        Spacer(Modifier.height(Sp.xs))
                        Text(
                            "合计：${money(o.total_price)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.palette.price,
                        )
                    }
                }

                when (o.status) {
                    "pending" -> {
                        PrimaryButton(
                            text = "模拟支付",
                            onClick = {
                                vm.pay(o.id) {
                                    Toast.makeText(context, "支付成功", Toast.LENGTH_SHORT).show()
                                }
                            },
                        )
                        SecondaryButton(
                            text = "取消订单",
                            onClick = {
                                vm.cancel(o.id) {
                                    Toast.makeText(context, "订单已取消", Toast.LENGTH_SHORT).show()
                                }
                            },
                        )
                    }
                    "shipped" -> {
                        PrimaryButton(
                            text = "确认收货",
                            onClick = {
                                vm.confirm(o.id) {
                                    Toast.makeText(context, "确认收货成功", Toast.LENGTH_SHORT).show()
                                }
                            },
                        )
                    }
                    else -> {}
                }
            }
        }
    }
}
