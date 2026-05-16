package com.renjian.liuyingpu.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renjian.liuyingpu.network.CommunityPostSummary
import com.renjian.liuyingpu.network.LearningArticleSummary
import com.renjian.liuyingpu.network.UserProfileSummary

@Composable
fun CommunityAuthorProfileScreen(
    author: UserProfileSummary,
    authorPosts: List<CommunityPostSummary>,
    authorArticles: List<LearningArticleSummary>,
    onBack: () -> Unit,
    onFollow: () -> Unit,
    onForceUpgrade: () -> Unit
) {
    Text(author.nickname.ifBlank { "作者主页" }, style = MaterialTheme.typography.headlineMedium)
    Text(author.bio.ifBlank { "这个作者还没有填写简介" }, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) {
            Text("返回")
        }
        Button(onClick = onFollow) {
            Text("关注")
        }
        Button(onClick = onForceUpgrade) {
            Text("原力升级")
        }
    }
    Spacer(Modifier.height(12.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("原力 ${author.forceLevel} 级 · 原力点 ${author.forcePoints}", color = MaterialTheme.colorScheme.primary)
                    Text("关注 ${author.followingCount} · 粉丝 ${author.followerCount}")
                    Text("帖子 ${author.postCount} · 互学 ${author.learningArticleCount} · 会员 ${author.membershipLevel}")
                }
            }
        }
        item {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("最近帖子", style = MaterialTheme.typography.titleMedium)
                    if (authorPosts.isEmpty()) {
                        Text("暂无帖子", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
                    } else {
                        authorPosts.take(6).forEach { item ->
                            Text(item.content.ifBlank { "今日拍到" }, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
                        }
                    }
                }
            }
        }
        item {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("互学内容", style = MaterialTheme.typography.titleMedium)
                    if (authorArticles.isEmpty()) {
                        Text("暂无互学内容", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
                    } else {
                        authorArticles.take(6).forEach { item ->
                            Text(item.title, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
                        }
                    }
                }
            }
        }
    }
}
