package com.renjian.liuyingpu.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renjian.liuyingpu.network.AuthTokenStore
import com.renjian.liuyingpu.network.BackendClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
@Composable
fun LoginScreen(tokenStore: AuthTokenStore, onLoggedIn: () -> Unit) {
    var phone by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("验证码登录") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val backendClient = remember { BackendClient(tokenProvider = tokenStore::accessToken) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("人间留影铺", style = MaterialTheme.typography.headlineMedium)
        Text("正式环境使用验证码登录，开发环境可自动进入。", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.take(11) },
            label = { Text("手机号") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = code,
            onValueChange = { code = it.take(6) },
            label = { Text("验证码") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                enabled = !loading && phone.length == 11,
                onClick = {
                    scope.launch {
                        loading = true
                        message = withContext(Dispatchers.IO) {
                            runCatching {
                                val ttl = backendClient.sendSms(phone)
                                "验证码已发送，$ttl 秒内有效。开发期默认 123456。"
                            }.getOrElse { "发送失败：${it.localizedMessage ?: "请稍后重试"}" }
                        }
                        loading = false
                    }
                }
            ) {
                Text("发送验证码")
            }
            Button(
                enabled = !loading && phone.length == 11 && code.length >= 4,
                onClick = {
                    scope.launch {
                        loading = true
                        val result = withContext(Dispatchers.IO) {
                            runCatching { backendClient.login(phone, code) }
                        }
                        result.onSuccess { tokens ->
                            tokenStore.save(tokens.first, tokens.second)
                            onLoggedIn()
                        }.onFailure {
                            message = "登录失败：${it.localizedMessage ?: "请检查验证码"}"
                        }
                        loading = false
                    }
                }
            ) {
                Text("登录")
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(message, color = MaterialTheme.colorScheme.primary)
    }
}
