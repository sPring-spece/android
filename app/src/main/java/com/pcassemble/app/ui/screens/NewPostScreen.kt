package com.pcassemble.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.PrimaryButton
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.viewmodel.CommunityViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel

/** 发帖：标题 + 内容，发布成功后跳转帖子详情。 */
@Composable
fun NewPostScreen(navController: NavHostController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: CommunityViewModel = appViewModel { CommunityViewModel(repo) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    Scaffold(
        topBar = { AppTopBar(title = "发帖", onBack = { navController.popBackStack() }) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Sp.lg),
            verticalArrangement = Arrangement.spacedBy(Sp.md),
        ) {
            OutlinedTextField(
                value = title, onValueChange = { title = it },
                label = { Text("标题") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = content, onValueChange = { content = it },
                label = { Text("内容") }, modifier = Modifier.fillMaxWidth().weight(1f),
            )
            PrimaryButton(
                text = "发布",
                onClick = {
                    if (title.isBlank() || content.isBlank()) {
                        Toast.makeText(context, "请填写标题和内容", Toast.LENGTH_SHORT).show()
                        return@PrimaryButton
                    }
                    vm.createPost(title, content) { post ->
                        Toast.makeText(context, "发布成功", Toast.LENGTH_SHORT).show()
                        navController.navigate(Routes.post(post.id)) {
                            popUpTo(Routes.MAIN)
                        }
                    }
                },
            )
        }
    }
}
