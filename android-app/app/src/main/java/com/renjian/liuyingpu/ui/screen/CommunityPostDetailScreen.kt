package com.renjian.liuyingpu.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renjian.liuyingpu.network.CommunityCommentSummary
import com.renjian.liuyingpu.network.CommunityPostDetail
import com.renjian.liuyingpu.network.CommunityPostSummary

@Composable
fun CommunityPostDetailScreen(
    post: CommunityPostSummary,
    detail: CommunityPostDetail?,
    comments: List<CommunityCommentSummary>,
    commentText: String,
    onCommentChange: (String) -> Unit,
    onBack: () -> Unit,
    onOpenAuthor: () -> Unit,
    onFollowAuthor: () -> Unit,
    onReport: () -> Unit,
    onSendComment: () -> Unit
) {
    Text("帖子详情", style = MaterialTheme.typography.headlineMedium)
    Text("浏览 ${post.viewCount} · 点赞 ${post.likeCount} · 评论 ${comments.size}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) {
            Text("返回社区")
        }
        TextButton(onClick = onOpenAuthor) {
            Text("作者主页")
        }
        TextButton(onClick = onFollowAuthor) {
            Text("关注作者")
        }
        TextButton(onClick = onReport) {
            Text("举报")
        }
    }
    Spacer(Modifier.height(12.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text((detail?.post ?: post).content.ifBlank { "今日拍到" }, style = MaterialTheme.typography.titleMedium)
                    Text("媒体 ${detail?.media?.size ?: 0} 张", color = MaterialTheme.colorScheme.primary)
                    detail?.media?.take(6)?.forEachIndexed { index, media ->
                        val url = media.thumbnailUrl.ifBlank { media.url }
                        if (url.isNotBlank()) {
                            RemoteImage(
                                url = url,
                                description = "帖子媒体 ${index + 1}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                            )
                        } else {
                            Text("媒体 ${index + 1}: ${media.mediaType}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
                        }
                    }
                }
            }
        }
        item {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("评论", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = commentText,
                        onValueChange = onCommentChange,
                        label = { Text("写评论") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2
                    )
                    Button(enabled = commentText.isNotBlank(), onClick = onSendComment) {
                        Text("发送")
                    }
                }
            }
        }
        items(comments, key = { it.id }) { comment ->
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("用户 ${comment.userId}", style = MaterialTheme.typography.titleSmall)
                    Text(comment.content, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
                    Text("点赞 ${comment.likeCount}", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
