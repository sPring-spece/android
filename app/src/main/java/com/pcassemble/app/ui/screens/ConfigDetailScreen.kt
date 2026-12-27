package com.pcassemble.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.ui.components.AppAsyncImage
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.LevelTag
import com.pcassemble.app.ui.components.PrimaryButton
import com.pcassemble.app.ui.components.SecondaryButton
import com.pcassemble.app.ui.components.SectionTitle
import com.pcassemble.app.ui.components.Tag
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.theme.partTypeColor
import com.pcassemble.app.ui.viewmodel.BuilderSession
import com.pcassemble.app.ui.viewmodel.ConfigDetailViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel
import com.pcassemble.app.util.levelLabel
import com.pcassemble.app.util.money
import com.pcassemble.app.util.partTypeLabel

/**
 * 方案详情：头图 + 标题/档位/件数/销量/描述 + 价格 + 配件清单 + 操作
 * （按此方案选配 → BuilderSession / 收藏 / 克隆为我的配置单）。
 */
@Composable
fun ConfigDetailScreen(navController: NavHostController, configId: Int) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: ConfigDetailViewModel = appViewModel { ConfigDetailViewModel(repo) }
    val config by vm.config.collectAsState()

    LaunchedEffect(Unit) { vm.load(configId) }
    val error by vm.error.collectAsState()
    LaunchedEffect(error) { error?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() } }
    val message by vm.message.collectAsState()
    LaunchedEffect(message) { message?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() } }

    Scaffold(
        topBar = { AppTopBar(title = "方案详情", onBack = { navController.popBackStack() }) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        val cfg = config
        if (cfg == null) {
            CircularProgressIndicator(
                Modifier.padding(padding).padding(Sp.xl),
                color = MaterialTheme.palette.brand,
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(Sp.lg),
                verticalArrangement = Arrangement.spacedBy(Sp.md),
            ) {
                // 头图
                item {
                    if (cfg.image != null) {
                        AppAsyncImage(
                            model = repo.imageUrl(cfg.image),
                            contentDescription = cfg.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(RadiusCard)),
                        )
                    }
                }
                // 标题 + 元信息 + 价格
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(Sp.xs)) {
                        Text(
                            cfg.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.palette.text,
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LevelTag(cfg.level)
                            Spacer(Modifier.width(Sp.sm))
                            Text(
                                "${levelLabel(cfg.level)} · ${cfg.parts.size} 件配件 · 销量 ${cfg.sales}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.palette.textMuted,
                            )
                        }
                        cfg.description?.let {
                            Text(
                                it,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.palette.text,
                            )
                        }
                        Spacer(Modifier.height(Sp.xs))
                        Text(
                            money(cfg.price),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.palette.price,
                        )
                    }
                }
                // 配件清单
                item { SectionTitle("配件清单（${cfg.parts.size}）") }
                // 不设 key：不同配件可能产生相同的 part_type+part_name（如同一型号出现两次），key 重复会导致 LazyColumn 崩溃
                items(cfg.parts) { part ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = Sp.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (part.part_image != null) {
                            AppAsyncImage(
                                model = repo.imageUrl(part.part_image),
                                contentDescription = part.part_name,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(Sp.sm)),
                            )
                            Spacer(Modifier.width(10.dp))
                        }
                        Tag(partTypeLabel(part.part_type), partTypeColor(part.part_type))
                        Spacer(Modifier.width(Sp.sm))
                        Text(
                            part.part_name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.palette.text,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            money(part.part_price),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.palette.textMuted,
                        )
                    }
                }
                // 操作
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(Sp.sm)) {
                        PrimaryButton(
                            text = "按此方案选配",
                            onClick = {
                                // 方案快照 → 选配器初始状态
                                BuilderSession.reset()
                                vm.toValidateParts().let { parts ->
                                    BuilderSession.parts = parts.map { it.toOrderPartIn() }
                                    BuilderSession.configName = cfg.name
                                    BuilderSession.totalPrice = cfg.price
                                }
                                navController.navigate(Routes.BUILDER)
                            },
                        )
                        SecondaryButton(
                            text = "收藏",
                            onClick = { vm.favorite() },
                        )
                        SecondaryButton(
                            text = "克隆为我的配置单",
                            onClick = {
                                vm.clone { cloned ->
                                    Toast.makeText(context, "已克隆到我的配置单", Toast.LENGTH_SHORT).show()
                                    navController.navigate(Routes.config(cloned.id))
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

private val RadiusCard = 14.dp

private fun com.pcassemble.app.data.ValidatePartIn.toOrderPartIn() =
    com.pcassemble.app.data.OrderPartIn(
        part_id = part_id, type = type, name = name,
        price = price, power_consumption = power_consumption, specs = specs,
    )
