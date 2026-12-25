package com.suhag.poolleague.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suhag.poolleague.data.PairStat
import com.suhag.poolleague.data.PlayerChemistry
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
                .clip(RoundedCornerShape(5.dp))
                .background(c.goldSoft)
                .border(1.dp, c.goldBorder.copy(alpha = 0.55f), RoundedCornerShape(5.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = "🔥$streak",
                style = MaterialTheme.typography.labelSmall.tabular().copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 0.sp
                ),
                color = c.gold,
                fontWeight = FontWeight.Black
            )
        }
        streak <= -3 -> Box(
            modifier = modifier
                .clip(RoundedCornerShape(5.dp))
                .background(c.cardRaised)
                .border(1.dp, c.cardBorderStrong, RoundedCornerShape(5.dp))
                .padding(horizontal = 5.dp, vertical = 1.dp)
        ) {
            Text(
                text = "❄️${-streak}",
                style = MaterialTheme.typography.labelSmall.tabular().copy(
                    fontSize = 9.5.sp,
                    letterSpacing = 0.sp
                ),
                color = c.textSecondary,
                fontWeight = FontWeight.Black
            )
        }
    }
}

/**
 * Bottom sheet displaying Pair Chemistry & Head-to-Head breakdown for a player in the current league.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerChemistrySheet(
    chemistry: PlayerChemistry,
    ballNumberById: Map<String, Int>,
    onDismiss: () -> Unit
) {
    val c = PoolTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = c.card,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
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
                .padding(start = 18.dp, end = 18.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PoolBallAvatar(ballNumber = ballNumberById[chemistry.playerId] ?: 8, sizeDp = 34)
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = chemistry.playerName,
                                style = MaterialTheme.typography.headlineSmall,
                                color = c.textPrimary
                            )
                            StreakBadge(chemistry.currentStreak)
                        }
                        Text(
                            text = "CURRENT LEAGUE CHEMISTRY",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.gold
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = c.textSecondary)
                }
            }

            // KPI Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ChemistryKpi("W–L", "${chemistry.totalWins}–${chemistry.totalLosses}", c.textPrimary, Modifier.weight(1f))
                ChemistryKpi("WIN%", formatWinPct(chemistry.winPct), c.gold, Modifier.weight(1f))
                ChemistryKpi("BREAKS", "${chemistry.breaksCount}", c.textPrimary, Modifier.weight(1f))
                ChemistryKpi("BEST RUN", "${chemistry.bestStreak}W", c.gold, Modifier.weight(1f))
            }

            // Best Duo & Nemesis Highlights
            if (chemistry.bestPartner != null || chemistry.nemesis != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    chemistry.bestPartner?.let { bp ->
                        HighlightCallout(
                            title = "BEST DUO",
                            stat = bp,
                            ballNumber = ballNumberById[bp.otherPlayerId] ?: 8,
                            accent = c.gold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    chemistry.nemesis?.let { nem ->
                        HighlightCallout(
                            title = "NEMESIS",
                            stat = nem,
                            ballNumber = ballNumberById[nem.otherPlayerId] ?: 8,
                            accent = c.danger,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (chemistry.partnerBreakdown.isNotEmpty()) {
                SectionHeader("With Partners")
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = c.inputBg,
                    border = BorderStroke(1.dp, c.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        chemistry.partnerBreakdown.forEachIndexed { idx, ps ->
                            H2HRow(ps, ballNumberById[ps.otherPlayerId] ?: 8)
                            if (idx < chemistry.partnerBreakdown.lastIndex) SubtleDivider(Modifier.padding(vertical = 6.dp))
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
                    Column(modifier = Modifier.padding(10.dp)) {
                        chemistry.opponentBreakdown.forEachIndexed { idx, ps ->
                            H2HRow(ps, ballNumberById[ps.otherPlayerId] ?: 8)
                            if (idx < chemistry.opponentBreakdown.lastIndex) SubtleDivider(Modifier.padding(vertical = 6.dp))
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
}

@Composable
private fun ChemistryKpi(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(c.inputBg)
            .border(1.dp, c.cardBorder, RoundedCornerShape(10.dp))
            .padding(vertical = 9.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = c.textMuted)
        Spacer(Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleMedium.tabular(), color = color)
    }
}

@Composable
private fun HighlightCallout(
    title: String,
    stat: PairStat,
    ballNumber: Int,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(c.cardRaised)
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = accent)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PoolBallAvatar(ballNumber = ballNumber, sizeDp = 20)
            Text(
                text = stat.otherPlayerName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "${stat.wins}W–${stat.losses}L • ${formatWinPct(stat.winPct)}",
            style = MaterialTheme.typography.labelSmall.tabular(),
            color = c.textSecondary
        )
    }
}

@Composable
private fun H2HRow(stat: PairStat, ballNumber: Int) {
    val c = PoolTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            PoolBallAvatar(ballNumber = ballNumber, sizeDp = 20)
            Text(
                text = stat.otherPlayerName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = c.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
                modifier = Modifier.width(40.dp)
            )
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
                    .padding(top = 10.dp, bottom = 6.dp)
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
                .padding(start = 18.dp, end = 18.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                IconButton(onClick = onDismiss, modifier = Modifier.size(30.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = c.textSecondary)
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
