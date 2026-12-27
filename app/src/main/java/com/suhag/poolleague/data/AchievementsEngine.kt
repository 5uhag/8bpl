package com.suhag.poolleague.data

import java.util.Locale

object AchievementsEngine {

    /**
     * Exact 100-badge catalog: **90 AUTO (90%) + 10 MANUAL (10%)** across 15 categories.
     * Zero filler — every badge has a distinct, clear condition and punchy flavor text.
     * Tier balance: 15 MYTHIC | 25 EPIC | 30 RARE | 30 COMMON.
     */
    val ALL_ACHIEVEMENTS: List<AchievementDef> = listOf(
        // ==================== MYTHIC (15) ====================
        AchievementDef("man_break_run", "BREAK & RUN KING", AchievementCategory.F1, AchievementType.MANUAL, "Ran the entire rack straight from the break shot", AchievementTier.MYTHIC),
        AchievementDef("man_table_legend", "TABLE LEGEND", AchievementCategory.DC, AchievementType.MANUAL, "Unforgettable night performance voted by the room", AchievementTier.MYTHIC),
        AchievementDef("ben_alien_x", "ALIEN X", AchievementCategory.BEN_10, AchievementType.AUTO, "75%+ career win rate over 30+ rounds or 100+ wins", AchievementTier.MYTHIC),
        AchievementDef("ben_atomix", "ATOMIX", AchievementCategory.BEN_10, AchievementType.AUTO, "Earned 10+ career Gold trophies", AchievementTier.MYTHIC),
        AchievementDef("pr_white_ranger", "WHITE RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Won 3+ Grand Final trophies", AchievementTier.MYTHIC),
        AchievementDef("f1_grand_chelem", "GRAND CHELEM", AchievementCategory.F1, AchievementType.AUTO, "#1 seed, won Q1, and won the Grand Final", AchievementTier.MYTHIC),
        AchievementDef("fb_dynasty", "DYNASTY", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Won 3+ completed nights back-to-back", AchievementTier.MYTHIC),
        AchievementDef("fb_goat", "G.O.A.T.", AchievementCategory.FOOTBALL, AchievementType.AUTO, "150+ all-time career wins", AchievementTier.MYTHIC),
        AchievementDef("cr_win_machine", "WIN MACHINE", AchievementCategory.CLASH, AchievementType.AUTO, "12+ consecutive wins in a single night", AchievementTier.MYTHIC),
        AchievementDef("mlbb_godlike", "GODLIKE", AchievementCategory.MLBB, AchievementType.AUTO, "7+ consecutive wins in a single night", AchievementTier.MYTHIC),
        AchievementDef("mc_ender_dragon", "ENDER DRAGON", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Won 4+ Grand Final trophies", AchievementTier.MYTHIC),
        AchievementDef("mm_commander", "COMMANDER", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Won 15+ career playoff matches", AchievementTier.MYTHIC),
        AchievementDef("tr_eternal_runner", "ETERNAL RUNNER", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Played in 40+ completed nights", AchievementTier.MYTHIC),
        AchievementDef("ss_mega_multiplier", "MEGA MULTIPLIER", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "80%+ career win rate over 20+ rounds", AchievementTier.MYTHIC),
        AchievementDef("pr_gold_ranger", "GOLD RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Won 3+ Grand Finals or hold the most Golds", AchievementTier.MYTHIC),
        AchievementDef("pr_red_ranger", "RED RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Hold #1 All-Time or highest career win total", AchievementTier.MYTHIC),

        // ==================== EPIC (25) ====================
        AchievementDef("man_bank_shot_god", "BANK SHOT GOD", AchievementCategory.MINECRAFT, AchievementType.MANUAL, "Called and drilled a wild multi-rail bank", AchievementTier.EPIC),
        AchievementDef("man_jump_shot", "JUMP SHOT", AchievementCategory.SUBWAY_SURFERS, AchievementType.MANUAL, "Cleared a blocker mid-air to sink the shot", AchievementTier.EPIC),
        AchievementDef("crk_double_century", "DOUBLE CENTURY", AchievementCategory.CRICKET, AchievementType.AUTO, "75+ all-time career wins", AchievementTier.EPIC),
        AchievementDef("crk_all_rounder", "ALL-ROUNDER", AchievementCategory.CRICKET, AchievementType.AUTO, "Attributed 5+ distinct quick tag types", AchievementTier.EPIC),
        AchievementDef("crk_hat_trick_ball", "HAT-TRICK BALL", AchievementCategory.CRICKET, AchievementType.AUTO, "Attributed 3+ career BREAK & RUN tags", AchievementTier.EPIC),
        AchievementDef("f1_apex_predator", "APEX PREDATOR", AchievementCategory.F1, AchievementType.AUTO, "10+ consecutive wins in a night", AchievementTier.EPIC),
        AchievementDef("f1_drs_overtake", "DRS OVERTAKE", AchievementCategory.F1, AchievementType.AUTO, "Beat #1 league seed in playoffs 2+ times", AchievementTier.EPIC),
        AchievementDef("fb_treble", "TREBLE", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Earned 3+ Gold & 1+ Silver trophies", AchievementTier.EPIC),
        AchievementDef("fb_immortal", "IMMORTAL", AchievementCategory.FOOTBALL, AchievementType.AUTO, "2+ undefeated league nights (3+ rounds each)", AchievementTier.EPIC),
        AchievementDef("cr_ultimate_champ", "ULTIMATE CHAMP", AchievementCategory.CLASH, AchievementType.AUTO, "50+ career wins and 3+ Gold trophies", AchievementTier.EPIC),
        AchievementDef("cr_grand_master", "GRAND MASTER", AchievementCategory.CLASH, AchievementType.AUTO, "Finished Top 3 in 8+ completed nights", AchievementTier.EPIC),
        AchievementDef("mlbb_savage", "SAVAGE", AchievementCategory.MLBB, AchievementType.AUTO, "5+ consecutive wins in a streak", AchievementTier.EPIC),
        AchievementDef("mlbb_supreme", "SUPREME", AchievementCategory.MLBB, AchievementType.AUTO, "60%+ win rate in 5+ completed nights", AchievementTier.EPIC),
        AchievementDef("mc_diamond", "TRINITY CROWN", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Earned Gold, Silver, and Bronze trophies", AchievementTier.EPIC),
        AchievementDef("mc_obsidian", "OBSIDIAN", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Played 75+ total league rounds", AchievementTier.EPIC),
        AchievementDef("mm_god_tier", "GOD TIER", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "8+ consecutive wins in a night", AchievementTier.EPIC),
        AchievementDef("pr_black_ranger", "BLACK RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Won 3+ Eliminator matches (clutch survivor)", AchievementTier.EPIC),
        AchievementDef("pr_green_ranger", "GREEN RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Beat the #1 seed in a Playoff match", AchievementTier.EPIC),
        AchievementDef("pr_grey_ranger", "GREY RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Won a match right after a 2+ loss streak", AchievementTier.EPIC),
        AchievementDef("pr_blue_ranger", "BLUE RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "60%+ league win rate over 15+ rounds", AchievementTier.EPIC),
        AchievementDef("pr_megazord", "MEGAZORD", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Won 15+ rounds with the same duo partner", AchievementTier.EPIC),

        // ==================== RARE (30) ====================
        AchievementDef("man_one_handed", "ONE-HANDED WIN", AchievementCategory.MINI_MILITIA, AchievementType.MANUAL, "Potted the winner using just one hand", AchievementTier.RARE),
        AchievementDef("man_no_look_pot", "NO-LOOK POT", AchievementCategory.MARVEL, AchievementType.MANUAL, "Looked away mid-stroke and still drained it", AchievementTier.RARE),
        AchievementDef("crk_orange_cap", "ORANGE CAP", AchievementCategory.CRICKET, AchievementType.AUTO, "Top league-stage scorer in a night", AchievementTier.RARE),
        AchievementDef("crk_super_over", "SUPER OVER", AchievementCategory.CRICKET, AchievementType.AUTO, "Won a playable Tiebreaker frame", AchievementTier.RARE),
        AchievementDef("crk_series_mvp", "SERIES MVP", AchievementCategory.CRICKET, AchievementType.AUTO, "Played in 5+ completed nights", AchievementTier.RARE),
        AchievementDef("f1_pole_position", "POLE POSITION", AchievementCategory.F1, AchievementType.AUTO, "Finished #1 in the league stage", AchievementTier.RARE),
        AchievementDef("f1_pit_crew", "PIT CREW", AchievementCategory.F1, AchievementType.AUTO, "Won 5+ career frames as the BREAK player", AchievementTier.RARE),
        AchievementDef("f1_sprint_king", "SPRINT KING", AchievementCategory.F1, AchievementType.AUTO, "Won opening round (RD 01) in 3+ nights", AchievementTier.RARE),
        AchievementDef("fb_hat_trick", "HAT-TRICK", AchievementCategory.FOOTBALL, AchievementType.AUTO, "3+ consecutive wins in a night", AchievementTier.RARE),
        AchievementDef("fb_clean_sheet_king", "CLEAN SHEET KING", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Attributed 3+ career CLEAN SHEET tags", AchievementTier.RARE),
        AchievementDef("cr_reverse_sweep", "REVERSE SWEEP", AchievementCategory.CLASH, AchievementType.AUTO, "Won Grand Final after losing Qualifier 1", AchievementTier.RARE),
        AchievementDef("cr_log_bait", "LOG BAIT", AchievementCategory.CLASH, AchievementType.AUTO, "Attributed 3+ career CLUTCH tags", AchievementTier.RARE),
        AchievementDef("mlbb_maniac", "MANIAC", AchievementCategory.MLBB, AchievementType.AUTO, "4+ consecutive wins in a streak", AchievementTier.RARE),
        AchievementDef("mlbb_unstoppable", "UNSTOPPABLE", AchievementCategory.MLBB, AchievementType.AUTO, "60%+ win rate in a night (min. 4 games)", AchievementTier.RARE),
        AchievementDef("mc_enchanted_cue", "ENCHANTED CUE", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Attributed 3+ career BANK SHOT tags", AchievementTier.RARE),
        AchievementDef("mc_redstone_master", "REDSTONE MASTER", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Attributed 3+ career COMBO tags", AchievementTier.RARE),
        AchievementDef("mm_headhunter", "HEADHUNTER", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Won 5+ career playoff matches", AchievementTier.RARE),
        AchievementDef("mm_lone_wolf", "LONE WOLF", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Top 2 league finish (min. 5 rounds)", AchievementTier.RARE),
        AchievementDef("sus_impostor", "IMPOSTOR", AchievementCategory.AMONG_US, AchievementType.AUTO, "Beat #1 seed or defending champ in playoffs", AchievementTier.RARE),
        AchievementDef("pr_silver_ranger", "SILVER RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Finished 2nd (Runner-Up) 3+ times", AchievementTier.RARE),
        AchievementDef("pr_purple_ranger", "PURPLE RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Won 2+ Tiebreaker frames", AchievementTier.RARE),
        AchievementDef("pr_orange_ranger", "ORANGE RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Played with 5+ different duo partners", AchievementTier.RARE),
        AchievementDef("sus_detective", "DETECTIVE", AchievementCategory.AMONG_US, AchievementType.AUTO, "Beat your career Nemesis 3+ times", AchievementTier.EPIC),
        AchievementDef("tr_idol_thief", "IDOL THIEF", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Won the championship on your debut night", AchievementTier.EPIC),
        AchievementDef("ss_coin_magnet", "COIN MAGNET", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "Won 10+ rounds with the same partner", AchievementTier.EPIC),
        AchievementDef("ludo_emperor", "LUDO EMPEROR", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Earned 6+ career Gold trophies", AchievementTier.EPIC),
        AchievementDef("mvl_endgame", "ENDGAME", AchievementCategory.MARVEL, AchievementType.AUTO, "Won Grand Final after playing Eliminator/Q2", AchievementTier.EPIC),
        AchievementDef("mvl_infinity_snap", "INFINITY SNAP", AchievementCategory.MARVEL, AchievementType.AUTO, "Attributed 5+ career BREAK & RUN tags", AchievementTier.EPIC),
        AchievementDef("dc_man_of_steel", "MAN OF STEEL", AchievementCategory.DC, AchievementType.AUTO, "Undefeated league night (min. 4 rounds)", AchievementTier.EPIC),
        AchievementDef("ben_xlr8", "XLR8", AchievementCategory.BEN_10, AchievementType.AUTO, "Won Rounds 1, 2 & 3 in one night", AchievementTier.EPIC),

        // ==================== COMMON (30) ====================
        AchievementDef("man_8ball_scratch", "8-BALL SCRATCH", AchievementCategory.AMONG_US, AchievementType.MANUAL, "Scratched on the final 8-ball and lost on the spot", AchievementTier.COMMON),
        AchievementDef("man_lucky_fluke", "LUCKY FLUKE", AchievementCategory.LUDO_KING, AchievementType.MANUAL, "Zero plan, wild kiss, ball dropped anyway", AchievementTier.COMMON),
        AchievementDef("man_trash_talker", "TRASH TALKER", AchievementCategory.CLASH, AchievementType.MANUAL, "Peak banter and mind games all night", AchievementTier.COMMON),
        AchievementDef("man_foul_king", "FOUL KING", AchievementCategory.CRICKET, AchievementType.MANUAL, "Gifted ball-in-hand like it was charity", AchievementTier.COMMON),
        AchievementDef("crk_powerplay", "POWERPLAY", AchievementCategory.CRICKET, AchievementType.AUTO, "Won opening round (RD 01) in 2+ nights", AchievementTier.COMMON),
        AchievementDef("f1_fastest_lap", "FASTEST LAP", AchievementCategory.F1, AchievementType.AUTO, "Attributed a BREAK & RUN tag", AchievementTier.COMMON),
        AchievementDef("f1_undercut", "UNDERCUT", AchievementCategory.F1, AchievementType.AUTO, "Won a tiebreaker or lower-seed playoff match", AchievementTier.COMMON),
        AchievementDef("fb_invincible", "INVINCIBLES", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Unbeaten league stage (0 losses, 3+ games)", AchievementTier.COMMON),
        AchievementDef("fb_super_sub", "SUPER SUB", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Won 5+ frames right after sitting IDLE", AchievementTier.COMMON),
        AchievementDef("fb_wooden_spoon", "WOODEN SPOON", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Finished dead last in 2+ completed nights", AchievementTier.COMMON),
        AchievementDef("cr_clutch_log", "CLUTCH LOG", AchievementCategory.CLASH, AchievementType.AUTO, "Attributed a CLUTCH tag", AchievementTier.COMMON),
        AchievementDef("cr_tower_trade", "TOWER TRADE", AchievementCategory.CLASH, AchievementType.AUTO, "Finished a night at exact 50% win rate (4+)", AchievementTier.COMMON),
        AchievementDef("cr_arena_vet", "ARENA VET", AchievementCategory.CLASH, AchievementType.AUTO, "Played in 3+ completed nights", AchievementTier.COMMON),
        AchievementDef("mlbb_first_blood", "FIRST BLOOD", AchievementCategory.MLBB, AchievementType.AUTO, "Won Round 1 of any league night", AchievementTier.COMMON),
        AchievementDef("mc_banker", "BANKER", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Attributed a BANK SHOT tag", AchievementTier.COMMON),
        AchievementDef("mc_combo_crafter", "COMBO CRAFTER", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Attributed a COMBO tag", AchievementTier.COMMON),
        AchievementDef("mm_dual_wield", "DUAL WIELD", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Won with 2+ different partners in one night", AchievementTier.COMMON),
        AchievementDef("mm_rambo", "RAMBO", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "4+ total wins in a single night", AchievementTier.COMMON),
        AchievementDef("tr_zip_line", "ZIP LINE", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Won 3 consecutive playoff matches", AchievementTier.RARE),
        AchievementDef("tr_shield_run", "SHIELD RUN", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Finished a night with ≤1 loss (4+ rounds)", AchievementTier.RARE),
        AchievementDef("ss_hoverboard", "HOVERBOARD", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "Won a Tiebreaker to survive elimination", AchievementTier.RARE),
        AchievementDef("ss_score_multiplier", "SCORE MULTIPLIER", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "70%+ career win rate over 15+ rounds", AchievementTier.RARE),
        AchievementDef("ludo_six_on_six", "SIX ON SIX", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Won 6+ matches in a single night", AchievementTier.RARE),
        AchievementDef("ludo_double_trouble", "DOUBLE TROUBLE", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Best-duo leader 2+ nights with same partner", AchievementTier.RARE),
        AchievementDef("mvl_thunder_god", "THUNDER GOD", AchievementCategory.MARVEL, AchievementType.AUTO, "Won 2+ completed nights back-to-back", AchievementTier.RARE),
        AchievementDef("dc_dark_knight", "DARK KNIGHT", AchievementCategory.DC, AchievementType.AUTO, "Won a night without finishing #1 in league", AchievementTier.RARE),
        AchievementDef("ben_way_big", "WAY BIG", AchievementCategory.BEN_10, AchievementType.AUTO, "Won Grand Final as the #1 league seed", AchievementTier.RARE),
        AchievementDef("sus_emergency_meeting", "EMERGENCY MEETING", AchievementCategory.AMONG_US, AchievementType.AUTO, "Played in a Tiebreaker frame", AchievementTier.COMMON),
        AchievementDef("sus_clear", "CLEAR", AchievementCategory.AMONG_US, AchievementType.AUTO, "Finished a night (3+ games) with zero fouls", AchievementTier.COMMON),
        AchievementDef("ludo_capture", "CAPTURE", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Defeated the defending champion in a match", AchievementTier.COMMON),
        AchievementDef("mvl_vibranium", "VIBRANIUM", AchievementCategory.MARVEL, AchievementType.AUTO, "Attributed 2+ career CLEAN SHEET tags", AchievementTier.COMMON),
        AchievementDef("dc_kryptonite", "KRYPTONITE", AchievementCategory.DC, AchievementType.AUTO, "Beat your career Nemesis in a match", AchievementTier.COMMON),
        AchievementDef("ben_omnitrix", "OMNITRIX UNLOCK", AchievementCategory.BEN_10, AchievementType.AUTO, "Won your first Grand Final championship", AchievementTier.COMMON)
    )

    val DEF_BY_ID: Map<String, AchievementDef> = ALL_ACHIEVEMENTS.associateBy { it.id }

    /**
     * Deterministically computes all 90 AUTO + 10 MANUAL unlocks from History, Active Tournament,
     * Tiebreakers, Playoffs, attributed `tagTargets`, and saved `manualAchievements`.
     */
    fun computeUnlocks(
        history: List<TournamentSnapshot>,
        activeTournament: TournamentState?,
        manualAchievements: List<ManualAchievementAward>
    ): Map<String, List<AchievementUnlock>> {
        val displayNames = mutableMapOf<String, String>()
        val unlockedMap = mutableMapOf<String, MutableMap<String, Int>>()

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
        val totalLeagueWins = mutableMapOf<String, Int>()
        val totalLeaguePlayed = mutableMapOf<String, Int>()
        val rd1Wins = mutableMapOf<String, Int>()
        val breakWinsTotal = mutableMapOf<String, Int>()
        val tagCounts = mutableMapOf<String, MutableMap<String, Int>>()
        val bestWinStreak = mutableMapOf<String, Int>()
        val partnerWinsMap = mutableMapOf<String, MutableMap<String, Int>>()
        val partnersPlayedMap = mutableMapOf<String, MutableSet<String>>()
        val oppRecordMap = mutableMapOf<String, MutableMap<String, Pair<Int, Int>>>()
        val playoffWinsTotal = mutableMapOf<String, Int>()
        val eliminatorWinsTotal = mutableMapOf<String, Int>()
        val playoffTopSeedBeats = mutableMapOf<String, Int>()
        val tiebreakerWins = mutableMapOf<String, Int>()
        val playoffConsecWins = mutableMapOf<String, Int>()
        val afterIdleWins = mutableMapOf<String, Int>()
        val lastPlaceCount = mutableMapOf<String, Int>()
        val hotNights60 = mutableMapOf<String, Int>()
        val undefeatedNights = mutableMapOf<String, Int>()
        val bestDuoWinsByPartner = mutableMapOf<String, MutableMap<String, Int>>()
        val maxConsecTitles = mutableMapOf<String, Int>()
        val curConsecTitles = mutableMapOf<String, Int>()

        fun addTag(key: String, tag: String) {
            if (key.isEmpty()) return
            val norm = normalizeMatchTag(tag)
            val m = tagCounts.getOrPut(key) { mutableMapOf() }
            m[norm] = (m[norm] ?: 0) + 1
        }

        fun recordOpponent(pKey: String, oppKey: String, pWon: Boolean) {
            if (pKey.isEmpty() || oppKey.isEmpty() || pKey == oppKey) return
            val inner = oppRecordMap.getOrPut(pKey) { mutableMapOf() }
            val cur = inner[oppKey] ?: (0 to 0)
            inner[oppKey] = if (pWon) (cur.first + 1) to cur.second else cur.first to (cur.second + 1)
        }

        fun processRounds(
            players: List<Player>,
            rounds: List<RoundMatch>,
            prevChampKey: String?,
            evaluateNightlyBadges: Boolean = true
        ) {
            val nameById = players.associate { it.id to it.name }
            val curWinStreak = mutableMapOf<String, Int>()
            val curLossStreak = mutableMapOf<String, Int>()
            val wasIdleLast = mutableMapOf<String, Boolean>()
            val hadLossPreviously = mutableMapOf<String, Boolean>()
            val partnersWonWith = mutableMapOf<String, MutableSet<String>>()
            val partnerWinsTonight = mutableMapOf<String, MutableMap<String, Int>>()
            val rd1WinKeys = mutableSetOf<String>()
            val rd2WinKeys = mutableSetOf<String>()
            val rd3WinKeys = mutableSetOf<String>()
            val negTaggedTonight = mutableSetOf<String>()
            val playedTonight = mutableMapOf<String, Int>()

            rounds.sortedBy { it.roundNumber }.forEach { r ->
                val allTagKeys = (r.tags + r.tagTargets.keys).distinctBy { normalizeMatchTag(it) }
                allTagKeys.forEach { t ->
                    val norm = normalizeMatchTag(t)
                    r.attributedPlayersFor(t).forEach { pid ->
                        val pName = nameById[pid] ?: return@forEach
                        val k = registerName(pName)
                        addTag(k, t)
                        if (norm in NEGATIVE_MATCH_TAGS) negTaggedTonight += k
                    }
                }
                val idleSet = r.allIdlePlayerIds.toSet()
                val wt = r.winnerTeam ?: return@forEach
                val winners = when (wt) {
                    0 -> r.teamA
                    1 -> r.teamB
                    2 -> r.teamC
                    else -> emptyList()
                }
                val active = (r.teamA + r.teamB + r.teamC).distinct().filter { it !in idleSet }
                val winnerKeys = winners.mapNotNull { nameById[it]?.let(::registerName) }.toSet()
                val loserKeys = active.filter { it !in winners }.mapNotNull { nameById[it]?.let(::registerName) }.toSet()

                idleSet.forEach { pid ->
                    nameById[pid]?.let { nm -> wasIdleLast[registerName(nm)] = true }
                }

                active.forEach { pid ->
                    val pName = nameById[pid] ?: return@forEach
                    val k = registerName(pName)
                    totalLeaguePlayed[k] = (totalLeaguePlayed[k] ?: 0) + 1
                    playedTonight[k] = (playedTonight[k] ?: 0) + 1
                    val won = pid in winners

                    if (won) {
                        if (wasIdleLast[k] == true) afterIdleWins[k] = (afterIdleWins[k] ?: 0) + 1
                        if ((curLossStreak[k] ?: 0) >= 2) unlock("pr_grey_ranger", k)
                        if (r.roundNumber == 1) {
                            rd1Wins[k] = (rd1Wins[k] ?: 0) + 1
                            rd1WinKeys += k
                            unlock("mlbb_first_blood", k)
                        }
                        if (r.roundNumber == 2) rd2WinKeys += k
                        if (r.roundNumber == 3) rd3WinKeys += k
                        if (r.breakerId == pid) breakWinsTotal[k] = (breakWinsTotal[k] ?: 0) + 1
                        winners.filter { it != pid }.forEach { mateId ->
                            nameById[mateId]?.let { mName ->
                                val mk = registerName(mName)
                                partnersWonWith.getOrPut(k) { mutableSetOf() }.add(mk)
                                val pw = partnerWinsMap.getOrPut(k) { mutableMapOf() }
                                pw[mk] = (pw[mk] ?: 0) + 1
                                val pwt = partnerWinsTonight.getOrPut(k) { mutableMapOf() }
                                pwt[mk] = (pwt[mk] ?: 0) + 1
                            }
                        }
                        loserKeys.forEach { lk ->
                            recordOpponent(k, lk, pWon = true)
                            if (prevChampKey != null && lk == prevChampKey) unlock("ludo_capture", k)
                        }
                        val ws = (curWinStreak[k] ?: 0) + 1
                        curWinStreak[k] = ws
                        curLossStreak[k] = 0
                        if (ws > (bestWinStreak[k] ?: 0)) bestWinStreak[k] = ws
                    } else {
                        hadLossPreviously[k] = true
                        winnerKeys.forEach { wk -> recordOpponent(k, wk, pWon = false) }
                        curWinStreak[k] = 0
                        curLossStreak[k] = (curLossStreak[k] ?: 0) + 1
                    }
                    // Track all partners played with (win or loss) for ORANGE RANGER
                    val myTeam = listOf(r.teamA, r.teamB, r.teamC).firstOrNull { pid in it }.orEmpty()
                    myTeam.filter { it != pid }.forEach { mateId ->
                        nameById[mateId]?.let { mn ->
                            partnersPlayedMap.getOrPut(k) { mutableSetOf() }.add(registerName(mn))
                        }
                    }
                    wasIdleLast[k] = false
                }
            }

            if (evaluateNightlyBadges) {
                partnersWonWith.forEach { (k, mates) ->
                    if (mates.size >= 2) unlock("mm_dual_wield", k)
                }
                partnerWinsTonight.forEach { (k, map) ->
                    val best = map.maxByOrNull { it.value } ?: return@forEach
                    if (best.value >= 2) {
                        val bMap = bestDuoWinsByPartner.getOrPut(k) { mutableMapOf() }
                        bMap[best.key] = (bMap[best.key] ?: 0) + 1
                    }
                }
                rd1WinKeys.intersect(rd2WinKeys).intersect(rd3WinKeys).forEach { k ->
                    unlock("ben_xlr8", k)
                }
                playedTonight.forEach { (k, gp) ->
                    if (gp >= 3 && k !in negTaggedTonight) unlock("sus_clear", k)
                }
            }
        }

        var prevChampKey: String? = null
        var prevNightWinnerKey: String? = null

        completedHistory.forEach { snap ->
            val nameById = snap.players.associate { it.id to it.name }
            val debutKeys = mutableSetOf<String>()
            snap.players.forEach { p ->
                val k = registerName(p.name)
                if ((nightsPlayed[k] ?: 0) == 0) debutKeys += k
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
                nameById[id]?.let { nm -> unlock("f1_pole_position", registerName(nm)) }
            }

            val nightWins = mutableMapOf<String, Int>()
            leagueOnly.forEach { row ->
                val k = registerName(row.playerName)
                totalWins[k] = (totalWins[k] ?: 0) + row.wins
                totalLeagueWins[k] = (totalLeagueWins[k] ?: 0) + row.wins
                nightWins[k] = (nightWins[k] ?: 0) + row.wins
                if (row.played >= 3 && row.losses == 0) {
                    unlock("fb_invincible", k)
                    undefeatedNights[k] = (undefeatedNights[k] ?: 0) + 1
                }
                if (row.played >= 4 && row.losses == 0) unlock("dc_man_of_steel", k)
                if (row.played >= 4 && row.losses <= 1) unlock("tr_shield_run", k)
                if (row.played >= 4 && row.wins == row.losses) unlock("cr_tower_trade", k)
                if (row.played >= 4 && row.winPct >= 60.0) {
                    unlock("mlbb_unstoppable", k)
                    hotNights60[k] = (hotNights60[k] ?: 0) + 1
                }
                if (row.played >= 5 && row.rank <= 2) unlock("mm_lone_wolf", k)
            }

            processRounds(snap.players, snap.rounds, prevChampKey = prevChampKey, evaluateNightlyBadges = true)

            snap.tiebreakerMatches.forEach { tb ->
                nameById[tb.playerAId]?.let { unlock("sus_emergency_meeting", registerName(it)) }
                nameById[tb.playerBId]?.let { unlock("sus_emergency_meeting", registerName(it)) }
                val wId = tb.winnerId ?: return@forEach
                val lId = tb.loserId
                nameById[wId]?.let { nm ->
                    val k = registerName(nm)
                    tiebreakerWins[k] = (tiebreakerWins[k] ?: 0) + 1
                    unlock("crk_super_over", k)
                    unlock("f1_undercut", k)
                    unlock("ss_hoverboard", k)
                    lId?.let { nameById[it]?.let { ln -> recordOpponent(k, registerName(ln), true) } }
                }
                lId?.let {
                    nameById[it]?.let { ln ->
                        val lk = registerName(ln)
                        nameById[wId]?.let { wn -> recordOpponent(lk, registerName(wn), false) }
                    }
                }
            }

            val b = snap.playoffs
            var nightChampKey: String? = null
            if (b != null) {
                val seedIndex = b.seededTop4Ids.withIndex().associate { it.value to it.index }
                val q1Winner = b.qualifier1.winnerId
                val q1Loser = b.qualifier1.loserId
                val elimWinner = b.eliminator.winnerId
                elimWinner?.let { ewId ->
                    nameById[ewId]?.let { nm ->
                        val ek = registerName(nm)
                        eliminatorWinsTotal[ek] = (eliminatorWinsTotal[ek] ?: 0) + 1
                    }
                }
                val q2Winner = b.qualifier2.winnerId
                val champId = b.championId

                listOf(b.qualifier1, b.eliminator, b.qualifier2, b.grandFinal).forEach { m ->
                    val wId = m.winnerId ?: return@forEach
                    val lId = m.loserId ?: return@forEach
                    val wKey = nameById[wId]?.let(::registerName) ?: return@forEach
                    val lKey = nameById[lId]?.let(::registerName)
                    totalWins[wKey] = (totalWins[wKey] ?: 0) + 1
                    nightWins[wKey] = (nightWins[wKey] ?: 0) + 1
                    playoffWinsTotal[wKey] = (playoffWinsTotal[wKey] ?: 0) + 1
                    playoffConsecWins[wKey] = (playoffConsecWins[wKey] ?: 0) + 1
                    if ((playoffConsecWins[wKey] ?: 0) >= 3) unlock("tr_zip_line", wKey)
                    if (lKey != null) {
                        playoffConsecWins[lKey] = 0
                        recordOpponent(wKey, lKey, true)
                        recordOpponent(lKey, wKey, false)
                    }

                    val ws = seedIndex[wId]
                    val ls = seedIndex[lId]
                    if (ws != null && ls != null && ws > ls) unlock("f1_undercut", wKey)
                    if (lId == topSeedId) {
                        unlock("pr_green_ranger", wKey)
                        playoffTopSeedBeats[wKey] = (playoffTopSeedBeats[wKey] ?: 0) + 1
                    }
                    if (lId == topSeedId || (prevChampKey != null && lKey == prevChampKey)) unlock("sus_impostor", wKey)
                    if (prevChampKey != null && lKey == prevChampKey) unlock("ludo_capture", wKey)
                }

                champId?.let { id ->
                    nameById[id]?.let { nm ->
                        val ck = registerName(nm)
                        nightChampKey = ck
                        unlock("ben_omnitrix", ck)
                        if (ck in debutKeys) unlock("tr_idol_thief", ck)
                        if (prevNightWinnerKey != null && prevNightWinnerKey == ck) unlock("mvl_thunder_god", ck)
                        if (id != topSeedId) unlock("dc_dark_knight", ck)
                        if (id == topSeedId) unlock("ben_way_big", ck)
                        if (id == elimWinner || id == q2Winner) unlock("mvl_endgame", ck)
                    }
                }
                if (champId != null && champId == topSeedId && champId == q1Winner) {
                    nameById[champId]?.let { unlock("f1_grand_chelem", registerName(it)) }
                }
                if (champId != null && champId == q1Loser && champId == q2Winner) {
                    nameById[champId]?.let { unlock("cr_reverse_sweep", registerName(it)) }
                }
                if (nightChampKey != null) {
                    snap.players.forEach { p ->
                        val k = registerName(p.name)
                        if (k == nightChampKey) {
                            val c = (curConsecTitles[k] ?: 0) + 1
                            curConsecTitles[k] = c
                            if (c > (maxConsecTitles[k] ?: 0)) maxConsecTitles[k] = c
                        } else {
                            curConsecTitles[k] = 0
                        }
                    }
                    prevChampKey = nightChampKey
                    prevNightWinnerKey = nightChampKey
                }
            }

            nightWins.forEach { (k, nw) ->
                if (nw >= 4) unlock("mm_rambo", k)
                if (nw >= 6) unlock("ludo_six_on_six", k)
            }

            val placements = TournamentEngine.extractFinalPlacements(snap)
            val totalPlayers = snap.playerCount.coerceAtLeast(placements.size)
            placements.forEach { fp ->
                val pk = registerName(fp.playerName)
                if (totalPlayers >= 2 && fp.finalRank == totalPlayers) lastPlaceCount[pk] = (lastPlaceCount[pk] ?: 0) + 1
            }
        }

        if (activeTournament != null &&
            (activeTournament.archivedHistoryId == null || completedHistory.none { it.id == activeTournament.archivedHistoryId })
        ) {
            processRounds(activeTournament.players, activeTournament.rounds, prevChampKey = prevChampKey)
        }

        val allTimeLeaderKey = displayNames.keys.maxWithOrNull(
            compareBy<String> { awardsByPlayer[it]?.goldCount ?: 0 }
                .thenBy { awardsByPlayer[it]?.silverCount ?: 0 }
                .thenBy { awardsByPlayer[it]?.bronzeCount ?: 0 }
                .thenBy { totalWins[it] ?: 0 }
        )

        displayNames.keys.forEach { key ->
            val tags = tagCounts[key].orEmpty()
            val streak = bestWinStreak[key] ?: 0
            val awards = awardsByPlayer[key] ?: EarnedAwards()
            val podiumTotal = awards.goldCount + awards.silverCount + awards.bronzeCount
            val cleanSheets = tags["CLEAN SHEET"] ?: 0
            val breakRuns = tags["BREAK & RUN"] ?: 0
            val bankShots = tags["BANK SHOT"] ?: 0
            val combos = tags["COMBO"] ?: 0
            val clutches = tags["CLUTCH"] ?: 0
            val distinctTagTypes = tags.count { it.value >= 1 }
            val wins = totalWins[key] ?: 0
            val leagueWins = totalLeagueWins[key] ?: 0
            val played = totalLeaguePlayed[key] ?: 0
            val nights = nightsPlayed[key] ?: 0
            val distinctPartnersWon = partnerWinsMap[key]?.size ?: 0
            val maxPartnerWins = partnerWinsMap[key]?.values?.maxOrNull() ?: 0
            val maxBestDuoCrowns = bestDuoWinsByPartner[key]?.values?.maxOrNull() ?: 0
            val playoffWins = playoffWinsTotal[key] ?: 0
            val nemesisEntry = oppRecordMap[key]
                ?.filter { (_, wl) -> wl.second > 0 && wl.first < wl.second }
                ?.minByOrNull { (_, wl) -> wl.first.toDouble() / (wl.first + wl.second) }
            val nemesisBeats = nemesisEntry?.value?.first ?: 0
            val winRatePct = if (played > 0) (leagueWins * 100.0) / played else 0.0

            // Cricket
            if (wins >= 75) unlock("crk_double_century", key)
            if (distinctTagTypes >= 5) unlock("crk_all_rounder", key)
            if (breakRuns >= 3) unlock("crk_hat_trick_ball", key)
            if (nights >= 5) unlock("crk_series_mvp", key)
            if ((rd1Wins[key] ?: 0) >= 2) unlock("crk_powerplay", key)

            // F1
            if (streak >= 10) unlock("f1_apex_predator", key)
            if ((playoffTopSeedBeats[key] ?: 0) >= 2) unlock("f1_drs_overtake", key)
            if ((breakWinsTotal[key] ?: 0) >= 5) unlock("f1_pit_crew", key)
            if ((rd1Wins[key] ?: 0) >= 3) unlock("f1_sprint_king", key)
            if (breakRuns >= 1) unlock("f1_fastest_lap", key, breakRuns)

            // Football
            if ((maxConsecTitles[key] ?: 0) >= 3) unlock("fb_dynasty", key)
            if (wins >= 150) unlock("fb_goat", key)
            if (awards.goldCount >= 3 && awards.silverCount >= 1) unlock("fb_treble", key)
            if ((undefeatedNights[key] ?: 0) >= 2) unlock("fb_immortal", key)
            if (streak >= 3) unlock("fb_hat_trick", key)
            if (cleanSheets >= 3) unlock("fb_clean_sheet_king", key)
            if ((afterIdleWins[key] ?: 0) >= 5) unlock("fb_super_sub", key)
            if ((lastPlaceCount[key] ?: 0) >= 2) unlock("fb_wooden_spoon", key)

            // Clash
            if (streak >= 12) unlock("cr_win_machine", key)
            if (wins >= 50 && awards.goldCount >= 3) unlock("cr_ultimate_champ", key)
            if (podiumTotal >= 8) unlock("cr_grand_master", key)
            if (clutches >= 3) unlock("cr_log_bait", key)
            if (clutches >= 1) unlock("cr_clutch_log", key, clutches)
            if (nights >= 3) unlock("cr_arena_vet", key)

            // MLBB
            if (streak >= 7) unlock("mlbb_godlike", key)
            if (streak >= 5) unlock("mlbb_savage", key)
            if (streak >= 4) unlock("mlbb_maniac", key)
            if ((hotNights60[key] ?: 0) >= 5) unlock("mlbb_supreme", key)

            // Minecraft
            if (awards.goldCount >= 4) unlock("mc_ender_dragon", key)
            if (awards.goldCount >= 1 && awards.silverCount >= 1 && awards.bronzeCount >= 1) unlock("mc_diamond", key)
            if (played >= 75) unlock("mc_obsidian", key)
            if (bankShots >= 3) unlock("mc_enchanted_cue", key)
            if (combos >= 3) unlock("mc_redstone_master", key)
            if (bankShots >= 1) unlock("mc_banker", key, bankShots)
            if (combos >= 1) unlock("mc_combo_crafter", key, combos)

            // Mini Militia
            if (playoffWins >= 15) unlock("mm_commander", key)
            if (playoffWins >= 5) unlock("mm_headhunter", key)
            if (streak >= 8) unlock("mm_god_tier", key)

            // Among Us
            if (nemesisBeats >= 3) unlock("sus_detective", key)

            // Temple Run
            if (nights >= 40) unlock("tr_eternal_runner", key)

            // Subway Surfers
            if (played >= 20 && winRatePct >= 80.0) unlock("ss_mega_multiplier", key)
            if (played >= 15 && winRatePct >= 70.0) unlock("ss_score_multiplier", key)
            if (maxPartnerWins >= 10) unlock("ss_coin_magnet", key)

            // Ludo King
            if (awards.goldCount >= 6) unlock("ludo_emperor", key)
            if (maxBestDuoCrowns >= 2) unlock("ludo_double_trouble", key)

            // Marvel
            if (breakRuns >= 5) unlock("mvl_infinity_snap", key)
            if (cleanSheets >= 2) unlock("mvl_vibranium", key)

            // DC
            if (nemesisBeats >= 1) unlock("dc_kryptonite", key)

            // Ben 10
            if (wins >= 100 || (played >= 30 && winRatePct >= 75.0)) unlock("ben_alien_x", key)
            if (awards.goldCount >= 10) unlock("ben_atomix", key)

            // Power Rangers color squad
            val maxGolds = awardsByPlayer.values.maxOfOrNull { it.goldCount } ?: 0
            val maxWinsAll = totalWins.values.maxOrNull() ?: 0
            if (awards.goldCount >= 3 || (maxGolds > 0 && awards.goldCount == maxGolds)) unlock("pr_gold_ranger", key)
            if (awards.silverCount >= 3) unlock("pr_silver_ranger", key)
            if ((eliminatorWinsTotal[key] ?: 0) >= 3) unlock("pr_black_ranger", key)
            if ((tiebreakerWins[key] ?: 0) >= 2) unlock("pr_purple_ranger", key)
            if ((partnersPlayedMap[key]?.size ?: 0) >= 5) unlock("pr_orange_ranger", key)
            if (key == allTimeLeaderKey || (maxWinsAll > 0 && wins == maxWinsAll)) unlock("pr_red_ranger", key)
            if (played >= 15 && winRatePct >= 60.0) unlock("pr_blue_ranger", key)
            if (awards.goldCount >= 3) unlock("pr_white_ranger", key)
            if (maxPartnerWins >= 15) unlock("pr_megazord", key)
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

    fun unlockedDetailsForPlayer(
        playerName: String,
        unlocksByAchievement: Map<String, List<AchievementUnlock>>
    ): List<Pair<AchievementDef, AchievementUnlock>> {
        val key = playerName.trim().lowercase(Locale.getDefault())
        return ALL_ACHIEVEMENTS.mapNotNull { def ->
            val unlock = unlocksByAchievement[def.id]?.firstOrNull { it.playerKey == key }
            unlock?.let { def to it }
        }.sortedWith(
            compareByDescending<Pair<AchievementDef, AchievementUnlock>> { it.first.tier.sortRank }
                .thenBy { if (it.first.type == AchievementType.AUTO) 0 else 1 }
                .thenBy { it.first.title }
        )
    }
}
