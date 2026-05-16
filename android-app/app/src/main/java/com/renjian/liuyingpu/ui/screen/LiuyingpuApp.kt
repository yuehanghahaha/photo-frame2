package com.renjian.liuyingpu.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.renjian.liuyingpu.BuildConfig
import com.renjian.liuyingpu.network.AuthTokenStore

private enum class MainTab(val label: String) {
    Frame("留影"),
    Community("社区"),
    Learning("互学"),
    Mine("我的")
}

@Composable
fun LiuyingpuApp() {
    var selectedTab by remember { mutableStateOf(MainTab.Frame) }
    val context = LocalContext.current
    val tokenStore = remember { AuthTokenStore(context) }
    var authenticated by remember { mutableStateOf(BuildConfig.DEV_BYPASS || tokenStore.accessToken().isNotBlank()) }

    if (!authenticated) {
        LoginScreen(
            tokenStore = tokenStore,
            onLoggedIn = { authenticated = true }
        )
        return
    }

    Scaffold(
        bottomBar = {
            NavigationBar {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Text(tab.label.take(1)) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(18.dp)
        ) {
            when (selectedTab) {
                MainTab.Frame -> FrameScreen(tokenStore)
                MainTab.Community -> CommunityScreen(tokenStore)
                MainTab.Learning -> LearningScreen(tokenStore)
                MainTab.Mine -> MineScreen(tokenStore) {
                    tokenStore.clear()
                    selectedTab = MainTab.Frame
                    authenticated = BuildConfig.DEV_BYPASS
                }
            }
        }
    }
}