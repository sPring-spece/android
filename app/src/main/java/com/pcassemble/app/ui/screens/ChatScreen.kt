package com.pcassemble.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.MessageOut
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.PrimaryButton
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.viewmodel.MessagesViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel

/** 会话详情 — 与某位技术员的双向消息。 */
@Composable
fun ChatScreen(navController: NavHostController, conversationId: Int) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: MessagesViewModel = appViewModel { MessagesViewModel(repo) }
    val messages by vm.messages.collectAsState()
    var input by remember { mutableStateOf("") }

    LaunchedEffect(conversationId) {
        vm.loadMessages(conversationId)
        vm.markRead(conversationId)
    }

    Scaffold(
        topBar = { AppTopBar(title = "对话", onBack = { navController.popBackStack() }) },
        bottomBar = {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(Sp.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("输入消息…") },
                    modifier = Modifier.weight(1f),
                    maxLines = 3,
                )
                Spacer(Modifier.width(Sp.sm))
                PrimaryButton(
                    text = "发送",
                    enabled = input.isNotBlank(),
                    onClick = {
                        val text = input.trim()
                        if (text.isNotEmpty()) {
                            vm.send(conversationId, text) { input = "" }
                        }
                    },
                    modifier = Modifier.width(88.dp),
                )
            }
        },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(Sp.md),
            verticalArrangement = Arrangement.spacedBy(Sp.sm),
        ) {
            items(messages, key = { it.id }) { message ->
                MessageBubble(message)
            }
        }
    }
}

@Composable
private fun MessageBubble(message: MessageOut) {
    // App 为 C 端，sender_type == "user" 即自己发的消息
    val isMine = message.sender_type == "user"
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isMine) {
                    MaterialTheme.palette.brandSoft
                } else {
                    MaterialTheme.palette.surface
                }
            ),
        ) {
            Text(
                message.content,
                Modifier.padding(Sp.md),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.palette.text,
                fontWeight = if (isMine) FontWeight.Medium else FontWeight.Normal,
            )
        }
    }
}
