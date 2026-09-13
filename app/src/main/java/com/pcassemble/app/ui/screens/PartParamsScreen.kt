package com.pcassemble.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.PartOut
import com.pcassemble.app.ui.components.EmptyState
import com.pcassemble.app.ui.components.LoadingBox
import com.pcassemble.app.ui.components.SectionTitle
import com.pcassemble.app.util.partTypeLabel
import com.pcassemble.app.util.powerLabel
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * 配件完整参数详情页：展示该配件 specs_full（params_json）里的全部中文字段。
 * 从 DIY 选配抽屉的「参数」按钮进入。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartParamsScreen(navController: NavHostController, partId: Int) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository

    var part by remember { mutableStateOf<PartOut?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(partId) {
        try {
            part = repo.part(partId)
        } catch (e: Exception) {
            error = "加载失败：${e.message}"
        } finally {
            loading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(part?.let { partTypeLabel(it.type) } ?: "配件参数") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
            )
        },
    ) { padding ->
        when {
            loading -> LoadingBox(Modifier.fillMaxSize().padding(padding))
            error != null -> EmptyState("出错了", error)
            part != null -> ParamContent(part!!, Modifier.fillMaxSize().padding(padding))
            else -> EmptyState("未找到该配件")
        }
    }
}

@Composable
private fun ParamContent(part: PartOut, modifier: Modifier = Modifier) {
    val params: Map<String, kotlinx.serialization.json.JsonElement>? = part.specs_full?.toMap()
    LazyColumn(
        modifier = modifier,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // 头部摘要卡
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(part.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.size(6.dp))
                val powTxt = powerLabel(part.power_consumption)
                Text(
                    "${partTypeLabel(part.type)} · ${part.brand ?: "未知品牌"} · 功耗 $powTxt" +
                        if (part.price > 0) " · ¥${"%.0f".format(part.price)}" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                )
                Spacer(Modifier.size(8.dp))
                // 库存 / 官方质保 / 定价区间（门店零售字段）
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val inStock = part.stock > 0
                    InfoTag(
                        text = if (inStock) "有货 ${part.stock} 件" else "暂时缺货",
                        color = if (inStock) Color(0xFF1A7F37) else Color(0xFF8C959F),
                    )
                    part.warranty_months?.let {
                        InfoTag(text = "官方质保 ${it} 个月", color = Color(0xFF2563EB))
                    }
                }
                if (part.price_min != null || part.price_max != null) {
                    Spacer(Modifier.size(6.dp))
                    Text(
                        "市场参考价：¥${"%.0f".format(part.price_min ?: 0.0)} ~ ¥${"%.0f".format(part.price_max ?: 0.0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
                Spacer(Modifier.size(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
            }
        }

        val entries: List<Pair<String, String>> = params?.entries
            ?.mapNotNull { e ->
                val v = e.value
                val value = when (v) {
                    is JsonPrimitive -> v.contentOrNull?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    is JsonArray -> v.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }.filter { it.isNotBlank() }
                        .joinToString("、").takeIf { it.isNotBlank() } ?: return@mapNotNull null
                    else -> return@mapNotNull null
                }
                e.key to value
            }
            ?.toList()
            ?: emptyList()

        if (entries.isEmpty()) {
            item { EmptyState("暂无详细参数") }
        } else {
            item { SectionTitle("详细参数（${entries.size} 项）") }
        }

        // 参数行
        items(entries, key = { it.first }) { (label, value) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.width(110.dp),
                )
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item { Spacer(Modifier.size(24.dp)) }
    }
}

/** 小信息标签（库存/质保等）。 */
@Composable
private fun InfoTag(text: String, color: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .background(
                color = color.copy(alpha = 0.10f),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}
