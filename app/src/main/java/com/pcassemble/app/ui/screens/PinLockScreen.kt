package com.pcassemble.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.pcassemble.app.PcAssembleApp
import com.pcassemble.app.data.PinStore
import com.pcassemble.app.ui.nav.Routes
import com.pcassemble.app.ui.theme.Sp
import com.pcassemble.app.ui.theme.palette
import kotlinx.coroutines.launch

/** 数字键盘布局（3×4）：空格位占位，⌫ 为退格。 */
private val KEYPAD = listOf(
    "1", "2", "3",
    "4", "5", "6",
    "7", "8", "9",
    "", "0", "⌫",
)

/**
 * 手势密码锁屏。
 *
 * <p>仅在用户主动设置 PIN 后出现（见 [PinStore.isPinSet]）。连续输错 [PinStore.MAX_FAILS] 次后
 * 锁定并只保留「退出登录」——因为 PIN 只是本地二次锁，真正的身份验证在服务端，
 * 忘记 PIN 的正确出口是重新登录而不是找回。
 */
@Composable
fun PinLockScreen(navController: NavHostController) {
    val context = LocalContext.current
    val app = context.applicationContext as PcAssembleApp
    val pinStore = remember { PinStore(context) }
    val scope = rememberCoroutineScope()

    var input by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var lockedOut by remember { mutableStateOf(false) }
    var verifying by remember { mutableStateOf(false) }

    fun submit(pin: String) {
        if (verifying) return
        verifying = true
        scope.launch {
            if (pinStore.verifyPin(pin)) {
                pinStore.resetFailures()
                navController.navigate(Routes.MAIN) {
                    popUpTo(Routes.PIN_LOCK) { inclusive = true }
                }
            } else {
                val fails = pinStore.recordFailure()
                input = ""
                if (fails >= PinStore.MAX_FAILS) {
                    lockedOut = true
                    error = "错误次数过多，请退出登录后重新登录"
                } else {
                    error = "手势密码错误，还可尝试 ${PinStore.MAX_FAILS - fails} 次"
                }
            }
            verifying = false
        }
    }

    fun press(key: String) {
        if (lockedOut || verifying) return
        when {
            key == "⌫" -> {
                input = input.dropLast(1)
                error = null
            }
            key.isEmpty() -> Unit
            input.length < PinStore.PIN_LENGTH -> {
                input += key
                error = null
                if (input.length == PinStore.PIN_LENGTH) submit(input)
            }
        }
    }

    Scaffold(containerColor = MaterialTheme.palette.canvas) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Sp.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                "⚡ 装机助手",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.palette.brand,
            )
            Spacer(Modifier.height(Sp.sm))
            Text(
                "请输入 6 位手势密码",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.palette.textMuted,
            )

            Spacer(Modifier.height(Sp.xxl))
            Row(horizontalArrangement = Arrangement.spacedBy(Sp.lg)) {
                repeat(PinStore.PIN_LENGTH) { index ->
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(
                                if (index < input.length) {
                                    MaterialTheme.palette.brand
                                } else {
                                    MaterialTheme.palette.surfaceAlt
                                }
                            )
                    )
                }
            }

            Spacer(Modifier.height(Sp.md))
            Text(
                text = error ?: " ",
                color = MaterialTheme.palette.danger,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(Sp.xl))
            if (lockedOut) {
                Button(
                    onClick = {
                        scope.launch {
                            app.repository.logout()
                            pinStore.clearPin()
                            navController.navigate(Routes.AUTH) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                ) {
                    Text("退出登录")
                }
            } else {
                KEYPAD.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        row.forEach { key ->
                            KeypadKey(key) { press(key) }
                        }
                    }
                    Spacer(Modifier.height(Sp.lg))
                }
            }
        }
    }
}

@Composable
private fun KeypadKey(label: String, onClick: () -> Unit) {
    if (label.isEmpty()) {
        Spacer(Modifier.size(72.dp))
        return
    }
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(MaterialTheme.palette.surface)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            fontSize = 26.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.palette.text,
        )
    }
}
