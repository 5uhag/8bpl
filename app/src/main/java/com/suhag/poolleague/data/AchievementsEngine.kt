package com.suhag.poolleague.data

import java.util.Locale

object AchievementsEngine {

    /**
     * Exact 50-badge catalog: 30 AUTO (60%) + 20 MANUAL (40%) across 6 categories.
     * Existing saved MANUAL badge IDs (`f1_dnf`, `fb_puskas`, `cr_hee_hee_hee_haw`,
     * `cr_mid_ladder_menace`, `mlbb_mvp_loss`, `mc_creeper`) are strictly preserved.
     */
    val ALL_ACHIEVEMENTS: List<AchievementDef> = listOf(
        // ---- CRICKET (10: 6 AUTO + 4 MANUAL) ----
        AchievementDef(
            id = "crk_centurion",
            title = "CENTURION",
            category = AchievementCategory.CRICKET,
            type = AchievementType.AUTO,
            description = "10+ all-time career wins"
        ),
        AchievementDef(
            id = "crk_mr_360",
            title = "MR 360",
            category = AchievementCategory.CRICKET,
            type = AchievementType.AUTO,
            description = "Attributed 2+ different shot tags (BANK, COMBO, BREAK & RUN)"
        ),
        AchievementDef(
            id = "crk_powerplay",
            title = "POWERPLAY",
            category = AchievementCategory.CRICKET,
            type = AchievementType.AUTO,
            description = "Won the opening round (RD 01) in 2+ nights"
        ),
        AchievementDef(
            id = "crk_death_overs",
            title = "DEATH OVERS",
            category = AchievementCategory.CRICKET,
            type = AchievementType.AUTO,
            description = "Won Qualifier 2 or Grand Final in a completed night"
        ),
        AchievementDef(
            id = "crk_super_over",
            title = "SUPER OVER",
            category = AchievementCategory.CRICKET,
            type = AchievementType.AUTO,
            description = "Won a playable Tiebreaker frame"
        ),
        AchievementDef(
            id = "crk_orange_cap",
            title = "ORANGE CAP",
            category = AchievementCategory.CRICKET,
            type = AchievementType.AUTO,
            description = "Top league-stage scorer (most points) in a night"
        ),
        AchievementDef(
            id = "crk_golden_duck",
            title = "GOLDEN DUCK",
            category = AchievementCategory.CRICKET,
            type = AchievementType.MANUAL,
            description = "Lost on an early scratch or instant exit"
        ),
        AchievementDef(
            id = "crk_thala_finish",
            title = "THALA FINISH",
            category = AchievementCategory.CRICKET,
            type = AchievementType.MANUAL,
            description = "Ice-cold final 8-ball winner under pressure"
        ),
        AchievementDef(
            id = "crk_partner_carry",
            title = "PARTNER CARRY",
            category = AchievementCategory.CRICKET,
            type = AchievementType.MANUAL,
            description = "Carried the entire 2v2 frame solo"
        ),
        AchievementDef(
            id = "crk_no_ball",
            title = "NO BALL",
            category = AchievementCategory.CRICKET,
            type = AchievementType.MANUAL,
            description = "Costly foul or scratch that gifted a free turn"
        ),

        // ---- F1 (9: 5 AUTO + 4 MANUAL) ----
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
            id = "f1_undercut",
            title = "UNDERCUT",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "Won a tiebreaker or lower-seed playoff match"
        ),
        AchievementDef(
            id = "f1_fastest_lap",
            title = "FASTEST LAP",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "Attributed a BREAK & RUN tag"
        ),
        AchievementDef(
            id = "f1_consistency",
            title = "CONSISTENCY",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "Finished Top 3 in 2+ completed nights"
        ),
        AchievementDef(
            id = "f1_dnf",
            title = "DNF",
            category = AchievementCategory.F1,
            type = AchievementType.MANUAL,
            description = "Early exit or unforgettable scratch-out"
        ),
        AchievementDef(
            id = "f1_smooth_operator",
            title = "SMOOTH OPERATOR",
            category = AchievementCategory.F1,
            type = AchievementType.MANUAL,
            description = "Clean cue control and effortless table run"
        ),
        AchievementDef(
            id = "f1_box_box",
            title = "BOX BOX",
            category = AchievementCategory.F1,
            type = AchievementType.MANUAL,
            description = "Classic timeout, snack run, or chalk panic"
        ),
        AchievementDef(
            id = "f1_safety_car",
            title = "SAFETY CAR",
            category = AchievementCategory.F1,
            type = AchievementType.MANUAL,
            description = "Slowed the whole night down with tactical defense"
        ),

        // ---- FOOTBALL (9: 5 AUTO + 4 MANUAL) ----
        AchievementDef(
            id = "fb_hat_trick",
            title = "HAT-TRICK",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "3+ consecutive wins in a night"
        ),
        AchievementDef(
            id = "fb_invincible",
            title = "INVINCIBLES",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Unbeaten league stage (0 losses, 3+ games)"
        ),
        AchievementDef(
            id = "fb_ballon_dor",
            title = "BALLON D'OR",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Won 2+ Grand Final trophies"
        ),
        AchievementDef(
            id = "fb_golden_boot",
            title = "GOLDEN BOOT",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Won 1+ Grand Final trophy or 12+ career wins"
        ),
        AchievementDef(
            id = "fb_park_the_bus",
            title = "PARK THE BUS",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Attributed a CLEAN SHEET tag"
        ),
        AchievementDef(
            id = "fb_puskas",
            title = "PUSKAS",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.MANUAL,
            description = "Shot of the night (impossible bank or combo)"
        ),
        AchievementDef(
            id = "fb_own_goal",
            title = "OWN GOAL",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.MANUAL,
            description = "Potted opponent's ball or handed them the 8-ball"
        ),
        AchievementDef(
            id = "fb_red_card",
            title = "RED CARD",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.MANUAL,
            description = "Worst foul or rule violation of the session"
        ),
        AchievementDef(
            id = "fb_remontada",
            title = "REMONTADA",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.MANUAL,
            description = "Iconic comeback from dead and buried"
        ),

        // ---- CLASH ROYALE (8: 5 AUTO + 3 MANUAL) ----
        AchievementDef(
            id = "cr_three_crown",
            title = "THREE CROWN",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "3+ podium finishes or 3 CLEAN SHEET tags"
        ),
        AchievementDef(
            id = "cr_clutch_log",
            title = "CLUTCH LOG",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "Attributed a CLUTCH tag"
        ),
        AchievementDef(
            id = "cr_reverse_sweep",
            title = "REVERSE SWEEP",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "REVERSE SWEEP tag or won Final after losing Q1"
        ),
        AchievementDef(
            id = "cr_arena_vet",
            title = "ARENA VET",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "Played in 3+ completed nights"
        ),
        AchievementDef(
            id = "cr_win_streak",
            title = "WIN STREAK",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "2+ consecutive wins in a league run"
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
            id = "cr_elixir_leak",
            title = "ELIXIR LEAK",
            category = AchievementCategory.CLASH,
            type = AchievementType.MANUAL,
            description = "Overthought an easy shot and gave away control"
        ),

        // ---- MLBB (7: 5 AUTO + 2 MANUAL) ----
        AchievementDef(
            id = "mlbb_savage",
            title = "SAVAGE",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "5+ consecutive wins in a streak"
        ),
        AchievementDef(
            id = "mlbb_maniac",
            title = "MANIAC",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "4+ consecutive wins in a streak"
        ),
        AchievementDef(
            id = "mlbb_unstoppable",
            title = "UNSTOPPABLE",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "60%+ win rate across a completed night (4+ games)"
        ),
        AchievementDef(
            id = "mlbb_first_blood",
            title = "FIRST BLOOD",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "Won Round 1 of any league night"
        ),
        AchievementDef(
            id = "mlbb_team_player",
            title = "TEAM PLAYER",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "Played 10+ total 2v2 league frames"
        ),
        AchievementDef(
            id = "mlbb_mvp_loss",
            title = "MVP LOSS",
            category = AchievementCategory.MLBB,
            type = AchievementType.MANUAL,
            description = "Played lights-out and still dropped the night"
        ),
        AchievementDef(
            id = "mlbb_lord_steal",
            title = "LORD STEAL",
            category = AchievementCategory.MLBB,
            type = AchievementType.MANUAL,
            description = "Snatched the 8-ball right after opponent cleared"
        ),

        // ---- MINECRAFT (7: 4 AUTO + 3 MANUAL) ----
        AchievementDef(
            id = "mc_netherite",
            title = "NETHERITE",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "15+ all-time wins or 2+ Gold cups"
        ),
        AchievementDef(
            id = "mc_diamond",
            title = "DIAMOND",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "Collected Gold, Silver, and Bronze trophies"
        ),
        AchievementDef(
            id = "mc_banker",
            title = "BANKER",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "Attributed a BANK SHOT tag"
        ),
        AchievementDef(
            id = "mc_combo_crafter",
            title = "COMBO CRAFTER",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "Attributed a COMBO tag"
        ),
        AchievementDef(
            id = "mc_creeper",
            title = "CREEPER",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.MANUAL,
            description = "Silent spoiler who ruined someone's run"
        ),
        AchievementDef(
            id = "mc_totem_of_undying",
            title = "TOTEM OF UNDYING",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.MANUAL,
            description = "Survived an impossible miss to win the frame"
        ),
        AchievementDef(
            id = "mc_speedrun",
            title = "SPEEDRUN",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.MANUAL,
            description = "Fastest rack finish of the entire night"
        )
    )

    val DEF_BY_ID: Map<String, AchievementDef> = ALL_ACHIEVEMENTS.associateBy { it.id }

    /**
     * Deterministically computes all 30 AUTO + 20 MANUAL unlocks from History, Active Tournament,
     * Tiebreakers, Playoffs, attributed `tagTargets`, and saved `manualAchievements`.
     * Zero extra persisted counters, zero drift on delete/rollback.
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

        val awardsByPlayer = TournamentEngine.computeEarnedAwards(history)
        val completedHistory = history.filter { !it.isArchivedEarly }.sortedBy { it.dateMillis }
        val nightsPlayed = mutableMapOf<String, Int>()
        val totalWins = mutableMapOf<String, Int>()
        val totalLeaguePlayed = mutableMapOf<String, Int>()
        val rd1Wins = mutableMapOf<String, Int>()
        val tagCounts = mutableMapOf<String, MutableMap<String, Int>>()
        val bestStreak = mutableMapOf<String, Int>()

        fun addTag(key: String, tag: String) {
            if (key.isEmpty()) return
            val norm = normalizeMatchTag(tag)
            val m = tagCounts.getOrPut(key) { mutableMapOf() }
            m[norm] = (m[norm] ?: 0) + 1
        }

        fun processRounds(players: List<Player>, rounds: List<RoundMatch>) {
            val nameById = players.associate { it.id to it.name }
            val curStreak = mutableMapOf<String, Int>()
            rounds.sortedBy { it.roundNumber }.forEach { r ->
                val allTagKeys = (r.tags + r.tagTargets.keys).distinctBy { normalizeMatchTag(it) }
                allTagKeys.forEach { t ->
                    r.attributedPlayersFor(t).forEach { pid ->
                        val pName = nameById[pid] ?: return@forEach
                        addTag(registerName(pName), t)
                    }
                }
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
                    totalLeaguePlayed[k] = (totalLeaguePlayed[k] ?: 0) + 1
                    if (pid in winners) {
                        if (r.roundNumber == 1) {
                            rd1Wins[k] = (rd1Wins[k] ?: 0) + 1
                            unlock("mlbb_first_blood", k)
                        }
                        val s = (curStreak[k] ?: 0).let { if (it >= 0) it + 1 else 1 }
                        curStreak[k] = s
                        if (s > (bestStreak[k] ?: 0)) bestStreak[k] = s
                    } else {
                        curStreak[k] = 0
                    }
                }
            }
        }

        completedHistory.forEach { snap ->
            val nameById = snap.players.associate { it.id to it.name }
            snap.players.forEach { p ->
                val k = registerName(p.name)
                nightsPlayed[k] = (nightsPlayed[k] ?: 0) + 1
            }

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

            val maxPts = leagueOnly.maxOfOrNull { it.points } ?: 0
            if (maxPts > 0) {
                leagueOnly.filter { it.points == maxPts }.forEach { row ->
                    unlock("crk_orange_cap", registerName(row.playerName))
                }
            }

            val topSeedId = effectiveStandings.firstOrNull()?.playerId
            topSeedId?.let { id ->
                nameById[id]?.let { nm ->
                    unlock("f1_pole_position", registerName(nm))
                }
            }

            leagueOnly.forEach { row ->
                val k = registerName(row.playerName)
                totalWins[k] = (totalWins[k] ?: 0) + row.wins
                if (row.played >= 3 && row.losses == 0) {
                    unlock("fb_invincible", k)
                }
                if (row.played >= 4 && row.winPct >= 60.0) {
                    unlock("mlbb_unstoppable", k)
                }
            }

            processRounds(snap.players, snap.rounds)

            // Tiebreakers -> SUPER OVER + UNDERCUT
            snap.tiebreakerMatches.forEach { tb ->
                val wId = tb.winnerId ?: return@forEach
                nameById[wId]?.let { nm ->
                    val k = registerName(nm)
                    unlock("crk_super_over", k)
                    unlock("f1_undercut", k)
                }
            }

            // Playoffs
            val b = snap.playoffs
            if (b != null) {
                val seedIndex = b.seededTop4Ids.withIndex().associate { it.value to it.index }
                val q1Winner = b.qualifier1.winnerId
                val q1Loser = b.qualifier1.loserId
                val q2Winner = b.qualifier2.winnerId
                val champId = b.championId

                listOf(b.qualifier1, b.eliminator, b.qualifier2, b.grandFinal).forEach { m ->
                    val wId = m.winnerId ?: return@forEach
                    val lId = m.loserId ?: return@forEach
                    val wName = nameById[wId] ?: return@forEach
                    val wKey = registerName(wName)
                    totalWins[wKey] = (totalWins[wKey] ?: 0) + 1

                    val ws = seedIndex[wId]
                    val ls = seedIndex[lId]
                    if (ws != null && ls != null && ws > ls) {
                        unlock("f1_undercut", wKey)
                    }
                }

                // DEATH OVERS: won Q2 or Grand Final
                q2Winner?.let { id -> nameById[id]?.let { unlock("crk_death_overs", registerName(it)) } }
                champId?.let { id -> nameById[id]?.let { unlock("crk_death_overs", registerName(it)) } }

                // GRAND CHELEM: #1 seed + Q1 win + Grand Final win
                if (champId != null && champId == topSeedId && champId == q1Winner) {
                    nameById[champId]?.let { unlock("f1_grand_chelem", registerName(it)) }
                }

                // REVERSE SWEEP: won Grand Final after losing Q1
                if (champId != null && champId == q1Loser && champId == q2Winner) {
                    nameById[champId]?.let { unlock("cr_reverse_sweep", registerName(it)) }
                }
            }
        }

        // Also include live active tournament for instant tag/streak/RD1 feedback
        if (activeTournament != null &&
            (activeTournament.archivedHistoryId == null || completedHistory.none { it.id == activeTournament.archivedHistoryId })
        ) {
            processRounds(activeTournament.players, activeTournament.rounds)
        }

        // Cumulative & tag-based AUTO achievements
        displayNames.keys.forEach { key ->
            val tags = tagCounts[key].orEmpty()
            val streak = bestStreak[key] ?: 0
            val awards = awardsByPlayer[key] ?: EarnedAwards()
            val podiumTotal = awards.goldCount + awards.silverCount + awards.bronzeCount
            val cleanSheets = tags["CLEAN SHEET"] ?: 0
            val shotVariety = listOf("BANK SHOT", "COMBO", "BREAK & RUN").count { (tags[it] ?: 0) >= 1 }
            val wins = totalWins[key] ?: 0

            // Cricket
            if (wins >= 10) unlock("crk_centurion", key)
            if (shotVariety >= 2) unlock("crk_mr_360", key)
            if ((rd1Wins[key] ?: 0) >= 2) unlock("crk_powerplay", key)

            // F1
            if ((tags["BREAK & RUN"] ?: 0) >= 1) unlock("f1_fastest_lap", key, tags["BREAK & RUN"] ?: 1)
            if (podiumTotal >= 2) unlock("f1_consistency", key)

            // Football
            if (streak >= 3) unlock("fb_hat_trick", key)
            if (awards.goldCount >= 2) unlock("fb_ballon_dor", key)
            if (awards.goldCount >= 1 || wins >= 12) unlock("fb_golden_boot", key)
            if (cleanSheets >= 1) unlock("fb_park_the_bus", key, cleanSheets)

            // Clash Royale
            if (podiumTotal >= 3 || cleanSheets >= 3) unlock("cr_three_crown", key)
            if ((tags["CLUTCH"] ?: 0) >= 1) unlock("cr_clutch_log", key, tags["CLUTCH"] ?: 1)
            if ((tags["REVERSE SWEEP"] ?: 0) >= 1) unlock("cr_reverse_sweep", key, tags["REVERSE SWEEP"] ?: 1)
            if ((nightsPlayed[key] ?: 0) >= 3) unlock("cr_arena_vet", key)
            if (streak >= 2) unlock("cr_win_streak", key)

            // MLBB
            if (streak >= 4) unlock("mlbb_maniac", key)
            if (streak >= 5) unlock("mlbb_savage", key)
            if ((totalLeaguePlayed[key] ?: 0) >= 10) unlock("mlbb_team_player", key)

            // Minecraft
            if (wins >= 15 || awards.goldCount >= 2) unlock("mc_netherite", key)
            if (awards.goldCount >= 1 && awards.silverCount >= 1 && awards.bronzeCount >= 1) {
                unlock("mc_diamond", key)
            }
            if ((tags["BANK SHOT"] ?: 0) >= 1) unlock("mc_banker", key, tags["BANK SHOT"] ?: 1)
            if ((tags["COMBO"] ?: 0) >= 1) unlock("mc_combo_crafter", key, tags["COMBO"] ?: 1)
        }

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
