package com.suhag.poolleague.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.suhag.poolleague.data.RosterPlayer
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular

/**
 * Full-screen hidden Players / Roster management page (opened by long-pressing the top PLAY header).
 * Strictly stores Name + NATIVE/OVERSEAS status only — zero permanent ball numbers.
 */
@Composable
fun PlayersRosterDialog(
    roster: List<RosterPlayer>,
    isReadOnly: Boolean = false,
    onAddPlayer: (name: String, isOverseas: Boolean) -> Unit,
    onUpdatePlayer: (id: String, name: String, isOverseas: Boolean) -> Unit,
    onTransferPlayer: (name: String, toOverseas: Boolean) -> Unit,
    onDeletePlayer: (id: String) -> Unit,
    onDismiss: () -> Unit
) {
    val c = PoolTheme.colors
    val haptic = LocalHapticFeedback.current

    var newName by remember { mutableStateOf("") }
    var newIsOverseas by remember { mutableStateOf(false) }
    var editCandidate by remember { mutableStateOf<RosterPlayer?>(null) }
    var transferCandidate by remember { mutableStateOf<RosterPlayer?>(null) }
    var deleteCandidate by remember { mutableStateOf<RosterPlayer?>(null) }

    val nativeCount = remember(roster) { roster.count { !it.isOverseas } }
    val overseasCount = remember(roster) { roster.count { it.isOverseas } }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = c.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(c.chromeSurface)
                        .padding(start = 16.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PLAYERS",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp,
                                fontSize = 16.sp
                            ),
                            color = c.textPrimary
                        )
                        Text(
                            text = "$nativeCount NATIVE • $overseasCount OVERSEAS",
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = c.gold
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Close",
                            tint = c.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = c.hairline)

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 32.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Add New Player card (Name + Native/Overseas only — no ball picker)
                    if (!isReadOnly) {
                        item(key = "add_card") {
                            FeltCard(borderColor = c.cardBorderStrong) {
                                Text(
                                    text = "ADD TO ROSTER",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = c.gold
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = newName,
                                    onValueChange = { newName = it },
                                    placeholder = { Text("Player name", color = c.textMuted) },
                                    singleLine = true,
                                    colors = poolTextFieldColors(),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusToggleChip(
                                        label = "NATIVE",
                                        selected = !newIsOverseas,
                                        onClick = { newIsOverseas = false },
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusToggleChip(
                                        label = "OVERSEAS ✈️",
                                        selected = newIsOverseas,
                                        onClick = { newIsOverseas = true },
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        onClick = {
                                            val clean = newName.trim()
                                            if (clean.isNotEmpty()) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onAddPlayer(clean, newIsOverseas)
                                                newName = ""
                                                newIsOverseas = false
                                            }
                                        },
                                        enabled = newName.trim().isNotEmpty(),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = c.accent,
                                            contentColor = c.onAccent
                                        ),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                                    ) {
                                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("ADD", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    item(key = "list_header") {
                        SectionHeader("MASTER ROSTER (${roster.size})")
                    }

                    if (roster.isEmpty()) {
                        item(key = "empty") {
                            FeltCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Outlined.Flight, contentDescription = null, tint = c.textMuted, modifier = Modifier.size(32.dp))
                                    Text("Roster is Empty", style = MaterialTheme.typography.titleMedium, color = c.textPrimary)
                                    Text(
                                        text = "Add your regular players above to quick-pick them when starting a tournament night.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = c.textSecondary
                                    )
                                }
                            }
                        }
                    } else {
                        items(items = roster, key = { it.id }) { player ->
                            FeltCard(
                                containerColor = c.card,
                                borderColor = if (player.isOverseas) c.goldBorder.copy(alpha = 0.55f) else c.cardBorder
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = formatPlayerName(player.name, player.isOverseas),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = c.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        StatusBadge(
                                            text = if (player.isOverseas) "OVERSEAS" else "NATIVE",
                                            textColor = if (player.isOverseas) c.gold else c.textSecondary,
                                            bgColor = if (player.isOverseas) c.goldSoft else c.cardRaised
                                        )
                                    }
                                    if (!isReadOnly) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { editCandidate = player },
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Edit,
                                                    contentDescription = "Edit player",
                                                    tint = c.textSecondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(
                                                onClick = { deleteCandidate = player },
                                                modifier = Modifier.size(40.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.Delete,
                                                    contentDescription = "Delete player",
                                                    tint = c.danger,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (!isReadOnly) {
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(
                                        onClick = { transferCandidate = player },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, c.cardBorderStrong),
                                        contentPadding = PaddingValues(vertical = 8.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.SwapHoriz,
                                            contentDescription = null,
                                            tint = c.gold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = if (player.isOverseas) "TRANSFER TO NATIVE" else "TRANSFER TO OVERSEAS",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = c.textPrimary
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

    editCandidate?.let { target ->
        var name by remember(target.id) { mutableStateOf(target.name) }
        var isOverseas by remember(target.id) { mutableStateOf(target.isOverseas) }
        AlertDialog(
            onDismissRequest = { editCandidate = null },
            containerColor = c.card,
            title = { Text("Edit Player", style = MaterialTheme.typography.titleMedium, color = c.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Player Name") },
                        singleLine = true,
                        colors = poolTextFieldColors(),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusToggleChip(
                            label = "NATIVE",
                            selected = !isOverseas,
                            onClick = { isOverseas = false },
                            modifier = Modifier.weight(1f)
                        )
                        StatusToggleChip(
                            label = "OVERSEAS ✈️",
                            selected = isOverseas,
                            onClick = { isOverseas = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val clean = name.trim()
                        if (clean.isNotEmpty()) {
                            onUpdatePlayer(target.id, clean, isOverseas)
                            editCandidate = null
                        }
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.accent, contentColor = c.onAccent)
                ) {
                    Text("SAVE", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editCandidate = null }) {
                    Text("CANCEL", color = c.textSecondary)
                }
            }
        )
    }

    transferCandidate?.let { target ->
        val toOverseas = !target.isOverseas
        AlertDialog(
            onDismissRequest = { transferCandidate = null },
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
                        "Mark ${target.name} as OVERSEAS ✈️ across active matches, leaderboard, and career cards. Past History records stay intact."
                    } else {
                        "Mark ${target.name} as NATIVE across active matches, leaderboard, and career cards. Past History records stay intact."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onTransferPlayer(target.name, toOverseas)
                        transferCandidate = null
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                ) {
                    Text("TRANSFER", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { transferCandidate = null }) {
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
            text = {
                Text(
                    text = "Removes ${target.name} from the master roster only. All existing History records and All-Time stats remain intact.",
                    style = MaterialTheme.typography.bodySmall,
                    color = c.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeletePlayer(target.id)
                    deleteCandidate = null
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
}

@Composable
private fun StatusToggleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = PoolTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) c.goldSoft else c.inputBg,
        border = BorderStroke(1.dp, if (selected) c.gold else c.cardBorder),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) c.gold else c.textSecondary,
                maxLines = 1
            )
        }
    }
}

/**
 * Compact tap-to-select dialog used in SetupView player slots.
 * Lists all saved players from the master roster (marking already-assigned players as IN GAME),
 * with an inline + ADD PLAYER action to add a brand-new player straight to the roster (no ball number).
 */
@Composable
fun SelectSavedPlayerDialog(
    slotNumber: Int,
    roster: List<RosterPlayer>,
    currentPlayerName: String,
    assignedOtherKeys: Set<String>,
    onSelectPlayer: (String) -> Unit,
    onAddAndSelectPlayer: (name: String, isOverseas: Boolean) -> Unit,
    onClearSlot: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val c = PoolTheme.colors
    var showAddForm by remember { mutableStateOf(roster.isEmpty()) }
    var newName by remember { mutableStateOf("") }
    var newIsOverseas by remember { mutableStateOf(false) }
    val curKey = currentPlayerName.trim().lowercase()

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
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SLOT $slotNumber • SAVED ROSTER",
                            style = MaterialTheme.typography.labelSmall,
                            color = c.gold
                        )
                        Text(
                            text = "Select Player",
                            style = MaterialTheme.typography.titleMedium,
                            color = c.textPrimary
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = c.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                // Inline + ADD PLAYER action to add straight to master roster (no ball number)
                if (!showAddForm) {
                    OutlinedButton(
                        onClick = { showAddForm = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, c.goldBorder.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, tint = c.gold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("ADD NEW PLAYER TO ROSTER", style = MaterialTheme.typography.labelSmall, color = c.gold)
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(c.inputBg, RoundedCornerShape(8.dp))
                            .border(1.dp, c.cardBorder, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("NEW PLAYER", style = MaterialTheme.typography.labelSmall, color = c.gold)
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it },
                            placeholder = { Text("Player name", color = c.textMuted) },
                            singleLine = true,
                            colors = poolTextFieldColors(),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusToggleChip(
                                label = "NATIVE",
                                selected = !newIsOverseas,
                                onClick = { newIsOverseas = false },
                                modifier = Modifier.weight(1f)
                            )
                            StatusToggleChip(
                                label = "OVERSEAS ✈️",
                                selected = newIsOverseas,
                                onClick = { newIsOverseas = true },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            if (roster.isNotEmpty()) {
                                TextButton(onClick = { showAddForm = false }) {
                                    Text("CANCEL", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                                }
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val clean = newName.trim()
                                    if (clean.isNotEmpty()) {
                                        onAddAndSelectPlayer(clean, newIsOverseas)
                                        onDismiss()
                                    }
                                },
                                enabled = newName.trim().isNotEmpty(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = c.gold, contentColor = c.onGold)
                            ) {
                                Text("ADD & SELECT", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (roster.isNotEmpty()) {
                    SubtleDivider()
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items = roster, key = { it.id }) { rp ->
                            val rKey = rp.name.trim().lowercase()
                            val isCurrent = rKey == curKey && curKey.isNotEmpty()
                            val isInOtherSlot = rKey in assignedOtherKeys
                            val enabled = !isInOtherSlot

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = when {
                                    isCurrent -> c.goldSoft
                                    isInOtherSlot -> c.inputBg.copy(alpha = 0.45f)
                                    else -> c.inputBg
                                },
                                border = BorderStroke(
                                    width = if (isCurrent) 1.5.dp else 1.dp,
                                    color = when {
                                        isCurrent -> c.gold
                                        isInOtherSlot -> c.hairline
                                        else -> c.cardBorder
                                    }
                                ),
                                enabled = enabled,
                                onClick = {
                                    onSelectPlayer(rp.name)
                                    onDismiss()
                                },
                                modifier = Modifier.fillMaxWidth()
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
                                            text = formatPlayerName(rp.name, rp.isOverseas),
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isInOtherSlot) c.textMuted else c.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (rp.isOverseas) {
                                            StatusBadge(
                                                text = "OVERSEAS",
                                                textColor = if (isInOtherSlot) c.textMuted else c.gold,
                                                bgColor = if (isInOtherSlot) c.cardRaised else c.goldSoft
                                            )
                                        }
                                    }
                                    when {
                                        isCurrent -> StatusBadge("SELECTED", textColor = c.gold, bgColor = c.card)
                                        isInOtherSlot -> StatusBadge("IN GAME", textColor = c.textMuted, bgColor = c.cardRaised)
                                    }
                                }
                            }
                        }
                    }
                }

                if (curKey.isNotEmpty() && onClearSlot != null) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = {
                            onClearSlot()
                            onDismiss()
                        }) {
                            Text("CLEAR SLOT", style = MaterialTheme.typography.labelSmall, color = c.danger)
                        }
                    }
                }
            }
        }
    }
}
