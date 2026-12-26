package com.suhag.poolleague.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Share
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suhag.poolleague.data.AggregatedHistoryRow
import com.suhag.poolleague.data.AllTimePlayer
import com.suhag.poolleague.data.EarnedAwards
import com.suhag.poolleague.data.FinalPlacement
import com.suhag.poolleague.data.PlayerChemistry
import com.suhag.poolleague.data.StandingRow
import com.suhag.poolleague.data.TamperLockSettings
import com.suhag.poolleague.data.TournamentEngine
import com.suhag.poolleague.data.TournamentSnapshot
import com.suhag.poolleague.data.TournamentState
import com.suhag.poolleague.ui.components.CompactTrophyStrip
import com.suhag.poolleague.ui.components.FeltCard
import com.suhag.poolleague.ui.components.PlainRankText
import com.suhag.poolleague.ui.components.PoolBallAvatar
import com.suhag.poolleague.ui.components.RankRewardBadge
import com.suhag.poolleague.ui.components.SectionHeader
import com.suhag.poolleague.ui.components.StatusBadge
import com.suhag.poolleague.ui.components.StreakBadge
import com.suhag.poolleague.ui.components.SubtleDivider
import com.suhag.poolleague.ui.components.formatPlayerName
import com.suhag.poolleague.ui.components.formatRupees
import com.suhag.poolleague.ui.components.formatWinPct
import com.suhag.poolleague.ui.components.poolTextFieldColors
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class LeaderboardSegment {
    THIS_NIGHT,
    ALL_TIME,
    HISTORY
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LeaderboardScreen(
    activeTournament: TournamentState?,
    standings: List<StandingRow>,
    streaksByPlayerId: Map<String, Int>,
    chemistryByPlayerId: Map<String, PlayerChemistry>,
    leaderboard: List<AllTimePlayer>,
    history: List<TournamentSnapshot>,
    earnedAwardsByPlayer: Map<String, EarnedAwards>,
    allTimeHistoryRows: List<AggregatedHistoryRow>,
    overseasByKey: Map<String, Boolean>,
    tamperLock: TamperLockSettings,
    isReadOnlyViewer: Boolean,
    onRequestTamperLock: () -> Unit,
    onOpenPlayerChemistry: (PlayerChemistry, Boolean) -> Unit,
    onOpenCareerByName: (String) -> Unit,
    onOpenH2HCompare: () -> Unit,
    onShareStandings: (isThisNight: Boolean) -> Unit,
    onAddPlayer: (String) -> Unit,
    onUpdatePlayer: (AllTimePlayer) -> Unit,
    onDeletePlayer: (String) -> Unit,
    onUpdateFinalPlacements: (String, List<FinalPlacement>) -> Unit,
    onUpdateHistoryExpense: (String, Int?, String) -> Unit = { _, _, _ -> },
    onDeleteHistoryEntry: (String, Boolean) -> Unit
) {
    val c = PoolTheme.colors
    val primaryAccent = c.accent
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val isLocked = tamperLock.isLocked || isReadOnlyViewer

    var segment by remember(activeTournament != null) {
        mutableStateOf(
            if (activeTournament != null && standings.isNotEmpty()) LeaderboardSegment.THIS_NIGHT
            else LeaderboardSegment.ALL_TIME
        )
    }
    var editingId by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var deleteCandidate by remember { mutableStateOf<AllTimePlayer?>(null) }
    var expandedHistoryId by remember { mutableStateOf<String?>(null) }
    var deleteHistoryCandidate by remember { mutableStateOf<TournamentSnapshot?>(null) }

    val totalPrizePool = remember(leaderboard) { leaderboard.sumOf { it.winnings } }
    val totalTrophies = remember(earnedAwardsByPlayer) { earnedAwardsByPlayer.values.sumOf { it.goldCount } }
    val historyByKey = remember(allTimeHistoryRows) { allTimeHistoryRows.associateBy { it.normalizedKey } }
    val ballById = remember(activeTournament?.players) {
        activeTournament?.let { TournamentEngine.resolvePlayerBallNumbers(it.players) }.orEmpty()
    }
    val canCompare = remember(activeTournament, leaderboard, allTimeHistoryRows) {
        buildSet {
            activeTournament?.players?.forEach { add(it.name.trim().lowercase()) }
            leaderboard.forEach { add(it.name.trim().lowercase()) }
            allTimeHistoryRows.forEach { add(it.normalizedKey) }
        }.size >= 2
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top header row (long-press toggles hidden Tamper Lock)
        item(key = "ranks_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .combinedClickable(
                        onClick = {},
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onRequestTamperLock()
                        }
                    )
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "LEADERBOARD",
                    style = MaterialTheme.typography.labelMedium,
                    color = c.textSecondary
                )
                if (tamperLock.isLocked) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = "Locked", tint = c.gold, modifier = Modifier.size(14.dp))
                        Text("LOCKED", style = MaterialTheme.typography.labelSmall, color = c.gold)
                    }
                }
            }
        }

        // Segmented toggle: This Night | All-Time | History (long-press also opens Tamper Lock)
        item(key = "mode_toggle") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.card)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ModeSegmentButton(
                    label = "THIS NIGHT",
                    selected = segment == LeaderboardSegment.THIS_NIGHT,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        segment = LeaderboardSegment.THIS_NIGHT
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRequestTamperLock()
                    },
                    modifier = Modifier.weight(1f)
                )
                ModeSegmentButton(
                    label = "ALL-TIME",
                    selected = segment == LeaderboardSegment.ALL_TIME,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        segment = LeaderboardSegment.ALL_TIME
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRequestTamperLock()
                    },
                    modifier = Modifier.weight(1f)
                )
                ModeSegmentButton(
                    label = "HISTORY",
                    selected = segment == LeaderboardSegment.HISTORY,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        segment = LeaderboardSegment.HISTORY
                    },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onRequestTamperLock()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Summary KPI bar with H2H Compare & Share actions (or History Archive header)
        // Long-press toggles hidden Tamper Lock for RANKS / HISTORY
        item(key = "kpi") {
            if (segment == LeaderboardSegment.HISTORY) {
                val expenseEntries = remember(history) { history.mapNotNull { it.totalExpense?.takeIf { e -> e > 0 } } }
                val totalSpent = remember(expenseEntries) { expenseEntries.sum() }
                val avgSpent = remember(expenseEntries) {
                    if (expenseEntries.isNotEmpty()) totalSpent / expenseEntries.size else 0
                }
                FeltCard(
                    borderColor = if (tamperLock.isLocked) c.goldBorder else c.cardBorderStrong,
                    modifier = Modifier.combinedClickable(
                        onClick = {},
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onRequestTamperLock()
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("TOURNAMENT ARCHIVE", style = MaterialTheme.typography.labelSmall, color = primaryAccent)
                                if (tamperLock.isLocked) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Outlined.Lock, contentDescription = "Locked", tint = c.gold, modifier = Modifier.size(12.dp))
                                        Text("LOCKED", style = MaterialTheme.typography.labelSmall, color = c.gold)
                                    }
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                "${history.size} Saved",
                                style = MaterialTheme.typography.headlineSmall.tabular(),
                                color = c.textPrimary
                            )
                        }
                        StatusBadge(
                            text = "TAP TO EXPAND",
                            textColor = c.textSecondary,
                            bgColor = c.cardRaised
                        )
                    }
                    if (expenseEntries.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        SubtleDivider()
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("TOTAL SPENT", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                                Text(
                                    text = "₹$totalSpent",
                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                    color = c.gold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    "AVG / NIGHT (${expenseEntries.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textMuted
                                )
                                Text(
                                    text = "₹$avgSpent",
                                    style = MaterialTheme.typography.titleMedium.tabular(),
                                    color = c.textPrimary
                                )
                            }
                        }
                    }
                }
            } else {
                val isThisNight = segment == LeaderboardSegment.THIS_NIGHT
                FeltCard(
                    borderColor = if (tamperLock.isLocked && !isThisNight) c.goldBorder else c.cardBorderStrong,
                    modifier = Modifier.combinedClickable(
                        onClick = {},
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onRequestTamperLock()
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isThisNight) "CURRENT LEAGUE" else "ALL-TIME HALL OF FAME",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = primaryAccent
                                )
                                if (tamperLock.isLocked && !isThisNight) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Outlined.Lock, contentDescription = "Locked", tint = c.gold, modifier = Modifier.size(12.dp))
                                        Text("LOCKED", style = MaterialTheme.typography.labelSmall, color = c.gold)
                                    }
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (isThisNight) {
                                    activeTournament?.title?.ifBlank { "${standings.size} Players" } ?: "No Active League"
                                } else {
                                    "${leaderboard.size} Players • $totalTrophies Cups"
                                },
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                color = c.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!isThisNight && totalPrizePool > 0.0) {
                                Text(
                                    text = "Total Winnings: ${formatRupees(totalPrizePool)}",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = c.textSecondary
                                )
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (canCompare) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = c.cardRaised,
                                    border = BorderStroke(1.dp, c.cardBorderStrong),
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onOpenH2HCompare()
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Outlined.CompareArrows, contentDescription = "H2H Compare", tint = c.gold, modifier = Modifier.size(16.dp))
                                        Text("H2H", style = MaterialTheme.typography.labelSmall, color = c.textPrimary)
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = c.cardRaised,
                                border = BorderStroke(1.dp, c.cardBorderStrong),
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onShareStandings(isThisNight)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Outlined.Share, contentDescription = "Share Standings", tint = c.gold, modifier = Modifier.size(16.dp))
                                    Text("SHARE", style = MaterialTheme.typography.labelSmall, color = c.textPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (segment == LeaderboardSegment.HISTORY) {
            if (history.isEmpty()) {
                item(key = "history_empty") {
                    FeltCard(containerColor = c.card) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.History,
                                contentDescription = null,
                                tint = c.textMuted,
                                modifier = Modifier.size(40.dp)
                            )
                            Text("No Saved Tournaments", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Text(
                                "Completed finals and archived snapshots appear here with full standings and round-by-round results.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(items = history, key = { _, snap -> "hist_${snap.id}" }) { _, snap ->
                    val isExpanded = expandedHistoryId == snap.id
                    ExpandableHistoryCard(
                        snapshot = snap,
                        expanded = isExpanded,
                        overseasByKey = overseasByKey,
                        isLocked = isLocked,
                        onToggleExpand = {
                            expandedHistoryId = if (isExpanded) null else snap.id
                        },
                        onSaveFinalPlacements = { reordered ->
                            onUpdateFinalPlacements(snap.id, reordered)
                        },
                        onUpdateExpense = { amount, note ->
                            onUpdateHistoryExpense(snap.id, amount, note)
                        },
                        onDelete = { deleteHistoryCandidate = snap }
                    )
                }
            }
        } else if (segment == LeaderboardSegment.THIS_NIGHT) {
            if (activeTournament == null || standings.isEmpty()) {
                item(key = "no_night") {
                    FeltCard(containerColor = c.card) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.Leaderboard, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(38.dp))
                            Text("No Active League Tonight", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Text(
                                "Start a tournament on the Play tab to view live chemistry, breaks, streaks, and H2H breakdowns.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                item(key = "night_header") {
                    SectionHeader(title = "Tap any player for chemistry & rivalries")
                }
                itemsIndexed(items = standings, key = { _, row -> "night_${row.playerId}" }) { idx, row ->
                    val chem = chemistryByPlayerId[row.playerId]
                    val streak = streaksByPlayerId[row.playerId] ?: 0
                    val ballNum = ballById[row.playerId] ?: (idx + 1)
                    FeltCard(
                        containerColor = if (idx == 0) c.cardRaised else c.card,
                        borderColor = if (idx == 0) c.goldBorder else c.cardBorder,
                        onClick = { chem?.let { onOpenPlayerChemistry(it, false) } }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PlainRankText(rank = row.rank, widthDp = 24)
                            PoolBallAvatar(ballNumber = ballNum, sizeDp = 26)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = formatPlayerName(row.playerName, overseasByKey),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = c.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    RankRewardBadge(rank = row.rank, totalPlayers = standings.size, sizeDp = 17)
                                    StreakBadge(streak)
                                }
                                Text(
                                    text = "${row.wins}W–${row.losses}L • ${formatWinPct(row.winPct)} • ${chem?.breaksCount ?: 0} break(s)",
                                    style = MaterialTheme.typography.bodySmall.tabular(),
                                    color = c.textSecondary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${row.points}",
                                    style = MaterialTheme.typography.headlineSmall.tabular(),
                                    color = c.gold
                                )
                                Text("PTS", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                            }
                        }
                    }
                }
            }
        } else {
            item(key = "header") {
                SectionHeader(
                    title = "Tap any player for career card",
                    trailing = {
                        if (!isLocked) {
                            TextButton(
                                onClick = { showAddDialog = true },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, tint = primaryAccent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("ADD", style = MaterialTheme.typography.labelSmall, color = primaryAccent)
                            }
                        }
                    }
                )
            }

            if (leaderboard.isEmpty()) {
                item(key = "empty") {
                    FeltCard(containerColor = c.card) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Leaderboard,
                                contentDescription = null,
                                tint = c.textMuted,
                                modifier = Modifier.size(42.dp)
                            )
                            Text("Leaderboard is Empty", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                            Text(
                                "Finish a tournament and award the trophy, or add players manually to track winnings, points, and trophies.",
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = { showAddDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = primaryAccent, contentColor = c.onAccent),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("ADD FIRST PLAYER", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // Clean tabular column header for All-Time Hall of Fame (NO fixed ball column)
                item(key = "col_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("#", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(28.dp))
                        Text("PLAYER", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                        Text("W–L", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.width(44.dp))
                        Text("WIN%", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.width(44.dp))
                        Text("PTS", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End, modifier = Modifier.width(32.dp))
                        if (!isLocked) Spacer(Modifier.width(40.dp))
                    }
                }

                itemsIndexed(
                    items = leaderboard,
                    key = { _, p -> p.id }
                ) { idx, player ->
                    val isEditing = editingId == player.id && !isLocked
                    if (isEditing) {
                        InlinePlayerEditorCard(
                            rank = idx + 1,
                            player = player,
                            onSave = { updated ->
                                onUpdatePlayer(updated)
                                editingId = null
                            },
                            onCancel = { editingId = null },
                            onDelete = {
                                editingId = null
                                deleteCandidate = player
                            }
                        )
                    } else {
                        val key = player.name.trim().lowercase()
                        val awards = earnedAwardsByPlayer[key] ?: EarnedAwards()
                        val histRow = historyByKey[key]
                        LeaderboardPlayerCard(
                            rank = idx + 1,
                            isOverseas = overseasByKey[key] == true,
                            isLocked = isLocked,
                            awards = awards,
                            histRow = histRow,
                            player = player,
                            onTapRow = { onOpenCareerByName(player.name) },
                            onEdit = { editingId = player.id }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = c.card,
            title = { Text("Add Player to Leaderboard", style = MaterialTheme.typography.titleMedium, color = c.textPrimary) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Player Name") },
                    singleLine = true,
                    colors = poolTextFieldColors(),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            onAddPlayer(name)
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = primaryAccent, contentColor = c.onAccent),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("ADD", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("CANCEL", color = c.textSecondary)
                }
            }
        )
    }

    deleteCandidate?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteCandidate = null },
            containerColor = c.card,
            title = { Text("Remove ${target.name}?", style = MaterialTheme.typography.titleMedium, color = c.textPrimary) },
            text = { Text("This deletes their all-time stats from the leaderboard.", style = MaterialTheme.typography.bodySmall, color = c.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    val targetId = target.id
                    deleteCandidate = null
                    scope.launch {
                        delay(140)
                        onDeletePlayer(targetId)
                    }
                }) {
                    Text("DELETE", color = c.danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidate = null }) {
                    Text("CANCEL", color = c.textSecondary)
                }
            }
        )
    }

    deleteHistoryCandidate?.let { snap ->
        DeleteHistoryDialog(
            snapshot = snap,
            onDismiss = { deleteHistoryCandidate = null },
            onConfirmDelete = { rollback ->
                if (expandedHistoryId == snap.id) expandedHistoryId = null
                onDeleteHistoryEntry(snap.id, rollback)
                deleteHistoryCandidate = null
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ModeSegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) c.accent else Color.Transparent)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = if (selected) c.onAccent else c.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun LeaderboardPlayerCard(
    rank: Int,
    isOverseas: Boolean,
    isLocked: Boolean,
    awards: EarnedAwards,
    histRow: AggregatedHistoryRow?,
    player: AllTimePlayer,
    onTapRow: () -> Unit,
    onEdit: () -> Unit
) {
    val c = PoolTheme.colors
    val targetProgress = (player.displayWinPct / 100.0).toFloat().coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "winPctBar"
    )
    val borderColor = when (rank) {
        1 -> c.goldBorder
        2 -> c.silver.copy(alpha = 0.55f)
        3 -> c.bronze.copy(alpha = 0.55f)
        else -> c.cardBorder
    }

    FeltCard(
        containerColor = if (rank == 1) c.cardRaised else c.card,
        borderColor = borderColor,
        borderWidth = if (rank == 1) 1.5.dp else 1.dp,
        onClick = onTapRow
    ) {
        // Clean, crisp aligned tabular main row (NO fixed ball number, NO inline stacked trophies)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PlainRankText(rank = rank, widthDp = 28)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = formatPlayerName(player.name, isOverseas),
                        style = MaterialTheme.typography.titleMedium,
                        color = c.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    histRow?.let { StreakBadge(it.currentStreak) }
                }
                Text(
                    text = "${formatRupees(player.winnings)}${if ((histRow?.tournamentsPlayed ?: 0) > 0) " • ${histRow!!.tournamentsPlayed}N" else ""}",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = c.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = "${player.wins}–${player.losses}",
                style = MaterialTheme.typography.bodySmall.tabular().copy(fontWeight = FontWeight.SemiBold),
                color = c.textPrimary,
                textAlign = TextAlign.End,
                modifier = Modifier.width(44.dp)
            )
            Text(
                text = formatWinPct(player.displayWinPct),
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = c.textSecondary,
                textAlign = TextAlign.End,
                modifier = Modifier.width(44.dp)
            )
            Text(
                text = "${player.allTimePoints}",
                style = MaterialTheme.typography.titleMedium.tabular(),
                color = c.gold,
                textAlign = TextAlign.End,
                modifier = Modifier.width(32.dp)
            )
            if (!isLocked) {
                IconButton(onClick = onEdit, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = "Edit stats",
                        tint = c.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Separate neat compact Trophy Strip row underneath
        Spacer(Modifier.height(8.dp))
        CompactTrophyStrip(
            awards = awards,
            showZeros = true,
            iconSizeDp = 15
        )

        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(c.inputBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        when {
                            rank == 1 -> c.gold
                            player.displayWinPct >= 50.0 -> c.win
                            else -> c.danger.copy(alpha = 0.78f)
                        }
                    )
            )
        }
    }
}

@Composable
private fun InlinePlayerEditorCard(
    rank: Int,
    player: AllTimePlayer,
    onSave: (AllTimePlayer) -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit
) {
    val c = PoolTheme.colors
    val primaryAccent = c.accent

    var name by remember(player.id) { mutableStateOf(player.name) }
    var winnings by remember(player.id) {
        mutableStateOf(if (player.winnings % 1.0 == 0.0) player.winnings.toLong().toString() else player.winnings.toString())
    }
    var points by remember(player.id) { mutableStateOf(player.allTimePoints.toString()) }
    var wins by remember(player.id) { mutableStateOf(player.wins.toString()) }
    var losses by remember(player.id) { mutableStateOf(player.losses.toString()) }
    var trophies by remember(player.id) { mutableStateOf(player.trophies.toString()) }
    var winPctText by remember(player.id) {
        mutableStateOf(
            player.winPctOverride?.let {
                if (it % 1.0 == 0.0) it.toInt().toString() else String.format("%.1f", it)
            } ?: ""
        )
    }

    FeltCard(
        containerColor = c.card,
        borderColor = primaryAccent,
        borderWidth = 1.5.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlainRankText(rank = rank, widthDp = 24)
                Text("EDIT PLAYER", style = MaterialTheme.typography.labelMedium, color = primaryAccent)
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = c.danger, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            singleLine = true,
            colors = poolTextFieldColors(),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompactNumberField(
                label = "Winnings (₹)",
                value = winnings,
                onChange = { winnings = it.filter { ch -> ch.isDigit() || ch == '.' } },
                decimal = true,
                modifier = Modifier.weight(1f)
            )
            CompactNumberField(
                label = "All-Time Pts",
                value = points,
                onChange = { points = it.filter(Char::isDigit) },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompactNumberField(
                label = "Wins",
                value = wins,
                onChange = { wins = it.filter(Char::isDigit) },
                modifier = Modifier.weight(1f)
            )
            CompactNumberField(
                label = "Losses",
                value = losses,
                onChange = { losses = it.filter(Char::isDigit) },
                modifier = Modifier.weight(1f)
            )
            CompactNumberField(
                label = "Trophies",
                value = trophies,
                onChange = { trophies = it.filter(Char::isDigit) },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CompactNumberField(
                label = "Win % (blank = auto)",
                value = winPctText,
                onChange = { winPctText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                decimal = true,
                modifier = Modifier.weight(1f)
            )
            if (winPctText.isNotEmpty()) {
                TextButton(onClick = { winPctText = "" }) {
                    Text("AUTO", style = MaterialTheme.typography.labelSmall, color = c.win)
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onCancel,
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, c.cardBorder)
            ) {
                Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp), tint = c.textSecondary)
                Spacer(Modifier.width(4.dp))
                Text("CANCEL", color = c.textSecondary, style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = {
                    val override = winPctText.trim().toDoubleOrNull()?.coerceIn(0.0, 100.0)
                    onSave(
                        player.copy(
                            name = name.trim().ifBlank { player.name },
                            winnings = winnings.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            allTimePoints = points.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                            wins = wins.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                            losses = losses.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                            trophies = trophies.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                            winPctOverride = override
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryAccent, contentColor = c.onAccent),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("SAVE", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun CompactNumberField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    decimal: Boolean = false,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number
        ),
        colors = poolTextFieldColors(),
        shape = RoundedCornerShape(8.dp),
        textStyle = MaterialTheme.typography.bodyMedium.tabular(),
        modifier = modifier
    )
}
