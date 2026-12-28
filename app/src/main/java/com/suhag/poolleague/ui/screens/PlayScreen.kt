package com.suhag.poolleague.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material.icons.outlined.SportsBaseball
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.suhag.poolleague.R
import com.suhag.poolleague.data.NEGATIVE_MATCH_TAGS
import com.suhag.poolleague.data.PlayMode
import com.suhag.poolleague.data.Player
import com.suhag.poolleague.data.QUICK_MATCH_TAGS
import com.suhag.poolleague.data.RosterPlayer
import com.suhag.poolleague.data.RoundMatch
import com.suhag.poolleague.data.SetupDraft
import com.suhag.poolleague.data.StandingRow
import com.suhag.poolleague.data.TEAM_DEFAULT_TAGS
import com.suhag.poolleague.data.TournamentEngine
import com.suhag.poolleague.data.TournamentState
import com.suhag.poolleague.data.ViewerPredictions
import com.suhag.poolleague.data.normalizeMatchTag
import com.suhag.poolleague.ui.components.BallPickerDialog
import com.suhag.poolleague.ui.components.FeltCard
import com.suhag.poolleague.ui.components.PlainRankText
import com.suhag.poolleague.ui.components.PoolBallAvatar
import com.suhag.poolleague.ui.components.RankCircle
import com.suhag.poolleague.ui.components.RankRewardBadge
import com.suhag.poolleague.ui.components.SectionHeader
import com.suhag.poolleague.ui.components.SelectSavedPlayerDialog
import com.suhag.poolleague.ui.components.StatusBadge
import com.suhag.poolleague.ui.components.StreakBadge
import com.suhag.poolleague.ui.components.SubtleDivider
import com.suhag.poolleague.ui.components.TiebreakerSectionCard
import com.suhag.poolleague.ui.components.formatPlayerName
import com.suhag.poolleague.ui.components.formatWinPct
import com.suhag.poolleague.ui.components.poolTextFieldColors
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular

@Composable
fun PlayScreen(
    draft: SetupDraft,
    roster: List<RosterPlayer>,
    overseasByKey: Map<String, Boolean>,
    isReadOnlyViewer: Boolean,
    playLocked: Boolean,
    lockPin: String,
    predictions: ViewerPredictions?,
    activeTournament: TournamentState?,
    standings: List<StandingRow>,
    streaksByPlayerId: Map<String, Int>,
    defendingChampionName: String?,
    onSelectPlayerCount: (Int) -> Unit,
    onUpdateDraftName: (Int, String) -> Unit,
    onUpdateDraftBall: (Int, Int) -> Unit,
    onAddRosterPlayer: (String, Boolean) -> Unit,
    onAddDraftPlayer: () -> Unit,
    onRemoveDraftPlayer: (Int) -> Unit,
    onUpdateDraftRounds: (Int) -> Unit,
    onUpdateDraftPrize: (String) -> Unit,
    onStartTournament: () -> Unit,
    onRecordWinner: (String, Int?) -> Unit,
    onToggleRoundTag: (String, String) -> Unit,
    onSetRoundTagTargets: (String, String, List<String>) -> Unit,
    onUpdateRound: (RoundMatch) -> Unit,
    onAddExtraRound: () -> Unit,
    onSetActiveRoundCount: (Int) -> Unit,
    onDeleteRound: (String) -> Unit,
    onReshuffleUnplayed: () -> Unit,
    onRenamePlayer: (String, String) -> Unit,
    onUpdateTitle: (String) -> Unit,
    onRecordTiebreaker: (String, String, String, String) -> Unit,
    onClearTiebreaker: (String, String) -> Unit,
    onTogglePlayLock: (Boolean) -> Unit,
    onRequestUnlockPlayWithPin: () -> Unit,
    onNotifyPlayLocked: () -> Unit = {},
    onPredictRoundWinner: (String, Int) -> Unit,
    onShareLiveScorecard: () -> Unit,
    onOpenRules: () -> Unit,
    onGoToBracket: () -> Unit,
    onStartPlayoffs: () -> Unit,
    onArchiveTournament: (Boolean) -> Unit,
    onDiscardTournament: () -> Unit,
    playMode: PlayMode = PlayMode.IPL_LEAGUE,
    onSelectPlayMode: (PlayMode) -> Unit = {},
    jackpotNames: List<String> = listOf("", "", "", ""),
    jackpotBalls: List<Int> = listOf(1, 2, 3, 4),
    jackpotCycles: Int = 3,
    onUpdateJackpotName: (Int, String) -> Unit = { _, _ -> },
    onUpdateJackpotBall: (Int, Int) -> Unit = { _, _ -> },
    onUpdateJackpotCycles: (Int) -> Unit = {},
    onStartJackpot: () -> Unit = {}
) {
    if (activeTournament == null) {
        SetupView(
            draft = draft,
            roster = roster,
            overseasByKey = overseasByKey,
            defendingChampionName = defendingChampionName,
            playMode = playMode,
            onSelectPlayMode = onSelectPlayMode,
            jackpotNames = jackpotNames,
            jackpotBalls = jackpotBalls,
            jackpotCycles = jackpotCycles,
            onUpdateJackpotName = onUpdateJackpotName,
            onUpdateJackpotBall = onUpdateJackpotBall,
            onUpdateJackpotCycles = onUpdateJackpotCycles,
            onStartJackpot = onStartJackpot,
            onSelectPlayerCount = onSelectPlayerCount,
            onUpdateDraftName = onUpdateDraftName,
            onUpdateDraftBall = onUpdateDraftBall,
            onAddRosterPlayer = onAddRosterPlayer,
            onAddDraftPlayer = onAddDraftPlayer,
            onRemoveDraftPlayer = onRemoveDraftPlayer,
            onUpdateDraftRounds = onUpdateDraftRounds,
            onUpdateDraftPrize = onUpdateDraftPrize,
            onOpenRules = onOpenRules,
            onStartTournament = onStartTournament
        )
    } else {
        ActiveTournamentView(
            tournament = activeTournament,
            standings = standings,
            streaksByPlayerId = streaksByPlayerId,
            overseasByKey = overseasByKey,
            isReadOnlyViewer = isReadOnlyViewer,
            playLocked = playLocked,
            lockPin = lockPin,
            predictions = predictions,
            onRecordWinner = onRecordWinner,
            onToggleRoundTag = onToggleRoundTag,
            onSetRoundTagTargets = onSetRoundTagTargets,
            onUpdateRound = onUpdateRound,
            onAddExtraRound = onAddExtraRound,
            onSetActiveRoundCount = onSetActiveRoundCount,
            onDeleteRound = onDeleteRound,
            onReshuffleUnplayed = onReshuffleUnplayed,
            onRenamePlayer = onRenamePlayer,
            onUpdateTitle = onUpdateTitle,
            onRecordTiebreaker = onRecordTiebreaker,
            onClearTiebreaker = onClearTiebreaker,
            onTogglePlayLock = onTogglePlayLock,
            onRequestUnlockPlayWithPin = onRequestUnlockPlayWithPin,
            onNotifyPlayLocked = onNotifyPlayLocked,
            onPredictRoundWinner = onPredictRoundWinner,
            onShareLiveScorecard = onShareLiveScorecard,
            onOpenRules = onOpenRules,
            onGoToBracket = onGoToBracket,
            onStartPlayoffs = onStartPlayoffs,
            onArchiveTournament = onArchiveTournament,
            onDiscardTournament = onDiscardTournament
        )
    }
}

@Composable
private fun SetupView(
    draft: SetupDraft,
    roster: List<RosterPlayer>,
    overseasByKey: Map<String, Boolean>,
    defendingChampionName: String?,
    playMode: PlayMode = PlayMode.IPL_LEAGUE,
    onSelectPlayMode: (PlayMode) -> Unit = {},
    jackpotNames: List<String> = listOf("", "", "", ""),
    jackpotBalls: List<Int> = listOf(1, 2, 3, 4),
    jackpotCycles: Int = 3,
    onUpdateJackpotName: (Int, String) -> Unit = { _, _ -> },
    onUpdateJackpotBall: (Int, Int) -> Unit = { _, _ -> },
    onUpdateJackpotCycles: (Int) -> Unit = {},
    onStartJackpot: () -> Unit = {},
    onSelectPlayerCount: (Int) -> Unit,
    onUpdateDraftName: (Int, String) -> Unit,
    onUpdateDraftBall: (Int, Int) -> Unit,
    onAddRosterPlayer: (String, Boolean) -> Unit,
    onAddDraftPlayer: () -> Unit,
    onRemoveDraftPlayer: (Int) -> Unit,
    onUpdateDraftRounds: (Int) -> Unit,
    onUpdateDraftPrize: (String) -> Unit,
    onOpenRules: () -> Unit,
    onStartTournament: () -> Unit
) {
    val c = PoolTheme.colors
    val haptic = LocalHapticFeedback.current
    val primaryAccent = c.accent
    var ballPickerIndex by remember { mutableStateOf<Int?>(null) }
    var playerPickerIndex by remember { mutableStateOf<Int?>(null) }
    var jackpotBallPickerIndex by remember { mutableStateOf<Int?>(null) }
    var jackpotPlayerPickerIndex by remember { mutableStateOf<Int?>(null) }
    val isJackpot = playMode == PlayMode.JACKPOT_PTS
    val jackpotReady = jackpotNames.size == 4 && jackpotNames.all { it.isNotBlank() }

    // Resolve preview default ball for each setup slot (1..7 then 9..15) so balls never collide
    val resolvedDraftBalls = remember(draft.playerNames.size, draft.playerBalls) {
        val used = mutableSetOf<Int>()
        val out = MutableList<Int>(draft.playerNames.size) { 1 }
        draft.playerNames.indices.forEach { i ->
            val explicit = draft.playerBalls.getOrNull(i)
            if (explicit != null && explicit in 1..15 && explicit !in used) {
                used += explicit
                out[i] = explicit
            }
        }
        draft.playerNames.indices.forEach { i ->
            val explicit = draft.playerBalls.getOrNull(i)
            if (explicit == null || explicit !in 1..15 || out[i] != explicit) {
                val next = TournamentEngine.NON_CHAMPION_BALL_POOL.firstOrNull { it !in used } ?: (i + 1)
                used += next
                out[i] = next
            }
        }
        out
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = c.card,
                border = BorderStroke(1.dp, c.cardBorderStrong)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pool_badge),
                        contentDescription = "8BPL",
                        modifier = Modifier.size(38.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "IPL-STYLE 8-BALL",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = com.suhag.poolleague.ui.theme.BarlowCondensedFontFamily,
                                fontSize = 20.sp,
                                letterSpacing = 0.9.sp
                            ),
                            color = c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Shuffled pairs • Top 4 Playoffs",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onOpenRules, modifier = Modifier.size(40.dp)) {
                        Icon(
                            Icons.AutoMirrored.Outlined.MenuBook,
                            contentDescription = "House Rules",
                            tint = primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Sleek 2-option Mode Switcher Pill directly underneath the top banner
        item(key = "mode_switcher") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.card)
                    .border(1.dp, c.cardBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    PlayMode.IPL_LEAGUE to "IPL LEAGUE",
                    PlayMode.JACKPOT_PTS to "JACKPOT PTS"
                ).forEach { (mode, label) ->
                    val selected = playMode == mode
                    val bg by animateColorAsState(
                        if (selected) c.gold else Color.Transparent,
                        tween(180),
                        label = "modePillBg"
                    )
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        color = bg,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectPlayMode(mode)
                        }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = com.suhag.poolleague.ui.theme.BarlowCondensedFontFamily,
                                    fontSize = 15.sp,
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (selected) c.onGold else c.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (isJackpot) {
            // Jackpot 4-Player Free-For-All Setup (strictly capped at 4 slots, NO 4/5/6 selector)
            item(key = "jp_players") {
                FeltCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PLAYERS (4)",
                            style = MaterialTheme.typography.labelMedium,
                            color = c.gold
                        )
                        StatusBadge("FREE-FOR-ALL", textColor = c.gold, bgColor = c.goldSoft)
                    }
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        (0 until 4).forEach { idx ->
                            val name = jackpotNames.getOrElse(idx) { "" }
                            val ball = jackpotBalls.getOrElse(idx) { idx + 1 }
                            val isFilled = name.isNotBlank()
                            val isOverseas = isFilled && overseasByKey[name.trim().lowercase()] == true
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            jackpotBallPickerIndex = idx
                                        }
                                        .padding(2.dp)
                                ) {
                                    PoolBallAvatar(ballNumber = ball, sizeDp = 30)
                                }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isFilled) c.inputBg else c.inputBg.copy(alpha = 0.7f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (idx == 0 && isFilled) c.gold.copy(alpha = 0.7f)
                                        else if (isFilled) c.cardBorderStrong
                                        else c.cardBorder
                                    ),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        jackpotPlayerPickerIndex = idx
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = if (isFilled) formatPlayerName(name, isOverseas) else "Tap to select Player ${idx + 1}",
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isFilled) FontWeight.SemiBold else FontWeight.Normal
                                                ),
                                                color = if (isFilled) c.textPrimary else c.textMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (idx == 0) {
                                                StatusBadge("HOST", textColor = c.gold, bgColor = c.goldSoft)
                                            }
                                        }
                                        Text(
                                            text = if (isFilled) "SWAP" else "PICK",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isFilled) c.textSecondary else c.gold
                                        )
                                    }
                                }
                                if (isFilled) {
                                    IconButton(
                                        onClick = { onUpdateJackpotName(idx, "") },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.Close,
                                            contentDescription = "Clear player",
                                            tint = c.textMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "jp_rounds") {
                FeltCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("JACKPOT ROUNDS", style = MaterialTheme.typography.labelMedium, color = c.gold)
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "Free-For-All • 15 balls random points",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StepperButton(
                                icon = Icons.Outlined.Remove,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateJackpotCycles((jackpotCycles - 1).coerceIn(1, 10))
                                },
                                sizeDp = 36
                            )
                            Box(
                                modifier = Modifier
                                    .width(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.inputBg)
                                    .border(1.dp, c.cardBorder, RoundedCornerShape(8.dp))
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$jackpotCycles",
                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                    color = c.gold
                                )
                            }
                            StepperButton(
                                icon = Icons.Outlined.Add,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onUpdateJackpotCycles((jackpotCycles + 1).coerceIn(1, 10))
                                },
                                sizeDp = 36
                            )
                        }
                    }
                }
            }

            item(key = "jp_start") {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onStartJackpot()
                    },
                    enabled = jackpotReady,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = c.gold,
                        contentColor = c.onGold,
                        disabledContainerColor = c.cardRaised,
                        disabledContentColor = c.textMuted
                    )
                ) {
                    Text(
                        text = if (jackpotReady) "START JACKPOT →" else "SELECT ALL 4 PLAYERS",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 0.6.sp
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        } else {
        item {
            SectionHeader("Player Count & Format")
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(4, 5, 6).forEach { count ->
                    val selected = draft.playerNames.size == count
                    val bg by animateColorAsState(
                        if (selected) primaryAccent else c.card,
                        tween(180),
                        label = "countBg"
                    )
                    val borderCol by animateColorAsState(
                        if (selected) primaryAccent else c.cardBorder,
                        tween(180),
                        label = "countBorder"
                    )
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                        border = BorderStroke(1.dp, borderCol),
                        shadowElevation = 0.dp,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSelectPlayerCount(count)
                        }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.headlineSmall.tabular(),
                                color = if (selected) c.onAccent else c.textPrimary
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = when (count) {
                                    4 -> "2v2 SHUFFLE"
                                    5 -> "2v2 + 1 IDLE"
                                    else -> "2v2 + 2 IDLE"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) c.onAccent.copy(alpha = 0.85f) else c.textSecondary
                            )
                        }
                    }
                }
            }
        }

        item {
            FeltCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PLAYERS (${draft.playerNames.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = primaryAccent
                    )
                    if (draft.playerNames.size < 6) {
                        TextButton(
                            onClick = onAddDraftPlayer,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Add,
                                contentDescription = "Add player",
                                tint = primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("ADD PLAYER", style = MaterialTheme.typography.labelSmall, color = primaryAccent)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    draft.playerNames.forEachIndexed { idx, name ->
                        val isFilled = name.isNotBlank()
                        val isOverseas = isFilled && overseasByKey[name.trim().lowercase()] == true
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        ballPickerIndex = idx
                                    }
                                    .padding(2.dp)
                            ) {
                                PoolBallAvatar(ballNumber = resolvedDraftBalls.getOrElse(idx) { idx + 1 }, sizeDp = 30)
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                color = if (isFilled) c.inputBg else c.inputBg.copy(alpha = 0.7f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isFilled) c.cardBorderStrong else c.cardBorder
                                ),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    playerPickerIndex = idx
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (isFilled) {
                                                formatPlayerName(name, isOverseas)
                                            } else {
                                                "Tap to select Player ${idx + 1}"
                                            },
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (isFilled) FontWeight.SemiBold else FontWeight.Normal
                                            ),
                                            color = if (isFilled) c.textPrimary else c.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (isOverseas) {
                                            StatusBadge("OVERSEAS", textColor = c.gold, bgColor = c.goldSoft)
                                        }
                                    }
                                    Text(
                                        text = if (isFilled) "SWAP" else "PICK",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isFilled) c.textSecondary else primaryAccent
                                    )
                                }
                            }
                            if (draft.playerNames.size > 4) {
                                IconButton(
                                    onClick = { onRemoveDraftPlayer(idx) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        contentDescription = "Remove",
                                        tint = c.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            FeltCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("LEAGUE ROUNDS", style = MaterialTheme.typography.labelMedium, color = primaryAccent)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = when (draft.playerNames.size) {
                                5 -> "Fair idle: ~${draft.roundCount / 5} each • Use multiples of 5 (5, 10, 15)"
                                6 -> "Fair idle: ~${(draft.roundCount * 2) / 6} each • Use multiples of 3 or 6 (6, 9, 12)"
                                else -> "Balanced breaks: multiples of 4 (4, 8, 12)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StepperButton(
                            icon = Icons.Outlined.Remove,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateDraftRounds(draft.roundCount - 1)
                            },
                            sizeDp = 36
                        )
                        Box(
                            modifier = Modifier
                                .width(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(c.inputBg)
                                .border(1.dp, c.cardBorder, RoundedCornerShape(8.dp))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${draft.roundCount}",
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                color = primaryAccent
                            )
                        }
                        StepperButton(
                            icon = Icons.Outlined.Add,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateDraftRounds(draft.roundCount + 1)
                            },
                            sizeDp = 36
                        )
                    }
                }
            }
        }

        // Dedicated Prize Pool card with generous breathing room
        item {
            FeltCard {
                Text("WINNER PRIZE POOL (OPTIONAL)", style = MaterialTheme.typography.labelMedium, color = c.gold)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Pre-fills the Grand Final trophy payout for All-Time Winnings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = draft.prizeAmount,
                    onValueChange = { onUpdateDraftPrize(it.filter { ch -> ch.isDigit() || ch == '.' }) },
                    label = { Text("Prize Pool (₹)") },
                    prefix = {
                        Text(
                            "₹ ",
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            color = c.gold
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(8.dp),
                    colors = poolTextFieldColors(),
                    textStyle = MaterialTheme.typography.titleMedium.tabular()
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val presets = listOf("100", "200", "300", "500")
                    presets.forEach { amt ->
                        val active = draft.prizeAmount.trim() == amt
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) primaryAccent else c.inputBg,
                            border = BorderStroke(1.dp, if (active) primaryAccent else c.cardBorder),
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onUpdateDraftPrize(amt)
                            }
                        ) {
                            Text(
                                text = "₹$amt",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = if (active) c.onAccent else c.textPrimary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1.1f),
                        shape = RoundedCornerShape(8.dp),
                        color = c.inputBg,
                        border = BorderStroke(1.dp, c.cardBorder),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onUpdateDraftPrize("")
                        }
                    ) {
                        Text(
                            text = "CLEAR",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onStartTournament()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryAccent,
                    contentColor = c.onAccent
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "START TOURNAMENT",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 0.6.sp
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
        }
        }
    }

    jackpotBallPickerIndex?.let { idx ->
        val pName = jackpotNames.getOrNull(idx).orEmpty().ifBlank { "Player ${idx + 1}" }
        val taken = jackpotBalls.filterIndexed { i, _ -> i != idx }.toSet()
        BallPickerDialog(
            playerName = pName,
            currentBall = jackpotBalls.getOrNull(idx),
            takenBalls = taken,
            isDefendingChampion = false,
            defendingChampionName = defendingChampionName,
            onSelect = { ball ->
                onUpdateJackpotBall(idx, ball)
                jackpotBallPickerIndex = null
            },
            onDismiss = { jackpotBallPickerIndex = null }
        )
    }

    jackpotPlayerPickerIndex?.let { idx ->
        val otherKeys = jackpotNames
            .filterIndexed { i, _ -> i != idx }
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()
        SelectSavedPlayerDialog(
            slotNumber = idx + 1,
            roster = roster,
            currentPlayerName = jackpotNames.getOrNull(idx).orEmpty(),
            assignedOtherKeys = otherKeys,
            onSelectPlayer = { chosen ->
                onUpdateJackpotName(idx, chosen)
            },
            onAddAndSelectPlayer = { newName, isOverseas ->
                onAddRosterPlayer(newName, isOverseas)
                onUpdateJackpotName(idx, newName)
            },
            onClearSlot = {
                onUpdateJackpotName(idx, "")
            },
            onDismiss = { jackpotPlayerPickerIndex = null }
        )
    }

    ballPickerIndex?.let { idx ->
        val pName = draft.playerNames.getOrNull(idx).orEmpty().ifBlank { "Player ${idx + 1}" }
        val isChamp = defendingChampionName != null &&
            draft.playerNames.getOrNull(idx)?.trim()?.equals(defendingChampionName, ignoreCase = true) == true
        val taken = resolvedDraftBalls.filterIndexed { i, _ -> i != idx }.toSet()
        BallPickerDialog(
            playerName = pName,
            currentBall = resolvedDraftBalls.getOrNull(idx),
            takenBalls = taken,
            isDefendingChampion = isChamp,
            defendingChampionName = defendingChampionName,
            onSelect = { ball ->
                onUpdateDraftBall(idx, ball)
                ballPickerIndex = null
            },
            onDismiss = { ballPickerIndex = null }
        )
    }

    playerPickerIndex?.let { idx ->
        val otherKeys = draft.playerNames
            .filterIndexed { i, _ -> i != idx }
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .toSet()
        SelectSavedPlayerDialog(
            slotNumber = idx + 1,
            roster = roster,
            currentPlayerName = draft.playerNames.getOrNull(idx).orEmpty(),
            assignedOtherKeys = otherKeys,
            onSelectPlayer = { chosen ->
                onUpdateDraftName(idx, chosen)
            },
            onAddAndSelectPlayer = { newName, isOverseas ->
                onAddRosterPlayer(newName, isOverseas)
                onUpdateDraftName(idx, newName)
            },
            onClearSlot = {
                onUpdateDraftName(idx, "")
            },
            onDismiss = { playerPickerIndex = null }
        )
    }
}

@Composable
private fun StepperButton(
    icon: ImageVector,
    onClick: () -> Unit,
    sizeDp: Int = 34,
    muted: Boolean = false
) {
    val c = PoolTheme.colors
    val accent = c.accent
    Surface(
        modifier = Modifier.alpha(if (muted) 0.45f else 1f),
        shape = RoundedCornerShape(8.dp),
        color = c.cardRaised,
        border = BorderStroke(1.dp, c.cardBorderStrong),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.size(sizeDp.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = if (muted) c.textMuted else accent, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ActiveTournamentView(
    tournament: TournamentState,
    standings: List<StandingRow>,
    streaksByPlayerId: Map<String, Int>,
    overseasByKey: Map<String, Boolean>,
    isReadOnlyViewer: Boolean,
    playLocked: Boolean,
    lockPin: String,
    predictions: ViewerPredictions?,
    onRecordWinner: (String, Int?) -> Unit,
    onToggleRoundTag: (String, String) -> Unit,
    onSetRoundTagTargets: (String, String, List<String>) -> Unit,
    onUpdateRound: (RoundMatch) -> Unit,
    onAddExtraRound: () -> Unit,
    onSetActiveRoundCount: (Int) -> Unit,
    onDeleteRound: (String) -> Unit,
    onReshuffleUnplayed: () -> Unit,
    onRenamePlayer: (String, String) -> Unit,
    onUpdateTitle: (String) -> Unit,
    onRecordTiebreaker: (String, String, String, String) -> Unit,
    onClearTiebreaker: (String, String) -> Unit,
    onTogglePlayLock: (Boolean) -> Unit,
    onRequestUnlockPlayWithPin: () -> Unit,
    onNotifyPlayLocked: () -> Unit,
    onPredictRoundWinner: (String, Int) -> Unit,
    onShareLiveScorecard: () -> Unit,
    onOpenRules: () -> Unit,
    onGoToBracket: () -> Unit,
    onStartPlayoffs: () -> Unit,
    onArchiveTournament: (Boolean) -> Unit,
    onDiscardTournament: () -> Unit
) {
    val editBlocked = isReadOnlyViewer || playLocked
    val c = PoolTheme.colors
    val haptic = LocalHapticFeedback.current
    val primaryAccent = c.accent
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val playersById = remember(tournament.players) { tournament.players.associateBy { it.id } }
    val ballNumberById = remember(tournament.players) {
        TournamentEngine.resolvePlayerBallNumbers(tournament.players)
    }
    val playedCount = tournament.rounds.count { it.isPlayed }
    val totalCount = tournament.rounds.size
    val nextUnplayedIndex = tournament.rounds.indexOfFirst { !it.isPlayed }
    val progress = if (totalCount > 0) playedCount.toFloat() / totalCount.toFloat() else 0f
    val hasCutoffTie = remember(standings) { TournamentEngine.hasCutoffTie(standings) }
    val tiebreakerMatchups = remember(tournament.players, tournament.rounds, tournament.tiebreakerMatches, playedCount, totalCount) {
        if (playedCount == totalCount && totalCount > 0) {
            TournamentEngine.buildTiebreakerMatchups(
                tournament.players,
                tournament.rounds,
                tournament.tiebreakerMatches
            )
        } else {
            tournament.tiebreakerMatches.filter { it.winnerId != null }
        }
    }
    val hasPendingTiebreaker = tiebreakerMatchups.any { it.winnerId == null }
    val hasIdle = tournament.players.size >= 5

    var editingRound by remember { mutableStateOf<RoundMatch?>(null) }
    var renamingPlayer by remember { mutableStateOf<Player?>(null) }
    var showTitleDialog by remember { mutableStateOf(false) }
    var showFinishMenu by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    val showGoToTop by remember {
        derivedStateOf { listState.firstVisibleItemIndex >= 2 }
    }
    val allRoundsPlayed = playedCount == totalCount && totalCount > 0

    Box(modifier = Modifier.fillMaxSize()) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 76.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header status card
        item(key = "header") {
            FeltCard(borderColor = if (playLocked) c.goldBorder else c.cardBorderStrong) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = !isReadOnlyViewer) {
                                if (playLocked) onNotifyPlayLocked() else showTitleDialog = true
                            }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = tournament.title.ifBlank { "${tournament.players.size}P League" },
                                style = MaterialTheme.typography.titleMedium,
                                color = c.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (!editBlocked) {
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = "Rename tournament",
                                    tint = c.textMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$playedCount / $totalCount rounds played • ${tournament.players.size} players",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = c.textSecondary
                            )
                            if (isReadOnlyViewer) {
                                StatusBadge("READ-ONLY", textColor = c.gold, bgColor = c.goldSoft)
                            } else if (playLocked) {
                                StatusBadge("LOCKED", textColor = c.gold, bgColor = c.goldSoft, borderColor = c.goldBorder)
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onShareLiveScorecard()
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Share,
                                contentDescription = "Share Live Scorecard",
                                tint = c.gold,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = onOpenRules,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = "Rules",
                                tint = c.textSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        if (!isReadOnlyViewer) {
                            IconButton(
                                onClick = {
                                    if (playLocked) onNotifyPlayLocked() else showFinishMenu = true
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .alpha(if (playLocked) 0.4f else 1f)
                            ) {
                                Icon(
                                    Icons.Outlined.Archive,
                                    contentDescription = "Archive or new tournament",
                                    tint = if (playLocked) c.textMuted else primaryAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = if (playedCount == totalCount) c.win else primaryAccent,
                    trackColor = c.inputBg
                )
            }
        }

        // Standings Card
        item(key = "standings") {
            FeltCard(containerColor = c.card) {
                SectionHeader(
                    title = "Live Standings",
                    trailing = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (nextUnplayedIndex >= 0) {
                                val nextRd = tournament.rounds[nextUnplayedIndex].roundNumber
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = c.cardRaised,
                                    border = BorderStroke(1.dp, c.cardBorderStrong),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        scope.launch {
                                            // Offset by dynamic tiebreaker card item when visible
                                            val tbOffset = if (tiebreakerMatchups.isNotEmpty() && tournament.playoffs == null) 1 else 0
                                            listState.animateScrollToItem(4 + tbOffset + nextUnplayedIndex)
                                        }
                                    }
                                ) {
                                    Text(
                                        text = "RD $nextRd ↓",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = primaryAccent,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (hasCutoffTie) {
                                StatusBadge(
                                    text = "TIE",
                                    textColor = c.gold,
                                    bgColor = c.goldSoft,
                                    borderColor = c.goldBorder.copy(alpha = 0.5f)
                                )
                            } else if (tournament.players.size > 4) {
                                StatusBadge(
                                    text = "TOP 4",
                                    textColor = c.win,
                                    bgColor = c.winSoft
                                )
                            }
                        }
                    }
                )
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("#", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(28.dp))
                    Text("PLAYER", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                    Text("PTS", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.width(34.dp))
                    Text("W-L", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.width(42.dp))
                    Text("WIN%", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.width(44.dp))
                    if (hasIdle) {
                        Text("IDL", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.width(28.dp))
                    }
                }
                Spacer(Modifier.height(4.dp))
                SubtleDivider()

                standings.forEachIndexed { idx, row ->
                    val eliminatedZone = tournament.players.size > 4 && idx >= 4
                    val ballNum = ballNumberById[row.playerId] ?: (idx + 1)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (eliminatedZone) c.dangerSoft.copy(alpha = 0.55f)
                                else Color.Transparent
                            )
                            .clickable(enabled = !isReadOnlyViewer) {
                                if (playLocked) onNotifyPlayLocked()
                                else playersById[row.playerId]?.let { renamingPlayer = it }
                            }
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlainRankText(rank = row.rank, widthDp = 28)
                        PoolBallAvatar(ballNumber = ballNum, sizeDp = 21)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = formatPlayerName(row.playerName, overseasByKey),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.SemiBold
                            ),
                            color = if (eliminatedZone) c.textSecondary else c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${row.points}",
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            color = when {
                                idx == 0 -> c.gold
                                eliminatedZone -> c.danger
                                else -> c.textPrimary
                            },
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(34.dp)
                        )
                        Text(
                            text = "${row.wins}-${row.losses}",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = c.textSecondary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(42.dp)
                        )
                        Text(
                            text = formatWinPct(row.winPct),
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = c.textSecondary,
                            textAlign = TextAlign.End,
                            modifier = Modifier.width(44.dp)
                        )
                        if (hasIdle) {
                            Text(
                                text = "${row.idleCount}",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = c.textMuted,
                                textAlign = TextAlign.End,
                                modifier = Modifier.width(28.dp)
                            )
                        }
                    }
                    if (idx == 3 && tournament.players.size > 4) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .height(1.dp)
                                .background(c.danger.copy(alpha = 0.45f))
                        )
                    } else if (idx < standings.lastIndex) {
                        SubtleDivider()
                    }
                }
            }
        }

        // Tiebreaker Match Card (appears when league finishes with ties or after any tiebreaker is logged)
        if (tiebreakerMatchups.isNotEmpty() && tournament.playoffs == null) {
            item(key = "tiebreakers") {
                TiebreakerSectionCard(
                    matchups = tiebreakerMatchups,
                    playersById = playersById,
                    ballNumberById = ballNumberById,
                    overseasByKey = overseasByKey,
                    isReadOnly = editBlocked,
                    onLockedTap = if (playLocked && !isReadOnlyViewer) onNotifyPlayLocked else null,
                    onPickWinner = onRecordTiebreaker,
                    onClearWinner = onClearTiebreaker,
                    onSkipManualSeed = onGoToBracket
                )
            }
        }

        // Playoffs CTA
        item(key = "playoffs_cta") {
            val playoffsActive = tournament.playoffs != null
            val ready = playedCount == totalCount && totalCount > 0
            Button(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (playoffsActive || editBlocked) onGoToBracket() else onStartPlayoffs()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (ready || playoffsActive) primaryAccent else c.cardRaised,
                    contentColor = if (ready || playoffsActive) c.onAccent else primaryAccent
                ),
                border = if (!ready && !playoffsActive) BorderStroke(1.dp, c.cardBorderStrong) else null
            ) {
                Icon(Icons.Outlined.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        playoffsActive && tournament.playoffs?.isComplete == true -> "VIEW GRAND FINAL RESULT"
                        playoffsActive -> "OPEN PLAYOFF BRACKET"
                        hasPendingTiebreaker -> "RESOLVE TIEBREAKERS OR SKIP"
                        ready -> "PROCEED TO TOP 4 PLAYOFFS"
                        else -> "PROCEED TO TOP 4 PLAYOFFS"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        // Rounds toolbar
        item(key = "rounds_header") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = "League Rounds ($totalCount)",
                    trailing = if (!isReadOnlyViewer) {
                        {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                StepperButton(
                                    icon = Icons.Outlined.Remove,
                                    muted = playLocked,
                                    onClick = {
                                        if (playLocked) onNotifyPlayLocked()
                                        else if (totalCount > 1) onSetActiveRoundCount(totalCount - 1)
                                    },
                                    sizeDp = 36
                                )
                                Text(
                                    text = "$totalCount",
                                    style = MaterialTheme.typography.labelLarge.tabular(),
                                    color = if (playLocked) c.textMuted else primaryAccent,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                )
                                StepperButton(
                                    icon = Icons.Outlined.Add,
                                    muted = playLocked,
                                    onClick = {
                                        if (playLocked) onNotifyPlayLocked()
                                        else onAddExtraRound()
                                    },
                                    sizeDp = 36
                                )
                            }
                        }
                    } else null
                )
                if (!isReadOnlyViewer) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (playLocked) 0.45f else 1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (playLocked) {
                                    onNotifyPlayLocked()
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onReshuffleUnplayed()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, c.cardBorderStrong),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = c.textPrimary),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Icon(Icons.Outlined.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (playLocked) c.textMuted else primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text("SHUFFLE UNPLAYED", style = MaterialTheme.typography.labelSmall, color = c.textPrimary)
                        }
                        OutlinedButton(
                            onClick = {
                                if (playLocked) {
                                    onNotifyPlayLocked()
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onAddExtraRound()
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, c.cardBorderStrong),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = primaryAccent),
                            contentPadding = PaddingValues(vertical = 8.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = if (playLocked) c.textMuted else primaryAccent)
                            Spacer(Modifier.width(8.dp))
                            Text("ADD ROUND", style = MaterialTheme.typography.labelSmall, color = if (playLocked) c.textMuted else primaryAccent)
                        }
                    }
                }
            }
        }

        // Round cards
        items(items = tournament.rounds, key = { it.id }) { round ->
            RoundCard(
                round = round,
                playersById = playersById,
                ballNumberById = ballNumberById,
                overseasByKey = overseasByKey,
                isReadOnly = editBlocked,
                isViewerMode = isReadOnlyViewer,
                isPredictionMode = isReadOnlyViewer,
                predictedWinner = predictions?.roundPredictions?.get(round.id),
                onPredictWinner = { teamIdx ->
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onPredictRoundWinner(round.id, teamIdx)
                },
                onSelectWinner = { teamIdx ->
                    if (editBlocked) {
                        if (playLocked && !isReadOnlyViewer) onNotifyPlayLocked()
                    } else {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRecordWinner(round.id, teamIdx)
                    }
                },
                onToggleTag = { tag ->
                    if (!isReadOnlyViewer) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onToggleRoundTag(round.id, tag)
                    }
                },
                onSetTagTargets = { tag, targets ->
                    if (!isReadOnlyViewer) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSetRoundTagTargets(round.id, tag, targets)
                    }
                },
                onLockedTap = if (playLocked && !isReadOnlyViewer) onNotifyPlayLocked else null,
                onEditClick = {
                    if (editBlocked) {
                        if (playLocked && !isReadOnlyViewer) onNotifyPlayLocked()
                    } else {
                        editingRound = round
                    }
                }
            )
        }

        // Subtle compact end-of-list footer card back to Standings & Playoffs
        item(key = "rounds_footer") {
            FeltCard(
                containerColor = if (allRoundsPlayed) c.goldSoft else c.card,
                borderColor = if (allRoundsPlayed) c.goldBorder else c.cardBorder,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    scope.launch { listState.animateScrollToItem(0) }
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (allRoundsPlayed) "All $totalCount rounds complete" else "$playedCount / $totalCount rounds played",
                        style = MaterialTheme.typography.bodySmall.tabular().copy(fontWeight = FontWeight.SemiBold),
                        color = if (allRoundsPlayed) c.gold else c.textSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Outlined.ArrowUpward,
                            contentDescription = null,
                            tint = if (allRoundsPlayed) c.gold else c.accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (hasPendingTiebreaker) "TIEBREAKER & TOP" else "STANDINGS & PLAYOFFS",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (allRoundsPlayed) c.gold else c.accent
                        )
                    }
                }
            }
        }
    }

    // Minimal floating "Go to Top / Standings & Playoffs" pill button
    AnimatedVisibility(
        visible = showGoToTop,
        enter = fadeIn(tween(180)) + slideInVertically { it / 2 },
        exit = fadeOut(tween(150)) + slideOutVertically { it / 2 },
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 14.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = if (allRoundsPlayed || hasPendingTiebreaker) c.gold else c.cardRaised,
            border = BorderStroke(
                1.dp,
                if (allRoundsPlayed || hasPendingTiebreaker) c.goldHighlight else c.cardBorderStrong
            ),
            shadowElevation = 2.dp,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                scope.launch { listState.animateScrollToItem(0) }
            }
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Outlined.ArrowUpward,
                    contentDescription = "Scroll to top",
                    tint = if (allRoundsPlayed || hasPendingTiebreaker) c.onGold else c.gold,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = when {
                        hasPendingTiebreaker -> "TOP • TIEBREAKER"
                        allRoundsPlayed -> "STANDINGS & PLAYOFFS"
                        else -> "TOP • STANDINGS"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (allRoundsPlayed || hasPendingTiebreaker) c.onGold else c.textPrimary
                )
            }
        }
    }
    }

    editingRound?.let { target ->
        RoundEditorDialog(
            round = target,
            playersById = playersById,
            ballNumberById = ballNumberById,
            overseasByKey = overseasByKey,
            canDelete = tournament.rounds.size > 1,
            onDismiss = { editingRound = null },
            onSave = { updated ->
                onUpdateRound(updated)
                editingRound = null
            },
            onDelete = {
                onDeleteRound(target.id)
                editingRound = null
            }
        )
    }

    renamingPlayer?.let { p ->
        var text by remember(p.id) { mutableStateOf(p.name) }
        AlertDialog(
            onDismissRequest = { renamingPlayer = null },
            containerColor = c.card,
            title = { Text("Rename Player", style = MaterialTheme.typography.titleMedium, color = c.textPrimary) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    colors = poolTextFieldColors(),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenamePlayer(p.id, text)
                    renamingPlayer = null
                }) {
                    Text("SAVE", color = primaryAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingPlayer = null }) {
                    Text("CANCEL", color = c.textSecondary)
                }
            }
        )
    }

    if (showTitleDialog) {
        var text by remember(tournament.id) { mutableStateOf(tournament.title) }
        AlertDialog(
            onDismissRequest = { showTitleDialog = false },
            containerColor = c.card,
            title = { Text("Tournament Name", style = MaterialTheme.typography.titleMedium, color = c.textPrimary) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    colors = poolTextFieldColors(),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateTitle(text)
                    showTitleDialog = false
                }) {
                    Text("SAVE", color = primaryAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTitleDialog = false }) {
                    Text("CANCEL", color = c.textSecondary)
                }
            }
        )
    }

    if (showFinishMenu) {
        AlertDialog(
            onDismissRequest = { showFinishMenu = false },
            containerColor = c.card,
            title = { Text("Tournament Options", style = MaterialTheme.typography.titleMedium, color = c.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Save a snapshot to History, start a fresh tournament, or discard the current session.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary
                    )
                    Button(
                        onClick = {
                            onArchiveTournament(false)
                            showFinishMenu = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = c.cardRaised, contentColor = c.textPrimary),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("SAVE SNAPSHOT TO HISTORY")
                    }
                    Button(
                        onClick = {
                            onArchiveTournament(true)
                            showFinishMenu = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryAccent, contentColor = c.onAccent),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("ARCHIVE & START NEW")
                    }
                    OutlinedButton(
                        onClick = {
                            showFinishMenu = false
                            confirmDiscard = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, c.danger.copy(alpha = 0.55f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = c.danger),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("DISCARD WITHOUT SAVING")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showFinishMenu = false }) {
                    Text("CLOSE", color = c.textSecondary)
                }
            }
        )
    }

    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            containerColor = c.card,
            title = { Text("Discard Tournament?", style = MaterialTheme.typography.titleMedium, color = c.textPrimary) },
            text = { Text("This clears the current tournament without saving it to History.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onDiscardTournament()
                    confirmDiscard = false
                }) {
                    Text("DISCARD", color = c.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDiscard = false }) {
                    Text("CANCEL", color = c.textSecondary)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoundCard(
    round: RoundMatch,
    playersById: Map<String, Player>,
    ballNumberById: Map<String, Int>,
    overseasByKey: Map<String, Boolean>,
    isReadOnly: Boolean,
    isViewerMode: Boolean = false,
    isPredictionMode: Boolean,
    predictedWinner: Int?,
    onPredictWinner: (Int) -> Unit,
    onSelectWinner: (Int) -> Unit,
    onToggleTag: (String) -> Unit,
    onSetTagTargets: (String, List<String>) -> Unit,
    onLockedTap: (() -> Unit)? = null,
    onEditClick: () -> Unit
) {
    var showTagPicker by remember(round.id) { mutableStateOf(false) }
    val c = PoolTheme.colors
    fun nameOf(id: String) = playersById[id]?.name?.let { formatPlayerName(it, overseasByKey) } ?: "?"
    fun ballOf(id: String) = ballNumberById[id] ?: 8
    val is6P = round.teamC.isNotEmpty()

    val cardBorder by animateColorAsState(
        targetValue = if (round.isPlayed) c.cardBorderStrong else c.cardBorder,
        animationSpec = tween(220),
        label = "roundBorder"
    )

    FeltCard(
        containerColor = c.card,
        borderColor = cardBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ROUND ${round.roundNumber.toString().padStart(2, '0')}",
                    style = MaterialTheme.typography.labelLarge.tabular(),
                    color = if (round.isPlayed) c.accent else c.textPrimary
                )
                if (round.isPlayed) {
                    StatusBadge("DONE", textColor = c.win, bgColor = c.winSoft)
                } else if (!isReadOnly) {
                    StatusBadge("TAP WINNER", textColor = c.textSecondary, bgColor = c.cardRaised)
                }
            }
            if (!isViewerMode) {
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .size(40.dp)
                        .alpha(if (isReadOnly) 0.35f else 1f)
                ) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = "Edit round ${round.roundNumber}",
                        tint = if (isReadOnly) c.textMuted else c.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        if (!is6P) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val pA1 = round.teamA.getOrElse(0) { "" }
                val pA2 = round.teamA.getOrElse(1) { "" }
                val pB1 = round.teamB.getOrElse(0) { "" }
                val pB2 = round.teamB.getOrElse(1) { "" }
                TeamSelectTile(
                    label = "PAIR A",
                    player1 = nameOf(pA1),
                    ball1 = ballOf(pA1),
                    player2 = nameOf(pA2),
                    ball2 = ballOf(pA2),
                    isWinner = round.winnerTeam == 0,
                    isLoser = round.winnerTeam != null && round.winnerTeam != 0,
                    onClick = { onSelectWinner(0) },
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(c.cardRaised)
                        .border(1.dp, c.cardBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VS",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, letterSpacing = 0.sp),
                        color = c.textMuted
                    )
                }
                TeamSelectTile(
                    label = "PAIR B",
                    player1 = nameOf(pB1),
                    ball1 = ballOf(pB1),
                    player2 = nameOf(pB2),
                    ball2 = ballOf(pB2),
                    isWinner = round.winnerTeam == 1,
                    isLoser = round.winnerTeam != null && round.winnerTeam != 1,
                    onClick = { onSelectWinner(1) },
                    modifier = Modifier.weight(1f)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                val teams = listOf(
                    Triple(0, "PAIR A", round.teamA),
                    Triple(1, "PAIR B", round.teamB),
                    Triple(2, "PAIR C", round.teamC)
                )
                teams.forEach { (idx, label, team) ->
                    val isWinner = round.winnerTeam == idx
                    val isLoser = round.winnerTeam != null && !isWinner
                    val bg by animateColorAsState(
                        when {
                            isWinner -> c.cardRaised
                            isLoser -> c.inputBg.copy(alpha = 0.65f)
                            else -> c.inputBg
                        },
                        tween(200),
                        label = "p6bg"
                    )
                    val border by animateColorAsState(
                        when {
                            isWinner -> c.accent
                            isLoser -> c.hairline
                            else -> c.cardBorder
                        },
                        tween(200),
                        label = "p6border"
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = bg,
                        border = BorderStroke(if (isWinner) 1.5.dp else 1.dp, border),
                        onClick = { onSelectWinner(idx) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isWinner) c.gold else c.textMuted
                                )
                                val id1 = team.getOrElse(0) { "" }
                                val id2 = team.getOrElse(1) { "" }
                                PoolBallAvatar(ballNumber = ballOf(id1), sizeDp = 18)
                                PoolBallAvatar(ballNumber = ballOf(id2), sizeDp = 18)
                                Text(
                                    text = "${nameOf(id1)} & ${nameOf(id2)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isLoser) c.textMuted else c.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isWinner) {
                                StatusBadge("+1 PT", textColor = c.onAccent, bgColor = c.accent)
                            }
                        }
                    }
                }
            }
        }

        val idleIds = round.allIdlePlayerIds
        val breakerId = round.breakerId
        if (breakerId != null || idleIds.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (breakerId != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(c.goldSoft)
                            .border(1.dp, c.goldBorder.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            Icons.Outlined.SportsBaseball,
                            contentDescription = "Breaks",
                            tint = c.gold,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "BREAK:",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.gold
                        )
                        PoolBallAvatar(ballNumber = ballOf(breakerId), sizeDp = 15)
                        Text(
                            text = nameOf(breakerId),
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (idleIds.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(RoundedCornerShape(8.dp))
                            .background(c.cardRaised)
                            .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Weekend,
                            contentDescription = null,
                            tint = c.textMuted,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "IDLE:",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textMuted
                        )
                        idleIds.forEachIndexed { idx, idleId ->
                            if (idx > 0) {
                                Text(
                                    text = "&",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textMuted
                                )
                            }
                            PoolBallAvatar(ballNumber = ballOf(idleId), sizeDp = 15)
                            Text(
                                text = nameOf(idleId),
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Compact quick tags row with 2v2 Attribution (Player A | Player B | BOTH)
        Spacer(Modifier.height(8.dp))
        // Local viewer prediction strip (READ-ONLY VIEWER mode only)
        if (isPredictionMode && !is6P) {
            val statusLabel = when {
                predictedWinner == null -> null
                round.winnerTeam == null -> "PENDING"
                round.winnerTeam == predictedWinner -> "HIT"
                else -> "MISS"
            }
            val statusColor = when (statusLabel) {
                "HIT" -> c.gold
                "MISS" -> c.danger
                else -> c.textSecondary
            }
            val statusBg = when (statusLabel) {
                "HIT" -> c.goldSoft
                "MISS" -> c.dangerSoft
                else -> c.cardRaised
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(c.inputBg)
                    .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("PICK", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                listOf(0 to "PAIR A", 1 to "PAIR B").forEach { (idx, label) ->
                    val picked = predictedWinner == idx
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(4.dp),
                        color = if (picked) c.goldSoft else c.cardRaised,
                        border = BorderStroke(1.dp, if (picked) c.gold else c.cardBorder),
                        enabled = !round.isPlayed,
                        onClick = { onPredictWinner(idx) }
                    ) {
                        Text(
                            text = if (picked) "✓ $label" else label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (picked) c.gold else c.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
                statusLabel?.let {
                    StatusBadge(text = it, textColor = statusColor, bgColor = statusBg)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!isViewerMode) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = if (showTagPicker) c.accentSoft else c.inputBg,
                        border = BorderStroke(1.dp, if (showTagPicker) c.accent else c.cardBorder),
                        onClick = { showTagPicker = !showTagPicker }
                    ) {
                        Text(
                            text = if (showTagPicker) "− TAGS" else "+ TAGS",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (showTagPicker) c.accent else c.textMuted,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                if (!showTagPicker || isViewerMode) {
                    round.tags.forEach { rawTag ->
                        val norm = normalizeMatchTag(rawTag)
                        val targets = round.attributedPlayersFor(rawTag)
                        val suffix = when {
                            targets.size >= 2 -> " · BOTH"
                            targets.size == 1 -> " · ${nameOf(targets[0]).uppercase()}"
                            else -> ""
                        }
                        StatusBadge(
                            text = "$norm$suffix",
                            textColor = c.gold,
                            bgColor = c.goldSoft
                        )
                    }
                }
            }

            if (showTagPicker && !isViewerMode) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    QUICK_MATCH_TAGS.forEach { tag ->
                        val active = round.tags.any { normalizeMatchTag(it) == tag }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (active) c.goldSoft else c.cardRaised,
                            border = BorderStroke(1.dp, if (active) c.gold else c.cardBorder),
                            onClick = { onToggleTag(tag) }
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) c.gold else c.textSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Inline 2v2 attribution pickers for each selected tag
                if (round.tags.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        round.tags.forEach { rawTag ->
                            val norm = normalizeMatchTag(rawTag)
                            val pairPool = tagCandidatePlayers(round, norm)
                            val currentTargets = round.attributedPlayersFor(rawTag)
                            val allSelected = pairPool.size >= 2 && pairPool.all { it in currentTargets }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.inputBg)
                                    .border(1.dp, c.hairline, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .horizontalScroll(rememberScrollState()),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "$norm:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.gold
                                )
                                pairPool.forEach { pid ->
                                    val selected = !allSelected && pid in currentTargets
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (selected) c.accent else c.cardRaised,
                                        border = BorderStroke(1.dp, if (selected) c.accent else c.cardBorder),
                                        onClick = { onSetTagTargets(norm, listOf(pid)) }
                                    ) {
                                        Text(
                                            text = nameOf(pid).uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) c.onAccent else c.textSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (pairPool.size >= 2) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (allSelected) c.gold else c.cardRaised,
                                        border = BorderStroke(1.dp, if (allSelected) c.gold else c.cardBorder),
                                        onClick = { onSetTagTargets(norm, pairPool) }
                                    ) {
                                        Text(
                                            text = "BOTH",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (allSelected) c.onGold else c.textSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun tagCandidatePlayers(round: RoundMatch, normalizedTag: String): List<String> {
    val active = (round.teamA + round.teamB + round.teamC).distinct()
    val wt = round.winnerTeam ?: return round.teamA.ifEmpty { active.take(2) }
    val winners = when (wt) {
        0 -> round.teamA
        1 -> round.teamB
        2 -> round.teamC
        else -> emptyList()
    }
    val losers = active.filter { it !in winners }
    return if (normalizedTag in NEGATIVE_MATCH_TAGS && losers.isNotEmpty()) losers else winners
}

@Composable
private fun TeamSelectTile(
    label: String,
    player1: String,
    ball1: Int,
    player2: String,
    ball2: Int,
    isWinner: Boolean,
    isLoser: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    val winAccent = c.accent
    val winBg = c.cardRaised

    val bg by animateColorAsState(
        targetValue = when {
            isWinner -> winBg
            isLoser -> c.inputBg.copy(alpha = 0.65f)
            else -> c.inputBg
        },
        animationSpec = tween(220),
        label = "teamBg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isWinner -> winAccent
            isLoser -> c.hairline
            else -> c.cardBorder
        },
        animationSpec = tween(220),
        label = "teamBorder"
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg,
        border = BorderStroke(
            width = if (isWinner) 1.5.dp else 1.dp,
            color = borderColor
        ),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isWinner) winAccent else c.textMuted
                )
                if (isWinner) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(winAccent)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "+1",
                            style = MaterialTheme.typography.labelSmall.tabular().copy(
                                fontSize = 11.sp,
                                letterSpacing = 0.2.sp
                            ),
                            color = c.onAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            PlayerBallRow(name = player1, ballNumber = ball1, muted = isLoser)
            PlayerBallRow(name = player2, ballNumber = ball2, muted = isLoser)
        }
    }
}

@Composable
private fun PlayerBallRow(name: String, ballNumber: Int, muted: Boolean) {
    val c = PoolTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        PoolBallAvatar(ballNumber = ballNumber, sizeDp = 19)
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = if (muted) c.textMuted else c.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoundEditorDialog(
    round: RoundMatch,
    playersById: Map<String, Player>,
    ballNumberById: Map<String, Int>,
    overseasByKey: Map<String, Boolean>,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onSave: (RoundMatch) -> Unit,
    onDelete: () -> Unit
) {
    val c = PoolTheme.colors
    val accent = c.accent

    var teamA by remember(round.id) { mutableStateOf(round.teamA.toList()) }
    var teamB by remember(round.id) { mutableStateOf(round.teamB.toList()) }
    var teamC by remember(round.id) { mutableStateOf(round.teamC.toList()) }
    var idleIds by remember(round.id) { mutableStateOf(round.allIdlePlayerIds.toList()) }
    var breakerId by remember(round.id) { mutableStateOf(round.breakerId) }
    var winnerTeam by remember(round.id) { mutableStateOf(round.winnerTeam) }
    var tags by remember(round.id) { mutableStateOf(round.tags) }
    var tagTargets by remember(round.id) { mutableStateOf(round.tagTargets) }
    var selectedSlot by remember(round.id) { mutableStateOf<Pair<Int, Int>?>(null) }

    fun nameOf(id: String) = playersById[id]?.name?.let { formatPlayerName(it, overseasByKey) } ?: "?"
    fun ballOf(id: String) = ballNumberById[id] ?: 8

    fun getPlayerAt(slot: Pair<Int, Int>): String? = when (slot.first) {
        0 -> teamA.getOrNull(slot.second)
        1 -> teamB.getOrNull(slot.second)
        2 -> teamC.getOrNull(slot.second)
        3 -> idleIds.getOrNull(slot.second)
        else -> null
    }

    fun setPlayerAt(slot: Pair<Int, Int>, pid: String) {
        when (slot.first) {
            0 -> teamA = teamA.toMutableList().also { it[slot.second] = pid }
            1 -> teamB = teamB.toMutableList().also { it[slot.second] = pid }
            2 -> teamC = teamC.toMutableList().also { it[slot.second] = pid }
            3 -> idleIds = idleIds.toMutableList().also { it[slot.second] = pid }
        }
    }

    fun onTapSlot(slot: Pair<Int, Int>) {
        val current = selectedSlot
        if (current == null) {
            selectedSlot = slot
        } else if (current == slot) {
            selectedSlot = null
        } else {
            val p1 = getPlayerAt(current)
            val p2 = getPlayerAt(slot)
            if (p1 != null && p2 != null) {
                setPlayerAt(current, p2)
                setPlayerAt(slot, p1)
            }
            selectedSlot = null
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = c.card,
            border = BorderStroke(1.dp, c.cardBorderStrong)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "EDIT ROUND ${round.roundNumber.toString().padStart(2, '0')}",
                        style = MaterialTheme.typography.titleMedium.tabular(),
                        color = accent
                    )
                    if (canDelete) {
                        IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = "Delete round",
                                tint = c.danger,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Outlined.SwapHoriz, contentDescription = null, tint = c.textSecondary, modifier = Modifier.size(15.dp))
                    Text(
                        text = if (selectedSlot == null) "Tap any 2 players to swap positions" else "Tap second player to swap",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selectedSlot == null) c.textSecondary else accent
                    )
                }

                EditableTeamRow("PAIR A", 0, teamA, selectedSlot, ::nameOf, ::ballOf, ::onTapSlot)
                EditableTeamRow("PAIR B", 1, teamB, selectedSlot, ::nameOf, ::ballOf, ::onTapSlot)
                if (teamC.isNotEmpty()) {
                    EditableTeamRow("PAIR C", 2, teamC, selectedSlot, ::nameOf, ::ballOf, ::onTapSlot)
                }
                if (idleIds.isNotEmpty()) {
                    EditableTeamRow("IDLE", 3, idleIds, selectedSlot, ::nameOf, ::ballOf, ::onTapSlot)
                }

                // Editable active breaker selector (never idle)
                val activePlayers = (teamA + teamB + teamC).distinct()
                if (activePlayers.isNotEmpty()) {
                    val effectiveBreaker = breakerId?.takeIf { it in activePlayers } ?: activePlayers.first()
                    SubtleDivider()
                    Text("WHO BREAKS", style = MaterialTheme.typography.labelSmall, color = c.gold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        activePlayers.forEach { pid ->
                            val active = effectiveBreaker == pid
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                color = if (active) c.goldSoft else c.inputBg,
                                border = BorderStroke(if (active) 1.4.dp else 1.dp, if (active) c.gold else c.cardBorder),
                                onClick = { breakerId = pid }
                            ) {
                                Text(
                                    text = nameOf(pid),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) c.gold else c.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                SubtleDivider()
                Text("WINNER", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val options = mutableListOf(null to "NONE", 0 to "PAIR A", 1 to "PAIR B")
                    if (teamC.isNotEmpty()) options += (2 to "PAIR C")
                    options.forEach { (wVal, wLabel) ->
                        val active = winnerTeam == wVal
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) accent else c.inputBg,
                            border = BorderStroke(1.dp, if (active) accent else c.cardBorder),
                            onClick = { winnerTeam = wVal }
                        ) {
                            Text(
                                text = wLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) c.onAccent else c.textSecondary,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                SubtleDivider()
                Text("QUICK TAGS", style = MaterialTheme.typography.labelSmall, color = c.gold)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    QUICK_MATCH_TAGS.forEach { tag ->
                        val active = tags.any { normalizeMatchTag(it) == tag }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = if (active) c.goldSoft else c.inputBg,
                            border = BorderStroke(1.dp, if (active) c.gold else c.cardBorder),
                            onClick = {
                                if (active) {
                                    tags = tags.filterNot { normalizeMatchTag(it) == tag }
                                    tagTargets = tagTargets.filterKeys { normalizeMatchTag(it) != tag }
                                } else {
                                    val draftRound = round.copy(
                                        teamA = teamA,
                                        teamB = teamB,
                                        teamC = teamC,
                                        winnerTeam = winnerTeam
                                    )
                                    val pool = tagCandidatePlayers(draftRound, tag)
                                    val defaults = when {
                                        tag in TEAM_DEFAULT_TAGS -> pool
                                        pool.isNotEmpty() -> listOf(pool.first())
                                        else -> emptyList()
                                    }
                                    tags = tags + tag
                                    tagTargets = tagTargets.toMutableMap().apply {
                                        if (defaults.isNotEmpty()) put(tag, defaults)
                                    }
                                }
                            }
                        ) {
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) c.gold else c.textSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (tags.isNotEmpty()) {
                    val draftRound = round.copy(
                        teamA = teamA,
                        teamB = teamB,
                        teamC = teamC,
                        winnerTeam = winnerTeam,
                        tags = tags,
                        tagTargets = tagTargets
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        tags.forEach { rawTag ->
                            val norm = normalizeMatchTag(rawTag)
                            val pool = tagCandidatePlayers(draftRound, norm)
                            val currentTargets = draftRound.attributedPlayersFor(rawTag)
                            val allSelected = pool.size >= 2 && pool.all { it in currentTargets }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(c.inputBg)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                    .horizontalScroll(rememberScrollState()),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("$norm:", style = MaterialTheme.typography.labelSmall, color = c.gold)
                                pool.forEach { pid ->
                                    val sel = !allSelected && pid in currentTargets
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (sel) accent else c.cardRaised,
                                        border = BorderStroke(1.dp, if (sel) accent else c.cardBorder),
                                        onClick = {
                                            tagTargets = tagTargets.toMutableMap().apply { put(norm, listOf(pid)) }
                                        }
                                    ) {
                                        Text(
                                            text = nameOf(pid).uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (sel) c.onAccent else c.textSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                if (pool.size >= 2) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = if (allSelected) c.gold else c.cardRaised,
                                        border = BorderStroke(1.dp, if (allSelected) c.gold else c.cardBorder),
                                        onClick = {
                                            tagTargets = tagTargets.toMutableMap().apply { put(norm, pool) }
                                        }
                                    ) {
                                        Text(
                                            text = "BOTH",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (allSelected) c.onGold else c.textSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("CANCEL", color = c.textSecondary)
                    }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        onClick = {
                            onSave(
                                round.copy(
                                    teamA = teamA,
                                    teamB = teamB,
                                    teamC = teamC,
                                    idlePlayerId = idleIds.singleOrNull(),
                                    idlePlayerIds = idleIds,
                                    breakerId = breakerId?.takeIf { it in (teamA + teamB + teamC) },
                                    winnerTeam = winnerTeam,
                                    tags = tags,
                                    tagTargets = tagTargets
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = c.onAccent),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("SAVE", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditableTeamRow(
    label: String,
    slotType: Int,
    ids: List<String>,
    selectedSlot: Pair<Int, Int>?,
    nameOf: (String) -> String,
    ballOf: (String) -> Int,
    onTapSlot: (Pair<Int, Int>) -> Unit
) {
    val c = PoolTheme.colors
    val accent = c.accent
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = accent, modifier = Modifier.width(50.dp))
        ids.forEachIndexed { idx, pid ->
            val slot = slotType to idx
            val isSel = selectedSlot == slot
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                color = if (isSel) c.goldSoft else c.inputBg,
                border = BorderStroke(if (isSel) 1.5.dp else 1.dp, if (isSel) c.gold else c.cardBorder),
                onClick = { onTapSlot(slot) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PoolBallAvatar(ballNumber = ballOf(pid), sizeDp = 17)
                    Text(
                        text = nameOf(pid),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isSel) c.gold else c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
