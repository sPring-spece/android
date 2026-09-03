package com.pcassemble.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.ConfigOut
import com.pcassemble.app.ui.components.AppAsyncImage
import com.pcassemble.app.ui.components.EmptyState
import com.pcassemble.app.ui.components.LevelTag
import com.pcassemble.app.ui.components.NavEntryCard
import com.pcassemble.app.ui.components.SectionTitle
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.BrandBlue
import com.pcassemble.app.ui.theme.BrandTeal
import com.pcassemble.app.ui.viewmodel.HomeViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel
import com.pcassemble.app.util.money

private val LEVELS = listOf(null, "entry", "mainstream", "high", "flagship")

@OptIn(ExperimentalMaterial3Api::class)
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
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            // 品牌渐变头部
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF0A2B54), Color(0xFF1565C0), Color(0xFF00B0FF))),
                        ),
                ) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp)) {
                        Text("PC 装机助手", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("真实硬件 · 智能选配 · 一站式装机", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }

            // 功能入口（两个并排大卡）
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NavEntryCard(
                        icon = Icons.Filled.Build,
                        title = "DIY 组装",
                        subtitle = "从零挑配件",
                        iconTint = Color(0xFFFFFFFF),
                        background = listOf(Color(0xFF00897B), Color(0xFF00695C)),
                        onClick = { navController.navigate(Routes.BUILDER) },
                        modifier = Modifier.weight(1f),
                    )
                    NavEntryCard(
                        icon = Icons.Filled.AutoAwesome,
                        title = "预算配机",
                        subtitle = "报价自动生成",
                        iconTint = Color(0xFFFFFFFF),
                        background = listOf(Color(0xFF1565C0), Color(0xFF0D47A1)),
                        onClick = { navController.navigate(Routes.RECOMMEND) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 方案列表标题 + 价位筛选
            item {
                Column(Modifier.padding(horizontal = 16.dp)) {
                    SectionTitle("装机方案")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val labels = mapOf<String?, String>(null to "全部", "entry" to "入门", "mainstream" to "主流", "high" to "高端", "flagship" to "发烧")
                        LEVELS.forEach { level ->
                            FilterChip(
                                selected = selectedLevel == level,
                                onClick = { vm.selectLevel(level) },
                                label = { Text(labels[level] ?: level ?: "") },
                            )
                        }
                    }
                }
            }

            if (loading && configs.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (configs.isEmpty()) {
                item { EmptyState("暂无方案", "换个价位段试试") }
            }

            items(configs, key = { it.id }) { config ->
                ConfigCard(config = config, onClick = { navController.navigate(Routes.config(config.id)) })
            }
        }
    }
}

/** 方案卡片：大幅图片 + 底部渐变覆盖信息层，简洁高级 */
@Composable
fun ConfigCard(config: ConfigOut, onClick: () -> Unit) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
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
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
            } else {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Brush.linearGradient(listOf(BrandBlue, BrandTeal))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(config.name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(16.dp))
                }
            }

            // 底部渐变信息层
            Column {
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Column {
                        Text(config.name, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(money(config.price), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFFFFC107))
                            Spacer(Modifier.width(8.dp))
                            LevelTag(config.level)
                            Spacer(Modifier.weight(1f))
                            Text("${config.parts.size} 件 · 销量 ${config.sales}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }
    }
}
