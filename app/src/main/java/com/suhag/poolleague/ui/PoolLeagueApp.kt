package com.suhag.poolleague.ui

import android.app.Activity
import android.content.Intent
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import kotlinx.coroutines.Job
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suhag.poolleague.BuildConfig
import com.suhag.poolleague.R
import com.suhag.poolleague.data.AchievementsEngine
import com.suhag.poolleague.data.AppTab
import com.suhag.poolleague.data.JackpotEngine
import com.suhag.poolleague.data.JackpotGameState
import com.suhag.poolleague.data.JackpotPlayer
import com.suhag.poolleague.data.PlayMode
import com.suhag.poolleague.data.PlayerChemistry
import com.suhag.poolleague.data.RevengeArcEngine
import com.suhag.poolleague.data.RevengeArcMatch
import com.suhag.poolleague.data.RivalryHeatCalculator
import com.suhag.poolleague.data.ThemeMode
import com.suhag.poolleague.data.TournamentEngine
import com.suhag.poolleague.ui.components.AnimatedLaunchIntro
import com.suhag.poolleague.ui.components.H2HCompareDialog
import com.suhag.poolleague.ui.components.OnboardingWalkthroughDialog
import com.suhag.poolleague.ui.components.PlayerChemistrySheet
import com.suhag.poolleague.ui.components.PlayersRosterDialog
import com.suhag.poolleague.ui.components.RulesReferenceSheet
import com.suhag.poolleague.ui.components.SessionExpenseDialog
import com.suhag.poolleague.ui.components.SyncSessionDialog
import com.suhag.poolleague.ui.components.TamperLockDialog
import com.suhag.poolleague.ui.components.formatPlayerName
import com.suhag.poolleague.ui.components.formatWinPct
import com.suhag.poolleague.ui.screens.AchievementsScreen
import com.suhag.poolleague.ui.screens.BracketScreen
import com.suhag.poolleague.ui.screens.JackpotModeScreen
import com.suhag.poolleague.ui.screens.LeaderboardScreen
import com.suhag.poolleague.ui.screens.PlayScreen
import com.suhag.poolleague.ui.screens.RevengeArcScreen
import com.suhag.poolleague.ui.theme.BarlowCondensedFontFamily
import com.suhag.poolleague.ui.theme.PoolTheme
import com.suhag.poolleague.ui.theme.tabular
import com.suhag.poolleague.ui.util.CareerCardHelper
import com.suhag.poolleague.ui.util.ShareCardGenerator
import com.suhag.poolleague.ui.util.ShareStandingRow
import com.suhag.poolleague.ui.util.ShareUpcomingRound
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PoolLeagueApp(
    state: LeagueUiState,
    viewModel: LeagueViewModel
) {
    val c = PoolTheme.colors
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showBackupMenu by remember { mutableStateOf(false) }
    var showSyncDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showRulesSheet by remember { mutableStateOf(false) }
    var showH2HDialog by remember { mutableStateOf(false) }
    var showPlayersDialog by remember { mutableStateOf(false) }
    var showTamperLockDialog by remember { mutableStateOf(false) }
    var replayOnboarding by remember { mutableStateOf(false) }
    var selectedChemistry by remember { mutableStateOf<Pair<PlayerChemistry, Boolean>?>(null) }
    var showIntro by remember { mutableStateOf(true) }
    var snackbarJob by remember { mutableStateOf<Job?>(null) }
    var playMode by remember { mutableStateOf(PlayMode.IPL_LEAGUE) }
    var jackpotNames by remember { mutableStateOf(listOf("", "", "", "")) }
    var jackpotBalls by remember { mutableStateOf(listOf(1, 2, 3, 4)) }
    var jackpotCycles by remember { mutableStateOf(3) }
    var jackpotState by remember { mutableStateOf<JackpotGameState?>(null) }
    var activeRevengeArc by remember { mutableStateOf<RevengeArcMatch?>(null) }
    val syncState by viewModel.syncState.collectAsState()
    val cloudState by viewModel.cloudState.collectAsState()

    // Keep screen awake while on Play tab during an active tournament
    val keepScreenOn = state.selectedTab == AppTab.PLAY && state.activeTournament != null
    DisposableEffect(keepScreenOn, context) {
        val window = (context as? Activity)?.window
        if (keepScreenOn) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    fun showImmediateSnackbar(msg: UiMessage) {
        snackbarJob?.cancel()
        snackbarHostState.currentSnackbarData?.dismiss()
        snackbarJob = scope.launch {
            val timerJob = if (msg.durationMs != null) {
                launch {
                    delay(msg.durationMs)
                    snackbarHostState.currentSnackbarData?.dismiss()
                }
            } else {
                null
            }
            val result = snackbarHostState.showSnackbar(
                message = msg.text,
                actionLabel = msg.actionLabel,
                duration = when {
                    msg.durationMs != null -> SnackbarDuration.Indefinite
                    msg.actionLabel != null -> SnackbarDuration.Long
                    else -> SnackbarDuration.Short
                }
            )
            timerJob?.cancel()
            if (result == SnackbarResult.ActionPerformed) {
                msg.onAction?.invoke()
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            showImmediateSnackbar(msg)
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            runCatching {
                val json = viewModel.buildExportJson()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                showImmediateSnackbar(UiMessage("Backup JSON exported"))
            }.onFailure {
                showImmediateSnackbar(UiMessage("Export failed"))
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: ""
            }.onSuccess { raw ->
                viewModel.importBackupJson(raw)
            }.onFailure {
                showImmediateSnackbar(UiMessage("Could not read file"))
            }
        }
    }

    fun triggerExport() {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
        exportLauncher.launch("8bpl_backup_$stamp.json")
    }

    fun triggerShare() {
        val json = viewModel.buildExportJson()
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, "8BPL Backup")
            putExtra(Intent.EXTRA_TEXT, json)
        }
        context.startActivity(Intent.createChooser(intent, "Share 8BPL Backup JSON"))
    }

    fun triggerImport() {
        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
    }

    fun triggerShareStandings(isThisNight: Boolean) {
        val active = state.activeTournament
        val shareRows = if (isThisNight && active != null && state.standings.isNotEmpty()) {
            val ballMap = TournamentEngine.resolvePlayerBallNumbers(active.players)
            val ordered = if (active.playoffs?.isComplete == true) {
                val fp = TournamentEngine.computeFinalPlacements(active.players, state.standings, active.playoffs)
                val byId = state.standings.associateBy { it.playerId }
                fp.mapIndexedNotNull { idx, p ->
                    val r = byId[p.playerId] ?: return@mapIndexedNotNull null
                    ShareStandingRow(
                        rank = idx + 1,
                        ballNumber = ballMap[p.playerId] ?: (idx + 1),
                        name = formatPlayerName(r.playerName, state.overseasByKey),
                        record = "${r.wins}W–${r.losses}L",
                        winPct = formatWinPct(r.winPct),
                        pointsText = "${r.points} PT"
                    )
                }
            } else {
                state.standings.mapIndexed { idx, r ->
                    ShareStandingRow(
                        rank = r.rank,
                        ballNumber = ballMap[r.playerId] ?: (idx + 1),
                        name = formatPlayerName(r.playerName, state.overseasByKey),
                        record = "${r.wins}W–${r.losses}L",
                        winPct = formatWinPct(r.winPct),
                        pointsText = "${r.points} PT"
                    )
                }
            }
            ordered
        } else {
            state.leaderboard.mapIndexed { idx, p ->
                val awards = state.earnedAwardsByPlayer[p.name.trim().lowercase()] ?: com.suhag.poolleague.data.EarnedAwards()
                ShareStandingRow(
                    rank = idx + 1,
                    ballNumber = null,
                    name = formatPlayerName(p.name, state.overseasByKey),
                    record = "${p.wins}W–${p.losses}L",
                    winPct = formatWinPct(p.displayWinPct),
                    pointsText = "${awards.goldCount}🏆",
                    awards = awards
                )
            }
        }
        val title = if (isThisNight && active != null) active.title.ifBlank { "8BPL League" } else "All-Time Hall of Fame"
        val subtitle = if (isThisNight && active != null) "${active.players.size} Players" else "${state.leaderboard.size} Players"
        ShareCardGenerator.shareStandingsCard(context, title, subtitle, shareRows)
            .onFailure {
                showImmediateSnackbar(UiMessage("Could not generate share card"))
            }
    }

    fun triggerShareLiveScorecard() {
        val active = state.activeTournament ?: return
        val nameById = active.players.associate { it.id to it.name }
        fun disp(id: String?) = id?.let { nameById[it] }?.let { formatPlayerName(it, state.overseasByKey) } ?: "?"
        val played = active.rounds.count { it.isPlayed }
        val rows = state.standings.map { r ->
            ShareStandingRow(
                rank = r.rank,
                ballNumber = null,
                name = formatPlayerName(r.playerName, state.overseasByKey),
                record = "${r.wins}W–${r.losses}L",
                winPct = formatWinPct(r.winPct),
                pointsText = "${r.points} PT",
                showRankBadge = false
            )
        }
        val upcoming = active.rounds.filter { !it.isPlayed }.take(4).map { rd ->
            val pA = rd.teamA.joinToString(" & ") { disp(it) }
            val pB = rd.teamB.joinToString(" & ") { disp(it) }
            val idleIds = rd.allIdlePlayerIds
            ShareUpcomingRound(
                roundNumber = rd.roundNumber,
                pairA = pA,
                pairB = pB,
                breakerName = rd.breakerId?.let { disp(it) },
                idleNames = if (idleIds.isNotEmpty()) idleIds.joinToString(" & ") { disp(it) } else null
            )
        }
        ShareCardGenerator.shareLiveScorecard(
            context = context,
            title = active.title.ifBlank { "8BPL League" },
            subtitle = "$played/${active.rounds.size} Rounds • ${active.players.size}P",
            rows = rows,
            upcoming = upcoming
        ).onFailure {
            showImmediateSnackbar(UiMessage("Could not generate live scorecard"))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = c.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = c.cardRaised,
                        contentColor = c.textPrimary,
                        actionColor = c.accent
                    )
                }
            },
            topBar = {
                val accent = c.accent
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(c.chromeSurface)
                        .windowInsetsPadding(WindowInsets.statusBars)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .padding(start = 16.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .combinedClickable(
                                    onClick = {},
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        if (state.selectedTab == AppTab.LEADERBOARD) {
                                            showTamperLockDialog = true
                                        } else {
                                            showPlayersDialog = true
                                        }
                                    }
                                )
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_pool_badge),
                                contentDescription = "8BPL",
                                modifier = Modifier.size(32.dp)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = BarlowCondensedFontFamily,
                                            letterSpacing = 1.4.sp,
                                            fontSize = 22.sp
                                        ),
                                        color = c.textPrimary
                                    )
                                    if (syncState.isLinked) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(c.gold)
                                        )
                                    }
                                }
                                Text(
                                    text = if (syncState.isLinked) {
                                        syncState.statusText.uppercase(Locale.getDefault())
                                    } else {
                                        state.selectedTab.label.uppercase(Locale.getDefault())
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Quick phone-to-phone Sync Session button (⇄)
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    showSyncDialog = true
                                }
                            ) {
                                Box {
                                    Icon(
                                        imageVector = Icons.Outlined.SwapHoriz,
                                        contentDescription = "Sync Session",
                                        tint = if (syncState.isLinked) c.gold else c.textSecondary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                    if (syncState.isLinked) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .align(Alignment.TopEnd)
                                                .clip(CircleShape)
                                                .background(c.gold)
                                        )
                                    }
                                }
                            }

                            // Quick persistent Dark / Light toggle
                            IconButton(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.toggleTheme()
                                }
                            ) {
                                Icon(
                                    imageVector = if (state.themeMode == ThemeMode.DARK) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                    contentDescription = if (state.themeMode == ThemeMode.DARK) "Switch to Light Mode" else "Switch to Dark Mode",
                                    tint = if (state.themeMode == ThemeMode.DARK) c.gold else c.textPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // 3-dot overflow menu (single home for Export / Share / Import)
                            Box {
                                IconButton(onClick = { showBackupMenu = true }) {
                                    Icon(
                                        Icons.Outlined.MoreVert,
                                        contentDescription = "Backup options",
                                        tint = c.textSecondary
                                    )
                                }
                                DropdownMenu(
                                    expanded = showBackupMenu,
                                    onDismissRequest = { showBackupMenu = false },
                                    modifier = Modifier.background(c.card)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Export Backup JSON", color = c.textPrimary) },
                                        leadingIcon = { Icon(Icons.Outlined.FileUpload, null, tint = accent) },
                                        onClick = {
                                            showBackupMenu = false
                                            triggerExport()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Share Backup JSON", color = c.textPrimary) },
                                        leadingIcon = { Icon(Icons.Outlined.Share, null, tint = accent) },
                                        onClick = {
                                            showBackupMenu = false
                                            triggerShare()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Import Backup JSON", color = c.textPrimary) },
                                        leadingIcon = { Icon(Icons.Outlined.FileDownload, null, tint = c.win) },
                                        onClick = {
                                            showBackupMenu = false
                                            triggerImport()
                                        }
                                    )
                                    HorizontalDivider(thickness = 1.dp, color = c.hairline)
                                    DropdownMenuItem(
                                        text = { Text("Check for updates", color = c.textPrimary) },
                                        leadingIcon = { Icon(Icons.Outlined.SystemUpdate, null, tint = c.gold) },
                                        onClick = {
                                            showBackupMenu = false
                                            viewModel.checkForUpdates()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("How it works", color = c.textPrimary) },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Outlined.HelpOutline, null, tint = c.gold) },
                                        onClick = {
                                            showBackupMenu = false
                                            replayOnboarding = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("About", color = c.textPrimary) },
                                        leadingIcon = { Icon(Icons.Outlined.Info, null, tint = c.textSecondary) },
                                        onClick = {
                                            showBackupMenu = false
                                            showAboutDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(thickness = 1.dp, color = c.hairline)
                    if (syncState.isReadOnlyViewer) {
                        val active = state.activeTournament
                        val preds = active?.let { state.viewerPredictions[it.id] }
                        var hits = 0
                        var resolved = 0
                        if (active != null && preds != null) {
                            active.rounds.forEach { rd ->
                                val pick = preds.roundPredictions[rd.id]
                                val actual = rd.winnerTeam
                                if (pick != null && actual != null) {
                                    resolved++
                                    if (pick == actual) hits++
                                }
                            }
                            active.playoffs?.let { b ->
                                if (b.isComplete) {
                                    preds.predictedChampionId?.let { cp ->
                                        resolved++
                                        if (cp == b.championId) hits++
                                    }
                                    preds.predictedRunnerUpId?.let { rp ->
                                        resolved++
                                        if (rp == b.runnerUpId) hits++
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(c.goldSoft)
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (preds != null && (preds.roundPredictions.isNotEmpty() || preds.predictedChampionId != null || preds.predictedRunnerUpId != null)) {
                                    "READ-ONLY VIEWER • PREDICTIONS: $hits / $resolved"
                                } else {
                                    "READ-ONLY VIEWER • HOST CONTROLS SCORING"
                                },
                                style = MaterialTheme.typography.labelSmall.tabular(),
                                color = c.gold
                            )
                        }
                    }
                }
            },
            bottomBar = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Sleek pinned "Current match" status strip when playoffs are active
                    val act = state.activeTournament
                    val b = act?.playoffs
                    if (act != null && b != null && !b.isComplete) {
                        val playersById = remember(act.players) { act.players.associateBy { it.id } }
                        fun nm(id: String?) = id?.let { playersById[it]?.name } ?: "TBD"
                        val currentMatchText = when {
                            b.qualifier1.winnerId == null && b.qualifier1.isReady ->
                                "QUALIFIER 1 • ${nm(b.qualifier1.playerAId)} vs ${nm(b.qualifier1.playerBId)}"
                            b.eliminator.winnerId == null && b.eliminator.isReady ->
                                "ELIMINATOR • ${nm(b.eliminator.playerAId)} vs ${nm(b.eliminator.playerBId)}"
                            b.qualifier2.winnerId == null && b.qualifier2.isReady ->
                                "QUALIFIER 2 • ${nm(b.qualifier2.playerAId)} vs ${nm(b.qualifier2.playerBId)}"
                            b.grandFinal.winnerId == null && b.grandFinal.isReady ->
                                "GRAND FINAL • ${nm(b.grandFinal.playerAId)} vs ${nm(b.grandFinal.playerBId)}"
                            else -> "PLAYOFFS IN PROGRESS"
                        }
                        HorizontalDivider(thickness = 1.dp, color = c.goldBorder.copy(alpha = 0.45f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(c.goldSoft)
                                .clickable {
                                    if (state.selectedTab != AppTab.BRACKET) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.selectTab(AppTab.BRACKET)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(c.gold)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Current match: $currentMatchText",
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.3.sp
                                ),
                                color = c.gold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    PoolBottomNavBar(
                        selectedTab = state.selectedTab,
                        onSelectTab = { tab ->
                            if (tab != state.selectedTab) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                viewModel.selectTab(tab)
                            }
                        },
                        onLongPressPlay = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (state.tamperLock.playLocked && state.tamperLock.pin.isNotEmpty()) {
                                showTamperLockDialog = true
                            } else {
                                viewModel.setPlayLocked(!state.tamperLock.playLocked)
                            }
                        },
                        onLongPressRanks = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            showTamperLockDialog = true
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(c.background)
            ) {
                AnimatedContent(
                    targetState = state.selectedTab,
                    transitionSpec = {
                        fadeIn(tween(170)) togetherWith fadeOut(tween(130))
                    },
                    label = "tabTransition"
                ) { tab ->
                    when (tab) {
                        AppTab.PLAY -> {
                            val activeJp = jackpotState
                            if (activeJp != null) {
                                LaunchedEffect(activeJp.rackId, activeJp.isComplete) {
                                    if (activeJp.isComplete) {
                                        viewModel.recordJackpotRack(activeJp)
                                    }
                                }
                                JackpotModeScreen(
                                    state = activeJp,
                                    onToggleBall = { ball -> jackpotState = JackpotEngine.toggleBall(activeJp, ball) },
                                    onToggleNoPotPenalty = { jackpotState = JackpotEngine.toggleNoPotPenalty(activeJp) },
                                    onNoPot = {
                                        jackpotState = JackpotEngine.commitTurn(activeJp, isNoPot = true)
                                    },
                                    onFoul = {
                                        jackpotState = JackpotEngine.commitTurn(activeJp, isFoul = true)
                                    },
                                    onNextTurn = {
                                        jackpotState = JackpotEngine.commitTurn(activeJp)
                                    },
                                    onUndo = {
                                        if (activeJp.isComplete) {
                                            viewModel.revertLastJackpotRack(activeJp.rackId)
                                        }
                                        jackpotState = JackpotEngine.undoLastTurn(activeJp)
                                    },
                                    onReRack = {
                                        jackpotState = JackpotEngine.startNewGame(
                                            players = activeJp.players,
                                            totalCycles = activeJp.totalCycles
                                        )
                                    },
                                    onBackToSetup = {
                                        jackpotState = null
                                    },
                                    onNotify = { msg ->
                                        showImmediateSnackbar(UiMessage(msg))
                                    }
                                )
                            } else {
                                PlayScreen(
                                    draft = state.setupDraft,
                                    roster = state.roster,
                                    overseasByKey = state.overseasByKey,
                                    isReadOnlyViewer = syncState.isReadOnlyViewer,
                                    playLocked = state.tamperLock.playLocked,
                                    lockPin = state.tamperLock.pin,
                                    predictions = state.activeTournament?.let { state.viewerPredictions[it.id] },
                                    activeTournament = state.activeTournament,
                                    standings = state.standings,
                                    streaksByPlayerId = state.streaksByPlayerId,
                                    defendingChampionName = TournamentEngine.defendingChampionName(state.history),
                                    playMode = playMode,
                                    onSelectPlayMode = { playMode = it },
                                    jackpotNames = jackpotNames,
                                    jackpotBalls = jackpotBalls,
                                    jackpotCycles = jackpotCycles,
                                    onUpdateJackpotName = { idx, nm ->
                                        jackpotNames = jackpotNames.toMutableList().apply { if (idx in indices) set(idx, nm) }
                                    },
                                    onUpdateJackpotBall = { idx, ball ->
                                        jackpotBalls = jackpotBalls.toMutableList().apply { if (idx in indices) set(idx, ball) }
                                    },
                                    onAddJackpotPlayer = {
                                        if (jackpotNames.size < 6) {
                                            val used = jackpotBalls.toSet()
                                            val nextBall = TournamentEngine.NON_CHAMPION_BALL_POOL.firstOrNull { it !in used }
                                                ?: (jackpotNames.size + 1)
                                            jackpotNames = jackpotNames + ""
                                            jackpotBalls = jackpotBalls + nextBall
                                        }
                                    },
                                    onRemoveJackpotPlayer = { idx ->
                                        if (jackpotNames.size > 2 && idx in jackpotNames.indices) {
                                            jackpotNames = jackpotNames.toMutableList().apply { removeAt(idx) }
                                            jackpotBalls = jackpotBalls.toMutableList().apply {
                                                if (idx in indices) removeAt(idx)
                                            }
                                        }
                                    },
                                    onUpdateJackpotCycles = { jackpotCycles = it.coerceIn(1, 10) },
                                    onStartJackpot = {
                                        val jpPlayers = jackpotNames.mapIndexedNotNull { idx, raw ->
                                            val trimmed = raw.trim()
                                            if (trimmed.isEmpty()) null
                                            else JackpotPlayer(
                                                name = trimmed,
                                                ballNumber = jackpotBalls.getOrElse(idx) { idx + 1 }
                                            )
                                        }.take(6)
                                        if (jpPlayers.size >= 2) {
                                            jackpotState = JackpotEngine.startNewGame(
                                                players = jpPlayers,
                                                totalCycles = jackpotCycles
                                            )
                                        }
                                    },
                                    onSelectPlayerCount = viewModel::setDraftPlayerCount,
                                    onUpdateDraftName = viewModel::updateDraftPlayerName,
                                    onUpdateDraftBall = viewModel::updateDraftPlayerBall,
                                    onAddRosterPlayer = viewModel::addRosterPlayer,
                                    onAddDraftPlayer = viewModel::addDraftPlayer,
                                    onRemoveDraftPlayer = viewModel::removeDraftPlayer,
                                    onUpdateDraftRounds = viewModel::updateDraftRoundCount,
                                    onUpdateDraftPrize = viewModel::updateDraftPrize,
                                    onStartTournament = viewModel::startTournament,
                                    onRecordWinner = viewModel::recordRoundWinner,
                                    onUpdateRound = viewModel::updateRound,
                                    onAddExtraRound = viewModel::addExtraRound,
                                    onSetActiveRoundCount = viewModel::setActiveRoundCount,
                                    onDeleteRound = viewModel::deleteRound,
                                    onReshuffleUnplayed = viewModel::reshuffleUnplayedRounds,
                                    onRenamePlayer = viewModel::renameActivePlayer,
                                    onUpdateTitle = viewModel::updateTournamentTitle,
                                    onRecordTiebreaker = viewModel::recordTiebreakerWinner,
                                    onClearTiebreaker = viewModel::clearTiebreakerWinner,
                                    onTogglePlayLock = viewModel::setPlayLocked,
                                    onRequestUnlockPlayWithPin = { showTamperLockDialog = true },
                                    onNotifyPlayLocked = viewModel::notifyPlayLocked,
                                    onPredictRoundWinner = viewModel::predictRoundWinner,
                                    onShareLiveScorecard = ::triggerShareLiveScorecard,
                                    onOpenRules = { showRulesSheet = true },
                                    onGoToBracket = { viewModel.selectTab(AppTab.BRACKET) },
                                    onStartPlayoffs = { viewModel.startOrResetPlayoffs() },
                                    onArchiveTournament = viewModel::archiveActiveTournament,
                                    onDiscardTournament = viewModel::discardActiveTournament
                                )
                            }
                        }

                        AppTab.BRACKET -> BracketScreen(
                            activeTournament = state.activeTournament,
                            standings = state.standings,
                            overseasByKey = state.overseasByKey,
                            isReadOnlyViewer = syncState.isReadOnlyViewer,
                            predictions = state.activeTournament?.let { state.viewerPredictions[it.id] },
                            onPredictChampion = viewModel::predictPlayoffChampion,
                            onPredictRunnerUp = viewModel::predictPlayoffRunnerUp,
                            onGoToPlay = { viewModel.selectTab(AppTab.PLAY) },
                            onRecordTiebreaker = viewModel::recordTiebreakerWinner,
                            onClearTiebreaker = viewModel::clearTiebreakerWinner,
                            onStartOrResetPlayoffs = viewModel::startOrResetPlayoffs,
                            onSetPlayoffWinner = viewModel::setPlayoffWinner,
                            onAwardTrophy = viewModel::awardTrophyAndFinish,
                            onStartRematch = viewModel::startRematch,
                            onShareStandings = { triggerShareStandings(isThisNight = true) },
                            onArchiveAndStartNew = { viewModel.archiveActiveTournament(startFresh = true) }
                        )

                        AppTab.LEADERBOARD -> LeaderboardScreen(
                            activeTournament = state.activeTournament,
                            standings = state.standings,
                            streaksByPlayerId = state.streaksByPlayerId,
                            chemistryByPlayerId = state.chemistryByPlayerId,
                            leaderboard = state.leaderboard,
                            history = state.history,
                            earnedAwardsByPlayer = state.earnedAwardsByPlayer,
                            allTimeHistoryRows = state.allTimeHistoryRows,
                            overseasByKey = state.overseasByKey,
                            tamperLock = state.tamperLock,
                            isReadOnlyViewer = syncState.isReadOnlyViewer,
                            onRequestTamperLock = { showTamperLockDialog = true },
                            onOpenPlayerChemistry = { chem, isCareer -> selectedChemistry = chem to isCareer },
                            onOpenCareerByName = { name ->
                                val career = TournamentEngine.computeCareerChemistry(
                                    targetPlayerName = name,
                                    activeTournament = state.activeTournament,
                                    history = state.history,
                                    includeActiveTournament = false
                                )
                                selectedChemistry = career to true
                            },
                            onOpenH2HCompare = { showH2HDialog = true },
                            onShareStandings = ::triggerShareStandings,
                            onAddPlayer = viewModel::addLeaderboardPlayer,
                            onUpdatePlayer = viewModel::updateLeaderboardPlayer,
                            onDeletePlayer = viewModel::deleteLeaderboardPlayer,
                            onUpdateFinalPlacements = viewModel::updateHistoryFinalPlacements,
                            onUpdateHistoryExpense = viewModel::updateHistoryExpense,
                            onDeleteHistoryEntry = viewModel::deleteHistoryEntry
                        )

                        AppTab.ACHIEVEMENTS -> {
                            val allNames = remember(state.activeTournament, state.leaderboard, state.allTimeHistoryRows, state.roster) {
                                linkedMapOf<String, String>().apply {
                                    state.roster.forEach { put(it.name.trim().lowercase(), it.name.trim()) }
                                    state.activeTournament?.players?.forEach { putIfAbsent(it.name.trim().lowercase(), it.name.trim()) }
                                    state.leaderboard.forEach { putIfAbsent(it.name.trim().lowercase(), it.name.trim()) }
                                    state.allTimeHistoryRows.forEach { putIfAbsent(it.normalizedKey, it.playerName) }
                                }.values.toList()
                            }
                            AchievementsScreen(
                                unlocksByAchievement = state.achievementUnlocks,
                                allPlayerNames = allNames,
                                isReadOnly = syncState.isReadOnlyViewer,
                                onSaveManualPlayers = viewModel::setManualAchievementPlayers
                            )
                        }
                    }
                }
            }
        }

        // Fast, non-blocking animated fiery 8BPL intro overlay
        if (showIntro) {
            AnimatedLaunchIntro(onFinished = { showIntro = false })
        }

        // First-time install walkthrough (or manually reopened via ⋮ → How it works)
        if (!showIntro && (!state.hasSeenOnboarding || replayOnboarding)) {
            OnboardingWalkthroughDialog(
                onFinish = {
                    replayOnboarding = false
                    if (!state.hasSeenOnboarding) {
                        viewModel.markOnboardingSeen()
                    }
                }
            )
        }

        if (showSyncDialog) {
            SyncSessionDialog(
                syncState = syncState,
                cloudState = cloudState,
                onDismiss = { showSyncDialog = false },
                onHost = { viewModel.startHostSync() },
                onToggleHostOnlyEdit = { viewModel.setHostOnlyEditMode(it) },
                onJoin = { pin, ip -> viewModel.joinSyncSession(pin, ip) },
                onSyncAll = { viewModel.syncAllData() },
                onDisconnect = { viewModel.stopSync() },
                onSaveCloudConfig = { url, code, key -> viewModel.saveCloudConfig(url, code, key) },
                onPushToCloud = { viewModel.pushToCloud() },
                onPullFromCloud = { viewModel.pullFromCloud() }
            )
        }

        if (showPlayersDialog) {
            PlayersRosterDialog(
                roster = state.roster,
                isReadOnly = syncState.isReadOnlyViewer,
                onAddPlayer = viewModel::addRosterPlayer,
                onUpdatePlayer = viewModel::updateRosterPlayer,
                onTransferPlayer = viewModel::transferPlayerStatus,
                onDeletePlayer = viewModel::deleteRosterPlayer,
                onDismiss = { showPlayersDialog = false }
            )
        }

        if (showTamperLockDialog) {
            TamperLockDialog(
                settings = state.tamperLock,
                onSetLock = { locked, pin ->
                    viewModel.setTamperLock(locked, pin)
                    if (!locked) viewModel.setPlayLocked(false)
                },
                onDismiss = { showTamperLockDialog = false }
            )
        }

        state.pendingExpenseSnapshotId?.let { pendingId ->
            val snap = state.history.firstOrNull { it.id == pendingId }
            if (snap != null) {
                SessionExpenseDialog(
                    tournamentTitle = snap.title,
                    initialExpense = snap.totalExpense,
                    initialNote = snap.expenseNote,
                    isEditing = false,
                    onSave = { amount, note ->
                        viewModel.updateHistoryExpense(snap.id, amount, note)
                        viewModel.dismissPendingExpenseDialog()
                    },
                    onDismiss = { viewModel.dismissPendingExpenseDialog() }
                )
            } else {
                LaunchedEffect(pendingId) {
                    viewModel.dismissPendingExpenseDialog()
                }
            }
        }

        if (showAboutDialog) {
            val repoUrl = "https://github.com/5uhag/8bpl"
            AlertDialog(
                onDismissRequest = { showAboutDialog = false },
                containerColor = c.card,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_pool_badge),
                            contentDescription = "8BPL",
                            modifier = Modifier.size(34.dp)
                        )
                        Column {
                            Text(
                                text = "8BPL",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp
                                ),
                                color = c.textPrimary
                            )
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                style = MaterialTheme.typography.labelSmall,
                                color = c.gold
                            )
                        }
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Offline-first 8-Ball Pool League & LAN P2P Sync",
                            style = MaterialTheme.typography.bodyMedium,
                            color = c.textPrimary
                        )
                        Text(
                            text = "License: Apache 2.0",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.textSecondary
                        )
                        Text(
                            text = repoUrl,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = c.accent,
                            modifier = Modifier.clickable {
                                runCatching {
                                    val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(repoUrl))
                                    context.startActivity(intent)
                                }
                            }
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAboutDialog = false }) {
                        Text("CLOSE", color = c.accent, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        state.availableUpdate?.let { update ->
            AlertDialog(
                onDismissRequest = { viewModel.dismissUpdateDialog() },
                containerColor = c.card,
                title = {
                    Text(
                        text = "v${update.latestVersion} available",
                        style = MaterialTheme.typography.titleMedium,
                        color = c.gold
                    )
                },
                text = {
                    Text(
                        text = "A newer release of 8BPL is available on GitHub (current: v${BuildConfig.VERSION_NAME}).",
                        style = MaterialTheme.typography.bodySmall,
                        color = c.textSecondary
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        viewModel.dismissUpdateDialog()
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(update.releaseUrl))
                            context.startActivity(intent)
                        }
                    }) {
                        Text("DOWNLOAD", color = c.gold, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissUpdateDialog() }) {
                        Text("LATER", color = c.textSecondary)
                    }
                }
            )
        }

        if (showRulesSheet) {
            RulesReferenceSheet(onDismiss = { showRulesSheet = false })
        }

        selectedChemistry?.let { (chem, isCareer) ->
            val key = chem.playerName.trim().lowercase()
            val rosterEntry = state.roster.firstOrNull { it.name.trim().lowercase() == key }
            val bgTheme = rosterEntry?.careerBgTheme ?: "DEFAULT"
            val bgImagePath = rosterEntry?.careerBgImagePath
            val rosterId = rosterEntry?.id ?: viewModel.getOrAssignRosterId(chem.playerName)
            val achSummary = AchievementsEngine.summarizeForPlayer(
                chem.playerName,
                state.achievementUnlocks
            )
            val unlockedDetails = AchievementsEngine.unlockedDetailsForPlayer(
                chem.playerName,
                state.achievementUnlocks
            )
            PlayerChemistrySheet(
                chemistry = chem,
                playerRosterId = rosterId,
                careerBgTheme = bgTheme,
                careerBgImagePath = bgImagePath,
                isOverseas = state.overseasByKey[key] == true,
                overseasByKey = state.overseasByKey,
                isCareerView = isCareer,
                isReadOnly = syncState.isReadOnlyViewer,
                isLocked = state.tamperLock.isLocked,
                achievementSummary = achSummary,
                unlockedBadges = unlockedDetails,
                temporaryTags = state.temporaryProfileTags.filter {
                    it.isActive() && it.targetPlayerKey == key
                },
                onUpdateBackground = { pName, themeId, imagePath ->
                    viewModel.setPlayerCareerBackground(pName, themeId, imagePath)
                },
                onShareCareerCard = {
                    val res = CareerCardHelper.shareCareerCard(
                        context = context,
                        chemistry = chem,
                        isOverseas = state.overseasByKey[key] == true,
                        isCareerView = isCareer,
                        bgTheme = bgTheme,
                        bgImagePath = bgImagePath,
                        achievementSummary = achSummary
                    )
                    res.onFailure {
                        showImmediateSnackbar(UiMessage("Could not share career card"))
                    }
                },
                onTransferStatus = { pName, toOverseas ->
                    viewModel.transferPlayerStatus(pName, toOverseas)
                },
                onLockedEditAttempt = {
                    showImmediateSnackbar(
                        UiMessage(
                            if (syncState.isReadOnlyViewer) "Read-only viewer mode — host controls edits"
                            else "Stats are locked — long-press LEADERBOARD to unlock"
                        )
                    )
                },
                onDismiss = { selectedChemistry = null }
            )
        }

        if (showH2HDialog) {
            val allNames = remember(state.activeTournament, state.leaderboard, state.allTimeHistoryRows) {
                linkedMapOf<String, String>().apply {
                    state.activeTournament?.players?.forEach { put(it.name.trim().lowercase(), it.name.trim()) }
                    state.leaderboard.forEach { putIfAbsent(it.name.trim().lowercase(), it.name.trim()) }
                    state.allTimeHistoryRows.forEach { putIfAbsent(it.normalizedKey, it.playerName) }
                }.values.toList()
            }
            H2HCompareDialog(
                playerNames = allNames,
                computeComparison = { a, b ->
                    TournamentEngine.computeH2HComparison(a, b, state.activeTournament, state.history)
                },
                onStartRevengeArc = { challenger, defender ->
                    showH2HDialog = false
                    val ballMap = state.activeTournament?.let {
                        TournamentEngine.resolvePlayerBallNumbers(it.players)
                    }.orEmpty()
                    val cBall = state.activeTournament?.players
                        ?.firstOrNull { it.name.equals(challenger, ignoreCase = true) }
                        ?.let { ballMap[it.id] } ?: 1
                    val dBall = state.activeTournament?.players
                        ?.firstOrNull { it.name.equals(defender, ignoreCase = true) }
                        ?.let { ballMap[it.id] } ?: 2
                    activeRevengeArc = RevengeArcEngine.createMatch(
                        challenger = challenger,
                        defender = defender,
                        challengerBall = cBall,
                        defenderBall = dBall
                    )
                },
                onDismiss = { showH2HDialog = false }
            )
        }

        activeRevengeArc?.let { arc ->
            val heat = remember(arc.challenger, arc.defender, state.activeTournament, state.history) {
                RivalryHeatCalculator.compute(
                    playerAName = arc.challenger,
                    playerBName = arc.defender,
                    activeTournament = state.activeTournament,
                    history = state.history
                )
            }
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { activeRevengeArc = null },
                properties = androidx.compose.ui.window.DialogProperties(
                    usePlatformDefaultWidth = false,
                    decorFitsSystemWindows = true
                )
            ) {
                RevengeArcScreen(
                    match = arc,
                    heat = heat,
                    onUpdateMatch = { updated ->
                        activeRevengeArc = updated
                        viewModel.saveRevengeArcMatch(updated)
                    },
                    onCommitResult = { finished ->
                        activeRevengeArc = finished
                        viewModel.saveRevengeArcMatch(finished)
                    },
                    onRematch = {
                        val next = RevengeArcEngine.createMatch(
                            challenger = arc.defender,
                            defender = arc.challenger,
                            challengerBall = arc.defenderBall,
                            defenderBall = arc.challengerBall
                        )
                        activeRevengeArc = next
                    },
                    onClose = { activeRevengeArc = null }
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PoolBottomNavBar(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onLongPressPlay: () -> Unit,
    onLongPressRanks: () -> Unit
) {
    val c = PoolTheme.colors
    val activeColor = c.accent
    val pillColor = c.navIndicator

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(c.chromeSurface)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        HorizontalDivider(thickness = 1.dp, color = c.hairline)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            AppTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val icon = when (tab) {
                    AppTab.PLAY -> Icons.Outlined.SportsEsports
                    AppTab.BRACKET -> Icons.Outlined.EmojiEvents
                    AppTab.LEADERBOARD -> Icons.Outlined.Leaderboard
                    AppTab.ACHIEVEMENTS -> Icons.Outlined.WorkspacePremium
                }
                val tint by animateColorAsState(
                    targetValue = if (selected) activeColor else c.textMuted,
                    animationSpec = tween(180),
                    label = "navTint"
                )
                val bg by animateColorAsState(
                    targetValue = if (selected) pillColor else Color.Transparent,
                    animationSpec = tween(180),
                    label = "navPill"
                )
                val interactionSource = remember { MutableInteractionSource() }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(bg)
                        .animateContentSize(tween(180))
                        .combinedClickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = { onSelectTab(tab) },
                            onLongClick = {
                                when (tab) {
                                    AppTab.PLAY -> onLongPressPlay()
                                    AppTab.LEADERBOARD -> onLongPressRanks()
                                    else -> Unit
                                }
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = when (tab) {
                                AppTab.ACHIEVEMENTS -> "AWARDS"
                                AppTab.LEADERBOARD -> "RANKS"
                                else -> tab.label.uppercase(Locale.getDefault())
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                letterSpacing = 0.3.sp
                            ),
                            color = tint,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
