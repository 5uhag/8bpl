package com.suhag.poolleague.data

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
 * Isolated Free-For-All 4-player Jackpot Mode engine.
 * Assigns fresh random positive values (+3 to +10) only to remaining table balls at the start of every cycle.
 */
object JackpotEngine {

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
        val cleanPlayers = players.take(4).map { it.copy(score = 0) }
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
        val potted = if (isNoPot || isFoul) emptySet() else state.selectedBalls.intersect(state.remainingBalls)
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
}
