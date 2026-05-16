package com.renjian.liuyingpu.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.renjian.liuyingpu.network.AuthTokenStore
import com.renjian.liuyingpu.network.BackendClient
import com.renjian.liuyingpu.network.CommunityCommentSummary
import com.renjian.liuyingpu.network.CommunityPostDetail
import com.renjian.liuyingpu.network.CommunityPostSummary
import com.renjian.liuyingpu.network.LearningArticleSummary
import com.renjian.liuyingpu.network.UserProfileSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class CommunityRoute {
    Feed,
    PostDetail,
    AuthorProfile
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(tokenStore: AuthTokenStore) {
    var posts by remember { mutableStateOf<List<CommunityPostSummary>>(emptyList()) }
    var newPostText by remember { mutableStateOf("") }
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var publishing by remember { mutableStateOf(false) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var uploadText by remember { mutableStateOf("") }
    var stream by remember { mutableStateOf("recommend") }
    var detailPost by remember { mutableStateOf<CommunityPostSummary?>(null) }
    var detail by remember { mutableStateOf<CommunityPostDetail?>(null) }
    var comments by remember { mutableStateOf<List<CommunityCommentSummary>>(emptyList()) }
    var commentText by remember { mutableStateOf("") }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("垃圾广告") }
    var authorProfile by remember { mutableStateOf<UserProfileSummary?>(null) }
    var authorPosts by remember { mutableStateOf<List<CommunityPostSummary>>(emptyList()) }
    var authorArticles by remember { mutableStateOf<List<LearningArticleSummary>>(emptyList()) }
    var route by remember { mutableStateOf(CommunityRoute.Feed) }
    var message by remember { mutableStateOf("推荐流") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val client = remember { BackendClient(tokenProvider = tokenStore::accessToken) }
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 9)
    ) { uris ->
        selectedImages = uris.take(9)
        uploadProgress = 0f
        uploadText = if (selectedImages.isEmpty()) "" else "已选择 ${selectedImages.size} 张图片"
    }

    fun reloadPosts(nextStream: String = stream, nextMessage: String? = null) {
        stream = nextStream
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    when (nextStream) {
                        "latest" -> client.latestPosts()
                        "following" -> client.followingPosts()
                        "topics" -> client.topicPosts()
                        else -> client.recommendPosts()
                    }
                }
            }
            result.onSuccess {
                posts = it
                val streamName = when (nextStream) {
                    "latest" -> "最新流"
                    "following" -> "关注流"
                    "topics" -> "主题活动"
                    else -> "推荐流"
                }
                message = nextMessage ?: if (it.isEmpty()) "暂时还没有社区内容" else "$streamName · ${it.size} 条"
            }.onFailure {
                message = "社区加载失败：${it.localizedMessage ?: "请稍后重试"}"
            }
        }
    }

    fun openPostDetail(post: CommunityPostSummary) {
        detailPost = post
        detail = null
        comments = emptyList()
        commentText = ""
        route = CommunityRoute.PostDetail
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { client.postDetail(post.id) to client.postComments(post.id) }
            }
            result.onSuccess {
                detail = it.first
                comments = it.second
                message = "已打开帖子详情"
            }.onFailure {
                message = "详情加载失败：${it.localizedMessage ?: "请稍后重试"}"
            }
        }
    }

    fun openAuthorProfile(userId: Long) {
        route = CommunityRoute.AuthorProfile
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    Triple(
                        client.userProfile(userId),
                        client.userPosts(userId),
                        client.userLearningArticles(userId)
                    )
                }
            }
            result.onSuccess {
                authorProfile = it.first
                authorPosts = it.second
                authorArticles = it.third
                message = "已打开作者主页"
            }.onFailure {
                route = CommunityRoute.PostDetail
                message = "作者主页加载失败：${it.localizedMessage ?: "请稍后重试"}"
            }
        }
    }

    LaunchedEffect(Unit) {
        val result = withContext(Dispatchers.IO) { runCatching { client.recommendPosts() } }
        result.onSuccess {
            posts = it
            message = if (it.isEmpty()) "暂时还没有社区内容" else "推荐流 · ${it.size} 条"
        }.onFailure {
            message = "社区加载失败：${it.localizedMessage ?: "请稍后重试"}"
        }
    }

    when (route) {
        CommunityRoute.PostDetail -> {
            val post = detailPost
            if (post != null) {
                CommunityPostDetailScreen(
                    post = post,
                    detail = detail,
                    comments = comments,
                    commentText = commentText,
                    onCommentChange = { commentText = it.take(500) },
                    onBack = {
                        route = CommunityRoute.Feed
                        detailPost = null
                        detail = null
                        comments = emptyList()
                        commentText = ""
                    },
                    onOpenAuthor = { openAuthorProfile(post.userId) },
                    onFollowAuthor = {
                        scope.launch {
                            val result = withContext(Dispatchers.IO) { runCatching { client.followUser(post.userId) } }
                            result.onSuccess { message = "已关注作者 ${post.userId}" }
                                .onFailure { message = "关注失败：${it.localizedMessage ?: "请稍后重试"}" }
                        }
                    },
                    onReport = { showReportDialog = true },
                    onSendComment = {
                        scope.launch {
                            val targetPost = post
                            val result = withContext(Dispatchers.IO) {
                                runCatching {
                                    client.createComment(targetPost.id, commentText.trim())
                                    client.postComments(targetPost.id)
                                }
                            }
                            result.onSuccess {
                                comments = it
                                commentText = ""
                                reloadPosts(stream, "评论已发布")
                            }.onFailure {
                                message = "评论失败：${it.localizedMessage ?: "请稍后重试"}"
                            }
                        }
                    }
                )
            }
        }

        CommunityRoute.AuthorProfile -> {
            val author = authorProfile
            if (author != null) {
                CommunityAuthorProfileScreen(
                    author = author,
                    authorPosts = authorPosts,
                    authorArticles = authorArticles,
                    onBack = {
                        route = if (detailPost != null) CommunityRoute.PostDetail else CommunityRoute.Feed
                    },
                    onFollow = {
                        scope.launch {
                            val result = withContext(Dispatchers.IO) { runCatching { client.followUser(author.id) } }
                            result.onSuccess { message = "已关注 ${author.nickname.ifBlank { author.id.toString() }}" }
                                .onFailure { message = "关注失败：${it.localizedMessage ?: "请稍后重试"}" }
                        }
                    },
                    onForceUpgrade = {
                        scope.launch {
                            val result = withContext(Dispatchers.IO) { runCatching { client.forceUpgrade(author.id) } }
                            result.onSuccess {
                                authorProfile = it
                                message = "原力升级成功"
                            }.onFailure {
                                message = "原力升级失败：${it.localizedMessage ?: "请稍后重试"}"
                            }
                        }
                    }
                )
            } else {
                Text("作者主页加载中", style = MaterialTheme.typography.headlineMedium)
                Text(message, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
            }
        }

        CommunityRoute.Feed -> CommunityFeedScreen(
            posts = posts,
            newPostText = newPostText,
            selectedImages = selectedImages,
            publishing = publishing,
            uploadProgress = uploadProgress,
            uploadText = uploadText,
            stream = stream,
            message = message,
            onPostTextChange = { newPostText = it.take(500) },
            onPickImages = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            onPublish = {
                scope.launch {
                    publishing = true
                    uploadProgress = 0f
                    uploadText = if (selectedImages.isEmpty()) "正在发布文字动态" else "准备上传图片"
                    val result = withContext(Dispatchers.IO) {
                        runCatching {
                            if (selectedImages.isEmpty()) {
                                client.createTextPost(newPostText.trim())
                            } else {
                                val uploaded = selectedImages.mapIndexed { index, uri ->
                                    scope.launch {
                                        uploadText = "正在上传 ${index + 1}/${selectedImages.size}"
                                    }
                                    client.uploadImage(context, uri) { sentBytes, totalBytes ->
                                        val fileProgress = if (totalBytes <= 0) 0f else sentBytes.toFloat() / totalBytes.toFloat()
                                        scope.launch {
                                            uploadProgress = ((index + fileProgress) / selectedImages.size).coerceIn(0f, 1f)
                                        }
                                    }
                                }
                                client.createImagePost(newPostText.trim(), uploaded)
                            }
                        }
                    }
                    result.onSuccess {
                        newPostText = ""
                        selectedImages = emptyList()
                        uploadProgress = 1f
                        uploadText = ""
                        message = "发布成功"
                        reloadPosts("latest", "发布成功")
                    }.onFailure {
                        message = "发布失败：${it.localizedMessage ?: "请稍后重试"}"
                    }
                    publishing = false
                }
            },
            onChangeStream = { nextStream ->
                val nextMessage = if (nextStream == "topics") "主题活动流已预留，后续接入活动运营" else null
                reloadPosts(nextStream, nextMessage)
            },
            onOpenDetail = { post -> openPostDetail(post) },
            onReport = { post ->
                detailPost = post
                showReportDialog = true
            },
            onLike = { post ->
                scope.launch {
                    val result = withContext(Dispatchers.IO) { runCatching { client.likePost(post.id) } }
                    result.onSuccess { reloadPosts(stream, "已点赞这条动态") }
                        .onFailure { message = "点赞失败：${it.localizedMessage ?: "请稍后重试"}" }
                }
            },
            onFavorite = { post ->
                scope.launch {
                    val result = withContext(Dispatchers.IO) { runCatching { client.favoritePost(post.id) } }
                    result.onSuccess { reloadPosts(stream, "已收藏这条动态") }
                        .onFailure { message = "收藏失败：${it.localizedMessage ?: "请稍后重试"}" }
                }
            }
        )
    }
    if (showReportDialog && detailPost != null) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            title = { Text("举报帖子") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("垃圾广告", "不友善内容", "侵权", "其他").forEach { reason ->
                        FilterChip(
                            selected = reportReason == reason,
                            onClick = { reportReason = reason },
                            label = { Text(reason) }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val targetPost = detailPost
                    if (targetPost != null) {
                        scope.launch {
                            val result = withContext(Dispatchers.IO) { runCatching { client.reportPost(targetPost.id, reportReason) } }
                            result.onSuccess {
                                showReportDialog = false
                                message = "举报已提交"
                            }.onFailure {
                                message = "举报失败：${it.localizedMessage ?: "请稍后重试"}"
                            }
                        }
                    }
                }) {
                    Text("提交")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReportDialog = false }) {
                    Text("取消")
                }
            }
        )
    }
}
