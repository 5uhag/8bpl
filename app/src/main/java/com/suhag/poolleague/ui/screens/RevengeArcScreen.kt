package com.suhag.poolleague.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suhag.poolleague.data.RevengeArcEngine
import com.suhag.poolleague.data.RevengeArcMatch
import com.suhag.poolleague.data.RevengeArcStatus
import com.suhag.poolleague.data.RivalryHeatResult
import com.suhag.poolleague.ui.components.PoolBallAvatar
import com.suhag.poolleague.ui.components.formatWinPct
import com.suhag.poolleague.ui.theme.BarlowCondensedFontFamily
import com.suhag.poolleague.ui.theme.PlusJakartaSansFontFamily
import com.suhag.poolleague.ui.theme.tabular

private val RaBg = Color(0xFF0E0F12)
private val RaCard = Color(0xFF17191E)
private val RaCardRaised = Color(0xFF1F222A)
private val RaBorder = Color(0xFF282C35)
private val RaGold = Color(0xFFD4AF37)
private val RaGoldSoft = Color(0x28D4AF37)
private val RaCrimson = Color(0xFFE5484D)
private val RaCrimsonSoft = Color(0x28E5484D)
private val RaCrimsonBg = Color(0xFF231113)
private val RaTextPrimary = Color(0xFFF5F5F5)
private val RaTextSecondary = Color(0xFF9CA3AF)
private val RaTextMuted = Color(0xFF6B7280)

@Composable
fun RevengeArcScreen(
    match: RevengeArcMatch,
    heat: RivalryHeatResult,
    onUpdateMatch: (RevengeArcMatch) -> Unit,
    onCommitResult: (RevengeArcMatch) -> Unit,
    onRematch: () -> Unit,
    onClose: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var showForfeitConfirm by remember { mutableStateOf(false) }

    val heatFraction by animateFloatAsState(
        targetValue = (heat.heatPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "raHeatFill"
    )
    val heatAccent = if (heat.isCritical) RaCrimson else RaGold
    val heatSoft = if (heat.isCritical) RaCrimsonSoft else RaGoldSoft
    val isActive = match.status == RevengeArcStatus.ACTIVE

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RaBg)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Top Header: Back | Title | Heat Badge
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
                        onClose()
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = RaTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "REVENGE ARC",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = BarlowCondensedFontFamily,
                            fontSize = 22.sp,
                            letterSpacing = 1.0.sp
                        ),
                        color = RaTextPrimary
                    )
                    Text(
                        text = "GRUDGE MATCH • BEST OF 3",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = heatAccent
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(heatSoft)
                    .border(1.dp, heatAccent.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Outlined.LocalFireDepartment,
                        contentDescription = null,
                        tint = heatAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${heat.heatPercent}%",
                        style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                        color = heatAccent
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Scrollable Body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rivalry Heat Meter Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = RaCard,
                border = BorderStroke(1.dp, if (heat.isCritical) RaCrimson.copy(alpha = 0.65f) else RaBorder)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "RIVALRY HEAT METER",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                            color = RaTextMuted
                        )
                        Text(
                            text = heat.statusLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp
                            ),
                            color = heatAccent
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF0E0F12))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(heatFraction)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        if (heat.isCritical) listOf(RaGold, RaCrimson)
                                        else listOf(Color(0xFF9A6B16), RaGold)
                                    )
                                )
                        )
                    }
                }
            }

            // VS Header Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = RaCard,
                border = BorderStroke(1.dp, RaBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Challenger
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(RaGoldSoft)
                                .border(1.dp, RaGold.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "CHALLENGER",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = RaGold
                            )
                        }
                        PoolBallAvatar(ballNumber = match.challengerBall, sizeDp = 46)
                        Text(
                            text = match.challenger.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = BarlowCondensedFontFamily,
                                fontSize = 19.sp,
                                letterSpacing = 0.6.sp
                            ),
                            color = RaTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Center H2H Score
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "${heat.winsA} - ${heat.winsB}",
                            style = MaterialTheme.typography.headlineMedium.tabular().copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp
                            ),
                            color = RaTextPrimary
                        )
                        Text(
                            text = "H2H RECORD",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = RaTextMuted
                        )
                    }

                    // Defender
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(RaCrimsonSoft)
                                .border(1.dp, RaCrimson.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "DEFENDER",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = RaCrimson
                            )
                        }
                        PoolBallAvatar(ballNumber = match.defenderBall, sizeDp = 46)
                        Text(
                            text = match.defender.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = BarlowCondensedFontFamily,
                                fontSize = 19.sp,
                                letterSpacing = 0.6.sp
                            ),
                            color = RaTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (!isActive) {
                // Match Outcome Card (COMPLETED or FORFEITED)
                val winner = match.winner ?: match.challenger
                val loser = if (winner.equals(match.challenger, ignoreCase = true)) match.defender else match.challenger
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = RaCard,
                    border = BorderStroke(1.5.dp, if (match.status == RevengeArcStatus.FORFEITED) RaCrimson else RaGold)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        if (match.status == RevengeArcStatus.FORFEITED) RaCrimsonSoft else RaGoldSoft,
                                        RaCard
                                    )
                                )
                            )
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(if (match.status == RevengeArcStatus.FORFEITED) RaCrimson else RaGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (match.status == RevengeArcStatus.FORFEITED) Icons.Outlined.WarningAmber else Icons.Outlined.EmojiEvents,
                                contentDescription = null,
                                tint = Color(0xFF120F07),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = if (match.status == RevengeArcStatus.FORFEITED) "VICTORY BY FORFEIT" else "REVENGE COMPLETE",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                            color = if (match.status == RevengeArcStatus.FORFEITED) RaCrimson else RaGold
                        )
                        Text(
                            text = winner.uppercase(),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = BarlowCondensedFontFamily,
                                letterSpacing = 1.0.sp
                            ),
                            color = RaTextPrimary
                        )
                        Text(
                            text = if (match.status == RevengeArcStatus.FORFEITED) {
                                "${match.defender} chickened out"
                            } else {
                                "FINAL FRAMES ${match.challengerFrames} – ${match.defenderFrames}"
                            },
                            style = MaterialTheme.typography.labelMedium.tabular(),
                            color = RaTextSecondary
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RaGoldSoft)
                                    .border(1.dp, RaGold.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("TITLE AWARDED", style = MaterialTheme.typography.labelSmall, color = RaGold)
                                    Text(
                                        "Owns $loser",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = RaTextPrimary
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(RaCrimsonSoft)
                                    .border(1.dp, RaCrimson.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("7-DAY ROAST TAG", style = MaterialTheme.typography.labelSmall, color = RaCrimson)
                                    Text(
                                        "$winner's Assistant",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = RaTextPrimary
                                    )
                                }
                            }
                        }
                        if (match.forfeitNote.isNotBlank()) {
                            Text(
                                text = "Forfeit: ${match.forfeitNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = RaTextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else if (match.isStarted) {
                // Minimal Best-of-3 Live Frame Scorer
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = RaCard,
                    border = BorderStroke(1.2.dp, RaGold.copy(alpha = 0.65f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "FRAME ${(match.challengerFrames + match.defenderFrames + 1).coerceAtMost(3)} OF 3 • FIRST TO 2",
                            style = MaterialTheme.typography.labelSmall.tabular().copy(letterSpacing = 0.6.sp),
                            color = RaGold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            FrameScoreColumn(
                                name = match.challenger,
                                frames = match.challengerFrames,
                                accent = RaGold,
                                onAdd = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val next = RevengeArcEngine.awardFrame(match, toChallenger = true)
                                    if (next.status != RevengeArcStatus.ACTIVE) onCommitResult(next) else onUpdateMatch(next)
                                },
                                onMinus = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateMatch(RevengeArcEngine.decrementFrame(match, fromChallenger = true))
                                },
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text = "—",
                                style = MaterialTheme.typography.headlineMedium,
                                color = RaTextMuted,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )

                            FrameScoreColumn(
                                name = match.defender,
                                frames = match.defenderFrames,
                                accent = RaCrimson,
                                onAdd = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val next = RevengeArcEngine.awardFrame(match, toChallenger = false)
                                    if (next.status != RevengeArcStatus.ACTIVE) onCommitResult(next) else onUpdateMatch(next)
                                },
                                onMinus = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateMatch(RevengeArcEngine.decrementFrame(match, fromChallenger = false))
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Tale of the Tape Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = RaCard,
                border = BorderStroke(1.dp, RaBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "TALE OF THE TAPE",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                        color = RaGold
                    )
                    TapeRow(
                        label = "WIN RATE",
                        left = if (heat.totalGames > 0) formatWinPct(heat.winRateA) else "0%",
                        right = if (heat.totalGames > 0) formatWinPct(heat.winRateB) else "0%"
                    )
                    TapeRow(
                        label = "H2H GAMES",
                        left = "${heat.totalGames}",
                        right = "${heat.totalGames}"
                    )
                    TapeRow(
                        label = "BEST STREAK",
                        left = "${heat.bestStreakA}W",
                        right = "${heat.bestStreakB}W"
                    )
                    TapeRow(
                        label = "CURRENT STREAK",
                        left = if (heat.currentStreakLeader == match.challenger) "${heat.currentStreakCount}W" else "—",
                        right = if (heat.currentStreakLeader == match.defender) "${heat.currentStreakCount}W" else "—"
                    )
                }
            }

            // Stakes at Risk Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = RaCard,
                border = BorderStroke(1.dp, RaBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "STAKES AT RISK",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.7.sp),
                        color = RaGold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(RaCardRaised)
                                .border(1.dp, RaGold.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("WINNER GETS", style = MaterialTheme.typography.labelSmall, color = RaGold)
                            Text(
                                text = "\"Owns ${match.defender}\"",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = RaTextPrimary
                            )
                            Text(
                                text = "Defendable rival title + grudge match win",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = RaTextSecondary
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(RaCardRaised)
                                .border(1.dp, RaCrimson.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("LOSER GETS", style = MaterialTheme.typography.labelSmall, color = RaCrimson)
                            Text(
                                text = "\"${match.challenger}'s Assistant\"",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = RaTextPrimary
                            )
                            Text(
                                text = "7-day profile roast tag + forfeit below",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = RaTextSecondary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = match.forfeitNote,
                        onValueChange = { onUpdateMatch(RevengeArcEngine.updateForfeitNote(match, it)) },
                        enabled = isActive,
                        label = { Text("Real-World Forfeit Stake") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RaGold,
                            unfocusedBorderColor = RaBorder,
                            focusedLabelColor = RaGold,
                            unfocusedLabelColor = RaTextMuted,
                            focusedTextColor = RaTextPrimary,
                            unfocusedTextColor = RaTextPrimary,
                            disabledTextColor = RaTextSecondary,
                            disabledBorderColor = RaBorder
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        // Bottom Action Controls
        if (isActive) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!match.isStarted) {
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onUpdateMatch(RevengeArcEngine.startMatch(match))
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RaGold,
                            contentColor = Color(0xFF141004)
                        )
                    ) {
                        Text(
                            text = "LOCK IN & START FRAME 1",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = BarlowCondensedFontFamily,
                                fontSize = 17.sp,
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showForfeitConfirm = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = RaCrimsonBg),
                    border = BorderStroke(1.2.dp, RaCrimson)
                ) {
                    Text(
                        text = "DECLARE FORFEIT / CHICKEN OUT",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = BarlowCondensedFontFamily,
                            fontSize = 15.sp,
                            letterSpacing = 0.7.sp
                        ),
                        color = RaCrimson
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRematch()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RaGold,
                        contentColor = Color(0xFF141004)
                    )
                ) {
                    Icon(Icons.Outlined.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "REMATCH GRUDGE",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, RaBorder)
                ) {
                    Text("DONE", style = MaterialTheme.typography.labelLarge, color = RaTextPrimary)
                }
            }
        }
    }

    if (showForfeitConfirm) {
        AlertDialog(
            onDismissRequest = { showForfeitConfirm = false },
            containerColor = RaCard,
            title = {
                Text(
                    "DECLARE FORFEIT?",
                    style = MaterialTheme.typography.titleMedium.copy(color = RaCrimson)
                )
            },
            text = {
                Text(
                    "${match.challenger} wins by default, earns \"Owns ${match.defender}\", and ${match.defender} receives the 7-day \"${match.challenger}'s Assistant\" tag.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RaTextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showForfeitConfirm = false
                        onCommitResult(RevengeArcEngine.declareForfeit(match))
                    }
                ) {
                    Text("CONFIRM FORFEIT", color = RaCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showForfeitConfirm = false }) {
                    Text("CANCEL", color = RaTextSecondary)
                }
            }
        )
    }
}

@Composable
private fun TapeRow(
    label: String,
    left: String,
    right: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(RaCardRaised)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = left,
            style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
            color = RaTextPrimary,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Start
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.5.sp),
            color = RaTextMuted,
            textAlign = TextAlign.Center
        )
        Text(
            text = right,
            style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
            color = RaTextPrimary,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun FrameScoreColumn(
    name: String,
    frames: Int,
    accent: Color,
    onAdd: () -> Unit,
    onMinus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = name.uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = BarlowCondensedFontFamily,
                fontSize = 16.sp,
                letterSpacing = 0.6.sp
            ),
            color = RaTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "$frames",
            style = MaterialTheme.typography.displaySmall.tabular().copy(fontWeight = FontWeight.Bold),
            color = accent
        )
        // Best-of-3 frame pips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(2) { pipIdx ->
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(if (pipIdx < frames) accent else Color(0xFF282C35))
                        .border(1.dp, accent.copy(alpha = 0.6f), CircleShape)
                )
            }
        }
        Button(
            onClick = onAdd,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = Color(0xFF120F07)
            ),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            modifier = Modifier.height(40.dp)
        ) {
            Text(
                text = "+1 FRAME",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF120F07)
            )
        }
        if (frames > 0) {
            TextButton(
                onClick = onMinus,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text("−1 Undo", style = MaterialTheme.typography.labelSmall, color = RaTextMuted)
            }
        }
    }
}
