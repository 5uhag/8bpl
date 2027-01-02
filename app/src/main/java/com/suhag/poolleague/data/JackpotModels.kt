package com.suhag.poolleague.data

import java.util.Locale
import java.util.UUID
import kotlin.random.Random

enum class PlayMode {
    IPL_LEAGUE,
    JACKPOT_PTS
}

data class JackpotPlayer(
    val name: String,
    val ballNumber: Int,
    val score: Int = 0
)

data class JackpotTurnRecord(
    val playerIndex: Int,
    val ballsPotted: Set<Int>,
    val pointsDelta: Int,
    val prevValues: Map<Int, Int>,
    val prevCycle: Int,
    val wasFoul: Boolean = false,
    val wasNoPot: Boolean = false
)

data class JackpotGameState(
    val rackId: String = UUID.randomUUID().toString(),
    val players: List<JackpotPlayer>,
    val totalCycles: Int,
    val currentCycle: Int = 1,
    val currentPlayerIndex: Int = 0,
    val remainingBalls: Set<Int> = (1..15).toSet(),
    val ballValues: Map<Int, Int> = emptyMap(),
    val selectedBalls: Set<Int> = emptySet(),
    val noPotPenalty: Boolean = false,
    val isComplete: Boolean = false,
    val history: List<JackpotTurnRecord> = emptyList()
) {
    val activePlayer: JackpotPlayer get() = players[currentPlayerIndex]
    val selectedSum: Int get() = selectedBalls.sumOf { ballValues[it] ?: 0 }
    val ballsLeftCount: Int get() = remainingBalls.size
}

/**
 * Isolated Free-For-All 2-to-6 player Jackpot Mode engine.
 * Assigns fresh random positive values (+3 to +10) only to remaining table balls at the start of every cycle.
 */
object JackpotEngine {

    const val MIN_PLAYERS = 2
    const val MAX_PLAYERS = 6
    private const val MIN_BALL_VALUE = 3
    private const val MAX_BALL_VALUE = 10
    const val FOUL_PENALTY = -2
    const val NO_POT_PENALTY = -2

    fun rollValues(remainingBalls: Set<Int>, random: Random = Random.Default): Map<Int, Int> {
        return remainingBalls.sorted().associateWith {
            random.nextInt(MIN_BALL_VALUE, MAX_BALL_VALUE + 1)
        }
    }

    fun startNewGame(
        players: List<JackpotPlayer>,
        totalCycles: Int,
        random: Random = Random.Default
    ): JackpotGameState {
        val cleanPlayers = players.take(MAX_PLAYERS).map { it.copy(score = 0) }
        val allBalls = (1..15).toSet()
        return JackpotGameState(
            players = cleanPlayers,
            totalCycles = totalCycles.coerceIn(1, 10),
            currentCycle = 1,
            currentPlayerIndex = 0,
            remainingBalls = allBalls,
            ballValues = rollValues(allBalls, random),
            selectedBalls = emptySet(),
            noPotPenalty = false,
            isComplete = false,
            history = emptyList()
        )
    }

    fun toggleBall(state: JackpotGameState, ballNumber: Int): JackpotGameState {
        if (state.isComplete || ballNumber !in state.remainingBalls) return state
        val next = if (ballNumber in state.selectedBalls) {
            state.selectedBalls - ballNumber
        } else {
            state.selectedBalls + ballNumber
        }
        return state.copy(selectedBalls = next)
    }

    fun toggleNoPotPenalty(state: JackpotGameState): JackpotGameState =
        state.copy(noPotPenalty = !state.noPotPenalty)

    fun commitTurn(
        state: JackpotGameState,
        isNoPot: Boolean = false,
        isFoul: Boolean = false,
        random: Random = Random.Default
    ): JackpotGameState {
        if (state.isComplete) return state
        val pIdx = state.currentPlayerIndex
        // If a player fouls after selecting potted balls, remove those balls from the table with 0 points awarded.
        val potted = if (isNoPot) emptySet() else state.selectedBalls.intersect(state.remainingBalls)
        val delta = when {
            isFoul -> FOUL_PENALTY
            isNoPot -> if (state.noPotPenalty) NO_POT_PENALTY else 0
            else -> potted.sumOf { state.ballValues[it] ?: 0 }
        }

        val record = JackpotTurnRecord(
            playerIndex = pIdx,
            ballsPotted = potted,
            pointsDelta = delta,
            prevValues = state.ballValues,
            prevCycle = state.currentCycle,
            wasFoul = isFoul,
            wasNoPot = isNoPot
        )

        val updatedPlayers = state.players.mapIndexed { idx, p ->
            if (idx == pIdx) p.copy(score = p.score + delta) else p
        }
        val nextRemaining = state.remainingBalls - potted
        val nextPlayerIdx = (pIdx + 1) % updatedPlayers.size
        val wrappedCycle = nextPlayerIdx == 0
        val nextCycle = if (wrappedCycle) state.currentCycle + 1 else state.currentCycle
        val done = nextRemaining.isEmpty() || nextCycle > state.totalCycles

        val nextValues = when {
            done -> emptyMap()
            wrappedCycle -> rollValues(nextRemaining, random)
            else -> state.ballValues.filterKeys { it in nextRemaining }
        }

        return state.copy(
            players = updatedPlayers,
            currentCycle = if (done) state.currentCycle else nextCycle,
            currentPlayerIndex = if (done) pIdx else nextPlayerIdx,
            remainingBalls = nextRemaining,
            ballValues = nextValues,
            selectedBalls = emptySet(),
            isComplete = done,
            history = state.history + record
        )
    }

    fun undoLastTurn(state: JackpotGameState): JackpotGameState {
        val last = state.history.lastOrNull() ?: return state
        val restoredPlayers = state.players.mapIndexed { idx, p ->
            if (idx == last.playerIndex) p.copy(score = p.score - last.pointsDelta) else p
        }
        return state.copy(
            players = restoredPlayers,
            currentCycle = last.prevCycle,
            currentPlayerIndex = last.playerIndex,
            remainingBalls = state.remainingBalls + last.ballsPotted,
            ballValues = last.prevValues,
            selectedBalls = emptySet(),
            isComplete = false,
            history = state.history.dropLast(1)
        )
    }

    /**
     * Folds a completed Jackpot rack into persistent per-player career Jackpot stats.
     * Balls potted on a foul turn are excluded from potted/moneyball/multi-pot/clear stats.
     */
    fun mergeCompletedRackStats(
        existing: Map<String, JackpotPlayerStats>,
        state: JackpotGameState
    ): Map<String, JackpotPlayerStats> {
        if (!state.isComplete || state.players.isEmpty()) return existing
        val out = existing.toMutableMap()
        val rankedIndices = state.players.indices.sortedByDescending { state.players[it].score }
        val rankByIndex = rankedIndices.withIndex().associate { (rankIdx, playerIdx) -> playerIdx to (rankIdx + 1) }
        val lastTurn = state.history.lastOrNull()
        val clearedByPlayerIndex = if (
            state.remainingBalls.isEmpty() &&
            lastTurn != null &&
            !lastTurn.wasFoul &&
            !lastTurn.wasNoPot &&
            lastTurn.ballsPotted.isNotEmpty()
        ) {
            lastTurn.playerIndex
        } else {
            null
        }

        state.players.forEachIndexed { idx, player ->
            val key = player.name.trim().lowercase(Locale.getDefault())
            if (key.isEmpty()) return@forEachIndexed
            val prev = out[key] ?: JackpotPlayerStats(playerName = player.name.trim())
            val rank = rankByIndex[idx] ?: state.players.size
            val playerTurns = state.history.filter { it.playerIndex == idx }
            val foulsInRack = playerTurns.count { it.wasFoul }
            val cleanPotTurns = playerTurns.filter { !it.wasFoul && !it.wasNoPot }
            val ballsPotted = cleanPotTurns.sumOf { it.ballsPotted.size }
            val moneyballPots = cleanPotTurns.count { turn ->
                turn.ballsPotted.any { ball -> (turn.prevValues[ball] ?: 0) >= MAX_BALL_VALUE }
            }
            val maxBallsTurn = cleanPotTurns.maxOfOrNull { it.ballsPotted.size } ?: 0
            val wonRack = rank == 1
            val hitLollipop = state.players.size in 4..6 && rank == 4
            val clearedTable = clearedByPlayerIndex == idx

            out[key] = prev.copy(
                playerName = prev.playerName.ifBlank { player.name.trim() },
                racksPlayed = prev.racksPlayed + 1,
                racksWon = prev.racksWon + if (wonRack) 1 else 0,
                bestScore = maxOf(prev.bestScore, player.score),
                totalPoints = prev.totalPoints + player.score,
                totalBallsPotted = prev.totalBallsPotted + ballsPotted,
                moneyballPots = prev.moneyballPots + moneyballPots,
                maxBallsInTurn = maxOf(prev.maxBallsInTurn, maxBallsTurn),
                maxFoulsInRack = maxOf(prev.maxFoulsInRack, foulsInRack),
                zeroFoulRacks = prev.zeroFoulRacks + if (foulsInRack == 0) 1 else 0,
                lollipopCount = prev.lollipopCount + if (hitLollipop) 1 else 0,
                tableClearFinishes = prev.tableClearFinishes + if (clearedTable) 1 else 0
            )
        }
        return out
    }
}
