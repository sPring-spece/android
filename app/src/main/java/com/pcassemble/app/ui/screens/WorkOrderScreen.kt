package com.pcassemble.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.Network
import com.pcassemble.app.data.WorkOrderNodeOut
import com.pcassemble.app.data.WorkOrderOut
import com.pcassemble.app.ui.components.AppAsyncImage
import com.pcassemble.app.ui.components.AppCard
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.EmptyState
import com.pcassemble.app.ui.components.LoadingBox
import com.pcassemble.app.ui.components.PrimaryButton
import com.pcassemble.app.ui.components.StatusPill
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.theme.workOrderStatusColor
import kotlinx.coroutines.launch

/**
 * 我的装机工单（任务书第 7、8 条 C 端）：
 * 展示门店服务线的履约进度 —— 状态、节点时间线（出库核对/组装/软件预装/成品检测）、
 * 技术员实拍留痕与操作时间，可随时掌握装机进度。
 */
@Composable
fun WorkOrderScreen(navController: NavHostController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository

    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var orders by remember { mutableStateOf<List<WorkOrderOut>?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var accepting by remember { mutableStateOf(false) }

    suspend fun reload() {
        try {
            orders = repo.myWorkOrders()
        } catch (e: Exception) {
            error = "加载失败：${e.message}"
        }
    }

    LaunchedEffect(Unit) {
        reload()
        loading = false
    }

    /** 用户验收：装机完成后确认，后端写实际交付时间并置为已完成 */
    fun accept(id: Int) {
        if (accepting) return
        accepting = true
        scope.launch {
            try {
                repo.acceptWorkOrder(id)
                reload()
                snackbar.showSnackbar("验收完成，感谢使用")
            } catch (e: Exception) {
                snackbar.showSnackbar(Network.errorMessage(e))
            } finally {
                accepting = false
            }
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = "装机进度", onBack = { navController.popBackStack() }) },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        when {
            loading -> LoadingBox(Modifier.fillMaxSize().padding(padding))
            error != null -> EmptyState("出错了", error, Modifier.padding(padding))
            orders.isNullOrEmpty() -> EmptyState(
                "暂无装机工单",
                "下单付款后，门店会创建装机工单并同步进度",
                Modifier.padding(padding),
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(Sp.lg),
                verticalArrangement = Arrangement.spacedBy(Sp.md),
            ) {
                items(orders!!, key = { it.id }) { wo ->
                    WorkOrderCard(wo = wo, accepting = accepting, onAccept = { accept(wo.id) })
                }
            }
        }
    }
}

@Composable
private fun WorkOrderCard(
    wo: WorkOrderOut,
    accepting: Boolean = false,
    onAccept: () -> Unit = {},
) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    AppCard {
        Column(Modifier.padding(Sp.lg), verticalArrangement = Arrangement.spacedBy(Sp.sm)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "订单 #${wo.order_id}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.palette.text,
                    modifier = Modifier.weight(1f),
                )
                StatusTag(wo.status)
            }
            Text(
                buildString {
                    append("创建：${wo.create_time.take(16)}")
                    wo.deliver_time?.let { append(" · 交付：${it.take(16)}") }
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.palette.textMuted,
            )
            if (wo.nodes.isNotEmpty()) {
                HorizontalDivider(color = MaterialTheme.palette.border)
                wo.nodes.forEachIndexed { idx, node ->
                    NodeRow(node, isLast = idx == wo.nodes.lastIndex, repo = repo)
                }
            } else {
                Text("等待技术员开始装机…", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.textFaint)
            }
            // 待验收：给出用户验收入口（后端 pending_accept → completed，并记录实际交付时间）
            if (wo.status == "pending_accept") {
                HorizontalDivider(color = MaterialTheme.palette.border)
                PrimaryButton(
                    text = if (accepting) "提交中…" else "确认验收",
                    onClick = onAccept,
                    enabled = !accepting,
                )
            }
            wo.deliver_time?.let {
                Text("已完成交付，感谢使用", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.palette.success)
            }
        }
    }
}

@Composable
private fun NodeRow(node: WorkOrderNodeOut, isLast: Boolean, repo: com.pcassemble.app.data.Repository) {
    Row(Modifier.fillMaxWidth().padding(vertical = Sp.xs)) {
        // 时间线圆点
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(18.dp)) {
            Box(Modifier.size(9.dp).background(MaterialTheme.palette.brand, CircleShape))
            if (!isLast) {
                Box(Modifier.width(2.dp).height(34.dp).background(MaterialTheme.palette.border))
            }
        }
        Spacer(Modifier.width(Sp.sm))
        Column(Modifier.weight(1f)) {
            Text(
                node.title ?: nodeTypeLabel(node.node_type),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.palette.text,
            )
            Text(
                "${node.create_time.take(16)} · ${node.operator_name ?: node.operator_type}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.palette.textMuted,
            )
            node.photos?.takeIf { it.isNotEmpty() }?.let { photos ->
                Spacer(Modifier.height(Sp.xs))
                Row(horizontalArrangement = Arrangement.spacedBy(Sp.xs)) {
                    photos.take(4).forEach { p ->
                        AppAsyncImage(
                            model = repo.imageUrl(p),
                            contentDescription = "实拍",
                            modifier = Modifier.size(56.dp).background(MaterialTheme.palette.border, RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusTag(status: String) {
    val (label, color) = workOrderStatusColor(status, MaterialTheme.palette)
    StatusPill(label, color)
}

private fun nodeTypeLabel(type: String): String = when (type) {
    "outbound" -> "配件出库核对"
    "assemble" -> "硬件组装"
    "software" -> "系统与软件预安装"
    "test" -> "成品检测交付"
    else -> type
}
