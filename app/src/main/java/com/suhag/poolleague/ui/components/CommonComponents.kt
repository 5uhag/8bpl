package com.suhag.poolleague.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.suhag.poolleague.data.AchievementCategory
import com.suhag.poolleague.data.AchievementDef
import com.suhag.poolleague.data.AchievementTier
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
    val shape = RoundedCornerShape(12.dp)
    if (onClick != null) {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = elevation,
            onClick = onClick
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth(),
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = elevation
        ) {
            Column(modifier = Modifier.padding(16.dp), content = content)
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
                    .height(12.dp)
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
            .clip(RoundedCornerShape(4.dp))
            .background(bgColor)
            .then(
                if (borderColor != null) Modifier.border(1.dp, borderColor, RoundedCornerShape(4.dp))
                else Modifier
            )
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(Locale.getDefault()),
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = textColor,
            fontWeight = FontWeight.SemiBold,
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
        podiumMetallic && rank == 1 -> Triple(c.gold, c.onGold, c.goldHighlight)
        podiumMetallic && rank == 2 -> Triple(Color(0xFFBAC6C2), Color(0xFF141A18), Color(0xFFE3ECE9))
        podiumMetallic && rank == 3 -> Triple(Color(0xFFCD8A55), Color(0xFF1D1108), Color(0xFFEAB387))
        rank == 1 -> Triple(c.gold, if (c.isDark) c.onGold else Color.White, c.gold)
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
                fontWeight = FontWeight.Bold
            ),
            color = fg
        )
    }
}

/**
 * Minimal plain tabular rank numeral (no competing circle/border next to the pool-ball avatar).
 * Gold/Silver/Bronze tint for Top 3, muted gray for 4th+.
 */
@Composable
fun PlainRankText(
    rank: Int,
    modifier: Modifier = Modifier,
    widthDp: Int = 24
) {
    val c = PoolTheme.colors
    val color = when (rank) {
        1 -> c.gold
        2 -> c.podiumSilver
        3 -> c.podiumBronze
        else -> c.textMuted
    }
    Text(
        text = "$rank",
        style = MaterialTheme.typography.labelLarge.tabular().copy(
            fontWeight = if (rank <= 3) FontWeight.Bold else FontWeight.Medium,
            fontSize = if (rank <= 3) 14.sp else 13.sp
        ),
        color = color,
        textAlign = TextAlign.Center,
        modifier = modifier.width(widthDp.dp)
    )
}

private val BilliardBallColors = listOf(
    Color(0xFFEAB308), // 1 / 9  - Yellow
    Color(0xFF2563EB), // 2 / 10 - Blue
    Color(0xFFDC2626), // 3 / 11 - Red
    Color(0xFF7C3AED), // 4 / 12 - Purple
    Color(0xFFEA580C), // 5 / 13 - Orange
    Color(0xFF16A34A), // 6 / 14 - Green
    Color(0xFF991B1B), // 7 / 15 - Maroon
    Color(0xFF141414)  // 8      - Black
)

/**
 * Glossy numbered billiard ball avatar drawn with pure Compose Canvas.
 * - Solids (1–7): Full colored sphere
 * - Black 8-Ball (8): Glossy black sphere (Champion exclusive!)
 * - Stripes (9–15): Crisp white sphere with colored horizontal center band
 */
@Composable
fun PoolBallAvatar(
    ballNumber: Int,
    modifier: Modifier = Modifier,
    sizeDp: Int = 22
) {
    val normalized = if (ballNumber in 1..15) ballNumber else ((ballNumber - 1).mod(15) + 1)
    val isStripe = normalized in 9..15
    val isEight = normalized == 8
    val baseColor = when {
        isEight -> BilliardBallColors[7]
        isStripe -> BilliardBallColors[normalized - 9]
        else -> BilliardBallColors[normalized - 1]
    }
    val rimColor = when {
        isEight -> Color(0xFF5A5A5A)
        isStripe -> Color(0xFFB8B8B8)
        else -> baseColor.copy(alpha = 0.5f)
    }
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .border(0.8.dp, rimColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(sizeDp.dp)) {
            val r = size.minDimension / 2f
            if (isStripe) {
                // Glossy white sphere base
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFFFF), Color(0xFFEBEBE8), Color(0xFFC6C6C2)),
                        center = Offset(r * 0.65f, r * 0.55f),
                        radius = r * 1.45f
                    ),
                    radius = r
                )
                // Horizontal colored stripe band across center
                drawRect(
                    color = baseColor,
                    topLeft = Offset(0f, r * 0.44f),
                    size = Size(size.width, r * 1.12f)
                )
            } else {
                // Solid or Black 8-ball sphere
                val highlight = if (isEight) {
                    Color(0xFF424242)
                } else {
                    Color(
                        red = (baseColor.red + 0.35f).coerceAtMost(1f),
                        green = (baseColor.green + 0.35f).coerceAtMost(1f),
                        blue = (baseColor.blue + 0.35f).coerceAtMost(1f)
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(highlight, baseColor, Color.Black.copy(alpha = 0.9f)),
                        center = Offset(r * 0.68f, r * 0.6f),
                        radius = r * 1.45f
                    ),
                    radius = r
                )
            }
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
                    center = Offset(r * 0.52f, r * 0.38f),
                    radius = r * 0.48f
                ),
                radius = r * 0.48f,
                center = Offset(r * 0.52f, r * 0.38f)
            )
        }
        Text(
            text = "$normalized",
            style = MaterialTheme.typography.labelSmall.tabular().copy(
                fontSize = (if (normalized >= 10) sizeDp * 0.35f else sizeDp * 0.42f).sp,
                lineHeight = (sizeDp * 0.42f).sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-0.3).sp
            ),
            color = Color(0xFF111111)
        )
    }
}

/**
 * Custom Pool-Ball Picker Dialog (Solids 1–7, Champion-exclusive Black 8-Ball, Stripes 9–15).
 */
@Composable
fun BallPickerDialog(
    playerName: String,
    currentBall: Int?,
    takenBalls: Set<Int>,
    isDefendingChampion: Boolean,
    defendingChampionName: String?,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val c = PoolTheme.colors

    @Composable
    fun BallChoice(num: Int) {
        val isSelected = currentBall == num
        val isLockedChamp = num == 8 && !isDefendingChampion
        val isTaken = num != currentBall && num in takenBalls
        val enabled = !isLockedChamp && !isTaken
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    when {
                        isSelected -> c.goldSoft
                        enabled -> c.inputBg
                        else -> c.inputBg.copy(alpha = 0.45f)
                    }
                )
                .border(
                    width = if (isSelected) 1.5.dp else 1.dp,
                    color = when {
                        isSelected -> c.gold
                        isLockedChamp -> c.cardBorder
                        isTaken -> c.hairline
                        else -> c.cardBorder
                    },
                    shape = RoundedCornerShape(8.dp)
                )
                .clickable(enabled = enabled) { onSelect(num) },
            contentAlignment = Alignment.Center
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(modifier = Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                    PoolBallAvatar(
                        ballNumber = num,
                        sizeDp = if (enabled || isSelected) 28 else 24
                    )
                }
                if (isLockedChamp) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.58f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Lock,
                            contentDescription = "Locked",
                            tint = c.gold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                } else if (isTaken) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.62f))
                    )
                }
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = c.card,
            border = BorderStroke(1.dp, c.cardBorderStrong)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "PICK BALL • ${playerName.ifBlank { "PLAYER" }.uppercase()}",
                    style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.4.sp),
                    color = c.gold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text("SOLIDS (1–7)", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (1..5).forEach { BallChoice(it) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BallChoice(6)
                    BallChoice(7)
                }

                SubtleDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BallChoice(8)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isDefendingChampion) "CHAMPION'S 8-BALL" else "BLACK 8-BALL LOCKED",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDefendingChampion) c.gold else c.textSecondary
                        )
                        Text(
                            text = if (isDefendingChampion) {
                                "Unlocked as defending champion"
                            } else {
                                "Win the last cup to unlock #8${defendingChampionName?.let { " (held by $it)" } ?: ""}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted
                        )
                    }
                }

                SubtleDivider()

                Text("STRIPES (9–15)", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (9..13).forEach { BallChoice(it) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BallChoice(14)
                    BallChoice(15)
                }
            }
        }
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
 * - 4th: 🍭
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
            text = "🍭",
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
        horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    RankRewardBadge(rank = rank, totalPlayers = 6, sizeDp = iconSizeDp)
                    if (count > 1) {
                        Text(
                            text = "×$count",
                            style = MaterialTheme.typography.labelSmall.tabular().copy(
                                fontSize = 11.sp,
                                letterSpacing = 0.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = c.textSecondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean, aligned horizontal Trophy Strip row underneath All-Time Hall of Fame cards
 * and inside the Player Career bottom sheet (e.g. Gold 2  Silver 1  Bronze 0  🍭 1  💩 0).
 */
@Composable
fun CompactTrophyStrip(
    awards: EarnedAwards,
    showZeros: Boolean = true,
    iconSizeDp: Int = 15,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    val items = listOf(
        1 to awards.goldCount,
        2 to awards.silverCount,
        3 to awards.bronzeCount,
        4 to awards.bucketCount,
        5 to awards.eggplantCount,
        6 to awards.lastCount
    )
    val visible = if (showZeros) items else items.filter { it.second > 0 }
    if (visible.isEmpty()) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor ?: c.inputBg)
            .border(1.dp, borderColor ?: c.hairline, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        visible.forEach { (rank, count) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                RankRewardBadge(rank = rank, totalPlayers = 6, sizeDp = iconSizeDp)
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall.tabular().copy(
                        fontSize = 11.sp,
                        fontWeight = if (count > 0) FontWeight.Bold else FontWeight.Normal
                    ),
                    color = when {
                        count == 0 -> c.textMuted.copy(alpha = 0.45f)
                        rank == 1 -> c.gold
                        rank == 6 -> c.danger
                        else -> c.textPrimary
                    }
                )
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

fun formatPlayerName(name: String, isOverseas: Boolean): String {
    return if (isOverseas) "$name ✈️" else name
}

fun formatPlayerName(name: String, overseasByKey: Map<String, Boolean>): String {
    val isOverseas = overseasByKey[name.trim().lowercase(Locale.getDefault())] == true
    return formatPlayerName(name, isOverseas)
}

/**
 * Pure Compose Canvas prestige Badge Emblem renderer (100% vector, zero raster bloat):
 * - 4 distinct rarity silhouettes:
 *   - COMMON: Clean circular coin ring (matte bronze/slate)
 *   - RARE: Hexagonal shield (brushed silver/steel)
 *   - EPIC: Double-ring octagon crest (deep gold + electric violet/amber bevel)
 *   - MYTHIC: Bulky crowned crest shield with dual metallic gold + crimson/orange inner bezel,
 *             side notches, and static radial highlight glow
 * - 15 unique category center glyphs drawn cleanly in vector strokes.
 */
@Composable
fun BadgeEmblem(
    badge: AchievementDef,
    unlocked: Boolean,
    sizeDp: Int = 42,
    modifier: Modifier = Modifier
) {
    val tier = badge.tier
    val category = badge.category
    val rangerAccent = when (badge.id) {
        "pr_gold_ranger" -> Color(0xFFE5B94C)
        "pr_silver_ranger" -> Color(0xFFCBD5E1)
        "pr_black_ranger" -> Color(0xFF6B7280)
        "pr_green_ranger" -> Color(0xFF22C55E)
        "pr_purple_ranger" -> Color(0xFFA855F7)
        "pr_orange_ranger" -> Color(0xFFFB923C)
        "pr_grey_ranger" -> Color(0xFF94A3B8)
        "pr_red_ranger" -> Color(0xFFEF4444)
        "pr_blue_ranger" -> Color(0xFF3B82F6)
        "pr_white_ranger" -> Color(0xFFF5F5F5)
        else -> null
    }
    Canvas(modifier = modifier.size(sizeDp.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.44f

        val glyphColor = if (unlocked) {
            rangerAccent ?: when (tier) {
                AchievementTier.MYTHIC -> Color(0xFFFFEBA8)
                AchievementTier.EPIC -> Color(0xFFFDE68A)
                AchievementTier.RARE -> Color(0xFFE5EDF5)
                AchievementTier.COMMON -> Color(0xFFE5C49E)
            }
        } else {
            Color(0xFF52525B)
        }

        // Static subtle radial halo on unlocked MYTHIC / EPIC emblems or color rangers
        if (unlocked && (tier == AchievementTier.MYTHIC || tier == AchievementTier.EPIC || rangerAccent != null)) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (rangerAccent != null) {
                        listOf(rangerAccent.copy(alpha = 0.45f), Color.Transparent)
                    } else if (tier == AchievementTier.MYTHIC) {
                        listOf(Color(0x55E5B94C), Color(0x22DC2626), Color.Transparent)
                    } else {
                        listOf(Color(0x40A855F7), Color.Transparent)
                    },
                    center = Offset(cx, cy),
                    radius = r * 1.25f
                ),
                radius = r * 1.25f,
                center = Offset(cx, cy)
            )
        }

        fun polygonPath(sides: Int, radius: Float, startAngleDeg: Float = -90f, yOffset: Float = 0f): Path {
            return Path().apply {
                for (i in 0 until sides) {
                    val rad = Math.toRadians((startAngleDeg + i * (360.0 / sides)))
                    val px = cx + (radius * kotlin.math.cos(rad)).toFloat()
                    val py = cy + yOffset + (radius * kotlin.math.sin(rad)).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
        }

        when (tier) {
            AchievementTier.COMMON -> {
                val fill = if (unlocked) {
                    Brush.linearGradient(listOf(Color(0xFF3E2D20), Color(0xFF1A1410)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF19191B), Color(0xFF111113)))
                }
                val ring = if (unlocked) {
                    Brush.linearGradient(listOf(Color(0xFFE2A876), Color(0xFF8C5832)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF3A3A3E), Color(0xFF262629)))
                }
                drawCircle(fill, radius = r, center = Offset(cx, cy))
                drawCircle(ring, radius = r, center = Offset(cx, cy), style = Stroke(width = w * 0.065f))
                drawCircle(
                    color = if (unlocked) Color(0x44FFFFFF) else Color(0x1AFFFFFF),
                    radius = r * 0.78f,
                    center = Offset(cx, cy),
                    style = Stroke(width = w * 0.022f)
                )
            }

            AchievementTier.RARE -> {
                val outer = polygonPath(6, r * 1.03f, -90f)
                val inner = polygonPath(6, r * 0.80f, -90f)
                val fill = if (unlocked) {
                    Brush.linearGradient(listOf(Color(0xFF1E3247), Color(0xFF0E1620)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF18191C), Color(0xFF101113)))
                }
                val border = if (unlocked) {
                    Brush.linearGradient(listOf(Color(0xFFE2E8F0), Color(0xFF60A5FA), Color(0xFF475569)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF3F3F46), Color(0xFF27272A)))
                }
                drawPath(outer, fill)
                drawPath(outer, border, style = Stroke(width = w * 0.075f, join = StrokeJoin.Round))
                drawPath(
                    inner,
                    color = if (unlocked) Color(0x6693C5FD) else Color(0x22FFFFFF),
                    style = Stroke(width = w * 0.025f, join = StrokeJoin.Round)
                )
            }

            AchievementTier.EPIC -> {
                val outer = polygonPath(8, r * 1.04f, -67.5f)
                val inner = polygonPath(8, r * 0.78f, -67.5f)
                val fill = if (unlocked) {
                    Brush.linearGradient(listOf(Color(0xFF34184E), Color(0xFF140C1E)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF18171C), Color(0xFF100F13)))
                }
                val goldOuter = if (unlocked) {
                    Brush.linearGradient(listOf(Color(0xFFFFEBA8), Color(0xFFE5B94C), Color(0xFF9A6B16)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF44404A), Color(0xFF29262E)))
                }
                val innerBevel = if (unlocked) Color(0xFFC084FC) else Color(0xFF322F38)
                drawPath(outer, fill)
                drawPath(outer, goldOuter, style = Stroke(width = w * 0.085f, join = StrokeJoin.Round))
                drawPath(inner, color = innerBevel, style = Stroke(width = w * 0.036f, join = StrokeJoin.Round))
            }

            AchievementTier.MYTHIC -> {
                // Bulky crowned crest shield with corner notches and dual gold + crimson/orange inner bezel
                val crownY = cy - r * 0.88f
                val crown = Path().apply {
                    moveTo(cx - r * 0.44f, crownY + r * 0.20f)
                    lineTo(cx - r * 0.50f, crownY - r * 0.14f)
                    lineTo(cx - r * 0.19f, crownY + r * 0.05f)
                    lineTo(cx, crownY - r * 0.22f)
                    lineTo(cx + r * 0.19f, crownY + r * 0.05f)
                    lineTo(cx + r * 0.50f, crownY - r * 0.14f)
                    lineTo(cx + r * 0.44f, crownY + r * 0.20f)
                    close()
                }
                val shield = Path().apply {
                    moveTo(cx - r * 0.86f, cy - r * 0.62f)
                    lineTo(cx + r * 0.86f, cy - r * 0.62f)
                    lineTo(cx + r * 0.96f, cy - r * 0.24f)
                    lineTo(cx + r * 0.84f, cy + r * 0.24f)
                    lineTo(cx + r * 0.48f, cy + r * 0.72f)
                    lineTo(cx, cy + r * 1.02f)
                    lineTo(cx - r * 0.48f, cy + r * 0.72f)
                    lineTo(cx - r * 0.84f, cy + r * 0.24f)
                    lineTo(cx - r * 0.96f, cy - r * 0.24f)
                    close()
                }
                val innerShield = Path().apply {
                    moveTo(cx - r * 0.66f, cy - r * 0.44f)
                    lineTo(cx + r * 0.66f, cy - r * 0.44f)
                    lineTo(cx + r * 0.72f, cy - r * 0.18f)
                    lineTo(cx + r * 0.64f, cy + r * 0.18f)
                    lineTo(cx + r * 0.36f, cy + r * 0.54f)
                    lineTo(cx, cy + r * 0.78f)
                    lineTo(cx - r * 0.36f, cy + r * 0.54f)
                    lineTo(cx - r * 0.64f, cy + r * 0.18f)
                    lineTo(cx - r * 0.72f, cy - r * 0.18f)
                    close()
                }
                val fill = if (unlocked) {
                    Brush.verticalGradient(listOf(Color(0xFF4A1216), Color(0xFF1F0A0C), Color(0xFF0E0909)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF1D1B1D), Color(0xFF111011)))
                }
                val outerGold = if (unlocked) {
                    Brush.linearGradient(listOf(Color(0xFFFFF3C4), Color(0xFFE5B94C), Color(0xFF9A6B16)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF4B474A), Color(0xFF2B282A)))
                }
                val crimsonInner = if (unlocked) {
                    Brush.linearGradient(listOf(Color(0xFFFB923C), Color(0xFFDC2626)))
                } else {
                    Brush.linearGradient(listOf(Color(0xFF3A363A), Color(0xFF242124)))
                }
                drawPath(crown, outerGold)
                drawPath(shield, fill)
                drawPath(shield, outerGold, style = Stroke(width = w * 0.095f, join = StrokeJoin.Round))
                drawPath(innerShield, crimsonInner, style = Stroke(width = w * 0.042f, join = StrokeJoin.Round))
            }
        }

        // Category-specific crisp center glyph
        val gs = r * 0.44f
        val gy = if (tier == AchievementTier.MYTHIC) cy + r * 0.04f else cy
        val sw = (w * 0.055f).coerceAtLeast(1.4f)
        val strokeStyle = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (category) {
            AchievementCategory.JACKPOT -> {
                // Crisp jackpot coin ring with inner 4-point star spark
                drawCircle(glyphColor, radius = gs * 0.72f, center = Offset(cx, gy), style = strokeStyle)
                val spark = Path().apply {
                    moveTo(cx, gy - gs * 0.48f)
                    lineTo(cx + gs * 0.14f, gy - gs * 0.14f)
                    lineTo(cx + gs * 0.48f, gy)
                    lineTo(cx + gs * 0.14f, gy + gs * 0.14f)
                    lineTo(cx, gy + gs * 0.48f)
                    lineTo(cx - gs * 0.14f, gy + gs * 0.14f)
                    lineTo(cx - gs * 0.48f, gy)
                    lineTo(cx - gs * 0.14f, gy - gs * 0.14f)
                    close()
                }
                drawPath(spark, glyphColor)
            }
            AchievementCategory.CRICKET -> {
                // Angled cricket bat + ball spark
                drawLine(glyphColor, Offset(cx - gs * 0.7f, gy + gs * 0.75f), Offset(cx + gs * 0.55f, gy - gs * 0.55f), strokeWidth = sw * 1.4f, cap = StrokeCap.Round)
                drawCircle(glyphColor, radius = gs * 0.28f, center = Offset(cx - gs * 0.45f, gy - gs * 0.35f))
            }
            AchievementCategory.F1, AchievementCategory.SUBWAY_SURFERS -> {
                // Fast lightning bolt
                val bolt = Path().apply {
                    moveTo(cx + gs * 0.15f, gy - gs * 0.9f)
                    lineTo(cx - gs * 0.55f, gy + gs * 0.05f)
                    lineTo(cx + gs * 0.05f, gy + gs * 0.05f)
                    lineTo(cx - gs * 0.15f, gy + gs * 0.9f)
                    lineTo(cx + gs * 0.55f, gy - gs * 0.08f)
                    lineTo(cx - gs * 0.05f, gy - gs * 0.08f)
                    close()
                }
                drawPath(bolt, glyphColor)
            }
            AchievementCategory.FOOTBALL -> {
                // Classic ball circle + inner pentagon
                drawCircle(glyphColor, radius = gs * 0.85f, center = Offset(cx, gy), style = strokeStyle)
                val pent = Path().apply {
                    for (i in 0..4) {
                        val a = Math.toRadians(-90.0 + i * 72.0)
                        val px = cx + (gs * 0.42f * kotlin.math.cos(a)).toFloat()
                        val py = gy + (gs * 0.42f * kotlin.math.sin(a)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(pent, glyphColor)
            }
            AchievementCategory.CLASH -> {
                // 3-point royal crown
                val cPath = Path().apply {
                    moveTo(cx - gs * 0.85f, gy + gs * 0.55f)
                    lineTo(cx - gs * 0.85f, gy - gs * 0.35f)
                    lineTo(cx - gs * 0.30f, gy + gs * 0.05f)
                    lineTo(cx, gy - gs * 0.65f)
                    lineTo(cx + gs * 0.30f, gy + gs * 0.05f)
                    lineTo(cx + gs * 0.85f, gy - gs * 0.35f)
                    lineTo(cx + gs * 0.85f, gy + gs * 0.55f)
                    close()
                }
                drawPath(cPath, glyphColor)
            }
            AchievementCategory.MLBB -> {
                // Crossed twin blades
                drawLine(glyphColor, Offset(cx - gs * 0.7f, gy - gs * 0.7f), Offset(cx + gs * 0.7f, gy + gs * 0.7f), strokeWidth = sw * 1.2f, cap = StrokeCap.Round)
                drawLine(glyphColor, Offset(cx + gs * 0.7f, gy - gs * 0.7f), Offset(cx - gs * 0.7f, gy + gs * 0.7f), strokeWidth = sw * 1.2f, cap = StrokeCap.Round)
                drawCircle(glyphColor, radius = gs * 0.16f, center = Offset(cx, gy))
            }
            AchievementCategory.MINECRAFT -> {
                // Sharp faceted diamond
                val dia = Path().apply {
                    moveTo(cx, gy - gs * 0.9f)
                    lineTo(cx + gs * 0.78f, gy)
                    lineTo(cx, gy + gs * 0.9f)
                    lineTo(cx - gs * 0.78f, gy)
                    close()
                }
                drawPath(dia, glyphColor, style = strokeStyle)
                drawPath(
                    Path().apply {
                        moveTo(cx, gy - gs * 0.45f)
                        lineTo(cx + gs * 0.38f, gy)
                        lineTo(cx, gy + gs * 0.45f)
                        lineTo(cx - gs * 0.38f, gy)
                        close()
                    },
                    glyphColor.copy(alpha = if (unlocked) 0.55f else 0.25f)
                )
            }
            AchievementCategory.MINI_MILITIA -> {
                // Tactical crosshair reticle
                drawCircle(glyphColor, radius = gs * 0.58f, center = Offset(cx, gy), style = strokeStyle)
                drawLine(glyphColor, Offset(cx, gy - gs * 0.95f), Offset(cx, gy - gs * 0.3f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(glyphColor, Offset(cx, gy + gs * 0.3f), Offset(cx, gy + gs * 0.95f), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(glyphColor, Offset(cx - gs * 0.95f, gy), Offset(cx - gs * 0.3f, gy), strokeWidth = sw, cap = StrokeCap.Round)
                drawLine(glyphColor, Offset(cx + gs * 0.3f, gy), Offset(cx + gs * 0.95f, gy), strokeWidth = sw, cap = StrokeCap.Round)
                drawCircle(glyphColor, radius = gs * 0.14f, center = Offset(cx, gy))
            }
            AchievementCategory.AMONG_US -> {
                // Rounded visor eye oval
                drawRoundRect(
                    color = glyphColor,
                    topLeft = Offset(cx - gs * 0.85f, gy - gs * 0.45f),
                    size = Size(gs * 1.7f, gs * 0.9f),
                    cornerRadius = CornerRadius(gs * 0.45f, gs * 0.45f),
                    style = strokeStyle
                )
                drawCircle(glyphColor, radius = gs * 0.24f, center = Offset(cx + gs * 0.18f, gy))
            }
            AchievementCategory.TEMPLE_RUN -> {
                // Temple flame / idol triangle
                val flame = Path().apply {
                    moveTo(cx, gy - gs * 0.9f)
                    cubicTo(cx + gs * 0.78f, gy - gs * 0.1f, cx + gs * 0.65f, gy + gs * 0.85f, cx, gy + gs * 0.85f)
                    cubicTo(cx - gs * 0.65f, gy + gs * 0.85f, cx - gs * 0.78f, gy - gs * 0.1f, cx, gy - gs * 0.9f)
                    close()
                }
                drawPath(flame, glyphColor)
            }
            AchievementCategory.LUDO_KING -> {
                // Die square with 5 pips
                drawRoundRect(
                    color = glyphColor,
                    topLeft = Offset(cx - gs * 0.72f, gy - gs * 0.72f),
                    size = Size(gs * 1.44f, gs * 1.44f),
                    cornerRadius = CornerRadius(gs * 0.28f, gs * 0.28f),
                    style = strokeStyle
                )
                val pr = gs * 0.13f
                listOf(
                    Offset(cx, gy),
                    Offset(cx - gs * 0.34f, gy - gs * 0.34f),
                    Offset(cx + gs * 0.34f, gy - gs * 0.34f),
                    Offset(cx - gs * 0.34f, gy + gs * 0.34f),
                    Offset(cx + gs * 0.34f, gy + gs * 0.34f)
                ).forEach { drawCircle(glyphColor, radius = pr, center = it) }
            }
            AchievementCategory.MARVEL -> {
                // Concentric shield with center star
                drawCircle(glyphColor, radius = gs * 0.85f, center = Offset(cx, gy), style = strokeStyle)
                drawCircle(glyphColor, radius = gs * 0.45f, center = Offset(cx, gy), style = Stroke(width = sw * 0.75f))
                drawCircle(glyphColor, radius = gs * 0.20f, center = Offset(cx, gy))
            }
            AchievementCategory.DC -> {
                // Winged bat crest silhouette
                val bat = Path().apply {
                    moveTo(cx, gy + gs * 0.55f)
                    lineTo(cx - gs * 0.35f, gy + gs * 0.18f)
                    lineTo(cx - gs * 0.92f, gy + gs * 0.08f)
                    lineTo(cx - gs * 0.62f, gy - gs * 0.45f)
                    lineTo(cx - gs * 0.22f, gy - gs * 0.18f)
                    lineTo(cx, gy - gs * 0.55f)
                    lineTo(cx + gs * 0.22f, gy - gs * 0.18f)
                    lineTo(cx + gs * 0.62f, gy - gs * 0.45f)
                    lineTo(cx + gs * 0.92f, gy + gs * 0.08f)
                    lineTo(cx + gs * 0.35f, gy + gs * 0.18f)
                    close()
                }
                drawPath(bat, glyphColor)
            }
            AchievementCategory.BEN_10 -> {
                // Iconic hourglass Omnitrix dial
                drawCircle(glyphColor, radius = gs * 0.85f, center = Offset(cx, gy), style = strokeStyle)
                val hourglass = Path().apply {
                    moveTo(cx - gs * 0.52f, gy - gs * 0.56f)
                    lineTo(cx + gs * 0.52f, gy - gs * 0.56f)
                    lineTo(cx + gs * 0.08f, gy)
                    lineTo(cx + gs * 0.52f, gy + gs * 0.56f)
                    lineTo(cx - gs * 0.52f, gy + gs * 0.56f)
                    lineTo(cx - gs * 0.08f, gy)
                    close()
                }
                drawPath(hourglass, glyphColor)
            }
            AchievementCategory.POWER_RANGERS -> {
                // Sharp morpher diamond visor + bolt bar
                val morph = Path().apply {
                    moveTo(cx, gy - gs * 0.88f)
                    lineTo(cx + gs * 0.88f, gy)
                    lineTo(cx, gy + gs * 0.88f)
                    lineTo(cx - gs * 0.88f, gy)
                    close()
                }
                drawPath(morph, glyphColor, style = strokeStyle)
                drawLine(glyphColor, Offset(cx - gs * 0.52f, gy), Offset(cx + gs * 0.52f, gy), strokeWidth = sw * 1.15f, cap = StrokeCap.Round)
                drawLine(glyphColor, Offset(cx + gs * 0.10f, gy - gs * 0.45f), Offset(cx - gs * 0.10f, gy + gs * 0.45f), strokeWidth = sw * 1.15f, cap = StrokeCap.Round)
            }
            AchievementCategory.ALL -> {
                drawCircle(glyphColor, radius = gs * 0.65f, center = Offset(cx, gy), style = strokeStyle)
            }
        }
    }
}

@Composable
fun tierBadgeColor(tier: AchievementTier): Color {
    val c = PoolTheme.colors
    return when (tier) {
        AchievementTier.MYTHIC -> Color(0xFFFB923C)
        AchievementTier.EPIC -> Color(0xFFC084FC)
        AchievementTier.RARE -> Color(0xFF60A5FA)
        AchievementTier.COMMON -> c.textMuted
    }
}
