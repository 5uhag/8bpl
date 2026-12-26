package com.suhag.poolleague.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suhag.poolleague.data.Player
import com.suhag.poolleague.data.TiebreakerMatch
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular

/**
 * Reusable Swiss-brutalist playable Tiebreaker Match card.
 * Shows unresolved cutoff/seeding tie pairs so users tap a winner directly (+1 W / +1 L,
 * locks winner above loser in standings & playoffs), plus quick undo/swap icons and optional skip.
 */
@Composable
fun TiebreakerSectionCard(
    matchups: List<TiebreakerMatch>,
    playersById: Map<String, Player>,
    ballNumberById: Map<String, Int>,
    overseasByKey: Map<String, Boolean> = emptyMap(),
    isReadOnly: Boolean = false,
    onLockedTap: (() -> Unit)? = null,
    onPickWinner: (playerAId: String, playerBId: String, winnerId: String, reason: String) -> Unit,
    onClearWinner: (playerAId: String, playerBId: String) -> Unit,
    onSkipManualSeed: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (matchups.isEmpty()) return
    val c = PoolTheme.colors
    val haptic = LocalHapticFeedback.current
    val hasPending = matchups.any { it.winnerId == null }

    FeltCard(
        modifier = modifier,
        containerColor = if (hasPending) c.goldSoft else c.card,
        borderColor = if (hasPending) c.goldBorder else c.cardBorderStrong,
        borderWidth = if (hasPending) 1.5.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (hasPending) {
                    Icon(
                        Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = c.gold,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = if (hasPending) "TIEBREAKER REQUIRED" else "TIEBREAKERS LOGGED",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (hasPending) c.gold else c.textSecondary
                )
            }
            if (hasPending && onSkipManualSeed != null) {
                TextButton(
                    onClick = onSkipManualSeed,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(
                        text = "SKIP / MANUAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textSecondary
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = if (hasPending) {
                "Tap the winner of each tiebreaker frame (+1 W / +1 L counts toward standings & leaderboard)."
            } else {
                "Tiebreaker results locked into standings and playoff seeding."
            },
            style = MaterialTheme.typography.bodySmall,
            color = c.textSecondary
        )

        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            matchups.forEach { tb ->
                val nameA = playersById[tb.playerAId]?.name?.let { formatPlayerName(it, overseasByKey) } ?: "?"
                val nameB = playersById[tb.playerBId]?.name?.let { formatPlayerName(it, overseasByKey) } ?: "?"
                val ballA = ballNumberById[tb.playerAId]
                val ballB = ballNumberById[tb.playerBId]
                val isResolved = tb.winnerId != null

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusBadge(
                            text = tb.reason,
                            textColor = if (isResolved) c.textSecondary else c.gold,
                            bgColor = if (isResolved) c.cardRaised else c.card
                        )
                        if (isResolved && (!isReadOnly || onLockedTap != null)) {
                            Row(
                                modifier = Modifier.alpha(if (isReadOnly) 0.45f else 1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Swap winner in one tap
                                val otherWinner = if (tb.winnerId == tb.playerAId) tb.playerBId else tb.playerAId
                                IconButton(
                                    onClick = {
                                        if (isReadOnly) {
                                            onLockedTap?.invoke()
                                        } else {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onPickWinner(tb.playerAId, tb.playerBId, otherWinner, tb.reason)
                                        }
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.SwapHoriz,
                                        contentDescription = "Swap winner",
                                        tint = c.gold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                // Undo / clear tiebreaker
                                IconButton(
                                    onClick = {
                                        if (isReadOnly) {
                                            onLockedTap?.invoke()
                                        } else {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onClearWinner(tb.playerAId, tb.playerBId)
                                        }
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Outlined.Undo,
                                        contentDescription = "Undo tiebreaker",
                                        tint = c.textMuted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        } else if (!isResolved && !isReadOnly) {
                            Text("TAP WINNER", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TiebreakerPlayerButton(
                            name = nameA,
                            ballNumber = ballA,
                            isWinner = tb.winnerId == tb.playerAId,
                            isLoser = isResolved && tb.winnerId != tb.playerAId,
                            enabled = !isReadOnly || onLockedTap != null,
                            muted = isReadOnly,
                            onClick = {
                                if (isReadOnly) {
                                    onLockedTap?.invoke()
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPickWinner(tb.playerAId, tb.playerBId, tb.playerAId, tb.reason)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(c.cardRaised),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "VS",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.sp),
                                color = c.textMuted
                            )
                        }
                        TiebreakerPlayerButton(
                            name = nameB,
                            ballNumber = ballB,
                            isWinner = tb.winnerId == tb.playerBId,
                            isLoser = isResolved && tb.winnerId != tb.playerBId,
                            enabled = !isReadOnly || onLockedTap != null,
                            muted = isReadOnly,
                            onClick = {
                                if (isReadOnly) {
                                    onLockedTap?.invoke()
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onPickWinner(tb.playerAId, tb.playerBId, tb.playerBId, tb.reason)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TiebreakerPlayerButton(
    name: String,
    ballNumber: Int?,
    isWinner: Boolean,
    isLoser: Boolean,
    enabled: Boolean = true,
    muted: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    val bg by animateColorAsState(
        targetValue = when {
            isWinner -> c.cardRaised
            isLoser -> c.inputBg.copy(alpha = 0.6f)
            else -> c.inputBg
        },
        tween(180),
        label = "tbBg"
    )
    val border by animateColorAsState(
        targetValue = when {
            isWinner -> c.accent
            isLoser -> c.hairline
            else -> c.cardBorderStrong
        },
        tween(180),
        label = "tbBorder"
    )

    Surface(
        modifier = modifier.alpha(if (muted) 0.55f else 1f),
        enabled = enabled,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(if (isWinner) 1.5.dp else 1.dp, border),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            ballNumber?.let {
                PoolBallAvatar(ballNumber = it, sizeDp = 18)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = if (isLoser) c.textMuted else c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (isWinner) {
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "+1W",
                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 11.sp, letterSpacing = 0.2.sp),
                    color = c.accent,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
