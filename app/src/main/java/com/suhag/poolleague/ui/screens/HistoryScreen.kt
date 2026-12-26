package com.suhag.poolleague.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.History
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.suhag.poolleague.data.FinalPlacement
import com.suhag.poolleague.data.TournamentEngine
import com.suhag.poolleague.data.TournamentSnapshot
import com.suhag.poolleague.data.normalizeMatchTag
import com.suhag.poolleague.ui.components.FeltCard
import com.suhag.poolleague.ui.components.RankCircle
import com.suhag.poolleague.ui.components.RankRewardBadge
import com.suhag.poolleague.ui.components.SessionExpenseDialog
import com.suhag.poolleague.ui.components.StatusBadge
import com.suhag.poolleague.ui.components.SubtleDivider
import com.suhag.poolleague.ui.components.formatDatePill
import com.suhag.poolleague.ui.components.formatPlayerName
import com.suhag.poolleague.ui.components.formatRupees
import com.suhag.poolleague.ui.components.formatWinPct
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular

@Composable
fun HistoryScreen(
    history: List<TournamentSnapshot>,
    onUpdateFinalPlacements: (String, List<FinalPlacement>) -> Unit,
    onUpdateExpense: (String, Int?, String) -> Unit = { _, _, _ -> },
    onDeleteEntry: (String, Boolean) -> Unit
) {
    val c = PoolTheme.colors
    val primaryAccent = c.accent

    var expandedId by remember { mutableStateOf<String?>(null) }
    var deleteCandidate by remember { mutableStateOf<TournamentSnapshot?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            FeltCard(borderColor = c.cardBorderStrong) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("TOURNAMENT ARCHIVE", style = MaterialTheme.typography.labelSmall, color = primaryAccent)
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
            }
        }

        if (history.isEmpty()) {
            item(key = "empty") {
                FeltCard(containerColor = c.card) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Outlined.History,
                            contentDescription = null,
                            tint = c.textMuted,
                            modifier = Modifier.size(42.dp)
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
            items(items = history, key = { it.id }) { snap ->
                val isExpanded = expandedId == snap.id
                ExpandableHistoryCard(
                    snapshot = snap,
                    expanded = isExpanded,
                    onToggleExpand = {
                        expandedId = if (isExpanded) null else snap.id
                    },
                    onSaveFinalPlacements = { reordered ->
                        onUpdateFinalPlacements(snap.id, reordered)
                    },
                    onUpdateExpense = { amount, note ->
                        onUpdateExpense(snap.id, amount, note)
                    },
                    onDelete = { deleteCandidate = snap }
                )
            }
        }
    }

    deleteCandidate?.let { snap ->
        DeleteHistoryDialog(
            snapshot = snap,
            onDismiss = { deleteCandidate = null },
            onConfirmDelete = { rollback ->
                if (expandedId == snap.id) expandedId = null
                onDeleteEntry(snap.id, rollback)
                deleteCandidate = null
            }
        )
    }
}

@Composable
internal fun DeleteHistoryDialog(
    snapshot: TournamentSnapshot,
    onDismiss: () -> Unit,
    onConfirmDelete: (rollbackLeaderboard: Boolean) -> Unit
) {
    val c = PoolTheme.colors
    var rollbackStats by remember(snapshot.id) { mutableStateOf(true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.card,
        title = { Text("Delete Tournament?", style = MaterialTheme.typography.titleMedium, color = c.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (rollbackStats) {
                        "Removes \"${snapshot.title}\" from History and rolls back its points, W–L, winnings, trophies, badges, streaks, auto achievements, and H2H records. Players with 0 remaining games will be removed."
                    } else {
                        "Removes \"${snapshot.title}\" from History only. All-Time Leaderboard totals remain unchanged."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(c.inputBg)
                        .clickable { rollbackStats = !rollbackStats }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = rollbackStats,
                        onCheckedChange = { rollbackStats = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = c.danger,
                            uncheckedColor = c.textMuted,
                            checkmarkColor = androidx.compose.ui.graphics.Color.White
                        )
                    )
                    Text(
                        text = "Also remove stats from All-Time Leaderboard",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = c.textPrimary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirmDelete(rollbackStats) }) {
                Text("DELETE", color = c.danger, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL", color = c.textSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ExpandableHistoryCard(
    snapshot: TournamentSnapshot,
    expanded: Boolean,
    overseasByKey: Map<String, Boolean> = emptyMap(),
    isLocked: Boolean = false,
    onToggleExpand: () -> Unit,
    onSaveFinalPlacements: (List<FinalPlacement>) -> Unit,
    onUpdateExpense: (Int?, String) -> Unit = { _, _ -> },
    onDelete: () -> Unit
) {
    val c = PoolTheme.colors
    var showExpenseEditor by remember(snapshot.id) { mutableStateOf(false) }
    val nameById = remember(snapshot.players) { snapshot.players.associate { it.id to it.name } }
    fun nameOf(id: String?) = id?.let { nameById[it] }?.let { formatPlayerName(it, overseasByKey) } ?: "TBD"
    fun displayOf(raw: String) = formatPlayerName(raw, overseasByKey)

    val playedRounds = snapshot.rounds.count { it.isPlayed }
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(220),
        label = "chevron"
    )
    val topStanding = snapshot.standings.firstOrNull()
    val scoreline = when {
        snapshot.championName != null && snapshot.runnerUpName != null ->
            "Final: ${snapshot.championName} def. ${snapshot.runnerUpName}"
        topStanding != null ->
            "Leader: ${topStanding.playerName} (${topStanding.points} pts, ${topStanding.wins}W-${topStanding.losses}L)"
        else -> "$playedRounds/${snapshot.rounds.size} rounds played"
    }

    FeltCard(
        containerColor = c.card,
        borderColor = if (expanded) c.accentBorder else c.cardBorder,
        borderWidth = if (expanded) 1.3.dp else 1.dp,
        onClick = onToggleExpand
    ) {
        // Header pills row: Date pill + Format badge + Partial/Prize
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusBadge(
                    text = formatDatePill(snapshot.dateMillis),
                    textColor = c.textSecondary,
                    bgColor = c.cardRaised
                )
                StatusBadge(
                    text = "${snapshot.playerCount}P • ${snapshot.rounds.size} RDS",
                    textColor = c.accent,
                    bgColor = c.accentSoft
                )
                if (snapshot.isArchivedEarly) {
                    StatusBadge("PARTIAL", textColor = c.textMuted, bgColor = c.inputBg)
                }
            }
            Icon(
                Icons.Outlined.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = c.textSecondary,
                modifier = Modifier
                    .size(20.dp)
                    .rotate(chevronRotation)
            )
        }

        Spacer(Modifier.height(8.dp))

        Text(
            text = snapshot.title,
            style = MaterialTheme.typography.titleMedium,
            color = c.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))

        // Champion Trophy Badge + Runner-Up + Prize
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(c.goldSoft)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = c.gold, modifier = Modifier.size(13.dp))
                        Text(
                            text = snapshot.championName?.let(::displayOf) ?: "No Champion",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = c.gold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                snapshot.runnerUpName?.let { ru ->
                    Text(
                        text = "2nd: ${displayOf(ru)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                snapshot.totalExpense?.takeIf { it > 0 }?.let { spent ->
                    StatusBadge(
                        text = "₹$spent",
                        textColor = c.textPrimary,
                        bgColor = c.cardRaised,
                        borderColor = c.cardBorder
                    )
                }
                if (snapshot.prizeAmount > 0.0) {
                    StatusBadge(
                        text = formatRupees(snapshot.prizeAmount),
                        textColor = c.win,
                        bgColor = c.winSoft
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = scoreline,
            style = MaterialTheme.typography.bodySmall.tabular(),
            color = c.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Expandable details inline
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(tween(240)) + fadeIn(tween(200)),
            exit = shrinkVertically(tween(200)) + fadeOut(tween(140))
        ) {
            Column(modifier = Modifier.padding(top = 12.dp)) {
                SubtleDivider()
                Spacer(Modifier.height(12.dp))

                // Final post-playoff standings (auto-derived from playoff bracket unless manually overridden)
                val basePlacements = remember(snapshot) { TournamentEngine.extractFinalPlacements(snapshot) }
                var editingOrder by remember(snapshot.id, expanded) { mutableStateOf(false) }
                var draftPlacements by remember(snapshot.id, basePlacements) { mutableStateOf(basePlacements) }
                val standingById = remember(snapshot.standings) { snapshot.standings.associateBy { it.playerId } }
                val hasPlayoffOrder = snapshot.playoffs?.isComplete == true

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (snapshot.manualFinalPlacementsOverride) {
                            "FINAL STANDINGS (MANUAL)"
                        } else if (hasPlayoffOrder) {
                            "FINAL STANDINGS (POST-PLAYOFF)"
                        } else {
                            "FINAL LEAGUE STANDINGS"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textSecondary
                    )
                    if (!isLocked) {
                        if (!editingOrder) {
                            TextButton(
                                onClick = {
                                    draftPlacements = basePlacements
                                    editingOrder = true
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = null, tint = c.accent, modifier = Modifier.size(13.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("FIX ORDER", style = MaterialTheme.typography.labelSmall, color = c.accent)
                            }
                        } else {
                            TextButton(
                                onClick = {
                                    onSaveFinalPlacements(draftPlacements)
                                    editingOrder = false
                                },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Outlined.Check, contentDescription = null, tint = c.accent, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(3.dp))
                                Text("SAVE", style = MaterialTheme.typography.labelSmall, color = c.accent)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                val shownList = if (editingOrder) draftPlacements else basePlacements
                shownList.forEachIndexed { idx, fp ->
                    val displayRank = idx + 1
                    val row = standingById[fp.playerId]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.width(26.dp)) {
                            RankCircle(rank = displayRank, podiumMetallic = true, sizeDp = 20)
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = displayOf(fp.playerName),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = c.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            RankRewardBadge(
                                rank = displayRank,
                                totalPlayers = shownList.size,
                                sizeDp = 17
                            )
                        }
                        if (editingOrder) {
                            IconButton(
                                onClick = {
                                    if (idx > 0) {
                                        draftPlacements = draftPlacements.toMutableList().also {
                                            val tmp = it[idx - 1]; it[idx - 1] = it[idx]; it[idx] = tmp
                                        }
                                    }
                                },
                                enabled = idx > 0,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.ArrowUpward,
                                    contentDescription = "Move up",
                                    tint = if (idx > 0) c.accent else c.textMuted.copy(alpha = 0.3f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (idx < draftPlacements.lastIndex) {
                                        draftPlacements = draftPlacements.toMutableList().also {
                                            val tmp = it[idx + 1]; it[idx + 1] = it[idx]; it[idx] = tmp
                                        }
                                    }
                                },
                                enabled = idx < draftPlacements.lastIndex,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.ArrowDownward,
                                    contentDescription = "Move down",
                                    tint = if (idx < draftPlacements.lastIndex) c.accent else c.textMuted.copy(alpha = 0.3f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else {
                            row?.let {
                                Text(
                                    text = "${it.points} pts",
                                    style = MaterialTheme.typography.bodySmall.tabular().copy(fontWeight = FontWeight.SemiBold),
                                    color = c.gold
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = "${it.wins}W-${it.losses}L (${formatWinPct(it.winPct)})",
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = c.textSecondary
                                )
                            }
                        }
                    }
                    if (idx < shownList.lastIndex) SubtleDivider()
                }

                // Logged Tiebreakers sub-section (if any)
                val loggedTiebreakers = remember(snapshot.tiebreakerMatches) {
                    snapshot.tiebreakerMatches.filter { it.winnerId != null }
                }
                if (loggedTiebreakers.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text("TIEBREAKERS", style = MaterialTheme.typography.labelSmall, color = c.gold)
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        loggedTiebreakers.forEach { tb ->
                            PlayoffLine(
                                stage = "TB",
                                pA = nameOf(tb.playerAId),
                                pB = nameOf(tb.playerBId),
                                winner = nameOf(tb.winnerId)
                            )
                        }
                    }
                }

                // Playoff summary
                snapshot.playoffs?.let { b ->
                    Spacer(Modifier.height(12.dp))
                    Text("PLAYOFF BRACKET", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        PlayoffLine("Q1", nameOf(b.qualifier1.playerAId), nameOf(b.qualifier1.playerBId), nameOf(b.qualifier1.winnerId))
                        PlayoffLine("ELIM", nameOf(b.eliminator.playerAId), nameOf(b.eliminator.playerBId), nameOf(b.eliminator.winnerId))
                        PlayoffLine("Q2", nameOf(b.qualifier2.playerAId), nameOf(b.qualifier2.playerBId), nameOf(b.qualifier2.winnerId))
                        PlayoffLine("FINAL", nameOf(b.grandFinal.playerAId), nameOf(b.grandFinal.playerBId), nameOf(b.grandFinal.winnerId))
                    }
                }

                // Round results
                Spacer(Modifier.height(12.dp))
                Text("MATCH-BY-MATCH ROUNDS ($playedRounds/${snapshot.rounds.size})", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    snapshot.rounds.forEach { r ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(c.inputBg)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "RD ${r.roundNumber.toString().padStart(2, '0')}",
                                    style = MaterialTheme.typography.labelSmall.tabular(),
                                    color = c.accent
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    r.breakerId?.let { bid ->
                                        Text(
                                            "Break: ${nameOf(bid)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.gold
                                        )
                                    }
                                    val idles = r.allIdlePlayerIds
                                    if (idles.isNotEmpty()) {
                                        Text(
                                            "Idle: ${idles.joinToString(" & ") { nameOf(it) }}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.textMuted
                                        )
                                    }
                                }
                            }
                            val pairs = buildList {
                                add(0 to "A: ${r.teamA.joinToString(" & ") { nameOf(it) }}")
                                add(1 to "B: ${r.teamB.joinToString(" & ") { nameOf(it) }}")
                                if (r.teamC.isNotEmpty()) add(2 to "C: ${r.teamC.joinToString(" & ") { nameOf(it) }}")
                            }
                            pairs.forEach { (idx, label) ->
                                val isW = r.winnerTeam == idx
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isW) c.textPrimary else c.textMuted,
                                        fontWeight = if (isW) FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (isW) {
                                        Text("WIN", style = MaterialTheme.typography.labelSmall, color = c.win)
                                    }
                                }
                            }
                            if (r.tags.isNotEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    r.tags.forEach { tag ->
                                        val norm = normalizeMatchTag(tag)
                                        val targets = r.attributedPlayersFor(tag)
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
                        }
                    }
                }

                // Session Expense sub-section
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("SESSION EXPENSE", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                    if (!isLocked) {
                        TextButton(
                            onClick = { showExpenseEditor = true },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Edit,
                                contentDescription = null,
                                tint = c.accent,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = if ((snapshot.totalExpense ?: 0) > 0) "EDIT" else "ADD",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.accent
                            )
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(c.inputBg)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = snapshot.totalExpense?.takeIf { it > 0 }?.let { "₹$it spent" } ?: "Not logged",
                            style = MaterialTheme.typography.bodySmall.tabular().copy(fontWeight = FontWeight.Bold),
                            color = if ((snapshot.totalExpense ?: 0) > 0) c.gold else c.textMuted
                        )
                        if (snapshot.expenseNote.isNotBlank()) {
                            Text(
                                text = snapshot.expenseNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (!isLocked) {
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDelete) {
                            Icon(Icons.Outlined.Delete, contentDescription = null, tint = c.danger, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("DELETE ENTRY", style = MaterialTheme.typography.labelSmall, color = c.danger)
                        }
                    }
                }
            }
        }
    }

    if (showExpenseEditor) {
        SessionExpenseDialog(
            tournamentTitle = snapshot.title,
            initialExpense = snapshot.totalExpense,
            initialNote = snapshot.expenseNote,
            isEditing = true,
            onSave = { amount, note ->
                onUpdateExpense(amount, note)
                showExpenseEditor = false
            },
            onDismiss = { showExpenseEditor = false }
        )
    }
}

@Composable
private fun PlayoffLine(stage: String, pA: String, pB: String, winner: String) {
    val c = PoolTheme.colors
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
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Text(stage, style = MaterialTheme.typography.labelSmall, color = c.textMuted, modifier = Modifier.width(38.dp))
            Text(
                "$pA vs $pB",
                style = MaterialTheme.typography.bodySmall,
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        StatusBadge(
            text = if (winner == "TBD") "—" else "W: $winner",
            textColor = if (winner == "TBD") c.textMuted else c.gold,
            bgColor = if (winner == "TBD") c.cardRaised else c.goldSoft
        )
    }
}
