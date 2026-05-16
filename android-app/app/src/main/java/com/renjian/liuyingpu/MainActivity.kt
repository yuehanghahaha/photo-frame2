package com.renjian.liuyingpu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.renjian.liuyingpu.ui.screen.LiuyingpuApp
import com.renjian.liuyingpu.ui.theme.LiuyingpuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LiuyingpuTheme {
                LiuyingpuApp()
            }
        }
    }
}
