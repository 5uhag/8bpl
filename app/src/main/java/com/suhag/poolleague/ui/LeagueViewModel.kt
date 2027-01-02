package com.suhag.poolleague.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.suhag.poolleague.BuildConfig
import com.suhag.poolleague.data.AchievementUnlock
import com.suhag.poolleague.data.AchievementsEngine
import com.suhag.poolleague.data.AggregatedHistoryRow
import com.suhag.poolleague.data.AllTimePlayer
import com.suhag.poolleague.data.AppData
import com.suhag.poolleague.data.AppTab
import com.suhag.poolleague.data.CloudResult
import com.suhag.poolleague.data.CloudSyncConfig
import com.suhag.poolleague.data.CloudSyncRepository
import com.suhag.poolleague.data.CloudSyncUiState
import com.suhag.poolleague.data.EarnedAwards
import com.suhag.poolleague.data.JackpotEngine
import com.suhag.poolleague.data.JackpotGameState
import com.suhag.poolleague.data.JackpotPlayerStats
import com.suhag.poolleague.data.LeagueStorage
import com.suhag.poolleague.data.ManualAchievementAward
import com.suhag.poolleague.data.PlayerChemistry
import com.suhag.poolleague.data.PlayoffBracket
import com.suhag.poolleague.data.RevengeArcEngine
import com.suhag.poolleague.data.RevengeArcMatch
import com.suhag.poolleague.data.RevengeArcStatus
import com.suhag.poolleague.data.RosterPlayer
import com.suhag.poolleague.data.RoundMatch
import com.suhag.poolleague.data.SetupDraft
import com.suhag.poolleague.data.StandingRow
import com.suhag.poolleague.data.SyncManager
import com.suhag.poolleague.data.SyncUiState
import com.suhag.poolleague.data.TamperLockSettings
import com.suhag.poolleague.data.TemporaryProfileTag
import com.suhag.poolleague.data.ThemeMode
import com.suhag.poolleague.data.TournamentEngine
import com.suhag.poolleague.data.TournamentSnapshot
import com.suhag.poolleague.data.TournamentState
import com.suhag.poolleague.data.ViewerPredictions
import com.suhag.poolleague.ui.util.UpdateCheckResult
import com.suhag.poolleague.ui.util.UpdateChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class LeagueUiState(
    val selectedTab: AppTab = AppTab.PLAY,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val setupDraft: SetupDraft = SetupDraft(),
    val activeTournament: TournamentState? = null,
    val standings: List<StandingRow> = emptyList(),
    val leaderboard: List<AllTimePlayer> = emptyList(),
    val history: List<TournamentSnapshot> = emptyList(),
    val earnedAwardsByPlayer: Map<String, EarnedAwards> = emptyMap(),
    val streaksByPlayerId: Map<String, Int> = emptyMap(),
    val chemistryByPlayerId: Map<String, PlayerChemistry> = emptyMap(),
    val allTimeHistoryRows: List<AggregatedHistoryRow> = emptyList(),
    val manualAchievements: List<ManualAchievementAward> = emptyList(),
    val achievementUnlocks: Map<String, List<AchievementUnlock>> = emptyMap(),
    val roster: List<RosterPlayer> = emptyList(),
    val overseasByKey: Map<String, Boolean> = emptyMap(),
    val tamperLock: TamperLockSettings = TamperLockSettings(),
    val hasSeenOnboarding: Boolean = false,
    val viewerPredictions: Map<String, ViewerPredictions> = emptyMap(),
    val jackpotStats: Map<String, JackpotPlayerStats> = emptyMap(),
    val revengeArcMatches: List<RevengeArcMatch> = emptyList(),
    val temporaryProfileTags: List<TemporaryProfileTag> = emptyList(),
    val pendingExpenseSnapshotId: String? = null,
    val availableUpdate: UpdateCheckResult.UpdateAvailable? = null,
    val isCheckingUpdate: Boolean = false
)

data class UiMessage(
    val text: String,
    val actionLabel: String? = null,
    val durationMs: Long? = null,
    val onAction: (() -> Unit)? = null
)

class LeagueViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = LeagueStorage(application.applicationContext)
    private val cloudRepo = CloudSyncRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<LeagueUiState> = _uiState.asStateFlow()

    private val _cloudState = MutableStateFlow(loadInitialCloudState())
    val cloudState: StateFlow<CloudSyncUiState> = _cloudState.asStateFlow()

    private val _messages = MutableSharedFlow<UiMessage>(extraBufferCapacity = 8)
    val messages: SharedFlow<UiMessage> = _messages.asSharedFlow()

    private var lastDeletedHistory: TournamentSnapshot? = null
    private var lastDeletedLeaderboardBackup: List<AllTimePlayer>? = null
    private var lastRecordedJackpotRackId: String? = null
    private var preLastJackpotStats: Map<String, JackpotPlayerStats>? = null
    private var viewerPollJob: Job? = null

    private val syncManager = SyncManager(
        scope = viewModelScope,
        getLocalData = {
            val s = _uiState.value
            AppData(
                schemaVersion = 1,
                themeMode = s.themeMode,
                setupDraft = s.setupDraft,
                activeTournament = s.activeTournament,
                leaderboard = s.leaderboard,
                history = s.history,
                manualAchievements = s.manualAchievements,
                roster = s.roster.map { it.copy(careerBgImagePath = null) },
                hostOnlyEdit = syncState.value.hostOnlyEdit,
                tamperLock = s.tamperLock,
                hasSeenOnboarding = s.hasSeenOnboarding,
                viewerPredictions = emptyMap(), // Never push viewer-local predictions
                jackpotStats = s.jackpotStats,
                revengeArcMatches = s.revengeArcMatches,
                temporaryProfileTags = s.temporaryProfileTags
            )
        },
        onDataReconciled = { merged, message, notifyUser ->
            val fixedActive = merged.activeTournament?.let { TournamentEngine.ensureBreakers(it) }
            val standings = fixedActive?.let {
                TournamentEngine.computeStandings(it.players, it.rounds, it.tiebreakerMatches)
            } ?: emptyList()
            updateAndPersist { state ->
                val localBgPathByKey = state.roster.associate { it.name.trim().lowercase() to it.careerBgImagePath }
                val mergedRoster = merged.roster.map { rp ->
                    val k = rp.name.trim().lowercase()
                    rp.copy(careerBgImagePath = localBgPathByKey[k])
                }
                state.copy(
                    activeTournament = fixedActive,
                    standings = standings,
                    leaderboard = TournamentEngine.sortLeaderboard(merged.leaderboard),
                    history = merged.history.sortedByDescending { it.dateMillis },
                    manualAchievements = merged.manualAchievements,
                    roster = mergedRoster,
                    jackpotStats = merged.jackpotStats,
                    revengeArcMatches = merged.revengeArcMatches,
                    temporaryProfileTags = merged.temporaryProfileTags,
                    // Strictly preserve device-local state
                    tamperLock = state.tamperLock,
                    hasSeenOnboarding = state.hasSeenOnboarding,
                    viewerPredictions = state.viewerPredictions
                )
            }
            if (notifyUser) notify(message)
        }
    )

    val syncState: StateFlow<SyncUiState> = syncManager.state

    init {
        // ViewModel-scoped 2.0s auto-poll loop survives tab switches AND detects host toggling READ-ONLY live
        viewModelScope.launch {
            syncState.collect { st ->
                if (st.role == com.suhag.poolleague.data.SyncRole.CLIENT && st.hostIp.isNotBlank()) {
                    if (viewerPollJob == null || viewerPollJob?.isActive != true) {
                        viewerPollJob = viewModelScope.launch(Dispatchers.IO) {
                            while (isActive) {
                                delay(2000L)
                                val cur = syncState.value
                                if (cur.role != com.suhag.poolleague.data.SyncRole.CLIENT || cur.hostIp.isBlank()) break
                                if (!cur.isSyncing) {
                                    syncManager.pollHostStateOnce()
                                }
                            }
                        }
                    }
                } else {
                    viewerPollJob?.cancel()
                    viewerPollJob = null
                }
            }
        }
    }

    fun startHostSync() = syncManager.startHosting()

    fun setHostOnlyEditMode(enabled: Boolean) {
        syncManager.setHostOnlyEdit(enabled)
        notify(if (enabled) "Host-only edit mode enabled" else "Host-only edit mode disabled")
    }

    fun joinSyncSession(pin: String, manualHostIp: String = "") = syncManager.joinSession(pin, manualHostIp)

    fun syncAllData() {
        val st = syncState.value
        syncManager.syncNow()
        if (st.role == com.suhag.poolleague.data.SyncRole.HOST) {
            notify(
                if (st.connectedPeers > 0) "Ready — tap Sync on peer phone to pull/push."
                else "Hosting on PIN ${st.pin}. Share PIN with the other phone."
            )
        }
    }

    fun stopSync() = syncManager.stop()

    override fun onCleared() {
        super.onCleared()
        viewerPollJob?.cancel()
        viewerPollJob = null
        syncManager.stop()
    }

    private fun loadInitialState(): LeagueUiState {
        // Synchronous load of tiny local JSON (<2ms) so launch has zero flash or loading screen.
        val data = storage.loadSync()
        val active = data.activeTournament?.let { TournamentEngine.ensureBreakers(it) }
        val standings = active?.let {
            TournamentEngine.computeStandings(it.players, it.rounds, it.tiebreakerMatches)
        } ?: emptyList()
        // Auto-recompute finalPlacements from real saved playoff brackets on app load
        val normalizedHistory = data.history
            .map { TournamentEngine.normalizeSnapshot(it) }
            .sortedByDescending { it.dateMillis }
        val awards = TournamentEngine.computeEarnedAwards(normalizedHistory)
        val sortedLeaderboard = TournamentEngine.sortLeaderboard(
            data.leaderboard.map { p ->
                p.copy(trophies = awards[p.name.trim().lowercase()]?.goldCount ?: 0)
            },
            awards
        )
        val streaks = active?.let { TournamentEngine.computeCurrentStreaks(it.players, it.rounds) } ?: emptyMap()
        val chem = active?.let { TournamentEngine.computePlayerChemistry(it.players, it.rounds) } ?: emptyMap()
        val allTimeRows = TournamentEngine.aggregateAllTimeFromHistory(normalizedHistory)
        val seededRoster = if (data.roster.isNotEmpty()) {
            data.roster.sortedBy { it.name.lowercase() }
        } else {
            val map = linkedMapOf<String, RosterPlayer>()
            active?.players?.forEach { p ->
                val k = p.name.trim().lowercase()
                if (k.isNotEmpty()) map.putIfAbsent(k, RosterPlayer(name = p.name.trim(), isOverseas = p.isOverseas))
            }
            normalizedHistory.forEach { snap ->
                snap.players.forEach { p ->
                    val k = p.name.trim().lowercase()
                    if (k.isNotEmpty()) map.putIfAbsent(k, RosterPlayer(name = p.name.trim(), isOverseas = p.isOverseas))
                }
            }
            data.leaderboard.forEach { p ->
                val k = p.name.trim().lowercase()
                if (k.isNotEmpty()) map.putIfAbsent(k, RosterPlayer(name = p.name.trim(), isOverseas = false))
            }
            map.values.sortedBy { it.name.lowercase() }
        }
        val overseasMap = buildOverseasMap(seededRoster, active, normalizedHistory)
        val unlocks = AchievementsEngine.computeUnlocks(
            normalizedHistory,
            active,
            data.manualAchievements,
            data.jackpotStats
        )
        return LeagueUiState(
            selectedTab = AppTab.PLAY,
            themeMode = data.themeMode,
            setupDraft = data.setupDraft,
            activeTournament = active,
            standings = standings,
            leaderboard = sortedLeaderboard,
            history = normalizedHistory,
            earnedAwardsByPlayer = awards,
            streaksByPlayerId = streaks,
            chemistryByPlayerId = chem,
            allTimeHistoryRows = allTimeRows,
            manualAchievements = data.manualAchievements,
            achievementUnlocks = unlocks,
            roster = seededRoster,
            overseasByKey = overseasMap,
            tamperLock = data.tamperLock,
            hasSeenOnboarding = data.hasSeenOnboarding,
            viewerPredictions = data.viewerPredictions,
            jackpotStats = data.jackpotStats,
            revengeArcMatches = data.revengeArcMatches,
            temporaryProfileTags = data.temporaryProfileTags.filter { it.isActive() }
        )
    }

    private fun buildOverseasMap(
        roster: List<RosterPlayer>,
        active: TournamentState?,
        history: List<TournamentSnapshot>
    ): Map<String, Boolean> {
        val out = mutableMapOf<String, Boolean>()
        history.forEach { snap ->
            snap.players.forEach { p ->
                val k = p.name.trim().lowercase()
                if (k.isNotEmpty() && p.isOverseas) out[k] = true
            }
        }
        active?.players?.forEach { p ->
            val k = p.name.trim().lowercase()
            if (k.isNotEmpty()) out[k] = p.isOverseas
        }
        // Master roster is the authoritative source of truth for current status
        roster.forEach { rp ->
            val k = rp.name.trim().lowercase()
            if (k.isNotEmpty()) out[k] = rp.isOverseas
        }
        return out
    }

    private fun persistAsync(state: LeagueUiState) {
        val snapshot = AppData(
            schemaVersion = 1,
            themeMode = state.themeMode,
            setupDraft = state.setupDraft,
            activeTournament = state.activeTournament,
            leaderboard = state.leaderboard,
            history = state.history,
            manualAchievements = state.manualAchievements,
            roster = state.roster,
            hostOnlyEdit = syncState.value.hostOnlyEdit,
            tamperLock = state.tamperLock,
            hasSeenOnboarding = state.hasSeenOnboarding,
            viewerPredictions = state.viewerPredictions,
            jackpotStats = state.jackpotStats,
            revengeArcMatches = state.revengeArcMatches,
            temporaryProfileTags = state.temporaryProfileTags
        )
        viewModelScope.launch(Dispatchers.IO) {
            storage.saveBlocking(snapshot)
        }
    }

    private fun updateAndPersist(transform: (LeagueUiState) -> LeagueUiState) {
        _uiState.update { current ->
            var next = transform(current)
            if (next.history !== current.history || next.leaderboard !== current.leaderboard) {
                val awards = TournamentEngine.computeEarnedAwards(next.history)
                val syncedLeaderboard = TournamentEngine.sortLeaderboard(
                    next.leaderboard.map { p ->
                        p.copy(trophies = awards[p.name.trim().lowercase()]?.goldCount ?: 0)
                    },
                    awards
                )
                val allTimeRows = TournamentEngine.aggregateAllTimeFromHistory(next.history)
                next = next.copy(
                    earnedAwardsByPlayer = awards,
                    leaderboard = syncedLeaderboard,
                    allTimeHistoryRows = allTimeRows
                )
            }
            if (next.activeTournament !== current.activeTournament) {
                val act = next.activeTournament
                next = next.copy(
                    streaksByPlayerId = act?.let { TournamentEngine.computeCurrentStreaks(it.players, it.rounds) } ?: emptyMap(),
                    chemistryByPlayerId = act?.let { TournamentEngine.computePlayerChemistry(it.players, it.rounds) } ?: emptyMap()
                )
            }
            if (next.history !== current.history ||
                next.activeTournament !== current.activeTournament ||
                next.manualAchievements !== current.manualAchievements ||
                next.jackpotStats !== current.jackpotStats
            ) {
                next = next.copy(
                    achievementUnlocks = AchievementsEngine.computeUnlocks(
                        history = next.history,
                        activeTournament = next.activeTournament,
                        manualAchievements = next.manualAchievements,
                        jackpotStats = next.jackpotStats
                    )
                )
            }
            if (next.roster !== current.roster ||
                next.activeTournament !== current.activeTournament ||
                next.history !== current.history
            ) {
                next = next.copy(
                    overseasByKey = buildOverseasMap(next.roster, next.activeTournament, next.history)
                )
            }
            persistAsync(next)
            next
        }
    }

    private fun notify(
        msg: String,
        actionLabel: String? = null,
        durationMs: Long? = null,
        onAction: (() -> Unit)? = null
    ) {
        _messages.tryEmit(
            UiMessage(
                text = msg,
                actionLabel = actionLabel,
                durationMs = durationMs,
                onAction = onAction
            )
        )
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleTheme() {
        updateAndPersist { state ->
            val next = if (state.themeMode == ThemeMode.DARK) ThemeMode.LIGHT else ThemeMode.DARK
            state.copy(themeMode = next)
        }
    }

    // ---- Setup Draft ----

    fun updateDraftPlayerName(index: Int, name: String) {
        updateAndPersist { state ->
            val names = state.setupDraft.playerNames.toMutableList()
            if (index in names.indices) {
                names[index] = name
            }
            state.copy(setupDraft = state.setupDraft.copy(playerNames = names))
        }
    }

    fun updateDraftPlayerBall(index: Int, ballNumber: Int) {
        updateAndPersist { state ->
            val names = state.setupDraft.playerNames
            if (index !in names.indices) return@updateAndPersist state
            val balls = MutableList<Int?>(names.size) { state.setupDraft.playerBalls.getOrNull(it) }
            // Ensure no duplicate ball picks in draft
            if (balls.indices.any { it != index && balls[it] == ballNumber }) return@updateAndPersist state
            val champName = TournamentEngine.defendingChampionName(state.history)
            val isChamp = champName != null && names[index].trim().equals(champName, ignoreCase = true)
            if (ballNumber == 8 && !isChamp) return@updateAndPersist state
            balls[index] = ballNumber
            state.copy(setupDraft = state.setupDraft.copy(playerBalls = balls))
        }
    }

    fun addDraftPlayer() {
        updateAndPersist { state ->
            val cur = state.setupDraft.playerNames
            if (cur.size >= 6) return@updateAndPersist state
            val newSize = cur.size + 1
            val defaultRounds = TournamentEngine.defaultRoundsForPlayerCount(newSize)
            val curBalls = MutableList<Int?>(cur.size) { state.setupDraft.playerBalls.getOrNull(it) } + null
            state.copy(
                setupDraft = state.setupDraft.copy(
                    playerNames = cur + "",
                    playerBalls = curBalls,
                    roundCount = defaultRounds
                )
            )
        }
    }

    fun removeDraftPlayer(index: Int) {
        updateAndPersist { state ->
            val cur = state.setupDraft.playerNames
            if (cur.size <= 4 || index !in cur.indices) return@updateAndPersist state
            val updated = cur.toMutableList().apply { removeAt(index) }
            val updatedBalls = MutableList<Int?>(cur.size) { state.setupDraft.playerBalls.getOrNull(it) }
                .apply { removeAt(index) }
            val defaultRounds = TournamentEngine.defaultRoundsForPlayerCount(updated.size)
            state.copy(
                setupDraft = state.setupDraft.copy(
                    playerNames = updated,
                    playerBalls = updatedBalls,
                    roundCount = defaultRounds
                )
            )
        }
    }

    fun setDraftPlayerCount(count: Int) {
        val target = count.coerceIn(4, 6)
        updateAndPersist { state ->
            val cur = state.setupDraft.playerNames.toMutableList()
            val balls = MutableList<Int?>(cur.size) { state.setupDraft.playerBalls.getOrNull(it) }
            while (cur.size < target) {
                cur += ""
                balls += null
            }
            while (cur.size > target) {
                cur.removeAt(cur.lastIndex)
                balls.removeAt(balls.lastIndex)
            }
            state.copy(
                setupDraft = state.setupDraft.copy(
                    playerNames = cur,
                    playerBalls = balls,
                    roundCount = TournamentEngine.defaultRoundsForPlayerCount(target)
                )
            )
        }
    }

    fun updateDraftRoundCount(count: Int) {
        updateAndPersist { state ->
            state.copy(setupDraft = state.setupDraft.copy(roundCount = count.coerceIn(1, 50)))
        }
    }

    fun updateDraftPrize(value: String) {
        updateAndPersist { state ->
            state.copy(setupDraft = state.setupDraft.copy(prizeAmount = value))
        }
    }

    fun startTournament() {
        val draft = _uiState.value.setupDraft
        val names = draft.playerNames.mapIndexed { idx, raw ->
            raw.trim().ifBlank { "Player ${idx + 1}" }
        }
        val uniqueCheck = names.map { it.lowercase() }.toSet()
        if (uniqueCheck.size != names.size) {
            notify("Use unique names for each player.")
            return
        }
        val prize = draft.prizeAmount.trim().toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
        val champName = TournamentEngine.defendingChampionName(_uiState.value.history)
        val tournament = TournamentEngine.createTournament(
            playerNames = names,
            roundCount = draft.roundCount,
            prizeAmount = prize,
            ballNumbers = draft.playerBalls,
            defendingChampion = champName,
            overseasByKey = _uiState.value.overseasByKey
        )
        val standings = TournamentEngine.computeStandings(tournament.players, tournament.rounds)
        updateAndPersist { state ->
            state.copy(
                setupDraft = state.setupDraft.copy(
                    playerNames = names,
                    playerBalls = tournament.players.map { it.ballNumber }
                ),
                activeTournament = tournament,
                standings = standings,
                selectedTab = AppTab.PLAY
            )
        }
        notify("Tournament started (${names.size} players, ${tournament.rounds.size} rounds)")
    }

    fun notifyPlayLocked() {
        notify(
            if (syncState.value.isReadOnlyViewer) "Read-only viewer mode — host controls scoring"
            else "Play screen is locked — long-press the bottom PLAY tab to unlock"
        )
    }

    private fun isPlayEditBlocked(showMessage: Boolean = true): Boolean {
        val blocked = syncState.value.isReadOnlyViewer || _uiState.value.tamperLock.playLocked
        if (blocked && showMessage) notifyPlayLocked()
        return blocked
    }

    fun updateTournamentTitle(title: String) {
        if (isPlayEditBlocked()) return
        updateActive { t -> t.copy(title = title.trim().ifBlank { TournamentEngine.defaultTitle(t.players.size, t.createdAtMillis) }) }
    }

    fun updateActivePrizePool(champPrize: Double, runnerUpPrize: Double = 0.0) {
        if (isPlayEditBlocked()) return
        updateActive { t ->
            t.copy(
                prizeAmount = champPrize.coerceAtLeast(0.0),
                runnerUpPrize = runnerUpPrize.coerceAtLeast(0.0)
            )
        }
    }

    // ---- League Rounds ----

    private fun updateActive(
        keepPlayoffsIfValid: Boolean = true,
        transform: (TournamentState) -> TournamentState
    ) {
        updateAndPersist { state ->
            val current = state.activeTournament ?: return@updateAndPersist state
            val updated = transform(current)
            val newStandings = TournamentEngine.computeStandings(updated.players, updated.rounds, updated.tiebreakerMatches)
            val adjusted = if (!keepPlayoffsIfValid) updated.copy(playoffs = null) else updated
            state.copy(activeTournament = adjusted, standings = newStandings)
        }
    }

    fun recordRoundWinner(roundId: String, winnerTeam: Int?) {
        if (isPlayEditBlocked()) return
        val prevRound = _uiState.value.activeTournament?.rounds?.firstOrNull { it.id == roundId } ?: return
        val previousWinner = prevRound.winnerTeam
        val newWinner = if (previousWinner == winnerTeam) null else winnerTeam

        updateActive { t ->
            val rounds = t.rounds.map { r ->
                if (r.id == roundId) r.copy(winnerTeam = newWinner) else r
            }
            t.copy(rounds = rounds)
        }
        val msgText = if (newWinner != null) {
            "Round ${prevRound.roundNumber} winner recorded"
        } else {
            "Round ${prevRound.roundNumber} result cleared"
        }
        notify(
            msg = msgText,
            actionLabel = "UNDO",
            durationMs = 4000L,
            onAction = { restoreRoundWinner(roundId, previousWinner) }
        )
    }

    private fun restoreRoundWinner(roundId: String, winnerTeam: Int?) {
        if (isPlayEditBlocked()) return
        updateActive { t ->
            val rounds = t.rounds.map { r ->
                if (r.id == roundId) r.copy(winnerTeam = winnerTeam) else r
            }
            t.copy(rounds = rounds)
        }
    }

    fun updateRound(updatedRound: RoundMatch) {
        if (isPlayEditBlocked()) return
        updateActive { t ->
            val rounds = t.rounds.map { if (it.id == updatedRound.id) updatedRound else it }
            TournamentEngine.ensureBreakers(t.copy(rounds = rounds))
        }
        notify("Round ${updatedRound.roundNumber} updated")
    }

    // ---- Jackpot Mode Stats ----

    fun recordJackpotRack(state: JackpotGameState) {
        if (!state.isComplete || state.rackId == lastRecordedJackpotRackId) return
        lastRecordedJackpotRackId = state.rackId
        preLastJackpotStats = _uiState.value.jackpotStats
        updateAndPersist { cur ->
            cur.copy(jackpotStats = JackpotEngine.mergeCompletedRackStats(cur.jackpotStats, state))
        }
    }

    fun revertLastJackpotRack(rackId: String) {
        if (rackId != lastRecordedJackpotRackId) return
        val snapshot = preLastJackpotStats ?: return
        lastRecordedJackpotRackId = null
        preLastJackpotStats = null
        updateAndPersist { cur ->
            cur.copy(jackpotStats = snapshot)
        }
    }

    // ---- Revenge Arc (Best-of-3 Grudge Matches) ----

    fun saveRevengeArcMatch(match: RevengeArcMatch) {
        updateAndPersist { cur ->
            val updatedList = (listOf(match) + cur.revengeArcMatches.filterNot { it.id == match.id })
                .sortedByDescending { it.createdAtMillis }
            val updatedTags = if (match.status != RevengeArcStatus.ACTIVE && match.winner != null) {
                RevengeArcEngine.applyOutcomeTags(cur.temporaryProfileTags, match)
            } else {
                cur.temporaryProfileTags.filter { it.isActive() }
            }
            cur.copy(
                revengeArcMatches = updatedList,
                temporaryProfileTags = updatedTags
            )
        }
        if (match.status == RevengeArcStatus.COMPLETED && match.winner != null) {
            notify("Revenge Arc complete! ${match.winner} claims the title.")
        } else if (match.status == RevengeArcStatus.FORFEITED && match.winner != null) {
            notify("Forfeit logged! ${match.winner} wins by default.")
        }

        // Best-effort background push when Host Write Key is configured (never blocks offline play)
        val cfg = _cloudState.value.config
        if (cfg.canWrite) {
            viewModelScope.launch {
                val res = cloudRepo.upsertRevengeArc(cfg.workerUrl, cfg.leagueCode, cfg.adminWriteKey, match)
                if (res is CloudResult.Error && res.isOffline) {
                    _cloudState.update { it.copy(statusText = CloudSyncUiState.STATUS_OFFLINE_LOCAL) }
                } else if (res is CloudResult.Error) {
                    _cloudState.update { it.copy(errorText = res.message) }
                }
            }
        }
    }

    // ---- Optional Cloudflare Workers + D1 Cloud Sync ----

    private fun loadInitialCloudState(): CloudSyncUiState {
        val cfg = cloudRepo.loadConfig()
        val initialStatus = when {
            !cfg.isConfigured -> CloudSyncUiState.STATUS_OFFLINE_LOCAL
            cfg.canWrite -> "CLOUD READY"
            else -> CloudSyncUiState.STATUS_READ_ONLY
        }
        return CloudSyncUiState(config = cfg, statusText = initialStatus)
    }

    fun saveCloudConfig(workerUrl: String, leagueCode: String, adminWriteKey: String) {
        val saved = cloudRepo.saveConfig(
            CloudSyncConfig(
                workerUrl = workerUrl,
                leagueCode = leagueCode,
                adminWriteKey = adminWriteKey
            )
        )
        val status = when {
            !saved.isConfigured -> CloudSyncUiState.STATUS_OFFLINE_LOCAL
            saved.canWrite -> "CLOUD READY"
            else -> CloudSyncUiState.STATUS_READ_ONLY
        }
        _cloudState.update {
            it.copy(config = saved, statusText = status, errorText = null)
        }
        notify(
            when {
                !saved.isConfigured -> "Cloud sync cleared — running locally"
                saved.canWrite -> "Cloud sync saved (Host read/write)"
                else -> "Cloud sync saved (Read-only mode)"
            }
        )
    }

    fun pushToCloud() {
        val cfg = _cloudState.value.config
        if (!cfg.isConfigured) {
            _cloudState.update { it.copy(statusText = CloudSyncUiState.STATUS_OFFLINE_LOCAL, errorText = "Set Worker URL & League Code first") }
            return
        }
        if (!cfg.canWrite) {
            _cloudState.update { it.copy(statusText = CloudSyncUiState.STATUS_READ_ONLY, errorText = "Host Write Key required to push") }
            return
        }
        _cloudState.update { it.copy(isBusy = true, errorText = null, statusText = "PUSHING…") }
        val payload = buildExportJson()
        viewModelScope.launch {
            when (val res = cloudRepo.pushSnapshot(cfg.workerUrl, cfg.leagueCode, cfg.adminWriteKey, payload)) {
                is CloudResult.Success -> {
                    val verLabel = res.version?.let { "CLOUD SYNCED • v$it" } ?: "CLOUD SYNCED"
                    _cloudState.update {
                        it.copy(
                            isBusy = false,
                            statusText = verLabel,
                            errorText = null,
                            lastSyncedVersion = res.version ?: it.lastSyncedVersion,
                            lastSyncedMillis = System.currentTimeMillis()
                        )
                    }
                    notify(verLabel)
                }
                is CloudResult.Error -> {
                    _cloudState.update {
                        it.copy(
                            isBusy = false,
                            statusText = if (res.isOffline) CloudSyncUiState.STATUS_OFFLINE_LOCAL else "PUSH FAILED",
                            errorText = if (res.isOffline) null else res.message
                        )
                    }
                    notify(if (res.isOffline) "Offline — saved locally" else res.message)
                }
            }
        }
    }

    fun pullFromCloud() {
        val cfg = _cloudState.value.config
        if (!cfg.isConfigured) {
            _cloudState.update { it.copy(statusText = CloudSyncUiState.STATUS_OFFLINE_LOCAL, errorText = "Set Worker URL & League Code first") }
            return
        }
        _cloudState.update { it.copy(isBusy = true, errorText = null, statusText = "PULLING…") }
        viewModelScope.launch {
            val snapRes = cloudRepo.pullSnapshot(cfg.workerUrl, cfg.leagueCode)
            when (snapRes) {
                is CloudResult.Success -> {
                    importBackupJson(snapRes.value)
                    val revengeRes = cloudRepo.fetchRevengeArcs(cfg.workerUrl, cfg.leagueCode)
                    if (revengeRes is CloudResult.Success && revengeRes.value.isNotEmpty()) {
                        mergeCloudRevengeArcs(revengeRes.value)
                    }
                    val verLabel = when {
                        snapRes.version != null -> "CLOUD SYNCED • v${snapRes.version}"
                        !cfg.canWrite -> CloudSyncUiState.STATUS_READ_ONLY
                        else -> "CLOUD SYNCED"
                    }
                    _cloudState.update {
                        it.copy(
                            isBusy = false,
                            statusText = verLabel,
                            errorText = null,
                            lastSyncedVersion = snapRes.version ?: it.lastSyncedVersion,
                            lastSyncedMillis = System.currentTimeMillis()
                        )
                    }
                }
                is CloudResult.Error -> {
                    _cloudState.update {
                        it.copy(
                            isBusy = false,
                            statusText = if (snapRes.isOffline) CloudSyncUiState.STATUS_OFFLINE_LOCAL else "PULL FAILED",
                            errorText = if (snapRes.isOffline) null else snapRes.message
                        )
                    }
                    notify(if (snapRes.isOffline) "Offline — using local data" else snapRes.message)
                }
            }
        }
    }

    private fun mergeCloudRevengeArcs(remoteArcs: List<RevengeArcMatch>) {
        val nowMs = System.currentTimeMillis()
        updateAndPersist { state ->
            val mergedMap = linkedMapOf<String, RevengeArcMatch>()
            (state.revengeArcMatches + remoteArcs).forEach { m ->
                val existing = mergedMap[m.id]
                if (existing == null || (m.completedAtMillis ?: 0L) >= (existing.completedAtMillis ?: 0L)) {
                    mergedMap[m.id] = m
                }
            }
            val mergedList = mergedMap.values.sortedByDescending { it.createdAtMillis }
            var mergedTags = state.temporaryProfileTags.filter { it.isActive(nowMs) }
            mergedList
                .filter { it.status != RevengeArcStatus.ACTIVE && it.winner != null }
                .sortedBy { it.completedAtMillis ?: it.createdAtMillis }
                .forEach { finished ->
                    val completedAt = finished.completedAtMillis ?: nowMs
                    if (completedAt + RevengeArcEngine.ROAST_DURATION_MILLIS > nowMs) {
                        mergedTags = RevengeArcEngine.applyOutcomeTags(mergedTags, finished, nowMillis = completedAt)
                            .filter { it.isActive(nowMs) }
                    }
                }
            state.copy(
                revengeArcMatches = mergedList,
                temporaryProfileTags = mergedTags
            )
        }
    }

    // ---- Manual Achievements (Multi-select: 1 player, BOTH, or multiple) ----

    fun setManualAchievementPlayers(achievementId: String, selectedNames: List<String>) {
        val def = AchievementsEngine.DEF_BY_ID[achievementId] ?: return
        val cleanByKey = linkedMapOf<String, String>()
        selectedNames.forEach { raw ->
            val clean = raw.trim()
            val key = clean.lowercase()
            if (key.isNotEmpty()) cleanByKey[key] = clean
        }
        val now = System.currentTimeMillis()
        updateAndPersist { state ->
            val retained = state.manualAchievements.filterNot { it.achievementId == achievementId }
            val existingByKey = state.manualAchievements
                .filter { it.achievementId == achievementId }
                .associateBy { it.playerKey }
            val updated = cleanByKey.map { (key, displayName) ->
                existingByKey[key]?.copy(playerName = displayName)
                    ?: ManualAchievementAward(
                        achievementId = achievementId,
                        playerKey = key,
                        playerName = displayName,
                        awardedAtMillis = now
                    )
            }
            state.copy(manualAchievements = (updated + retained).sortedByDescending { it.awardedAtMillis })
        }
        val msg = if (cleanByKey.isEmpty()) {
            "Cleared ${def.title}"
        } else {
            "Awarded ${def.title} (${cleanByKey.size})"
        }
        notify(msg)
    }

    /**
     * Quick Rematch: clones the exact same players, round count, and prize pool into a brand-new league
     * with reset scores and freshly shuffled pairs / idle rotation / breakers.
     */
    fun startRematch() {
        if (isPlayEditBlocked()) return
        val current = _uiState.value.activeTournament ?: return
        val names = current.players.map { it.name }
        val roundCount = current.rounds.size
        val prize = current.prizeAmount

        // Ensure completed tournament snapshot is safely in History before resetting
        val saveSnapshot = current.playoffs?.isComplete == true && current.archivedHistoryId == null
        val champAfter = if (saveSnapshot) {
            current.playoffs?.championId?.let { cid -> current.players.firstOrNull { it.id == cid }?.name }
        } else {
            TournamentEngine.defendingChampionName(_uiState.value.history)
        }
        val fresh = TournamentEngine.createTournament(
            playerNames = names,
            roundCount = roundCount,
            prizeAmount = prize,
            ballNumbers = current.players.map { it.ballNumber },
            defendingChampion = champAfter,
            overseasByKey = _uiState.value.overseasByKey
        )
        val freshStandings = TournamentEngine.computeStandings(fresh.players, fresh.rounds)

        updateAndPersist { state ->
            val updatedHistory = if (saveSnapshot) {
                val snap = TournamentEngine.createSnapshot(current, isArchivedEarly = false)
                (listOf(snap) + state.history.filterNot { it.id == snap.id }).sortedByDescending { it.dateMillis }
            } else {
                state.history
            }
            state.copy(
                history = updatedHistory,
                activeTournament = fresh,
                standings = freshStandings,
                setupDraft = state.setupDraft.copy(playerNames = names, roundCount = roundCount),
                selectedTab = AppTab.PLAY
            )
        }
        notify("Rematch started with fresh shuffles & breakers")
    }

    // ---- In-App Update Checker ----

    fun checkForUpdates() {
        if (_uiState.value.isCheckingUpdate) return
        _uiState.update { it.copy(isCheckingUpdate = true) }
        viewModelScope.launch {
            val result = UpdateChecker.checkLatestRelease(BuildConfig.VERSION_NAME)
            _uiState.update { it.copy(isCheckingUpdate = false) }
            when (result) {
                is UpdateCheckResult.UpdateAvailable -> {
                    _uiState.update { it.copy(availableUpdate = result) }
                }
                is UpdateCheckResult.UpToDate -> {
                    notify("8BPL v${result.currentVersion} is up to date")
                }
                is UpdateCheckResult.Failed -> {
                    notify(result.message)
                }
            }
        }
    }

    fun dismissUpdateDialog() {
        _uiState.update { it.copy(availableUpdate = null) }
    }

    fun addExtraRound() {
        if (isPlayEditBlocked()) return
        updateActive { t -> TournamentEngine.addExtraRound(t) }
        val count = _uiState.value.activeTournament?.rounds?.size ?: 0
        notify("Added Round $count")
    }

    fun setActiveRoundCount(count: Int) {
        if (isPlayEditBlocked()) return
        val target = count.coerceIn(1, 50)
        updateActive { t -> TournamentEngine.setRoundCount(t, target) }
        notify("Total rounds set to $target")
    }

    fun deleteRound(roundId: String) {
        if (isPlayEditBlocked()) return
        val curCount = _uiState.value.activeTournament?.rounds?.size ?: 0
        if (curCount <= 1) {
            notify("At least 1 round is required.")
            return
        }
        updateActive { t -> TournamentEngine.deleteRound(t, roundId) }
        notify("Round removed")
    }

    fun reshuffleUnplayedRounds() {
        if (isPlayEditBlocked()) return
        val unplayed = _uiState.value.activeTournament?.rounds?.count { !it.isPlayed } ?: 0
        if (unplayed == 0) {
            notify("No unplayed rounds left to shuffle.")
            return
        }
        updateActive { t -> TournamentEngine.reshuffleUnplayedRounds(t) }
        notify("Shuffled $unplayed unplayed round(s)")
    }

    fun renameActivePlayer(playerId: String, newName: String) {
        if (isPlayEditBlocked()) return
        val clean = newName.trim()
        if (clean.isEmpty()) return
        updateActive { t ->
            val dup = t.players.any { it.id != playerId && it.name.equals(clean, ignoreCase = true) }
            if (dup) {
                notify("Player name already exists.")
                return@updateActive t
            }
            t.copy(players = t.players.map { if (it.id == playerId) it.copy(name = clean) else it })
        }
    }

    // ---- Tiebreaker Matches ----

    fun recordTiebreakerWinner(
        playerAId: String,
        playerBId: String,
        winnerId: String,
        reason: String = "PLAYOFF CUTOFF"
    ) {
        if (isPlayEditBlocked()) return
        updateActive { t ->
            val list = t.tiebreakerMatches.toMutableList()
            val idx = list.indexOfFirst { it.involvesPair(playerAId, playerBId) }
            if (idx >= 0) {
                val cur = list[idx]
                // Tapping same winner clears it (quick undo); tapping other swaps winner!
                list[idx] = cur.copy(winnerId = if (cur.winnerId == winnerId) null else winnerId)
            } else {
                list += com.suhag.poolleague.data.TiebreakerMatch(
                    playerAId = playerAId,
                    playerBId = playerBId,
                    winnerId = winnerId,
                    reason = reason
                )
            }
            t.copy(tiebreakerMatches = list)
        }
    }

    fun clearTiebreakerWinner(playerAId: String, playerBId: String) {
        if (isPlayEditBlocked()) return
        updateActive { t ->
            val updated = t.tiebreakerMatches.map { tb ->
                if (tb.involvesPair(playerAId, playerBId)) tb.copy(winnerId = null) else tb
            }
            t.copy(tiebreakerMatches = updated)
        }
        notify("Tiebreaker cleared")
    }

    // ---- Playoffs (IPL Top 4) ----

    fun startOrResetPlayoffs(top4IdsOverride: List<String>? = null, manualOverride: Boolean = false) {
        if (isPlayEditBlocked()) return
        updateAndPersist { state ->
            val active = state.activeTournament ?: return@updateAndPersist state
            val standings = TournamentEngine.computeStandings(active.players, active.rounds, active.tiebreakerMatches)
            val bracket = TournamentEngine.buildInitialBracket(
                standings = standings,
                top4IdsOverride = top4IdsOverride,
                manualOverride = manualOverride
            )
            state.copy(
                activeTournament = active.copy(playoffs = bracket, trophyAwarded = false),
                standings = standings,
                selectedTab = AppTab.BRACKET
            )
        }
        notify("Top 4 Playoffs ready")
    }

    fun setPlayoffWinner(stage: PlayoffStage, winnerId: String) {
        if (isPlayEditBlocked()) return
        updateAndPersist { state ->
            val active = state.activeTournament ?: return@updateAndPersist state
            val current = active.playoffs ?: return@updateAndPersist state
            val updatedBracket: PlayoffBracket = when (stage) {
                PlayoffStage.QUALIFIER_1 -> TournamentEngine.setQualifier1Winner(current, winnerId)
                PlayoffStage.ELIMINATOR -> TournamentEngine.setEliminatorWinner(current, winnerId)
                PlayoffStage.QUALIFIER_2 -> TournamentEngine.setQualifier2Winner(current, winnerId)
                PlayoffStage.GRAND_FINAL -> TournamentEngine.setGrandFinalWinner(current, winnerId)
            }
            state.copy(activeTournament = active.copy(playoffs = updatedBracket))
        }
    }

    fun awardTrophyAndFinish(championPrize: Double, runnerUpPrize: Double = 0.0) {
        if (isPlayEditBlocked()) return
        var championLabel: String? = null
        updateAndPersist { state ->
            val active = state.activeTournament ?: return@updateAndPersist state
            val playoffs = active.playoffs ?: return@updateAndPersist state
            val champId = playoffs.championId ?: return@updateAndPersist state
            if (active.trophyAwarded) return@updateAndPersist state

            val updatedActive = active.copy(
                prizeAmount = championPrize.coerceAtLeast(0.0),
                runnerUpPrize = runnerUpPrize.coerceAtLeast(0.0),
                trophyAwarded = true
            )
            val newLeaderboard = TournamentEngine.applyTournamentToLeaderboard(
                existing = state.leaderboard,
                tournament = updatedActive,
                championPrize = championPrize.coerceAtLeast(0.0),
                runnerUpPrize = runnerUpPrize.coerceAtLeast(0.0)
            )
            val existingSnap = updatedActive.archivedHistoryId?.let { id ->
                state.history.firstOrNull { it.id == id }
            }
            val snapshot = TournamentEngine.createSnapshot(
                updatedActive,
                isArchivedEarly = false,
                existingExpense = existingSnap?.totalExpense,
                existingExpenseNote = existingSnap?.expenseNote.orEmpty()
            )
            val updatedHistory = (listOf(snapshot) + state.history.filterNot { it.id == snapshot.id })
                .sortedByDescending { it.dateMillis }

            championLabel = active.players.firstOrNull { it.id == champId }?.name

            state.copy(
                activeTournament = updatedActive.copy(archivedHistoryId = snapshot.id),
                leaderboard = newLeaderboard,
                history = updatedHistory,
                pendingExpenseSnapshotId = if (snapshot.totalExpense == null) snapshot.id else state.pendingExpenseSnapshotId
            )
        }
        championLabel?.let {
            notify("Trophy awarded to $it! Leaderboard & History updated.")
        }
    }

    fun archiveActiveTournament(startFresh: Boolean) {
        if (isPlayEditBlocked()) return
        var archived = false
        updateAndPersist { state ->
            val active = state.activeTournament ?: return@updateAndPersist state
            val existingSnap = active.archivedHistoryId?.let { id ->
                state.history.firstOrNull { it.id == id }
            }
            val snapshot = TournamentEngine.createSnapshot(
                active,
                isArchivedEarly = active.playoffs?.isComplete != true,
                existingExpense = existingSnap?.totalExpense,
                existingExpenseNote = existingSnap?.expenseNote.orEmpty()
            )
            val updatedHistory = (listOf(snapshot) + state.history.filterNot { it.id == snapshot.id })
                .sortedByDescending { it.dateMillis }
            archived = true
            state.copy(
                history = updatedHistory,
                pendingExpenseSnapshotId = if (snapshot.totalExpense == null) snapshot.id else state.pendingExpenseSnapshotId,
                activeTournament = if (startFresh) null else active.copy(archivedHistoryId = snapshot.id),
                standings = if (startFresh) emptyList() else state.standings,
                setupDraft = if (startFresh) {
                    state.setupDraft.copy(
                        playerNames = active.players.map { it.name },
                        roundCount = active.rounds.size
                    )
                } else {
                    state.setupDraft
                },
                selectedTab = if (startFresh) AppTab.PLAY else state.selectedTab
            )
        }
        if (archived) {
            notify(if (startFresh) "Tournament saved to History. Ready for a new one" else "Snapshot saved to History")
        }
    }

    fun discardActiveTournament() {
        if (isPlayEditBlocked()) return
        updateAndPersist { state ->
            val active = state.activeTournament
            state.copy(
                activeTournament = null,
                standings = emptyList(),
                setupDraft = active?.let {
                    state.setupDraft.copy(
                        playerNames = it.players.map { p -> p.name },
                        roundCount = it.rounds.size
                    )
                } ?: state.setupDraft,
                selectedTab = AppTab.PLAY
            )
        }
        notify("Tournament cleared")
    }

    // ---- All-Time Leaderboard ----

    fun addLeaderboardPlayer(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val exists = _uiState.value.leaderboard.any { it.name.equals(clean, ignoreCase = true) }
        if (exists) {
            notify("$clean is already on the leaderboard.")
            return
        }
        updateAndPersist { state ->
            val updated = TournamentEngine.sortLeaderboard(
                state.leaderboard + AllTimePlayer(id = UUID.randomUUID().toString(), name = clean)
            )
            state.copy(leaderboard = updated)
        }
        notify("Added $clean to leaderboard")
    }

    fun updateLeaderboardPlayer(player: AllTimePlayer) {
        updateAndPersist { state ->
            val updated = TournamentEngine.sortLeaderboard(
                state.leaderboard.map { if (it.id == player.id) player else it }
            )
            state.copy(leaderboard = updated)
        }
    }

    fun deleteLeaderboardPlayer(playerId: String) {
        updateAndPersist { state ->
            state.copy(leaderboard = state.leaderboard.filterNot { it.id == playerId })
        }
        notify("Player removed from leaderboard")
    }

    // ---- History ----

    fun updateHistoryFinalPlacements(historyId: String, reordered: List<com.suhag.poolleague.data.FinalPlacement>) {
        val indexed = reordered.mapIndexed { idx, fp ->
            fp.copy(finalRank = idx + 1, totalPlayers = reordered.size)
        }
        updateAndPersist { state ->
            val updatedHistory = state.history.map { snap ->
                if (snap.id == historyId) {
                    snap.copy(
                        finalPlacements = indexed,
                        manualFinalPlacementsOverride = true,
                        championName = indexed.firstOrNull { it.finalRank == 1 }?.playerName ?: snap.championName,
                        runnerUpName = indexed.firstOrNull { it.finalRank == 2 }?.playerName ?: snap.runnerUpName
                    )
                } else {
                    snap
                }
            }
            state.copy(history = updatedHistory)
        }
        notify("Final order updated & Leaderboard refreshed")
    }

    fun updateHistoryExpense(historyId: String, totalExpense: Int?, note: String) {
        if (syncState.value.isReadOnlyViewer || _uiState.value.tamperLock.isLocked) {
            notify("History edits are locked")
            return
        }
        val cleanExpense = totalExpense?.takeIf { it > 0 }
        val cleanNote = note.trim()
        updateAndPersist { state ->
            val updatedHistory = state.history.map { snap ->
                if (snap.id == historyId) {
                    snap.copy(totalExpense = cleanExpense, expenseNote = cleanNote)
                } else {
                    snap
                }
            }
            state.copy(history = updatedHistory)
        }
        notify(if (cleanExpense != null) "Session expense saved (₹$cleanExpense)" else "Session expense cleared")
    }

    fun dismissPendingExpenseDialog() {
        _uiState.update { it.copy(pendingExpenseSnapshotId = null) }
    }

    fun deleteHistoryEntry(historyId: String, rollbackLeaderboard: Boolean = true) {
        val curState = _uiState.value
        val removed = curState.history.firstOrNull { it.id == historyId } ?: return
        lastDeletedHistory = removed
        lastDeletedLeaderboardBackup = if (rollbackLeaderboard) curState.leaderboard else null
        updateAndPersist { state ->
            val remainingHistory = state.history.filterNot { it.id == historyId }
            val updatedLeaderboard = if (rollbackLeaderboard) {
                TournamentEngine.rollbackSnapshotFromLeaderboard(
                    existing = state.leaderboard,
                    removed = removed,
                    remainingHistory = remainingHistory
                )
            } else {
                state.leaderboard
            }
            state.copy(
                history = remainingHistory,
                leaderboard = updatedLeaderboard
            )
        }
        notify(
            msg = if (rollbackLeaderboard) "Tournament deleted & stats rolled back" else "Tournament deleted from history",
            actionLabel = "UNDO",
            durationMs = 4500L,
            onAction = { restoreLastDeletedHistory() }
        )
    }

    private fun restoreLastDeletedHistory() {
        val snap = lastDeletedHistory ?: return
        val restoredLb = lastDeletedLeaderboardBackup
        lastDeletedHistory = null
        lastDeletedLeaderboardBackup = null
        updateAndPersist { state ->
            if (state.history.any { it.id == snap.id }) return@updateAndPersist state
            state.copy(
                history = (listOf(snap) + state.history).sortedByDescending { it.dateMillis },
                leaderboard = restoredLb ?: state.leaderboard
            )
        }
    }

    // ---- Master Roster (Hidden Players Page — no permanent ball numbers) ----

    fun addRosterPlayer(name: String, isOverseas: Boolean) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val exists = _uiState.value.roster.any { it.name.equals(clean, ignoreCase = true) }
        if (exists) {
            notify("$clean is already in the roster")
            return
        }
        val entry = RosterPlayer(
            name = clean,
            isOverseas = isOverseas,
            updatedAtMillis = System.currentTimeMillis()
        )
        updateAndPersist { state ->
            state.copy(roster = (state.roster + entry).sortedBy { it.name.lowercase() })
        }
        notify("Added $clean to roster")
    }

    fun updateRosterPlayer(id: String, newName: String, isOverseas: Boolean) {
        val clean = newName.trim()
        if (clean.isEmpty()) return
        val now = System.currentTimeMillis()
        updateAndPersist { state ->
            val old = state.roster.firstOrNull { it.id == id } ?: return@updateAndPersist state
            val dup = state.roster.any { it.id != id && it.name.equals(clean, ignoreCase = true) }
            if (dup) {
                notify("Player name already exists in roster")
                return@updateAndPersist state
            }
            val updatedRoster = state.roster.map {
                if (it.id == id) it.copy(name = clean, isOverseas = isOverseas, updatedAtMillis = now) else it
            }.sortedBy { it.name.lowercase() }
            val updatedActive = state.activeTournament?.let { t ->
                t.copy(
                    players = t.players.map { p ->
                        if (p.name.trim().equals(old.name.trim(), ignoreCase = true)) {
                            p.copy(name = clean, isOverseas = isOverseas)
                        } else {
                            p
                        }
                    }
                )
            }
            state.copy(roster = updatedRoster, activeTournament = updatedActive)
        }
        notify("Updated $clean")
    }

    fun transferPlayerStatus(playerName: String, toOverseas: Boolean) {
        val clean = playerName.trim()
        val key = clean.lowercase()
        val now = System.currentTimeMillis()
        updateAndPersist { state ->
            val hasEntry = state.roster.any { it.name.trim().lowercase() == key }
            val updatedRoster = if (hasEntry) {
                state.roster.map {
                    if (it.name.trim().lowercase() == key) it.copy(isOverseas = toOverseas, updatedAtMillis = now) else it
                }
            } else {
                state.roster + RosterPlayer(name = clean, isOverseas = toOverseas, updatedAtMillis = now)
            }.sortedBy { it.name.lowercase() }
            val updatedActive = state.activeTournament?.let { t ->
                t.copy(
                    players = t.players.map { p ->
                        if (p.name.trim().lowercase() == key) p.copy(isOverseas = toOverseas) else p
                    }
                )
            }
            state.copy(roster = updatedRoster, activeTournament = updatedActive)
        }
        notify(if (toOverseas) "$clean transferred to OVERSEAS" else "$clean transferred to NATIVE")
    }

    fun setPlayerCareerBackground(playerName: String, theme: String, imagePath: String?) {
        if (syncState.value.isReadOnlyViewer || _uiState.value.tamperLock.isLocked) {
            notify("Career card edits are locked")
            return
        }
        val clean = playerName.trim()
        val key = clean.lowercase()
        if (key.isEmpty()) return
        val now = System.currentTimeMillis()
        updateAndPersist { state ->
            val hasEntry = state.roster.any { it.name.trim().lowercase() == key }
            val updatedRoster = if (hasEntry) {
                state.roster.map {
                    if (it.name.trim().lowercase() == key) {
                        it.copy(
                            careerBgTheme = theme,
                            careerBgImagePath = imagePath,
                            updatedAtMillis = now
                        )
                    } else {
                        it
                    }
                }
            } else {
                state.roster + RosterPlayer(
                    name = clean,
                    isOverseas = state.overseasByKey[key] == true,
                    updatedAtMillis = now,
                    careerBgTheme = theme,
                    careerBgImagePath = imagePath
                )
            }.sortedBy { it.name.lowercase() }
            state.copy(roster = updatedRoster)
        }
    }

    fun getOrAssignRosterId(playerName: String): String {
        val clean = playerName.trim()
        val key = clean.lowercase()
        val existing = _uiState.value.roster.firstOrNull { it.name.trim().lowercase() == key }
        return existing?.id ?: key.replace(Regex("[^a-z0-9_-]"), "_").ifBlank { "player" }
    }

    fun deleteRosterPlayer(id: String) {
        updateAndPersist { state ->
            state.copy(roster = state.roster.filterNot { it.id == id })
        }
        notify("Player removed from roster")
    }

    /**
     * Toggles a roster player into/out of the active night's SetupDraft (up to 6 players).
     */
    fun toggleRosterPlayerInDraft(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        updateAndPersist { state ->
            val names = state.setupDraft.playerNames.toMutableList()
            val balls = MutableList<Int?>(names.size) { state.setupDraft.playerBalls.getOrNull(it) }
            val existingIdx = names.indexOfFirst { it.trim().equals(clean, ignoreCase = true) }
            if (existingIdx >= 0) {
                names[existingIdx] = ""
                balls[existingIdx] = null
            } else {
                val emptyIdx = names.indexOfFirst { it.isBlank() }
                if (emptyIdx >= 0) {
                    names[emptyIdx] = clean
                } else if (names.size < 6) {
                    names += clean
                    balls += null
                } else {
                    notify("Draft is full (max 6 players)")
                    return@updateAndPersist state
                }
            }
            state.copy(
                setupDraft = state.setupDraft.copy(
                    playerNames = names,
                    playerBalls = balls,
                    roundCount = TournamentEngine.defaultRoundsForPlayerCount(names.size)
                )
            )
        }
    }

    // ---- Tamper Lock (Hidden Toggle on Ranks/History header) ----

    fun setTamperLock(locked: Boolean, pin: String = "") {
        val cleanPin = pin.filter(Char::isDigit).take(4)
        updateAndPersist { state ->
            state.copy(
                tamperLock = state.tamperLock.copy(
                    isLocked = locked,
                    pin = if (locked) cleanPin else ""
                )
            )
        }
        notify(if (locked) "Leaderboard & History locked" else "Leaderboard & History unlocked")
    }

    fun setPlayLocked(locked: Boolean) {
        updateAndPersist { state ->
            state.copy(tamperLock = state.tamperLock.copy(playLocked = locked))
        }
        notify(if (locked) "Play screen locked" else "Play screen unlocked")
    }

    // ---- Device-Local Live Viewer Predictions (never pushed to host) ----

    fun predictRoundWinner(roundId: String, teamIdx: Int) {
        val tId = _uiState.value.activeTournament?.id ?: return
        updateAndPersist { state ->
            val existing = state.viewerPredictions[tId] ?: ViewerPredictions(tournamentId = tId)
            val curPick = existing.roundPredictions[roundId]
            val updatedMap = existing.roundPredictions.toMutableMap().apply {
                if (curPick == teamIdx) remove(roundId) else put(roundId, teamIdx)
            }
            state.copy(
                viewerPredictions = state.viewerPredictions + (tId to existing.copy(roundPredictions = updatedMap))
            )
        }
    }

    fun predictPlayoffChampion(playerId: String) {
        val tId = _uiState.value.activeTournament?.id ?: return
        updateAndPersist { state ->
            val existing = state.viewerPredictions[tId] ?: ViewerPredictions(tournamentId = tId)
            val next = if (existing.predictedChampionId == playerId) null else playerId
            state.copy(
                viewerPredictions = state.viewerPredictions + (tId to existing.copy(predictedChampionId = next))
            )
        }
    }

    fun predictPlayoffRunnerUp(playerId: String) {
        val tId = _uiState.value.activeTournament?.id ?: return
        updateAndPersist { state ->
            val existing = state.viewerPredictions[tId] ?: ViewerPredictions(tournamentId = tId)
            val next = if (existing.predictedRunnerUpId == playerId) null else playerId
            state.copy(
                viewerPredictions = state.viewerPredictions + (tId to existing.copy(predictedRunnerUpId = next))
            )
        }
    }

    fun markOnboardingSeen() {
        updateAndPersist { state ->
            state.copy(hasSeenOnboarding = true)
        }
    }

    // ---- Backup Export / Import ----

    fun buildExportJson(): String {
        val s = _uiState.value
        val data = AppData(
            schemaVersion = 1,
            themeMode = s.themeMode,
            setupDraft = s.setupDraft,
            activeTournament = s.activeTournament,
            leaderboard = s.leaderboard,
            history = s.history,
            manualAchievements = s.manualAchievements,
            roster = s.roster.map { it.copy(careerBgImagePath = null) },
            hostOnlyEdit = syncState.value.hostOnlyEdit,
            tamperLock = s.tamperLock,
            hasSeenOnboarding = s.hasSeenOnboarding,
            viewerPredictions = s.viewerPredictions,
            jackpotStats = s.jackpotStats,
            revengeArcMatches = s.revengeArcMatches,
            temporaryProfileTags = s.temporaryProfileTags
        )
        return storage.encodeBackup(data)
    }

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) {
                val unwrapped = CloudSyncRepository.unwrapPayloadJson(rawJson, storage.json)
                storage.decodeBackup(unwrapped)
            }
            result.onSuccess { data ->
                val fixedActive = data.activeTournament?.let { TournamentEngine.ensureBreakers(it) }
                val standings = fixedActive?.let {
                    TournamentEngine.computeStandings(it.players, it.rounds, it.tiebreakerMatches)
                } ?: emptyList()
                updateAndPersist { state ->
                    val localBgPathByKey = state.roster.associate { it.name.trim().lowercase() to it.careerBgImagePath }
                    state.copy(
                        themeMode = data.themeMode,
                        setupDraft = data.setupDraft,
                        activeTournament = fixedActive,
                        standings = standings,
                        leaderboard = TournamentEngine.sortLeaderboard(data.leaderboard),
                        history = data.history.sortedByDescending { it.dateMillis },
                        manualAchievements = data.manualAchievements,
                        roster = data.roster
                            .map { rp ->
                                val k = rp.name.trim().lowercase()
                                rp.copy(careerBgImagePath = localBgPathByKey[k])
                            }
                            .sortedBy { it.name.lowercase() },
                        tamperLock = data.tamperLock,
                        jackpotStats = data.jackpotStats,
                        revengeArcMatches = data.revengeArcMatches,
                        temporaryProfileTags = data.temporaryProfileTags.filter { it.isActive() }
                    )
                }
                notify("Imported ${data.leaderboard.size} player(s) & ${data.history.size} tournament(s)")
            }.onFailure {
                notify("Invalid backup JSON file.")
            }
        }
    }
}

enum class PlayoffStage {
    QUALIFIER_1,
    ELIMINATOR,
    QUALIFIER_2,
    GRAND_FINAL
}
