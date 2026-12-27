package com.pcassemble.app.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.ui.components.AppCard
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.EmptyState
import com.pcassemble.app.ui.components.LevelTag
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.viewmodel.MineViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel
import com.pcassemble.app.util.levelLabel
import com.pcassemble.app.util.money

/** 我的收藏：收藏过的方案列表，点击进入方案详情。 */
@Composable
fun FavoritesScreen(navController: NavHostController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: MineViewModel = appViewModel { MineViewModel(repo) }
    val favorites by vm.favorites.collectAsState()

    LaunchedEffect(Unit) { vm.loadFavorites() }

    Scaffold(
        topBar = { AppTopBar(title = "我的收藏", onBack = { navController.popBackStack() }) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        if (favorites.isEmpty()) {
            EmptyState(
                title = "暂无收藏",
                description = "在方案详情页点「收藏」后，方案会出现在这里",
                modifier = Modifier.padding(padding),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(Sp.lg),
                verticalArrangement = Arrangement.spacedBy(Sp.md),
            ) {
                items(favorites, key = { it.id }) { fav ->
                    AppCard(onClick = { navController.navigate(Routes.config(fav.config.id)) }) {
                        Row(
                            Modifier.padding(Sp.lg),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = MaterialTheme.palette.price,
                                modifier = Modifier.padding(end = Sp.sm),
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    fav.config.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.palette.text,
                                )
                                Spacer(Modifier.height(Sp.xs))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    LevelTag(fav.config.level)
                                    Text(
                                        " · ${levelLabel(fav.config.level)} · ${fav.config.parts.size} 件配件",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.palette.textMuted,
                                    )
                                }
                            }
                            Text(
                                money(fav.config.price),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.palette.price,
                            )
                        }
                    }
                }
            }
        }
    }
}
