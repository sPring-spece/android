package com.pcassemble.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.ConfigOut
import com.pcassemble.app.ui.components.AppAsyncImage
import com.pcassemble.app.ui.components.Chip
import com.pcassemble.app.ui.components.EmptyState
import com.pcassemble.app.ui.components.LevelTag
import com.pcassemble.app.ui.components.SectionTitle
import com.pcassemble.app.ui.components.Skeleton
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.viewmodel.HomeViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel
import com.pcassemble.app.util.money

private val LEVELS = listOf(
    null to "全部",
    "entry" to "入门",
    "mainstream" to "主流",
    "high" to "高端",
    "flagship" to "发烧",
)

/**
 * 首页 —— 方案发现。
 *
 * 品牌头 + 价位段筛选 chips + 官方装机方案流（大图卡片：标题/价格/件数/档位）。
 * 配机入口（DIY 组装 / 智能配机）已收敛到「配机」tab，这里不再重复放两个大卡。
 */
@Composable
fun HomeScreen(navController: NavHostController, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: HomeViewModel = appViewModel { HomeViewModel(repo) }
    val configs by vm.configs.collectAsState()
    val selectedLevel by vm.selectedLevel.collectAsState()
    val loading by vm.loading.collectAsState()

    Scaffold(modifier = modifier) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.palette.canvas),
            contentPadding = PaddingValues(bottom = Sp.xl),
            verticalArrangement = Arrangement.spacedBy(Sp.sm),
        ) {
            // 品牌头
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.palette.surface)
                        .padding(horizontal = Sp.lg, vertical = Sp.lg),
                ) {
                    Text(
                        "电脑装机助手",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.palette.text,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "真实硬件 · 兼容校核 · 一键配机",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.palette.textMuted,
                    )
                }
            }

            // 价位段筛选 chips + 方案标题
            item {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Sp.lg, vertical = Sp.xs),
                ) {
                    SectionTitle("装机方案", trailing = {
                        Text(
                            "${configs.size} 套",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.palette.textFaint,
                        )
                    })
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(Sp.sm),
                    ) {
                        LEVELS.forEach { (level, label) ->
                            Chip(
                                label = label,
                                selected = selectedLevel == level,
                                onClick = { vm.selectLevel(level) },
                            )
                        }
                    }
                }
            }

            if (loading && configs.isEmpty()) {
                items(3) { index ->
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Sp.lg, vertical = Sp.xs),
                    ) {
                        Skeleton(Modifier.fillMaxWidth(), height = 180)
                        Spacer(Modifier.height(Sp.sm))
                        Skeleton(Modifier.fillMaxWidth(0.6f), height = 16)
                    }
                }
            } else if (configs.isEmpty()) {
                item { EmptyState("暂无方案", "换个价位段试试") }
            } else {
                items(configs, key = { it.id }) { config ->
                    ConfigCard(
                        config = config,
                        onClick = { navController.navigate(Routes.config(config.id)) },
                    )
                }
            }
        }
    }
}

/** 方案卡片：大幅图片 + 底部渐变覆盖信息层（标题 / 价格 / 档位 / 件数·销量） */
@Composable
fun ConfigCard(config: ConfigOut, onClick: () -> Unit) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.palette.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Sp.lg, vertical = Sp.xs)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Box {
            if (config.image != null) {
                AppAsyncImage(
                    model = repo.imageUrl(config.image),
                    contentDescription = config.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(MaterialTheme.palette.surfaceAlt),
                )
            } else {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.palette.brandGradientStart,
                                    MaterialTheme.palette.brandGradientEnd,
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        config.name,
                        color = MaterialTheme.palette.onImage,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(Sp.lg),
                    )
                }
            }

            // 底部渐变信息层
            Column {
                Spacer(Modifier.height(140.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    androidx.compose.ui.graphics.Color.Transparent,
                                    MaterialTheme.palette.imageScrim,
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Column {
                        Text(
                            config.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.palette.onImage,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                money(config.price),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.palette.onImage,
                            )
                            Spacer(Modifier.width(Sp.sm))
                            LevelTag(config.level)
                            Spacer(Modifier.weight(1f))
                            Text(
                                "${config.parts.size} 件 · 销量 ${config.sales}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.palette.onImage.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }
        }
    }
}
