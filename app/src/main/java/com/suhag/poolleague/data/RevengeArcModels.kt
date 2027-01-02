package com.suhag.poolleague.data

import kotlinx.serialization.Serializable
import java.util.Locale
import java.util.UUID
import kotlin.math.abs
import kotlin.math.roundToInt

@Serializable
enum class RevengeArcStatus {
    ACTIVE,
    COMPLETED,
    FORFEITED
}

@Serializable
data class RevengeArcMatch(
    val id: String = UUID.randomUUID().toString(),
    val challenger: String,
    val defender: String,
    val challengerBall: Int = 1,
    val defenderBall: Int = 2,
    val challengerFrames: Int = 0,
    val defenderFrames: Int = 0,
    val forfeitNote: String = "Pays for next round of snacks",
    val status: RevengeArcStatus = RevengeArcStatus.ACTIVE,
    val winner: String? = null,
    val isStarted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val completedAtMillis: Long? = null
)

@Serializable
data class TemporaryProfileTag(
    val id: String = UUID.randomUUID().toString(),
    val targetPlayerKey: String,
    val targetPlayerName: String,
    val label: String,
    val grantedBy: String,
    val isRoast: Boolean = true,
    val expiresAtMillis: Long? = null
) {
    fun isActive(nowMillis: Long = System.currentTimeMillis()): Boolean =
        expiresAtMillis == null || expiresAtMillis > nowMillis

    fun remainingDays(nowMillis: Long = System.currentTimeMillis()): Int? {
        val exp = expiresAtMillis ?: return null
        val diff = (exp - nowMillis).coerceAtLeast(0L)
        return ((diff + RevengeArcEngine.DAY_MILLIS - 1L) / RevengeArcEngine.DAY_MILLIS).toInt()
    }
}

data class RivalryHeatResult(
    val heatPercent: Int,
    val isCritical: Boolean,
    val statusLabel: String,
    val winsA: Int,
    val winsB: Int,
    val totalGames: Int,
    val winRateA: Double,
    val winRateB: Double,
    val bestStreakA: Int,
    val bestStreakB: Int,
    val currentStreakCount: Int,
    val currentStreakLeader: String?
)

/**
 * Pure read-only calculator that computes rivalry heat (0..100%) and Tale of the Tape metrics
 * strictly from existing H2H match history without modifying TournamentEngine or AchievementsEngine.
 */
object RivalryHeatCalculator {

    private const val CRITICAL_THRESHOLD = 80

    fun compute(
        playerAName: String,
        playerBName: String,
        activeTournament: TournamentState?,
        history: List<TournamentSnapshot>
    ): RivalryHeatResult {
        val keyA = playerAName.trim().lowercase(Locale.getDefault())
        val keyB = playerBName.trim().lowercase(Locale.getDefault())
        val outcomesA = mutableListOf<Boolean>()

        fun processMatches(players: List<Player>, rounds: List<RoundMatch>, playoffs: PlayoffBracket?, tiebreakers: List<TiebreakerMatch>) {
            val idByKey = players.groupBy { it.name.trim().lowercase(Locale.getDefault()) }
            val aIds = idByKey[keyA]?.map { it.id }?.toSet().orEmpty()
            val bIds = idByKey[keyB]?.map { it.id }?.toSet().orEmpty()
            if (aIds.isEmpty() || bIds.isEmpty()) return

            rounds.sortedBy { it.roundNumber }.forEach { r ->
                val wt = r.winnerTeam ?: return@forEach
                val aTeam = when {
                    r.teamA.any { it in aIds } -> 0
                    r.teamB.any { it in aIds } -> 1
                    r.teamC.any { it in aIds } -> 2
                    else -> -1
                }
                val bTeam = when {
                    r.teamA.any { it in bIds } -> 0
                    r.teamB.any { it in bIds } -> 1
                    r.teamC.any { it in bIds } -> 2
                    else -> -1
                }
                if (aTeam >= 0 && bTeam >= 0 && aTeam != bTeam) {
                    outcomesA += (wt == aTeam)
                }
            }

            tiebreakers.forEach { tb ->
                val wId = tb.winnerId ?: return@forEach
                val aIn = tb.playerAId in aIds || tb.playerBId in aIds
                val bIn = tb.playerAId in bIds || tb.playerBId in bIds
                if (aIn && bIn) {
                    outcomesA += (wId in aIds)
                }
            }

            if (playoffs != null) {
                listOf(playoffs.qualifier1, playoffs.eliminator, playoffs.qualifier2, playoffs.grandFinal).forEach { m ->
                    val wId = m.winnerId ?: return@forEach
                    val pA = m.playerAId ?: return@forEach
                    val pB = m.playerBId ?: return@forEach
                    val aIn = pA in aIds || pB in aIds
                    val bIn = pA in bIds || pB in bIds
                    if (aIn && bIn) {
                        outcomesA += (wId in aIds)
                    }
                }
            }
        }

        history.sortedBy { it.dateMillis }.forEach { snap ->
            processMatches(snap.players, snap.rounds, snap.playoffs, snap.tiebreakerMatches)
        }
        if (activeTournament != null &&
            (activeTournament.archivedHistoryId == null || history.none { it.id == activeTournament.archivedHistoryId })
        ) {
            processMatches(
                activeTournament.players,
                activeTournament.rounds,
                activeTournament.playoffs,
                activeTournament.tiebreakerMatches
            )
        }

        val winsA = outcomesA.count { it }
        val winsB = outcomesA.count { !it }
        val total = outcomesA.size

        var bestA = 0
        var bestB = 0
        var curA = 0
        var curB = 0
        outcomesA.forEach { aWon ->
            if (aWon) {
                curA++
                curB = 0
                if (curA > bestA) bestA = curA
            } else {
                curB++
                curA = 0
                if (curB > bestB) bestB = curB
            }
        }

        val currentStreakLeader = when {
            curA > 0 -> playerAName
            curB > 0 -> playerBName
            else -> null
        }
        val currentStreakCount = maxOf(curA, curB)

        val winRateA = if (total > 0) (winsA * 100.0) / total else 0.0
        val winRateB = if (total > 0) (winsB * 100.0) / total else 0.0

        // Heat formula (0..100):
        // - Volume (0..40): ramps up as the rivalry accumulates H2H games
        // - Closeness (0..35): tighter margins generate more heat
        // - Active Streak (0..25): consecutive wins heighten grudge tension
        val volumeScore = minOf(40, total * 4)
        val closenessScore = if (total == 0) 10 else ((1.0 - (abs(winsA - winsB).toDouble() / total)) * 35.0).roundToInt()
        val streakScore = minOf(25, currentStreakCount * 7)
        val heat = (volumeScore + closenessScore + streakScore).coerceIn(0, 100)
        val isCritical = heat >= CRITICAL_THRESHOLD

        val label = when {
            isCritical -> "CRITICAL • GRUDGE MATCH"
            heat >= 55 -> "HEATED RIVALRY"
            heat >= 30 -> "BUILDING TENSION"
            else -> "FRESH MATCHUP"
        }

        return RivalryHeatResult(
            heatPercent = heat,
            isCritical = isCritical,
            statusLabel = label,
            winsA = winsA,
            winsB = winsB,
            totalGames = total,
            winRateA = winRateA,
            winRateB = winRateB,
            bestStreakA = bestA,
            bestStreakB = bestB,
            currentStreakCount = currentStreakCount,
            currentStreakLeader = currentStreakLeader
        )
    }
}

object RevengeArcEngine {

    const val DAY_MILLIS = 24L * 60L * 60L * 1000L
    const val ROAST_DURATION_MILLIS = 7L * DAY_MILLIS
    const val TARGET_FRAMES = 2

    fun createMatch(
        challenger: String,
        defender: String,
        challengerBall: Int = 1,
        defenderBall: Int = 2
    ): RevengeArcMatch = RevengeArcMatch(
        challenger = challenger.trim(),
        defender = defender.trim(),
        challengerBall = challengerBall,
        defenderBall = defenderBall
    )

    fun startMatch(match: RevengeArcMatch): RevengeArcMatch =
        if (match.status == RevengeArcStatus.ACTIVE) match.copy(isStarted = true) else match

    fun updateForfeitNote(match: RevengeArcMatch, note: String): RevengeArcMatch =
        if (match.status == RevengeArcStatus.ACTIVE) match.copy(forfeitNote = note) else match

    fun awardFrame(
        match: RevengeArcMatch,
        toChallenger: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): RevengeArcMatch {
        if (match.status != RevengeArcStatus.ACTIVE) return match
        val nextC = if (toChallenger) (match.challengerFrames + 1).coerceAtMost(TARGET_FRAMES) else match.challengerFrames
        val nextD = if (!toChallenger) (match.defenderFrames + 1).coerceAtMost(TARGET_FRAMES) else match.defenderFrames
        return when {
            nextC >= TARGET_FRAMES -> match.copy(
                challengerFrames = nextC,
                defenderFrames = nextD,
                status = RevengeArcStatus.COMPLETED,
                winner = match.challenger,
                completedAtMillis = nowMillis,
                isStarted = true
            )
            nextD >= TARGET_FRAMES -> match.copy(
                challengerFrames = nextC,
                defenderFrames = nextD,
                status = RevengeArcStatus.COMPLETED,
                winner = match.defender,
                completedAtMillis = nowMillis,
                isStarted = true
            )
            else -> match.copy(
                challengerFrames = nextC,
                defenderFrames = nextD,
                isStarted = true
            )
        }
    }

    fun decrementFrame(match: RevengeArcMatch, fromChallenger: Boolean): RevengeArcMatch {
        if (match.status != RevengeArcStatus.ACTIVE) return match
        return if (fromChallenger) {
            match.copy(challengerFrames = (match.challengerFrames - 1).coerceAtLeast(0))
        } else {
            match.copy(defenderFrames = (match.defenderFrames - 1).coerceAtLeast(0))
        }
    }

    fun declareForfeit(
        match: RevengeArcMatch,
        nowMillis: Long = System.currentTimeMillis()
    ): RevengeArcMatch {
        if (match.status != RevengeArcStatus.ACTIVE) return match
        return match.copy(
            status = RevengeArcStatus.FORFEITED,
            winner = match.challenger,
            completedAtMillis = nowMillis
        )
    }

    /**
     * Merges a completed/forfeited Revenge Arc into the active temporary profile tags list:
     * - Replaces any prior rival title/roast tag exchanged between these two players.
     * - Awards the winner the defendable `"Owns <Loser>"` title (`expiresAtMillis = null`).
     * - Awards the loser a 7-day `"<Winner>'s Assistant"` roast tag.
     */
    fun applyOutcomeTags(
        existingTags: List<TemporaryProfileTag>,
        match: RevengeArcMatch,
        nowMillis: Long = System.currentTimeMillis()
    ): List<TemporaryProfileTag> {
        val winner = match.winner ?: return existingTags.filter { it.isActive(nowMillis) }
        val loser = if (winner.equals(match.challenger, ignoreCase = true)) match.defender else match.challenger
        val winKey = winner.trim().lowercase(Locale.getDefault())
        val loseKey = loser.trim().lowercase(Locale.getDefault())

        val retained = existingTags.filter { tag ->
            if (!tag.isActive(nowMillis)) return@filter false
            val granterKey = tag.grantedBy.trim().lowercase(Locale.getDefault())
            val samePair = (tag.targetPlayerKey == winKey && granterKey == loseKey) ||
                (tag.targetPlayerKey == loseKey && granterKey == winKey)
            !samePair
        }

        val winnerTitle = TemporaryProfileTag(
            targetPlayerKey = winKey,
            targetPlayerName = winner.trim(),
            label = "Owns ${loser.trim()}",
            grantedBy = loser.trim(),
            isRoast = false,
            expiresAtMillis = null
        )
        val loserRoast = TemporaryProfileTag(
            targetPlayerKey = loseKey,
            targetPlayerName = loser.trim(),
            label = "${winner.trim()}'s Assistant",
            grantedBy = winner.trim(),
            isRoast = true,
            expiresAtMillis = nowMillis + ROAST_DURATION_MILLIS
        )
        return retained + winnerTitle + loserRoast
    }
}
