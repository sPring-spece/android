package com.pcassemble.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import com.pcassemble.app.ui.components.NavEntryCard
import com.pcassemble.app.ui.components.SectionTitle
import com.pcassemble.app.ui.components.StatusPill
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.viewmodel.BuilderSession

/**
 * 「配机」tab 首页 —— 配机中心。
 *
 * 两个入口：
 * - DIY 组装 → BuilderScreen（手动从零挑配件、实时兼容校验）
 * - 智能配机 → RecommendScreen（按预算与用途自动搭配）
 *
 * 底部显示当前草稿摘要（BuilderSession，内存态，退出即丢）。不新增任何业务逻辑，
 * 只是把原有入口集中到一级 tab。
 */
@Composable
fun BuildHubScreen(navController: NavHostController, modifier: Modifier = Modifier) {
    val draftParts = BuilderSession.parts
    val draftCount = draftParts.size
    val draftPrice = BuilderSession.totalPrice
    val draftPower = BuilderSession.totalPower
    val draftIssues = BuilderSession.issues

    Scaffold(modifier = modifier) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Sp.lg),
            verticalArrangement = Arrangement.spacedBy(Sp.md),
        ) {
            // 标题头
            Column(Modifier.padding(top = Sp.lg)) {
                Text(
                    "配机中心",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.palette.text,
                )
                Text(
                    "选配件 · 实时兼容校验 · 一键生成装机清单",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.palette.textMuted,
                )
            }

            // 两个入口
            Row(horizontalArrangement = Arrangement.spacedBy(Sp.md)) {
                NavEntryCard(
                    icon = Icons.Filled.Build,
                    title = "DIY 组装",
                    subtitle = "从零挑配件",
                    iconTint = MaterialTheme.palette.onBrand,
                    background = listOf(MaterialTheme.palette.brandGradientStart, MaterialTheme.palette.brandGradientEnd),
                    onClick = { navController.navigate(Routes.BUILDER) },
                    modifier = Modifier.weight(1f),
                )
                NavEntryCard(
                    icon = Icons.Filled.AutoAwesome,
                    title = "智能配机",
                    subtitle = "按预算 · 看用途",
                    iconTint = MaterialTheme.palette.onBrand,
                    background = listOf(MaterialTheme.palette.brandGradientStart, MaterialTheme.palette.brandGradientEnd),
                    onClick = { navController.navigate(Routes.RECOMMEND) },
                    modifier = Modifier.weight(1f),
                )
            }

            // 当前草稿摘要（若存在）
            if (draftCount > 0) {
                SectionTitle("当前草稿")
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = Sp.md),
                    verticalArrangement = Arrangement.spacedBy(Sp.xs),
                ) {
                    Text(
                        "${BuilderSession.configName} · 已选 $draftCount 件配件",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.palette.text,
                    )
                    Text(
                        "合计 ¥${"%.2f".format(draftPrice)} · 整机功耗约 ${draftPower}W",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.palette.textMuted,
                    )
                    val fatal = draftIssues.count { it.level == "fatal" }
                    val warn = draftIssues.count { it.level == "warning" }
                    when {
                        fatal > 0 -> StatusPill("$fatal 项致命冲突", MaterialTheme.palette.danger)
                        warn > 0 -> StatusPill("$warn 项提示", MaterialTheme.palette.warning)
                        else -> StatusPill("兼容性检查通过", MaterialTheme.palette.success)
                    }
                    Text(
                        "进入 DIY 组装可继续编辑或去下单",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.palette.textFaint,
                    )
                }
            }
        }
    }
}
