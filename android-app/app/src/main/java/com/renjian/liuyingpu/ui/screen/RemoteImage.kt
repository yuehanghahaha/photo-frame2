package com.renjian.liuyingpu.ui.screen

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

@Composable
fun RemoteImage(
    url: String,
    modifier: Modifier = Modifier,
    description: String = "图片"
) {
    var state by remember(url) { mutableStateOf<RemoteImageState>(RemoteImageState.Loading) }

    LaunchedEffect(url) {
        state = withContext(Dispatchers.IO) {
            runCatching {
                val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 12000
                }
                connection.inputStream.use { input ->
                    BitmapFactory.decodeStream(input)?.asImageBitmap()
                        ?: error("无法解码图片")
                }
            }.fold(
                onSuccess = { RemoteImageState.Success(it) },
                onFailure = { RemoteImageState.Failed(it.localizedMessage ?: "图片加载失败") }
            )
        }
    }

    when (val current = state) {
        is RemoteImageState.Success -> Image(
            bitmap = current.bitmap,
            contentDescription = description,
            modifier = modifier,
            contentScale = ContentScale.Crop
        )
        RemoteImageState.Loading -> RemoteImagePlaceholder("图片加载中", modifier)
        is RemoteImageState.Failed -> RemoteImagePlaceholder(current.message, modifier)
    }
}

@Composable
private fun RemoteImagePlaceholder(text: String, modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = MaterialTheme.colorScheme.onSecondaryContainer)
    }
}

private sealed interface RemoteImageState {
    data object Loading : RemoteImageState
    data class Success(val bitmap: androidx.compose.ui.graphics.ImageBitmap) : RemoteImageState
    data class Failed(val message: String) : RemoteImageState
}
