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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.ReceiverIn
import com.pcassemble.app.ui.components.AppCard
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.PrimaryButton
import com.pcassemble.app.ui.components.Tag
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.theme.partTypeColor
import com.pcassemble.app.ui.viewmodel.BuilderSession
import com.pcassemble.app.ui.viewmodel.OrdersViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel
import com.pcassemble.app.util.money
import com.pcassemble.app.util.partTypeLabel

/** 确认订单：配件清单（只读）+ 收货信息表单 + 提交。 */
@Composable
fun OrderConfirmScreen(navController: NavHostController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: OrdersViewModel = appViewModel { OrdersViewModel(repo) }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var remark by remember { mutableStateOf("") }

    val error by vm.error.collectAsState()
    val submitting by vm.submitting.collectAsState()
    LaunchedEffect(error) { error?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() } }

    val parts = BuilderSession.parts
    val total = BuilderSession.totalPrice

    Scaffold(
        topBar = { AppTopBar(title = "确认订单", onBack = { navController.popBackStack() }) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Sp.lg)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Sp.md),
        ) {
            // 配件清单
            AppCard {
                Column(Modifier.padding(Sp.lg), verticalArrangement = Arrangement.spacedBy(Sp.xs)) {
                    Text(
                        "配件清单（${parts.size} 件）",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.palette.text,
                    )
                    parts.forEach { p ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Tag(partTypeLabel(p.type), partTypeColor(p.type))
                            Spacer(Modifier.height(0.dp))
                            Text(
                                p.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.palette.text,
                                modifier = Modifier.weight(1f).padding(start = Sp.sm),
                            )
                            Text(
                                money(p.price),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.palette.textMuted,
                            )
                        }
                    }
                    Spacer(Modifier.height(Sp.xs))
                    Text(
                        "合计：${money(total)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.palette.price,
                    )
                }
            }

            // 收货信息
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("收货人") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = phone, onValueChange = { phone = it },
                label = { Text("手机号") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = address, onValueChange = { address = it },
                label = { Text("收货地址") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = remark, onValueChange = { remark = it },
                label = { Text("备注（选填）") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )

            PrimaryButton(
                text = if (submitting) "提交中…" else "提交订单（${money(total)}）",
                enabled = parts.isNotEmpty() && !submitting,
                onClick = {
                    if (name.isBlank() || phone.isBlank() || address.isBlank()) {
                        Toast.makeText(context, "请填写完整收货信息", Toast.LENGTH_SHORT).show()
                        return@PrimaryButton
                    }
                    if (!Regex("^1\\d{10}$").matches(phone)) {
                        Toast.makeText(context, "手机号格式不正确", Toast.LENGTH_SHORT).show()
                        return@PrimaryButton
                    }
                    vm.createOrder(parts, ReceiverIn(name, phone, address), remark.ifBlank { null }) { order ->
                        Toast.makeText(context, "下单成功", Toast.LENGTH_SHORT).show()
                        BuilderSession.reset()
                        navController.navigate(Routes.order(order.id)) {
                            popUpTo(Routes.MAIN)
                        }
                    }
                },
            )
        }
    }
}
