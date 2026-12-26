package com.suhag.poolleague.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.PaddingValues
import com.suhag.poolleague.data.H2HComparison
import com.suhag.poolleague.data.PairStat
import com.suhag.poolleague.data.PlayerAchievementSummary
import com.suhag.poolleague.data.PlayerChemistry
import com.suhag.poolleague.data.TamperLockSettings
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular

/**
 * Subtle streak badge shown ONLY when a player wins 3+ in a row (🔥+count)
 * or drops 3+ in a row (❄️+count).
 */
@Composable
fun StreakBadge(
    streak: Int,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    when {
        streak >= 3 -> Box(
            modifier = modifier
                .clip(RoundedCornerShape(4.dp))
                .background(c.goldSoft)
                .border(1.dp, c.goldBorder.copy(alpha = 0.55f), RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = "🔥$streak",
                style = MaterialTheme.typography.labelSmall.tabular().copy(
                    fontSize = 11.sp,
                    letterSpacing = 0.sp
                ),
                color = c.gold,
                fontWeight = FontWeight.SemiBold
            )
        }
        streak <= -3 -> Box(
            modifier = modifier
                .clip(RoundedCornerShape(4.dp))
                .background(c.cardRaised)
                .border(1.dp, c.cardBorderStrong, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = "❄️${-streak}",
                style = MaterialTheme.typography.labelSmall.tabular().copy(
                    fontSize = 11.sp,
                    letterSpacing = 0.sp
                ),
                color = c.textSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * Upgraded Player Career bottom sheet:
 * - Header (avatar, name, current streak badge, bold Win %)
 * - Trophy Case row (CompactTrophyStrip)
 * - 2x2 Career Stats Grid (Total W-L, Nights Played, Best Streak, Breaks)
 * - Rivalry Section (Best Duo, Favorite Victim, True Nemesis)
 * - Compact Full H2H & Partners breakdown
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerChemistrySheet(
    chemistry: PlayerChemistry,
    isOverseas: Boolean = false,
    overseasByKey: Map<String, Boolean> = emptyMap(),
    isCareerView: Boolean = false,
    isReadOnly: Boolean = false,
    achievementSummary: PlayerAchievementSummary? = null,
    onTransferStatus: ((playerName: String, toOverseas: Boolean) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val c = PoolTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val unbeaten = chemistry.opponentBreakdown.none { it.losses > 0 } && chemistry.totalWins > 0
    var confirmTransfer by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.card,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(c.cardBorderStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header (NO permanent ball avatar — balls vary per session)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatPlayerName(chemistry.playerName, isOverseas),
                            style = MaterialTheme.typography.headlineSmall,
                            color = c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        StreakBadge(chemistry.currentStreak)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isCareerView) "PLAYER CAREER CARD" else "TONIGHT'S CHEMISTRY",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.gold
                        )
                        StatusBadge(
                            text = if (isOverseas) "OVERSEAS" else "NATIVE",
                            textColor = if (isOverseas) c.gold else c.textSecondary,
                            bgColor = if (isOverseas) c.goldSoft else c.cardRaised
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = formatWinPct(chemistry.winPct),
                            style = MaterialTheme.typography.headlineSmall.tabular(),
                            color = c.gold
                        )
                        Text("WIN%", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = c.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Transfer between NATIVE <-> OVERSEAS
            if (!isReadOnly && onTransferStatus != null) {
                OutlinedButton(
                    onClick = { confirmTransfer = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, c.cardBorderStrong),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Icon(Icons.Outlined.SwapHoriz, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isOverseas) "TRANSFER TO NATIVE" else "TRANSFER TO OVERSEAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textPrimary
                    )
                }
            }

            // Trophy Case
            SectionHeader("Trophy Case")
            CompactTrophyStrip(
                awards = chemistry.awards,
                showZeros = true,
                iconSizeDp = 17
            )

            // Unlocked Auto & Manual Achievement counts
            achievementSummary?.let { summary ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusBadge(
                        text = "AUTO: ${summary.autoCount}",
                        textColor = c.gold,
                        bgColor = c.goldSoft,
                        borderColor = c.goldBorder.copy(alpha = 0.45f)
                    )
                    StatusBadge(
                        text = "MANUAL: ${summary.manualCount}",
                        textColor = c.textPrimary,
                        bgColor = c.cardRaised,
                        borderColor = c.cardBorderStrong
                    )
                }
            }

            // 2x2 Career Stats Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChemistryKpi(
                        label = "TOTAL W–L",
                        value = "${chemistry.totalWins}–${chemistry.totalLosses}",
                        color = c.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    ChemistryKpi(
                        label = "NIGHTS PLAYED",
                        value = "${chemistry.nightsPlayed}",
                        color = c.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ChemistryKpi(
                        label = "BEST STREAK",
                        value = "${chemistry.bestStreak}W",
                        color = c.gold,
                        modifier = Modifier.weight(1f)
                    )
                    ChemistryKpi(
                        label = "BREAKS",
                        value = "${chemistry.breaksCount}",
                        color = c.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Rivalry Section: Best Duo | Favorite Victim | True Nemesis
            SectionHeader("Rivalries & Chemistry")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RivalryTile(
                    title = "BEST DUO",
                    stat = chemistry.bestPartner,
                    emptyText = "—",
                    accent = c.gold,
                    overseasByKey = overseasByKey,
                    modifier = Modifier.weight(1f)
                )
                RivalryTile(
                    title = "FAV VICTIM",
                    stat = chemistry.favoriteVictim,
                    emptyText = "—",
                    accent = c.textPrimary,
                    overseasByKey = overseasByKey,
                    modifier = Modifier.weight(1f)
                )
                RivalryTile(
                    title = "NEMESIS",
                    stat = chemistry.nemesis,
                    emptyText = if (unbeaten) "None — Unbeaten" else "No Nemesis",
                    accent = if (chemistry.nemesis != null) c.danger else c.textSecondary,
                    overseasByKey = overseasByKey,
                    modifier = Modifier.weight(1f)
                )
            }

            if (chemistry.partnerBreakdown.isNotEmpty()) {
                SectionHeader("With Partners")
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = c.inputBg,
                    border = BorderStroke(1.dp, c.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        chemistry.partnerBreakdown.forEachIndexed { idx, ps ->
                            H2HRow(ps, overseasByKey)
                            if (idx < chemistry.partnerBreakdown.lastIndex) SubtleDivider(Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }

            if (chemistry.opponentBreakdown.isNotEmpty()) {
                SectionHeader("Head-to-Head vs Opponents")
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = c.inputBg,
                    border = BorderStroke(1.dp, c.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        chemistry.opponentBreakdown.forEachIndexed { idx, ps ->
                            H2HRow(ps, overseasByKey)
                            if (idx < chemistry.opponentBreakdown.lastIndex) SubtleDivider(Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }

            if (chemistry.totalWins + chemistry.totalLosses == 0) {
                Text(
                    text = "Play a round to generate partner and head-to-head stats.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textMuted
                )
            }
        }
    }

    if (confirmTransfer && onTransferStatus != null) {
        val toOverseas = !isOverseas
        AlertDialog(
            onDismissRequest = { confirmTransfer = false },
            containerColor = c.card,
            title = {
                Text(
                    text = if (toOverseas) "Transfer to Overseas?" else "Transfer to Native?",
                    style = MaterialTheme.typography.titleMedium,
                    color = c.textPrimary
                )
            },
            text = {
                Text(
                    text = if (toOverseas) {
                        "Mark ${chemistry.playerName} as OVERSEAS ✈️ across active matches, leaderboard, and career cards."
                    } else {
                        "Mark ${chemistry.playerName} as NATIVE across active matches, leaderboard, and career cards."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onTransferStatus(chemistry.playerName, toOverseas)
                        confirmTransfer = false
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) {
                    Text("TRANSFER", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmTransfer = false }) {
                    Text("CANCEL", color = c.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun ChemistryKpi(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(c.inputBg)
            .border(1.dp, c.cardBorder, RoundedCornerShape(8.dp))
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = c.textMuted, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium.tabular().copy(fontSize = 16.sp), color = color)
    }
}

@Composable
private fun RivalryTile(
    title: String,
    stat: PairStat?,
    emptyText: String,
    accent: Color,
    overseasByKey: Map<String, Boolean>,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(c.cardRaised)
            .border(1.dp, accent.copy(alpha = if (stat != null) 0.55f else 0.25f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (stat != null) {
            Text(
                text = formatPlayerName(stat.otherPlayerName, overseasByKey),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = "${stat.wins}–${stat.losses} • ${formatWinPct(stat.winPct)}",
                style = MaterialTheme.typography.labelSmall.tabular(),
                color = c.textSecondary,
                maxLines = 1
            )
        } else {
            Spacer(Modifier.height(4.dp))
            Text(
                text = emptyText,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                color = c.textMuted,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun H2HRow(stat: PairStat, overseasByKey: Map<String, Boolean>) {
    val c = PoolTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = formatPlayerName(stat.otherPlayerName, overseasByKey),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = c.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "${stat.wins}W–${stat.losses}L",
                style = MaterialTheme.typography.bodySmall.tabular(),
                color = c.textSecondary
            )
            Text(
                text = formatWinPct(stat.winPct),
                style = MaterialTheme.typography.labelLarge.tabular(),
                color = if (stat.winPct >= 50.0) c.gold else c.danger,
                modifier = Modifier.width(42.dp),
                textAlign = TextAlign.End
            )
        }
    }
}

/**
 * 2-Player Head-to-Head Compare modal with animated tug-of-war win bar,
 * partner chemistry record, and recent form dots (W/L).
 */
@Composable
fun H2HCompareDialog(
    playerNames: List<String>,
    computeComparison: (String, String) -> H2HComparison,
    onDismiss: () -> Unit
) {
    val c = PoolTheme.colors
    var playerA by remember(playerNames) { mutableStateOf(playerNames.getOrNull(0).orEmpty()) }
    var playerB by remember(playerNames) { mutableStateOf(playerNames.getOrNull(1).orEmpty()) }
    val comp = remember(playerA, playerB) {
        if (playerA.isNotBlank() && playerB.isNotBlank() && playerA != playerB) {
            computeComparison(playerA, playerB)
        } else {
            null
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("H2H COMPARE", style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.5.sp), color = c.gold)
                    IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = c.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                // Player A Picker
                Text("PLAYER A", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    playerNames.forEach { name ->
                        val selected = name == playerA
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) c.gold else c.inputBg,
                            border = BorderStroke(1.dp, if (selected) c.gold else c.cardBorder),
                            onClick = {
                                if (name == playerB) playerB = playerA
                                playerA = name
                            }
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) c.onGold else c.textPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // Player B Picker
                Text("PLAYER B", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    playerNames.forEach { name ->
                        val selected = name == playerB
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selected) c.accent else c.inputBg,
                            border = BorderStroke(1.dp, if (selected) c.accent else c.cardBorder),
                            onClick = {
                                if (name == playerA) playerA = playerB
                                playerB = name
                            }
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) c.onAccent else c.textPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                SubtleDivider()

                if (comp != null) {
                    // Tug-of-war win bar
                    val total = comp.totalMeetings
                    val fracA by animateFloatAsState(
                        targetValue = if (total > 0) comp.winsA.toFloat() / total.toFloat() else 0.5f,
                        animationSpec = tween(350, easing = FastOutSlowInEasing),
                        label = "tugBar"
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(comp.playerAName, style = MaterialTheme.typography.labelSmall, color = c.gold)
                            Text("${comp.winsA}", style = MaterialTheme.typography.headlineSmall.tabular(), color = c.gold)
                        }
                        Text(
                            text = if (total == 0) "NO MATCHES YET" else "$total MEETING(S)",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = c.textMuted
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(comp.playerBName, style = MaterialTheme.typography.labelSmall, color = c.danger)
                            Text("${comp.winsB}", style = MaterialTheme.typography.headlineSmall.tabular(), color = c.danger)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(c.inputBg)
                    ) {
                        if (total > 0) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fracA.coerceIn(0f, 1f))
                                    .fillMaxHeight()
                                    .background(c.gold)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(c.danger)
                            )
                        }
                    }

                    // Partner Chemistry
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(c.inputBg)
                            .border(1.dp, c.cardBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("AS PARTNERS", style = MaterialTheme.typography.labelSmall, color = c.textMuted)
                        Text(
                            text = if (comp.partnerPlayed > 0) {
                                "${comp.partnerWins}W–${comp.partnerLosses}L • ${formatWinPct(comp.partnerWinPct)}"
                            } else {
                                "Never paired"
                            },
                            style = MaterialTheme.typography.bodySmall.tabular().copy(fontWeight = FontWeight.SemiBold),
                            color = c.textPrimary
                        )
                    }

                    // Recent Form Dots (from Player A's perspective)
                    if (comp.recentFormA.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "RECENT FORM (${comp.playerAName.uppercase()})",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textMuted
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                comp.recentFormA.forEach { aWon ->
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (aWon) c.gold else c.danger),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (aWon) "W" else "L",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                            color = c.onGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Pick two different players to compare their head-to-head history.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted
                    )
                }
            }
        }
    }
}

/**
 * Offline quick 8-ball pool house rules reference sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RulesReferenceSheet(onDismiss: () -> Unit) {
    val c = PoolTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val rules = listOf(
        "Scratch on the 8-Ball" to "Pocketing the cue ball (scratching) or knocking it off the table while shooting the 8-ball loses the frame immediately—unless the 8-ball stays on the table and house rules allow ball-in-hand. Confirm before break.",
        "Behind-the-Line Break (Kitchen)" to "The breaker must place the cue ball behind the head string (kitchen line). At least 4 object balls must hit a rail or 1 ball must be pocketed for a legal break; otherwise the opponent may re-rack or accept the table.",
        "Ball-in-Hand Fouls" to "Scratching, failing to hit your own group first, or no ball reaching a cushion after contact gives the incoming player ball-in-hand anywhere on the table (behind the line only after an illegal break if played by house rules).",
        "Calling Pockets" to "Call the ball and pocket clearly on non-obvious shots (banks, combos, caroms). Slopping the 8-ball into an uncalled pocket is a loss of frame. Kisses and rails on straightforward called shots stay legal.",
        "8BPL Playoffs & Tiebreakers" to "Win = 1 point, Loss = 0 points per player on the winning pair. Resting (idle) players receive neither a win nor a loss. Tied cutoff or Top-4 seeding spots trigger a playable Tiebreaker frame (+1 W / +1 L, locks winner above loser). IPL Top 4: Q1 (#1 vs #2 → Final), Eliminator (#3 vs #4 → loser out), Q2 (Q1 loser vs Elim winner → Final), Grand Final."
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.card,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(c.cardBorderStrong)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("QUICK HOUSE RULES", style = MaterialTheme.typography.labelSmall, color = c.gold)
                    Text("8-Ball Pool Reference", style = MaterialTheme.typography.headlineSmall, color = c.textPrimary)
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = c.textSecondary, modifier = Modifier.size(18.dp))
                }
            }

            rules.forEach { (heading, body) ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = c.inputBg,
                    border = BorderStroke(1.dp, c.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                            color = c.gold
                        )
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary
                        )
                    }
                }
            }
        }
    }
}

/**
 * Offline tamper-lock dialog triggered via long-press on the RANKS / HISTORY header.
 * Freezes All-Time Leaderboard manual edits, History deletions, and final-order overrides.
 * Supports simple one-tap toggle or an optional 4-digit PIN.
 */
@Composable
fun TamperLockDialog(
    settings: TamperLockSettings,
    onSetLock: (locked: Boolean, pin: String) -> Unit,
    onDismiss: () -> Unit
) {
    val c = PoolTheme.colors
    var pinInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (settings.isLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                            contentDescription = null,
                            tint = if (settings.isLocked) c.gold else c.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (settings.isLocked) "UNLOCK EDITS" else "LOCK EDITS",
                            style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.5.sp),
                            color = if (settings.isLocked) c.gold else c.textPrimary
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = c.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                Text(
                    text = if (settings.isLocked) {
                        if (settings.pin.isNotEmpty()) {
                            "Enter the 4-digit PIN to re-enable Leaderboard edits, History deletes, and order overrides."
                        } else {
                            "Unlock to re-enable Leaderboard edits, History deletes, and order overrides."
                        }
                    } else {
                        "Freeze All-Time Leaderboard manual edits, History deletions, and final-order overrides on this phone."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )

                val showPinField = (!settings.isLocked) || settings.pin.isNotEmpty()
                if (showPinField) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            pinInput = it.filter(Char::isDigit).take(4)
                            errorText = null
                        },
                        label = {
                            Text(if (settings.isLocked) "4-digit PIN" else "Optional 4-digit PIN")
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        colors = poolTextFieldColors(),
                        shape = RoundedCornerShape(8.dp),
                        textStyle = MaterialTheme.typography.titleMedium.tabular().copy(
                            letterSpacing = 4.sp,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                errorText?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = c.danger)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("CANCEL", color = c.textSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (settings.isLocked) {
                                if (settings.pin.isNotEmpty() && pinInput != settings.pin) {
                                    errorText = "Incorrect PIN"
                                } else {
                                    onSetLock(false, "")
                                    onDismiss()
                                }
                            } else {
                                if (pinInput.isNotEmpty() && pinInput.length != 4) {
                                    errorText = "Use 4 digits or leave blank"
                                } else {
                                    onSetLock(true, pinInput)
                                    onDismiss()
                                }
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (settings.isLocked) c.accent else c.gold,
                            contentColor = if (settings.isLocked) c.onAccent else c.onGold
                        )
                    ) {
                        Text(
                            text = if (settings.isLocked) "UNLOCK" else "LOCK",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
