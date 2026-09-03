package com.pcassemble.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.IssueOut
import com.pcassemble.app.data.OrderPartIn
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.viewmodel.BuilderSession
import com.pcassemble.app.ui.viewmodel.MineViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel
import com.pcassemble.app.util.money
import com.pcassemble.app.util.partTypeLabel

@OptIn(ExperimentalMaterial3Api::class)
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
        topBar = {
            TopAppBar(
                title = { Text("预算智能配机") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("智能配机：输入预算并选择用途，自动搭配兼容配置", style = MaterialTheme.typography.titleSmall)
                        // 用途选择（智能推荐维度）
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            useOptions.forEach { (key, label) ->
                                FilterChip(
                                    selected = useSelect == key,
                                    onClick = { useSelect = key },
                                    label = { Text(label) },
                                )
                            }
                        }
                        OutlinedTextField(value = budget, onValueChange = { budget = it },
                            label = { Text("预算（元）") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth())
                        Button(onClick = { vm.recommend(budget, useSelect) },
                            enabled = !loading,
                            modifier = Modifier.fillMaxWidth()) {
                            if (loading) CircularProgressIndicator(Modifier.height(20.dp))
                            else Text(if (useSelect == "default") "生成配置单" else "生成智能配置单")
                        }
                    }
                }
            }

            recommend?.let { res ->
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("总价：${money(res.total_price)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f))
                        Text("功耗 ${res.total_power}W", style = MaterialTheme.typography.bodyMedium)
                    }
                }
                // 智能推荐理由（后端 SmartRecommender 返回）
                val smartNote = res.note
                if (smartNote != null) {
                    item {
                        Card(colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    "${res.use_label ?: "均衡"} · 方案说明",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                )
                                Text(smartNote, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                items(res.parts, key = { it.type }) { p ->
                    val perPart = res.per_part?.firstOrNull { it.part_type == p.type }
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(partTypeLabel(p.type), color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(end = 8.dp))
                                Text(p.name)
                            }
                            perPart?.note?.let {
                                androidx.compose.material3.HorizontalDivider(Modifier.padding(vertical = 2.dp))
                                Text(it, style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline)
                            }
                        }
                        Text(money(p.price), modifier = Modifier.padding(start = 8.dp))
                    }
                }
                if (res.issues.isNotEmpty()) {
                    items(res.issues, key = { it.code + it.message }) { issue ->
                        RecommendIssue(issue)
                    }
                }
                item {
                    Button(
                        onClick = {
                            if (res.issues.any { it.level == "fatal" }) {
                                Toast.makeText(context, "存在致命兼容问题，无法下单", Toast.LENGTH_SHORT).show()
                                return@Button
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
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("去选配器调整") }
                }
            }
        }
    }
}

@Composable
private fun RecommendIssue(issue: IssueOut) {
    val isFatal = issue.level == "fatal"
    val color = if (isFatal) Color(0xFFC62828) else Color(0xFFEF6C00)
    Card(colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f))) {
        Text(issue.message, Modifier.padding(12.dp), color = color)
    }
}
