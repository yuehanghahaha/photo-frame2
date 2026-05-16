package com.renjian.liuyingpu.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renjian.liuyingpu.network.AuthTokenStore
import com.renjian.liuyingpu.network.BackendClient
import com.renjian.liuyingpu.network.CommunityPostSummary
import com.renjian.liuyingpu.network.ExportRecordSummary
import com.renjian.liuyingpu.network.LearningArticleSummary
import com.renjian.liuyingpu.network.TemplateSummary
import com.renjian.liuyingpu.network.UserProfileSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class MinePayload(
    val profile: UserProfileSummary,
    val myPosts: List<CommunityPostSummary>,
    val favoritePosts: List<CommunityPostSummary>,
    val likedPosts: List<CommunityPostSummary>,
    val myLearningArticles: List<LearningArticleSummary>,
    val favoriteLearningArticles: List<LearningArticleSummary>,
    val favoriteTemplates: List<TemplateSummary>,
    val exportRecords: List<ExportRecordSummary>
)

@Composable
fun MineScreen(tokenStore: AuthTokenStore, onLogout: () -> Unit) {
    var profile by remember { mutableStateOf<UserProfileSummary?>(null) }
    var myPosts by remember { mutableStateOf<List<CommunityPostSummary>>(emptyList()) }
    var favoritePosts by remember { mutableStateOf<List<CommunityPostSummary>>(emptyList()) }
    var likedPosts by remember { mutableStateOf<List<CommunityPostSummary>>(emptyList()) }
    var myLearningArticles by remember { mutableStateOf<List<LearningArticleSummary>>(emptyList()) }
    var favoriteLearningArticles by remember { mutableStateOf<List<LearningArticleSummary>>(emptyList()) }
    var favoriteTemplates by remember { mutableStateOf<List<TemplateSummary>>(emptyList()) }
    var exportRecords by remember { mutableStateOf<List<ExportRecordSummary>>(emptyList()) }
    var message by remember { mutableStateOf("正在读取个人中心") }
    val client = remember { BackendClient(tokenProvider = tokenStore::accessToken) }

    LaunchedEffect(Unit) {
        val result = withContext(Dispatchers.IO) {
            runCatching {
                MinePayload(
                    profile = client.me(),
                    myPosts = client.myPosts(),
                    favoritePosts = client.myFavoritePosts(),
                    likedPosts = client.myLikedPosts(),
                    myLearningArticles = client.myLearningArticles(),
                    favoriteLearningArticles = client.myFavoriteLearningArticles(),
                    favoriteTemplates = client.myFavoriteTemplates(),
                    exportRecords = client.myExportRecords()
                )
            }
        }
        result.onSuccess {
            profile = it.profile
            myPosts = it.myPosts
            favoritePosts = it.favoritePosts
            likedPosts = it.likedPosts
            myLearningArticles = it.myLearningArticles
            favoriteLearningArticles = it.favoriteLearningArticles
            favoriteTemplates = it.favoriteTemplates
            exportRecords = it.exportRecords
            message = "会员 ${it.profile.membershipLevel} · 原力 ${it.profile.forceLevel} 级"
        }.onFailure {
            message = "个人中心加载失败：${it.localizedMessage ?: "请稍后重试"}"
        }
    }

    Text("我的", style = MaterialTheme.typography.headlineMedium)
    Text(message, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
    Spacer(Modifier.height(16.dp))
    profile?.let {
        Card {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(it.nickname, style = MaterialTheme.typography.titleLarge)
                Text("原力点 ${it.forcePoints}")
                Text("发布帖子 ${it.postCount} · 互学文章 ${it.learningArticleCount}")
                Text("关注 ${it.followingCount} · 粉丝 ${it.followerCount}")
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    MinePostSection("我发布的帖子", myPosts)
    Spacer(Modifier.height(10.dp))
    MinePostSection("我收藏的帖子", favoritePosts)
    Spacer(Modifier.height(10.dp))
    MinePostSection("我点赞过的帖子", likedPosts)
    Spacer(Modifier.height(10.dp))
    MineLearningSection("我的互学内容", myLearningArticles)
    Spacer(Modifier.height(10.dp))
    MineLearningSection("我收藏的互学", favoriteLearningArticles)
    Spacer(Modifier.height(10.dp))
    MineTemplateSection("我的模板收藏", favoriteTemplates)
    Spacer(Modifier.height(10.dp))
    MineExportRecordSection("我的导出记录", exportRecords)
    Spacer(Modifier.height(16.dp))
    Button(onClick = onLogout) {
        Text("退出登录")
    }
}

@Composable
private fun MinePostSection(title: String, posts: List<CommunityPostSummary>) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (posts.isEmpty()) {
                Text("暂无内容", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
            } else {
                posts.take(3).forEach { post ->
                    Text(post.content.ifBlank { "今日拍到" }, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
                }
            }
        }
    }
}

@Composable
private fun MineLearningSection(title: String, articles: List<LearningArticleSummary>) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (articles.isEmpty()) {
                Text("暂无内容", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
            } else {
                articles.take(3).forEach { article ->
                    Text(article.title, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
                }
            }
        }
    }
}

@Composable
private fun MineTemplateSection(title: String, templates: List<TemplateSummary>) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (templates.isEmpty()) {
                Text("暂无收藏模板", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
            } else {
                templates.take(3).forEach { template ->
                    Text("${template.name} · ${template.categoryCode.ifBlank { "未分类" }}", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f))
                }
            }
        }
    }
}

@Composable
private fun MineExportRecordSection(title: String, records: List<ExportRecordSummary>) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (records.isEmpty()) {
                Text("暂无导出记录", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.62f))
            } else {
                records.take(3).forEach { record ->
                    val status = if (record.success) "成功" else "失败"
                    Text(
                        "${record.outputFormat} · $status · ${record.batchIndex}/${record.batchSize} · ${record.durationMs}ms",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                    )
                }
            }
        }
    }
}
