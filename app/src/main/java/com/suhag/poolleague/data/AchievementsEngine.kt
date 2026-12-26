package com.suhag.poolleague.data

import java.util.Locale

object AchievementsEngine {

    val ALL_ACHIEVEMENTS: List<AchievementDef> = listOf(
        // F1 (5)
        AchievementDef(
            id = "f1_pole_position",
            title = "POLE POSITION",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "Finished #1 in the league stage"
        ),
        AchievementDef(
            id = "f1_grand_chelem",
            title = "GRAND CHELEM",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "#1 league seed, won Q1, and won the Grand Final"
        ),
        AchievementDef(
            id = "f1_fastest_lap",
            title = "FASTEST LAP",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "Attributed a BREAK & RUN tag"
        ),
        AchievementDef(
            id = "f1_undercut",
            title = "UNDERCUT",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "Won a tiebreaker or lower-seed playoff match"
        ),
        AchievementDef(
            id = "f1_dnf",
            title = "DNF",
            category = AchievementCategory.F1,
            type = AchievementType.MANUAL,
            description = "Early exit or unforgettable scratch-out"
        ),

        // Football (7)
        AchievementDef(
            id = "fb_treble",
            title = "TREBLE",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Won 3+ Grand Final trophies"
        ),
        AchievementDef(
            id = "fb_invincible",
            title = "INVINCIBLE",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Unbeaten league stage (0 losses, 3+ games)"
        ),
        AchievementDef(
            id = "fb_hat_trick",
            title = "HAT-TRICK",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "3+ consecutive wins in a night"
        ),
        AchievementDef(
            id = "fb_giant_killer",
            title = "GIANT KILLER",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Beat the #1 seed or defending champion in playoffs"
        ),
        AchievementDef(
            id = "fb_remontada",
            title = "REMONTADA",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "REVERSE SWEEP tag or won Final after losing Q1"
        ),
        AchievementDef(
            id = "fb_wooden_spoon",
            title = "WOODEN SPOON",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Finished dead last in a completed tournament"
        ),
        AchievementDef(
            id = "fb_puskas",
            title = "PUSKAS",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.MANUAL,
            description = "Shot of the night (impossible bank or combo)"
        ),

        // Clash Royale (4)
        AchievementDef(
            id = "cr_three_crown",
            title = "THREE CROWN",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "3+ podium finishes or 3 CLEAN SHEET tags"
        ),
        AchievementDef(
            id = "cr_hee_hee_hee_haw",
            title = "HEE HEE HEE HAW",
            category = AchievementCategory.CLASH,
            type = AchievementType.MANUAL,
            description = "Peak pool-hall banter or brutal mind game"
        ),
        AchievementDef(
            id = "cr_mid_ladder_menace",
            title = "MID-LADDER MENACE",
            category = AchievementCategory.CLASH,
            type = AchievementType.MANUAL,
            description = "Chaotic style that disrupts everyone's rhythm"
        ),
        AchievementDef(
            id = "cr_royal_champion",
            title = "ROYAL CHAMPION",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "Defended the cup in back-to-back tournaments"
        ),

        // MLBB (5)
        AchievementDef(
            id = "mlbb_maniac",
            title = "MANIAC",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "4+ consecutive wins in a streak"
        ),
        AchievementDef(
            id = "mlbb_savage",
            title = "SAVAGE",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "5+ consecutive wins in a streak"
        ),
        AchievementDef(
            id = "mlbb_comeback_is_real",
            title = "COMEBACK IS REAL",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "CLUTCH tag or won tiebreaker to reach the Final"
        ),
        AchievementDef(
            id = "mlbb_mvp_loss",
            title = "MVP LOSS",
            category = AchievementCategory.MLBB,
            type = AchievementType.MANUAL,
            description = "Played lights-out and still dropped the night"
        ),
        AchievementDef(
            id = "mlbb_chocolate",
            title = "CHOCOLATE",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "Finished in the prank-badge zone (4th–6th)"
        ),

        // Minecraft (4)
        AchievementDef(
            id = "mc_bedrock",
            title = "BEDROCK",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "Played in 5+ completed nights"
        ),
        AchievementDef(
            id = "mc_netherite",
            title = "NETHERITE",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "15+ all-time wins or 2+ Gold cups"
        ),
        AchievementDef(
            id = "mc_cover_me",
            title = "ADVANCEMENT: COVER ME",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "Collected Gold, Silver, and Bronze trophies"
        ),
        AchievementDef(
            id = "mc_creeper",
            title = "CREEPER",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.MANUAL,
            description = "Silent spoiler who ruined someone's run"
        )
    )

    val DEF_BY_ID: Map<String, AchievementDef> = ALL_ACHIEVEMENTS.associateBy { it.id }

    /**
     * Deterministically computes all AUTO + MANUAL unlocks from History, Active Tournament,
     * Tiebreakers, Playoffs, attributed `tagTargets`, and saved `manualAchievements`.
     * Never drifts when tournaments are deleted or rolled back.
     */
    fun computeUnlocks(
        history: List<TournamentSnapshot>,
        activeTournament: TournamentState?,
        manualAchievements: List<ManualAchievementAward>
    ): Map<String, List<AchievementUnlock>> {
        val displayNames = mutableMapOf<String, String>()
        val unlockedMap = mutableMapOf<String, MutableMap<String, Int>>() // achievementId -> (playerKey -> count)

        fun registerName(raw: String): String {
            val clean = raw.trim()
            val key = clean.lowercase(Locale.getDefault())
            if (key.isNotEmpty()) displayNames.putIfAbsent(key, clean)
            return key
        }

        fun unlock(achievementId: String, key: String, inc: Int = 1) {
            if (key.isEmpty()) return
            val inner = unlockedMap.getOrPut(achievementId) { mutableMapOf() }
            inner[key] = (inner[key] ?: 0) + inc
        }

        // Track cumulative counters across completed History tournaments
        val awardsByPlayer = TournamentEngine.computeEarnedAwards(history)
        val completedHistory = history.filter { !it.isArchivedEarly }.sortedBy { it.dateMillis }
        val nightsPlayed = mutableMapOf<String, Int>()
        val totalWins = mutableMapOf<String, Int>()
        val tagCounts = mutableMapOf<String, MutableMap<String, Int>>() // playerKey -> (normalizedTag -> count)
        val bestStreak = mutableMapOf<String, Int>()

        fun addTag(key: String, tag: String) {
            if (key.isEmpty()) return
            val norm = normalizeMatchTag(tag)
            val m = tagCounts.getOrPut(key) { mutableMapOf() }
            m[norm] = (m[norm] ?: 0) + 1
        }

        fun processRoundsForTagsAndStreaks(players: List<Player>, rounds: List<RoundMatch>) {
            val nameById = players.associate { it.id to it.name }
            val curStreak = mutableMapOf<String, Int>()
            rounds.sortedBy { it.roundNumber }.forEach { r ->
                // Tags with 2v2 attribution
                val allTagKeys = (r.tags + r.tagTargets.keys).distinctBy { normalizeMatchTag(it) }
                allTagKeys.forEach { t ->
                    r.attributedPlayersFor(t).forEach { pid ->
                        val pName = nameById[pid] ?: return@forEach
                        addTag(registerName(pName), t)
                    }
                }
                // Win streaks
                val wt = r.winnerTeam ?: return@forEach
                val winners = when (wt) {
                    0 -> r.teamA
                    1 -> r.teamB
                    2 -> r.teamC
                    else -> emptyList()
                }
                val idleSet = r.allIdlePlayerIds.toSet()
                val active = (r.teamA + r.teamB + r.teamC).distinct().filter { it !in idleSet }
                active.forEach { pid ->
                    val pName = nameById[pid] ?: return@forEach
                    val k = registerName(pName)
                    if (pid in winners) {
                        val s = (curStreak[k] ?: 0).let { if (it >= 0) it + 1 else 1 }
                        curStreak[k] = s
                        if (s > (bestStreak[k] ?: 0)) bestStreak[k] = s
                    } else {
                        curStreak[k] = 0
                    }
                }
            }
        }

        var prevChampKey: String? = null

        completedHistory.forEach { snap ->
            val nameById = snap.players.associate { it.id to it.name }
            snap.players.forEach { p ->
                val k = registerName(p.name)
                nightsPlayed[k] = (nightsPlayed[k] ?: 0) + 1
            }

            // League standings (pre-playoff)
            val leagueOnly = if (snap.rounds.isNotEmpty()) {
                TournamentEngine.computeStandings(snap.players, snap.rounds, emptyList())
            } else {
                snap.standings
            }
            val effectiveStandings = if (snap.rounds.isNotEmpty()) {
                TournamentEngine.computeStandings(snap.players, snap.rounds, snap.tiebreakerMatches)
            } else {
                snap.standings
            }

            val topSeedId = effectiveStandings.firstOrNull()?.playerId
            topSeedId?.let { id ->
                nameById[id]?.let { nm ->
                    val k = registerName(nm)
                    unlock("f1_pole_position", k)
                }
            }

            // Invincible: 0 league losses & >= 3 played
            leagueOnly.forEach { row ->
                if (row.played >= 3 && row.losses == 0) {
                    unlock("fb_invincible", registerName(row.playerName))
                }
                val k = registerName(row.playerName)
                totalWins[k] = (totalWins[k] ?: 0) + row.wins
            }

            // Tags + Streaks inside completed tournament
            processRoundsForTagsAndStreaks(snap.players, snap.rounds)

            // Tiebreaker wins -> Undercut & Comeback check
            val tbWinnerIds = mutableSetOf<String>()
            snap.tiebreakerMatches.forEach { tb ->
                val wId = tb.winnerId ?: return@forEach
                tbWinnerIds += wId
                nameById[wId]?.let { unlock("f1_undercut", registerName(it)) }
            }

            // Playoffs
            val b = snap.playoffs
            if (b != null) {
                val seedIndex = b.seededTop4Ids.withIndex().associate { it.value to it.index }
                val q1Winner = b.qualifier1.winnerId
                val q1Loser = b.qualifier1.loserId
                val elimWinner = b.eliminator.winnerId
                val q2Winner = b.qualifier2.winnerId
                val champId = b.championId

                // Track playoff wins into totalWins
                listOf(b.qualifier1, b.eliminator, b.qualifier2, b.grandFinal).forEach { m ->
                    val wId = m.winnerId ?: return@forEach
                    val lId = m.loserId ?: return@forEach
                    val wName = nameById[wId] ?: return@forEach
                    val wKey = registerName(wName)
                    val lKey = nameById[lId]?.let(::registerName)
                    totalWins[wKey] = (totalWins[wKey] ?: 0) + 1

                    // Undercut: lower seed beat higher seed
                    val ws = seedIndex[wId]
                    val ls = seedIndex[lId]
                    if (ws != null && ls != null && ws > ls) {
                        unlock("f1_undercut", wKey)
                    }

                    // Giant Killer: beat #1 seed or defending champion
                    if ((lId == topSeedId) || (prevChampKey != null && lKey == prevChampKey)) {
                        unlock("fb_giant_killer", wKey)
                    }
                }

                // Grand Chelem: #1 seed, won Q1, won Grand Final
                if (champId != null && champId == topSeedId && champId == q1Winner) {
                    nameById[champId]?.let { unlock("f1_grand_chelem", registerName(it)) }
                }

                // Remontada: won Grand Final after losing Q1
                if (champId != null && champId == q1Loser && champId == q2Winner) {
                    nameById[champId]?.let { unlock("fb_remontada", registerName(it)) }
                }

                // Comeback is Real: won tiebreaker and reached Grand Final
                listOfNotNull(b.grandFinal.playerAId, b.grandFinal.playerBId).forEach { fid ->
                    if (fid in tbWinnerIds) {
                        nameById[fid]?.let { unlock("mlbb_comeback_is_real", registerName(it)) }
                    }
                }

                // Royal Champion: back-to-back titles
                if (champId != null) {
                    val champName = nameById[champId]
                    if (champName != null) {
                        val cKey = registerName(champName)
                        if (prevChampKey != null && prevChampKey == cKey) {
                            unlock("cr_royal_champion", cKey)
                        }
                        prevChampKey = cKey
                    }
                }
            }

            // Placements -> Wooden Spoon & Chocolate
            val placements = TournamentEngine.extractFinalPlacements(snap)
            val totalPlayers = snap.playerCount.coerceAtLeast(placements.size)
            placements.forEach { fp ->
                val k = registerName(fp.playerName)
                if (fp.finalRank == totalPlayers && totalPlayers >= 4) {
                    unlock("fb_wooden_spoon", k)
                }
                if (fp.finalRank in 4..6) {
                    unlock("mlbb_chocolate", k)
                }
            }
        }

        // Also include live active tournament (if not already archived in completedHistory) for instant tag/streak feedback
        if (activeTournament != null &&
            (activeTournament.archivedHistoryId == null || completedHistory.none { it.id == activeTournament.archivedHistoryId })
        ) {
            processRoundsForTagsAndStreaks(activeTournament.players, activeTournament.rounds)
        }

        // Evaluate tag-based & streak-based & cumulative career achievements
        displayNames.keys.forEach { key ->
            val tags = tagCounts[key].orEmpty()
            val streak = bestStreak[key] ?: 0
            val awards = awardsByPlayer[key] ?: EarnedAwards()
            val podiumTotal = awards.goldCount + awards.silverCount + awards.bronzeCount
            val cleanSheets = tags["CLEAN SHEET"] ?: 0

            if ((tags["BREAK & RUN"] ?: 0) >= 1) unlock("f1_fastest_lap", key, tags["BREAK & RUN"] ?: 1)
            if ((tags["REVERSE SWEEP"] ?: 0) >= 1) unlock("fb_remontada", key, tags["REVERSE SWEEP"] ?: 1)
            if ((tags["CLUTCH"] ?: 0) >= 1) unlock("mlbb_comeback_is_real", key, tags["CLUTCH"] ?: 1)

            if (streak >= 3) unlock("fb_hat_trick", key)
            if (streak >= 4) unlock("mlbb_maniac", key)
            if (streak >= 5) unlock("mlbb_savage", key)

            if (awards.goldCount >= 3) unlock("fb_treble", key)
            if (podiumTotal >= 3 || cleanSheets >= 3) unlock("cr_three_crown", key)
            if ((nightsPlayed[key] ?: 0) >= 5) unlock("mc_bedrock", key)
            if ((totalWins[key] ?: 0) >= 15 || awards.goldCount >= 2) unlock("mc_netherite", key)
            if (awards.goldCount >= 1 && awards.silverCount >= 1 && awards.bronzeCount >= 1) {
                unlock("mc_cover_me", key)
            }
        }

        // Manual achievements
        val manualGroups = manualAchievements.groupBy { it.achievementId }

        val result = mutableMapOf<String, List<AchievementUnlock>>()
        ALL_ACHIEVEMENTS.forEach { def ->
            if (def.type == AchievementType.MANUAL) {
                val list = manualGroups[def.id].orEmpty()
                    .groupBy { it.playerKey }
                    .map { (pKey, awards) ->
                        val pName = awards.first().playerName.ifBlank { displayNames[pKey] ?: pKey }
                        AchievementUnlock(
                            achievementId = def.id,
                            playerKey = pKey,
                            playerName = pName,
                            count = awards.size,
                            isManual = true
                        )
                    }
                    .sortedBy { it.playerName.lowercase(Locale.getDefault()) }
                result[def.id] = list
            } else {
                val list = unlockedMap[def.id].orEmpty().map { (pKey, count) ->
                    AchievementUnlock(
                        achievementId = def.id,
                        playerKey = pKey,
                        playerName = displayNames[pKey] ?: pKey,
                        count = count,
                        isManual = false
                    )
                }.sortedBy { it.playerName.lowercase(Locale.getDefault()) }
                result[def.id] = list
            }
        }
        return result
    }

    /**
     * Compact per-player summary for the Player Career card (`AUTO: X`, `MANUAL: Y`, titles).
     */
    fun summarizeForPlayer(
        playerName: String,
        unlocksByAchievement: Map<String, List<AchievementUnlock>>
    ): PlayerAchievementSummary {
        val key = playerName.trim().lowercase(Locale.getDefault())
        var autoCount = 0
        var manualCount = 0
        val titles = mutableListOf<String>()
        ALL_ACHIEVEMENTS.forEach { def ->
            val hit = unlocksByAchievement[def.id]?.any { it.playerKey == key } == true
            if (hit) {
                if (def.type == AchievementType.MANUAL) manualCount++ else autoCount++
                titles += def.title
            }
        }
        return PlayerAchievementSummary(
            autoCount = autoCount,
            manualCount = manualCount,
            unlockedTitles = titles
        )
    }
}
