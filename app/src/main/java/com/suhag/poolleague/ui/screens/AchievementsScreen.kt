package com.suhag.poolleague.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.sp
import com.suhag.poolleague.ui.theme.BarlowCondensedFontFamily
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.suhag.poolleague.data.AchievementCategory
import com.suhag.poolleague.data.AchievementDef
import com.suhag.poolleague.data.AchievementTier
import com.suhag.poolleague.data.AchievementType
import com.suhag.poolleague.data.AchievementUnlock
import com.suhag.poolleague.data.AchievementsEngine
import com.suhag.poolleague.ui.components.BadgeEmblem
import com.suhag.poolleague.ui.components.FeltCard
import com.suhag.poolleague.ui.components.StatusBadge
import com.suhag.poolleague.ui.components.SubtleDivider
import com.suhag.poolleague.ui.components.tierBadgeColor
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AchievementsScreen(
    unlocksByAchievement: Map<String, List<AchievementUnlock>>,
    allPlayerNames: List<String>,
    isReadOnly: Boolean = false,
    onSaveManualPlayers: (achievementId: String, selectedNames: List<String>) -> Unit
) {
    val c = PoolTheme.colors
    val haptic = LocalHapticFeedback.current

    var selectedCategory by remember { mutableStateOf(AchievementCategory.ALL) }
    var selectedTypeFilter by remember { mutableStateOf<AchievementType?>(null) } // null = ALL
    var selectedTierFilter by remember { mutableStateOf<AchievementTier?>(null) } // null = ALL
    var sortHardestFirst by remember { mutableStateOf(true) }
    var awardTarget by remember { mutableStateOf<AchievementDef?>(null) }

    val filtered = remember(selectedCategory, selectedTypeFilter, selectedTierFilter, sortHardestFirst) {
        val list = AchievementsEngine.ALL_ACHIEVEMENTS.filter { def ->
            val catOk = selectedCategory == AchievementCategory.ALL || def.category == selectedCategory
            val typeOk = selectedTypeFilter == null || def.type == selectedTypeFilter
            val tierOk = selectedTierFilter == null || def.tier == selectedTierFilter
            catOk && typeOk && tierOk
        }
        if (sortHardestFirst) {
            list.sortedWith(
                compareByDescending<AchievementDef> { it.tier.sortRank }
                    .thenBy { if (it.type == AchievementType.AUTO) 0 else 1 }
                    .thenBy { it.category.name }
                    .thenBy { it.title }
            )
        } else {
            list
        }
    }

    val totalCount = AchievementsEngine.ALL_ACHIEVEMENTS.size
    val unlockedCount = remember(unlocksByAchievement) {
        AchievementsEngine.ALL_ACHIEVEMENTS.count { !unlocksByAchievement[it.id].isNullOrEmpty() }
    }
    val filteredUnlocked = remember(filtered, unlocksByAchievement) {
        filtered.count { !unlocksByAchievement[it.id].isNullOrEmpty() }
    }
    val totalBadgesAwarded = remember(unlocksByAchievement) {
        unlocksByAchievement.values.sumOf { it.size }
    }

    // Per-player unlock counts
    val playerBadgeCounts = remember(unlocksByAchievement) {
        val counts = mutableMapOf<String, Pair<String, Int>>()
        unlocksByAchievement.values.flatten().forEach { u ->
            val cur = counts[u.playerKey]
            counts[u.playerKey] = (cur?.first ?: u.playerName) to ((cur?.second ?: 0) + 1)
        }
        counts.values.sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first.lowercase() })
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Progress KPI card — BADGE VAULT
        item(key = "header") {
            val pct = if (totalCount > 0) (unlockedCount * 100) / totalCount else 0
            FeltCard(borderColor = c.goldBorder.copy(alpha = 0.65f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "BADGE VAULT",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = BarlowCondensedFontFamily,
                                letterSpacing = 1.2.sp
                            ),
                            color = c.gold
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$unlockedCount / $totalCount UNLOCKED",
                                style = MaterialTheme.typography.headlineSmall.tabular().copy(fontSize = 18.sp),
                                color = c.textPrimary
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelLarge.tabular(),
                                color = c.gold,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "$totalBadgesAwarded total player badge(s) across ${playerBadgeCounts.size} player(s)",
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = c.textSecondary
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(c.gold.copy(alpha = 0.28f), c.goldSoft)
                                )
                            )
                            .border(1.5.dp, c.gold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.WorkspacePremium,
                            contentDescription = null,
                            tint = c.gold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(c.inputBg)
                ) {
                    val frac = if (totalCount > 0) unlockedCount.toFloat() / totalCount.toFloat() else 0f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(frac.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                Brush.horizontalGradient(listOf(c.goldDeep, c.gold, c.goldHighlight))
                            )
                    )
                }

                if (playerBadgeCounts.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(items = playerBadgeCounts, key = { it.first }) { (name, count) ->
                            StatusBadge(
                                text = "${name.uppercase()}: $count",
                                textColor = c.textPrimary,
                                bgColor = c.cardRaised,
                                borderColor = c.cardBorderStrong
                            )
                        }
                    }
                }
            }
        }

        // Category filter chips (horizontally scrollable LazyRow for 14 categories)
        item(key = "categories") {
            val countsByCat = remember(unlocksByAchievement) {
                AchievementCategory.entries.associateWith { cat ->
                    if (cat == AchievementCategory.ALL) {
                        unlockedCount to totalCount
                    } else {
                        val list = AchievementsEngine.ALL_ACHIEVEMENTS.filter { it.category == cat }
                        list.count { !unlocksByAchievement[it.id].isNullOrEmpty() } to list.size
                    }
                }
            }
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = AchievementCategory.entries, key = { it.name }) { cat ->
                    val selected = cat == selectedCategory
                    val (catUnlocked, catTotal) = countsByCat[cat] ?: (0 to 0)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (selected) c.accent else c.card,
                        border = BorderStroke(1.dp, if (selected) c.accent else c.cardBorder),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedCategory = cat
                        }
                    ) {
                        Text(
                            text = "${cat.label} $catUnlocked/$catTotal",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = if (selected) c.onAccent else c.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Type filter toggle (ALL | AUTO | MANUAL)
        item(key = "type_toggle") {
            val autoCount = remember(selectedCategory) {
                AchievementsEngine.ALL_ACHIEVEMENTS.count {
                    (selectedCategory == AchievementCategory.ALL || it.category == selectedCategory) &&
                        it.type == AchievementType.AUTO
                }
            }
            val manualCount = remember(selectedCategory) {
                AchievementsEngine.ALL_ACHIEVEMENTS.count {
                    (selectedCategory == AchievementCategory.ALL || it.category == selectedCategory) &&
                        it.type == AchievementType.MANUAL
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.card)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    null to "ALL (${autoCount + manualCount})",
                    AchievementType.AUTO to "AUTO ($autoCount)",
                    AchievementType.MANUAL to "MANUAL ($manualCount)"
                ).forEach { (typeVal, label) ->
                    val active = selectedTypeFilter == typeVal
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) c.gold else androidx.compose.ui.graphics.Color.Transparent,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTypeFilter = typeVal
                        }
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold
                                ),
                                color = if (active) c.onGold else c.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Tier filter chips & Hardest-first sort toggle
        item(key = "tier_filter") {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item(key = "sort_hardest") {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (sortHardestFirst) c.goldSoft else c.card,
                        border = BorderStroke(1.dp, if (sortHardestFirst) c.gold else c.cardBorder),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            sortHardestFirst = !sortHardestFirst
                        }
                    ) {
                        Text(
                            text = if (sortHardestFirst) "HARDEST ↓" else "DEFAULT",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sortHardestFirst) c.gold else c.textSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
                item(key = "tier_all") {
                    val active = selectedTierFilter == null
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) c.cardRaised else c.card,
                        border = BorderStroke(1.dp, if (active) c.cardBorderStrong else c.cardBorder),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTierFilter = null
                        }
                    ) {
                        Text(
                            text = "ALL TIERS",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) c.textPrimary else c.textMuted,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
                items(
                    items = listOf(
                        AchievementTier.MYTHIC,
                        AchievementTier.EPIC,
                        AchievementTier.RARE,
                        AchievementTier.COMMON
                    ),
                    key = { it.name }
                ) { tier ->
                    val active = selectedTierFilter == tier
                    val tColor = tierBadgeColor(tier)
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (active) tColor.copy(alpha = 0.22f) else c.card,
                        border = BorderStroke(1.dp, if (active) tColor else c.cardBorder),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedTierFilter = if (active) null else tier
                        }
                    ) {
                        Text(
                            text = tier.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) tColor else c.textSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Filtered progress caption
        item(key = "filter_meta") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${selectedCategory.label} • $filteredUnlocked/${filtered.size}",
                    style = MaterialTheme.typography.labelSmall.tabular(),
                    color = c.textSecondary
                )
                Text(
                    text = "TAP MANUAL TO AWARD",
                    style = MaterialTheme.typography.labelSmall,
                    color = c.textMuted
                )
            }
        }

        items(items = filtered, key = { it.id }) { def ->
            val unlocks = unlocksByAchievement[def.id].orEmpty()
            val isUnlocked = unlocks.isNotEmpty()
            val isManual = def.type == AchievementType.MANUAL
            val tColor = tierBadgeColor(def.tier)
            val emblemSize = when (def.tier) {
                AchievementTier.MYTHIC -> 50
                AchievementTier.EPIC -> 46
                AchievementTier.RARE -> 42
                AchievementTier.COMMON -> 38
            }

            FeltCard(
                containerColor = if (isUnlocked) c.cardRaised else c.card,
                borderColor = when {
                    isUnlocked && def.tier == AchievementTier.MYTHIC -> tColor.copy(alpha = 0.78f)
                    isUnlocked && def.tier == AchievementTier.EPIC -> tColor.copy(alpha = 0.65f)
                    isUnlocked && isManual -> c.accentBorder
                    isUnlocked -> c.goldBorder.copy(alpha = 0.75f)
                    else -> c.cardBorder
                },
                borderWidth = if (isUnlocked && def.tier == AchievementTier.MYTHIC) 1.5.dp else 1.dp,
                onClick = if (isManual && !isReadOnly) {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        awardTarget = def
                    }
                } else {
                    null
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        BadgeEmblem(
                            badge = def,
                            unlocked = isUnlocked,
                            sizeDp = emblemSize
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = def.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontSize = 18.sp,
                                    letterSpacing = 0.8.sp
                                ),
                                color = if (isUnlocked) c.textPrimary else c.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = def.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.textSecondary
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(
                                text = def.tier.label,
                                textColor = if (isUnlocked) tColor else c.textMuted,
                                bgColor = if (isUnlocked) tColor.copy(alpha = 0.16f) else c.inputBg,
                                borderColor = if (isUnlocked) tColor.copy(alpha = 0.45f) else null
                            )
                            StatusBadge(
                                text = def.type.label,
                                textColor = if (isManual) c.accent else if (isUnlocked) c.gold else c.textMuted,
                                bgColor = if (isManual) c.accentSoft else if (isUnlocked) c.goldSoft else c.inputBg
                            )
                        }
                        Text(
                            text = def.category.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = c.textMuted
                        )
                    }
                }

                if (unlocks.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        unlocks.forEach { u ->
                            val suffix = if (u.count > 1) " ×${u.count}" else ""
                            StatusBadge(
                                text = "${u.playerName.uppercase()}$suffix",
                                textColor = c.gold,
                                bgColor = c.goldSoft
                            )
                        }
                    }
                }
            }
        }
    }

    awardTarget?.let { def ->
        val currentlyAwarded = unlocksByAchievement[def.id].orEmpty().map { it.playerKey }.toSet()
        ManualAchievementAwardDialog(
            achievement = def,
            allPlayerNames = allPlayerNames,
            initialSelectedKeys = currentlyAwarded,
            onDismiss = { awardTarget = null },
            onSave = { selected ->
                onSaveManualPlayers(def.id, selected)
                awardTarget = null
            }
        )
    }
}

@Composable
private fun ManualAchievementAwardDialog(
    achievement: AchievementDef,
    allPlayerNames: List<String>,
    initialSelectedKeys: Set<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    val c = PoolTheme.colors
    var selectedKeys by remember(achievement.id, initialSelectedKeys) {
        mutableStateOf(initialSelectedKeys)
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
                            text = "AWARD MANUAL BADGE",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.gold
                        )
                        Text(
                            text = achievement.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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

                Text(
                    text = "Select 1 player or BOTH / multiple players for this badge.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )

                if (allPlayerNames.isEmpty()) {
                    Text(
                        text = "Add players or start a tournament first to award manual badges.",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textMuted
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val allKeys = allPlayerNames.map { it.trim().lowercase() }.toSet()
                        val allChecked = allKeys.isNotEmpty() && allKeys.all { it in selectedKeys }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (allChecked) c.goldSoft else c.inputBg,
                            border = BorderStroke(1.dp, if (allChecked) c.gold else c.cardBorder),
                            onClick = {
                                selectedKeys = if (allChecked) emptySet() else allKeys
                            }
                        ) {
                            Text(
                                text = if (allChecked) "CLEAR ALL" else "SELECT ALL",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (allChecked) c.gold else c.textSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        if (allPlayerNames.size == 2) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = c.cardRaised,
                                border = BorderStroke(1.dp, c.cardBorderStrong),
                                onClick = { selectedKeys = allKeys }
                            ) {
                                Text(
                                    text = "BOTH",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = c.textPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    SubtleDivider()

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        allPlayerNames.forEach { name ->
                            val key = name.trim().lowercase()
                            val checked = key in selectedKeys
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (checked) c.goldSoft else c.inputBg)
                                    .border(
                                        1.dp,
                                        if (checked) c.gold else c.cardBorder,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        selectedKeys = if (checked) selectedKeys - key else selectedKeys + key
                                    }
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (checked) c.textPrimary else c.textSecondary
                                )
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(if (checked) c.gold else c.cardRaised)
                                        .border(1.dp, if (checked) c.gold else c.cardBorderStrong, RoundedCornerShape(4.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (checked) {
                                        Icon(
                                            Icons.Outlined.Check,
                                            contentDescription = null,
                                            tint = c.onGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("CANCEL", color = c.textSecondary)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val chosen = allPlayerNames.filter { it.trim().lowercase() in selectedKeys }
                            onSave(chosen)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = c.accent,
                            contentColor = c.onAccent
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "SAVE (${selectedKeys.size})",
                            style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }
    }
}
