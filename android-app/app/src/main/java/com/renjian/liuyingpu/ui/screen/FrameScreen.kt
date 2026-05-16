package com.renjian.liuyingpu.ui.screen

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.renjian.liuyingpu.BuildConfig
import com.renjian.liuyingpu.ExportFormat
import com.renjian.liuyingpu.FrameRenderOptions
import com.renjian.liuyingpu.ImageExportManager
import com.renjian.liuyingpu.network.AuthTokenStore
import com.renjian.liuyingpu.network.BackendClient
import com.renjian.liuyingpu.network.ExportEventPayload
import com.renjian.liuyingpu.network.TemplateRenderConfig
import com.renjian.liuyingpu.network.TemplateSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrameScreen(tokenStore: AuthTokenStore) {
    var jpegQuality by remember { mutableFloatStateOf(95f) }
    var sidePaddingPercent by remember { mutableFloatStateOf(6f) }
    var bottomPaddingPercent by remember { mutableFloatStateOf(14f) }
    var textScale by remember { mutableFloatStateOf(1.0f) }
    var iconScale by remember { mutableFloatStateOf(1.0f) }
    var selectedImages by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var exportFormat by remember { mutableStateOf(ExportFormat.JPEG) }
    var progressText by remember { mutableStateOf("尚未导出") }
    var progressValue by remember { mutableFloatStateOf(0f) }
    var exportedCount by remember { mutableIntStateOf(0) }
    var exportInProgress by remember { mutableStateOf(false) }
    var selectedTemplate by remember { mutableStateOf("素纸留白") }
    var selectedTemplateId by remember { mutableStateOf<Long?>(null) }
    var templateDesign by remember { mutableStateOf(TemplateRenderConfig()) }
    var templates by remember {
        mutableStateOf(
            listOf(
                TemplateSummary(2000001, "素纸留白", "minimal", true),
                TemplateSummary(2000002, "黑边画廊", "gallery", false),
                TemplateSummary(2000003, "拍立得日签", "polaroid", false),
                TemplateSummary(2000004, "胶片参数", "film", false)
            )
        )
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val exporter = remember { ImageExportManager() }
    val backendClient = remember { BackendClient(tokenProvider = tokenStore::accessToken) }
    val renderOptions = FrameRenderOptions(
        sidePaddingRatio = sidePaddingPercent / 100f,
        bottomPaddingRatio = bottomPaddingPercent / 100f,
        textScale = textScale,
        iconScale = iconScale,
        backgroundColor = templateDesign.backgroundColor,
        textColor = templateDesign.textColor,
        metaTextColor = templateDesign.metaTextColor,
        titleText = templateDesign.titleText,
        subtitleText = templateDesign.subtitleText,
        showExif = templateDesign.showExif,
        layers = templateDesign.layers
    )
    fun applyTemplateDesign(design: TemplateRenderConfig) {
        templateDesign = design
        sidePaddingPercent = design.sidePaddingPercent.coerceIn(2f, 16f)
        bottomPaddingPercent = design.bottomPaddingPercent.coerceIn(8f, 30f)
        textScale = design.textScale.coerceIn(0.7f, 1.6f)
        iconScale = design.iconScale.coerceIn(0.7f, 1.6f)
        jpegQuality = design.jpegQuality.toFloat().coerceIn(70f, 100f)
        exportFormat = if (design.defaultFormat.equals("PNG", ignoreCase = true)) ExportFormat.PNG else ExportFormat.JPEG
    }
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        val accepted = uris.filter { exporter.isSupportedInput(context, it) }.take(10)
        selectedImages = accepted
        progressText = if (accepted.size == uris.size) {
            "已导入 ${accepted.size} 张 JPEG/PNG"
        } else {
            "已过滤非 JPEG/PNG 图片，当前 ${accepted.size} 张"
        }
        exportedCount = 0
        progressValue = 0f
    }

    LaunchedEffect(Unit) {
        val remoteTemplates = withContext(Dispatchers.IO) {
            runCatching { backendClient.hotTemplates() }.getOrDefault(emptyList())
        }
        if (remoteTemplates.isNotEmpty()) {
            templates = remoteTemplates
            val first = remoteTemplates.first()
            selectedTemplate = first.name
            selectedTemplateId = first.id
            val design = withContext(Dispatchers.IO) {
                runCatching { backendClient.templateDesign(first.id) }.getOrNull()
            }
            design?.let {
                applyTemplateDesign(it)
                progressText = "已应用模板：${first.name}"
            }
        }
    }

    Text("留影", style = MaterialTheme.typography.headlineMedium)
    Text("选择模板后导入 JPEG/PNG 照片，默认高质量导出。", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.68f))
    Spacer(Modifier.height(18.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            enabled = !exportInProgress,
            onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
        ) {
            Text("导入照片")
        }
        Button(
            enabled = selectedImages.isNotEmpty() && !exportInProgress,
            onClick = {
                scope.launch {
                    exportInProgress = true
                    exportedCount = 0
                    progressValue = 0f
                    try {
                        selectedImages.forEachIndexed { index, uri ->
                            progressText = "正在导出 ${index + 1}/${selectedImages.size}"
                            val startedAt = System.currentTimeMillis()
                            val inputFormat = detectInputFormat(context, uri)
                            var success = true
                            var errorCode: String? = null
                            withContext(Dispatchers.IO) {
                                try {
                                    exporter.exportFramedImage(context, uri, exportFormat, jpegQuality.toInt(), renderOptions)
                                } catch (ex: Exception) {
                                    success = false
                                    errorCode = "RJLP-ANDROID-EXPORT"
                                } finally {
                                    runCatching {
                                        backendClient.recordExportEvent(
                                            ExportEventPayload(
                                                templateId = selectedTemplateId,
                                                inputFormat = inputFormat,
                                                outputFormat = exportFormat.name,
                                                jpegQuality = if (exportFormat == ExportFormat.JPEG) jpegQuality.toInt() else null,
                                                batchSize = selectedImages.size,
                                                batchIndex = index + 1,
                                                success = success,
                                                errorCode = errorCode,
                                                durationMs = System.currentTimeMillis() - startedAt,
                                                appVersion = BuildConfig.VERSION_NAME,
                                                deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}"
                                            )
                                        )
                                    }
                                }
                            }
                            if (success) {
                                exportedCount += 1
                            }
                            progressValue = (index + 1) / selectedImages.size.toFloat()
                        }
                        progressText = "导出完成，$exportedCount/${selectedImages.size}"
                    } catch (ex: Exception) {
                        progressText = "导出失败：${ex.localizedMessage ?: "请稍后重试"}"
                    } finally {
                        exportInProgress = false
                    }
                }
            }
        ) {
            Text("导出")
        }
    }
    Text(progressText, color = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.height(18.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        FilterChip(selected = true, onClick = {}, label = { Text("热门模板") })
        FilterChip(selected = false, onClick = {}, label = { Text("全部模板") })
        FilterChip(selected = false, onClick = {}, label = { Text("我的收藏") })
    }

    Spacer(Modifier.height(14.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(templates, key = { it.id }) { template ->
            Card(modifier = Modifier.width(176.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text(template.name, style = MaterialTheme.typography.titleMedium)
                    Text(template.categoryCode.ifBlank { "JPEG / PNG" }, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = {
                        scope.launch {
                            selectedTemplate = template.name
                            selectedTemplateId = template.id
                            val design = withContext(Dispatchers.IO) {
                                runCatching { backendClient.templateDesign(template.id) }.getOrNull()
                            }
                            if (design != null) {
                                applyTemplateDesign(design)
                                progressText = "已应用模板：${template.name}"
                            } else {
                                progressText = "已选择模板：${template.name}"
                            }
                        }
                    }) {
                        Text(if (selectedTemplateId == template.id) "编辑中" else "进入编辑")
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(18.dp))
    FramePreviewCard(selectedTemplate, sidePaddingPercent, bottomPaddingPercent, textScale, templateDesign, jpegQuality.toInt())

    Spacer(Modifier.height(18.dp))
    Card {
        Column(Modifier.padding(16.dp)) {
            Text("编辑器", style = MaterialTheme.typography.titleMedium)
            SettingSlider("留白", sidePaddingPercent, 2f..16f, "%") { sidePaddingPercent = it }
            SettingSlider("底边", bottomPaddingPercent, 8f..30f, "%") { bottomPaddingPercent = it }
            SettingSlider("文字", textScale, 0.7f..1.6f, "x") { textScale = it }
            SettingSlider("图标", iconScale, 0.7f..1.6f, "x") { iconScale = it }
        }
    }

    Spacer(Modifier.height(18.dp))
    Card {
        Column(Modifier.padding(16.dp)) {
            Text("导出设置", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = exportFormat == ExportFormat.JPEG,
                    onClick = { exportFormat = ExportFormat.JPEG },
                    label = { Text("JPEG") }
                )
                FilterChip(
                    selected = exportFormat == ExportFormat.PNG,
                    onClick = { exportFormat = ExportFormat.PNG },
                    label = { Text("PNG") }
                )
            }
            Text("JPEG 质量：${jpegQuality.toInt()}")
            Slider(
                value = jpegQuality,
                onValueChange = { jpegQuality = it },
                valueRange = 70f..100f,
                steps = 29
            )
            Text("PNG 输出保留为无损成片选项，适合保存和二次处理。")
        }
    }

    if (exportInProgress) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("正在导出") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(progressText)
                    LinearProgressIndicator(
                        progress = { progressValue.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("导出过程中请勿退出，完成后会写入系统相册。", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            },
            confirmButton = {
                TextButton(onClick = {}, enabled = false) {
                    Text("处理中")
                }
            }
        )
    }
}

@Composable
private fun FramePreviewCard(
    templateName: String,
    sidePaddingPercent: Float,
    bottomPaddingPercent: Float,
    textScale: Float,
    templateDesign: TemplateRenderConfig,
    jpegQuality: Int
) {
    val sidePadding by animateDpAsState(targetValue = (sidePaddingPercent * 1.6f).dp, label = "previewSidePadding")
    val bottomPadding by animateDpAsState(targetValue = (bottomPaddingPercent * 2.0f).dp, label = "previewBottomPadding")
    Card {
        Column(Modifier.padding(16.dp)) {
            Text(templateName, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(templateDesign.backgroundColor))
                    .border(1.dp, Color(templateDesign.metaTextColor).copy(alpha = 0.22f), RoundedCornerShape(8.dp))
                    .padding(start = sidePadding, end = sidePadding, top = sidePadding, bottom = bottomPadding)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF8B9290))
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(top = 8.dp)
                ) {
                    Text(templateDesign.titleText.ifBlank { "人间留影铺" }, style = MaterialTheme.typography.titleSmall, color = Color(templateDesign.textColor))
                    Text(
                        "${templateDesign.defaultFormat} · $jpegQuality",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(templateDesign.metaTextColor).copy(alpha = 0.82f * textScale.coerceIn(0.7f, 1.0f))
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, suffix: String, onChange: (Float) -> Unit) {
    Text("$label：${formatValue(value, suffix)}")
    Slider(
        value = value,
        onValueChange = onChange,
        valueRange = range
    )
}

private fun formatValue(value: Float, suffix: String): String {
    return if (suffix == "%") {
        "${value.toInt()}$suffix"
    } else {
        String.format("%.1f%s", value, suffix)
    }
}

private fun detectInputFormat(context: android.content.Context, uri: Uri): String {
    return when (context.contentResolver.getType(uri)) {
        "image/png" -> "PNG"
        else -> "JPEG"
    }
}
