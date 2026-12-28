package com.suhag.poolleague.ui.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.suhag.poolleague.R
import com.suhag.poolleague.data.EarnedAwards
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ShareStandingRow(
    val rank: Int,
    val ballNumber: Int?,
    val name: String,
    val record: String,
    val winPct: String,
    val pointsText: String,
    val awards: EarnedAwards = EarnedAwards(),
    val showRankBadge: Boolean = true
)

data class ShareUpcomingRound(
    val roundNumber: Int,
    val pairA: String,
    val pairB: String,
    val breakerName: String?,
    val idleNames: String?
)

object ShareCardGenerator {

    private val ballPalette = intArrayOf(
        Color.parseColor("#EAB308"),
        Color.parseColor("#2563EB"),
        Color.parseColor("#DC2626"),
        Color.parseColor("#7C3AED"),
        Color.parseColor("#EA580C"),
        Color.parseColor("#16A34A"),
        Color.parseColor("#991B1B"),
        Color.parseColor("#1F1F1F")
    )

    fun shareStandingsCard(
        context: Context,
        title: String,
        subtitle: String,
        rows: List<ShareStandingRow>
    ): Result<Unit> = runCatching {
        val bitmap = renderBitmap(context, title, subtitle, rows)
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "8bpl_standings.png")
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
            putExtra(Intent.EXTRA_SUBJECT, "8BPL Standings — $title")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Standings"))
    }

    fun shareLiveScorecard(
        context: Context,
        title: String,
        subtitle: String,
        rows: List<ShareStandingRow>,
        upcoming: List<ShareUpcomingRound>
    ): Result<Unit> = runCatching {
        val bitmap = renderLiveScorecardBitmap(context, title, subtitle, rows, upcoming)
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "8bpl_live_scorecard.png")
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
            putExtra(Intent.EXTRA_SUBJECT, "8BPL Live Scorecard — $title")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Live Scorecard"))
    }

    private fun renderBitmap(
        context: Context,
        title: String,
        subtitle: String,
        rows: List<ShareStandingRow>
    ): Bitmap {
        val width = 1080
        val pad = 64f
        val rowHeight = 132f
        val headerHeight = 250f
        val footerHeight = 120f
        val bodyHeight = (rows.size.coerceAtLeast(1) * rowHeight) + 28f
        val height = (headerHeight + bodyHeight + footerHeight).toInt()

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Matte obsidian background
        canvas.drawColor(Color.parseColor("#0A0A0A"))

        val gold = Color.parseColor("#E5B94C")
        val textWhite = Color.parseColor("#F5F5F5")
        val textMuted = Color.parseColor("#8A8A8A")
        val cardFill = Color.parseColor("#141414")
        val cardBorder = Color.parseColor("#2A2A2A")

        // Subtle outer border hairline
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = cardBorder
        }
        canvas.drawRoundRect(RectF(24f, 24f, width - 24f, height - 24f), 28f, 28f, framePaint)

        // Top gold hairline bar
        val accentBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
        canvas.drawRoundRect(RectF(pad, 62f, pad + 64f, 68f), 3f, 3f, accentBar)

        // Optional fiery 8BPL logo on top-right
        runCatching {
            val rawLogo = BitmapFactory.decodeResource(context.resources, R.drawable.ic_pool_badge)
            val scaled = Bitmap.createScaledBitmap(rawLogo, 122, 122, true)
            canvas.drawBitmap(scaled, width - pad - 122f, 66f, null)
            scaled.recycle()
            if (rawLogo !== scaled) rawLogo.recycle()
        }

        // Title & Subtitle
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textWhite
            textSize = 54f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val kpiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 24f
            letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        canvas.drawText("8BPL • STANDINGS", pad, 108f, kpiPaint)
        canvas.drawText(title.take(22), pad, 166f, titlePaint)
        val dateText = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        canvas.drawText("$subtitle • $dateText", pad, 210f, subPaint)

        // Divider
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardBorder
            strokeWidth = 2f
        }
        canvas.drawLine(pad, headerHeight - 10f, width - pad, headerHeight - 10f, divPaint)

        // Rows
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardFill }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textWhite
            textSize = 40f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val statPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 28f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val ptsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 40f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val rankPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 30f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 36f
            textAlign = Paint.Align.CENTER
        }

        rows.forEachIndexed { idx, row ->
            val top = headerHeight + 16f + idx * rowHeight
            val bottom = top + rowHeight - 16f
            val rect = RectF(pad, top, width - pad, bottom)

            borderPaint.color = if (row.rank == 1) gold else cardBorder
            borderPaint.strokeWidth = if (row.rank == 1) 3f else 2f
            canvas.drawRoundRect(rect, 20f, 20f, cardPaint)
            canvas.drawRoundRect(rect, 20f, 20f, borderPaint)

            val cy = (top + bottom) / 2f

            // Rank circle
            val rankCx = pad + 48f
            val rankBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = when (row.rank) {
                    1 -> gold
                    2 -> Color.parseColor("#C8C8C8")
                    3 -> Color.parseColor("#CD7F32")
                    else -> Color.parseColor("#242424")
                }
            }
            canvas.drawCircle(rankCx, cy, 26f, rankBg)
            rankPaint.color = if (row.rank in 1..3) Color.parseColor("#0A0A0A") else textWhite
            canvas.drawText("${row.rank}", rankCx, cy + 10f, rankPaint)

            // Pool ball avatar (optional — omitted on All-Time Hall of Fame where balls change per session)
            val textX: Float
            if (row.ballNumber != null) {
                val ballCx = rankCx + 68f
                val bNum = if (row.ballNumber in 1..15) row.ballNumber else ((row.ballNumber - 1).mod(15) + 1)
                val isStripe = bNum in 9..15
                val ballColor = when {
                    bNum == 8 -> ballPalette[7]
                    isStripe -> ballPalette[bNum - 9]
                    else -> ballPalette[bNum - 1]
                }
                val bPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (isStripe) Color.WHITE else ballColor }
                canvas.drawCircle(ballCx, cy, 24f, bPaint)
                if (isStripe) {
                    val clipPath = Path().apply { addCircle(ballCx, cy, 24f, Path.Direction.CW) }
                    canvas.save()
                    canvas.clipPath(clipPath)
                    canvas.drawRect(ballCx - 24f, cy - 11f, ballCx + 24f, cy + 11f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ballColor })
                    canvas.restore()
                }
                val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                canvas.drawCircle(ballCx, cy, 12f, innerPaint)
                val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#111111")
                    textSize = if (bNum >= 10) 15f else 18f
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                canvas.drawText("$bNum", ballCx, cy + 6f, numPaint)
                textX = ballCx + 42f
            } else {
                textX = rankCx + 52f
            }

            // Player name & W-L / Win %
            canvas.drawText(row.name.take(18), textX, cy - 6f, namePaint)
            canvas.drawText("${row.record}  •  ${row.winPct}", textX, cy + 32f, statPaint)

            // Trophy or prank badge near right
            val badgeX = width - pad - 180f
            if (row.showRankBadge) {
                when {
                    row.rank in 1..3 -> drawCanvasTrophy(canvas, badgeX, cy, 22f, row.rank)
                    row.rank == 4 -> canvas.drawText("🍭", badgeX, cy + 13f, emojiPaint)
                    row.rank == 5 -> canvas.drawText("🍆", badgeX, cy + 13f, emojiPaint)
                    row.rank >= 6 -> canvas.drawText("💩", badgeX, cy + 13f, emojiPaint)
                }
            }

            // Right-aligned points / cups
            canvas.drawText(row.pointsText, width - pad - 30f, cy + 14f, ptsPaint)
        }

        // Footer branding
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 24f
            letterSpacing = 0.16f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("8BPL • OFFLINE 8-BALL POOL LEAGUE", width / 2f, height - 54f, footerPaint)

        return bitmap
    }

    private fun renderLiveScorecardBitmap(
        context: Context,
        title: String,
        subtitle: String,
        rows: List<ShareStandingRow>,
        upcoming: List<ShareUpcomingRound>
    ): Bitmap {
        val width = 1080
        val pad = 64f
        val rowHeight = 112f
        val upHeight = 128f
        val headerHeight = 250f
        val standingsHeight = (rows.size.coerceAtLeast(1) * rowHeight) + 64f
        val upcomingSectionHeight = if (upcoming.isEmpty()) 0f else (82f + upcoming.size * upHeight)
        val footerHeight = 116f
        val height = (headerHeight + standingsHeight + upcomingSectionHeight + footerHeight).toInt()

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#0A0A0A"))

        val gold = Color.parseColor("#E5B94C")
        val textWhite = Color.parseColor("#F5F5F5")
        val textMuted = Color.parseColor("#A3A3A3")
        val cardFill = Color.parseColor("#141414")
        val cardBorder = Color.parseColor("#262626")

        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = cardBorder
        }
        canvas.drawRoundRect(RectF(24f, 24f, width - 24f, height - 24f), 28f, 28f, framePaint)

        val accentBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold }
        canvas.drawRoundRect(RectF(pad, 62f, pad + 64f, 68f), 3f, 3f, accentBar)

        runCatching {
            val rawLogo = BitmapFactory.decodeResource(context.resources, R.drawable.ic_pool_badge)
            val scaled = Bitmap.createScaledBitmap(rawLogo, 118, 118, true)
            canvas.drawBitmap(scaled, width - pad - 118f, 66f, null)
            scaled.recycle()
            if (rawLogo !== scaled) rawLogo.recycle()
        }

        val kpiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 24f
            letterSpacing = 0.14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textWhite
            textSize = 52f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 28f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardBorder
            strokeWidth = 2f
        }

        canvas.drawText("8BPL • LIVE SCORECARD", pad, 108f, kpiPaint)
        canvas.drawText(title.take(22), pad, 166f, titlePaint)
        val dateText = SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(Date())
        canvas.drawText("$subtitle • $dateText", pad, 210f, subPaint)
        canvas.drawLine(pad, headerHeight - 10f, width - pad, headerHeight - 10f, divPaint)

        var y = headerHeight + 34f
        canvas.drawText("CURRENT STANDINGS", pad, y, kpiPaint)
        y += 24f

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardFill }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textWhite
            textSize = 36f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val statPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 26f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        val ptsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = gold
            textSize = 36f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val rankPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 32f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        rows.forEachIndexed { idx, row ->
            val top = y + idx * rowHeight
            val bottom = top + rowHeight - 14f
            val cy = (top + bottom) / 2f
            borderPaint.color = if (row.rank == 1) gold else cardBorder
            canvas.drawRoundRect(RectF(pad, top, width - pad, bottom), 16f, 16f, cardPaint)
            canvas.drawRoundRect(RectF(pad, top, width - pad, bottom), 16f, 16f, borderPaint)

            rankPaint.color = when (row.rank) {
                1 -> gold
                2 -> Color.parseColor("#C8C8C8")
                3 -> Color.parseColor("#CD7F32")
                else -> textMuted
            }
            canvas.drawText("${row.rank}", pad + 42f, cy + 12f, rankPaint)
            canvas.drawText(row.name.take(20), pad + 92f, cy - 6f, namePaint)
            canvas.drawText("${row.record}  •  ${row.winPct}", pad + 92f, cy + 28f, statPaint)
            canvas.drawText(row.pointsText, width - pad - 28f, cy + 12f, ptsPaint)
        }

        y += rows.size.coerceAtLeast(1) * rowHeight + 28f

        if (upcoming.isNotEmpty()) {
            canvas.drawText("UPCOMING MATCHES", pad, y + 20f, kpiPaint)
            y += 44f
            val rdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = gold
                textSize = 24f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val matchPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textWhite
                textSize = 31f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textMuted
                textSize = 24f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            upcoming.forEachIndexed { idx, up ->
                val top = y + idx * upHeight
                val bottom = top + upHeight - 16f
                borderPaint.color = cardBorder
                canvas.drawRoundRect(RectF(pad, top, width - pad, bottom), 16f, 16f, cardPaint)
                canvas.drawRoundRect(RectF(pad, top, width - pad, bottom), 16f, 16f, borderPaint)

                canvas.drawText("RD ${up.roundNumber.toString().padStart(2, '0')}", pad + 26f, top + 40f, rdPaint)
                canvas.drawText("${up.pairA}  vs  ${up.pairB}".take(42), pad + 128f, top + 42f, matchPaint)
                val meta = buildString {
                    up.breakerName?.let { append("BREAK: $it") }
                    if (!up.idleNames.isNullOrBlank()) {
                        if (isNotEmpty()) append("   •   ")
                        append("IDLE: ${up.idleNames}")
                    }
                }
                if (meta.isNotBlank()) {
                    canvas.drawText(meta.take(56), pad + 26f, top + 84f, metaPaint)
                }
            }
        }

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textMuted
            textSize = 24f
            letterSpacing = 0.16f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("8BPL • OFFLINE 8-BALL POOL LEAGUE", width / 2f, height - 50f, footerPaint)
        return bitmap
    }

    private fun drawCanvasTrophy(canvas: Canvas, cx: Float, cy: Float, r: Float, tier: Int) {
        val colors = when (tier) {
            1 -> intArrayOf(Color.parseColor("#FFF1B8"), Color.parseColor("#E5B94C"), Color.parseColor("#9A6B16"))
            2 -> intArrayOf(Color.parseColor("#FFFFFF"), Color.parseColor("#C8C8C8"), Color.parseColor("#666666"))
            else -> intArrayOf(Color.parseColor("#F0B27A"), Color.parseColor("#CD7F32"), Color.parseColor("#6E3A14"))
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx - r, cy - r, cx + r, cy + r, colors, null, Shader.TileMode.CLAMP)
        }
        val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.parseColor("#2B1E08")
        }
        // Bowl
        val bowl = Path().apply {
            moveTo(cx - r * 0.72f, cy - r * 0.78f)
            lineTo(cx + r * 0.72f, cy - r * 0.78f)
            cubicTo(cx + r * 0.72f, cy + r * 0.02f, cx + r * 0.35f, cy + r * 0.32f, cx, cy + r * 0.35f)
            cubicTo(cx - r * 0.35f, cy + r * 0.32f, cx - r * 0.72f, cy + r * 0.02f, cx - r * 0.72f, cy - r * 0.78f)
            close()
        }
        canvas.drawPath(bowl, paint)
        canvas.drawPath(bowl, outline)
        // Stem & base
        canvas.drawRect(cx - r * 0.14f, cy + r * 0.34f, cx + r * 0.14f, cy + r * 0.66f, paint)
        canvas.drawRoundRect(RectF(cx - r * 0.56f, cy + r * 0.64f, cx + r * 0.56f, cy + r * 0.90f), 4f, 4f, paint)
        canvas.drawRoundRect(RectF(cx - r * 0.56f, cy + r * 0.64f, cx + r * 0.56f, cy + r * 0.90f), 4f, 4f, outline)
    }
}
