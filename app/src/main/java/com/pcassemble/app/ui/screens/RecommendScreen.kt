package com.pcassemble.app.ui.screens

import android.widget.Toast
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import com.pcassemble.app.data.IssueOut
import com.pcassemble.app.data.OrderPartIn
import com.pcassemble.app.ui.components.AppCard
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.Chip
import com.pcassemble.app.ui.components.PrimaryButton
import com.pcassemble.app.ui.components.StatusPill
import com.pcassemble.app.ui.components.Tag
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.theme.partTypeColor
import com.pcassemble.app.ui.viewmodel.BuilderSession
import com.pcassemble.app.ui.viewmodel.MineViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel
import com.pcassemble.app.util.money
import com.pcassemble.app.util.partTypeLabel

/**
 * 预算智能配机：输入预算并选择用途（均衡 / 办公 / 游戏 / 设计），自动搭配兼容配置，
 * 展示总价 / 功耗 / 每件配件推荐理由 / 兼容问题，并可一键带入选配器调整。
 */
@Composable
fun RecommendScreen(navController: NavHostController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: MineViewModel = appViewModel { MineViewModel(repo) }
    val recommend by vm.recommend.collectAsState()
    var budget by remember { mutableStateOf("5000") }
    var useSelect by remember { mutableStateOf("default") }
    val useOptions = listOf(
        "default" to "均衡",
        "office" to "办公",
        "gaming" to "游戏",
        "design" to "设计",
    )

    val error by vm.error.collectAsState()
    val loading by vm.loading.collectAsState()
    LaunchedEffect(error) { error?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() } }

    Scaffold(
        topBar = { AppTopBar(title = "预算智能配机", onBack = { navController.popBackStack() }) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(Sp.lg),
            verticalArrangement = Arrangement.spacedBy(Sp.md),
        ) {
            // 输入区
            item {
                AppCard {
                    Column(Modifier.padding(Sp.lg), verticalArrangement = Arrangement.spacedBy(Sp.sm)) {
                        Text(
                            "智能配机：输入预算并选择用途，自动搭配兼容配置",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.palette.text,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Sp.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            useOptions.forEach { (key, label) ->
                                Chip(
                                    label = label,
                                    selected = useSelect == key,
                                    onClick = { useSelect = key },
                                )
                            }
                        }
                        OutlinedTextField(
                            value = budget,
                            onValueChange = { budget = it },
                            label = { Text("预算（元）") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        PrimaryButton(
                            text = if (useSelect == "default") "生成配置单" else "生成智能配置单",
                            onClick = { vm.recommend(budget, useSelect) },
                            enabled = !loading,
                        )
                        if (loading) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                                CircularProgressIndicator(
                                    Modifier.height(20.dp),
                                    color = MaterialTheme.palette.brand,
                                )
                            }
                        }
                    }
                }
            }

            recommend?.let { res ->
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "总价：${money(res.total_price)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.palette.price,
                            modifier = Modifier.weight(1f),
                        )
                        Tag("功耗 ${res.total_power}W", MaterialTheme.palette.warning)
                    }
                }
                // 智能推荐理由（后端 SmartRecommender 返回）
                val smartNote = res.note
                if (smartNote != null) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.palette.brandSoft
                            )
                        ) {
                            Column(
                                Modifier.padding(Sp.md),
                                verticalArrangement = Arrangement.spacedBy(Sp.xs),
                            ) {
                                Text(
                                    "${res.use_label ?: "均衡"} · 方案说明",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.palette.brand,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    smartNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.palette.text,
                                )
                            }
                        }
                    }
                }
                items(res.parts, key = { it.type }) { p ->
                    val perPart = res.per_part?.firstOrNull { it.part_type == p.type }
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = Sp.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    partTypeLabel(p.type),
                                    color = partTypeColor(p.type),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(end = Sp.sm),
                                )
                                Text(p.name, color = MaterialTheme.palette.text)
                            }
                            perPart?.note?.let {
                                HorizontalDivider(
                                    Modifier.padding(vertical = 2.dp),
                                    color = MaterialTheme.palette.border,
                                )
                                Text(
                                    it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.palette.textMuted,
                                )
                            }
                        }
                        Text(
                            money(p.price),
                            color = MaterialTheme.palette.price,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(start = Sp.sm),
                        )
                    }
                }
                if (res.issues.isNotEmpty()) {
                    items(res.issues, key = { it.code + it.message }) { issue ->
                        RecommendIssue(issue)
                    }
                }
                item {
                    PrimaryButton(
                        text = "去选配器调整",
                        onClick = {
                            if (res.issues.any { it.level == "fatal" }) {
                                Toast.makeText(context, "存在致命兼容问题，无法下单", Toast.LENGTH_SHORT).show()
                                return@PrimaryButton
                            }
                            // 结果 → 选配器
                            BuilderSession.reset()
                            BuilderSession.parts = res.parts.map {
                                OrderPartIn(it.part_id, it.type, it.name, it.price, it.power_consumption, it.specs)
                            }
                            BuilderSession.totalPrice = res.total_price
                            BuilderSession.totalPower = res.total_power
                            BuilderSession.issues = res.issues
                            BuilderSession.configName = "智能配机（${budget} 元）"
                            navController.navigate(Routes.BUILDER)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun RecommendIssue(issue: IssueOut) {
    val isFatal = issue.level == "fatal"
    val color = if (isFatal) MaterialTheme.palette.danger else MaterialTheme.palette.warning
    Card(colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f))) {
        Row(Modifier.padding(Sp.md), verticalAlignment = Alignment.CenterVertically) {
            StatusPill(if (isFatal) "致命" else "警告", color)
            Spacer(Modifier.height(0.dp))
            Text(
                issue.message,
                Modifier.padding(start = Sp.sm),
                color = color,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
