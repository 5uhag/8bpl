package com.suhag.poolleague.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.suhag.poolleague.ui.theme.BarlowCondensedFontFamily
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suhag.poolleague.data.PlayoffBracket
import com.suhag.poolleague.data.PlayoffMatch
import com.suhag.poolleague.data.StandingRow
import com.suhag.poolleague.data.TournamentEngine
import com.suhag.poolleague.data.TournamentState
import com.suhag.poolleague.data.ViewerPredictions
import com.suhag.poolleague.ui.PlayoffStage
import com.suhag.poolleague.ui.components.FeltCard
import com.suhag.poolleague.ui.components.PoolBallAvatar
import com.suhag.poolleague.ui.components.RankCircle
import com.suhag.poolleague.ui.components.RankRewardBadge
import com.suhag.poolleague.ui.components.SectionHeader
import com.suhag.poolleague.ui.components.StatusBadge
import com.suhag.poolleague.ui.components.SubtleDivider
import com.suhag.poolleague.ui.components.TiebreakerSectionCard
import com.suhag.poolleague.ui.components.formatPlayerName
import com.suhag.poolleague.ui.components.poolTextFieldColors
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular

@Composable
fun BracketScreen(
    activeTournament: TournamentState?,
    standings: List<StandingRow>,
    overseasByKey: Map<String, Boolean>,
    isReadOnlyViewer: Boolean,
    predictions: ViewerPredictions?,
    onPredictChampion: (String) -> Unit,
    onPredictRunnerUp: (String) -> Unit,
    onGoToPlay: () -> Unit,
    onRecordTiebreaker: (String, String, String, String) -> Unit,
    onClearTiebreaker: (String, String) -> Unit,
    onStartOrResetPlayoffs: (List<String>?, Boolean) -> Unit,
    onSetPlayoffWinner: (PlayoffStage, String) -> Unit,
    onAwardTrophy: (Double, Double) -> Unit,
    onStartRematch: () -> Unit,
    onShareStandings: () -> Unit,
    onArchiveAndStartNew: () -> Unit
) {
    val c = PoolTheme.colors
    val primaryAccent = c.accent

    if (activeTournament == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            FeltCard(containerColor = c.card) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Outlined.EmojiEvents,
                        contentDescription = null,
                        tint = c.gold.copy(alpha = 0.8f),
                        modifier = Modifier.size(46.dp)
                    )
                    Text("No Active Tournament", style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
                    Text(
                        "Start a 4, 5, or 6 player league in the Play tab to unlock the IPL-style Top 4 bracket.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onGoToPlay,
                        colors = ButtonDefaults.buttonColors(containerColor = primaryAccent, contentColor = c.onAccent),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("GO TO PLAY", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    val bracket = activeTournament.playoffs
    if (bracket == null) {
        PrePlayoffSeedingView(
            tournament = activeTournament,
            standings = standings,
            overseasByKey = overseasByKey,
            isReadOnlyViewer = isReadOnlyViewer,
            onRecordTiebreaker = onRecordTiebreaker,
            onClearTiebreaker = onClearTiebreaker,
            onStartPlayoffs = { orderedIds, manual -> onStartOrResetPlayoffs(orderedIds, manual) }
        )
    } else {
        ActiveBracketView(
            tournament = activeTournament,
            standings = standings,
            bracket = bracket,
            overseasByKey = overseasByKey,
            isReadOnlyViewer = isReadOnlyViewer,
            predictions = predictions,
            onPredictChampion = onPredictChampion,
            onPredictRunnerUp = onPredictRunnerUp,
            onSetPlayoffWinner = onSetPlayoffWinner,
            onResetWithSeeds = { ids, manual -> onStartOrResetPlayoffs(ids, manual) },
            onAwardTrophy = onAwardTrophy,
            onStartRematch = onStartRematch,
            onShareStandings = onShareStandings,
            onArchiveAndStartNew = onArchiveAndStartNew
        )
    }
}

@Composable
private fun PrePlayoffSeedingView(
    tournament: TournamentState,
    standings: List<StandingRow>,
    overseasByKey: Map<String, Boolean>,
    isReadOnlyViewer: Boolean,
    onRecordTiebreaker: (String, String, String, String) -> Unit,
    onClearTiebreaker: (String, String) -> Unit,
    onStartPlayoffs: (List<String>, Boolean) -> Unit
) {
    val c = PoolTheme.colors
    val primaryAccent = c.accent
    val haptic = LocalHapticFeedback.current

    val playersById = remember(tournament.players) { tournament.players.associateBy { it.id } }
    val tiebreakerMatchups = remember(tournament.players, tournament.rounds, tournament.tiebreakerMatches) {
        TournamentEngine.buildTiebreakerMatchups(
            tournament.players,
            tournament.rounds,
            tournament.tiebreakerMatches
        )
    }
    var skipManualSeed by remember(tournament.id) { mutableStateOf(false) }
    val hasPendingTb = tiebreakerMatchups.any { it.winnerId == null } && !skipManualSeed
    var orderedIds by remember(standings.map { "${it.playerId}:${it.points}:${it.wins}:${it.losses}" }) {
        mutableStateOf(standings.map { it.playerId })
    }
    var manualChanged by remember(standings.map { "${it.playerId}:${it.points}:${it.wins}:${it.losses}" }) { mutableStateOf(false) }
    val standingsById = remember(standings) { standings.associateBy { it.playerId } }
    val ballById = remember(tournament.players) { TournamentEngine.resolvePlayerBallNumbers(tournament.players) }
    val played = tournament.rounds.count { it.isPlayed }
    val total = tournament.rounds.size

    fun moveUp(index: Int) {
        if (index <= 0) return
        val copy = orderedIds.toMutableList()
        val tmp = copy[index - 1]; copy[index - 1] = copy[index]; copy[index] = tmp
        orderedIds = copy
        manualChanged = true
    }

    fun moveDown(index: Int) {
        if (index >= orderedIds.lastIndex) return
        val copy = orderedIds.toMutableList()
        val tmp = copy[index + 1]; copy[index + 1] = copy[index]; copy[index] = tmp
        orderedIds = copy
        manualChanged = true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            FeltCard(borderColor = c.cardBorderStrong) {
                Text("IPL-STYLE TOP 4 PLAYOFFS", style = MaterialTheme.typography.labelSmall, color = primaryAccent)
                Spacer(Modifier.height(4.dp))
                Text("Confirm Qualification & Seeds", style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (played < total) {
                        "League progress: $played/$total rounds played. You can adjust tiebreakers or launch playoffs now."
                    } else {
                        "All $total rounds completed. Review Top 4 seeds and eliminated player(s) below."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )
            }
        }

        if (tiebreakerMatchups.isNotEmpty() && !skipManualSeed) {
            item {
                TiebreakerSectionCard(
                    matchups = tiebreakerMatchups,
                    playersById = playersById,
                    ballNumberById = ballById,
                    overseasByKey = overseasByKey,
                    isReadOnly = isReadOnlyViewer,
                    onPickWinner = onRecordTiebreaker,
                    onClearWinner = onClearTiebreaker,
                    onSkipManualSeed = { skipManualSeed = true }
                )
            }
        } else if (skipManualSeed && tiebreakerMatchups.any { it.winnerId == null }) {
            item {
                FeltCard(containerColor = c.cardRaised, borderColor = c.cardBorderStrong) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Manual seeding enabled — use arrows below to set order.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { skipManualSeed = false }) {
                            Text("SHOW TB", style = MaterialTheme.typography.labelSmall, color = c.accent)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader("Seed Order (Top 4 Qualify)")
            Spacer(Modifier.height(8.dp))
            FeltCard(containerColor = c.card) {
                orderedIds.forEachIndexed { idx, pid ->
                    val row = standingsById[pid] ?: return@forEachIndexed
                    val isElim = idx >= 4
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isElim) c.dangerSoft.copy(alpha = 0.6f) else c.inputBg)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RankCircle(rank = idx + 1, sizeDp = 24)
                        PoolBallAvatar(ballNumber = ballById[pid] ?: (idx + 1), sizeDp = 20)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = formatPlayerName(row.playerName, overseasByKey),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isElim) c.textSecondary else c.textPrimary
                            )
                            Text(
                                text = "${row.points} pts • ${row.wins}W-${row.losses}L",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = c.textMuted
                            )
                        }
                        if (isElim) {
                            StatusBadge("ELIMINATED", textColor = c.danger, bgColor = c.dangerSoft)
                        } else {
                            StatusBadge(
                                text = if (idx < 2) "Q1" else "ELIM",
                                textColor = if (idx < 2) c.gold else c.info,
                                bgColor = if (idx < 2) c.goldSoft else c.infoSoft
                            )
                        }
                        IconButton(
                            onClick = { moveUp(idx) },
                            enabled = idx > 0,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                Icons.Outlined.ArrowUpward,
                                contentDescription = "Move up",
                                tint = if (idx > 0) primaryAccent else c.textMuted.copy(alpha = 0.3f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = { moveDown(idx) },
                            enabled = idx < orderedIds.lastIndex,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                Icons.Outlined.ArrowDownward,
                                contentDescription = "Move down",
                                tint = if (idx < orderedIds.lastIndex) primaryAccent else c.textMuted.copy(alpha = 0.3f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (idx == 3 && orderedIds.size > 4) {
                        Spacer(Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(c.danger.copy(alpha = 0.5f))
                        )
                        Spacer(Modifier.height(8.dp))
                    } else if (idx < orderedIds.lastIndex) {
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }

        item {
            FeltCard {
                Text("PLAYOFF FORMAT", style = MaterialTheme.typography.labelSmall, color = primaryAccent)
                Spacer(Modifier.height(6.dp))
                FormatBullet("Qualifier 1", "#1 vs #2 • Winner → Grand Final")
                FormatBullet("Eliminator", "#3 vs #4 • Loser is eliminated")
                FormatBullet("Qualifier 2", "Eliminator Winner vs Q1 Loser → Final")
                FormatBullet("Grand Final", "Q1 Winner vs Q2 Winner • Trophy Match")
            }
        }

        item {
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onStartPlayoffs(orderedIds.take(4), manualChanged)
                },
                enabled = !isReadOnlyViewer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = primaryAccent, contentColor = c.onAccent)
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (hasPendingTb) "LAUNCH TOP 4 ANYWAY" else "LAUNCH TOP 4 PLAYOFFS",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun FormatBullet(title: String, detail: String) {
    val c = PoolTheme.colors
    Row(
        modifier = Modifier.padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = c.textPrimary,
            modifier = Modifier.width(86.dp)
        )
        Text(text = detail, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
    }
}

@Composable
private fun ActiveBracketView(
    tournament: TournamentState,
    standings: List<StandingRow>,
    bracket: PlayoffBracket,
    overseasByKey: Map<String, Boolean>,
    isReadOnlyViewer: Boolean,
    predictions: ViewerPredictions?,
    onPredictChampion: (String) -> Unit,
    onPredictRunnerUp: (String) -> Unit,
    onSetPlayoffWinner: (PlayoffStage, String) -> Unit,
    onResetWithSeeds: (List<String>, Boolean) -> Unit,
    onAwardTrophy: (Double, Double) -> Unit,
    onStartRematch: () -> Unit,
    onShareStandings: () -> Unit,
    onArchiveAndStartNew: () -> Unit
) {
    val c = PoolTheme.colors
    val primaryAccent = c.accent
    val haptic = LocalHapticFeedback.current

    val playersById = remember(tournament.players) { tournament.players.associateBy { it.id } }
    val ballById = remember(tournament.players) { TournamentEngine.resolvePlayerBallNumbers(tournament.players) }
    fun nameOf(id: String?) = id?.let { playersById[it]?.name }?.let { formatPlayerName(it, overseasByKey) } ?: "TBD"
    fun ballOf(id: String?) = id?.let { ballById[it] }

    var showReseedDialog by remember { mutableStateOf(false) }
    var champPrizeText by remember(tournament.id, tournament.prizeAmount) {
        mutableStateOf(if (tournament.prizeAmount > 0.0) cleanAmount(tournament.prizeAmount) else "")
    }
    var runnerPrizeText by remember(tournament.id, tournament.runnerUpPrize) {
        mutableStateOf(if (tournament.runnerUpPrize > 0.0) cleanAmount(tournament.runnerUpPrize) else "")
    }

    val championName = bracket.championId?.let { playersById[it]?.name }?.let { formatPlayerName(it, overseasByKey) }
    val runnerUpName = bracket.runnerUpId?.let { playersById[it]?.name }?.let { formatPlayerName(it, overseasByKey) }
    val thirdName = bracket.thirdPlaceId?.let { playersById[it]?.name }?.let { formatPlayerName(it, overseasByKey) }
    val fourthName = bracket.fourthPlaceId?.let { playersById[it]?.name }?.let { formatPlayerName(it, overseasByKey) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Rich Champion Celebration Card
        if (bracket.isComplete && championName != null) {
            item(key = "champion_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = c.goldSoft,
                    border = BorderStroke(1.5.dp, c.gold),
                    shadowElevation = 0.dp
                ) {
                    Box {
                        // Subtle top golden radial highlight
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                        ) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        c.gold.copy(alpha = if (c.isDark) 0.32f else 0.25f),
                                        Color.Transparent
                                    ),
                                    center = Offset(size.width * 0.22f, size.height * 0.45f),
                                    radius = size.width * 0.55f
                                ),
                                center = Offset(size.width * 0.22f, size.height * 0.45f),
                                radius = size.width * 0.55f
                            )
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(c.goldHighlight, c.gold, c.goldDeep)
                                            )
                                        )
                                        .border(2.dp, c.goldRim, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Outlined.EmojiEvents,
                                        contentDescription = null,
                                        tint = c.onGold,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = championName,
                                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 26.sp),
                                            color = c.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        RankRewardBadge(
                                            rank = 1,
                                            totalPlayers = tournament.players.size,
                                            sizeDp = 24
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PodiumChip(
                                    rank = 2,
                                    totalPlayers = tournament.players.size,
                                    name = runnerUpName ?: "—",
                                    color = c.podiumSilver,
                                    modifier = Modifier.weight(1f)
                                )
                                PodiumChip(
                                    rank = 3,
                                    totalPlayers = tournament.players.size,
                                    name = thirdName ?: "—",
                                    color = c.podiumBronze,
                                    modifier = Modifier.weight(1f)
                                )
                                PodiumChip(
                                    rank = 4,
                                    totalPlayers = tournament.players.size,
                                    name = fourthName ?: "—",
                                    color = c.bucket,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(Modifier.height(12.dp))
                            SubtleDivider()
                            Spacer(Modifier.height(12.dp))

                            if (!tournament.trophyAwarded && !isReadOnlyViewer) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = champPrizeText,
                                        onValueChange = { champPrizeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("1st Prize (₹)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = poolTextFieldColors(),
                                        textStyle = MaterialTheme.typography.bodyMedium.tabular()
                                    )
                                    OutlinedTextField(
                                        value = runnerPrizeText,
                                        onValueChange = { runnerPrizeText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                        label = { Text("2nd Prize (₹)") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = poolTextFieldColors(),
                                        textStyle = MaterialTheme.typography.bodyMedium.tabular()
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        val p1 = champPrizeText.toDoubleOrNull() ?: 0.0
                                        val p2 = runnerPrizeText.toDoubleOrNull() ?: 0.0
                                        onAwardTrophy(p1, p2)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = c.gold,
                                        contentColor = c.onGold
                                    )
                                ) {
                                    Icon(Icons.Outlined.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "AWARD TROPHY & SAVE",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            } else if (tournament.trophyAwarded) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = c.win, modifier = Modifier.size(18.dp))
                                        Text("TROPHY AWARDED & SAVED", style = MaterialTheme.typography.labelMedium, color = c.win)
                                    }
                                    if (!isReadOnlyViewer) {
                                        TextButton(onClick = onArchiveAndStartNew) {
                                            Text("NEW LEAGUE", color = primaryAccent, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onShareStandings,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, c.goldBorder),
                                    contentPadding = PaddingValues(vertical = 8.dp)
                                ) {
                                    Icon(Icons.Outlined.Share, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("SHARE", style = MaterialTheme.typography.labelSmall, color = c.textPrimary)
                                }
                                if (!isReadOnlyViewer) {
                                    OutlinedButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onStartRematch()
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, c.cardBorderStrong),
                                        contentPadding = PaddingValues(vertical = 8.dp)
                                    ) {
                                        Icon(Icons.Outlined.Replay, contentDescription = null, tint = primaryAccent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("START REMATCH", style = MaterialTheme.typography.labelSmall, color = primaryAccent)
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }

        // Top Bar
        item(key = "bracket_header") {
            if (isReadOnlyViewer && bracket.seededTop4Ids.isNotEmpty()) {
                val champPick = predictions?.predictedChampionId
                val ruPick = predictions?.predictedRunnerUpId
                val champStatus = when {
                    champPick == null -> null
                    !bracket.isComplete -> "PENDING"
                    champPick == bracket.championId -> "HIT"
                    else -> "MISS"
                }
                val ruStatus = when {
                    ruPick == null -> null
                    !bracket.isComplete -> "PENDING"
                    ruPick == bracket.runnerUpId -> "HIT"
                    else -> "MISS"
                }
                FeltCard(containerColor = c.card, borderColor = c.goldBorder.copy(alpha = 0.6f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("YOUR PLAYOFF PREDICTION", style = MaterialTheme.typography.labelSmall, color = c.gold)
                        champStatus?.let {
                            StatusBadge(
                                text = "CHAMP: $it",
                                textColor = when (it) { "HIT" -> c.gold; "MISS" -> c.danger; else -> c.textSecondary },
                                bgColor = when (it) { "HIT" -> c.goldSoft; "MISS" -> c.dangerSoft; else -> c.cardRaised }
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("PICK #1 CHAMPION", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        bracket.seededTop4Ids.forEach { pid ->
                            val picked = champPick == pid
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(4.dp),
                                color = if (picked) c.goldSoft else c.inputBg,
                                border = BorderStroke(1.dp, if (picked) c.gold else c.cardBorder),
                                enabled = !bracket.isComplete,
                                onClick = { onPredictChampion(pid) }
                            ) {
                                Text(
                                    text = playersById[pid]?.name ?: "?",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (picked) c.gold else c.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("OPTIONAL #2 RUNNER-UP", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                        ruStatus?.let {
                            StatusBadge(
                                text = "2ND: $it",
                                textColor = when (it) { "HIT" -> c.gold; "MISS" -> c.danger; else -> c.textSecondary },
                                bgColor = when (it) { "HIT" -> c.goldSoft; "MISS" -> c.dangerSoft; else -> c.cardRaised }
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        bracket.seededTop4Ids.forEach { pid ->
                            val picked = ruPick == pid
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(4.dp),
                                color = if (picked) c.accentSoft else c.inputBg,
                                border = BorderStroke(1.dp, if (picked) c.accent else c.cardBorder),
                                enabled = !bracket.isComplete,
                                onClick = { onPredictRunnerUp(pid) }
                            ) {
                                Text(
                                    text = playersById[pid]?.name ?: "?",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (picked) c.accent else c.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            SectionHeader(
                title = "IPL Playoff Bracket",
                trailing = if (!isReadOnlyViewer) {
                    {
                        OutlinedButton(
                            onClick = { showReseedDialog = true },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, c.cardBorderStrong),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, tint = primaryAccent, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("RE-SEED", style = MaterialTheme.typography.labelSmall, color = primaryAccent)
                        }
                    }
                } else null
            )
            Spacer(Modifier.height(4.dp))
        }

        // True 2-column IPL Playoff Tournament Tree (fits all 4 matches on one screen!)
        item(key = "bracket_tree") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) {
                // Left column (~56%): Q1 -> arrow -> ELIM -> arrow -> Q2
                Column(
                    modifier = Modifier.weight(0.56f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CompactTreeMatchCard(
                        stage = "QUALIFIER 1",
                        tag = "TO FINAL",
                        tagColor = c.gold,
                        tagBg = c.goldSoft,
                        match = bracket.qualifier1,
                        labelA = "Seed #1",
                        labelB = "Seed #2",
                        nameOf = ::nameOf,
                        ballOf = ::ballOf,
                        accent = c.gold,
                        onPickWinner = { pid ->
                            if (!isReadOnlyViewer) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSetPlayoffWinner(PlayoffStage.QUALIFIER_1, pid)
                            }
                        }
                    )
                    TreeDownArrow(
                        label = "Q1 L",
                        color = c.textMuted
                    )
                    CompactTreeMatchCard(
                        stage = "ELIMINATOR",
                        tag = if (bracket.eliminator.winnerId == null) "LOSER OUT" else "OUT",
                        tagColor = c.danger,
                        tagBg = c.dangerSoft,
                        match = bracket.eliminator,
                        labelA = "Seed #3",
                        labelB = "Seed #4",
                        nameOf = ::nameOf,
                        ballOf = ::ballOf,
                        accent = c.info,
                        onPickWinner = { pid ->
                            if (!isReadOnlyViewer) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSetPlayoffWinner(PlayoffStage.ELIMINATOR, pid)
                            }
                        }
                    )
                    TreeDownArrow(
                        label = "ELIM W",
                        color = c.win
                    )
                    CompactTreeMatchCard(
                        stage = "QUALIFIER 2",
                        tag = "TO FINAL",
                        tagColor = c.win,
                        tagBg = c.winSoft,
                        match = bracket.qualifier2,
                        labelA = "Loser Q1",
                        labelB = "Winner Elim",
                        nameOf = ::nameOf,
                        ballOf = ::ballOf,
                        accent = c.win,
                        onPickWinner = { pid ->
                            if (!isReadOnlyViewer) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSetPlayoffWinner(PlayoffStage.QUALIFIER_2, pid)
                            }
                        }
                    )
                }

                // Right column (~44%): top elbow (Q1 -> Final top), centered GRAND FINAL, bottom elbow (Q2 -> Final bottom)
                Column(
                    modifier = Modifier
                        .weight(0.44f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val topColor = if (bracket.qualifier1.winnerId != null) c.gold else c.cardBorderStrong
                    val botColor = if (bracket.qualifier2.winnerId != null) c.gold else c.cardBorderStrong
                    // Top elbow: right edge of Q1 -> horizontal right -> curve down -> arrowhead into top of Grand Final
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        val stroke = 2.dp.toPx()
                        val startY = (size.height * 0.42f).coerceIn(18.dp.toPx(), size.height - 16.dp.toPx())
                        val targetX = size.width * 0.56f
                        val r = 10.dp.toPx().coerceAtMost((targetX) * 0.5f).coerceAtMost((size.height - startY) * 0.6f)
                        val p = Path().apply {
                            moveTo(0f, startY)
                            lineTo(targetX - r, startY)
                            quadraticTo(targetX, startY, targetX, startY + r)
                            lineTo(targetX, size.height - 3.dp.toPx())
                        }
                        drawPath(p, topColor, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        val arrow = Path().apply {
                            moveTo(targetX - 5.dp.toPx(), size.height - 8.dp.toPx())
                            lineTo(targetX, size.height - 2.dp.toPx())
                            lineTo(targetX + 5.dp.toPx(), size.height - 8.dp.toPx())
                        }
                        drawPath(arrow, topColor, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }

                    // Grand Final Card
                    CompactTreeMatchCard(
                        stage = "GRAND FINAL",
                        tag = "CUP MATCH 🏆",
                        tagColor = c.onGold,
                        tagBg = c.gold,
                        match = bracket.grandFinal,
                        labelA = "Winner Q1",
                        labelB = "Winner Q2",
                        nameOf = ::nameOf,
                        ballOf = ::ballOf,
                        accent = c.gold,
                        isFinal = true,
                        footerText = "WINNER TAKES TROPHY",
                        modifier = Modifier.padding(start = 10.dp),
                        onPickWinner = { pid ->
                            if (!isReadOnlyViewer) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSetPlayoffWinner(PlayoffStage.GRAND_FINAL, pid)
                            }
                        }
                    )

                    // Bottom elbow: right edge of Q2 -> horizontal right -> curve up -> arrowhead into bottom of Grand Final
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        val stroke = 2.dp.toPx()
                        val startY = (size.height * 0.58f).coerceIn(16.dp.toPx(), size.height - 18.dp.toPx())
                        val targetX = size.width * 0.56f
                        val r = 10.dp.toPx().coerceAtMost(targetX * 0.5f).coerceAtMost(startY * 0.6f)
                        val p = Path().apply {
                            moveTo(0f, startY)
                            lineTo(targetX - r, startY)
                            quadraticTo(targetX, startY, targetX, startY - r)
                            lineTo(targetX, 3.dp.toPx())
                        }
                        drawPath(p, botColor, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        val arrow = Path().apply {
                            moveTo(targetX - 5.dp.toPx(), 8.dp.toPx())
                            lineTo(targetX, 2.dp.toPx())
                            lineTo(targetX + 5.dp.toPx(), 8.dp.toPx())
                        }
                        drawPath(arrow, botColor, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                }
            }
        }

        // Eliminated chips (5th Eggplant, 6th / Last Poop)
        if (bracket.eliminatedIds.isNotEmpty()) {
            item(key = "eliminated") {
                Spacer(Modifier.height(6.dp))
                FeltCard(containerColor = c.card, borderColor = c.danger.copy(alpha = 0.35f)) {
                    Text("ELIMINATED AFTER LEAGUE", style = MaterialTheme.typography.labelSmall, color = c.danger)
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        bracket.eliminatedIds.forEachIndexed { eIdx, pid ->
                            val row = standings.firstOrNull { it.playerId == pid }
                            val finalRank = 5 + eIdx
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.inputBg)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    RankCircle(rank = finalRank, sizeDp = 22)
                                    Text(
                                        text = playersById[pid]?.name?.let { formatPlayerName(it, overseasByKey) } ?: "?",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = c.textPrimary
                                    )
                                    Text(
                                        text = "${row?.points ?: 0} PT",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = c.textMuted
                                    )
                                }
                                RankRewardBadge(
                                    rank = finalRank,
                                    totalPlayers = tournament.players.size
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReseedDialog) {
        ReseedDialog(
            standings = standings,
            currentTop4 = bracket.seededTop4Ids,
            onDismiss = { showReseedDialog = false },
            onApply = { newTop4 ->
                onResetWithSeeds(newTop4, true)
                showReseedDialog = false
            }
        )
    }
}

@Composable
private fun PodiumChip(
    rank: Int,
    totalPlayers: Int,
    name: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(c.card.copy(alpha = if (c.isDark) 0.78f else 0.94f))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        RankRewardBadge(rank = rank, totalPlayers = totalPlayers, sizeDp = 18)
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = c.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TreeDownArrow(
    label: String,
    color: Color
) {
    val c = PoolTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Canvas(
            modifier = Modifier
                .width(18.dp)
                .fillMaxHeight()
        ) {
            val cx = size.width / 2f
            val stroke = 2.dp.toPx()
            val lineCol = c.cardBorderStrong
            drawLine(lineCol, Offset(cx, 0f), Offset(cx, size.height - 3.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
            val arrow = Path().apply {
                moveTo(cx - 4.dp.toPx(), size.height - 7.dp.toPx())
                lineTo(cx, size.height - 2.dp.toPx())
                lineTo(cx + 4.dp.toPx(), size.height - 7.dp.toPx())
            }
            drawPath(arrow, lineCol, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 11.sp),
            color = color
        )
    }
}

@Composable
private fun CompactTreeMatchCard(
    stage: String,
    tag: String,
    tagColor: Color,
    tagBg: Color,
    match: PlayoffMatch,
    labelA: String,
    labelB: String,
    nameOf: (String?) -> String,
    ballOf: (String?) -> Int?,
    accent: Color,
    isFinal: Boolean = false,
    footerText: String? = null,
    modifier: Modifier = Modifier,
    onPickWinner: (String) -> Unit
) {
    val c = PoolTheme.colors
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isFinal) c.cardRaised else c.card,
        border = BorderStroke(
            width = if (isFinal) 1.6.dp else 1.dp,
            color = when {
                isFinal -> c.gold
                match.winnerId != null -> c.cardBorderStrong
                else -> c.cardBorder
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Stage header
            if (isFinal) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = stage,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = BarlowCondensedFontFamily,
                            fontSize = 16.sp,
                            letterSpacing = 0.8.sp
                        ),
                        color = c.gold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    StatusBadge(
                        text = tag,
                        textColor = tagColor,
                        bgColor = tagBg
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stage,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = BarlowCondensedFontFamily,
                            fontSize = 15.sp,
                            letterSpacing = 0.7.sp
                        ),
                        color = if (match.winnerId != null) accent else c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(4.dp))
                    StatusBadge(
                        text = tag,
                        textColor = tagColor,
                        bgColor = tagBg
                    )
                }
            }

            // Player A tile
            CompactTreePlayerRow(
                sublabel = labelA,
                playerName = nameOf(match.playerAId),
                ballNumber = ballOf(match.playerAId),
                enabled = match.isReady && match.playerAId != null,
                isWinner = match.winnerId != null && match.winnerId == match.playerAId,
                isLoser = match.winnerId != null && match.winnerId != match.playerAId,
                onClick = { match.playerAId?.let(onPickWinner) }
            )

            // Player B tile
            CompactTreePlayerRow(
                sublabel = labelB,
                playerName = nameOf(match.playerBId),
                ballNumber = ballOf(match.playerBId),
                enabled = match.isReady && match.playerBId != null,
                isWinner = match.winnerId != null && match.winnerId == match.playerBId,
                isLoser = match.winnerId != null && match.winnerId != match.playerBId,
                onClick = { match.playerBId?.let(onPickWinner) }
            )

            footerText?.let { ft ->
                Text(
                    text = ft,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 0.3.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = c.gold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactTreePlayerRow(
    sublabel: String,
    playerName: String,
    ballNumber: Int?,
    enabled: Boolean,
    isWinner: Boolean,
    isLoser: Boolean,
    onClick: () -> Unit
) {
    val c = PoolTheme.colors
    val isTbd = playerName == "TBD"
    if (isTbd && !enabled) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(6.dp))
                .background(c.inputBg.copy(alpha = 0.35f))
                .padding(horizontal = 8.dp, vertical = 7.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    color = c.cardBorderStrong,
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                    )
                )
            }
            Column {
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 11.sp),
                    color = c.textMuted,
                    maxLines = 1
                )
                Text(
                    text = "TBD",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = BarlowCondensedFontFamily,
                        fontSize = 15.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = c.textMuted,
                    maxLines = 1
                )
            }
        }
    } else {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            shape = RoundedCornerShape(6.dp),
            color = when {
                isWinner -> c.goldSoft
                isLoser -> c.inputBg.copy(alpha = 0.45f)
                else -> c.inputBg
            },
            border = BorderStroke(
                width = if (isWinner) 1.4.dp else 1.dp,
                color = when {
                    isWinner -> c.gold
                    isLoser -> c.hairline
                    else -> c.cardBorder
                }
            ),
            onClick = onClick
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                ballNumber?.let { PoolBallAvatar(ballNumber = it, sizeDp = 17) }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playerName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = BarlowCondensedFontFamily,
                            fontSize = 16.sp,
                            letterSpacing = 0.5.sp
                        ),
                        color = when {
                            isWinner -> c.textPrimary
                            isLoser -> c.textMuted
                            else -> c.textPrimary
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = sublabel,
                        style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 11.sp),
                        color = if (isWinner) c.gold else c.textMuted,
                        maxLines = 1
                    )
                }
                if (isWinner) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(c.gold)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "WIN",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.2.sp
                            ),
                            color = c.onGold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BracketFlowNode(
    leftPill: String? = null,
    leftColor: Color = Color.Transparent,
    leftBg: Color = Color.Transparent,
    rightPill: String? = null,
    rightColor: Color = Color.Transparent,
    rightBg: Color = Color.Transparent,
    centerPill: String? = null,
    centerColor: Color = Color.Transparent,
    centerBg: Color = Color.Transparent,
    accentColor: Color = PoolTheme.colors.cardBorderStrong
) {
    val c = PoolTheme.colors
    val lineColor = accentColor.copy(alpha = 0.55f)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Crisp top connector stem (forked when dual outcomes)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            val cx = size.width / 2f
            val stroke = 2.dp.toPx()
            if (centerPill != null) {
                drawLine(lineColor, Offset(cx, 0f), Offset(cx, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
            } else {
                val leftX = size.width * 0.28f
                val rightX = size.width * 0.72f
                drawLine(c.cardBorderStrong, Offset(cx, 0f), Offset(cx, size.height * 0.45f), strokeWidth = stroke)
                drawLine(c.cardBorderStrong, Offset(leftX, size.height * 0.45f), Offset(rightX, size.height * 0.45f), strokeWidth = stroke)
                drawLine(leftColor.copy(alpha = 0.7f), Offset(leftX, size.height * 0.45f), Offset(leftX, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(rightColor.copy(alpha = 0.65f), Offset(rightX, size.height * 0.45f), Offset(rightX, size.height), strokeWidth = stroke, cap = StrokeCap.Round)
            }
        }
        if (centerPill != null) {
            StatusBadge(
                text = centerPill,
                textColor = centerColor,
                bgColor = centerBg,
                borderColor = centerColor.copy(alpha = 0.55f)
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                leftPill?.let {
                    StatusBadge(
                        text = it,
                        textColor = leftColor,
                        bgColor = leftBg,
                        borderColor = leftColor.copy(alpha = 0.4f)
                    )
                }
                rightPill?.let {
                    StatusBadge(
                        text = it,
                        textColor = rightColor,
                        bgColor = rightBg,
                        borderColor = rightColor.copy(alpha = 0.4f)
                    )
                }
            }
        }
        // Bottom stem with crisp downward arrowhead
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
        ) {
            val cx = size.width / 2f
            val stroke = 2.dp.toPx()
            drawLine(lineColor, Offset(cx, 0f), Offset(cx, size.height - 3.dp.toPx()), strokeWidth = stroke, cap = StrokeCap.Round)
            val arrowPath = Path().apply {
                moveTo(cx - 5.dp.toPx(), size.height - 6.dp.toPx())
                lineTo(cx, size.height - 1.dp.toPx())
                lineTo(cx + 5.dp.toPx(), size.height - 6.dp.toPx())
            }
            drawPath(arrowPath, lineColor, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
private fun PlayoffMatchCard(
    badge: String,
    outcomePill: String,
    outcomeColor: Color,
    outcomeBg: Color,
    subtitle: String,
    match: PlayoffMatch,
    labelA: String,
    labelB: String,
    nameOf: (String?) -> String,
    ballOf: (String?) -> Int?,
    accentColor: Color,
    isFinal: Boolean = false,
    onPickWinner: (String) -> Unit
) {
    val c = PoolTheme.colors
    FeltCard(
        containerColor = if (isFinal) c.cardRaised else c.card,
        borderColor = when {
            isFinal && match.winnerId != null -> c.gold
            isFinal -> c.goldBorder
            match.winnerId != null -> c.cardBorderStrong
            else -> c.cardBorder
        },
        borderWidth = if (isFinal) 1.6.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = BarlowCondensedFontFamily,
                        fontSize = 18.sp,
                        letterSpacing = 1.0.sp
                    ),
                    color = if (isFinal) c.gold else c.textPrimary
                )
                StatusBadge(
                    text = outcomePill,
                    textColor = outcomeColor,
                    bgColor = outcomeBg
                )
            }
            if (match.winnerId != null) {
                Text("EDITABLE", style = MaterialTheme.typography.labelSmall, color = c.win)
            } else if (!match.isReady) {
                Text("WAITING", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
            } else {
                Text("TAP WINNER", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = c.textSecondary)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlayoffPlayerSlot(
                seedTag = labelA,
                playerName = nameOf(match.playerAId),
                ballNumber = ballOf(match.playerAId),
                enabled = match.isReady && match.playerAId != null,
                isWinner = match.winnerId != null && match.winnerId == match.playerAId,
                isLoser = match.winnerId != null && match.winnerId != match.playerAId,
                isFinal = isFinal,
                onClick = { match.playerAId?.let(onPickWinner) },
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(c.cardRaised),
                contentAlignment = Alignment.Center
            ) {
                Text("VS", style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.sp), color = c.textMuted)
            }
            PlayoffPlayerSlot(
                seedTag = labelB,
                playerName = nameOf(match.playerBId),
                ballNumber = ballOf(match.playerBId),
                enabled = match.isReady && match.playerBId != null,
                isWinner = match.winnerId != null && match.winnerId == match.playerBId,
                isLoser = match.winnerId != null && match.winnerId != match.playerBId,
                isFinal = isFinal,
                onClick = { match.playerBId?.let(onPickWinner) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PlayoffPlayerSlot(
    seedTag: String,
    playerName: String,
    ballNumber: Int?,
    enabled: Boolean,
    isWinner: Boolean,
    isLoser: Boolean,
    isFinal: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    val isTbd = playerName == "TBD"
    val winAccent = c.gold
    val winBg = if (isFinal) c.goldSoft else c.cardRaised
    val seedLabel = when {
        seedTag.startsWith("#") -> "Seed $seedTag"
        seedTag == "Q1 L" -> "Q1 Loser"
        seedTag == "Q1 W" -> "Q1 Winner"
        seedTag == "Q2 W" -> "Q2 Winner"
        seedTag == "ELIM W" -> "Elim Winner"
        else -> seedTag
    }

    val bg by animateColorAsState(
        targetValue = when {
            isWinner -> winBg
            isLoser -> c.inputBg.copy(alpha = 0.55f)
            enabled -> c.inputBg
            else -> Color.Transparent
        },
        tween(200),
        label = "slotBg"
    )
    val border by animateColorAsState(
        targetValue = when {
            isWinner -> winAccent
            isLoser -> c.hairline
            enabled -> c.cardBorderStrong
            else -> c.hairline
        },
        tween(200),
        label = "slotBorder"
    )

    if (isTbd && !enabled) {
        // Dashed TBD placeholder box for undecided bracket slots
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .background(c.inputBg.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    color = c.cardBorderStrong,
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    style = Stroke(
                        width = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                )
            }
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = seedLabel,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = c.textMuted
                )
                Text(
                    text = "TBD",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = BarlowCondensedFontFamily,
                        letterSpacing = 1.0.sp
                    ),
                    color = c.textMuted
                )
            }
        }
    } else {
        Surface(
            modifier = modifier,
            enabled = enabled,
            shape = RoundedCornerShape(8.dp),
            color = bg,
            border = BorderStroke(if (isWinner) 1.6.dp else 1.dp, border),
            onClick = onClick
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (isWinner) "WINNER • $seedLabel" else seedLabel,
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = when {
                        isWinner -> winAccent
                        enabled -> c.textMuted
                        else -> c.textMuted
                    },
                    maxLines = 1
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ballNumber?.let { PoolBallAvatar(ballNumber = it, sizeDp = 19) }
                    Text(
                        text = playerName,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = BarlowCondensedFontFamily,
                            fontSize = 18.sp,
                            letterSpacing = 0.6.sp
                        ),
                        color = when {
                            isWinner -> c.textPrimary
                            isLoser -> c.textMuted
                            enabled -> c.textPrimary
                            else -> c.textMuted
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ReseedDialog(
    standings: List<StandingRow>,
    currentTop4: List<String>,
    onDismiss: () -> Unit,
    onApply: (List<String>) -> Unit
) {
    val c = PoolTheme.colors
    val primaryAccent = c.accent
    val initialOrder = remember(standings, currentTop4) {
        val rest = standings.map { it.playerId }.filter { it !in currentTop4 }
        (currentTop4 + rest).distinct()
    }
    var ordered by remember(initialOrder) { mutableStateOf(initialOrder) }
    val byId = remember(standings) { standings.associateBy { it.playerId } }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.card,
        title = { Text("Re-seed / Tiebreaker", style = MaterialTheme.typography.titleMedium, color = c.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "Applying new seeds resets playoff match results.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.danger
                )
                ordered.forEachIndexed { idx, pid ->
                    val r = byId[pid] ?: return@forEachIndexed
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(c.inputBg)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RankCircle(rank = idx + 1, sizeDp = 22)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${r.playerName} (${r.points})",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = if (idx < 4) c.textPrimary else c.textMuted,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (idx > 0) {
                                    ordered = ordered.toMutableList().also {
                                        val t = it[idx - 1]; it[idx - 1] = it[idx]; it[idx] = t
                                    }
                                }
                            },
                            enabled = idx > 0,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Outlined.ArrowUpward, contentDescription = null, tint = if (idx > 0) primaryAccent else c.textMuted.copy(0.3f), modifier = Modifier.size(16.dp))
                        }
                        IconButton(
                            onClick = {
                                if (idx < ordered.lastIndex) {
                                    ordered = ordered.toMutableList().also {
                                        val t = it[idx + 1]; it[idx + 1] = it[idx]; it[idx] = t
                                    }
                                }
                            },
                            enabled = idx < ordered.lastIndex,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.Outlined.ArrowDownward, contentDescription = null, tint = if (idx < ordered.lastIndex) primaryAccent else c.textMuted.copy(0.3f), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(ordered.take(4)) },
                colors = ButtonDefaults.buttonColors(containerColor = primaryAccent, contentColor = c.onAccent),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("APPLY SEEDS", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = c.textSecondary)
            }
        }
    )
}

private fun cleanAmount(value: Double): String {
    return if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}
