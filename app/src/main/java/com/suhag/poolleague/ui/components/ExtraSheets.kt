package com.suhag.poolleague.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WorkspacePremium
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.layout.PaddingValues
import com.suhag.poolleague.data.AchievementDef
import com.suhag.poolleague.data.AchievementType
import com.suhag.poolleague.data.AchievementUnlock
import com.suhag.poolleague.data.AchievementsEngine
import com.suhag.poolleague.data.H2HComparison
import com.suhag.poolleague.data.PairStat
import com.suhag.poolleague.data.PlayerAchievementSummary
import com.suhag.poolleague.data.PlayerChemistry
import com.suhag.poolleague.data.TamperLockSettings
import com.suhag.poolleague.data.ThemeMode
import com.suhag.poolleague.ui.theme.BarlowCondensedFontFamily
import com.suhag.poolleague.ui.theme.PoolLeagueTheme
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular
import com.suhag.poolleague.ui.util.CareerBgPreset
import com.suhag.poolleague.ui.util.CareerCardHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlayerChemistrySheet(
    chemistry: PlayerChemistry,
    playerRosterId: String = chemistry.playerName,
    careerBgTheme: String = "DEFAULT",
    careerBgImagePath: String? = null,
    isOverseas: Boolean = false,
    overseasByKey: Map<String, Boolean> = emptyMap(),
    isCareerView: Boolean = false,
    isReadOnly: Boolean = false,
    isLocked: Boolean = false,
    achievementSummary: PlayerAchievementSummary? = null,
    unlockedBadges: List<Pair<AchievementDef, AchievementUnlock>> = emptyList(),
    temporaryTags: List<com.suhag.poolleague.data.TemporaryProfileTag> = emptyList(),
    onUpdateBackground: ((playerName: String, theme: String, imagePath: String?) -> Unit)? = null,
    onShareCareerCard: (() -> Unit)? = null,
    onTransferStatus: ((playerName: String, toOverseas: Boolean) -> Unit)? = null,
    onLockedEditAttempt: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val c = PoolTheme.colors
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val unbeaten = chemistry.opponentBreakdown.none { it.losses > 0 } && chemistry.totalWins > 0
    var confirmTransfer by remember { mutableStateOf(false) }
    var showBgPicker by remember { mutableStateOf(false) }
    var lockedNotice by remember { mutableStateOf<String?>(null) }

    val preset = remember(careerBgTheme) { CareerBgPreset.fromId(careerBgTheme) }
    var customBitmap by remember(careerBgImagePath) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(careerBgImagePath) {
        customBitmap = withContext(Dispatchers.IO) {
            CareerCardHelper.loadLocalBitmap(careerBgImagePath)
        }
    }

    val hasCustomBg = customBitmap != null || preset != CareerBgPreset.DEFAULT
    val sheetBgColor = if (hasCustomBg) Color(0xFF0A0A0A) else c.card
    val headerTitleColor = if (hasCustomBg) Color(0xFFF5F5F5) else c.textPrimary
    val headerMutedColor = if (hasCustomBg) Color(0xFFB5B5B5) else c.textSecondary
    val headerGoldColor = if (hasCustomBg) Color(0xFFE5B94C) else c.gold
    val canEditBg = !isLocked && !isReadOnly && onUpdateBackground != null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBgColor,
        modifier = Modifier.statusBarsPadding(),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (hasCustomBg) Color(0x55FFFFFF) else c.cardBorderStrong)
            )
        }
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Custom theme gradient + subtle grid OR local compressed photo + dark readability scrim
            if (customBitmap != null || preset != CareerBgPreset.DEFAULT) {
                if (customBitmap != null) {
                    Image(
                        bitmap = customBitmap!!.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                } else {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                listOf(preset.topComposeColor, preset.bottomComposeColor)
                            )
                        )
                        val step = 36.dp.toPx()
                        val gridColor = preset.accentComposeColor.copy(alpha = 0.10f)
                        var x = 0f
                        while (x <= size.width) {
                            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                            x += step
                        }
                        var y = 0f
                        while (y <= size.height) {
                            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                            y += step
                        }
                    }
                }
                // Lighter dark gradient scrim (#0A0A0A at 38% -> 50% -> 62% alpha) so custom photo breathes cleanly
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x610A0A0A), // 38%
                                    Color(0x800A0A0A), // 50%
                                    Color(0x9E0A0A0A)  // 62%
                                )
                            )
                        )
                )
            }

            val glassFill = Color(0xFF121212).copy(alpha = 0.46f)
            val glassBorder = Color.White.copy(alpha = 0.12f)

            val sheetContent: @Composable () -> Unit = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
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
                                color = headerTitleColor,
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
                                color = headerGoldColor
                            )
                            StatusBadge(
                                text = if (isOverseas) "OVERSEAS" else "NATIVE",
                                textColor = if (isOverseas) headerGoldColor else headerTitleColor,
                                bgColor = if (isOverseas) Color(0x33E5B94C) else if (hasCustomBg) Color(0x28FFFFFF) else c.cardRaised
                            )
                        }
                        if (temporaryTags.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                temporaryTags.forEach { t ->
                                    val daysLeft = t.remainingDays()
                                    val badgeText = if (t.isRoast && daysLeft != null) {
                                        "${t.label} • ${daysLeft}D"
                                    } else {
                                        t.label
                                    }
                                    StatusBadge(
                                        text = badgeText.uppercase(),
                                        textColor = if (t.isRoast) Color(0xFFE5484D) else headerGoldColor,
                                        bgColor = if (t.isRoast) Color(0x28E5484D) else Color(0x28E5B94C)
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.padding(end = 4.dp)
                        ) {
                            Text(
                                text = formatWinPct(chemistry.winPct),
                                style = MaterialTheme.typography.titleLarge.tabular(),
                                color = headerGoldColor
                            )
                            Text("WIN%", style = MaterialTheme.typography.labelSmall, color = headerMutedColor)
                        }
                        if (onUpdateBackground != null) {
                            IconButton(
                                onClick = {
                                    if (canEditBg) {
                                        lockedNotice = null
                                        showBgPicker = true
                                    } else {
                                        lockedNotice = if (isReadOnly) {
                                            "Read-only viewer mode — host controls edits"
                                        } else {
                                            "Stats are locked — long-press LEADERBOARD to unlock"
                                        }
                                        onLockedEditAttempt?.invoke()
                                    }
                                },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Palette,
                                    contentDescription = "Card Background",
                                    tint = if (canEditBg) headerGoldColor else headerMutedColor.copy(alpha = 0.45f),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        if (onShareCareerCard != null) {
                            IconButton(
                                onClick = onShareCareerCard,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Share,
                                    contentDescription = "Share Career Card",
                                    tint = headerGoldColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = headerMutedColor, modifier = Modifier.size(18.dp))
                        }
                    }
                }

            lockedNotice?.let { notice ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (hasCustomBg) glassFill else c.goldSoft,
                    border = BorderStroke(1.dp, c.goldBorder.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = headerGoldColor, modifier = Modifier.size(15.dp))
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.bodySmall,
                            color = headerTitleColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Transfer between NATIVE <-> OVERSEAS
            if (!isReadOnly && onTransferStatus != null) {
                OutlinedButton(
                    onClick = {
                        if (isLocked) {
                            lockedNotice = "Stats are locked — long-press LEADERBOARD to unlock"
                            onLockedEditAttempt?.invoke()
                        } else {
                            lockedNotice = null
                            confirmTransfer = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (hasCustomBg) glassFill else Color.Transparent
                    ),
                    border = BorderStroke(1.dp, if (hasCustomBg) glassBorder else c.cardBorderStrong),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Icon(
                        if (isLocked) Icons.Outlined.Lock else Icons.Outlined.SwapHoriz,
                        contentDescription = null,
                        tint = if (isLocked) headerMutedColor else c.gold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isOverseas) "TRANSFER TO NATIVE" else "TRANSFER TO OVERSEAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLocked) headerMutedColor else c.textPrimary
                    )
                }
            }

            // Trophy Case
            SectionHeader("Trophy Case")
            CompactTrophyStrip(
                awards = chemistry.awards,
                showZeros = true,
                iconSizeDp = 17,
                backgroundColor = if (hasCustomBg) glassFill else null,
                borderColor = if (hasCustomBg) glassBorder else null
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
                        bgColor = if (hasCustomBg) glassFill else c.goldSoft,
                        borderColor = c.goldBorder.copy(alpha = if (hasCustomBg) 0.65f else 0.45f)
                    )
                    StatusBadge(
                        text = "MANUAL: ${summary.manualCount}",
                        textColor = c.textPrimary,
                        bgColor = if (hasCustomBg) glassFill else c.cardRaised,
                        borderColor = if (hasCustomBg) glassBorder else c.cardBorderStrong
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
                        isGlass = hasCustomBg,
                        modifier = Modifier.weight(1f)
                    )
                    ChemistryKpi(
                        label = "NIGHTS PLAYED",
                        value = "${chemistry.nightsPlayed}",
                        color = c.textPrimary,
                        isGlass = hasCustomBg,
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
                        isGlass = hasCustomBg,
                        modifier = Modifier.weight(1f)
                    )
                    ChemistryKpi(
                        label = "BREAKS",
                        value = "${chemistry.breaksCount}",
                        color = c.textPrimary,
                        isGlass = hasCustomBg,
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
                    isGlass = hasCustomBg,
                    modifier = Modifier.weight(1f)
                )
                RivalryTile(
                    title = "FAV VICTIM",
                    stat = chemistry.favoriteVictim,
                    emptyText = "—",
                    accent = c.textPrimary,
                    overseasByKey = overseasByKey,
                    isGlass = hasCustomBg,
                    modifier = Modifier.weight(1f)
                )
                RivalryTile(
                    title = "NEMESIS",
                    stat = chemistry.nemesis,
                    emptyText = if (unbeaten) "None — Unbeaten" else "No Nemesis",
                    accent = if (chemistry.nemesis != null) c.danger else c.textSecondary,
                    overseasByKey = overseasByKey,
                    isGlass = hasCustomBg,
                    modifier = Modifier.weight(1f)
                )
            }

            if (chemistry.partnerBreakdown.isNotEmpty()) {
                SectionHeader("With Partners")
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (hasCustomBg) glassFill else c.inputBg,
                    border = BorderStroke(1.dp, if (hasCustomBg) glassBorder else c.cardBorder)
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
                    color = if (hasCustomBg) glassFill else c.inputBg,
                    border = BorderStroke(1.dp, if (hasCustomBg) glassBorder else c.cardBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        chemistry.opponentBreakdown.forEachIndexed { idx, ps ->
                            H2HRow(ps, overseasByKey)
                            if (idx < chemistry.opponentBreakdown.lastIndex) SubtleDivider(Modifier.padding(vertical = 8.dp))
                        }
                    }
                }
            }

            // Prestige Unlocked Badges Showcase inside Player Career Card (respects glass styling)
            if (unlockedBadges.isNotEmpty()) {
                var showAllBadges by remember(chemistry.playerName) { mutableStateOf(false) }
                val totalCatalog = AchievementsEngine.ALL_ACHIEVEMENTS.size
                val showcaseBadges = unlockedBadges.take(3)
                val gridBadgesAll = unlockedBadges.drop(3)
                val visibleGrid = if (showAllBadges || gridBadgesAll.size <= 9) gridBadgesAll else gridBadgesAll.take(9)

                SectionHeader("Unlocked Badges (${unlockedBadges.size} / $totalCatalog)")

                // Top "Hardest Badges" Showcase Row (up to 3 bulky crest cards)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    showcaseBadges.forEach { (def, unlock) ->
                        val tColor = tierBadgeColor(def.tier)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (hasCustomBg) glassFill else c.cardRaised)
                                .border(
                                    width = if (def.tier.sortRank >= 2) 1.4.dp else 1.dp,
                                    color = tColor.copy(alpha = if (hasCustomBg) 0.78f else 0.6f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            BadgeEmblem(
                                badge = def,
                                unlocked = true,
                                sizeDp = 48
                            )
                            Text(
                                text = if (unlock.count > 1) "${def.title} ×${unlock.count}" else def.title,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontSize = 13.sp,
                                    letterSpacing = 0.5.sp
                                ),
                                color = c.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = def.tier.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = tColor,
                                maxLines = 1
                            )
                        }
                    }
                    repeat((3 - showcaseBadges.size).coerceAtLeast(0)) {
                        Spacer(Modifier.weight(1f))
                    }
                }

                // 3-Column Visual Badge Grid below
                if (visibleGrid.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (hasCustomBg) glassFill else c.inputBg,
                        border = BorderStroke(1.dp, if (hasCustomBg) glassBorder else c.cardBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            visibleGrid.chunked(3).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowItems.forEach { (def, unlock) ->
                                        val tColor = tierBadgeColor(def.tier)
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (hasCustomBg) Color(0x30141414) else c.cardRaised)
                                                .border(
                                                    1.dp,
                                                    if (hasCustomBg) glassBorder else c.cardBorder,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 4.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            BadgeEmblem(
                                                badge = def,
                                                unlocked = true,
                                                sizeDp = 38
                                            )
                                            Text(
                                                text = if (unlock.count > 1) "${def.title} ×${unlock.count}" else def.title,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = BarlowCondensedFontFamily,
                                                    fontSize = 12.sp,
                                                    letterSpacing = 0.4.sp
                                                ),
                                                color = c.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                            Text(
                                                text = def.category.label,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                                color = tColor.copy(alpha = 0.9f),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    repeat((3 - rowItems.size).coerceAtLeast(0)) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                            if (gridBadgesAll.size > 9) {
                                TextButton(
                                    onClick = { showAllBadges = !showAllBadges },
                                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .height(34.dp)
                                ) {
                                    Text(
                                        text = if (showAllBadges) "SHOW LESS" else "SHOW ALL (${unlockedBadges.size})",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = c.gold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (chemistry.totalWins + chemistry.totalLosses == 0) {
                Text(
                    text = "Play a round to generate partner and head-to-head stats.",
                    style = MaterialTheme.typography.bodySmall,
                    color = headerMutedColor
                )
            }
            }
            }
            if (hasCustomBg) {
                PoolLeagueTheme(themeMode = ThemeMode.DARK) {
                    sheetContent()
                }
            } else {
                sheetContent()
            }
        }
    }

    if (showBgPicker && onUpdateBackground != null) {
        CareerBgPickerDialog(
            playerName = chemistry.playerName,
            playerRosterId = playerRosterId,
            currentTheme = careerBgTheme,
            currentImagePath = careerBgImagePath,
            onSelectTheme = { themeId ->
                if (!careerBgImagePath.isNullOrBlank()) {
                    CareerCardHelper.deleteLocalPhotoIfOwned(context, careerBgImagePath)
                }
                onUpdateBackground(chemistry.playerName, themeId, null)
            },
            onPhotoSaved = { newPath ->
                onUpdateBackground(chemistry.playerName, careerBgTheme, newPath)
                showBgPicker = false
            },
            onReset = {
                CareerCardHelper.deleteLocalPhotoIfOwned(context, careerBgImagePath)
                onUpdateBackground(chemistry.playerName, CareerBgPreset.DEFAULT.id, null)
                showBgPicker = false
            },
            onDismiss = { showBgPicker = false }
        )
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
    isGlass: Boolean = false,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    val fill = if (isGlass) Color(0xFF121212).copy(alpha = 0.46f) else c.inputBg
    val border = if (isGlass) Color.White.copy(alpha = 0.12f) else c.cardBorder
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(fill)
            .border(1.dp, border, RoundedCornerShape(8.dp))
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
    isGlass: Boolean = false,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    val fill = if (isGlass) Color(0xFF121212).copy(alpha = 0.46f) else c.cardRaised
    val isHighlightedAccent = (accent == c.gold || accent == c.danger)
    val borderColor = when {
        isGlass && isHighlightedAccent -> accent.copy(alpha = if (stat != null) 0.72f else 0.35f)
        isGlass -> Color.White.copy(alpha = 0.12f)
        else -> accent.copy(alpha = if (stat != null) 0.55f else 0.25f)
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(fill)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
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
    onStartRevengeArc: ((challenger: String, defender: String) -> Unit)? = null,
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

                    if (onStartRevengeArc != null) {
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = {
                                onStartRevengeArc(comp.playerAName, comp.playerBName)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE5484D),
                                contentColor = Color(0xFFFFFFFF)
                            )
                        ) {
                            Text(
                                text = "REVENGE ARC",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            )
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
    val isAnyLocked = settings.isLocked || settings.playLocked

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
                            imageVector = if (isAnyLocked) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                            contentDescription = null,
                            tint = if (isAnyLocked) c.gold else c.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isAnyLocked) "UNLOCK EDITS" else "LOCK EDITS",
                            style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.5.sp),
                            color = if (isAnyLocked) c.gold else c.textPrimary
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = c.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                Text(
                    text = if (isAnyLocked) {
                        if (settings.pin.isNotEmpty()) {
                            "Enter the 4-digit PIN to re-enable Play, Leaderboard, and History edits."
                        } else {
                            "Unlock to re-enable Play, Leaderboard, and History edits."
                        }
                    } else {
                        "Freeze All-Time Leaderboard manual edits, History deletions, and final-order overrides on this phone."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )

                val showPinField = (!isAnyLocked) || settings.pin.isNotEmpty()
                if (showPinField) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            pinInput = it.filter(Char::isDigit).take(4)
                            errorText = null
                        },
                        label = {
                            Text(if (isAnyLocked) "4-digit PIN" else "Optional 4-digit PIN")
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
                            if (isAnyLocked) {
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
                            containerColor = if (isAnyLocked) c.accent else c.gold,
                            contentColor = if (isAnyLocked) c.onAccent else c.onGold
                        )
                    ) {
                        Text(
                            text = if (isAnyLocked) "UNLOCK" else "LOCK",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Swiss-brutalist Session Expense dialog shown after finishing/archiving a tournament
 * or when editing a past night's spend from History.
 */
@Composable
fun SessionExpenseDialog(
    tournamentTitle: String,
    initialExpense: Int? = null,
    initialNote: String = "",
    isEditing: Boolean = false,
    onSave: (totalExpense: Int?, note: String) -> Unit,
    onDismiss: () -> Unit
) {
    val c = PoolTheme.colors
    var amountInput by remember(tournamentTitle, initialExpense) {
        mutableStateOf(initialExpense?.takeIf { it > 0 }?.toString().orEmpty())
    }
    var noteInput by remember(tournamentTitle, initialNote) {
        mutableStateOf(initialNote)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SESSION EXPENSE",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.gold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "How much did we spend tonight?",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = c.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (tournamentTitle.isNotBlank()) {
                    Text(
                        text = tournamentTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it.filter(Char::isDigit).take(7) },
                    label = { Text("Total Spent (₹)") },
                    prefix = {
                        Text(
                            "₹ ",
                            style = MaterialTheme.typography.titleMedium.tabular(),
                            color = c.gold
                        )
                    },
                    placeholder = { Text("0") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = poolTextFieldColors(),
                    shape = RoundedCornerShape(8.dp),
                    textStyle = MaterialTheme.typography.titleMedium.tabular(),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it.take(80) },
                    label = { Text("Note (optional)") },
                    placeholder = { Text("Table fee, drinks/snacks") },
                    singleLine = true,
                    colors = poolTextFieldColors(),
                    shape = RoundedCornerShape(8.dp),
                    textStyle = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(
                            text = if (isEditing) "CANCEL" else "SKIP",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.textSecondary
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val parsed = amountInput.trim().toIntOrNull()?.takeIf { it > 0 }
                            onSave(parsed, noteInput.trim())
                        },
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.gold,
                            contentColor = c.onGold
                        )
                    ) {
                        Text(
                            text = "SAVE",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact Swiss-brutalist Career Card background picker dialog:
 * - 6 built-in theme presets (Obsidian, Gold, Crimson, Emerald, Steel, Violet)
 * - Zero-permission system Photo Picker (PickVisualMedia ImageOnly)
 * - Downscales to max 1080px JPEG (80%) inside app-private filesDir
 * - Reset button to clear local photo and revert to DEFAULT
 */
@Composable
fun CareerBgPickerDialog(
    playerName: String,
    playerRosterId: String,
    currentTheme: String,
    currentImagePath: String?,
    onSelectTheme: (String) -> Unit,
    onPhotoSaved: (String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = PoolTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSavingPhoto by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isSavingPhoto = true
            photoError = null
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    CareerCardHelper.importAndSavePhoto(context, uri, playerRosterId)
                }
                isSavingPhoto = false
                res.onSuccess { savedPath ->
                    onPhotoSaved(savedPath)
                }.onFailure { err ->
                    photoError = err.message ?: "Could not load selected photo"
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("CARD BACKGROUND", style = MaterialTheme.typography.labelSmall, color = c.gold)
                        Text(
                            text = playerName,
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = c.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                // 3x2 grid of built-in Swiss-brutalist presets
                val presets = CareerBgPreset.entries
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.chunked(3).forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPresets.forEach { preset ->
                                val selected = currentImagePath.isNullOrBlank() &&
                                    CareerBgPreset.fromId(currentTheme) == preset
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(preset.topComposeColor, preset.bottomComposeColor)
                                            )
                                        )
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) c.gold else c.cardBorderStrong,
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .clickable { onSelectTheme(preset.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            letterSpacing = 0.3.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                                        ),
                                        color = if (selected) Color(0xFFE5B94C) else Color(0xFFE5E5E5)
                                    )
                                }
                            }
                        }
                    }
                }

                // Pick Photo (zero-permission system Photo Picker)
                OutlinedButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isSavingPhoto,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, c.goldBorder)
                ) {
                    Icon(
                        Icons.Outlined.Image,
                        contentDescription = null,
                        tint = c.gold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isSavingPhoto) "SAVING PHOTO…" else "PICK PHOTO",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.gold
                    )
                }

                if (!currentImagePath.isNullOrBlank()) {
                    Text(
                        text = "Custom local photo active (stays on this device only).",
                        style = MaterialTheme.typography.labelSmall,
                        color = c.textMuted
                    )
                }

                photoError?.let { err ->
                    Text(err, style = MaterialTheme.typography.bodySmall, color = c.danger)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onReset,
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(
                            Icons.Outlined.RestartAlt,
                            contentDescription = null,
                            tint = c.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("RESET", style = MaterialTheme.typography.labelLarge, color = c.textSecondary)
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.height(40.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.accent,
                            contentColor = c.onAccent
                        )
                    ) {
                        Text("DONE", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
