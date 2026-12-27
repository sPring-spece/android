package com.pcassemble.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.EmptyState
import com.pcassemble.app.ui.components.LoadingBox
import com.pcassemble.app.ui.components.SectionTitle
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.util.partTypeLabel
import com.pcassemble.app.util.powerLabel
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * 配件完整参数详情页：展示该配件 specs_full（params_json）里的全部中文字段。
 * 从 DIY 选配抽屉的「参数」按钮进入。
 */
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
            AppTopBar(
                title = part?.let { partTypeLabel(it.type) } ?: "配件参数",
                onBack = { navController.popBackStack() },
            )
        },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        when {
            loading -> LoadingBox(Modifier.fillMaxSize().padding(padding))
            error != null -> EmptyState("出错了", error, Modifier.padding(padding))
            part != null -> ParamContent(part!!, Modifier.fillMaxSize().padding(padding))
            else -> EmptyState("未找到该配件", modifier = Modifier.padding(padding))
        }
    }
}

@Composable
private fun ParamContent(part: PartOut, modifier: Modifier = Modifier) {
    val params: Map<String, kotlinx.serialization.json.JsonElement>? = part.specs_full?.toMap()
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(Sp.lg),
        verticalArrangement = Arrangement.spacedBy(Sp.sm),
    ) {
        // 头部摘要
        item {
            Column(verticalArrangement = Arrangement.spacedBy(Sp.xs)) {
                Text(
                    part.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.palette.text,
                    modifier = Modifier.fillMaxWidth(),
                )
                val powTxt = powerLabel(part.power_consumption)
                Text(
                    "${partTypeLabel(part.type)} · ${part.brand ?: "未知品牌"} · 功耗 $powTxt" +
                        if (part.price > 0) " · ¥${"%.0f".format(part.price)}" else "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.palette.textMuted,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Sp.sm)) {
                    val inStock = part.stock > 0
                    InfoTag(
                        text = if (inStock) "有货 ${part.stock} 件" else "暂时缺货",
                        color = if (inStock) MaterialTheme.palette.success else MaterialTheme.palette.textFaint,
                    )
                    part.warranty_months?.let {
                        InfoTag(text = "官方质保 ${it} 个月", color = MaterialTheme.palette.brand)
                    }
                }
                if (part.price_min != null || part.price_max != null) {
                    Text(
                        "市场参考价：¥${"%.0f".format(part.price_min ?: 0.0)} ~ ¥${"%.0f".format(part.price_max ?: 0.0)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.palette.textFaint,
                    )
                }
                HorizontalDivider(color = MaterialTheme.palette.border, modifier = Modifier.padding(top = Sp.xs))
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
                    .padding(vertical = Sp.sm),
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.palette.textMuted,
                    modifier = Modifier.width(110.dp),
                )
                Text(
                    value,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.palette.text,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item { Spacer(Modifier.size(Sp.xl)) }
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
                shape = RoundedCornerShape(6.dp),
            )
            .padding(horizontal = Sp.sm, vertical = Sp.xs),
    )
}
