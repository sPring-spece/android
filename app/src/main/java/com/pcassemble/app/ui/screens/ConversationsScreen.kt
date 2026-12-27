package com.pcassemble.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Badge
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.ConversationOut
import com.pcassemble.app.ui.components.AppCard
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.EmptyState
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.viewmodel.MessagesViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel

/** 我的消息 — 会话列表（用户 ↔ 技术员）。 */
@Composable
fun ConversationsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: MessagesViewModel = appViewModel { MessagesViewModel(repo) }
    val conversations by vm.conversations.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

    LaunchedEffect(Unit) { vm.loadConversations() }

    Scaffold(
        topBar = { AppTopBar(title = "我的消息", onBack = { navController.popBackStack() }) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                loading && conversations.isEmpty() ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center), color = MaterialTheme.palette.brand)

                error != null && conversations.isEmpty() ->
                    EmptyState("出错了", error, Modifier.align(Alignment.Center))

                conversations.isEmpty() ->
                    EmptyState(
                        "暂无消息",
                        "可在装机进度页联系技术员",
                        Modifier.align(Alignment.Center),
                    )

                else -> LazyColumn(
                    contentPadding = PaddingValues(Sp.lg),
                    verticalArrangement = Arrangement.spacedBy(Sp.sm),
                ) {
                    items(conversations, key = { it.id }) { conversation ->
                        ConversationRow(conversation) {
                            navController.navigate(Routes.chat(conversation.id))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(conversation: ConversationOut, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(
            Modifier.padding(Sp.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    conversation.peer_name,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.palette.text,
                )
                Text(
                    conversation.last_message ?: "（暂无消息）",
                    maxLines = 1,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.palette.textMuted,
                )
            }
            if (conversation.unread_count > 0) {
                Badge(containerColor = MaterialTheme.palette.price) { Text(conversation.unread_count.toString()) }
            }
        }
    }
}
