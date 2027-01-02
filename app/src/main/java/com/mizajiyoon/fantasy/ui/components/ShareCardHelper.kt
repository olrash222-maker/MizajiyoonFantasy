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

/**
 * Renders a razor-sharp native 1080x1350 1v1 Story Card offscreen on a Canvas
 * using the bundled Changa / IBM Plex Sans Arabic fonts and Mizajiyoon Crimson x Obsidian palette.
 */
fun shareNativeCompareCard(
    context: Context,
    first: com.mizajiyoon.fantasy.data.StandingEntry,
    second: com.mizajiyoon.fantasy.data.StandingEntry,
    fileName: String = "mizajiyoon_1v1_hd.png",
    chooserTitle: String = "مشاركة صورة المقارنة"
) {
    try {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)

        // 1. Obsidian x Deep Crimson vertical gradient backdrop
        val bgPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(
                    android.graphics.Color.parseColor("#0F1115"),
                    android.graphics.Color.parseColor("#1A0D10"),
                    android.graphics.Color.parseColor("#2A0B10")
                ),
                floatArrayOf(0f, 0.6f, 1f),
                android.graphics.Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Subtle top crimson accent bar
        val accentPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#E11D2A")
        }
        canvas.drawRect(0f, 0f, width.toFloat(), 14f, accentPaint)

        // Load bundled brand fonts
        val changa = androidx.core.content.res.ResourcesCompat.getFont(context, com.mizajiyoon.fantasy.R.font.changa_extrabold)
            ?: android.graphics.Typeface.DEFAULT_BOLD
        val ibmBold = androidx.core.content.res.ResourcesCompat.getFont(context, com.mizajiyoon.fantasy.R.font.ibm_plex_sans_arabic_bold)
            ?: android.graphics.Typeface.DEFAULT_BOLD
        val ibmMed = androidx.core.content.res.ResourcesCompat.getFont(context, com.mizajiyoon.fantasy.R.font.ibm_plex_sans_arabic_medium)
            ?: android.graphics.Typeface.DEFAULT

        // 3. Draw crisp brand_icon_mark centered at top
        val logoRaw = android.graphics.BitmapFactory.decodeResource(context.resources, com.mizajiyoon.fantasy.R.drawable.brand_icon_mark)
        if (logoRaw != null) {
            val logoSize = 180
            val logoScaled = Bitmap.createScaledBitmap(logoRaw, logoSize, logoSize, true)
            canvas.drawBitmap(logoScaled, (width - logoSize) / 2f, 70f, null)
        }

        // 4. Title & Subtitle
        val titlePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 54f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = changa
        }
        canvas.drawText("فانتازي المزاجيين", width / 2f, 320f, titlePaint)

        val subPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#E11D2A")
            textSize = 34f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = ibmBold
        }
        canvas.drawText("مقارنة 1v1 • وجهاً لوجه", width / 2f, 378f, subPaint)

        // 5. Main card surface
        val cardPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#171A21")
        }
        val strokePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#2A2F3A")
            style = android.graphics.Paint.Style.STROKE
            strokeWidth = 3f
        }
        val cardRect = android.graphics.RectF(64f, 430f, width - 64f, 1180f)
        canvas.drawRoundRect(cardRect, 40f, 40f, cardPaint)
        canvas.drawRoundRect(cardRect, 40f, 40f, strokePaint)

        // VS Badge in center
        val vsBg = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#E11D2A")
        }
        canvas.drawCircle(width / 2f, 565f, 48f, vsBg)
        val vsText = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 34f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = changa
        }
        canvas.drawText("VS", width / 2f, 578f, vsText)

        // Manager names
        val namePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 38f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = ibmBold
        }
        val teamPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#9CA3AF")
            textSize = 26f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = ibmMed
        }
        canvas.drawText(first.playerName.split(" ").firstOrNull() ?: first.entryName, 290f, 560f, namePaint)
        canvas.drawText(first.entryName.take(18), 290f, 602f, teamPaint)

        canvas.drawText(second.playerName.split(" ").firstOrNull() ?: second.entryName, width - 290f, 560f, namePaint)
        canvas.drawText(second.entryName.take(18), width - 290f, 602f, teamPaint)

        // Helper for comparison rows
        fun drawMetricRow(label: String, leftVal: String, rightVal: String, leftNum: Int, rightNum: Int, y: Float) {
            val lPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = if (leftNum >= rightNum) android.graphics.Color.parseColor("#10B981") else android.graphics.Color.WHITE
                textSize = 42f
                textAlign = android.graphics.Paint.Align.CENTER
                typeface = changa
            }
            val rPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = if (rightNum >= leftNum) android.graphics.Color.parseColor("#10B981") else android.graphics.Color.WHITE
                textSize = 42f
                textAlign = android.graphics.Paint.Align.CENTER
                typeface = changa
            }
            val lblPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.parseColor("#9CA3AF")
                textSize = 26f
                textAlign = android.graphics.Paint.Align.CENTER
                typeface = ibmMed
            }
            canvas.drawText(leftVal, 290f, y, lPaint)
            canvas.drawText(label, width / 2f, y - 6f, lblPaint)
            canvas.drawText(rightVal, width - 290f, y, rPaint)
        }

        drawMetricRow("الإجمالي", "${first.total}", "${second.total}", first.total, second.total, 740f)
        drawMetricRow("الجولة", "${first.eventTotal}", "${second.eventTotal}", first.eventTotal, second.eventTotal, 870f)
        drawMetricRow("المركز", "#${first.rank}", "#${second.rank}", -first.rank, -second.rank, 1000f)

        // 6. Summary pill at bottom of card
        val diff = first.total - second.total
        val summary = when {
            diff > 0 -> "${first.entryName} متفوق بفارق $diff ن"
            diff < 0 -> "${second.entryName} متفوق بفارق ${-diff} ن"
            else -> "تعادل تام في النقاط!"
        }
        val pillPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#E11D2A")
        }
        canvas.drawRoundRect(android.graphics.RectF(140f, 1065f, width - 140f, 1138f), 36f, 36f, pillPaint)
        val sumPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 30f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = ibmBold
        }
        canvas.drawText(summary, width / 2f, 1112f, sumPaint)

        // 7. Footer
        val footPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#9CA3AF")
            textSize = 24f
            textAlign = android.graphics.Paint.Align.CENTER
            typeface = ibmMed
        }
        canvas.drawText("تطبيق دوري فانتازي المزاجيين • HD", width / 2f, 1265f, footPaint)

        // Save PNG & share
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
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
