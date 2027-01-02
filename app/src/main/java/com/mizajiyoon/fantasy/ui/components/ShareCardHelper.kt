package com.mizajiyoon.fantasy.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * Saves a Compose ImageBitmap as a high-quality PNG in cacheDir and launches the Android share sheet.
 */
fun shareBitmapAsPng(
    context: Context,
    imageBitmap: ImageBitmap,
    fileName: String = "mizajiyoon_card.png",
    chooserTitle: String = "مشاركة البطاقة"
) {
    try {
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, fileName)
        val highRes = ensureHighResBitmap(imageBitmap.asAndroidBitmap(), minWidth = 1440)
        FileOutputStream(file).use { out ->
            highRes.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    } catch (_: Exception) {
        // fail gracefully
    }
}

/**
 * Shares a rendered Story Card PNG to WhatsApp / X with an optional caption,
 * falling back to the standard Android share sheet if the target app is unavailable.
 */
fun shareStoryCardForSocial(
    context: Context,
    imageBitmap: ImageBitmap,
    captionText: String,
    targetPackage: String? = null,
    fileName: String = "mizajiyoon_story_card.png",
    chooserTitle: String = "مشاركة بطاقة القصة"
) {
    try {
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, fileName)
        val highRes = ensureHighResBitmap(imageBitmap.asAndroidBitmap(), minWidth = 1440)
        FileOutputStream(file).use { out ->
            highRes.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val baseIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            if (captionText.isNotBlank()) {
                putExtra(Intent.EXTRA_TEXT, captionText)
            }
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        if (!targetPackage.isNullOrBlank()) {
            baseIntent.setPackage(targetPackage)
            if (baseIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(baseIntent)
                return
            }
            baseIntent.setPackage(null)
        }
        context.startActivity(Intent.createChooser(baseIntent, chooserTitle))
    } catch (_: Exception) {
        // fail gracefully
    }
}

fun buildRoundSummaryCaption(
    leagueName: String,
    roundLabel: String,
    statusLine: String,
    highlights: List<String> = emptyList()
): String = buildString {
    appendLine("🏆 $leagueName — $roundLabel")
    if (statusLine.isNotBlank()) appendLine(statusLine)
    highlights.take(5).forEach { line ->
        appendLine("• $line")
    }
    append("#فانتازي_المزاجيين #FPL")
}

private fun ensureHighResBitmap(source: Bitmap, minWidth: Int = 1440): Bitmap {
    if (source.width <= 0 || source.height <= 0 || source.width >= minWidth) {
        return source
    }
    val scale = minWidth.toFloat() / source.width.toFloat()
    val targetHeight = (source.height * scale).toInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(source, minWidth, targetHeight, true)
}
