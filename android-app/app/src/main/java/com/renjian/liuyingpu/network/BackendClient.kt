package com.renjian.liuyingpu.network

import android.content.Context
import android.graphics.Color
import android.net.Uri
import android.provider.OpenableColumns
import com.renjian.liuyingpu.BuildConfig
import com.renjian.liuyingpu.FrameLayerOptions
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.UUID

data class TemplateSummary(
    val id: Long,
    val name: String,
    val categoryCode: String,
    val manualHot: Boolean
)

data class TemplateRenderConfig(
    val backgroundColor: Int = Color.rgb(250, 248, 242),
    val textColor: Int = Color.rgb(36, 35, 33),
    val metaTextColor: Int = Color.rgb(111, 106, 97),
    val sidePaddingPercent: Float = 6f,
    val bottomPaddingPercent: Float = 14f,
    val textScale: Float = 1.0f,
    val iconScale: Float = 1.0f,
    val titleText: String = "人间留影铺",
    val subtitleText: String = "JPEG / PNG · 高质量导出",
    val showExif: Boolean = true,
    val defaultFormat: String = "JPEG",
    val jpegQuality: Int = 95,
    val layers: List<FrameLayerOptions> = emptyList()
)

data class CommunityPostSummary(
    val id: Long,
    val userId: Long,
    val content: String,
    val likeCount: Long,
    val commentCount: Long,
    val viewCount: Long
)

data class CommunityPostMediaSummary(
    val id: Long,
    val mediaType: String,
    val url: String,
    val thumbnailUrl: String
)

data class CommunityPostDetail(
    val post: CommunityPostSummary,
    val media: List<CommunityPostMediaSummary>
)

data class CommunityCommentSummary(
    val id: Long,
    val userId: Long,
    val content: String,
    val likeCount: Long
)

data class LearningArticleSummary(
    val id: Long,
    val title: String,
    val summary: String,
    val viewCount: Long,
    val likeCount: Long,
    val favoriteCount: Long
)

data class LearningArticleDetail(
    val id: Long,
    val title: String,
    val summary: String,
    val contentFormat: String,
    val content: String,
    val difficulty: String,
    val estimatedMinutes: Int,
    val viewCount: Long,
    val likeCount: Long,
    val favoriteCount: Long
)

data class LearningCategorySummary(
    val id: Long,
    val code: String,
    val name: String
)

data class UserProfileSummary(
    val id: Long,
    val nickname: String,
    val forceLevel: Int,
    val forcePoints: Long,
    val followingCount: Long = 0,
    val followerCount: Long = 0,
    val postCount: Long,
    val learningArticleCount: Long,
    val membershipLevel: String,
    val bio: String = ""
)

data class ExportRecordSummary(
    val id: Long,
    val templateId: Long?,
    val outputFormat: String,
    val batchIndex: Int,
    val batchSize: Int,
    val success: Boolean,
    val durationMs: Long
)

data class ExportEventPayload(
    val templateId: Long?,
    val inputFormat: String,
    val outputFormat: String,
    val jpegQuality: Int?,
    val batchSize: Int,
    val batchIndex: Int,
    val success: Boolean,
    val errorCode: String?,
    val durationMs: Long,
    val appVersion: String,
    val deviceModel: String
)

data class PreparedUpload(
    val fileId: Long,
    val bucketName: String,
    val objectKey: String,
    val publicUrl: String,
    val uploadMode: String,
    val uploadUrl: String,
    val headers: Map<String, String>,
    val formData: Map<String, String>
)

data class UploadedFileSummary(
    val id: Long,
    val publicUrl: String,
    val objectKey: String,
    val contentType: String,
    val fileSize: Long,
    val status: String
)

private data class LocalFileInfo(
    val fileName: String,
    val contentType: String,
    val fileSize: Long
)

class BackendClient(
    private val baseUrl: String = BuildConfig.API_BASE_URL,
    private val tokenProvider: () -> String = { "" }
) {
    fun sendSms(phone: String): Int {
        val body = JSONObject().put("phone", phone)
        val json = post("/api/v1/auth/sms/send", body)
        return json.getJSONObject("data").optInt("ttlSeconds", 300)
    }

    fun login(phone: String, code: String): Pair<String, String> {
        val body = JSONObject()
            .put("phone", phone)
            .put("code", code)
        val data = post("/api/v1/auth/sms/login", body).getJSONObject("data")
        return data.getString("accessToken") to data.getString("refreshToken")
    }

    fun hotTemplates(): List<TemplateSummary> {
        val json = get("/api/v1/templates/hot?size=20")
        val records = json.getJSONObject("data").optJSONArray("records") ?: JSONArray()
        return (0 until records.length()).map { index ->
            val item = records.getJSONObject(index)
            TemplateSummary(
                id = item.getLong("id"),
                name = item.getString("name"),
                categoryCode = item.optString("categoryCode", ""),
                manualHot = item.optBoolean("manualHot", false)
            )
        }
    }

    fun templateDesign(templateId: Long): TemplateRenderConfig {
        val data = get("/api/v1/templates/$templateId/latest-version").getJSONObject("data")
        return parseTemplateDesign(data.optString("templateJson", "{}"))
    }

    fun recommendPosts(): List<CommunityPostSummary> {
        val json = get("/api/v1/feed/recommend?page=1&size=20")
        return parsePosts(json.getJSONObject("data").optJSONArray("records") ?: JSONArray())
    }

    fun latestPosts(): List<CommunityPostSummary> {
        val json = get("/api/v1/feed/latest?page=1&size=20")
        return parsePosts(json.getJSONObject("data").optJSONArray("records") ?: JSONArray())
    }

    fun followingPosts(): List<CommunityPostSummary> {
        val json = get("/api/v1/feed/following?page=1&size=20")
        return parsePosts(json.getJSONObject("data").optJSONArray("records") ?: JSONArray())
    }

    fun topicPosts(): List<CommunityPostSummary> {
        val json = get("/api/v1/feed/topics?page=1&size=20")
        return parsePosts(json.getJSONObject("data").optJSONArray("records") ?: JSONArray())
    }

    fun createTextPost(content: String): CommunityPostSummary {
        val body = JSONObject()
            .put("content", content)
            .put("postType", "TEXT")
            .put("feedVisibility", "PUBLIC")
            .put("media", JSONArray())
        val item = post("/api/v1/posts", body).getJSONObject("data")
        return CommunityPostSummary(
            id = item.getLong("id"),
            userId = item.optLong("userId"),
            content = item.optString("content"),
            likeCount = item.optLong("likeCount"),
            commentCount = item.optLong("commentCount"),
            viewCount = item.optLong("viewCount")
        )
    }

    fun likePost(postId: Long) {
        post("/api/v1/posts/$postId/like", JSONObject())
    }

    fun favoritePost(postId: Long) {
        post("/api/v1/posts/$postId/favorite", JSONObject())
    }

    fun postDetail(postId: Long): CommunityPostDetail {
        val data = get("/api/v1/posts/$postId").getJSONObject("data")
        val postJson = data.getJSONObject("post")
        val mediaJson = data.optJSONArray("media") ?: JSONArray()
        return CommunityPostDetail(
            post = parsePost(postJson),
            media = (0 until mediaJson.length()).map { index ->
                val item = mediaJson.getJSONObject(index)
                CommunityPostMediaSummary(
                    id = item.getLong("id"),
                    mediaType = item.optString("mediaType"),
                    url = item.optString("url"),
                    thumbnailUrl = item.optString("thumbnailUrl")
                )
            }
        )
    }

    fun postComments(postId: Long): List<CommunityCommentSummary> {
        val json = get("/api/v1/posts/$postId/comments?page=1&size=30")
        val records = json.getJSONObject("data").optJSONArray("records") ?: JSONArray()
        return (0 until records.length()).map { index ->
            val item = records.getJSONObject(index)
            CommunityCommentSummary(
                id = item.getLong("id"),
                userId = item.optLong("userId"),
                content = item.optString("content"),
                likeCount = item.optLong("likeCount")
            )
        }
    }

    fun createComment(postId: Long, content: String): CommunityCommentSummary {
        val item = post("/api/v1/posts/$postId/comments", JSONObject().put("content", content)).getJSONObject("data")
        return CommunityCommentSummary(
            id = item.getLong("id"),
            userId = item.optLong("userId"),
            content = item.optString("content"),
            likeCount = item.optLong("likeCount")
        )
    }

    fun reportPost(postId: Long, reason: String, description: String = "") {
        post(
            "/api/v1/reports",
            JSONObject()
                .put("targetType", "POST")
                .put("targetId", postId)
                .put("reason", reason)
                .put("description", description)
        )
    }

    fun followUser(userId: Long) {
        post("/api/v1/users/$userId/follow", JSONObject())
    }

    fun createImagePost(content: String, uploadedFiles: List<UploadedFileSummary>): CommunityPostSummary {
        val media = JSONArray()
        uploadedFiles.take(9).forEachIndexed { index, file ->
            media.put(
                JSONObject()
                    .put("mediaType", "IMAGE")
                    .put("url", file.publicUrl)
                    .put("storageKey", file.objectKey)
                    .put("sortOrder", index)
                    .put("fileSize", file.fileSize)
                    .put("contentType", file.contentType)
            )
        }
        val body = JSONObject()
            .put("content", content)
            .put("postType", "IMAGE")
            .put("feedVisibility", "PUBLIC")
            .put("media", media)
        val item = post("/api/v1/posts", body).getJSONObject("data")
        return CommunityPostSummary(
            id = item.getLong("id"),
            userId = item.optLong("userId"),
            content = item.optString("content"),
            likeCount = item.optLong("likeCount"),
            commentCount = item.optLong("commentCount"),
            viewCount = item.optLong("viewCount")
        )
    }

    fun learningCategories(): List<LearningCategorySummary> {
        val records = get("/api/v1/learning/categories").optJSONArray("data") ?: JSONArray()
        return (0 until records.length()).map { index ->
            val item = records.getJSONObject(index)
            LearningCategorySummary(
                id = item.getLong("id"),
                code = item.optString("code"),
                name = item.optString("name")
            )
        }
    }

    fun learningArticles(categoryCode: String? = null): List<LearningArticleSummary> {
        val categoryQuery = categoryCode?.takeIf { it.isNotBlank() }?.let { "&category=${urlEncode(it)}" } ?: ""
        val json = get("/api/v1/learning/articles?page=1&size=20$categoryQuery")
        val records = json.getJSONObject("data").optJSONArray("records") ?: JSONArray()
        return parseLearningArticles(records)
    }

    fun hotLearningArticles(): List<LearningArticleSummary> {
        val json = get("/api/v1/learning/articles/hot?page=1&size=20")
        val records = json.getJSONObject("data").optJSONArray("records") ?: JSONArray()
        return parseLearningArticles(records)
    }

    fun learningArticleDetail(articleId: Long): LearningArticleDetail {
        val item = get("/api/v1/learning/articles/$articleId").getJSONObject("data")
        return LearningArticleDetail(
            id = item.getLong("id"),
            title = item.optString("title"),
            summary = item.optString("summary"),
            contentFormat = item.optString("contentFormat"),
            content = item.optString("content"),
            difficulty = item.optString("difficulty"),
            estimatedMinutes = item.optInt("estimatedMinutes"),
            viewCount = item.optLong("viewCount"),
            likeCount = item.optLong("likeCount"),
            favoriteCount = item.optLong("favoriteCount")
        )
    }

    fun submitLearningArticle(
        categoryId: Long,
        title: String,
        summary: String,
        content: String,
        estimatedMinutes: Int?
    ): LearningArticleSummary {
        val body = JSONObject()
            .put("categoryId", categoryId)
            .put("title", title)
            .put("summary", summary)
            .put("contentFormat", "MARKDOWN")
            .put("content", content)
            .put("tagsJson", JSONArray())
            .put("difficulty", "USER_SUBMISSION")
            .put("estimatedMinutes", estimatedMinutes)
        val item = post("/api/v1/learning/articles/submissions", body).getJSONObject("data")
        return LearningArticleSummary(
            id = item.getLong("id"),
            title = item.optString("title"),
            summary = item.optString("summary"),
            viewCount = item.optLong("viewCount"),
            likeCount = item.optLong("likeCount"),
            favoriteCount = item.optLong("favoriteCount")
        )
    }

    private fun parseLearningArticles(records: JSONArray): List<LearningArticleSummary> {
        return (0 until records.length()).map { index ->
            val item = records.getJSONObject(index)
            LearningArticleSummary(
                id = item.getLong("id"),
                title = item.optString("title"),
                summary = item.optString("summary"),
                viewCount = item.optLong("viewCount"),
                likeCount = item.optLong("likeCount"),
                favoriteCount = item.optLong("favoriteCount")
            )
        }
    }

    fun likeLearningArticle(articleId: Long) {
        post("/api/v1/learning/articles/$articleId/like", JSONObject())
    }

    fun favoriteLearningArticle(articleId: Long) {
        post("/api/v1/learning/articles/$articleId/favorite", JSONObject())
    }

    fun me(): UserProfileSummary {
        val item = get("/api/v1/me").getJSONObject("data")
        return parseUserProfile(item)
    }

    fun myPosts(): List<CommunityPostSummary> {
        val json = get("/api/v1/me/posts?page=1&size=20")
        return parsePosts(json.getJSONObject("data").optJSONArray("records") ?: JSONArray())
    }

    fun myFavoritePosts(): List<CommunityPostSummary> {
        val json = get("/api/v1/me/favorite-posts?page=1&size=20")
        return parsePosts(json.getJSONObject("data").optJSONArray("records") ?: JSONArray())
    }

    fun myLikedPosts(): List<CommunityPostSummary> {
        val json = get("/api/v1/me/liked-posts?page=1&size=20")
        return parsePosts(json.getJSONObject("data").optJSONArray("records") ?: JSONArray())
    }

    fun myLearningArticles(): List<LearningArticleSummary> {
        val json = get("/api/v1/me/learning-articles?page=1&size=20")
        return parseLearningArticles(json.getJSONObject("data").optJSONArray("records") ?: JSONArray())
    }

    fun myFavoriteLearningArticles(): List<LearningArticleSummary> {
        val json = get("/api/v1/me/favorite-learning-articles?page=1&size=20")
        return parseLearningArticles(json.getJSONObject("data").optJSONArray("records") ?: JSONArray())
    }

    fun myFavoriteTemplates(): List<TemplateSummary> {
        val json = get("/api/v1/me/favorite-templates?page=1&size=20")
        val records = json.getJSONObject("data").optJSONArray("records") ?: JSONArray()
        return parseTemplates(records)
    }

    fun myExportRecords(): List<ExportRecordSummary> {
        val json = get("/api/v1/me/export-records?page=1&size=20")
        val records = json.getJSONObject("data").optJSONArray("records") ?: JSONArray()
        return (0 until records.length()).map { index ->
            val item = records.getJSONObject(index)
            ExportRecordSummary(
                id = item.getLong("id"),
                templateId = item.optLongOrNull("templateId"),
                outputFormat = item.optString("outputFormat"),
                batchIndex = item.optInt("batchIndex"),
                batchSize = item.optInt("batchSize"),
                success = item.optBoolean("success"),
                durationMs = item.optLong("durationMs")
            )
        }
    }

    fun userProfile(userId: Long): UserProfileSummary {
        return parseUserProfile(get("/api/v1/users/$userId").getJSONObject("data"))
    }

    fun userPosts(userId: Long): List<CommunityPostSummary> {
        val json = get("/api/v1/users/$userId/posts?page=1&size=20")
        return parsePosts(json.getJSONObject("data").optJSONArray("records") ?: JSONArray())
    }

    fun userLearningArticles(userId: Long): List<LearningArticleSummary> {
        val json = get("/api/v1/users/$userId/learning-articles?page=1&size=20")
        return parseLearningArticles(json.getJSONObject("data").optJSONArray("records") ?: JSONArray())
    }

    fun forceUpgrade(userId: Long): UserProfileSummary {
        return parseUserProfile(post("/api/v1/users/$userId/force-upgrade", JSONObject()).getJSONObject("data"))
    }

    fun recordExportEvent(payload: ExportEventPayload) {
        val body = JSONObject()
            .put("templateId", payload.templateId)
            .put("inputFormat", payload.inputFormat)
            .put("outputFormat", payload.outputFormat)
            .put("jpegQuality", payload.jpegQuality)
            .put("batchSize", payload.batchSize)
            .put("batchIndex", payload.batchIndex)
            .put("success", payload.success)
            .put("errorCode", payload.errorCode)
            .put("durationMs", payload.durationMs)
            .put("appVersion", payload.appVersion)
            .put("deviceModel", payload.deviceModel)
        post("/api/v1/export-events", body)
    }

    fun prepareUpload(
        bizType: String,
        fileName: String,
        contentType: String,
        fileSize: Long,
        bizId: Long? = null,
        width: Int? = null,
        height: Int? = null,
        durationSeconds: Int? = null,
        checksum: String? = null
    ): PreparedUpload {
        val body = JSONObject()
            .put("bizType", bizType)
            .put("bizId", bizId)
            .put("fileName", fileName)
            .put("contentType", contentType)
            .put("fileSize", fileSize)
            .put("width", width)
            .put("height", height)
            .put("durationSeconds", durationSeconds)
            .put("checksum", checksum)
        val data = post("/api/v1/uploads/prepare", body).getJSONObject("data")
        return PreparedUpload(
            fileId = data.getLong("fileId"),
            bucketName = data.optString("bucketName"),
            objectKey = data.optString("objectKey"),
            publicUrl = data.optString("publicUrl"),
            uploadMode = data.optString("uploadMode"),
            uploadUrl = data.optString("uploadUrl"),
            headers = jsonObjectToStringMap(data.optJSONObject("headers")),
            formData = jsonObjectToStringMap(data.optJSONObject("formData"))
        )
    }

    fun uploadImage(
        context: Context,
        uri: Uri,
        bizType: String = "COMMUNITY_IMAGE",
        bizId: Long? = null,
        onProgress: (sentBytes: Long, totalBytes: Long) -> Unit = { _, _ -> }
    ): UploadedFileSummary {
        val info = resolveFileInfo(context, uri)
        val prepared = prepareUpload(
            bizType = bizType,
            bizId = bizId,
            fileName = info.fileName,
            contentType = info.contentType,
            fileSize = info.fileSize
        )
        if (prepared.uploadMode != "LOCAL_MOCK") {
            require(prepared.uploadMode != "OSS_STS_REQUIRED") {
                "当前服务端已切换到 OSS STS 模式，请接入临时凭证上传客户端后再发布图片"
            }
            uploadToObjectStorage(context, uri, info, prepared, onProgress)
        } else {
            onProgress(info.fileSize, info.fileSize)
        }
        return completeUpload(prepared.fileId, "UPLOAD_COMPLETED", prepared.publicUrl)
    }

    fun completeUpload(fileId: Long, status: String, publicUrl: String? = null, checksum: String? = null): UploadedFileSummary {
        val body = JSONObject()
            .put("status", status)
            .put("publicUrl", publicUrl)
            .put("checksum", checksum)
        val data = post("/api/v1/uploads/$fileId/complete", body).getJSONObject("data")
        return UploadedFileSummary(
            id = data.getLong("id"),
            publicUrl = data.optString("publicUrl"),
            objectKey = data.optString("objectKey"),
            contentType = data.optString("contentType"),
            fileSize = data.optLong("fileSize"),
            status = data.optString("status")
        )
    }

    private fun get(path: String): JSONObject {
        val connection = open(path, "GET")
        return readJson(connection)
    }

    private fun post(path: String, body: JSONObject): JSONObject {
        val connection = open(path, "POST")
        connection.doOutput = true
        OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
            writer.write(body.toString())
        }
        return readJson(connection)
    }

    private fun uploadToObjectStorage(
        context: Context,
        uri: Uri,
        info: LocalFileInfo,
        prepared: PreparedUpload,
        onProgress: (sentBytes: Long, totalBytes: Long) -> Unit
    ) {
        val boundary = "----rjlp-${UUID.randomUUID()}"
        val connection = (URL(prepared.uploadUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 120000
            doOutput = true
            setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            prepared.headers.forEach { (key, value) -> setRequestProperty(key, value) }
        }
        connection.outputStream.buffered().use { output ->
            prepared.formData.forEach { (key, value) ->
                output.writeAscii("--$boundary\r\n")
                output.writeAscii("Content-Disposition: form-data; name=\"${escapeMultipart(key)}\"\r\n\r\n")
                output.writeAscii("$value\r\n")
            }
            output.writeAscii("--$boundary\r\n")
            output.writeAscii("Content-Disposition: form-data; name=\"file\"; filename=\"${escapeMultipart(info.fileName)}\"\r\n")
            output.writeAscii("Content-Type: ${info.contentType}\r\n\r\n")
            context.contentResolver.openInputStream(uri)?.use { input ->
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                var sent = 0L
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    output.write(buffer, 0, read)
                    sent += read
                    onProgress(sent, info.fileSize)
                }
            } ?: error("无法读取待上传文件")
            output.writeAscii("\r\n--$boundary--\r\n")
        }
        val responseCode = connection.responseCode
        if (responseCode !in 200..299) {
            val stream = connection.errorStream ?: connection.inputStream
            val text = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            error("OSS 上传失败：$responseCode $text")
        }
    }

    private fun parsePosts(records: JSONArray): List<CommunityPostSummary> {
        return (0 until records.length()).map { index ->
            parsePost(records.getJSONObject(index))
        }
    }

    private fun parseTemplates(records: JSONArray): List<TemplateSummary> {
        return (0 until records.length()).map { index ->
            val item = records.getJSONObject(index)
            TemplateSummary(
                id = item.getLong("id"),
                name = item.optString("name"),
                categoryCode = item.optString("categoryCode"),
                manualHot = item.optBoolean("manualHot")
            )
        }
    }

    private fun parsePost(item: JSONObject): CommunityPostSummary {
        return CommunityPostSummary(
            id = item.getLong("id"),
            userId = item.optLong("userId"),
            content = item.optString("content"),
            likeCount = item.optLong("likeCount"),
            commentCount = item.optLong("commentCount"),
            viewCount = item.optLong("viewCount")
        )
    }

    private fun parseUserProfile(item: JSONObject): UserProfileSummary {
        return UserProfileSummary(
            id = item.getLong("id"),
            nickname = item.optString("nickname", "摄影用户"),
            forceLevel = item.optInt("forceLevel", 1),
            forcePoints = item.optLong("forcePoints"),
            followingCount = item.optLong("followingCount"),
            followerCount = item.optLong("followerCount"),
            postCount = item.optLong("postCount"),
            learningArticleCount = item.optLong("learningArticleCount"),
            membershipLevel = item.optString("membershipLevel", "FREE"),
            bio = item.optString("bio")
        )
    }

    private fun parseTemplateDesign(templateJson: String): TemplateRenderConfig {
        val root = runCatching { JSONObject(templateJson) }.getOrDefault(JSONObject())
        val frame = root.optJSONObject("frame") ?: JSONObject()
        val caption = root.optJSONObject("caption") ?: JSONObject()
        val export = root.optJSONObject("export") ?: JSONObject()
        val jpegQuality = export.optJSONObject("jpegQuality")?.optInt("default", 95) ?: 95
        return TemplateRenderConfig(
            backgroundColor = parseColor(frame.optString("backgroundColor"), Color.rgb(250, 248, 242)),
            textColor = parseColor(caption.optString("textColor"), Color.rgb(36, 35, 33)),
            metaTextColor = parseColor(caption.optString("textColor"), Color.rgb(111, 106, 97)),
            sidePaddingPercent = frame.optDouble("sidePaddingPercent", 6.0).toFloat(),
            bottomPaddingPercent = frame.optDouble("bottomPaddingPercent", 14.0).toFloat(),
            textScale = caption.optDouble("textScale", 1.0).toFloat(),
            iconScale = caption.optDouble("iconScale", 1.0).toFloat(),
            titleText = caption.optString("titleText", "人间留影铺"),
            subtitleText = caption.optString("subtitleText", "JPEG / PNG · 高质量导出"),
            showExif = caption.optBoolean("showExif", true),
            defaultFormat = root.optString("defaultFormat", export.optString("defaultFormat", "JPEG")),
            jpegQuality = jpegQuality.coerceIn(70, 100),
            layers = parseTemplateLayers(root.optJSONArray("layers"))
        )
    }

    private fun parseTemplateLayers(layers: JSONArray?): List<FrameLayerOptions> {
        if (layers == null) {
            return emptyList()
        }
        return (0 until layers.length()).mapNotNull { index ->
            val item = layers.optJSONObject(index) ?: return@mapNotNull null
            val type = item.optString("type")
            if (type.isBlank()) {
                return@mapNotNull null
            }
            FrameLayerOptions(
                type = type,
                text = item.optString("text"),
                color = parseColor(item.optString("color"), Color.WHITE),
                opacity = item.optDouble("opacity", 1.0).toFloat(),
                widthPercent = item.optDouble("widthPercent", 38.0).toFloat(),
                strokeWidthPx = item.optDouble("strokeWidthPx", 2.0).toFloat(),
                marginPercent = item.optDouble("marginPercent", 3.0).toFloat()
            )
        }
    }

    private fun parseColor(value: String, fallback: Int): Int {
        return runCatching { Color.parseColor(value) }.getOrDefault(fallback)
    }

    private fun resolveFileInfo(context: Context, uri: Uri): LocalFileInfo {
        var displayName = "image-${System.currentTimeMillis()}.jpg"
        var size = -1L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIndex >= 0) {
                    displayName = cursor.getString(nameIndex) ?: displayName
                }
                if (sizeIndex >= 0) {
                    size = cursor.getLong(sizeIndex)
                }
            }
        }
        if (size <= 0) {
            size = context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
        }
        require(size > 0) { "无法读取文件大小" }
        return LocalFileInfo(
            fileName = displayName,
            contentType = context.contentResolver.getType(uri) ?: "image/jpeg",
            fileSize = size
        )
    }

    private fun jsonObjectToStringMap(jsonObject: JSONObject?): Map<String, String> {
        if (jsonObject == null) return emptyMap()
        return jsonObject.keys().asSequence().associateWith { key -> jsonObject.optString(key) }
    }

    private fun JSONObject.optLongOrNull(key: String): Long? {
        return if (has(key) && !isNull(key)) optLong(key) else null
    }

    private fun escapeMultipart(value: String): String {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
    }

    private fun urlEncode(value: String): String {
        return URLEncoder.encode(value, Charsets.UTF_8.name())
    }

    private fun java.io.OutputStream.writeAscii(value: String) {
        write(value.toByteArray(Charsets.UTF_8))
    }

    private fun open(path: String, method: String): HttpURLConnection {
        val url = URL(baseUrl.trimEnd('/') + path)
        return (url.openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 8000
            readTimeout = 12000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json")
            if (BuildConfig.DEV_BYPASS) {
                setRequestProperty("X-Dev-User-Id", "1000001")
            }
            val token = tokenProvider()
            if (token.isNotBlank()) {
                setRequestProperty("Authorization", "Bearer $token")
            }
        }
    }

    private fun readJson(connection: HttpURLConnection): JSONObject {
        val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
        val text = stream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        val json = JSONObject(text)
        if (!json.optBoolean("success", false)) {
            error(json.optString("message", "请求失败"))
        }
        return json
    }
}
