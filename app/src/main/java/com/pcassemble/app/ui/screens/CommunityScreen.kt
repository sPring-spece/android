package com.pcassemble.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.PostOut
import com.pcassemble.app.ui.components.AppCard
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.EmptyState
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.viewmodel.CommunityViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel

/** 装机社区：搜索框 + 帖子流（点击进详情），右上角发帖入口。 */
@Composable
fun CommunityScreen(navController: NavHostController, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: CommunityViewModel = appViewModel { CommunityViewModel(repo) }
    val posts by vm.posts.collectAsState()
    var keyword by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.loadPosts() }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "装机社区",
                actions = {
                    IconButton(onClick = { navController.navigate(Routes.NEW_POST) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "发帖", tint = MaterialTheme.palette.brand)
                    }
                },
            )
        },
        modifier = modifier,
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = keyword,
                onValueChange = {
                    keyword = it
                    vm.loadPosts(it.ifBlank { null })
                },
                placeholder = { Text("搜索帖子标题") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Sp.lg, vertical = Sp.sm),
            )
            if (posts.isEmpty()) {
                EmptyState(
                    title = "暂无帖子",
                    description = "点击右上角发帖，分享你的装机配置",
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(Sp.lg),
                    verticalArrangement = Arrangement.spacedBy(Sp.md),
                ) {
                    items(posts, key = { it.id }) { post ->
                        PostCard(post) { navController.navigate(Routes.post(post.id)) }
                    }
                }
            }
        }
    }
}

@Composable
fun PostCard(post: PostOut, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Column(Modifier.padding(Sp.lg)) {
            Text(
                post.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.palette.text,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(Sp.xs))
            Text(
                post.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.palette.textMuted,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(Sp.sm))
            Text(
                "${post.author_nickname ?: "匿名"} · ${post.create_time} · 浏览 ${post.view_count} · ${post.comments.size} 评论",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.palette.textFaint,
            )
        }
    }
}
