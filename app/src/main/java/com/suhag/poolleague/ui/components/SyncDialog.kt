package com.suhag.poolleague.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.suhag.poolleague.data.CloudSyncUiState
import com.suhag.poolleague.data.SyncRole
import com.suhag.poolleague.data.SyncUiState
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SyncSessionDialog(
    syncState: SyncUiState,
    cloudState: CloudSyncUiState = CloudSyncUiState(),
    onDismiss: () -> Unit,
    onHost: () -> Unit,
    onToggleHostOnlyEdit: (Boolean) -> Unit,
    onJoin: (pin: String, manualIp: String) -> Unit,
    onSyncAll: () -> Unit,
    onDisconnect: () -> Unit,
    onSaveCloudConfig: (workerUrl: String, leagueCode: String, adminWriteKey: String) -> Unit = { _, _, _ -> },
    onPushToCloud: () -> Unit = {},
    onPullFromCloud: () -> Unit = {}
) {
    val c = PoolTheme.colors
    var pinInput by remember { mutableStateOf("") }
    var manualIp by remember { mutableStateOf("") }
    var showManualIp by remember { mutableStateOf(false) }
    var workerUrlInput by remember(cloudState.config.workerUrl) { mutableStateOf(cloudState.config.workerUrl) }
    var leagueCodeInput by remember(cloudState.config.leagueCode) { mutableStateOf(cloudState.config.leagueCode) }
    var writeKeyInput by remember(cloudState.config.adminWriteKey) { mutableStateOf(cloudState.config.adminWriteKey) }
    var showWriteKey by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = c.card,
            border = BorderStroke(1.dp, c.cardBorderStrong)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        syncState.isLinked -> c.gold
                                        syncState.isSyncing -> c.textPrimary
                                        else -> c.textMuted
                                    }
                                )
                        )
                        Text(
                            text = "SYNC SESSION",
                            style = MaterialTheme.typography.titleMedium.copy(letterSpacing = 0.5.sp),
                            color = c.textPrimary
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = c.textSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                // Status bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(c.inputBg)
                        .border(1.dp, c.cardBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (syncState.isSyncing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = c.gold
                            )
                        } else {
                            Icon(
                                imageVector = if (syncState.isLinked) Icons.Outlined.Wifi else Icons.Outlined.WifiOff,
                                contentDescription = null,
                                tint = if (syncState.isLinked) c.gold else c.textMuted,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = syncState.statusText,
                            style = MaterialTheme.typography.bodySmall.tabular(),
                            color = if (syncState.isLinked) c.textPrimary else c.textSecondary
                        )
                    }
                    (syncState.lastPollMillis ?: syncState.lastSyncedMillis)?.let { ts ->
                        Text(
                            text = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(ts)),
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = c.textMuted
                        )
                    }
                }

                syncState.errorText?.let { err ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = c.dangerSoft,
                        border = BorderStroke(1.dp, c.danger.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = c.danger,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                when (syncState.role) {
                    SyncRole.IDLE -> {
                        // Host Option
                        Button(
                            onClick = onHost,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = c.accent,
                                contentColor = c.onAccent
                            )
                        ) {
                            Icon(Icons.Outlined.Wifi, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("HOST SESSION", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        }

                        SubtleDivider()

                        // Join Option
                        Text("JOIN SESSION", style = MaterialTheme.typography.labelSmall, color = c.textSecondary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { pinInput = it.filter(Char::isDigit).take(4) },
                                placeholder = { Text("4-digit PIN", color = c.textMuted) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = poolTextFieldColors(),
                                shape = RoundedCornerShape(8.dp),
                                textStyle = MaterialTheme.typography.titleMedium.tabular().copy(
                                    letterSpacing = 3.sp,
                                    textAlign = TextAlign.Center
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = { onJoin(pinInput, if (showManualIp) manualIp else "") },
                                enabled = pinInput.length == 4 && !syncState.isSyncing,
                                modifier = Modifier.height(52.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = c.cardRaised,
                                    contentColor = c.textPrimary
                                ),
                                border = BorderStroke(1.dp, c.cardBorderStrong)
                            ) {
                                Text("JOIN", fontWeight = FontWeight.Bold)
                            }
                        }

                        // Optional Manual Host IP fallback
                        TextButton(
                            onClick = { showManualIp = !showManualIp },
                            modifier = Modifier.align(Alignment.Start)
                        ) {
                            Icon(Icons.Outlined.ExpandMore, contentDescription = null, modifier = Modifier.size(16.dp), tint = c.textMuted)
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (showManualIp) "HIDE HOST IP" else "ENTER HOST IP MANUALLY",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.textSecondary
                            )
                        }
                        AnimatedVisibility(visible = showManualIp) {
                            OutlinedTextField(
                                value = manualIp,
                                onValueChange = { manualIp = it },
                                label = { Text("Host IP (e.g. 192.168.43.1)") },
                                singleLine = true,
                                colors = poolTextFieldColors(),
                                shape = RoundedCornerShape(8.dp),
                                textStyle = MaterialTheme.typography.bodyMedium.tabular(),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Text(
                            text = "Connect both phones to the same Wi-Fi or turn on a mobile hotspot — works 100% offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textMuted
                        )
                    }

                    SyncRole.HOST -> {
                        // Big crisp Join PIN card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.goldSoft)
                                .border(1.dp, c.goldBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                .padding(vertical = 16.dp, horizontal = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("JOIN PIN", style = MaterialTheme.typography.labelSmall, color = c.gold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = syncState.pin,
                                style = MaterialTheme.typography.displaySmall.tabular().copy(
                                    fontSize = 36.sp,
                                    letterSpacing = 8.sp
                                ),
                                color = c.textPrimary
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = "LISTENING on ${syncState.hostIp}:${syncState.port}",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = c.textSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            val lastPollText = syncState.lastPollMillis?.let {
                                "Last poll: ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(it))}"
                            } ?: "Waiting for first poll"
                            Text(
                                text = "Viewers: ${syncState.connectedPeers} • $lastPollText",
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = c.gold
                            )
                        }

                        Button(
                            onClick = onSyncAll,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = c.accent,
                                contentColor = c.onAccent
                            )
                        ) {
                            Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("SYNC ALL DATA", fontWeight = FontWeight.Bold)
                        }

                        // Host-only edit mode toggle (clients become READ-ONLY viewers)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(c.inputBg)
                                .border(1.dp, c.cardBorder, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "HOST-ONLY EDIT MODE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (syncState.hostOnlyEdit) c.gold else c.textPrimary
                                )
                                Text(
                                    text = "Viewers get live updates in READ-ONLY mode",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = c.textMuted
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Switch(
                                checked = syncState.hostOnlyEdit,
                                onCheckedChange = onToggleHostOnlyEdit,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = c.onGold,
                                    checkedTrackColor = c.gold,
                                    uncheckedThumbColor = c.textSecondary,
                                    uncheckedTrackColor = c.cardRaised
                                )
                            )
                        }

                        OutlinedButton(
                            onClick = onDisconnect,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, c.cardBorderStrong)
                        ) {
                            Text("STOP HOSTING", color = c.danger, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    SyncRole.CLIENT -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.cardRaised)
                                .border(1.dp, c.cardBorderStrong, RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (syncState.isReadOnlyViewer) "READ-ONLY LIVE • 2s POLL" else "PAIRED WITH HOST",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.gold
                            )
                            Text(
                                text = "${syncState.hostIp}:${syncState.port}",
                                style = MaterialTheme.typography.titleMedium.tabular(),
                                color = c.textPrimary
                            )
                            val viewerPollText = syncState.lastPollMillis?.let {
                                "Last poll: ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(it))}"
                            } ?: "Polling host…"
                            Text(
                                text = "PIN: ${syncState.pin} • $viewerPollText",
                                style = MaterialTheme.typography.bodySmall.tabular(),
                                color = c.textSecondary
                            )
                        }

                        Button(
                            onClick = onSyncAll,
                            enabled = !syncState.isSyncing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = c.accent,
                                contentColor = c.onAccent
                            )
                        ) {
                            Icon(Icons.Outlined.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("SYNC ALL DATA", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onDisconnect,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, c.cardBorderStrong)
                        ) {
                            Text("DISCONNECT", color = c.textSecondary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // ---- Optional Cloudflare Workers + D1 Cloud Backup ----
                SubtleDivider()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Cloud,
                                contentDescription = null,
                                tint = c.gold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "CLOUD BACKUP (CLOUDFLARE)",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.5.sp),
                                color = c.gold
                            )
                        }
                        if (cloudState.isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                strokeWidth = 2.dp,
                                color = c.gold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(c.inputBg)
                            .border(1.dp, c.cardBorder, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = cloudState.statusText,
                            style = MaterialTheme.typography.labelSmall.tabular(),
                            color = if (cloudState.statusText.startsWith("CLOUD SYNCED")) c.gold else c.textSecondary
                        )
                        cloudState.lastSyncedMillis?.let { ts ->
                            Text(
                                text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(ts)),
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = c.textMuted
                            )
                        }
                    }

                    cloudState.errorText?.let { err ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = c.dangerSoft,
                            border = BorderStroke(1.dp, c.danger.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = c.danger,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = workerUrlInput,
                        onValueChange = { workerUrlInput = it },
                        label = { Text("Worker URL") },
                        placeholder = { Text("https://your-worker.workers.dev", color = c.textMuted) },
                        singleLine = true,
                        colors = poolTextFieldColors(),
                        shape = RoundedCornerShape(8.dp),
                        textStyle = MaterialTheme.typography.bodySmall.tabular(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = leagueCodeInput,
                            onValueChange = { leagueCodeInput = it },
                            label = { Text("League Code") },
                            placeholder = { Text("LEAGUE-CODE", color = c.textMuted) },
                            singleLine = true,
                            colors = poolTextFieldColors(),
                            shape = RoundedCornerShape(8.dp),
                            textStyle = MaterialTheme.typography.bodySmall.tabular(),
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = {
                                onSaveCloudConfig(workerUrlInput, leagueCodeInput, writeKeyInput)
                            },
                            enabled = !cloudState.isBusy,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = c.cardRaised,
                                contentColor = c.textPrimary
                            ),
                            border = BorderStroke(1.dp, c.cardBorderStrong),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("SAVE", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                    }

                    OutlinedTextField(
                        value = writeKeyInput,
                        onValueChange = { writeKeyInput = it },
                        label = { Text("Host Write Key (optional)") },
                        placeholder = { Text("Leave blank for read-only", color = c.textMuted) },
                        singleLine = true,
                        visualTransformation = if (showWriteKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { showWriteKey = !showWriteKey }, modifier = Modifier.size(36.dp)) {
                                Icon(
                                    imageVector = if (showWriteKey) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (showWriteKey) "Hide key" else "Show key",
                                    tint = c.textMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        colors = poolTextFieldColors(),
                        shape = RoundedCornerShape(8.dp),
                        textStyle = MaterialTheme.typography.bodySmall.tabular(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    val hasWriteKeySaved = cloudState.config.canWrite && writeKeyInput.trim() == cloudState.config.adminWriteKey
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onPushToCloud,
                            enabled = hasWriteKeySaved && !cloudState.isBusy,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = c.gold,
                                contentColor = c.onGold,
                                disabledContainerColor = c.cardRaised,
                                disabledContentColor = c.textMuted
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(Icons.Outlined.CloudUpload, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "PUSH TO CLOUD",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = onPullFromCloud,
                            enabled = cloudState.config.isConfigured && !cloudState.isBusy,
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            border = BorderStroke(1.dp, if (cloudState.config.isConfigured) c.gold.copy(alpha = 0.7f) else c.cardBorder),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(
                                Icons.Outlined.CloudDownload,
                                contentDescription = null,
                                tint = if (cloudState.config.isConfigured) c.gold else c.textMuted,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "PULL FROM CLOUD",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                color = if (cloudState.config.isConfigured) c.gold else c.textMuted,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
