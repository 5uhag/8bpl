package com.suhag.poolleague.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suhag.poolleague.data.JackpotEngine
import com.suhag.poolleague.data.JackpotGameState
import com.suhag.poolleague.ui.components.PoolBallAvatar
import com.suhag.poolleague.ui.components.RankRewardBadge
import com.suhag.poolleague.ui.theme.BarlowCondensedFontFamily
import com.suhag.poolleague.ui.theme.tabular

private val JpBg = Color(0xFF0E0F12)
private val JpCard = Color(0xFF17191E)
private val JpCardRaised = Color(0xFF1E2128)
private val JpBorder = Color(0xFF282C34)
private val JpGold = Color(0xFFD4AF37)
private val JpGoldGlow = Color(0x33D4AF37)
private val JpEmerald = Color(0xFF10B981)
private val JpCrimson = Color(0xFFE5484D)
private val JpCrimsonBg = Color(0xFF261214)
private val JpTextPrimary = Color(0xFFF5F5F5)
private val JpTextSecondary = Color(0xFF9CA3AF)
private val JpTextMuted = Color(0xFF6B7280)

@Composable
fun JackpotModeScreen(
    state: JackpotGameState,
    onToggleBall: (Int) -> Unit,
    onToggleNoPotPenalty: () -> Unit,
    onNoPot: () -> Unit,
    onFoul: () -> Unit,
    onNextTurn: () -> Unit,
    onUndo: () -> Unit,
    onReRack: () -> Unit,
    onBackToSetup: () -> Unit,
    onNotify: (String) -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val turnScrollState = rememberScrollState()

    LaunchedEffect(state.currentPlayerIndex, state.players.size) {
        if (state.players.size >= 5) {
            val fraction = state.currentPlayerIndex.toFloat() / (state.players.size - 1).coerceAtLeast(1)
            val target = (turnScrollState.maxValue * fraction).toInt()
            turnScrollState.animateScrollTo(target)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(JpBg)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Compact Header Row: Back | JACKPOT PTS | NO POT Penalty Toggle | Undo
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onBackToSetup()
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back to setup",
                        tint = JpTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = "JACKPOT PTS",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = BarlowCondensedFontFamily,
                        fontSize = 21.sp,
                        letterSpacing = 1.0.sp
                    ),
                    color = JpGold
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Configurable 0 / -2 penalty chip for NO POT
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (state.noPotPenalty) JpCrimsonBg else JpCard,
                    border = BorderStroke(1.dp, if (state.noPotPenalty) JpCrimson.copy(alpha = 0.7f) else JpBorder),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleNoPotPenalty()
                    }
                ) {
                    Text(
                        text = if (state.noPotPenalty) "MISS: -2" else "MISS: 0",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = if (state.noPotPenalty) JpCrimson else JpTextSecondary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
                IconButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onUndo()
                    },
                    enabled = state.history.isNotEmpty(),
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(JpCard)
                        .border(1.dp, JpBorder, RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.Undo,
                        contentDescription = "Undo last turn",
                        tint = if (state.history.isNotEmpty()) JpGold else JpTextMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        if (state.isComplete) {
            JackpotWinnerSummary(
                state = state,
                onReRack = onReRack,
                onBackToSetup = onBackToSetup,
                modifier = Modifier.weight(1f)
            )
            return@Column
        }

        // Scrollable center content (fits comfortably on phone screens!)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Status Card: CYCLE X/Y | 🔥 PLAYER'S TURN | N/15 BALLS LEFT
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = JpCard,
                border = BorderStroke(1.dp, JpBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Cycle badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(JpCardRaised)
                            .border(1.dp, JpBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "CYCLE ${state.currentCycle} / ${state.totalCycles}",
                            style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                            color = JpTextPrimary
                        )
                    }

                    // Active Turn Gold-Glow Pill
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(horizontal = 6.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(JpGoldGlow)
                            .border(1.2.dp, JpGold, RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🔥 ${state.activePlayer.name.uppercase()}'S TURN",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = BarlowCondensedFontFamily,
                                fontSize = 15.sp,
                                letterSpacing = 0.6.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = JpGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Balls Left counter
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${state.ballsLeftCount}/15",
                            style = MaterialTheme.typography.titleMedium.tabular().copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = JpTextPrimary
                        )
                        Text(
                            text = "BALLS LEFT",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = JpTextMuted
                        )
                    }
                }
            }

            // Horizontal Turn Order Strip: scales cleanly for 2–6 players
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(turnScrollState),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                state.players.forEachIndexed { idx, player ->
                    val isActive = idx == state.currentPlayerIndex
                    val borderCol by animateColorAsState(
                        if (isActive) JpGold else JpBorder,
                        tween(180),
                        label = "jpTurnBorder"
                    )
                    Surface(
                        modifier = Modifier.widthIn(min = 66.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isActive) JpGoldGlow else JpCard,
                        border = BorderStroke(if (isActive) 1.4.dp else 1.dp, borderCol)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = player.name.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontSize = 13.sp,
                                    letterSpacing = 0.4.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isActive) JpTextPrimary else JpTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${player.score} PTS",
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (isActive) JpGold else JpTextMuted
                            )
                        }
                    }
                    if (idx < state.players.lastIndex) {
                        Text(
                            text = "→",
                            style = MaterialTheme.typography.bodySmall,
                            color = JpTextMuted,
                            modifier = Modifier.padding(horizontal = 1.dp)
                        )
                    }
                }
            }

            // Hero Rack Grid: TABLE BALLS & JACKPOT VALUE
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = JpCard,
                border = BorderStroke(1.dp, JpBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TABLE BALLS & JACKPOT VALUE",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontSize = 17.sp,
                                    letterSpacing = 0.8.sp
                                ),
                                color = JpTextPrimary
                            )
                            Text(
                                text = "TAP BALLS POTTED THIS TURN",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = JpTextSecondary
                            )
                        }
                        if (state.selectedBalls.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(JpGoldGlow)
                                    .border(1.dp, JpGold, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "+${state.selectedSum} PTS",
                                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                    color = JpGold
                                )
                            }
                        }
                    }

                    // 4-column grid of billiard balls 1..15
                    val balls = (1..15).toList()
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        balls.chunked(4).forEach { rowBalls ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowBalls.forEach { ballNum ->
                                    val isRemaining = ballNum in state.remainingBalls
                                    val isSelected = ballNum in state.selectedBalls
                                    val value = state.ballValues[ballNum]
                                    JackpotBallTile(
                                        ballNumber = ballNum,
                                        value = value,
                                        isRemaining = isRemaining,
                                        isSelected = isSelected,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onToggleBall(ballNum)
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat((4 - rowBalls.size).coerceAtLeast(0)) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Action Bar: NO POT | FOUL | NEXT TURN ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onNoPot()
                },
                modifier = Modifier
                    .weight(0.82f)
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = JpCard),
                border = BorderStroke(1.dp, JpBorder),
                contentPadding = PaddingValues(horizontal = 6.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "NO POT",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = BarlowCondensedFontFamily,
                            fontSize = 15.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = JpTextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = if (state.noPotPenalty) "${JackpotEngine.NO_POT_PENALTY}" else "0",
                        style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 11.sp),
                        color = JpTextMuted
                    )
                }
            }

            val droppedCount = state.selectedBalls.size
            OutlinedButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    if (droppedCount > 0) {
                        val noun = if (droppedCount == 1) "ball" else "balls"
                        onNotify("Foul! ${JackpotEngine.FOUL_PENALTY} pts • $droppedCount $noun removed")
                    }
                    onFoul()
                },
                modifier = Modifier
                    .weight(if (droppedCount > 0) 1.15f else 0.85f)
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = JpCrimsonBg),
                border = BorderStroke(1.2.dp, JpCrimson),
                contentPadding = PaddingValues(horizontal = 6.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "FOUL",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = BarlowCondensedFontFamily,
                            fontSize = 15.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = JpCrimson,
                        maxLines = 1
                    )
                    Text(
                        text = if (droppedCount > 0) {
                            "${JackpotEngine.FOUL_PENALTY} • DROP $droppedCount"
                        } else {
                            "${JackpotEngine.FOUL_PENALTY}"
                        },
                        style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 11.sp),
                        color = JpCrimson.copy(alpha = 0.9f),
                        maxLines = 1
                    )
                }
            }

            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onNextTurn()
                },
                modifier = Modifier
                    .weight(if (droppedCount > 0) 1.32f else 1.45f)
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = JpGold,
                    contentColor = Color(0xFF141004)
                ),
                contentPadding = PaddingValues(horizontal = 10.dp)
            ) {
                Text(
                    text = if (state.selectedBalls.isNotEmpty()) {
                        "NEXT (+${state.selectedSum}) →"
                    } else {
                        "NEXT TURN →"
                    },
                    style = MaterialTheme.typography.labelLarge.tabular().copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun JackpotBallTile(
    ballNumber: Int,
    value: Int?,
    isRemaining: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = when {
        !isRemaining -> Color(0xFF121418)
        isSelected -> JpGoldGlow
        else -> JpCardRaised
    }
    val borderCol = when {
        !isRemaining -> Color(0xFF1F232A)
        isSelected -> JpGold
        else -> JpBorder
    }
    val pillBg = if (isSelected) JpGold else JpEmerald
    val pillFg = Color(0xFF0A0F0D)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderCol,
                shape = RoundedCornerShape(12.dp)
            )
            .then(
                if (isRemaining) Modifier.clickable(onClick = onClick) else Modifier
            )
            .padding(6.dp)
    ) {
        // Center billiard ball avatar
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(if (isRemaining) 1f else 0.25f)
        ) {
            PoolBallAvatar(ballNumber = ballNumber, sizeDp = 42)
        }

        if (isRemaining && value != null) {
            // Top-right jackpot point value pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(6.dp))
                    .background(pillBg)
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "+$value",
                    style = MaterialTheme.typography.labelSmall.tabular().copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = pillFg
                )
            }
        } else if (!isRemaining) {
            // Diagonal X overlay for already-potted ball
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = 8.dp.toPx()
                drawLine(
                    color = Color(0x886B7280),
                    start = Offset(p, p),
                    end = Offset(size.width - p, size.height - p),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0x886B7280),
                    start = Offset(size.width - p, p),
                    end = Offset(p, size.height - p),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            // Subtle potted checkmark in top-right corner
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF262A32)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Outlined.Check,
                    contentDescription = "Potted",
                    tint = JpEmerald.copy(alpha = 0.8f),
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}

@Composable
private fun JackpotWinnerSummary(
    state: JackpotGameState,
    onReRack: () -> Unit,
    onBackToSetup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ranked = state.players.sortedByDescending { it.score }
    val winner = ranked.firstOrNull()
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = JpGoldGlow,
            border = BorderStroke(1.5.dp, JpGold)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x33D4AF37), JpCard)
                        )
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(JpGold),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFF141004),
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = "JACKPOT WINNER",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                    color = JpGold
                )
                Text(
                    text = winner?.name?.uppercase() ?: "—",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontFamily = BarlowCondensedFontFamily,
                        letterSpacing = 1.2.sp
                    ),
                    color = JpTextPrimary
                )
                Text(
                    text = "${winner?.score ?: 0} PTS",
                    style = MaterialTheme.typography.headlineSmall.tabular(),
                    color = JpGold
                )
                Text(
                    text = if (state.remainingBalls.isEmpty()) "All 15 balls potted" else "Completed ${state.totalCycles} cycle(s)",
                    style = MaterialTheme.typography.bodySmall,
                    color = JpTextSecondary
                )
            }
        }

        // Ranked standings card (scales cleanly for 2–6 players)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = JpCard,
            border = BorderStroke(1.dp, JpBorder)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FINAL JACKPOT STANDINGS",
                        style = MaterialTheme.typography.labelSmall,
                        color = JpGold
                    )
                    Text(
                        text = "${ranked.size}P",
                        style = MaterialTheme.typography.labelSmall.tabular(),
                        color = JpTextMuted
                    )
                }
                ranked.forEachIndexed { idx, p ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (idx == 0) JpGoldGlow else JpCardRaised)
                            .border(
                                1.dp,
                                if (idx == 0) JpGold.copy(alpha = 0.7f) else JpBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "#${idx + 1}",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = if (idx == 0) JpGold else JpTextMuted
                            )
                            PoolBallAvatar(ballNumber = p.ballNumber, sizeDp = 24)
                            Text(
                                text = p.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontSize = 18.sp
                                ),
                                color = JpTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            RankRewardBadge(rank = idx + 1, totalPlayers = ranked.size, sizeDp = 17)
                        }
                        Text(
                            text = "${p.score} PTS",
                            style = MaterialTheme.typography.titleMedium.tabular().copy(fontWeight = FontWeight.Bold),
                            color = if (idx == 0) JpGold else JpTextPrimary
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onReRack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = JpGold,
                contentColor = Color(0xFF141004)
            )
        ) {
            Icon(Icons.Outlined.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(
                text = "RE-RACK / PLAY AGAIN",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }

        OutlinedButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onBackToSetup()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, JpBorder)
        ) {
            Text(
                text = "BACK TO SETUP",
                style = MaterialTheme.typography.labelLarge,
                color = JpTextPrimary
            )
        }
    }
}
