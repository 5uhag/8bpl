package com.suhag.poolleague.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suhag.poolleague.data.EarnedAwards
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FeltCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PoolTheme.colors.card,
    borderColor: Color = PoolTheme.colors.cardBorder,
    borderWidth: Dp = 1.dp,
    elevation: Dp = PoolTheme.colors.cardElevation,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    if (onClick != null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = elevation,
            onClick = onClick
        ) {
            Column(modifier = Modifier.padding(14.dp), content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = elevation
        ) {
            Column(modifier = Modifier.padding(14.dp), content = content)
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    val c = PoolTheme.colors
    val barColor = accentColor ?: c.accent
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(13.dp)
                    .background(barColor, RoundedCornerShape(2.dp))
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelMedium,
                color = c.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        trailing?.invoke()
    }
}

@Composable
fun StatusBadge(
    text: String,
    textColor: Color = PoolTheme.colors.gold,
    bgColor: Color = PoolTheme.colors.goldSoft,
    borderColor: Color? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .then(
                if (borderColor != null) Modifier.border(1.dp, borderColor, RoundedCornerShape(6.dp))
                else Modifier
            )
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(Locale.getDefault()),
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1
        )
    }
}

@Composable
fun RankCircle(
    rank: Int,
    neutral: Boolean = false,
    podiumMetallic: Boolean = false,
    sizeDp: Int = 26
) {
    val c = PoolTheme.colors
    val (bg, fg, borderCol) = when {
        neutral -> Triple(c.cardRaised, c.textSecondary, c.cardBorder)
        podiumMetallic && rank == 1 -> Triple(Color(0xFFE5B94C), Color(0xFF1A1405), Color(0xFFF7DB88))
        podiumMetallic && rank == 2 -> Triple(Color(0xFFBAC6C2), Color(0xFF141A18), Color(0xFFE3ECE9))
        podiumMetallic && rank == 3 -> Triple(Color(0xFFCD8A55), Color(0xFF1D1108), Color(0xFFEAB387))
        rank == 1 -> Triple(c.gold, if (c.isDark) Color(0xFF0A0A0A) else Color.White, c.gold)
        rank in 2..4 -> Triple(c.cardRaised, c.textPrimary, c.cardBorderStrong)
        else -> Triple(c.dangerSoft, c.danger, c.danger.copy(alpha = 0.45f))
    }
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(
                if (podiumMetallic && rank in 1..3) {
                    Brush.linearGradient(
                        colors = listOf(borderCol, bg, bg.copy(alpha = 0.85f))
                    )
                } else {
                    Brush.linearGradient(listOf(bg, bg))
                }
            )
            .border(1.dp, borderCol, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "$rank",
            style = MaterialTheme.typography.labelSmall.tabular().copy(
                fontSize = (sizeDp * 0.42f).sp,
                fontWeight = FontWeight.Black
            ),
            color = fg
        )
    }
}

private val BilliardBallColors = listOf(
    Color(0xFFEAB308), // 1 - Yellow
    Color(0xFF2563EB), // 2 - Blue
    Color(0xFFDC2626), // 3 - Red
    Color(0xFF7C3AED), // 4 - Purple
    Color(0xFFEA580C), // 5 - Orange
    Color(0xFF16A34A), // 6 - Green
    Color(0xFF991B1B), // 7 - Maroon
    Color(0xFF171717)  // 8 - Black
)

/**
 * Glossy numbered billiard ball avatar drawn with pure Compose Canvas.
 */
@Composable
fun PoolBallAvatar(
    ballNumber: Int,
    modifier: Modifier = Modifier,
    sizeDp: Int = 22
) {
    val safeNum = ((ballNumber - 1).mod(BilliardBallColors.size))
    val baseColor = BilliardBallColors[safeNum]
    val rimColor = if (baseColor == Color(0xFF171717)) Color(0xFF4B5550) else baseColor.copy(alpha = 0.5f)
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .border(0.6.dp, rimColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(sizeDp.dp)) {
            val r = size.minDimension / 2f
            // Glossy sphere gradient
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        baseColor.copy(alpha = 0.92f).let {
                            Color(
                                red = (it.red + 0.35f).coerceAtMost(1f),
                                green = (it.green + 0.35f).coerceAtMost(1f),
                                blue = (it.blue + 0.35f).coerceAtMost(1f)
                            )
                        },
                        baseColor,
                        Color.Black.copy(alpha = 0.85f)
                    ),
                    center = Offset(r * 0.68f, r * 0.6f),
                    radius = r * 1.45f
                ),
                radius = r
            )
            // White number circle
            drawCircle(
                color = Color(0xFFFDFDFD),
                radius = r * 0.52f,
                center = Offset(r, r)
            )
            // Top-left specular highlight
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(r * 0.55f, r * 0.42f),
                    radius = r * 0.48f
                ),
                radius = r * 0.48f,
                center = Offset(r * 0.55f, r * 0.42f)
            )
        }
        Text(
            text = "$ballNumber",
            style = MaterialTheme.typography.labelSmall.tabular().copy(
                fontSize = (sizeDp * 0.42f).sp,
                lineHeight = (sizeDp * 0.42f).sp,
                fontWeight = FontWeight.Black
            ),
            color = Color(0xFF111111)
        )
    }
}

/**
 * Custom Canvas-drawn 3D metallic trophy icon for 1st (Gold), 2nd (Silver), and 3rd (Bronze).
 * Features curved handles, flared bowl, thin stem, stepped pedestal base, left specular highlight,
 * crisp dark hairline outline, and subtle centered rank numeral inside the bowl.
 */
@Composable
fun MetallicTrophyIcon(
    tier: Int,
    size: Dp = 20.dp,
    showNumeral: Boolean = true,
    modifier: Modifier = Modifier
) {
    val gradientStops = when (tier) {
        1 -> listOf(
            Color(0xFFFFF1B8),
            Color(0xFFE5B94C),
            Color(0xFFC49022),
            Color(0xFF9A6B16)
        )
        2 -> listOf(
            Color(0xFFFFFFFF),
            Color(0xFFC8C8C8),
            Color(0xFF9A9A9A),
            Color(0xFF666666)
        )
        else -> listOf(
            Color(0xFFF0B27A),
            Color(0xFFCD7F32),
            Color(0xFF9E5A1E),
            Color(0xFF6E3A14)
        )
    }
    val outlineColor = when (tier) {
        1 -> Color(0xFF4A3106)
        2 -> Color(0xFF333333)
        else -> Color(0xFF3A1D08)
    }
    val inkColor = when (tier) {
        1 -> Color(0xFF3B2604)
        2 -> Color(0xFF222222)
        else -> Color(0xFF2F1606)
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val strokeW = (w * 0.045f).coerceAtLeast(0.8f)
            val metalBrush = Brush.linearGradient(
                colors = gradientStops,
                start = Offset(w * 0.16f, h * 0.08f),
                end = Offset(w * 0.84f, h * 0.90f)
            )
            val handleStroke = Stroke(
                width = (w * 0.095f).coerceAtLeast(1.4f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
            val handleOutline = Stroke(
                width = (w * 0.095f + strokeW * 1.4f).coerceAtLeast(2.2f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            // Left & right curved handles (outline then metallic fill)
            val leftHandle = Path().apply {
                moveTo(w * 0.24f, h * 0.22f)
                cubicTo(w * 0.03f, h * 0.20f, w * 0.03f, h * 0.49f, w * 0.28f, h * 0.48f)
            }
            val rightHandle = Path().apply {
                moveTo(w * 0.76f, h * 0.22f)
                cubicTo(w * 0.97f, h * 0.20f, w * 0.97f, h * 0.49f, w * 0.72f, h * 0.48f)
            }
            drawPath(leftHandle, color = outlineColor, style = handleOutline)
            drawPath(rightHandle, color = outlineColor, style = handleOutline)
            drawPath(leftHandle, brush = metalBrush, style = handleStroke)
            drawPath(rightHandle, brush = metalBrush, style = handleStroke)

            // Flared cup bowl silhouette
            val bowl = Path().apply {
                moveTo(w * 0.21f, h * 0.12f)
                lineTo(w * 0.79f, h * 0.12f)
                cubicTo(w * 0.79f, h * 0.42f, w * 0.67f, h * 0.59f, w * 0.50f, h * 0.61f)
                cubicTo(w * 0.33f, h * 0.59f, w * 0.21f, h * 0.42f, w * 0.21f, h * 0.12f)
                close()
            }
            drawPath(bowl, brush = metalBrush)

            // Thin tapered stem
            val stem = Path().apply {
                moveTo(w * 0.44f, h * 0.59f)
                lineTo(w * 0.56f, h * 0.59f)
                lineTo(w * 0.54f, h * 0.75f)
                lineTo(w * 0.46f, h * 0.75f)
                close()
            }
            drawPath(stem, brush = metalBrush)
            drawPath(stem, color = outlineColor, style = Stroke(width = strokeW * 0.85f, join = StrokeJoin.Round))

            // Stepped pedestal base (upper collar + wide lower plinth)
            val collarTop = h * 0.74f
            drawRoundRect(
                brush = metalBrush,
                topLeft = Offset(w * 0.34f, collarTop),
                size = Size(w * 0.32f, h * 0.085f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
            drawRoundRect(
                color = outlineColor,
                topLeft = Offset(w * 0.34f, collarTop),
                size = Size(w * 0.32f, h * 0.085f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                style = Stroke(width = strokeW * 0.85f)
            )

            val plinthTop = h * 0.82f
            drawRoundRect(
                brush = metalBrush,
                topLeft = Offset(w * 0.23f, plinthTop),
                size = Size(w * 0.54f, h * 0.105f),
                cornerRadius = CornerRadius(w * 0.035f, w * 0.035f)
            )
            drawRoundRect(
                color = outlineColor,
                topLeft = Offset(w * 0.23f, plinthTop),
                size = Size(w * 0.54f, h * 0.105f),
                cornerRadius = CornerRadius(w * 0.035f, w * 0.035f),
                style = Stroke(width = strokeW * 0.9f)
            )

            // Subtle left-side specular highlight strip on the bowl
            val highlight = Path().apply {
                moveTo(w * 0.30f, h * 0.17f)
                cubicTo(w * 0.30f, h * 0.34f, w * 0.34f, h * 0.45f, w * 0.40f, h * 0.52f)
            }
            drawPath(
                highlight,
                color = Color.White.copy(alpha = if (tier == 2) 0.72f else 0.48f),
                style = Stroke(width = (w * 0.055f).coerceAtLeast(1f), cap = StrokeCap.Round)
            )

            // Bowl rim & crisp hairline outline
            drawPath(bowl, color = outlineColor, style = Stroke(width = strokeW, join = StrokeJoin.Round))
            drawRoundRect(
                brush = metalBrush,
                topLeft = Offset(w * 0.18f, h * 0.095f),
                size = Size(w * 0.64f, h * 0.06f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
            drawRoundRect(
                color = outlineColor,
                topLeft = Offset(w * 0.18f, h * 0.095f),
                size = Size(w * 0.64f, h * 0.06f),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f),
                style = Stroke(width = strokeW * 0.85f)
            )
        }

        if (showNumeral && size >= 15.dp) {
            Text(
                text = "$tier",
                style = MaterialTheme.typography.labelSmall.tabular().copy(
                    fontSize = (size.value * 0.36f).sp,
                    lineHeight = (size.value * 0.36f).sp,
                    fontWeight = FontWeight.Black
                ),
                color = inkColor,
                modifier = Modifier.padding(bottom = size * 0.24f)
            )
        }
    }
}

/**
 * Icon-only rank reward badge (zero text labels, zero pill border/background):
 * - 1st: Custom metallic Gold Trophy Canvas icon
 * - 2nd: Custom metallic Silver Trophy Canvas icon
 * - 3rd: Custom metallic Bronze Trophy Canvas icon
 * - 4th: 🪣
 * - 5th: 🍆
 * - 6th+ (or last in 6+): 💩
 */
@Composable
fun RankRewardBadge(
    rank: Int,
    totalPlayers: Int = 6,
    sizeDp: Int = 18,
    modifier: Modifier = Modifier
) {
    when {
        rank in 1..3 -> MetallicTrophyIcon(
            tier = rank,
            size = sizeDp.dp,
            showNumeral = sizeDp >= 15,
            modifier = modifier
        )
        rank == 4 -> Text(
            text = "🪣",
            fontSize = (sizeDp - 2).sp,
            lineHeight = sizeDp.sp,
            modifier = modifier
        )
        rank == 5 -> Text(
            text = "🍆",
            fontSize = (sizeDp - 2).sp,
            lineHeight = sizeDp.sp,
            modifier = modifier
        )
        rank >= 6 || (totalPlayers >= 6 && rank == totalPlayers) -> Text(
            text = "💩",
            fontSize = (sizeDp - 2).sp,
            lineHeight = sizeDp.sp,
            modifier = modifier
        )
    }
}

/**
 * Compact horizontal row of ONLY the earned placement awards for a player across all completed tournaments.
 * Appends tabular ×2, ×3 only when count > 1.
 */
@Composable
fun EarnedAwardsRow(
    awards: EarnedAwards,
    iconSizeDp: Int = 19,
    modifier: Modifier = Modifier
) {
    if (awards.isEmpty) return
    val c = PoolTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        val entries = listOf(
            1 to awards.goldCount,
            2 to awards.silverCount,
            3 to awards.bronzeCount,
            4 to awards.bucketCount,
            5 to awards.eggplantCount,
            6 to awards.lastCount
        )
        entries.forEach { (rank, count) ->
            if (count > 0) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    RankRewardBadge(rank = rank, totalPlayers = 6, sizeDp = iconSizeDp)
                    if (count > 1) {
                        Text(
                            text = "×$count",
                            style = MaterialTheme.typography.labelSmall.tabular().copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.sp,
                                fontWeight = FontWeight.Black
                            ),
                            color = c.textSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SubtleDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = PoolTheme.colors.hairline
    )
}

@Composable
fun poolTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PoolTheme.colors.accent,
    unfocusedBorderColor = PoolTheme.colors.cardBorder,
    focusedTextColor = PoolTheme.colors.textPrimary,
    unfocusedTextColor = PoolTheme.colors.textPrimary,
    cursorColor = PoolTheme.colors.accent,
    focusedContainerColor = PoolTheme.colors.inputBg,
    unfocusedContainerColor = PoolTheme.colors.inputBg,
    focusedLabelColor = PoolTheme.colors.accent,
    unfocusedLabelColor = PoolTheme.colors.textSecondary
)

fun formatRupees(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale("en", "IN"))
    nf.maximumFractionDigits = if (amount % 1.0 == 0.0) 0 else 2
    nf.minimumFractionDigits = 0
    return "₹${nf.format(amount)}"
}

fun formatWinPct(pct: Double): String {
    return String.format(Locale.US, "%.0f%%", pct.coerceIn(0.0, 100.0))
}

fun formatDateShort(millis: Long): String {
    return SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()).format(Date(millis))
}

fun formatDatePill(millis: Long): String {
    return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
}
