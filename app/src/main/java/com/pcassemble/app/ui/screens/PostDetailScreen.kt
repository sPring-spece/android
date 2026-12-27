package com.pcassemble.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.ui.components.AppCard
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.EmptyState
import com.pcassemble.app.ui.components.PrimaryButton
import com.pcassemble.app.ui.components.SectionTitle
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.viewmodel.CommunityViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel

/** 帖子详情：正文 + 评论区 + 评论输入。 */
@Composable
fun PostDetailScreen(navController: NavHostController, postId: Int) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: CommunityViewModel = appViewModel { CommunityViewModel(repo) }
    val post by vm.post.collectAsState()
    var comment by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.loadPost(postId) }
    val message by vm.message.collectAsState()
    LaunchedEffect(message) { message?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() } }
    val error by vm.error.collectAsState()
    LaunchedEffect(error) { error?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() } }

    Scaffold(
        topBar = { AppTopBar(title = "帖子详情", onBack = { navController.popBackStack() }) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        val p = post
        if (p == null) {
            EmptyState("加载中…", modifier = Modifier.padding(padding))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(Sp.lg)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Sp.md),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(Sp.xs)) {
                    Text(
                        p.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.palette.text,
                    )
                    Text(
                        "${p.author_nickname ?: "匿名"} · ${p.create_time} · 浏览 ${p.view_count}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.palette.textFaint,
                    )
                    Spacer(Modifier.height(Sp.xs))
                    Text(
                        p.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.palette.text,
                    )
                }
                HorizontalDivider(color = MaterialTheme.palette.border)
                SectionTitle("评论（${p.comments.size}）")
                p.comments.forEach { c ->
                    AppCard {
                        Column(Modifier.padding(Sp.md)) {
                            Text(
                                c.content,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.palette.text,
                            )
                            Spacer(Modifier.height(Sp.xs))
                            Text(
                                "${c.author_nickname ?: "匿名"} · ${c.create_time}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.palette.textFaint,
                            )
                        }
                    }
                }
                if (p.comments.isEmpty()) {
                    Text(
                        "暂无评论，来抢沙发",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.palette.textFaint,
                    )
                }
                HorizontalDivider(color = MaterialTheme.palette.border)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = comment, onValueChange = { comment = it },
                        placeholder = { Text("写下你的评论") },
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                    )
                    Spacer(Modifier.padding(start = Sp.sm))
                    PrimaryButton(
                        text = "发送",
                        onClick = {
                            if (comment.isBlank()) return@PrimaryButton
                            vm.comment(postId, comment)
                            comment = ""
                        },
                        modifier = Modifier.padding(start = Sp.sm),
                    )
                }
            }
        }
    }
}
