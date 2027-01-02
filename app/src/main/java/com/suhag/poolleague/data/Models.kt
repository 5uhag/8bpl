package com.suhag.poolleague.data

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class ThemeMode {
    DARK,
    LIGHT
}

@Serializable
data class RosterPlayer(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val isOverseas: Boolean = false,
    val updatedAtMillis: Long = 0L,
    val careerBgTheme: String = "DEFAULT",
    val careerBgImagePath: String? = null
)

@Serializable
data class TamperLockSettings(
    val isLocked: Boolean = false,
    val pin: String = "",
    val playLocked: Boolean = false
)

@Serializable
data class ViewerPredictions(
    val tournamentId: String = "",
    val roundPredictions: Map<String, Int> = emptyMap(),
    val predictedChampionId: String? = null,
    val predictedRunnerUpId: String? = null
)

@Serializable
data class JackpotPlayerStats(
    val playerName: String,
    val racksPlayed: Int = 0,
    val racksWon: Int = 0,
    val bestScore: Int = 0,
    val totalPoints: Int = 0,
    val totalBallsPotted: Int = 0,
    val moneyballPots: Int = 0,
    val maxBallsInTurn: Int = 0,
    val maxFoulsInRack: Int = 0,
    val zeroFoulRacks: Int = 0,
    val lollipopCount: Int = 0,
    val tableClearFinishes: Int = 0
)

@Serializable
data class AppData(
    val schemaVersion: Int = 1,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val setupDraft: SetupDraft = SetupDraft(),
    val activeTournament: TournamentState? = null,
    val leaderboard: List<AllTimePlayer> = emptyList(),
    val history: List<TournamentSnapshot> = emptyList(),
    val manualAchievements: List<ManualAchievementAward> = emptyList(),
    val roster: List<RosterPlayer> = emptyList(),
    val hostOnlyEdit: Boolean = false,
    val tamperLock: TamperLockSettings = TamperLockSettings(),
    val hasSeenOnboarding: Boolean = false,
    val viewerPredictions: Map<String, ViewerPredictions> = emptyMap(),
    val jackpotStats: Map<String, JackpotPlayerStats> = emptyMap(),
    val revengeArcMatches: List<RevengeArcMatch> = emptyList(),
    val temporaryProfileTags: List<TemporaryProfileTag> = emptyList()
)

@Serializable
data class SetupDraft(
    val playerNames: List<String> = listOf("", "", "", "", ""),
    val playerBalls: List<Int?> = emptyList(),
    val roundCount: Int = 10,
    val prizeAmount: String = "0"
)

@Serializable
data class Player(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val ballNumber: Int? = null,
    val isOverseas: Boolean = false
)

/**
 * Represents one round in the league stage.
 * - 4 players: teamA (2) vs teamB (2), teamC empty, no idle players. winnerTeam: 0 or 1.
 * - 5 players: teamA (2) vs teamB (2), teamC empty, 1 idle player. winnerTeam: 0 or 1.
 * - 6 players: teamA (2) vs teamB (2), teamC empty, 2 idle players rotated fairly. winnerTeam: 0 or 1.
 *   (Legacy saved 3-pair 6P snapshots with non-empty teamC still load cleanly.)
 */
@Serializable
data class RoundMatch(
    val id: String = UUID.randomUUID().toString(),
    val roundNumber: Int,
    val teamA: List<String>,
    val teamB: List<String>,
    val teamC: List<String> = emptyList(),
    val idlePlayerId: String? = null,
    val idlePlayerIds: List<String> = emptyList(),
    val breakerId: String? = null,
    val winnerTeam: Int? = null
) {
    val isPlayed: Boolean get() = winnerTeam != null

    /**
     * Backward-compatible accessor returning 0, 1, or 2 idle player IDs.
     */
    val allIdlePlayerIds: List<String>
        get() = when {
            idlePlayerIds.isNotEmpty() -> idlePlayerIds
            idlePlayerId != null -> listOf(idlePlayerId)
            else -> emptyList()
        }
}

@Serializable
data class PlayoffMatch(
    val playerAId: String? = null,
    val playerBId: String? = null,
    val winnerId: String? = null
) {
    val isReady: Boolean get() = playerAId != null && playerBId != null
    val loserId: String?
        get() = when {
            winnerId == null -> null
            winnerId == playerAId -> playerBId
            winnerId == playerBId -> playerAId
            else -> null
        }
}

@Serializable
data class PlayoffBracket(
    val seededTop4Ids: List<String> = emptyList(),
    val eliminatedIds: List<String> = emptyList(),
    val qualifier1: PlayoffMatch = PlayoffMatch(),
    val eliminator: PlayoffMatch = PlayoffMatch(),
    val qualifier2: PlayoffMatch = PlayoffMatch(),
    val grandFinal: PlayoffMatch = PlayoffMatch(),
    val manualOverride: Boolean = false
) {
    val championId: String? get() = grandFinal.winnerId
    val runnerUpId: String? get() = grandFinal.loserId
    val thirdPlaceId: String? get() = qualifier2.loserId
    val fourthPlaceId: String? get() = eliminator.loserId
    val isComplete: Boolean get() = championId != null
}

@Serializable
data class TiebreakerMatch(
    val id: String = UUID.randomUUID().toString(),
    val playerAId: String,
    val playerBId: String,
    val winnerId: String? = null,
    val reason: String = "PLAYOFF CUTOFF"
) {
    val loserId: String?
        get() = when {
            winnerId == null -> null
            winnerId == playerAId -> playerBId
            winnerId == playerBId -> playerAId
            else -> null
        }

    fun involvesPair(a: String, b: String): Boolean =
        (playerAId == a && playerBId == b) || (playerAId == b && playerBId == a)
}

@Serializable
data class TournamentState(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val players: List<Player>,
    val rounds: List<RoundMatch>,
    val playoffs: PlayoffBracket? = null,
    val prizeAmount: Double = 0.0,
    val runnerUpPrize: Double = 0.0,
    val trophyAwarded: Boolean = false,
    val archivedHistoryId: String? = null,
    val tiebreakerMatches: List<TiebreakerMatch> = emptyList()
)

@Serializable
data class StandingRow(
    val playerId: String,
    val playerName: String,
    val rank: Int,
    val points: Int,
    val wins: Int,
    val losses: Int,
    val played: Int,
    val idleCount: Int,
    val winPct: Double
)

@Serializable
data class AllTimePlayer(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val winnings: Double = 0.0,
    val allTimePoints: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val trophies: Int = 0,
    val winPctOverride: Double? = null,
    val ballNumber: Int? = null
) {
    val computedWinPct: Double
        get() {
            val total = wins + losses
            return if (total > 0) (wins * 100.0) / total else 0.0
        }

    val displayWinPct: Double
        get() = winPctOverride ?: computedWinPct
}

@Serializable
data class FinalPlacement(
    val playerId: String,
    val playerName: String,
    val finalRank: Int,
    val totalPlayers: Int
)

data class EarnedAwards(
    val goldCount: Int = 0,
    val silverCount: Int = 0,
    val bronzeCount: Int = 0,
    val bucketCount: Int = 0,
    val eggplantCount: Int = 0,
    val lastCount: Int = 0
) {
    val isEmpty: Boolean
        get() = goldCount == 0 && silverCount == 0 && bronzeCount == 0 &&
            bucketCount == 0 && eggplantCount == 0 && lastCount == 0
}

enum class AchievementCategory(val label: String) {
    ALL("ALL"),
    JACKPOT("JACKPOT"),
    CRICKET("CRICKET"),
    F1("F1"),
    FOOTBALL("FOOTBALL"),
    CLASH("CR"),
    MLBB("MLBB"),
    MINECRAFT("MC"),
    MINI_MILITIA("MM"),
    AMONG_US("SUS"),
    TEMPLE_RUN("TR"),
    SUBWAY_SURFERS("SS"),
    LUDO_KING("LUDO"),
    MARVEL("MVL"),
    DC("DC"),
    BEN_10("BEN10"),
    POWER_RANGERS("PR")
}

enum class AchievementTier(val label: String, val sortRank: Int) {
    COMMON("COMMON", 0),
    RARE("RARE", 1),
    EPIC("EPIC", 2),
    MYTHIC("MYTHIC", 3)
}

enum class AchievementType(val label: String) {
    AUTO("AUTO"),
    MANUAL("MANUAL")
}

data class AchievementDef(
    val id: String,
    val title: String,
    val category: AchievementCategory,
    val type: AchievementType,
    val description: String,
    val tier: AchievementTier = AchievementTier.COMMON
)

@Serializable
data class ManualAchievementAward(
    val id: String = UUID.randomUUID().toString(),
    val achievementId: String,
    val playerKey: String,
    val playerName: String,
    val awardedAtMillis: Long = System.currentTimeMillis()
)

data class AchievementUnlock(
    val achievementId: String,
    val playerKey: String,
    val playerName: String,
    val count: Int = 1,
    val isManual: Boolean = false
)

data class PlayerAchievementSummary(
    val autoCount: Int = 0,
    val manualCount: Int = 0,
    val unlockedTitles: List<String> = emptyList()
) {
    val total: Int get() = autoCount + manualCount
}

data class PairStat(
    val otherPlayerId: String,
    val otherPlayerName: String,
    val wins: Int,
    val losses: Int,
    val winPct: Double
) {
    val played: Int get() = wins + losses
}

data class PlayerChemistry(
    val playerId: String,
    val playerName: String,
    val totalWins: Int,
    val totalLosses: Int,
    val winPct: Double,
    val breaksCount: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val nightsPlayed: Int = 1,
    val awards: EarnedAwards = EarnedAwards(),
    val bestPartner: PairStat?,
    val favoriteVictim: PairStat?,
    val nemesis: PairStat?,
    val partnerBreakdown: List<PairStat>,
    val opponentBreakdown: List<PairStat>
)

data class H2HComparison(
    val playerAName: String,
    val playerBName: String,
    val winsA: Int,
    val winsB: Int,
    val partnerWins: Int,
    val partnerLosses: Int,
    val recentFormA: List<Boolean>
) {
    val totalMeetings: Int get() = winsA + winsB
    val partnerPlayed: Int get() = partnerWins + partnerLosses
    val partnerWinPct: Double
        get() = if (partnerPlayed > 0) (partnerWins * 100.0) / partnerPlayed else 0.0
}

data class AggregatedHistoryRow(
    val playerName: String,
    val normalizedKey: String,
    val wins: Int,
    val losses: Int,
    val winPct: Double,
    val tournamentsPlayed: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val awards: EarnedAwards
)

@Serializable
data class TournamentSnapshot(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val dateMillis: Long,
    val playerCount: Int,
    val championName: String?,
    val runnerUpName: String?,
    val prizeAmount: Double = 0.0,
    val isArchivedEarly: Boolean = false,
    val players: List<Player>,
    val standings: List<StandingRow>,
    val rounds: List<RoundMatch>,
    val playoffs: PlayoffBracket? = null,
    val finalPlacements: List<FinalPlacement> = emptyList(),
    val manualFinalPlacementsOverride: Boolean = false,
    val tiebreakerMatches: List<TiebreakerMatch> = emptyList(),
    val totalExpense: Int? = null,
    val expenseNote: String = ""
)

enum class AppTab(val label: String) {
    PLAY("Play"),
    BRACKET("Bracket"),
    LEADERBOARD("Leaderboard"),
    ACHIEVEMENTS("Achievements")
}
