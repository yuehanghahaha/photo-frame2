package com.renjian.liuyingpu.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.renjian.liuyingpu.network.AuthTokenStore
import com.renjian.liuyingpu.network.BackendClient
import com.renjian.liuyingpu.network.LearningArticleDetail
import com.renjian.liuyingpu.network.LearningArticleSummary
import com.renjian.liuyingpu.network.LearningCategorySummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class LearningMode(val label: String) {
    Recommended("推荐"),
    Hot("热门榜")
}

private enum class LearningRoute {
    List,
    Detail
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearningScreen(tokenStore: AuthTokenStore) {
    var categories by remember { mutableStateOf<List<LearningCategorySummary>>(emptyList()) }
    var articles by remember { mutableStateOf<List<LearningArticleSummary>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var mode by remember { mutableStateOf(LearningMode.Recommended) }
    var route by remember { mutableStateOf(LearningRoute.List) }
    var detail by remember { mutableStateOf<LearningArticleDetail?>(null) }
    var submissionOpen by remember { mutableStateOf(false) }
    var submissionTitle by remember { mutableStateOf("") }
    var submissionSummary by remember { mutableStateOf("") }
    var submissionContent by remember { mutableStateOf("") }
    var submissionCategoryId by remember { mutableStateOf<Long?>(null) }
    var message by remember { mutableStateOf("摄影学习资料") }
    val scope = rememberCoroutineScope()
    val client = remember { BackendClient(tokenProvider = tokenStore::accessToken) }

    fun reloadLearning(
        nextMode: LearningMode = mode,
        nextCategory: String? = selectedCategory,
        nextMessage: String? = null
    ) {
        mode = nextMode
        selectedCategory = nextCategory
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val nextArticles = when (nextMode) {
                        LearningMode.Hot -> client.hotLearningArticles()
                        LearningMode.Recommended -> client.learningArticles(nextCategory)
                    }
                    client.learningCategories() to nextArticles
                }
            }
            result.onSuccess {
                categories = it.first
                articles = it.second
                val modeLabel = nextMode.label
                message = nextMessage ?: "$modeLabel · 分类 ${categories.size} 个 · 文章 ${articles.size} 篇"
            }.onFailure {
                message = "互学加载失败：${it.localizedMessage ?: "请稍后重试"}"
            }
        }
    }

    fun openDetail(article: LearningArticleSummary) {
        route = LearningRoute.Detail
        detail = null
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { client.learningArticleDetail(article.id) }
            }
            result.onSuccess {
                detail = it
                message = "已打开《${it.title}》"
            }.onFailure {
                route = LearningRoute.List
                message = "文章详情加载失败：${it.localizedMessage ?: "请稍后重试"}"
            }
        }
    }

    LaunchedEffect(Unit) {
        val result = withContext(Dispatchers.IO) {
            runCatching { client.learningCategories() to client.learningArticles() }
        }
        result.onSuccess {
            categories = it.first
            articles = it.second
            message = "推荐 · 分类 ${categories.size} 个 · 文章 ${articles.size} 篇"
        }.onFailure {
            message = "互学加载失败：${it.localizedMessage ?: "请稍后重试"}"
        }
    }

    when (route) {
        LearningRoute.Detail -> {
            val article = detail
            if (article == null) {
                Text("文章加载中", style = MaterialTheme.typography.headlineMedium)
                Text(message, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
            } else {
                LearningArticleDetailScreen(
                    article = article,
                    onBack = {
                        route = LearningRoute.List
                        detail = null
                    },
                    onLike = {
                        scope.launch {
                            val result = withContext(Dispatchers.IO) { runCatching { client.likeLearningArticle(article.id) } }
                            result.onSuccess {
                                detail = client.learningArticleDetail(article.id)
                                reloadLearning(nextMessage = "已点赞《${article.title}》")
                            }.onFailure {
                                message = "点赞失败：${it.localizedMessage ?: "请稍后重试"}"
                            }
                        }
                    },
                    onFavorite = {
                        scope.launch {
                            val result = withContext(Dispatchers.IO) { runCatching { client.favoriteLearningArticle(article.id) } }
                            result.onSuccess {
                                detail = client.learningArticleDetail(article.id)
                                reloadLearning(nextMessage = "已收藏《${article.title}》")
                            }.onFailure {
                                message = "收藏失败：${it.localizedMessage ?: "请稍后重试"}"
                            }
                        }
                    }
                )
            }
        }

        LearningRoute.List -> LearningListScreen(
            categories = categories,
            articles = articles,
            selectedCategory = selectedCategory,
            mode = mode,
            message = message,
            onModeChange = { reloadLearning(it, selectedCategory) },
            onCategoryChange = { category ->
                reloadLearning(LearningMode.Recommended, category)
            },
            onOpenDetail = { openDetail(it) },
            onLike = { article ->
                scope.launch {
                    val result = withContext(Dispatchers.IO) { runCatching { client.likeLearningArticle(article.id) } }
                    result.onSuccess { reloadLearning(nextMessage = "已点赞《${article.title}》") }
                        .onFailure { message = "点赞失败：${it.localizedMessage ?: "请稍后重试"}" }
                }
            },
            onFavorite = { article ->
                scope.launch {
                    val result = withContext(Dispatchers.IO) { runCatching { client.favoriteLearningArticle(article.id) } }
                    result.onSuccess { reloadLearning(nextMessage = "已收藏《${article.title}》") }
                        .onFailure { message = "收藏失败：${it.localizedMessage ?: "请稍后重试"}" }
                }
            },
            submissionOpen = submissionOpen,
            submissionTitle = submissionTitle,
            submissionSummary = submissionSummary,
            submissionContent = submissionContent,
            submissionCategoryId = submissionCategoryId ?: categories.firstOrNull()?.id,
            onToggleSubmission = {
                submissionOpen = !submissionOpen
                if (submissionCategoryId == null) {
                    submissionCategoryId = categories.firstOrNull()?.id
                }
            },
            onSubmissionTitleChange = { submissionTitle = it.take(120) },
            onSubmissionSummaryChange = { submissionSummary = it.take(300) },
            onSubmissionContentChange = { submissionContent = it.take(5000) },
            onSubmissionCategoryChange = { submissionCategoryId = it },
            onSubmitArticle = {
                val categoryId = submissionCategoryId ?: categories.firstOrNull()?.id
                if (categoryId == null) {
                    message = "请先等待分类加载完成"
                } else {
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            runCatching {
                                client.submitLearningArticle(
                                    categoryId = categoryId,
                                    title = submissionTitle.trim(),
                                    summary = submissionSummary.trim(),
                                    content = submissionContent.trim(),
                                    estimatedMinutes = null
                                )
                            }
                        }
                        result.onSuccess {
                            submissionOpen = false
                            submissionTitle = ""
                            submissionSummary = ""
                            submissionContent = ""
                            message = "投稿已提交，等待后台审核"
                        }.onFailure {
                            message = "投稿失败：${it.localizedMessage ?: "请稍后重试"}"
                        }
                    }
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LearningListScreen(
    categories: List<LearningCategorySummary>,
    articles: List<LearningArticleSummary>,
    selectedCategory: String?,
    mode: LearningMode,
    message: String,
    onModeChange: (LearningMode) -> Unit,
    onCategoryChange: (String?) -> Unit,
    onOpenDetail: (LearningArticleSummary) -> Unit,
    onLike: (LearningArticleSummary) -> Unit,
    onFavorite: (LearningArticleSummary) -> Unit,
    submissionOpen: Boolean,
    submissionTitle: String,
    submissionSummary: String,
    submissionContent: String,
    submissionCategoryId: Long?,
    onToggleSubmission: () -> Unit,
    onSubmissionTitleChange: (String) -> Unit,
    onSubmissionSummaryChange: (String) -> Unit,
    onSubmissionContentChange: (String) -> Unit,
    onSubmissionCategoryChange: (Long) -> Unit,
    onSubmitArticle: () -> Unit
) {
    Text("互学", style = MaterialTheme.typography.headlineMedium)
    Text(message, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        LearningMode.entries.forEach { item ->
            FilterChip(
                selected = mode == item,
                onClick = { onModeChange(item) },
                label = { Text(item.label) }
            )
        }
        FilterChip(
            selected = submissionOpen,
            onClick = onToggleSubmission,
            label = { Text("我要投稿") }
        )
    }
    if (submissionOpen) {
        Spacer(Modifier.height(12.dp))
        LearningSubmissionCard(
            categories = categories,
            title = submissionTitle,
            summary = submissionSummary,
            content = submissionContent,
            categoryId = submissionCategoryId,
            onTitleChange = onSubmissionTitleChange,
            onSummaryChange = onSubmissionSummaryChange,
            onContentChange = onSubmissionContentChange,
            onCategoryChange = onSubmissionCategoryChange,
            onSubmit = onSubmitArticle
        )
    }
    Spacer(Modifier.height(12.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategoryChange(null) },
                label = { Text("全部") }
            )
        }
        items(categories, key = { it.id }) { category ->
            FilterChip(
                selected = selectedCategory == category.code,
                onClick = { onCategoryChange(category.code) },
                label = { Text(category.name) }
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(articles, key = { it.id }) { article ->
            Card {
                Column(Modifier.padding(16.dp)) {
                    Text(article.title, style = MaterialTheme.typography.titleMedium)
                    Text(article.summary, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
                    Spacer(Modifier.height(8.dp))
                    Text("浏览 ${article.viewCount} · 点赞 ${article.likeCount} · 收藏 ${article.favoriteCount}", color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onOpenDetail(article) }) {
                            Text("详情")
                        }
                        Button(onClick = { onLike(article) }) {
                            Text("点赞")
                        }
                        Button(onClick = { onFavorite(article) }) {
                            Text("收藏")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LearningSubmissionCard(
    categories: List<LearningCategorySummary>,
    title: String,
    summary: String,
    content: String,
    categoryId: Long?,
    onTitleChange: (String) -> Unit,
    onSummaryChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onCategoryChange: (Long) -> Unit,
    onSubmit: () -> Unit
) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("精英用户投稿", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories, key = { it.id }) { category ->
                    FilterChip(
                        selected = categoryId == category.id,
                        onClick = { onCategoryChange(category.id) },
                        label = { Text(category.name) }
                    )
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("标题") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = summary,
                onValueChange = onSummaryChange,
                label = { Text("摘要") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            OutlinedTextField(
                value = content,
                onValueChange = onContentChange,
                label = { Text("正文 Markdown") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 5
            )
            Button(
                enabled = title.isNotBlank() && content.isNotBlank() && categoryId != null,
                onClick = onSubmit
            ) {
                Text("提交审核")
            }
        }
    }
}

@Composable
private fun LearningArticleDetailScreen(
    article: LearningArticleDetail,
    onBack: () -> Unit,
    onLike: () -> Unit,
    onFavorite: () -> Unit
) {
    Text(article.title, style = MaterialTheme.typography.headlineMedium)
    Text(article.summary, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TextButton(onClick = onBack) {
            Text("返回")
        }
        Button(onClick = onLike) {
            Text("点赞")
        }
        Button(onClick = onFavorite) {
            Text("收藏")
        }
    }
    Spacer(Modifier.height(12.dp))
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("难度 ${article.difficulty.ifBlank { "未设置" }} · 预计 ${article.estimatedMinutes} 分钟")
                    Text("浏览 ${article.viewCount} · 点赞 ${article.likeCount} · 收藏 ${article.favoriteCount}", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item {
            Card {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(article.contentFormat.ifBlank { "正文" }, style = MaterialTheme.typography.titleSmall)
                    MarkdownText(article.content.ifBlank { "暂无正文" })
                }
            }
        }
    }
}
