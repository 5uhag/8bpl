package com.suhag.poolleague.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

object TournamentEngine {

    fun defaultRoundsForPlayerCount(count: Int): Int = when (count) {
        4 -> 8
        5 -> 10
        6 -> 9
        else -> 10
    }

    fun defaultTitle(playerCount: Int, nowMillis: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("dd MMM", Locale.getDefault())
        return "${fmt.format(Date(nowMillis))} • ${playerCount}P League"
    }

    val NON_CHAMPION_BALL_POOL: List<Int> = (1..7).toList() + (9..15).toList()

    /**
     * Returns the defending champion name from the most recent COMPLETED tournament in History.
     * Only this player is permitted to unlock and select the Black 8-Ball (#8).
     */
    fun defendingChampionName(history: List<TournamentSnapshot>): String? {
        return history
            .filter { !it.isArchivedEarly && !it.championName.isNullOrBlank() }
            .maxByOrNull { it.dateMillis }
            ?.championName
            ?.trim()
    }

    /**
     * Resolves a distinct valid ball number (1..15) for each player in order:
     * - Honors explicit valid non-duplicate picks first (allowing #8 only for defendingChampion).
     * - Auto-assigns unused balls from 1..7 then 9..15 to remaining players so no two players share a ball.
     */
    fun resolvePlayerBallNumbers(
        players: List<Player>,
        defendingChampion: String? = null
    ): Map<String, Int> {
        val champKey = defendingChampion?.trim()?.lowercase(Locale.getDefault())
        val used = mutableSetOf<Int>()
        val result = mutableMapOf<String, Int>()

        // Pass 1: keep valid explicit picks
        players.forEach { p ->
            val b = p.ballNumber ?: return@forEach
            val isChamp = champKey != null && p.name.trim().lowercase(Locale.getDefault()) == champKey
            val allowed = b in 1..15 && (b != 8 || isChamp || players.count { it.ballNumber == 8 } == 1)
            if (allowed && b !in used) {
                used += b
                result[p.id] = b
            }
        }

        // Pass 2: auto-assign distinct defaults from solids 1..7 then stripes 9..15
        players.forEach { p ->
            if (p.id in result) return@forEach
            val next = NON_CHAMPION_BALL_POOL.firstOrNull { it !in used }
                ?: (1..15).firstOrNull { it !in used }
                ?: 1
            used += next
            result[p.id] = next
        }
        return result
    }

    /**
     * Resolves a distinct ball number for each All-Time Leaderboard player.
     */
    fun resolveLeaderboardBallNumbers(
        leaderboard: List<AllTimePlayer>
    ): Map<String, Int> {
        val used = mutableSetOf<Int>()
        val result = mutableMapOf<String, Int>()
        leaderboard.forEach { p ->
            val b = p.ballNumber ?: return@forEach
            if (b in 1..15 && b !in used) {
                used += b
                result[p.id] = b
            }
        }
        leaderboard.forEach { p ->
            if (p.id in result) return@forEach
            val next = NON_CHAMPION_BALL_POOL.firstOrNull { it !in used }
                ?: (1..15).firstOrNull { it !in used }
                ?: 1
            used += next
            result[p.id] = next
        }
        return result
    }

    fun createTournament(
        playerNames: List<String>,
        roundCount: Int,
        prizeAmount: Double = 0.0,
        ballNumbers: List<Int?> = emptyList(),
        defendingChampion: String? = null,
        overseasByKey: Map<String, Boolean> = emptyMap(),
        random: Random = Random.Default
    ): TournamentState {
        val cleanNames = playerNames.map { it.trim() }.filter { it.isNotEmpty() }
        require(cleanNames.size in 4..6) { "Tournament requires 4, 5, or 6 players." }
        val rawPlayers = cleanNames.mapIndexed { idx, name ->
            val key = name.lowercase(Locale.getDefault())
            Player(
                id = "p_${idx + 1}_${UUID.randomUUID().toString().take(6)}",
                name = name,
                ballNumber = ballNumbers.getOrNull(idx),
                isOverseas = overseasByKey[key] == true
            )
        }
        val resolved = resolvePlayerBallNumbers(rawPlayers, defendingChampion)
        val players = rawPlayers.map { it.copy(ballNumber = resolved[it.id]) }
        val safeRounds = roundCount.coerceIn(1, 50)
        val rounds = generateRounds(
            players = players,
            count = safeRounds,
            startRoundNumber = 1,
            existingPlayedRounds = emptyList(),
            random = random
        )
        return TournamentState(
            title = defaultTitle(players.size),
            players = players,
            rounds = rounds,
            prizeAmount = prizeAmount
        )
    }

    /**
     * Generates shuffled balanced rounds for 4, 5, or 6 players:
     * - 4 players: 2v2 shuffled pairs, minimizing repeated teammates & opponents.
     * - 5 players: 2v2 shuffled pairs + 1 idle player rotated evenly so everyone gets fair playtime.
     * - 6 players: 2v2 shuffled pairs + 2 idle players rotated evenly (±1) without repeating the same
     *   idle pair back-to-back, balancing teammates & opponents across rounds.
     */
    fun generateRounds(
        players: List<Player>,
        count: Int,
        startRoundNumber: Int,
        existingPlayedRounds: List<RoundMatch>,
        random: Random = Random.Default
    ): List<RoundMatch> {
        if (count <= 0) return emptyList()
        val ids = players.map { it.id }
        val n = ids.size

        // Track historical teammate pair counts, opponent pair counts, idle counts, idle-pair counts, & break counts
        val pairCount = mutableMapOf<Set<String>, Int>()
        val oppCount = mutableMapOf<Set<String>, Int>()
        val idleCount = mutableMapOf<String, Int>().apply { ids.forEach { put(it, 0) } }
        val idlePairCount = mutableMapOf<Set<String>, Int>()
        val breakCount = mutableMapOf<String, Int>().apply { ids.forEach { put(it, 0) } }

        fun addPair(a: String, b: String) {
            val k = setOf(a, b)
            pairCount[k] = (pairCount[k] ?: 0) + 1
        }

        fun addOpponents(teamA: List<String>, teamB: List<String>) {
            for (a in teamA) {
                for (b in teamB) {
                    val k = setOf(a, b)
                    oppCount[k] = (oppCount[k] ?: 0) + 1
                }
            }
        }

        existingPlayedRounds.forEach { r ->
            if (r.teamA.size == 2) addPair(r.teamA[0], r.teamA[1])
            if (r.teamB.size == 2) addPair(r.teamB[0], r.teamB[1])
            if (r.teamC.size == 2) addPair(r.teamC[0], r.teamC[1])
            if (r.teamA.size == 2 && r.teamB.size == 2 && r.teamC.isEmpty()) {
                addOpponents(r.teamA, r.teamB)
            }
            val idles = r.allIdlePlayerIds
            idles.forEach { id -> idleCount[id] = (idleCount[id] ?: 0) + 1 }
            if (idles.size == 2) {
                val ik = setOf(idles[0], idles[1])
                idlePairCount[ik] = (idlePairCount[ik] ?: 0) + 1
            }
            r.breakerId?.let { bid ->
                if (bid in breakCount) breakCount[bid] = (breakCount[bid] ?: 0) + 1
            }
        }

        var lastIdleSet: Set<String> = existingPlayedRounds.lastOrNull()?.allIdlePlayerIds?.toSet() ?: emptySet()
        var lastBreakerId: String? = existingPlayedRounds.lastOrNull()?.breakerId
        val result = ArrayList<RoundMatch>(count)

        for (i in 0 until count) {
            val roundNum = startRoundNumber + i
            when (n) {
                4 -> {
                    val (tA, tB) = pickBest4PlayerSplit(ids, pairCount, oppCount, random)
                    addPair(tA[0], tA[1])
                    addPair(tB[0], tB[1])
                    addOpponents(tA, tB)
                    val breaker = pickNextBreaker(tA + tB, breakCount, lastBreakerId, random)
                    breakCount[breaker] = (breakCount[breaker] ?: 0) + 1
                    lastBreakerId = breaker
                    result += RoundMatch(
                        roundNumber = roundNum,
                        teamA = tA,
                        teamB = tB,
                        breakerId = breaker
                    )
                }

                5 -> {
                    // Pick player with minimum idle count; avoid immediate back-to-back idle when possible
                    val minIdle = ids.minOf { idleCount[it] ?: 0 }
                    var candidates = ids.filter { (idleCount[it] ?: 0) == minIdle }
                    if (candidates.size > 1 && lastIdleSet.isNotEmpty()) {
                        val nonRepeat = candidates.filter { it !in lastIdleSet }
                        if (nonRepeat.isNotEmpty()) candidates = nonRepeat
                    }
                    val chosenIdle = candidates[random.nextInt(candidates.size)]
                    idleCount[chosenIdle] = (idleCount[chosenIdle] ?: 0) + 1
                    lastIdleSet = setOf(chosenIdle)

                    val active = ids.filter { it != chosenIdle }
                    val (tA, tB) = pickBest4PlayerSplit(active, pairCount, oppCount, random)
                    addPair(tA[0], tA[1])
                    addPair(tB[0], tB[1])
                    addOpponents(tA, tB)
                    val breaker = pickNextBreaker(tA + tB, breakCount, lastBreakerId, random)
                    breakCount[breaker] = (breakCount[breaker] ?: 0) + 1
                    lastBreakerId = breaker
                    result += RoundMatch(
                        roundNumber = roundNum,
                        teamA = tA,
                        teamB = tB,
                        idlePlayerId = chosenIdle,
                        idlePlayerIds = listOf(chosenIdle),
                        breakerId = breaker
                    )
                }

                6 -> {
                    val chosenIdlePair = pickBestIdlePairFor6(ids, idleCount, idlePairCount, lastIdleSet, random)
                    chosenIdlePair.forEach { id -> idleCount[id] = (idleCount[id] ?: 0) + 1 }
                    val idleKey = chosenIdlePair.toSet()
                    idlePairCount[idleKey] = (idlePairCount[idleKey] ?: 0) + 1
                    lastIdleSet = idleKey

                    val active = ids.filter { it !in idleKey }
                    val (tA, tB) = pickBest4PlayerSplit(active, pairCount, oppCount, random)
                    addPair(tA[0], tA[1])
                    addPair(tB[0], tB[1])
                    addOpponents(tA, tB)
                    val breaker = pickNextBreaker(tA + tB, breakCount, lastBreakerId, random)
                    breakCount[breaker] = (breakCount[breaker] ?: 0) + 1
                    lastBreakerId = breaker
                    result += RoundMatch(
                        roundNumber = roundNum,
                        teamA = tA,
                        teamB = tB,
                        teamC = emptyList(),
                        idlePlayerId = null,
                        idlePlayerIds = chosenIdlePair,
                        breakerId = breaker
                    )
                }
            }
        }
        return result
    }

    /**
     * Picks the fairest active breaker:
     * - Strictly chosen from activeIds (NEVER an idle player).
     * - Minimizes total break count (±1 balance).
     * - Avoids assigning the same player back-to-back whenever another balanced candidate exists.
     */
    private fun pickNextBreaker(
        activeIds: List<String>,
        breakCount: Map<String, Int>,
        lastBreakerId: String?,
        random: Random
    ): String {
        val minBreaks = activeIds.minOf { breakCount[it] ?: 0 }
        var candidates = activeIds.filter { (breakCount[it] ?: 0) == minBreaks }
        if (candidates.size > 1 && lastBreakerId != null) {
            val nonRepeat = candidates.filter { it != lastBreakerId }
            if (nonRepeat.isNotEmpty()) candidates = nonRepeat
        } else if (candidates.size == 1 && candidates[0] == lastBreakerId && activeIds.size > 1) {
            // Avoid back-to-back breaker even if that means picking someone with +1 break (still within ±1!)
            val altMin = activeIds.filter { it != lastBreakerId }.minOf { breakCount[it] ?: 0 }
            if (altMin <= minBreaks + 1) {
                candidates = activeIds.filter { it != lastBreakerId && (breakCount[it] ?: 0) == altMin }
            }
        }
        return candidates[random.nextInt(candidates.size)]
    }

    /**
     * Ensures every round in a tournament has a valid active breakerId (backward-compatible loader
     * for older saved JSON tournaments missing breakerId, and fixes invalid/idle breakers after edits).
     */
    fun ensureBreakers(tournament: TournamentState, random: Random = Random.Default): TournamentState {
        val breakCount = mutableMapOf<String, Int>().apply {
            tournament.players.forEach { put(it.id, 0) }
        }
        var lastBreakerId: String? = null
        var changed = false

        val fixedRounds = tournament.rounds.map { r ->
            val active = (r.teamA + r.teamB + r.teamC).distinct()
            val idleSet = r.allIdlePlayerIds.toSet()
            val validActive = active.filter { it !in idleSet }
            val currentBreaker = r.breakerId
            val isValid = currentBreaker != null && currentBreaker in validActive

            val chosen = if (isValid) {
                currentBreaker!!
            } else if (validActive.isNotEmpty()) {
                changed = true
                pickNextBreaker(validActive, breakCount, lastBreakerId, random)
            } else {
                null
            }

            if (chosen != null) {
                breakCount[chosen] = (breakCount[chosen] ?: 0) + 1
                lastBreakerId = chosen
            }
            if (chosen != r.breakerId) r.copy(breakerId = chosen) else r
        }
        return if (changed) tournament.copy(rounds = fixedRounds) else tournament
    }

    private fun pickBestIdlePairFor6(
        sixIds: List<String>,
        idleCount: Map<String, Int>,
        idlePairCount: Map<Set<String>, Int>,
        lastIdleSet: Set<String>,
        random: Random
    ): List<String> {
        val pairs = ArrayList<List<String>>(15)
        for (i in 0 until sixIds.size) {
            for (j in i + 1 until sixIds.size) {
                pairs += listOf(sixIds[i], sixIds[j])
            }
        }
        val shuffled = pairs.shuffled(random)
        val nonExactRepeat = shuffled.filter { it.toSet() != lastIdleSet }
        val pool = if (nonExactRepeat.isNotEmpty()) nonExactRepeat else shuffled

        return pool.minBy { pair ->
            val a = pair[0]
            val b = pair[1]
            val ca = idleCount[a] ?: 0
            val cb = idleCount[b] ?: 0
            // Strongly prefer players with lowest idle counts (guarantees ±1 balance),
            // avoid repeating the same resting pair, and discourage overlapping with lastIdleSet.
            val simCounts = sixIds.map { id -> (idleCount[id] ?: 0) + if (id == a || id == b) 1 else 0 }
            val spread = (simCounts.maxOrNull() ?: 0) - (simCounts.minOrNull() ?: 0)
            val pairRepeat = idlePairCount[setOf(a, b)] ?: 0
            val overlapPrev = (if (a in lastIdleSet) 1 else 0) + (if (b in lastIdleSet) 1 else 0)
            (spread * 1000) + ((ca + cb) * 50) + (pairRepeat * 15) + (overlapPrev * 6)
        }
    }

    private fun pickBest4PlayerSplit(
        fourIds: List<String>,
        pairCount: Map<Set<String>, Int>,
        oppCount: Map<Set<String>, Int>,
        random: Random
    ): Pair<List<String>, List<String>> {
        // There are exactly 3 unique ways to partition 4 players into 2 pairs
        val p = fourIds
        val options = listOf(
            listOf(p[0], p[1]) to listOf(p[2], p[3]),
            listOf(p[0], p[2]) to listOf(p[1], p[3]),
            listOf(p[0], p[3]) to listOf(p[1], p[2])
        ).shuffled(random)

        return options.minBy { (a, b) ->
            val tA = pairCount[setOf(a[0], a[1])] ?: 0
            val tB = pairCount[setOf(b[0], b[1])] ?: 0
            val opp = (oppCount[setOf(a[0], b[0])] ?: 0) +
                (oppCount[setOf(a[0], b[1])] ?: 0) +
                (oppCount[setOf(a[1], b[0])] ?: 0) +
                (oppCount[setOf(a[1], b[1])] ?: 0)
            // Weight teammate balance strongly, opponent balance as secondary tiebreak
            ((tA * tA) + (tB * tB)) * 10 + opp
        }
    }

    private fun pickBest6PlayerSplit(
        sixIds: List<String>,
        pairCount: Map<Set<String>, Int>,
        random: Random
    ): Triple<List<String>, List<String>, List<String>> {
        // Sample 24 random partitions (exact space is only 15!) — let's check best across all 15 unique partitions!
        val options = ArrayList<Triple<List<String>, List<String>, List<String>>>(15)
        val p = sixIds
        for (i in 1..5) {
            val pair1 = listOf(p[0], p[i])
            val rem = p.filterIndexed { idx, _ -> idx != 0 && idx != i }
            val sub = listOf(
                listOf(rem[0], rem[1]) to listOf(rem[2], rem[3]),
                listOf(rem[0], rem[2]) to listOf(rem[1], rem[3]),
                listOf(rem[0], rem[3]) to listOf(rem[1], rem[2])
            )
            sub.forEach { (pair2, pair3) ->
                options += Triple(pair1, pair2, pair3)
            }
        }
        val shuffled = options.shuffled(random)
        val best = shuffled.minBy { (a, b, c) ->
            val ca = pairCount[setOf(a[0], a[1])] ?: 0
            val cb = pairCount[setOf(b[0], b[1])] ?: 0
            val cc = pairCount[setOf(c[0], c[1])] ?: 0
            (ca * ca) + (cb * cb) + (cc * cc)
        }
        // Shuffle slot ordering A/B/C so no player stays pinned to slot A
        val rotated = listOf(best.first, best.second, best.third).shuffled(random)
        return Triple(rotated[0], rotated[1], rotated[2])
    }

    fun reshuffleUnplayedRounds(tournament: TournamentState, random: Random = Random.Default): TournamentState {
        val played = tournament.rounds.filter { it.isPlayed }
        val unplayedCount = tournament.rounds.count { !it.isPlayed }
        if (unplayedCount == 0) return tournament

        val regenerated = generateRounds(
            players = tournament.players,
            count = unplayedCount,
            startRoundNumber = played.size + 1,
            existingPlayedRounds = played,
            random = random
        )
        val renumberedPlayed = played.mapIndexed { idx, r -> r.copy(roundNumber = idx + 1) }
        return tournament.copy(rounds = renumberedPlayed + regenerated)
    }

    fun addExtraRound(tournament: TournamentState, random: Random = Random.Default): TournamentState {
        val nextNum = tournament.rounds.size + 1
        val extra = generateRounds(
            players = tournament.players,
            count = 1,
            startRoundNumber = nextNum,
            existingPlayedRounds = tournament.rounds,
            random = random
        )
        return tournament.copy(rounds = tournament.rounds + extra)
    }

    fun setRoundCount(
        tournament: TournamentState,
        newCount: Int,
        random: Random = Random.Default
    ): TournamentState {
        val target = newCount.coerceIn(1, 50)
        val current = tournament.rounds.size
        return when {
            target == current -> tournament
            target > current -> {
                val extra = generateRounds(
                    players = tournament.players,
                    count = target - current,
                    startRoundNumber = current + 1,
                    existingPlayedRounds = tournament.rounds,
                    random = random
                )
                tournament.copy(rounds = tournament.rounds + extra)
            }

            else -> {
                // Keep played rounds first, trim unplayed from the end
                val trimmed = tournament.rounds.take(target)
                    .mapIndexed { idx, r -> r.copy(roundNumber = idx + 1) }
                tournament.copy(rounds = trimmed)
            }
        }
    }

    fun deleteRound(tournament: TournamentState, roundId: String): TournamentState {
        if (tournament.rounds.size <= 1) return tournament
        val remaining = tournament.rounds
            .filterNot { it.id == roundId }
            .mapIndexed { idx, r -> r.copy(roundNumber = idx + 1) }
        return tournament.copy(rounds = remaining)
    }

    fun computeStandings(
        players: List<Player>,
        rounds: List<RoundMatch>,
        tiebreakerMatches: List<TiebreakerMatch> = emptyList()
    ): List<StandingRow> {
        val points = mutableMapOf<String, Int>()
        val wins = mutableMapOf<String, Int>()
        val losses = mutableMapOf<String, Int>()
        val idle = mutableMapOf<String, Int>()
        val tbNet = mutableMapOf<String, Int>()

        players.forEach { p ->
            points[p.id] = 0
            wins[p.id] = 0
            losses[p.id] = 0
            idle[p.id] = 0
            tbNet[p.id] = 0
        }

        rounds.forEach { r ->
            r.allIdlePlayerIds.forEach { id ->
                idle[id] = (idle[id] ?: 0) + 1
            }
            val wt = r.winnerTeam ?: return@forEach
            val winningTeam = when (wt) {
                0 -> r.teamA
                1 -> r.teamB
                2 -> r.teamC
                else -> emptyList()
            }
            val allActive = (r.teamA + r.teamB + r.teamC)
            val losingTeam = allActive.filter { it !in winningTeam }

            winningTeam.forEach { id ->
                points[id] = (points[id] ?: 0) + 1
                wins[id] = (wins[id] ?: 0) + 1
            }
            losingTeam.forEach { id ->
                losses[id] = (losses[id] ?: 0) + 1
            }
        }

        // Tiebreaker match results count toward W-L / Win% AND lock winner strictly above loser in same points bucket
        tiebreakerMatches.forEach { tb ->
            val w = tb.winnerId ?: return@forEach
            val l = tb.loserId ?: return@forEach
            wins[w] = (wins[w] ?: 0) + 1
            losses[l] = (losses[l] ?: 0) + 1
            tbNet[w] = (tbNet[w] ?: 0) + 1
            tbNet[l] = (tbNet[l] ?: 0) - 1
        }

        val unsorted = players.map { p ->
            val w = wins[p.id] ?: 0
            val l = losses[p.id] ?: 0
            val played = w + l
            val pct = if (played > 0) (w * 100.0) / played else 0.0
            StandingRow(
                playerId = p.id,
                playerName = p.name,
                rank = 0,
                points = points[p.id] ?: 0,
                wins = w,
                losses = l,
                played = played,
                idleCount = idle[p.id] ?: 0,
                winPct = pct
            )
        }

        val sorted = unsorted.sortedWith(
            compareByDescending<StandingRow> { it.points }
                .thenByDescending { tbNet[it.playerId] ?: 0 }
                .thenByDescending { it.wins }
                .thenByDescending { it.winPct }
                .thenBy { it.playerName.lowercase(Locale.getDefault()) }
        )

        return sorted.mapIndexed { idx, row ->
            row.copy(rank = idx + 1)
        }
    }

    /**
     * Builds the list of tiebreaker matchups to resolve:
     * - Always includes any already-logged tiebreakerMatches so users can view/edit/undo them.
     * - For every league-points tie crossing the Top-4 cutoff (4th slot) OR within Top-4 seeding,
     *   auto-suggests unresolved pairwise matchups (computed from pure league points so logging a TB doesn't hide the pair).
     */
    fun buildTiebreakerMatchups(
        players: List<Player>,
        rounds: List<RoundMatch>,
        existing: List<TiebreakerMatch>
    ): List<TiebreakerMatch> {
        // Compute pure league-stage points so ties remain visible even after a TB win is recorded
        val pureLeague = computeStandings(players, rounds, emptyList())
        val result = existing.toMutableList()
        val hasPair: (String, String) -> Boolean = { a, b ->
            result.any { it.involvesPair(a, b) }
        }

        // Group by league points
        val byPoints = pureLeague.groupBy { it.points }
        val cutoffPts = if (pureLeague.size > 4) pureLeague[3].points else null
        val top4PointSet = pureLeague.take(4).map { it.points }.toSet()

        byPoints.entries
            .sortedByDescending { it.key }
            .forEach { (pts, group) ->
                if (group.size < 2) return@forEach
                val crossesCutoff = cutoffPts != null && pts == cutoffPts && pureLeague.count { it.points > pts } < 4 && pureLeague.count { it.points >= pts } > 4
                val isTop4SeedTie = pts in top4PointSet
                if (!crossesCutoff && !isTop4SeedTie) return@forEach

                val reason = if (crossesCutoff) "4TH SLOT CUTOFF" else "TOP 4 SEEDING"
                for (i in 0 until group.size) {
                    for (j in i + 1 until group.size) {
                        val a = group[i].playerId
                        val b = group[j].playerId
                        if (!hasPair(a, b)) {
                            result += TiebreakerMatch(
                                playerAId = a,
                                playerBId = b,
                                winnerId = null,
                                reason = reason
                            )
                        }
                    }
                }
            }
        return result
    }

    fun hasUnresolvedTiebreakers(
        players: List<Player>,
        rounds: List<RoundMatch>,
        existing: List<TiebreakerMatch>
    ): Boolean {
        return buildTiebreakerMatchups(players, rounds, existing).any { it.winnerId == null }
    }

    /**
     * Returns true if there is a points tie crossing the Top-4 cutoff (for 5 or 6 players).
     */
    fun hasCutoffTie(standings: List<StandingRow>): Boolean {
        if (standings.size <= 4) return false
        return standings[3].points == standings[4].points
    }

    /**
     * Returns all players tied on points with the 4th-place cutoff score (for tiebreaker selection).
     */
    fun cutoffTiedPlayers(standings: List<StandingRow>): List<StandingRow> {
        if (standings.size <= 4) return emptyList()
        val cutoffPts = standings[3].points
        if (standings[4].points != cutoffPts) return emptyList()
        return standings.filter { it.points == cutoffPts }
    }

    fun buildInitialBracket(
        standings: List<StandingRow>,
        top4IdsOverride: List<String>? = null,
        manualOverride: Boolean = false
    ): PlayoffBracket {
        val top4 = if (top4IdsOverride != null && top4IdsOverride.size == 4) {
            top4IdsOverride
        } else {
            standings.take(4).map { it.playerId }
        }
        val allIds = standings.map { it.playerId }
        val eliminated = allIds.filter { it !in top4 }
        return PlayoffBracket(
            seededTop4Ids = top4,
            eliminatedIds = eliminated,
            qualifier1 = PlayoffMatch(playerAId = top4[0], playerBId = top4[1]),
            eliminator = PlayoffMatch(playerAId = top4[2], playerBId = top4[3]),
            qualifier2 = PlayoffMatch(),
            grandFinal = PlayoffMatch(),
            manualOverride = manualOverride
        )
    }

    fun setQualifier1Winner(bracket: PlayoffBracket, winnerId: String): PlayoffBracket {
        val q1 = bracket.qualifier1.copy(winnerId = winnerId)
        val newFinalA = q1.winnerId
        val newQ2A = q1.loserId

        val q2Changed = bracket.qualifier2.playerAId != newQ2A
        val q2 = if (q2Changed) {
            bracket.qualifier2.copy(
                playerAId = newQ2A,
                winnerId = if (bracket.qualifier2.winnerId == bracket.qualifier2.playerBId) {
                    bracket.qualifier2.winnerId
                } else {
                    null
                }
            )
        } else {
            bracket.qualifier2
        }

        val finalChanged = bracket.grandFinal.playerAId != newFinalA ||
            bracket.grandFinal.playerBId != q2.winnerId
        val gf = if (finalChanged) {
            PlayoffMatch(playerAId = newFinalA, playerBId = q2.winnerId, winnerId = null)
        } else {
            bracket.grandFinal
        }

        return bracket.copy(qualifier1 = q1, qualifier2 = q2, grandFinal = gf)
    }

    fun setEliminatorWinner(bracket: PlayoffBracket, winnerId: String): PlayoffBracket {
        val elim = bracket.eliminator.copy(winnerId = winnerId)
        val newQ2B = elim.winnerId

        val q2Changed = bracket.qualifier2.playerBId != newQ2B
        val q2 = if (q2Changed) {
            bracket.qualifier2.copy(
                playerBId = newQ2B,
                winnerId = if (bracket.qualifier2.winnerId == bracket.qualifier2.playerAId) {
                    bracket.qualifier2.winnerId
                } else {
                    null
                }
            )
        } else {
            bracket.qualifier2
        }

        val finalChanged = bracket.grandFinal.playerBId != q2.winnerId
        val gf = if (finalChanged) {
            bracket.grandFinal.copy(playerBId = q2.winnerId, winnerId = null)
        } else {
            bracket.grandFinal
        }

        return bracket.copy(eliminator = elim, qualifier2 = q2, grandFinal = gf)
    }

    fun setQualifier2Winner(bracket: PlayoffBracket, winnerId: String): PlayoffBracket {
        val q2 = bracket.qualifier2.copy(winnerId = winnerId)
        val newFinalB = q2.winnerId
        val gf = if (bracket.grandFinal.playerBId != newFinalB) {
            bracket.grandFinal.copy(playerBId = newFinalB, winnerId = null)
        } else {
            bracket.grandFinal
        }
        return bracket.copy(qualifier2 = q2, grandFinal = gf)
    }

    fun setGrandFinalWinner(bracket: PlayoffBracket, winnerId: String): PlayoffBracket {
        return bracket.copy(grandFinal = bracket.grandFinal.copy(winnerId = winnerId))
    }

    /**
     * Computes actual post-playoff finishing order:
     * - 1st: Grand Final winner
     * - 2nd: Grand Final loser
     * - 3rd: Qualifier 2 loser
     * - 4th: Eliminator loser
     * - 5th+: Eliminated players ordered by league standings (higher rank/points gets 5th, lowest gets 6th/last)
     * Falls back to league standings order only if playoffs are not yet complete.
     */
    fun computeFinalPlacements(
        players: List<Player>,
        standings: List<StandingRow>,
        playoffs: PlayoffBracket?
    ): List<FinalPlacement> {
        val nameById = players.associate { it.id to it.name }
        val total = players.size
        if (playoffs == null || !playoffs.isComplete) {
            return standings.mapIndexed { idx, row ->
                FinalPlacement(
                    playerId = row.playerId,
                    playerName = row.playerName,
                    finalRank = idx + 1,
                    totalPlayers = total
                )
            }
        }

        val orderedIds = buildList {
            playoffs.championId?.let(::add)
            playoffs.runnerUpId?.let(::add)
            playoffs.thirdPlaceId?.let(::add)
            playoffs.fourthPlaceId?.let(::add)
            // Append remaining players (5th, 6th, ...) strictly in league standings order
            standings.map { it.playerId }.forEach { pid ->
                if (pid !in this) add(pid)
            }
        }
        return orderedIds.mapIndexed { idx, pid ->
            FinalPlacement(
                playerId = pid,
                playerName = nameById[pid] ?: standings.firstOrNull { it.playerId == pid }?.playerName ?: "?",
                finalRank = idx + 1,
                totalPlayers = total
            )
        }
    }

    /**
     * Extracts exact post-playoff placements from any snapshot:
     * - If the user manually overrode finalPlacements inside History, honors that exact order.
     * - Otherwise, whenever playoffs are complete, ALWAYS derives live from playoff match winners
     *   (Grand Final -> Qualifier 2 -> Eliminator -> remaining league standings), never trusting stale saved order.
     * - Falls back to saved finalPlacements or league standings if playoffs are incomplete.
     */
    fun extractFinalPlacements(snapshot: TournamentSnapshot): List<FinalPlacement> {
        if (snapshot.manualFinalPlacementsOverride && snapshot.finalPlacements.isNotEmpty()) {
            return snapshot.finalPlacements
        }
        val effectiveStandings = if (snapshot.tiebreakerMatches.isNotEmpty() && snapshot.rounds.isNotEmpty()) {
            computeStandings(snapshot.players, snapshot.rounds, snapshot.tiebreakerMatches)
        } else {
            snapshot.standings
        }
        if (snapshot.playoffs?.isComplete == true) {
            return computeFinalPlacements(snapshot.players, effectiveStandings, snapshot.playoffs)
        }
        if (snapshot.finalPlacements.isNotEmpty()) {
            return snapshot.finalPlacements
        }
        return computeFinalPlacements(snapshot.players, effectiveStandings, snapshot.playoffs)
    }

    /**
     * Normalizes a snapshot on load or sync so older/stale finalPlacements and champion/runner-up names
     * reflect the real saved playoff bracket (unless manually overridden by the user).
     */
    fun normalizeSnapshot(snapshot: TournamentSnapshot): TournamentSnapshot {
        val placements = extractFinalPlacements(snapshot)
        val champ = placements.firstOrNull { it.finalRank == 1 }?.playerName
        val runner = placements.firstOrNull { it.finalRank == 2 }?.playerName
        val hasCompletedPlayoffs = snapshot.playoffs?.isComplete == true
        return snapshot.copy(
            finalPlacements = placements,
            championName = if (hasCompletedPlayoffs || snapshot.manualFinalPlacementsOverride) {
                champ ?: snapshot.championName
            } else {
                snapshot.championName
            },
            runnerUpName = if (hasCompletedPlayoffs || snapshot.manualFinalPlacementsOverride) {
                runner ?: snapshot.runnerUpName
            } else {
                snapshot.runnerUpName
            }
        )
    }

    /**
     * Aggregates cumulative earned placement badges per player (case-insensitive name key)
     * across all COMPLETED tournaments in History.
     */
    fun computeEarnedAwards(history: List<TournamentSnapshot>): Map<String, EarnedAwards> {
        val map = mutableMapOf<String, EarnedAwards>()
        history.forEach { snap ->
            if (snap.isArchivedEarly) return@forEach
            val placements = extractFinalPlacements(snap)
            val total = snap.playerCount.coerceAtLeast(placements.size)
            placements.forEach { fp ->
                val key = fp.playerName.trim().lowercase(Locale.getDefault())
                if (key.isEmpty()) return@forEach
                val cur = map[key] ?: EarnedAwards()
                val next = when {
                    fp.finalRank == 1 -> cur.copy(goldCount = cur.goldCount + 1)
                    fp.finalRank == 2 -> cur.copy(silverCount = cur.silverCount + 1)
                    fp.finalRank == 3 -> cur.copy(bronzeCount = cur.bronzeCount + 1)
                    fp.finalRank == 4 -> cur.copy(bucketCount = cur.bucketCount + 1)
                    fp.finalRank == 5 -> cur.copy(eggplantCount = cur.eggplantCount + 1)
                    fp.finalRank >= 6 || (total >= 6 && fp.finalRank == total) -> cur.copy(lastCount = cur.lastCount + 1)
                    else -> cur
                }
                map[key] = next
            }
        }
        return map
    }

    fun createSnapshot(
        tournament: TournamentState,
        isArchivedEarly: Boolean = false,
        existingExpense: Int? = null,
        existingExpenseNote: String = ""
    ): TournamentSnapshot {
        val standings = computeStandings(tournament.players, tournament.rounds, tournament.tiebreakerMatches)
        val nameById = tournament.players.associate { it.id to it.name }
        val finalPlacements = computeFinalPlacements(tournament.players, standings, tournament.playoffs)
        val championName = tournament.playoffs?.championId?.let { nameById[it] }
            ?: if (!isArchivedEarly) standings.firstOrNull()?.playerName else null
        val runnerUpName = tournament.playoffs?.runnerUpId?.let { nameById[it] }

        return TournamentSnapshot(
            id = tournament.archivedHistoryId ?: UUID.randomUUID().toString(),
            title = tournament.title.ifBlank { defaultTitle(tournament.players.size, tournament.createdAtMillis) },
            dateMillis = System.currentTimeMillis(),
            playerCount = tournament.players.size,
            championName = championName,
            runnerUpName = runnerUpName,
            prizeAmount = tournament.prizeAmount,
            isArchivedEarly = isArchivedEarly,
            players = tournament.players,
            standings = standings,
            rounds = tournament.rounds,
            playoffs = tournament.playoffs,
            finalPlacements = finalPlacements,
            tiebreakerMatches = tournament.tiebreakerMatches,
            totalExpense = existingExpense,
            expenseNote = existingExpenseNote
        )
    }

    fun applyTournamentToLeaderboard(
        existing: List<AllTimePlayer>,
        tournament: TournamentState,
        championPrize: Double,
        runnerUpPrize: Double = 0.0
    ): List<AllTimePlayer> {
        // Includes tiebreaker W-L once inside standings!
        val standings = computeStandings(tournament.players, tournament.rounds, tournament.tiebreakerMatches)
        val championId = tournament.playoffs?.championId
        val runnerUpId = tournament.playoffs?.runnerUpId

        // Tally playoff wins/losses too so all-time stats stay accurate
        val playoffWins = mutableMapOf<String, Int>()
        val playoffLosses = mutableMapOf<String, Int>()
        tournament.playoffs?.let { b ->
            listOf(b.qualifier1, b.eliminator, b.qualifier2, b.grandFinal).forEach { m ->
                val w = m.winnerId
                val l = m.loserId
                if (w != null && l != null) {
                    playoffWins[w] = (playoffWins[w] ?: 0) + 1
                    playoffLosses[l] = (playoffLosses[l] ?: 0) + 1
                }
            }
        }

        val mutable = existing.toMutableList()
        standings.forEach { row ->
            val pWins = playoffWins[row.playerId] ?: 0
            val pLosses = playoffLosses[row.playerId] ?: 0
            val isChamp = row.playerId == championId
            val isRunnerUp = row.playerId == runnerUpId
            val addedWinnings = when {
                isChamp -> championPrize
                isRunnerUp -> runnerUpPrize
                else -> 0.0
            }

            val idx = mutable.indexOfFirst {
                it.name.trim().equals(row.playerName.trim(), ignoreCase = true)
            }
            if (idx >= 0) {
                val cur = mutable[idx]
                mutable[idx] = cur.copy(
                    winnings = cur.winnings + addedWinnings,
                    allTimePoints = cur.allTimePoints + row.points,
                    wins = cur.wins + row.wins + pWins,
                    losses = cur.losses + row.losses + pLosses,
                    trophies = cur.trophies + if (isChamp) 1 else 0,
                    winPctOverride = null
                )
            } else {
                mutable += AllTimePlayer(
                    name = row.playerName.trim(),
                    winnings = addedWinnings,
                    allTimePoints = row.points,
                    wins = row.wins + pWins,
                    losses = row.losses + pLosses,
                    trophies = if (isChamp) 1 else 0
                )
            }
        }
        return sortLeaderboard(mutable)
    }

    /**
     * Rolls back a deleted tournament snapshot's contribution (league points, league+TB+playoff W-L,
     * champion winnings) from the persistent All-Time Leaderboard, and removes any player whose
     * games drop to 0 and who does not appear in any remaining History snapshot.
     */
    fun rollbackSnapshotFromLeaderboard(
        existing: List<AllTimePlayer>,
        removed: TournamentSnapshot,
        remainingHistory: List<TournamentSnapshot>
    ): List<AllTimePlayer> {
        val standings = if (removed.rounds.isNotEmpty()) {
            computeStandings(removed.players, removed.rounds, removed.tiebreakerMatches)
        } else {
            removed.standings
        }
        val championId = removed.playoffs?.championId
        val playoffWins = mutableMapOf<String, Int>()
        val playoffLosses = mutableMapOf<String, Int>()
        removed.playoffs?.let { b ->
            listOf(b.qualifier1, b.eliminator, b.qualifier2, b.grandFinal).forEach { m ->
                val w = m.winnerId
                val l = m.loserId
                if (w != null && l != null) {
                    playoffWins[w] = (playoffWins[w] ?: 0) + 1
                    playoffLosses[l] = (playoffLosses[l] ?: 0) + 1
                }
            }
        }
        val remainingNames = remainingHistory.flatMap { snap ->
            snap.players.map { it.name.trim().lowercase(Locale.getDefault()) }
        }.toSet()
        val awardsAfter = computeEarnedAwards(remainingHistory)

        val byKey = existing.associateBy { it.name.trim().lowercase(Locale.getDefault()) }.toMutableMap()
        standings.forEach { row ->
            val key = row.playerName.trim().lowercase(Locale.getDefault())
            val cur = byKey[key] ?: return@forEach
            val pWins = playoffWins[row.playerId] ?: 0
            val pLosses = playoffLosses[row.playerId] ?: 0
            val addedWinnings = if (row.playerId == championId) removed.prizeAmount else 0.0
            val newWins = (cur.wins - row.wins - pWins).coerceAtLeast(0)
            val newLosses = (cur.losses - row.losses - pLosses).coerceAtLeast(0)
            val newPts = (cur.allTimePoints - row.points).coerceAtLeast(0)
            val newWinnings = (cur.winnings - addedWinnings).coerceAtLeast(0.0)
            val newGold = awardsAfter[key]?.goldCount ?: 0

            if (newWins + newLosses == 0 && key !in remainingNames) {
                byKey.remove(key)
            } else {
                byKey[key] = cur.copy(
                    wins = newWins,
                    losses = newLosses,
                    allTimePoints = newPts,
                    winnings = newWinnings,
                    trophies = newGold,
                    winPctOverride = null
                )
            }
        }
        return sortLeaderboard(byKey.values.toList(), awardsAfter)
    }

    fun sortLeaderboard(
        list: List<AllTimePlayer>,
        awardsByPlayer: Map<String, EarnedAwards> = emptyMap()
    ): List<AllTimePlayer> {
        return list.sortedWith(
            compareByDescending<AllTimePlayer> { p ->
                awardsByPlayer[p.name.trim().lowercase(Locale.getDefault())]?.goldCount ?: 0
            }
                .thenByDescending { p ->
                    awardsByPlayer[p.name.trim().lowercase(Locale.getDefault())]?.silverCount ?: 0
                }
                .thenByDescending { p ->
                    awardsByPlayer[p.name.trim().lowercase(Locale.getDefault())]?.bronzeCount ?: 0
                }
                .thenByDescending { it.allTimePoints }
                .thenByDescending { it.displayWinPct }
                .thenBy { it.name.lowercase(Locale.getDefault()) }
        )
    }

    /**
     * Computes each player's current consecutive streak from completed league rounds (ignoring idle & unplayed).
     * Positive = win streak (e.g. +3 → 🔥3), Negative = loss streak (e.g. -3 → ❄️3).
     */
    fun computeCurrentStreaks(
        players: List<Player>,
        rounds: List<RoundMatch>
    ): Map<String, Int> {
        val result = mutableMapOf<String, Int>().apply { players.forEach { put(it.id, 0) } }
        rounds.sortedBy { it.roundNumber }.forEach { r ->
            val wt = r.winnerTeam ?: return@forEach
            val winningTeam = when (wt) {
                0 -> r.teamA
                1 -> r.teamB
                2 -> r.teamC
                else -> emptyList()
            }
            val active = (r.teamA + r.teamB + r.teamC).distinct()
            val idleSet = r.allIdlePlayerIds.toSet()
            active.forEach { pid ->
                if (pid in idleSet) return@forEach
                val won = pid in winningTeam
                val cur = result[pid] ?: 0
                result[pid] = if (won) {
                    if (cur >= 0) cur + 1 else 1
                } else {
                    if (cur <= 0) cur - 1 else -1
                }
            }
        }
        return result
    }

    /**
     * Computes dynamic Pair Chemistry & Head-to-Head stats from completed rounds in the current league
     * (ignoring idle and unplayed rounds). Also tracks breaksCount and current/best win streaks.
     */
    fun computePlayerChemistry(
        players: List<Player>,
        rounds: List<RoundMatch>
    ): Map<String, PlayerChemistry> {
        val nameById = players.associate { it.id to it.name }
        val totalWins = mutableMapOf<String, Int>().apply { players.forEach { put(it.id, 0) } }
        val totalLosses = mutableMapOf<String, Int>().apply { players.forEach { put(it.id, 0) } }
        val breaks = mutableMapOf<String, Int>().apply { players.forEach { put(it.id, 0) } }
        val curStreak = mutableMapOf<String, Int>().apply { players.forEach { put(it.id, 0) } }
        val bestWinStreak = mutableMapOf<String, Int>().apply { players.forEach { put(it.id, 0) } }

        // player -> other -> Pair(wins, losses)
        val partnerWL = mutableMapOf<String, MutableMap<String, Pair<Int, Int>>>()
        val oppWL = mutableMapOf<String, MutableMap<String, Pair<Int, Int>>>()
        players.forEach {
            partnerWL[it.id] = mutableMapOf()
            oppWL[it.id] = mutableMapOf()
        }

        rounds.sortedBy { it.roundNumber }.forEach { r ->
            r.breakerId?.let { bid ->
                if (bid in breaks) breaks[bid] = (breaks[bid] ?: 0) + 1
            }
            val wt = r.winnerTeam ?: return@forEach
            val winningTeam = when (wt) {
                0 -> r.teamA
                1 -> r.teamB
                2 -> r.teamC
                else -> emptyList()
            }
            val idleSet = r.allIdlePlayerIds.toSet()
            val teams = listOf(r.teamA, r.teamB, r.teamC).filter { it.isNotEmpty() }
            val active = (r.teamA + r.teamB + r.teamC).distinct().filter { it !in idleSet }

            active.forEach { pid ->
                val won = pid in winningTeam
                if (won) {
                    totalWins[pid] = (totalWins[pid] ?: 0) + 1
                    val s = (curStreak[pid] ?: 0).let { if (it >= 0) it + 1 else 1 }
                    curStreak[pid] = s
                    if (s > (bestWinStreak[pid] ?: 0)) bestWinStreak[pid] = s
                } else {
                    totalLosses[pid] = (totalLosses[pid] ?: 0) + 1
                    val s = (curStreak[pid] ?: 0).let { if (it <= 0) it - 1 else -1 }
                    curStreak[pid] = s
                }
            }

            // Teammates & opponents
            teams.forEach { team ->
                val cleanTeam = team.filter { it !in idleSet }
                val teamWon = cleanTeam.any { it in winningTeam }
                val opponents = active.filter { it !in cleanTeam }
                for (p in cleanTeam) {
                    for (mate in cleanTeam) {
                        if (mate == p) continue
                        val cur = partnerWL[p]?.get(mate) ?: (0 to 0)
                        partnerWL[p]?.put(mate, if (teamWon) (cur.first + 1) to cur.second else cur.first to (cur.second + 1))
                    }
                    for (opp in opponents) {
                        val cur = oppWL[p]?.get(opp) ?: (0 to 0)
                        oppWL[p]?.put(opp, if (teamWon) (cur.first + 1) to cur.second else cur.first to (cur.second + 1))
                    }
                }
            }
        }

        return players.associate { p ->
            val pid = p.id
            val w = totalWins[pid] ?: 0
            val l = totalLosses[pid] ?: 0
            val pct = if (w + l > 0) (w * 100.0) / (w + l) else 0.0

            val partners = partnerWL[pid].orEmpty().map { (otherId, wl) ->
                val opct = if (wl.first + wl.second > 0) (wl.first * 100.0) / (wl.first + wl.second) else 0.0
                PairStat(otherId, nameById[otherId] ?: "?", wl.first, wl.second, opct)
            }.sortedWith(compareByDescending<PairStat> { it.winPct }.thenByDescending { it.wins }.thenBy { it.otherPlayerName })

            val opponents = oppWL[pid].orEmpty().map { (otherId, wl) ->
                val opct = if (wl.first + wl.second > 0) (wl.first * 100.0) / (wl.first + wl.second) else 0.0
                PairStat(otherId, nameById[otherId] ?: "?", wl.first, wl.second, opct)
            }.sortedWith(compareBy<PairStat> { it.winPct }.thenByDescending { it.losses }.thenBy { it.otherPlayerName })

            val bestPartner = partners.firstOrNull { it.played > 0 }
            val favoriteVictim = opponents
                .filter { it.wins > 0 }
                .sortedWith(compareByDescending<PairStat> { it.winPct }.thenByDescending { it.wins }.thenBy { it.losses })
                .firstOrNull()
            // True Nemesis: MUST have at least 1 loss against them AND a losing record (< 50% win rate)
            val nemesis = opponents
                .filter { it.losses > 0 && it.winPct < 50.0 }
                .minWithOrNull(compareBy<PairStat> { it.winPct }.thenByDescending { it.losses }.thenBy { it.otherPlayerName })

            pid to PlayerChemistry(
                playerId = pid,
                playerName = p.name,
                totalWins = w,
                totalLosses = l,
                winPct = pct,
                breaksCount = breaks[pid] ?: 0,
                currentStreak = curStreak[pid] ?: 0,
                bestStreak = bestWinStreak[pid] ?: 0,
                nightsPlayed = 1,
                bestPartner = bestPartner,
                favoriteVictim = favoriteVictim,
                nemesis = nemesis,
                partnerBreakdown = partners,
                opponentBreakdown = opponents
            )
        }
    }

    /**
     * Dynamically aggregates All-Time player stats across ALL tournaments saved in History
     * (matched by trimmed lowercase name, zero schema changes).
     */
    fun aggregateAllTimeFromHistory(history: List<TournamentSnapshot>): List<AggregatedHistoryRow> {
        val awardsByPlayer = computeEarnedAwards(history)
        val displayNames = mutableMapOf<String, String>()
        val winsMap = mutableMapOf<String, Int>()
        val lossesMap = mutableMapOf<String, Int>()
        val tourneyCount = mutableMapOf<String, Int>()
        val curStreak = mutableMapOf<String, Int>()
        val bestStreak = mutableMapOf<String, Int>()

        // Walk chronologically (oldest -> newest) for accurate win streak tracking
        val chrono = history.filter { !it.isArchivedEarly }.sortedBy { it.dateMillis }
        chrono.forEach { snap ->
            val nameById = snap.players.associate { it.id to it.name }
            snap.players.forEach { p ->
                val key = p.name.trim().lowercase(Locale.getDefault())
                if (key.isEmpty()) return@forEach
                displayNames[key] = p.name.trim()
                tourneyCount[key] = (tourneyCount[key] ?: 0) + 1
            }

            // League rounds
            snap.rounds.sortedBy { it.roundNumber }.forEach { r ->
                val wt = r.winnerTeam ?: return@forEach
                val winningTeam = when (wt) {
                    0 -> r.teamA
                    1 -> r.teamB
                    2 -> r.teamC
                    else -> emptyList()
                }
                val idleSet = r.allIdlePlayerIds.toSet()
                val active = (r.teamA + r.teamB + r.teamC).distinct().filter { it !in idleSet }
                active.forEach { pid ->
                    val name = nameById[pid] ?: return@forEach
                    val key = name.trim().lowercase(Locale.getDefault())
                    val won = pid in winningTeam
                    if (won) {
                        winsMap[key] = (winsMap[key] ?: 0) + 1
                        val s = (curStreak[key] ?: 0).let { if (it >= 0) it + 1 else 1 }
                        curStreak[key] = s
                        if (s > (bestStreak[key] ?: 0)) bestStreak[key] = s
                    } else {
                        lossesMap[key] = (lossesMap[key] ?: 0) + 1
                        val s = (curStreak[key] ?: 0).let { if (it <= 0) it - 1 else -1 }
                        curStreak[key] = s
                    }
                }
            }

            // Tiebreakers
            snap.tiebreakerMatches.forEach { tb ->
                val wId = tb.winnerId ?: return@forEach
                val lId = tb.loserId ?: return@forEach
                val wKey = (nameById[wId] ?: return@forEach).trim().lowercase(Locale.getDefault())
                val lKey = (nameById[lId] ?: return@forEach).trim().lowercase(Locale.getDefault())
                winsMap[wKey] = (winsMap[wKey] ?: 0) + 1
                lossesMap[lKey] = (lossesMap[lKey] ?: 0) + 1
                val ws = (curStreak[wKey] ?: 0).let { if (it >= 0) it + 1 else 1 }
                curStreak[wKey] = ws
                if (ws > (bestStreak[wKey] ?: 0)) bestStreak[wKey] = ws
                val ls = (curStreak[lKey] ?: 0).let { if (it <= 0) it - 1 else -1 }
                curStreak[lKey] = ls
            }

            // Playoffs
            snap.playoffs?.let { b ->
                listOf(b.qualifier1, b.eliminator, b.qualifier2, b.grandFinal).forEach { m ->
                    val wId = m.winnerId ?: return@forEach
                    val lId = m.loserId ?: return@forEach
                    val wKey = (nameById[wId] ?: return@forEach).trim().lowercase(Locale.getDefault())
                    val lKey = (nameById[lId] ?: return@forEach).trim().lowercase(Locale.getDefault())
                    winsMap[wKey] = (winsMap[wKey] ?: 0) + 1
                    lossesMap[lKey] = (lossesMap[lKey] ?: 0) + 1
                    val ws = (curStreak[wKey] ?: 0).let { if (it >= 0) it + 1 else 1 }
                    curStreak[wKey] = ws
                    if (ws > (bestStreak[wKey] ?: 0)) bestStreak[wKey] = ws
                    val ls = (curStreak[lKey] ?: 0).let { if (it <= 0) it - 1 else -1 }
                    curStreak[lKey] = ls
                }
            }
        }

        return displayNames.keys.map { key ->
            val w = winsMap[key] ?: 0
            val l = lossesMap[key] ?: 0
            val pct = if (w + l > 0) (w * 100.0) / (w + l) else 0.0
            AggregatedHistoryRow(
                playerName = displayNames[key] ?: key,
                normalizedKey = key,
                wins = w,
                losses = l,
                winPct = pct,
                tournamentsPlayed = tourneyCount[key] ?: 0,
                currentStreak = curStreak[key] ?: 0,
                bestStreak = bestStreak[key] ?: 0,
                awards = awardsByPlayer[key] ?: EarnedAwards()
            )
        }.sortedWith(
            compareByDescending<AggregatedHistoryRow> { it.awards.goldCount }
                .thenByDescending { it.awards.silverCount }
                .thenByDescending { it.awards.bronzeCount }
                .thenByDescending { it.winPct }
                .thenByDescending { it.wins }
                .thenBy { it.playerName.lowercase(Locale.getDefault()) }
        )
    }

    /**
     * Builds a complete career chemistry card for a player across ALL completed tournaments
     * in History (league rounds + tiebreakers + playoffs), aligning W–L, WIN%, and streaks
     * with `aggregateAllTimeFromHistory` / the ALL-TIME leaderboard.
     * Optionally includes the active unarchived tournament when viewing live night context.
     */
    fun computeCareerChemistry(
        targetPlayerName: String,
        activeTournament: TournamentState?,
        history: List<TournamentSnapshot>,
        includeActiveTournament: Boolean = false
    ): PlayerChemistry {
        val targetKey = targetPlayerName.trim().lowercase(Locale.getDefault())
        val awardsByPlayer = computeEarnedAwards(history)
        val awards = awardsByPlayer[targetKey] ?: EarnedAwards()

        data class CareerSource(
            val players: List<Player>,
            val rounds: List<RoundMatch>,
            val tiebreakers: List<TiebreakerMatch>,
            val playoffs: PlayoffBracket?
        )

        val sources = buildList {
            history.filter { !it.isArchivedEarly }.sortedBy { it.dateMillis }.forEach { snap ->
                add(CareerSource(snap.players, snap.rounds, snap.tiebreakerMatches, snap.playoffs))
            }
            if (includeActiveTournament && activeTournament != null &&
                (activeTournament.archivedHistoryId == null || history.none { it.id == activeTournament.archivedHistoryId })
            ) {
                add(
                    CareerSource(
                        activeTournament.players,
                        activeTournament.rounds,
                        activeTournament.tiebreakerMatches,
                        activeTournament.playoffs
                    )
                )
            }
        }

        var wins = 0
        var losses = 0
        var breaks = 0
        var curStreak = 0
        var bestStreak = 0
        var nights = 0

        val partnerWL = mutableMapOf<String, Pair<Int, Int>>()
        val oppWL = mutableMapOf<String, Pair<Int, Int>>()
        val displayByKey = mutableMapOf<String, String>()

        fun recordSoloMatch(winnerId: String, loserId: String, targetId: String, nameById: Map<String, String>) {
            val isTargetWin = winnerId == targetId
            val isTargetLoss = loserId == targetId
            if (!isTargetWin && !isTargetLoss) return
            if (isTargetWin) {
                wins += 1
                curStreak = if (curStreak >= 0) curStreak + 1 else 1
                if (curStreak > bestStreak) bestStreak = curStreak
            } else {
                losses += 1
                curStreak = if (curStreak <= 0) curStreak - 1 else -1
            }
            val oppId = if (isTargetWin) loserId else winnerId
            val oppName = nameById[oppId] ?: return
            val oKey = oppName.trim().lowercase(Locale.getDefault())
            displayByKey[oKey] = oppName
            val cur = oppWL[oKey] ?: (0 to 0)
            oppWL[oKey] = if (isTargetWin) (cur.first + 1) to cur.second else cur.first to (cur.second + 1)
        }

        sources.forEach { src ->
            val players = src.players
            val rounds = src.rounds
            val nameById = players.associate { it.id to it.name }
            val matchingPlayer = players.firstOrNull { it.name.trim().lowercase(Locale.getDefault()) == targetKey }
                ?: return@forEach
            nights += 1
            val targetId = matchingPlayer.id

            rounds.sortedBy { it.roundNumber }.forEach { r ->
                if (r.breakerId == targetId) breaks += 1
                val wt = r.winnerTeam ?: return@forEach
                val winningTeam = when (wt) {
                    0 -> r.teamA
                    1 -> r.teamB
                    2 -> r.teamC
                    else -> emptyList()
                }
                val idleSet = r.allIdlePlayerIds.toSet()
                if (targetId in idleSet) return@forEach
                val teams = listOf(r.teamA, r.teamB, r.teamC).filter { it.isNotEmpty() }
                val myTeam = teams.firstOrNull { targetId in it } ?: return@forEach
                val active = (r.teamA + r.teamB + r.teamC).distinct().filter { it !in idleSet }
                val won = targetId in winningTeam

                if (won) {
                    wins += 1
                    curStreak = if (curStreak >= 0) curStreak + 1 else 1
                    if (curStreak > bestStreak) bestStreak = curStreak
                } else {
                    losses += 1
                    curStreak = if (curStreak <= 0) curStreak - 1 else -1
                }

                myTeam.filter { it != targetId && it !in idleSet }.forEach { mateId ->
                    val mateName = nameById[mateId] ?: return@forEach
                    val mKey = mateName.trim().lowercase(Locale.getDefault())
                    displayByKey[mKey] = mateName
                    val cur = partnerWL[mKey] ?: (0 to 0)
                    partnerWL[mKey] = if (won) (cur.first + 1) to cur.second else cur.first to (cur.second + 1)
                }
                active.filter { it !in myTeam }.forEach { oppId ->
                    val oppName = nameById[oppId] ?: return@forEach
                    val oKey = oppName.trim().lowercase(Locale.getDefault())
                    displayByKey[oKey] = oppName
                    val cur = oppWL[oKey] ?: (0 to 0)
                    oppWL[oKey] = if (won) (cur.first + 1) to cur.second else cur.first to (cur.second + 1)
                }
            }

            // Tiebreakers (matches aggregateAllTimeFromHistory)
            src.tiebreakers.forEach { tb ->
                val wId = tb.winnerId ?: return@forEach
                val lId = tb.loserId ?: return@forEach
                recordSoloMatch(wId, lId, targetId, nameById)
            }

            // Playoffs (Q1, Eliminator, Q2, Grand Final — matches aggregateAllTimeFromHistory)
            src.playoffs?.let { b ->
                listOf(b.qualifier1, b.eliminator, b.qualifier2, b.grandFinal).forEach { m ->
                    val wId = m.winnerId ?: return@forEach
                    val lId = m.loserId ?: return@forEach
                    recordSoloMatch(wId, lId, targetId, nameById)
                }
            }
        }

        val partners = partnerWL.map { (k, wl) ->
            val p = if (wl.first + wl.second > 0) (wl.first * 100.0) / (wl.first + wl.second) else 0.0
            PairStat(k, displayByKey[k] ?: k, wl.first, wl.second, p)
        }.sortedWith(compareByDescending<PairStat> { it.winPct }.thenByDescending { it.wins }.thenBy { it.otherPlayerName })

        val opponents = oppWL.map { (k, wl) ->
            val p = if (wl.first + wl.second > 0) (wl.first * 100.0) / (wl.first + wl.second) else 0.0
            PairStat(k, displayByKey[k] ?: k, wl.first, wl.second, p)
        }.sortedWith(compareBy<PairStat> { it.winPct }.thenByDescending { it.losses }.thenBy { it.otherPlayerName })

        val bestPartner = partners.firstOrNull { it.played > 0 }
        val favoriteVictim = opponents
            .filter { it.wins > 0 }
            .sortedWith(compareByDescending<PairStat> { it.winPct }.thenByDescending { it.wins }.thenBy { it.losses })
            .firstOrNull()
        val nemesis = opponents
            .filter { it.losses > 0 && it.winPct < 50.0 }
            .minWithOrNull(compareBy<PairStat> { it.winPct }.thenByDescending { it.losses }.thenBy { it.otherPlayerName })

        val winPct = if (wins + losses > 0) (wins * 100.0) / (wins + losses) else 0.0
        return PlayerChemistry(
            playerId = targetKey,
            playerName = targetPlayerName,
            totalWins = wins,
            totalLosses = losses,
            winPct = winPct,
            breaksCount = breaks,
            currentStreak = curStreak,
            bestStreak = bestStreak,
            nightsPlayed = nights,
            awards = awards,
            bestPartner = bestPartner,
            favoriteVictim = favoriteVictim,
            nemesis = nemesis,
            partnerBreakdown = partners,
            opponentBreakdown = opponents
        )
    }

    /**
     * Computes direct Head-to-Head & Partnership record between any two players across
     * completed History snapshots AND the current active tournament (deduplicated by snapshot ID).
     */
    fun computeH2HComparison(
        playerAName: String,
        playerBName: String,
        activeTournament: TournamentState?,
        history: List<TournamentSnapshot>
    ): H2HComparison {
        val keyA = playerAName.trim().lowercase(Locale.getDefault())
        val keyB = playerBName.trim().lowercase(Locale.getDefault())

        var winsA = 0
        var winsB = 0
        var partnerWins = 0
        var partnerLosses = 0
        val formA = mutableListOf<Boolean>()

        val sources = buildList {
            history.filter { !it.isArchivedEarly }.sortedBy { it.dateMillis }.forEach { snap ->
                add(Triple(snap.players, snap.rounds, snap.tiebreakerMatches))
            }
            if (activeTournament != null &&
                (activeTournament.archivedHistoryId == null || history.none { it.id == activeTournament.archivedHistoryId })
            ) {
                add(Triple(activeTournament.players, activeTournament.rounds, activeTournament.tiebreakerMatches))
            }
        }

        sources.forEach { (players, rounds, tbs) ->
            val idA = players.firstOrNull { it.name.trim().lowercase(Locale.getDefault()) == keyA }?.id
                ?: return@forEach
            val idB = players.firstOrNull { it.name.trim().lowercase(Locale.getDefault()) == keyB }?.id
                ?: return@forEach

            rounds.sortedBy { it.roundNumber }.forEach { r ->
                val wt = r.winnerTeam ?: return@forEach
                val winningTeam = when (wt) {
                    0 -> r.teamA
                    1 -> r.teamB
                    2 -> r.teamC
                    else -> emptyList()
                }
                val idleSet = r.allIdlePlayerIds.toSet()
                if (idA in idleSet || idB in idleSet) return@forEach

                val teams = listOf(r.teamA, r.teamB, r.teamC).filter { it.isNotEmpty() }
                val teamAOf = teams.firstOrNull { idA in it }
                val teamBOf = teams.firstOrNull { idB in it }
                if (teamAOf == null || teamBOf == null) return@forEach

                if (teamAOf === teamBOf) {
                    val won = idA in winningTeam
                    if (won) partnerWins += 1 else partnerLosses += 1
                } else {
                    val aWon = idA in winningTeam
                    val bWon = idB in winningTeam
                    if (aWon && !bWon) {
                        winsA += 1
                        formA += true
                    } else if (bWon && !aWon) {
                        winsB += 1
                        formA += false
                    }
                }
            }

            tbs.forEach { tb ->
                val w = tb.winnerId ?: return@forEach
                if (tb.involvesPair(idA, idB)) {
                    if (w == idA) {
                        winsA += 1
                        formA += true
                    } else if (w == idB) {
                        winsB += 1
                        formA += false
                    }
                }
            }
        }

        return H2HComparison(
            playerAName = playerAName,
            playerBName = playerBName,
            winsA = winsA,
            winsB = winsB,
            partnerWins = partnerWins,
            partnerLosses = partnerLosses,
            recentFormA = formA.takeLast(8)
        )
    }
}
