package com.pcassemble.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.ui.components.AppCard
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.EmptyState
import com.pcassemble.app.ui.components.PrimaryButton
import com.pcassemble.app.ui.components.SectionTitle
import com.pcassemble.app.ui.components.StatusPill
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import com.pcassemble.app.ui.viewmodel.MineViewModel
import com.pcassemble.app.ui.viewmodel.appViewModel

/** 在线咨询：提交表单 + 我的咨询记录（待处理/已回复）。 */
@Composable
fun ConsultScreen(navController: NavHostController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val vm: MineViewModel = appViewModel { MineViewModel(repo) }
    val consults by vm.consults.collectAsState()
    var content by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { vm.loadConsults() }
    val error by vm.error.collectAsState()
    LaunchedEffect(error) { error?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() } }

    Scaffold(
        topBar = { AppTopBar(title = "在线咨询", onBack = { navController.popBackStack() }) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(Sp.lg),
            verticalArrangement = Arrangement.spacedBy(Sp.md),
        ) {
            item {
                AppCard {
                    Column(Modifier.padding(Sp.lg), verticalArrangement = Arrangement.spacedBy(Sp.sm)) {
                        Text(
                            "提交装机咨询，工程师会尽快回复",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.palette.text,
                        )
                        OutlinedTextField(
                            value = content, onValueChange = { content = it },
                            label = { Text("咨询内容") }, modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = contact, onValueChange = { contact = it },
                            label = { Text("联系方式（选填）") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = date, onValueChange = { date = it },
                            label = { Text("预约日期（选填，如 2026-09-01）") }, singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        PrimaryButton(
                            text = "提交咨询",
                            onClick = {
                                if (content.isBlank()) {
                                    Toast.makeText(context, "请输入咨询内容", Toast.LENGTH_SHORT).show()
                                    return@PrimaryButton
                                }
                                vm.submitConsult(content, contact, date) {
                                    Toast.makeText(context, "提交成功", Toast.LENGTH_SHORT).show()
                                    content = ""; contact = ""; date = ""
                                }
                            },
                        )
                    }
                }
            }
            item { SectionTitle("我的咨询记录") }
            if (consults.isEmpty()) {
                item { EmptyState("暂无咨询记录", "填写上方表单提交你的第一个问题") }
            }
            items(consults, key = { it.id }) { c ->
                AppCard {
                    Column(Modifier.padding(Sp.lg), verticalArrangement = Arrangement.spacedBy(Sp.xs)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                c.create_time,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.palette.textFaint,
                                modifier = Modifier.weight(1f),
                            )
                            if (c.status == "handled") {
                                StatusPill("已回复", MaterialTheme.palette.success)
                            } else {
                                StatusPill("待处理", MaterialTheme.palette.warning)
                            }
                        }
                        Text(
                            c.content,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.palette.text,
                        )
                        if (c.status == "handled") {
                            Text(
                                "工程师回复：${c.reply ?: ""}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.palette.brand,
                            )
                        }
                    }
                }
            }
        }
    }
}
