package com.renjian.liuyingpu

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

enum class ExportFormat(val mimeType: String, val extension: String) {
    JPEG("image/jpeg", "jpg"),
    PNG("image/png", "png")
}

data class ExportProgress(
    val total: Int,
    val current: Int,
    val message: String,
    val finished: Boolean = false
)

data class FrameLayerOptions(
    val type: String,
    val text: String = "",
    val color: Int = Color.WHITE,
    val opacity: Float = 1.0f,
    val widthPercent: Float = 38f,
    val strokeWidthPx: Float = 2f,
    val marginPercent: Float = 3f
)

data class FrameRenderOptions(
    val sidePaddingRatio: Float = 0.06f,
    val bottomPaddingRatio: Float = 0.14f,
    val textScale: Float = 1.0f,
    val iconScale: Float = 1.0f,
    val backgroundColor: Int = Color.rgb(250, 248, 242),
    val textColor: Int = Color.rgb(36, 35, 33),
    val metaTextColor: Int = Color.rgb(111, 106, 97),
    val titleText: String = "人间留影铺",
    val subtitleText: String = "JPEG / PNG · Renjian Liuyingpu",
    val showExif: Boolean = true,
    val layers: List<FrameLayerOptions> = emptyList()
)

class ImageExportManager {
    fun isSupportedInput(context: Context, uri: Uri): Boolean {
        val type = context.contentResolver.getType(uri) ?: return false
        return type == "image/jpeg" || type == "image/png"
    }

    fun exportFramedImage(
        context: Context,
        sourceUri: Uri,
        format: ExportFormat,
        jpegQuality: Int,
        options: FrameRenderOptions = FrameRenderOptions()
    ): Uri {
        val source = decodeBitmap(context, sourceUri)
        val framed = drawFrame(context, source, sourceUri, options)
        return try {
            saveBitmap(context, framed, format, jpegQuality.coerceIn(70, 100))
        } finally {
            source.recycle()
            framed.recycle()
        }
    }

    private fun decodeBitmap(context: Context, uri: Uri): Bitmap {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        return ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decoder.isMutableRequired = false
        }
    }

    private fun drawFrame(context: Context, source: Bitmap, uri: Uri, options: FrameRenderOptions): Bitmap {
        val shortSide = minOf(source.width, source.height)
        val sidePadding = (shortSide * options.sidePaddingRatio.coerceIn(0.02f, 0.16f)).roundToInt().coerceAtLeast(24)
        val topPadding = sidePadding
        val bottomPadding = (shortSide * options.bottomPaddingRatio.coerceIn(0.08f, 0.30f)).roundToInt().coerceAtLeast(96)
        val outputWidth = source.width + sidePadding * 2
        val outputHeight = source.height + topPadding + bottomPadding

        val output = Bitmap.createBitmap(outputWidth, outputHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        canvas.drawColor(options.backgroundColor)
        canvas.drawBitmap(source, sidePadding.toFloat(), topPadding.toFloat(), null)
        drawLayers(canvas, source, options, sidePadding, topPadding, bottomPadding, shortSide)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = options.textColor
            textSize = ((shortSide * 0.028f).coerceAtLeast(28f) * options.textScale.coerceIn(0.7f, 1.6f))
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.NORMAL)
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = options.metaTextColor
            textSize = ((shortSide * 0.018f).coerceAtLeast(20f) * options.textScale.coerceIn(0.7f, 1.6f))
        }

        val baseline = topPadding + source.height + bottomPadding * 0.42f
        canvas.drawText(options.titleText.ifBlank { "人间留影铺" }, sidePadding.toFloat(), baseline, titlePaint)
        val subtitle = if (options.showExif) exifLine(context, uri, options.subtitleText) else options.subtitleText
        canvas.drawText(subtitle, sidePadding.toFloat(), baseline + titlePaint.textSize * 1.35f, metaPaint)
        return output
    }

    private fun drawLayers(
        canvas: Canvas,
        source: Bitmap,
        options: FrameRenderOptions,
        sidePadding: Int,
        topPadding: Int,
        bottomPadding: Int,
        shortSide: Int
    ) {
        options.layers.forEach { layer ->
            when (layer.type) {
                "TEXT_WATERMARK" -> drawWatermark(canvas, source, layer, options, sidePadding, topPadding, shortSide)
                "DECORATIVE_LINE" -> drawDecorativeLine(canvas, source, layer, sidePadding, topPadding, bottomPadding)
            }
        }
    }

    private fun drawWatermark(
        canvas: Canvas,
        source: Bitmap,
        layer: FrameLayerOptions,
        options: FrameRenderOptions,
        sidePadding: Int,
        topPadding: Int,
        shortSide: Int
    ) {
        val margin = (shortSide * (layer.marginPercent / 100f)).roundToInt().coerceAtLeast(16)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = layer.color
            alpha = (255 * layer.opacity.coerceIn(0f, 1f)).roundToInt().coerceIn(0, 255)
            textAlign = Paint.Align.RIGHT
            textSize = ((shortSide * 0.036f).coerceAtLeast(28f) * options.iconScale.coerceIn(0.7f, 1.6f))
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.SANS_SERIF, android.graphics.Typeface.BOLD)
        }
        val x = sidePadding + source.width - margin
        val y = topPadding + source.height - margin
        canvas.drawText(layer.text.ifBlank { "RJLP" }, x.toFloat(), y.toFloat(), paint)
    }

    private fun drawDecorativeLine(
        canvas: Canvas,
        source: Bitmap,
        layer: FrameLayerOptions,
        sidePadding: Int,
        topPadding: Int,
        bottomPadding: Int
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = layer.color
            alpha = (255 * layer.opacity.coerceIn(0f, 1f)).roundToInt().coerceIn(0, 255)
            strokeWidth = layer.strokeWidthPx.coerceIn(1f, 12f)
            strokeCap = Paint.Cap.ROUND
        }
        val startX = sidePadding.toFloat()
        val endX = startX + source.width * (layer.widthPercent.coerceIn(5f, 100f) / 100f)
        val y = topPadding + source.height + bottomPadding * 0.18f
        canvas.drawLine(startX, y, endX, y, paint)
    }

    private fun exifLine(context: Context, uri: Uri, fallback: String): String {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                val exif = ExifInterface(input)
                val model = exif.getAttribute(ExifInterface.TAG_MODEL).orEmpty()
                val aperture = exif.getAttribute(ExifInterface.TAG_F_NUMBER).orEmpty()
                val exposure = exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME).orEmpty()
                val iso = exif.getAttribute(ExifInterface.TAG_ISO_SPEED_RATINGS).orEmpty()
                listOf(model, aperturePrefix(aperture), exposure, isoPrefix(iso))
                    .filter { it.isNotBlank() }
                    .joinToString(" · ")
            }
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: fallback
    }

    private fun aperturePrefix(value: String): String {
        return if (value.isBlank()) "" else "f/$value"
    }

    private fun isoPrefix(value: String): String {
        return if (value.isBlank()) "" else "ISO $value"
    }

    private fun saveBitmap(context: Context, bitmap: Bitmap, format: ExportFormat, jpegQuality: Int): Uri {
        val name = "RJLP_${DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").format(LocalDateTime.now())}.${format.extension}"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, name)
            put(MediaStore.Images.Media.MIME_TYPE, format.mimeType)
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/人间留影铺")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val collection = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val uri = resolver.insert(collection, values) ?: error("Cannot create MediaStore item")
        resolver.openOutputStream(uri)?.use { output ->
            val compressFormat = when (format) {
                ExportFormat.JPEG -> Bitmap.CompressFormat.JPEG
                ExportFormat.PNG -> Bitmap.CompressFormat.PNG
            }
            bitmap.compress(compressFormat, jpegQuality, output)
        } ?: error("Cannot open output stream")
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        return uri
    }
}
