package com.suhag.poolleague.ui.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.core.content.FileProvider
import com.suhag.poolleague.R
import com.suhag.poolleague.data.EarnedAwards
import com.suhag.poolleague.data.PlayerAchievementSummary
import com.suhag.poolleague.data.PlayerChemistry
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class CareerBgPreset(
    val id: String,
    val label: String,
    val topColorHex: String,
    val bottomColorHex: String,
    val accentHex: String
) {
    DEFAULT("DEFAULT", "OBSIDIAN", "#141414", "#0A0A0A", "#3A3A3A"),
    GOLD("GOLD", "GOLD", "#2B200B", "#0A0A0A", "#E5B94C"),
    CRIMSON("CRIMSON", "CRIMSON", "#2E0E10", "#0A0A0A", "#E5484D"),
    EMERALD("EMERALD", "EMERALD", "#0B261B", "#0A0A0A", "#22A06B"),
    STEEL("STEEL", "STEEL", "#0E1E2E", "#0A0A0A", "#4C9AFF"),
    PURPLE("PURPLE", "VIOLET", "#211230", "#0A0A0A", "#A855F7");

    val topComposeColor: ComposeColor get() = ComposeColor(Color.parseColor(topColorHex))
    val bottomComposeColor: ComposeColor get() = ComposeColor(Color.parseColor(bottomColorHex))
    val accentComposeColor: ComposeColor get() = ComposeColor(Color.parseColor(accentHex))

    companion object {
        fun fromId(raw: String?): CareerBgPreset {
            val key = raw?.trim()?.uppercase(Locale.US) ?: "DEFAULT"
            return entries.firstOrNull { it.id == key } ?: DEFAULT
        }
    }
}

object CareerCardHelper {

    private const val MAX_WIDTH_PX = 1080
    private const val JPEG_QUALITY = 80

    fun safeFileKey(playerId: String): String =
        playerId.trim().lowercase(Locale.US).replace(Regex("[^a-z0-9_-]"), "_").ifBlank { "player" }

    fun targetPhotoFile(context: Context, playerId: String): File =
        File(context.filesDir, "career_bg_${safeFileKey(playerId)}.jpg")

    /**
     * Decodes a Photo Picker URI, fixes EXIF orientation, downscales to max 1080px wide,
     * and saves a compressed JPEG (quality 80) into app-private filesDir.
     */
    fun importAndSavePhoto(context: Context, uri: Uri, playerId: String): Result<String> = runCatching {
        val resolver = context.contentResolver

        // Pass 1: read dimensions only
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val srcW = bounds.outWidth
        val srcH = bounds.outHeight
        require(srcW > 0 && srcH > 0) { "Could not read image dimensions" }

        var sample = 1
        while (srcW / sample > MAX_WIDTH_PX * 2 || srcH / sample > MAX_WIDTH_PX * 2) {
            sample *= 2
        }

        // Pass 2: decode sampled bitmap
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: error("Failed to decode image")

        // Read EXIF orientation if available
        val rotationDeg = runCatching {
            resolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)

        val oriented = if (rotationDeg != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDeg) }
            val rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (rotated !== decoded) decoded.recycle()
            rotated
        } else {
            decoded
        }

        val finalBitmap = if (oriented.width > MAX_WIDTH_PX) {
            val targetH = ((oriented.height.toFloat() * MAX_WIDTH_PX) / oriented.width).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(oriented, MAX_WIDTH_PX, targetH, true)
            if (scaled !== oriented) oriented.recycle()
            scaled
        } else {
            oriented
        }

        val outFile = targetPhotoFile(context, playerId)
        FileOutputStream(outFile).use { fos ->
            finalBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
        }
        finalBitmap.recycle()
        outFile.absolutePath
    }

    fun loadLocalBitmap(path: String?): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists() || !file.isFile) return null
        return runCatching {
            BitmapFactory.decodeFile(file.absolutePath)
        }.getOrNull()
    }

    fun deleteLocalPhotoIfOwned(context: Context, path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            val filesDirPath = context.filesDir.canonicalPath
            if (file.exists() && file.canonicalPath.startsWith(filesDirPath)) {
                file.delete()
            }
        }
    }

    /**
     * Renders and shares a high-contrast Swiss-brutalist Player Career Card PNG
     * including the player's chosen background theme or compressed local photo + dark scrim.
     */
    fun shareCareerCard(
        context: Context,
        chemistry: PlayerChemistry,
        isOverseas: Boolean,
        isCareerView: Boolean,
        bgTheme: String,
        bgImagePath: String?,
        achievementSummary: PlayerAchievementSummary?
    ): Result<Unit> = runCatching {
        val bitmap = renderCareerCardBitmap(
            context = context,
            chemistry = chemistry,
            isOverseas = isOverseas,
            isCareerView = isCareerView,
            bgTheme = bgTheme,
            bgImagePath = bgImagePath,
            achievementSummary = achievementSummary
        )
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "8bpl_career_card.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "8BPL Career Card — ${chemistry.playerName}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Career Card"))
    }

    private fun renderCareerCardBitmap(
        context: Context,
        chemistry: PlayerChemistry,
        isOverseas: Boolean,
        isCareerView: Boolean,
        bgTheme: String,
        bgImagePath: String?,
        achievementSummary: PlayerAchievementSummary?
    ): Bitmap {
        val width = 1080
        val height = 1120
        val pad = 64f
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val preset = CareerBgPreset.fromId(bgTheme)
        val bgColorDark = Color.parseColor("#0A0A0A")
        val gold = Color.parseColor("#E5B94C")
        val white = Color.parseColor("#F5F5F5")
        val muted = Color.parseColor("#B0B0B0")
        val cardFill = Color.argb(117, 18, 18, 18) // #121212 at 46% alpha glass fill
        val cardBorder = Color.argb(31, 255, 255, 255) // White at 12% alpha hairline glass border

        // Base background: local photo or preset gradient + subtle hairline grid
        val customBmp = loadLocalBitmap(bgImagePath)
        if (customBmp != null) {
            drawCenterCrop(canvas, customBmp, width, height)
            customBmp.recycle()
        } else {
            val grad = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor(preset.topColorHex), Color.parseColor(preset.bottomColorHex)),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), Paint().apply { shader = grad })
            val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor(preset.accentHex)
                alpha = 38
                strokeWidth = 1.5f
            }
            var gx = 0f
            while (gx <= width) {
                canvas.drawLine(gx, 0f, gx, height.toFloat(), gridPaint)
                gx += 72f
            }
            var gy = 0f
            while (gy <= height) {
                canvas.drawLine(0f, gy, width.toFloat(), gy, gridPaint)
                gy += 72f
            }
        }

        // Lighter dark gradient scrim (#0A0A0A at 38% -> 50% -> 62% alpha) so background shows through cleanly
        val scrimPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(
                    Color.argb(97, 10, 10, 10),  // 38%
                    Color.argb(128, 10, 10, 10), // 50%
                    Color.argb(158, 10, 10, 10)  // 62%
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrimPaint)

        // Outer Swiss-brutalist hairline frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = Color.parseColor("#4DFFFFFF")
        }
        canvas.drawRoundRect(RectF(28f, 28f, width - 28f, height - 28f), 28f, 28f, framePaint)

        // Top accent bar
        canvas.drawRoundRect(RectF(pad, 68f, pad + 64f, 75f), 3f, 3f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold })

        // Optional logo
        runCatching {
            val rawLogo = BitmapFactory.decodeResource(context.resources, R.drawable.ic_pool_badge)
            val scaled = Bitmap.createScaledBitmap(rawLogo, 110, 110, true)
            canvas.drawBitmap(scaled, width - pad - 110f, 74f, null)
            scaled.recycle()
            if (rawLogo !== scaled) rawLogo.recycle()
        }

        val kpiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 24f
            letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = white
            textSize = 62f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 26f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isOverseas) Color.parseColor("#33E5B94C") else Color.parseColor("#2AFFFFFF")
        }
        val pillText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isOverseas) gold else white
            textSize = 22f
            letterSpacing = 0.08f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val tagText = if (isCareerView) "8BPL • PLAYER CAREER CARD" else "8BPL • TONIGHT'S CHEMISTRY"
        canvas.drawText(tagText, pad, 118f, kpiPaint)

        val displayName = if (isOverseas) "${chemistry.playerName} ✈️" else chemistry.playerName
        canvas.drawText(displayName.take(18), pad, 190f, namePaint)

        val statusLabel = if (isOverseas) "OVERSEAS" else "NATIVE"
        val badgeW = pillText.measureText(statusLabel) + 34f
        canvas.drawRoundRect(RectF(pad, 214f, pad + badgeW, 256f), 8f, 8f, pillBg)
        canvas.drawText(statusLabel, pad + 17f, 243f, pillText)

        // Win % hero right
        val winPctText = String.format(Locale.US, "%.0f%%", chemistry.winPct)
        val winBigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 74f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val winLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = muted
            textSize = 22f
            textAlign = Paint.Align.RIGHT
            letterSpacing = 0.12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(winPctText, width - pad, 290f, winBigPaint)
        canvas.drawText("WIN RATE", width - pad, 322f, winLabelPaint)

        // Trophy strip (glasslike pill)
        var y = 376f
        canvas.drawLine(pad, y - 34f, width - pad, y - 34f, Paint().apply { color = cardBorder; strokeWidth = 2f })
        canvas.drawText("TROPHY CASE", pad, y, kpiPaint)
        y += 22f
        val trophyRect = RectF(pad, y, width - pad, y + 66f)
        canvas.drawRoundRect(trophyRect, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardFill })
        canvas.drawRoundRect(trophyRect, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f; color = cardBorder })
        drawTrophyStripLine(canvas, pad + 26f, y + 43f, chemistry.awards, white)

        // Achievement pills (right side of trophy strip)
        achievementSummary?.let { sum ->
            val achPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = white
                textSize = 23f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val rightX = width - pad - 24f
            val mText = "MANUAL: ${sum.manualCount}"
            val aText = "AUTO: ${sum.autoCount}"
            achPaint.textAlign = Paint.Align.RIGHT
            achPaint.color = muted
            canvas.drawText(mText, rightX, y + 42f, achPaint)
            achPaint.color = gold
            canvas.drawText(aText, rightX - achPaint.measureText(mText) - 26f, y + 42f, achPaint)
        }
        y += 32f

        // 2x2 Career KPI Grid
        y += 72f
        val gap = 22f
        val boxW = (width - pad * 2f - gap) / 2f
        val boxH = 148f
        val kpis = listOf(
            Triple("TOTAL W–L", "${chemistry.totalWins}–${chemistry.totalLosses}", white),
            Triple("NIGHTS PLAYED", "${chemistry.nightsPlayed}", white),
            Triple("BEST STREAK", "${chemistry.bestStreak}W", gold),
            Triple("BREAKS", "${chemistry.breaksCount}", white)
        )
        kpis.forEachIndexed { idx, (label, value, col) ->
            val r = idx / 2
            val colIdx = idx % 2
            val left = pad + colIdx * (boxW + gap)
            val top = y + r * (boxH + gap)
            val rect = RectF(left, top, left + boxW, top + boxH)
            canvas.drawRoundRect(rect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardFill })
            canvas.drawRoundRect(rect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f; color = cardBorder })

            val lPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = muted
                textSize = 22f
                letterSpacing = 0.1f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val vPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = col
                textSize = 48f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            canvas.drawText(label, rect.centerX(), top + 52f, lPaint)
            canvas.drawText(value, rect.centerX(), top + 112f, vPaint)
        }

        // Rivalries row
        y += boxH * 2f + gap + 56f
        canvas.drawText("RIVALRIES & CHEMISTRY", pad, y, kpiPaint)
        y += 26f
        val rGap = 16f
        val rW = (width - pad * 2f - rGap * 2f) / 3f
        val rH = 148f
        val unbeaten = chemistry.opponentBreakdown.none { it.losses > 0 } && chemistry.totalWins > 0
        val rivals = listOf(
            Triple("BEST DUO", chemistry.bestPartner?.otherPlayerName ?: "—", chemistry.bestPartner?.let { "${it.wins}W–${it.losses}L" } ?: ""),
            Triple("FAV VICTIM", chemistry.favoriteVictim?.otherPlayerName ?: "—", chemistry.favoriteVictim?.let { "${it.wins}W–${it.losses}L" } ?: ""),
            Triple(
                "NEMESIS",
                chemistry.nemesis?.otherPlayerName ?: if (unbeaten) "Unbeaten" else "None",
                chemistry.nemesis?.let { "${it.wins}W–${it.losses}L" } ?: ""
            )
        )
        rivals.forEachIndexed { idx, (label, who, rec) ->
            val left = pad + idx * (rW + rGap)
            val rect = RectF(left, y, left + rW, y + rH)
            val rivalBorder = when {
                idx == 0 -> Color.argb(if (chemistry.bestPartner != null) 184 else 90, 229, 185, 76)
                idx == 2 && chemistry.nemesis != null -> Color.argb(184, 229, 72, 77)
                else -> cardBorder
            }
            canvas.drawRoundRect(rect, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardFill })
            canvas.drawRoundRect(rect, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f; color = rivalBorder })
            val tPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (idx == 0) gold else if (idx == 2 && chemistry.nemesis != null) Color.parseColor("#E5484D") else muted
                textSize = 20f
                textAlign = Paint.Align.CENTER
                letterSpacing = 0.08f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val wPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = white
                textSize = 30f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val rcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = muted
                textSize = 22f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }
            canvas.drawText(label, rect.centerX(), y + 42f, tPaint)
            canvas.drawText(who.take(12), rect.centerX(), y + 90f, wPaint)
            if (rec.isNotEmpty()) {
                canvas.drawText(rec, rect.centerX(), y + 124f, rcPaint)
            }
        }

        // Footer
        val dateText = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        canvas.drawText(
            "8BPL • OFFLINE 8-BALL POOL LEAGUE • $dateText",
            width / 2f,
            height - 54f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = muted
                textSize = 22f
                letterSpacing = 0.14f
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
        )
        // Use bgColorDark reference cleanly
        if (bitmap.isRecycled) canvas.drawColor(bgColorDark)
        return bitmap
    }

    private fun drawCenterCrop(canvas: Canvas, src: Bitmap, dstW: Int, dstH: Int) {
        val scale = maxOf(dstW.toFloat() / src.width, dstH.toFloat() / src.height)
        val cropW = (dstW / scale).toInt().coerceAtMost(src.width)
        val cropH = (dstH / scale).toInt().coerceAtMost(src.height)
        val left = (src.width - cropW) / 2
        val top = (src.height - cropH) / 2
        val srcRect = Rect(left, top, left + cropW, top + cropH)
        val dstRect = Rect(0, 0, dstW, dstH)
        canvas.drawBitmap(src, srcRect, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun drawTrophyStripLine(canvas: Canvas, startX: Float, baselineY: Float, awards: EarnedAwards, textCol: Int) {
        var x = startX
        val countPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textCol
            textSize = 28f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 30f
        }
        val trophies = listOf(1 to awards.goldCount, 2 to awards.silverCount, 3 to awards.bronzeCount)
        trophies.forEach { (tier, count) ->
            drawMiniTrophy(canvas, x + 14f, baselineY - 10f, 16f, tier)
            x += 36f
            canvas.drawText("$count", x, baselineY, countPaint)
            x += countPaint.measureText("$count") + 28f
        }
        listOf("🪣" to awards.bucketCount, "🍆" to awards.eggplantCount, "💩" to awards.lastCount).forEach { (emoji, count) ->
            canvas.drawText(emoji, x, baselineY + 2f, emojiPaint)
            x += 38f
            canvas.drawText("$count", x, baselineY, countPaint)
            x += countPaint.measureText("$count") + 28f
        }
    }

    private fun drawMiniTrophy(canvas: Canvas, cx: Float, cy: Float, r: Float, tier: Int) {
        val colors = when (tier) {
            1 -> intArrayOf(Color.parseColor("#FFF1B8"), Color.parseColor("#E5B94C"), Color.parseColor("#9A6B16"))
            2 -> intArrayOf(Color.parseColor("#FFFFFF"), Color.parseColor("#C8C8C8"), Color.parseColor("#666666"))
            else -> intArrayOf(Color.parseColor("#F0B27A"), Color.parseColor("#CD7F32"), Color.parseColor("#6E3A14"))
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, colors, null, Shader.TileMode.CLAMP)
        }
        val bowl = Path().apply {
            moveTo(cx - r * 0.72f, cy - r * 0.78f)
            lineTo(cx + r * 0.72f, cy - r * 0.78f)
            cubicTo(cx + r * 0.72f, cy + r * 0.02f, cx + r * 0.35f, cy + r * 0.32f, cx, cy + r * 0.35f)
            cubicTo(cx - r * 0.35f, cy + r * 0.32f, cx - r * 0.72f, cy + r * 0.02f, cx - r * 0.72f, cy - r * 0.78f)
            close()
        }
        canvas.drawPath(bowl, paint)
        canvas.drawRect(cx - r * 0.14f, cy + r * 0.34f, cx + r * 0.14f, cy + r * 0.66f, paint)
        canvas.drawRoundRect(RectF(cx - r * 0.56f, cy + r * 0.64f, cx + r * 0.56f, cy + r * 0.90f), 3f, 3f, paint)
    }
}
