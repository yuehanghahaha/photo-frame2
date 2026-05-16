package com.renjian.liuyingpu.ui.screen

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.renjian.liuyingpu.network.CommunityPostSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityFeedScreen(
    posts: List<CommunityPostSummary>,
    newPostText: String,
    selectedImages: List<Uri>,
    publishing: Boolean,
    uploadProgress: Float,
    uploadText: String,
    stream: String,
    message: String,
    onPostTextChange: (String) -> Unit,
    onPickImages: () -> Unit,
    onPublish: () -> Unit,
    onChangeStream: (String) -> Unit,
    onOpenDetail: (CommunityPostSummary) -> Unit,
    onReport: (CommunityPostSummary) -> Unit,
    onLike: (CommunityPostSummary) -> Unit,
    onFavorite: (CommunityPostSummary) -> Unit
) {
    Text("社区", style = MaterialTheme.typography.headlineMedium)
    Text(message, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
    Spacer(Modifier.height(12.dp))
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("分享今日拍到", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = newPostText,
                onValueChange = onPostTextChange,
                label = { Text("写点今天拍到的内容") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(
                    enabled = !publishing,
                    onClick = onPickImages
                ) {
                    Text("选择图片")
                }
                Button(
                    enabled = !publishing && (newPostText.isNotBlank() || selectedImages.isNotEmpty()),
                    onClick = onPublish
                ) {
                    Text(if (publishing) "发布中" else "发布")
                }
                Text("支持文字和最多 9 张图片发布。", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
            }
        }
    }
    if (selectedImages.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(selectedImages, key = { it.toString() }) { uri ->
                Box(
                    modifier = Modifier
                        .width(84.dp)
                        .height(84.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(uri.lastPathSegment?.takeLast(8) ?: "图片", color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }
        Text("最多 9 张，单张图片最大 50MB。默认不上传原图，会员原图能力已预留。", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
    }
    if (publishing && uploadText.isNotBlank()) {
        Spacer(Modifier.height(8.dp))
        Text(uploadText, color = MaterialTheme.colorScheme.primary)
        LinearProgressIndicator(
            progress = { uploadProgress.coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth()
        )
    }
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = stream == "following", onClick = { onChangeStream("following") }, label = { Text("关注") })
        FilterChip(selected = stream == "topics", onClick = { onChangeStream("topics") }, label = { Text("主题活动") })
        FilterChip(selected = stream == "recommend", onClick = { onChangeStream("recommend") }, label = { Text("推荐") })
        FilterChip(selected = stream == "latest", onClick = { onChangeStream("latest") }, label = { Text("最新") })
    }
    Spacer(Modifier.height(12.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(posts, key = { it.id }) { post ->
            Card {
                Column(Modifier.padding(16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("作者 ${post.userId}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
                        TextButton(onClick = { onOpenDetail(post) }) {
                            Text("详情/评论")
                        }
                        TextButton(onClick = { onReport(post) }) {
                            Text("举报")
                        }
                    }
                    Text(post.content.ifBlank { "今日拍到" }, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("浏览 ${post.viewCount} · 点赞 ${post.likeCount} · 评论 ${post.commentCount}", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onLike(post) }) {
                            Text("点赞")
                        }
                        Button(onClick = { onFavorite(post) }) {
                            Text("收藏")
                        }
                    }
                }
            }
        }
    }
}
