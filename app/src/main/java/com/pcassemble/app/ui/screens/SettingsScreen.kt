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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.Network
import com.pcassemble.app.data.PinStore
import com.pcassemble.app.ui.components.AppCard
import com.pcassemble.app.ui.components.AppTopBar
import com.pcassemble.app.ui.components.PrimaryButton
import com.pcassemble.app.ui.components.SecondaryButton
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** 服务器地址设置页：电脑 IP 变化时在这里改地址，无需重装 App；附手势密码（6 位 PIN）开关。 */
@Composable
fun SettingsScreen(navController: NavHostController) {
    val context = LocalContext.current
    val repo = (context.applicationContext as PcAssembleApp).repository
    val currentUrl by repo.serverUrl.collectAsState()
    val scope = rememberCoroutineScope()

    var input by remember { mutableStateOf("") }
    var testing by remember { mutableStateOf(false) }

    val pinStore = remember { PinStore(context) }
    var pinSet by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }

    LaunchedEffect(currentUrl) {
        if (input.isBlank()) input = currentUrl ?: ""
    }
    LaunchedEffect(Unit) { pinSet = pinStore.isPinSet() }

    Scaffold(
        topBar = { AppTopBar(title = "服务器设置", onBack = { navController.popBackStack() }) },
        containerColor = MaterialTheme.palette.canvas,
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Sp.lg)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Sp.md),
        ) {
            Text(
                "后端地址可在此修改。电脑 IP 变化或切换后端时，改完点保存即可，无需重新安装 App。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.palette.textMuted,
            )
            AppCard {
                Column(Modifier.padding(Sp.lg), verticalArrangement = Arrangement.spacedBy(Sp.xs)) {
                    Text("当前地址", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.palette.text)
                    Text(
                        currentUrl ?: "未设置",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.palette.brand,
                    )
                }
            }
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("服务器地址") },
                placeholder = { Text("http://192.168.1.101:8000/api/") },
                supportingText = { Text("可省略 http://，会自动补全；必须以 / 结尾") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            SecondaryButton(
                text = if (testing) "测试中…" else "测试连接",
                enabled = !testing,
                onClick = {
                    if (input.isBlank()) {
                        Toast.makeText(context, "请输入地址", Toast.LENGTH_SHORT).show()
                        return@SecondaryButton
                    }
                    val url = normalizeInput(input)
                    testing = true
                    scope.launch {
                        val ok = withContext(Dispatchers.IO) { Network.checkHealth(url) }
                        testing = false
                        Toast.makeText(
                            context,
                            if (ok) "连接成功 ✅" else "连接失败：请检查后端是否 --host 0.0.0.0 启动、手机与电脑同网络",
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                },
            )
            PrimaryButton(
                text = "保存并应用",
                onClick = {
                    if (input.isBlank()) {
                        Toast.makeText(context, "请输入地址", Toast.LENGTH_SHORT).show()
                        return@PrimaryButton
                    }
                    repo.reconfigureServer(normalizeInput(input))
                    Toast.makeText(context, "已保存，立即生效", Toast.LENGTH_SHORT).show()
                },
            )

            // ---------- 手势密码（6 位数字 PIN，默认关闭） ----------
            AppCard {
                Column(Modifier.padding(Sp.lg), verticalArrangement = Arrangement.spacedBy(Sp.sm)) {
                    Text("手势密码", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.palette.text)
                    Text(
                        if (pinSet) "已开启：每次启动 App 需输入 6 位数字" else "未开启（默认关闭）",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.palette.textMuted,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(Sp.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PrimaryButton(
                            text = if (pinSet) "修改手势密码" else "设置手势密码",
                            onClick = { showPinDialog = true },
                            modifier = Modifier.weight(1f),
                        )
                        if (pinSet) {
                            Spacer(Modifier.height(0.dp))
                            SecondaryButton(
                                text = "关闭",
                                onClick = {
                                    scope.launch {
                                        pinStore.clearPin()
                                        pinSet = false
                                        Toast.makeText(context, "手势密码已关闭", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = {
                showPinDialog = false
                pinInput = ""
            },
            title = { Text("设置 6 位手势密码") },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { text ->
                        if (text.length <= PinStore.PIN_LENGTH && text.all { it.isDigit() }) {
                            pinInput = text
                        }
                    },
                    label = { Text("6 位数字") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                )
            },
            confirmButton = {
                TextButton(
                    enabled = pinInput.length == PinStore.PIN_LENGTH,
                    onClick = {
                        scope.launch {
                            pinStore.setPin(pinInput)
                            pinSet = true
                            showPinDialog = false
                            pinInput = ""
                            Toast.makeText(context, "手势密码已启用，下次启动生效", Toast.LENGTH_SHORT).show()
                        }
                    },
                ) {
                    Text("确认")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPinDialog = false
                        pinInput = ""
                    }
                ) {
                    Text("取消")
                }
            },
        )
    }
}

/** 用户输入规范化：补 http:// 前缀与结尾斜杠 */
private fun normalizeInput(raw: String): String {
    var url = raw.trim()
    if (!url.contains("://")) url = "http://$url"
    return Network.normalizeBaseUrl(url)
}
