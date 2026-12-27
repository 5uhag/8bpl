package com.suhag.poolleague.data

import java.util.Locale

object AchievementsEngine {

    // Rarity tiers assigned deterministically across all 200 badges
    private val MYTHIC_IDS = setOf(
        "ben_alien_x", "ben_atomix", "ben_way_big", "ben_cannonbolt", "ben_clockwork",
        "pr_white_ranger", "pr_red_ranger", "pr_alpha_5", "pr_dino_thunder", "pr_megazord",
        "crk_triple_century", "crk_double_century", "crk_icc_legend",
        "f1_seven_time", "f1_world_champ", "f1_apex_predator",
        "fb_goat", "fb_dynasty", "fb_immortal", "fb_treble",
        "cr_ultimate_champ", "cr_royal_champion", "cr_win_machine",
        "mlbb_mythical_glory", "mlbb_godlike",
        "mc_bedrock_god", "mc_ender_dragon",
        "mm_commander", "mm_god_tier",
        "tr_eternal_runner", "tr_legend_idol",
        "ss_mega_multiplier", "ss_top_run",
        "ludo_emperor",
        "mvl_one_above_all", "mvl_iron_will",
        "dc_gotham_king", "dc_bat_family"
    )

    private val EPIC_IDS = setOf(
        "ben_heatblast", "ben_xlr8", "ben_diamondhead", "ben_ghostfreak", "ben_humungousaur", "ben_feedback",
        "pr_green_ranger", "pr_blue_ranger", "pr_yellow_ranger", "pr_pink_ranger", "pr_black_ranger",
        "crk_half_century", "crk_all_rounder", "crk_purple_cap", "crk_hat_trick_ball",
        "f1_grand_chelem", "f1_pole_king", "f1_drs_overtake", "f1_podium_streak",
        "fb_ballon_dor", "fb_clean_sheet_king", "fb_century_caps", "fb_invincible",
        "cr_mega_streak", "cr_grand_master", "cr_log_bait", "cr_reverse_sweep",
        "mlbb_savage", "mlbb_legend", "mlbb_supreme", "mlbb_wicked_sick",
        "mc_netherite", "mc_obsidian", "mc_diamond", "mc_beacon", "mc_enchanted_cue", "mc_redstone_master",
        "mm_headhunter", "mm_veteran_pilot", "mm_nuke", "mm_juggernaut",
        "sus_detective", "sus_veteran_crew", "sus_medbay_scan", "sus_shapeshifter",
        "tr_mega_coin", "tr_zip_line", "tr_ancient_relic", "tr_idol_thief",
        "ss_coin_magnet", "ss_score_multiplier", "ss_jetpack",
        "ludo_king", "ludo_six_on_six", "ludo_unstoppable_roll", "ludo_double_trouble",
        "mvl_endgame", "mvl_infinity_snap", "mvl_thunder_god", "mvl_multiverse", "mvl_vibranium_wall",
        "dc_man_of_steel", "dc_trinity", "dc_white_lantern", "dc_justice_league", "dc_kryptonite"
    )

    private val RARE_IDS = setOf(
        "ben_omnitrix", "ben_four_arms", "ben_swampfire",
        "pr_morphin_time", "pr_zordons_chosen",
        "crk_centurion", "crk_mr_360", "crk_powerplay", "crk_death_overs", "crk_super_over", "crk_orange_cap", "crk_series_mvp",
        "f1_pole_position", "f1_undercut", "f1_fastest_lap", "f1_consistency", "f1_pit_crew", "f1_sprint_king",
        "fb_hat_trick", "fb_golden_boot", "fb_super_sub",
        "cr_three_crown", "cr_arena_vet", "cr_clan_war",
        "mlbb_maniac", "mlbb_unstoppable", "mlbb_mythic", "mlbb_assist_king",
        "mc_emerald", "mc_banker", "mc_combo_crafter",
        "mm_dual_wield", "mm_airstrike", "mm_solo_survivor", "mm_rambo", "mm_kill_streak", "mm_deathmatch_pro", "mm_lone_wolf",
        "sus_impostor", "sus_task_master", "sus_hard_carry", "sus_engineer", "sus_eject_vote",
        "tr_shield_run", "tr_speed_boost",
        "ss_hoverboard", "ss_super_sneakers", "ss_mystery_box", "ss_high_score", "ss_world_tour",
        "ludo_triple_six", "ludo_capture", "ludo_home_run",
        "mvl_avengers", "mvl_vibranium", "mvl_web_slinger",
        "dc_dark_knight", "dc_speed_force", "dc_batgadget",
        // Iconic manual badges rated RARE
        "crk_thala_finish", "fb_puskas", "mlbb_lord_steal", "mc_totem_of_undying", "mvl_i_love_you_3000"
    )

    private fun tierOf(id: String): AchievementTier = when (id) {
        in MYTHIC_IDS -> AchievementTier.MYTHIC
        in EPIC_IDS -> AchievementTier.EPIC
        in RARE_IDS -> AchievementTier.RARE
        else -> AchievementTier.COMMON
    }

    /**
     * Exact 200-badge catalog: **180 AUTO (90%) + 20 MANUAL (10%)** across 15 categories.
     * All 124 previous AUTO IDs + the 20 funniest iconic MANUAL IDs are strictly preserved.
     */
    val ALL_ACHIEVEMENTS: List<AchievementDef> = listOf(
        // ---- CRICKET (16: 14 AUTO + 2 MANUAL) ----
        AchievementDef("crk_centurion", "CENTURION", AchievementCategory.CRICKET, AchievementType.AUTO, "10+ all-time career wins"),
        AchievementDef("crk_mr_360", "MR 360", AchievementCategory.CRICKET, AchievementType.AUTO, "Attributed 2+ different shot tags (BANK, COMBO, BREAK & RUN)"),
        AchievementDef("crk_powerplay", "POWERPLAY", AchievementCategory.CRICKET, AchievementType.AUTO, "Won the opening round (RD 01) in 2+ nights"),
        AchievementDef("crk_death_overs", "DEATH OVERS", AchievementCategory.CRICKET, AchievementType.AUTO, "Won Qualifier 2 or Grand Final in a completed night"),
        AchievementDef("crk_super_over", "SUPER OVER", AchievementCategory.CRICKET, AchievementType.AUTO, "Won a playable Tiebreaker frame"),
        AchievementDef("crk_orange_cap", "ORANGE CAP", AchievementCategory.CRICKET, AchievementType.AUTO, "Top league-stage scorer (most points) in a night"),
        AchievementDef("crk_half_century", "HALF CENTURY", AchievementCategory.CRICKET, AchievementType.AUTO, "25+ all-time career wins"),
        AchievementDef("crk_double_century", "DOUBLE CENTURY", AchievementCategory.CRICKET, AchievementType.AUTO, "75+ all-time career wins"),
        AchievementDef("crk_triple_century", "TRIPLE CENTURY", AchievementCategory.CRICKET, AchievementType.AUTO, "100+ all-time career wins"),
        AchievementDef("crk_purple_cap", "PURPLE CAP", AchievementCategory.CRICKET, AchievementType.AUTO, "Earned 2+ career Silver trophies"),
        AchievementDef("crk_series_mvp", "SERIES MVP", AchievementCategory.CRICKET, AchievementType.AUTO, "Played in 5+ completed nights"),
        AchievementDef("crk_hat_trick_ball", "HAT-TRICK BALL", AchievementCategory.CRICKET, AchievementType.AUTO, "Attributed 3+ career BREAK & RUN tags"),
        AchievementDef("crk_all_rounder", "ALL-ROUNDER", AchievementCategory.CRICKET, AchievementType.AUTO, "Attributed 5+ distinct quick tag types in career"),
        AchievementDef("crk_icc_legend", "ICC LEGEND", AchievementCategory.CRICKET, AchievementType.AUTO, "Played in 20+ completed nights"),
        AchievementDef("crk_golden_duck", "GOLDEN DUCK", AchievementCategory.CRICKET, AchievementType.MANUAL, "Lost on an early scratch or instant exit"),
        AchievementDef("crk_thala_finish", "THALA FINISH", AchievementCategory.CRICKET, AchievementType.MANUAL, "Ice-cold final 8-ball winner under pressure"),

        // ---- F1 (15: 13 AUTO + 2 MANUAL) ----
        AchievementDef("f1_pole_position", "POLE POSITION", AchievementCategory.F1, AchievementType.AUTO, "Finished #1 in the league stage"),
        AchievementDef("f1_grand_chelem", "GRAND CHELEM", AchievementCategory.F1, AchievementType.AUTO, "#1 league seed, won Q1, and won the Grand Final"),
        AchievementDef("f1_undercut", "UNDERCUT", AchievementCategory.F1, AchievementType.AUTO, "Won a tiebreaker or lower-seed playoff match"),
        AchievementDef("f1_fastest_lap", "FASTEST LAP", AchievementCategory.F1, AchievementType.AUTO, "Attributed a BREAK & RUN tag"),
        AchievementDef("f1_consistency", "CONSISTENCY", AchievementCategory.F1, AchievementType.AUTO, "Finished Top 3 in 2+ completed nights"),
        AchievementDef("f1_podium_streak", "PODIUM COLLECTOR", AchievementCategory.F1, AchievementType.AUTO, "Earned 3+ Bronze or better trophies"),
        AchievementDef("f1_pit_crew", "PIT CREW", AchievementCategory.F1, AchievementType.AUTO, "Won 5+ career frames as the BREAK player"),
        AchievementDef("f1_sprint_king", "SPRINT KING", AchievementCategory.F1, AchievementType.AUTO, "Won the opening round (RD 01) in 3+ nights"),
        AchievementDef("f1_drs_overtake", "DRS OVERTAKE", AchievementCategory.F1, AchievementType.AUTO, "Beat the #1 league seed in playoffs 2+ times"),
        AchievementDef("f1_world_champ", "WORLD CHAMPION", AchievementCategory.F1, AchievementType.AUTO, "Earned 5+ career Gold trophies"),
        AchievementDef("f1_seven_time", "SEVEN-TIME CHAMP", AchievementCategory.F1, AchievementType.AUTO, "Earned 7+ career Gold trophies"),
        AchievementDef("f1_apex_predator", "APEX PREDATOR", AchievementCategory.F1, AchievementType.AUTO, "10+ consecutive wins in a night"),
        AchievementDef("f1_pole_king", "POLE KING", AchievementCategory.F1, AchievementType.AUTO, "Finished #1 in league stage 5+ times"),
        AchievementDef("f1_dnf", "DNF", AchievementCategory.F1, AchievementType.MANUAL, "Early exit or unforgettable scratch-out"),
        AchievementDef("f1_smooth_operator", "SMOOTH OPERATOR", AchievementCategory.F1, AchievementType.MANUAL, "Clean cue control and effortless table run"),

        // ---- FOOTBALL (15: 13 AUTO + 2 MANUAL) ----
        AchievementDef("fb_hat_trick", "HAT-TRICK", AchievementCategory.FOOTBALL, AchievementType.AUTO, "3+ consecutive wins in a night"),
        AchievementDef("fb_invincible", "INVINCIBLES", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Unbeaten league stage (0 losses, 3+ games)"),
        AchievementDef("fb_ballon_dor", "BALLON D'OR", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Won 2+ Grand Final trophies"),
        AchievementDef("fb_golden_boot", "GOLDEN BOOT", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Won 1+ Grand Final trophy or 12+ career wins"),
        AchievementDef("fb_park_the_bus", "PARK THE BUS", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Attributed a CLEAN SHEET tag"),
        AchievementDef("fb_treble", "TREBLE", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Won 3+ Grand Final trophies"),
        AchievementDef("fb_wooden_spoon", "WOODEN SPOON", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Finished dead last in 2+ completed nights"),
        AchievementDef("fb_clean_sheet_king", "CLEAN SHEET KING", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Attributed 3+ career CLEAN SHEET tags"),
        AchievementDef("fb_super_sub", "SUPER SUB", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Won 5+ career frames right after sitting IDLE"),
        AchievementDef("fb_century_caps", "CENTURY CAPS", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Played 50+ total league rounds"),
        AchievementDef("fb_goat", "G.O.A.T.", AchievementCategory.FOOTBALL, AchievementType.AUTO, "150+ all-time career wins"),
        AchievementDef("fb_immortal", "IMMORTAL", AchievementCategory.FOOTBALL, AchievementType.AUTO, "2+ undefeated league nights (3+ games each)"),
        AchievementDef("fb_dynasty", "DYNASTY", AchievementCategory.FOOTBALL, AchievementType.AUTO, "Won 3+ completed nights back-to-back"),
        AchievementDef("fb_puskas", "PUSKAS", AchievementCategory.FOOTBALL, AchievementType.MANUAL, "Shot of the night (impossible bank or combo)"),
        AchievementDef("fb_own_goal", "OWN GOAL", AchievementCategory.FOOTBALL, AchievementType.MANUAL, "Potted opponent's ball or handed them the 8-ball"),

        // ---- CLASH ROYALE (15: 13 AUTO + 2 MANUAL) ----
        AchievementDef("cr_three_crown", "THREE CROWN", AchievementCategory.CLASH, AchievementType.AUTO, "3+ podium finishes or 3 CLEAN SHEET tags"),
        AchievementDef("cr_clutch_log", "CLUTCH LOG", AchievementCategory.CLASH, AchievementType.AUTO, "Attributed a CLUTCH tag"),
        AchievementDef("cr_reverse_sweep", "REVERSE SWEEP", AchievementCategory.CLASH, AchievementType.AUTO, "REVERSE SWEEP tag or won Final after losing Q1"),
        AchievementDef("cr_arena_vet", "ARENA VET", AchievementCategory.CLASH, AchievementType.AUTO, "Played in 3+ completed nights"),
        AchievementDef("cr_win_streak", "WIN STREAK", AchievementCategory.CLASH, AchievementType.AUTO, "2+ consecutive wins in a league run"),
        AchievementDef("cr_royal_champion", "ROYAL CHAMPION", AchievementCategory.CLASH, AchievementType.AUTO, "4+ Gold trophies or 75+ career wins"),
        AchievementDef("cr_mega_streak", "MEGA STREAK", AchievementCategory.CLASH, AchievementType.AUTO, "6+ consecutive wins in a night"),
        AchievementDef("cr_log_bait", "LOG BAIT", AchievementCategory.CLASH, AchievementType.AUTO, "Attributed 3+ career CLUTCH tags"),
        AchievementDef("cr_tower_trade", "TOWER TRADE", AchievementCategory.CLASH, AchievementType.AUTO, "Finished a night at exactly 50% win rate (4+ rounds)"),
        AchievementDef("cr_clan_war", "CLAN WAR", AchievementCategory.CLASH, AchievementType.AUTO, "Played 15+ total league rounds"),
        AchievementDef("cr_ultimate_champ", "ULTIMATE CHAMPION", AchievementCategory.CLASH, AchievementType.AUTO, "50+ career wins AND 3+ Gold trophies"),
        AchievementDef("cr_grand_master", "GRAND MASTER", AchievementCategory.CLASH, AchievementType.AUTO, "Finished Top 3 in 8+ completed nights"),
        AchievementDef("cr_win_machine", "WIN MACHINE", AchievementCategory.CLASH, AchievementType.AUTO, "12+ consecutive wins in a night"),
        AchievementDef("cr_hee_hee_hee_haw", "HEE HEE HEE HAW", AchievementCategory.CLASH, AchievementType.MANUAL, "Peak pool-hall banter or brutal mind game"),
        AchievementDef("cr_mid_ladder_menace", "MID-LADDER MENACE", AchievementCategory.CLASH, AchievementType.MANUAL, "Chaotic style that disrupts everyone's rhythm"),

        // ---- MLBB (14: 12 AUTO + 2 MANUAL) ----
        AchievementDef("mlbb_savage", "SAVAGE", AchievementCategory.MLBB, AchievementType.AUTO, "5+ consecutive wins in a streak"),
        AchievementDef("mlbb_maniac", "MANIAC", AchievementCategory.MLBB, AchievementType.AUTO, "4+ consecutive wins in a streak"),
        AchievementDef("mlbb_unstoppable", "UNSTOPPABLE", AchievementCategory.MLBB, AchievementType.AUTO, "60%+ win rate across a completed night (4+ games)"),
        AchievementDef("mlbb_first_blood", "FIRST BLOOD", AchievementCategory.MLBB, AchievementType.AUTO, "Won Round 1 of any league night"),
        AchievementDef("mlbb_team_player", "TEAM PLAYER", AchievementCategory.MLBB, AchievementType.AUTO, "Played 10+ total 2v2 league frames"),
        AchievementDef("mlbb_mythic", "MYTHIC", AchievementCategory.MLBB, AchievementType.AUTO, "Played 30+ total league rounds"),
        AchievementDef("mlbb_legend", "LEGEND", AchievementCategory.MLBB, AchievementType.AUTO, "2+ Gold trophies or 30+ career wins"),
        AchievementDef("mlbb_godlike", "GODLIKE", AchievementCategory.MLBB, AchievementType.AUTO, "7+ consecutive wins in a night"),
        AchievementDef("mlbb_wicked_sick", "WICKED SICK", AchievementCategory.MLBB, AchievementType.AUTO, "60%+ win rate in 3+ completed nights (4+ games each)"),
        AchievementDef("mlbb_assist_king", "ASSIST KING", AchievementCategory.MLBB, AchievementType.AUTO, "Won with 4+ different 2v2 partners"),
        AchievementDef("mlbb_mythical_glory", "MYTHICAL GLORY", AchievementCategory.MLBB, AchievementType.AUTO, "Played 200+ total league rounds"),
        AchievementDef("mlbb_supreme", "SUPREME", AchievementCategory.MLBB, AchievementType.AUTO, "60%+ win rate in 5+ completed nights (4+ games each)"),
        AchievementDef("mlbb_mvp_loss", "MVP LOSS", AchievementCategory.MLBB, AchievementType.MANUAL, "Played lights-out and still dropped the night"),
        AchievementDef("mlbb_lord_steal", "LORD STEAL", AchievementCategory.MLBB, AchievementType.MANUAL, "Snatched the 8-ball right after opponent cleared"),

        // ---- MINECRAFT (13: 11 AUTO + 2 MANUAL) ----
        AchievementDef("mc_netherite", "NETHERITE", AchievementCategory.MINECRAFT, AchievementType.AUTO, "15+ all-time wins or 2+ Gold cups"),
        AchievementDef("mc_diamond", "DIAMOND", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Collected Gold, Silver, and Bronze trophies"),
        AchievementDef("mc_banker", "BANKER", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Attributed a BANK SHOT tag"),
        AchievementDef("mc_combo_crafter", "COMBO CRAFTER", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Attributed a COMBO tag"),
        AchievementDef("mc_obsidian", "OBSIDIAN", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Played 75+ total league rounds"),
        AchievementDef("mc_emerald", "EMERALD TRADER", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Won with 5+ different 2v2 partners"),
        AchievementDef("mc_enchanted_cue", "ENCHANTED CUE", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Attributed 3+ career BANK SHOT tags"),
        AchievementDef("mc_redstone_master", "REDSTONE MASTER", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Attributed 3+ career COMBO tags"),
        AchievementDef("mc_ender_dragon", "ENDER DRAGON", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Won 4+ Grand Final trophies"),
        AchievementDef("mc_bedrock_god", "BEDROCK", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Played in 50+ completed nights"),
        AchievementDef("mc_beacon", "BEACON", AchievementCategory.MINECRAFT, AchievementType.AUTO, "Earned 5+ career Bronze trophies"),
        AchievementDef("mc_creeper", "CREEPER", AchievementCategory.MINECRAFT, AchievementType.MANUAL, "Silent spoiler who ruined someone's run"),
        AchievementDef("mc_totem_of_undying", "TOTEM OF UNDYING", AchievementCategory.MINECRAFT, AchievementType.MANUAL, "Survived an impossible miss to win the frame"),

        // ---- MINI MILITIA (15: 14 AUTO + 1 MANUAL) ----
        AchievementDef("mm_dual_wield", "DUAL WIELD", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Won with 2+ different partners in one night"),
        AchievementDef("mm_airstrike", "AIRSTRIKE", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "BREAK & RUN tag or won RD 01 and RD 02"),
        AchievementDef("mm_solo_survivor", "SOLO SURVIVOR", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Won a tiebreaker or reached Final from #4 seed"),
        AchievementDef("mm_rambo", "RAMBO", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "4+ total wins in a single night"),
        AchievementDef("mm_sniper", "SNIPER", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Attributed a BANK SHOT or COMBO tag"),
        AchievementDef("mm_kill_streak", "KILL STREAK", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "3+ consecutive wins in a night"),
        AchievementDef("mm_deathmatch_pro", "DEATHMATCH PRO", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Played 2+ nights with 50%+ career win rate"),
        AchievementDef("mm_headhunter", "HEADHUNTER", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Won 5+ career playoff matches"),
        AchievementDef("mm_god_tier", "GOD TIER", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "8+ consecutive wins in a night"),
        AchievementDef("mm_lone_wolf", "LONE WOLF", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Finished Top 2 in league stage (5+ rounds)"),
        AchievementDef("mm_veteran_pilot", "VETERAN PILOT", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Played in 12+ completed nights"),
        AchievementDef("mm_nuke", "NUKE", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "5+ total wins in a single night"),
        AchievementDef("mm_commander", "COMMANDER", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "Won 15+ career playoff matches"),
        AchievementDef("mm_juggernaut", "JUGGERNAUT", AchievementCategory.MINI_MILITIA, AchievementType.AUTO, "7+ total wins in a single night"),
        AchievementDef("mm_suicide_bomb", "SUICIDE BOMB", AchievementCategory.MINI_MILITIA, AchievementType.MANUAL, "Scratched on the 8-ball and lost on the spot"),

        // ---- AMONG US (16: 14 AUTO + 2 MANUAL) ----
        AchievementDef("sus_impostor", "IMPOSTOR", AchievementCategory.AMONG_US, AchievementType.AUTO, "Beat the #1 seed or defending champ in playoffs"),
        AchievementDef("sus_crewmate", "CREWMATE", AchievementCategory.AMONG_US, AchievementType.AUTO, "Attributed a CLUTCH or CLEAN SHEET tag"),
        AchievementDef("sus_task_master", "TASK MASTER", AchievementCategory.AMONG_US, AchievementType.AUTO, "Won 8+ total league frames across History"),
        AchievementDef("sus_hard_carry", "HARD CARRY", AchievementCategory.AMONG_US, AchievementType.AUTO, "Won 3+ frames as the BREAK player in one night"),
        AchievementDef("sus_emergency_meeting", "EMERGENCY MEETING", AchievementCategory.AMONG_US, AchievementType.AUTO, "Played in a Tiebreaker frame"),
        AchievementDef("sus_ejected", "EJECTED", AchievementCategory.AMONG_US, AchievementType.AUTO, "Finished in the prank-badge zone (4th–6th)"),
        AchievementDef("sus_clear", "CLEAR", AchievementCategory.AMONG_US, AchievementType.AUTO, "Completed a night (3+ games) with zero foul tags"),
        AchievementDef("sus_sabotage", "SABOTAGE", AchievementCategory.AMONG_US, AchievementType.AUTO, "Finished bottom 2 in 2+ completed nights"),
        AchievementDef("sus_medbay_scan", "MEDBAY SCAN", AchievementCategory.AMONG_US, AchievementType.AUTO, "Completed 3+ nights with zero foul tags (3+ games)"),
        AchievementDef("sus_shapeshifter", "SHAPESHIFTER", AchievementCategory.AMONG_US, AchievementType.AUTO, "Won 2+ career Tiebreaker frames"),
        AchievementDef("sus_engineer", "ENGINEER", AchievementCategory.AMONG_US, AchievementType.AUTO, "Earned 2+ career Silver trophies"),
        AchievementDef("sus_eject_vote", "EJECT VOTE", AchievementCategory.AMONG_US, AchievementType.AUTO, "Played in 2+ career Tiebreaker frames"),
        AchievementDef("sus_detective", "DETECTIVE", AchievementCategory.AMONG_US, AchievementType.AUTO, "Beat your career Nemesis 3+ times"),
        AchievementDef("sus_veteran_crew", "VETERAN CREW", AchievementCategory.AMONG_US, AchievementType.AUTO, "Completed 10+ nights with zero foul tags"),
        AchievementDef("sus_self_report", "SELF REPORT", AchievementCategory.AMONG_US, AchievementType.MANUAL, "Called your own foul before anyone even noticed"),
        AchievementDef("sus_sus", "SUS", AchievementCategory.AMONG_US, AchievementType.MANUAL, "Questionable pocket call or suspiciously lucky kiss"),

        // ---- TEMPLE RUN (11: 10 AUTO + 1 MANUAL) ----
        AchievementDef("tr_demon_monkey", "DEMON MONKEY", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Took 3+ losses in a single night"),
        AchievementDef("tr_idol_thief", "IDOL THIEF", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Won the championship on your debut night"),
        AchievementDef("tr_mega_coin", "MEGA COIN", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "50+ all-time career wins"),
        AchievementDef("tr_shield_run", "SHIELD RUN", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Finished a night with ≤1 loss (min. 4 rounds)"),
        AchievementDef("tr_zip_line", "ZIP LINE", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Won 3 consecutive playoff/final matches"),
        AchievementDef("tr_resurrect", "RESURRECT", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Won a match immediately after a loss"),
        AchievementDef("tr_speed_boost", "SPEED BOOST", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Won both RD 01 and RD 02 of a night"),
        AchievementDef("tr_ancient_relic", "ANCIENT RELIC", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Played 10+ total completed nights"),
        AchievementDef("tr_eternal_runner", "ETERNAL RUNNER", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "Played 40+ total completed nights"),
        AchievementDef("tr_legend_idol", "LEGEND IDOL", AchievementCategory.TEMPLE_RUN, AchievementType.AUTO, "5+ Gold AND 3+ Silver trophies"),
        AchievementDef("tr_cliff_drop", "CLIFF DROP", AchievementCategory.TEMPLE_RUN, AchievementType.MANUAL, "Blew a massive lead right off the edge"),

        // ---- SUBWAY SURFERS (11: 10 AUTO + 1 MANUAL) ----
        AchievementDef("ss_hoverboard", "HOVERBOARD", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "Won a Tiebreaker to survive elimination"),
        AchievementDef("ss_jetpack", "JETPACK", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "Won 4 rounds in a row in a night"),
        AchievementDef("ss_coin_magnet", "COIN MAGNET", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "Won 10+ rounds with the same partner across nights"),
        AchievementDef("ss_super_sneakers", "SUPER SNEAKERS", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "Beat the #1 league seed in playoffs"),
        AchievementDef("ss_mystery_box", "MYSTERY BOX", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "Won with 5+ different 2v2 partners"),
        AchievementDef("ss_score_multiplier", "SCORE MULTIPLIER", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "70%+ career win rate (min. 15 rounds)"),
        AchievementDef("ss_high_score", "HIGH SCORE", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "Single-night best of 5+ wins"),
        AchievementDef("ss_world_tour", "WORLD TOUR", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "Played 20+ total rounds across nights"),
        AchievementDef("ss_mega_multiplier", "MEGA MULTIPLIER", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "80%+ career win rate (min. 20 rounds)"),
        AchievementDef("ss_top_run", "TOP RUN", AchievementCategory.SUBWAY_SURFERS, AchievementType.AUTO, "Single-night record of 8+ wins"),
        AchievementDef("ss_train_crash", "TRAIN CRASH", AchievementCategory.SUBWAY_SURFERS, AchievementType.MANUAL, "Scratched head-on into the final black ball"),

        // ---- LUDO KING (11: 10 AUTO + 1 MANUAL) ----
        AchievementDef("ludo_six_on_six", "SIX ON SIX", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Won 6+ rounds in a single night"),
        AchievementDef("ludo_triple_six", "TRIPLE SIX", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Won 3 consecutive rounds in a night"),
        AchievementDef("ludo_safe_zone", "SAFE ZONE", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Finished a night without hitting bottom 2"),
        AchievementDef("ludo_capture", "CAPTURE", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Defeated the defending champion in a match"),
        AchievementDef("ludo_home_run", "HOME RUN", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Won the Grand Final"),
        AchievementDef("ludo_double_trouble", "DOUBLE TROUBLE", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Won 2+ nights' best-duo crowns with the same partner"),
        AchievementDef("ludo_snake_eyes", "SNAKE EYES", AchievementCategory.LUDO_KING, AchievementType.AUTO, "2+ consecutive losses in a night"),
        AchievementDef("ludo_king", "LUDO KING", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Earned 3+ career Gold trophies"),
        AchievementDef("ludo_emperor", "LUDO EMPEROR", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Earned 6+ career Gold trophies"),
        AchievementDef("ludo_unstoppable_roll", "SIX ROLL STREAK", AchievementCategory.LUDO_KING, AchievementType.AUTO, "Won 6 consecutive rounds in a night"),
        AchievementDef("ludo_cut_at_home", "CUT AT HOME", AchievementCategory.LUDO_KING, AchievementType.MANUAL, "Sniped someone's win right at the finish line"),

        // ---- MARVEL (11: 10 AUTO + 1 MANUAL) ----
        AchievementDef("mvl_endgame", "ENDGAME", AchievementCategory.MARVEL, AchievementType.AUTO, "Won Grand Final after coming through Eliminator/Q2"),
        AchievementDef("mvl_infinity_snap", "INFINITY SNAP", AchievementCategory.MARVEL, AchievementType.AUTO, "Attributed 5+ career BREAK & RUN tags"),
        AchievementDef("mvl_avengers", "AVENGERS", AchievementCategory.MARVEL, AchievementType.AUTO, "Won 10+ total 2v2 league matches"),
        AchievementDef("mvl_vibranium", "VIBRANIUM", AchievementCategory.MARVEL, AchievementType.AUTO, "Attributed 2+ career CLEAN SHEET tags"),
        AchievementDef("mvl_web_slinger", "WEB-SLINGER", AchievementCategory.MARVEL, AchievementType.AUTO, "Attributed 3+ career COMBO tags"),
        AchievementDef("mvl_thunder_god", "THUNDER GOD", AchievementCategory.MARVEL, AchievementType.AUTO, "Won 2+ completed nights back-to-back"),
        AchievementDef("mvl_multiverse", "MULTIVERSE", AchievementCategory.MARVEL, AchievementType.AUTO, "Played 15+ total completed nights"),
        AchievementDef("mvl_iron_will", "IRON WILL", AchievementCategory.MARVEL, AchievementType.AUTO, "Played 100+ total league rounds"),
        AchievementDef("mvl_one_above_all", "ONE ABOVE ALL", AchievementCategory.MARVEL, AchievementType.AUTO, "125+ all-time career wins"),
        AchievementDef("mvl_vibranium_wall", "VIBRANIUM WALL", AchievementCategory.MARVEL, AchievementType.AUTO, "Attributed 5+ career CLEAN SHEET tags"),
        AchievementDef("mvl_i_love_you_3000", "I LOVE YOU 3000", AchievementCategory.MARVEL, AchievementType.MANUAL, "All-time legendary clutch or wholesome night win"),

        // ---- DC (11: 10 AUTO + 1 MANUAL) ----
        AchievementDef("dc_dark_knight", "DARK KNIGHT", AchievementCategory.DC, AchievementType.AUTO, "Won a night without finishing #1 in league standings"),
        AchievementDef("dc_man_of_steel", "MAN OF STEEL", AchievementCategory.DC, AchievementType.AUTO, "Undefeated in league stage (min. 4 rounds)"),
        AchievementDef("dc_speed_force", "SPEED FORCE", AchievementCategory.DC, AchievementType.AUTO, "Won opening round (RD 01) in 3+ different nights"),
        AchievementDef("dc_justice_league", "JUSTICE LEAGUE", AchievementCategory.DC, AchievementType.AUTO, "Won with 6+ different 2v2 partners"),
        AchievementDef("dc_kryptonite", "KRYPTONITE", AchievementCategory.DC, AchievementType.AUTO, "Beat your career Nemesis in a match"),
        AchievementDef("dc_batgadget", "BATGADGET", AchievementCategory.DC, AchievementType.AUTO, "Attributed 3+ distinct quick tag types in career"),
        AchievementDef("dc_trinity", "TRINITY", AchievementCategory.DC, AchievementType.AUTO, "Earned Gold, Silver, AND Bronze at least once"),
        AchievementDef("dc_gotham_king", "GOTHAM KING", AchievementCategory.DC, AchievementType.AUTO, "Hold #1 on All-Time Leaderboard with 3+ trophies"),
        AchievementDef("dc_white_lantern", "WHITE LANTERN", AchievementCategory.DC, AchievementType.AUTO, "Won with 8+ different 2v2 partners"),
        AchievementDef("dc_bat_family", "BAT FAMILY", AchievementCategory.DC, AchievementType.AUTO, "Won 20+ rounds with the same duo partner"),
        AchievementDef("dc_joker_chaos", "JOKER CHAOS", AchievementCategory.DC, AchievementType.MANUAL, "Total table chaos where a wild fluke pot won it"),

        // ---- BEN 10 (14: ALL AUTO) ----
        AchievementDef("ben_omnitrix", "OMNITRIX UNLOCK", AchievementCategory.BEN_10, AchievementType.AUTO, "Won your first Grand Final championship night"),
        AchievementDef("ben_heatblast", "HEATBLAST", AchievementCategory.BEN_10, AchievementType.AUTO, "5+ consecutive wins in a night"),
        AchievementDef("ben_xlr8", "XLR8", AchievementCategory.BEN_10, AchievementType.AUTO, "Won Rounds 1, 2 & 3 in one night"),
        AchievementDef("ben_four_arms", "FOUR ARMS", AchievementCategory.BEN_10, AchievementType.AUTO, "4+ total wins in a single night"),
        AchievementDef("ben_diamondhead", "DIAMONDHEAD", AchievementCategory.BEN_10, AchievementType.AUTO, "Undefeated league stage (min. 3 games)"),
        AchievementDef("ben_alien_x", "ALIEN X", AchievementCategory.BEN_10, AchievementType.AUTO, "100+ career wins OR 75%+ win rate over 30+ rounds"),
        AchievementDef("ben_way_big", "WAY BIG", AchievementCategory.BEN_10, AchievementType.AUTO, "Won Grand Final as the #1 league seed"),
        AchievementDef("ben_ghostfreak", "GHOSTFREAK", AchievementCategory.BEN_10, AchievementType.AUTO, "Won a night after entering playoffs via Eliminator"),
        AchievementDef("ben_swampfire", "SWAMPFIRE", AchievementCategory.BEN_10, AchievementType.AUTO, "Won 2+ matches immediately after a loss"),
        AchievementDef("ben_humungousaur", "HUMUNGOUSAUR", AchievementCategory.BEN_10, AchievementType.AUTO, "60+ all-time career wins"),
        AchievementDef("ben_feedback", "FEEDBACK", AchievementCategory.BEN_10, AchievementType.AUTO, "Attributed 5+ distinct quick tag types in career"),
        AchievementDef("ben_cannonbolt", "CANNONBOLT", AchievementCategory.BEN_10, AchievementType.AUTO, "Played in 25+ completed nights"),
        AchievementDef("ben_clockwork", "CLOCKWORK", AchievementCategory.BEN_10, AchievementType.AUTO, "Played 150+ total league rounds"),
        AchievementDef("ben_atomix", "ATOMIX", AchievementCategory.BEN_10, AchievementType.AUTO, "Earned 10+ career Gold trophies"),

        // ---- POWER RANGERS (12: ALL AUTO) ----
        AchievementDef("pr_morphin_time", "MORPHIN TIME", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Played in 5+ completed nights"),
        AchievementDef("pr_megazord", "MEGAZORD", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Won 15+ rounds with the same duo partner"),
        AchievementDef("pr_red_ranger", "RED RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Hold #1 on the All-Time Leaderboard"),
        AchievementDef("pr_green_ranger", "GREEN RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Beat the #1 league seed in playoffs"),
        AchievementDef("pr_white_ranger", "WHITE RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Won 3+ Grand Final trophies"),
        AchievementDef("pr_zordons_chosen", "ZORDON'S CHOSEN", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Attributed 3+ different shot tags (BANK/COMBO/BREAK & RUN)"),
        AchievementDef("pr_blue_ranger", "BLUE RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "70%+ career win rate over 20+ rounds"),
        AchievementDef("pr_pink_ranger", "PINK RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Earned 3+ career Silver trophies"),
        AchievementDef("pr_yellow_ranger", "YELLOW RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Won with 7+ different 2v2 partners"),
        AchievementDef("pr_black_ranger", "BLACK RANGER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Earned 3+ career Bronze trophies"),
        AchievementDef("pr_alpha_5", "ALPHA 5", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Played in 30+ completed nights"),
        AchievementDef("pr_dino_thunder", "DINO THUNDER", AchievementCategory.POWER_RANGERS, AchievementType.AUTO, "Won 10+ career playoff matches")
    ).map { it.copy(tier = tierOf(it.id)) }

    val DEF_BY_ID: Map<String, AchievementDef> = ALL_ACHIEVEMENTS.associateBy { it.id }

    /**
     * Deterministically computes all 180 AUTO + 20 MANUAL unlocks from History, Active Tournament,
     * Tiebreakers, Playoffs, attributed `tagTargets`, and saved `manualAchievements`.
     * Zero extra persisted counters, zero drift on delete/rollback.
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
        val oppRecordMap = mutableMapOf<String, MutableMap<String, Pair<Int, Int>>>()
        val playoffWinsTotal = mutableMapOf<String, Int>()
        val playoffTopSeedBeats = mutableMapOf<String, Int>()
        val tiebreakerPlays = mutableMapOf<String, Int>()
        val tiebreakerWins = mutableMapOf<String, Int>()
        val playoffConsecWins = mutableMapOf<String, Int>()
        val afterIdleWins = mutableMapOf<String, Int>()
        val bounceBackWins = mutableMapOf<String, Int>()
        val lastPlaceCount = mutableMapOf<String, Int>()
        val bottomTwoCount = mutableMapOf<String, Int>()
        val cleanNights = mutableMapOf<String, Int>()
        val hotNights60 = mutableMapOf<String, Int>()
        val undefeatedNights = mutableMapOf<String, Int>()
        val topSeedNights = mutableMapOf<String, Int>()
        val bestDuoWinsByPartner = mutableMapOf<String, MutableMap<String, Int>>()
        val bestNightWins = mutableMapOf<String, Int>()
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
            val lostLastMatch = mutableMapOf<String, Boolean>()
            val hadLossPreviously = mutableMapOf<String, Boolean>()
            val partnersWonWith = mutableMapOf<String, MutableSet<String>>()
            val partnerWinsTonight = mutableMapOf<String, MutableMap<String, Int>>()
            val breakWinsTonight = mutableMapOf<String, Int>()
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
                        if (hadLossPreviously[k] == true) unlock("tr_resurrect", k)
                        if (lostLastMatch[k] == true) {
                            bounceBackWins[k] = (bounceBackWins[k] ?: 0) + 1
                        }
                        if (wasIdleLast[k] == true) {
                            afterIdleWins[k] = (afterIdleWins[k] ?: 0) + 1
                        }
                        if (r.roundNumber == 1) {
                            rd1Wins[k] = (rd1Wins[k] ?: 0) + 1
                            rd1WinKeys += k
                            unlock("mlbb_first_blood", k)
                        }
                        if (r.roundNumber == 2) rd2WinKeys += k
                        if (r.roundNumber == 3) rd3WinKeys += k
                        if (r.breakerId == pid) {
                            breakWinsTonight[k] = (breakWinsTonight[k] ?: 0) + 1
                            breakWinsTotal[k] = (breakWinsTotal[k] ?: 0) + 1
                        }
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
                        lostLastMatch[k] = false
                        if (ws > (bestWinStreak[k] ?: 0)) bestWinStreak[k] = ws
                    } else {
                        hadLossPreviously[k] = true
                        lostLastMatch[k] = true
                        winnerKeys.forEach { wk -> recordOpponent(k, wk, pWon = false) }
                        curWinStreak[k] = 0
                        val ls = (curLossStreak[k] ?: 0) + 1
                        curLossStreak[k] = ls
                        if (ls >= 2) unlock("ludo_snake_eyes", k)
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
                rd1WinKeys.intersect(rd2WinKeys).forEach { k ->
                    unlock("mm_airstrike", k)
                    unlock("tr_speed_boost", k)
                }
                rd1WinKeys.intersect(rd2WinKeys).intersect(rd3WinKeys).forEach { k ->
                    unlock("ben_xlr8", k)
                }
                breakWinsTonight.forEach { (k, bw) ->
                    if (bw >= 3) unlock("sus_hard_carry", k)
                }
                playedTonight.forEach { (k, gp) ->
                    if (gp >= 3 && k !in negTaggedTonight) {
                        unlock("sus_clear", k)
                        cleanNights[k] = (cleanNights[k] ?: 0) + 1
                    }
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
                nameById[id]?.let { nm ->
                    val tk = registerName(nm)
                    unlock("f1_pole_position", tk)
                    topSeedNights[tk] = (topSeedNights[tk] ?: 0) + 1
                }
            }

            val nightWins = mutableMapOf<String, Int>()
            leagueOnly.forEach { row ->
                val k = registerName(row.playerName)
                totalWins[k] = (totalWins[k] ?: 0) + row.wins
                totalLeagueWins[k] = (totalLeagueWins[k] ?: 0) + row.wins
                nightWins[k] = (nightWins[k] ?: 0) + row.wins
                if (row.losses >= 3) unlock("tr_demon_monkey", k)
                if (row.played >= 3 && row.losses == 0) {
                    unlock("fb_invincible", k)
                    unlock("ben_diamondhead", k)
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

            // Tiebreakers
            snap.tiebreakerMatches.forEach { tb ->
                nameById[tb.playerAId]?.let { nm ->
                    val k = registerName(nm)
                    unlock("sus_emergency_meeting", k)
                    tiebreakerPlays[k] = (tiebreakerPlays[k] ?: 0) + 1
                }
                nameById[tb.playerBId]?.let { nm ->
                    val k = registerName(nm)
                    unlock("sus_emergency_meeting", k)
                    tiebreakerPlays[k] = (tiebreakerPlays[k] ?: 0) + 1
                }
                val wId = tb.winnerId ?: return@forEach
                val lId = tb.loserId
                nameById[wId]?.let { nm ->
                    val k = registerName(nm)
                    tiebreakerWins[k] = (tiebreakerWins[k] ?: 0) + 1
                    unlock("crk_super_over", k)
                    unlock("f1_undercut", k)
                    unlock("mm_solo_survivor", k)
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

            // Playoffs
            val b = snap.playoffs
            var nightChampKey: String? = null
            if (b != null) {
                val seedIndex = b.seededTop4Ids.withIndex().associate { it.value to it.index }
                val q1Winner = b.qualifier1.winnerId
                val q1Loser = b.qualifier1.loserId
                val elimWinner = b.eliminator.winnerId
                val q2Winner = b.qualifier2.winnerId
                val champId = b.championId

                listOf(b.qualifier1, b.eliminator, b.qualifier2, b.grandFinal).forEach { m ->
                    val wId = m.winnerId ?: return@forEach
                    val lId = m.loserId ?: return@forEach
                    val wName = nameById[wId] ?: return@forEach
                    val wKey = registerName(wName)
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
                    if (ws != null && ls != null && ws > ls) {
                        unlock("f1_undercut", wKey)
                    }

                    if (lId == topSeedId) {
                        unlock("ss_super_sneakers", wKey)
                        unlock("pr_green_ranger", wKey)
                        playoffTopSeedBeats[wKey] = (playoffTopSeedBeats[wKey] ?: 0) + 1
                    }
                    if (lId == topSeedId || (prevChampKey != null && lKey == prevChampKey)) {
                        unlock("sus_impostor", wKey)
                    }
                    if (prevChampKey != null && lKey == prevChampKey) {
                        unlock("ludo_capture", wKey)
                    }
                }

                val seed4Id = b.seededTop4Ids.getOrNull(3)
                if (seed4Id != null && (b.grandFinal.playerAId == seed4Id || b.grandFinal.playerBId == seed4Id)) {
                    nameById[seed4Id]?.let { unlock("mm_solo_survivor", registerName(it)) }
                }

                q2Winner?.let { id -> nameById[id]?.let { unlock("crk_death_overs", registerName(it)) } }
                champId?.let { id ->
                    nameById[id]?.let { nm ->
                        val ck = registerName(nm)
                        nightChampKey = ck
                        unlock("crk_death_overs", ck)
                        unlock("ludo_home_run", ck)
                        unlock("ben_omnitrix", ck)
                        if (ck in debutKeys) unlock("tr_idol_thief", ck)
                        if (prevNightWinnerKey != null && prevNightWinnerKey == ck) unlock("mvl_thunder_god", ck)
                        if (id != topSeedId) unlock("dc_dark_knight", ck)
                        if (id == topSeedId) unlock("ben_way_big", ck)
                        if (id == elimWinner) unlock("ben_ghostfreak", ck)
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
                if (nw > (bestNightWins[k] ?: 0)) bestNightWins[k] = nw
                if (nw >= 4) {
                    unlock("mm_rambo", k)
                    unlock("ben_four_arms", k)
                }
                if (nw >= 5) {
                    unlock("mm_nuke", k)
                    unlock("ss_high_score", k)
                }
                if (nw >= 6) unlock("ludo_six_on_six", k)
                if (nw >= 7) unlock("mm_juggernaut", k)
                if (nw >= 8) unlock("ss_top_run", k)
            }

            val placements = TournamentEngine.extractFinalPlacements(snap)
            val totalPlayers = snap.playerCount.coerceAtLeast(placements.size)
            placements.forEach { fp ->
                val pk = registerName(fp.playerName)
                if (fp.finalRank in 4..6) unlock("sus_ejected", pk)
                if (totalPlayers >= 3 && fp.finalRank <= totalPlayers - 2) unlock("ludo_safe_zone", pk)
                if (totalPlayers >= 3 && fp.finalRank >= totalPlayers - 1) {
                    bottomTwoCount[pk] = (bottomTwoCount[pk] ?: 0) + 1
                }
                if (totalPlayers >= 2 && fp.finalRank == totalPlayers) {
                    lastPlaceCount[pk] = (lastPlaceCount[pk] ?: 0) + 1
                }
            }
        }

        // Also include live active tournament for instant tag/streak/RD1 feedback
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

        // Cumulative & tag-based AUTO achievements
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
            val reverseSweeps = tags["REVERSE SWEEP"] ?: 0
            val shotVariety = listOf("BANK SHOT", "COMBO", "BREAK & RUN").count { (tags[it] ?: 0) >= 1 }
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
            if (wins >= 10) unlock("crk_centurion", key)
            if (wins >= 25) unlock("crk_half_century", key)
            if (wins >= 75) unlock("crk_double_century", key)
            if (wins >= 100) unlock("crk_triple_century", key)
            if (shotVariety >= 2) unlock("crk_mr_360", key)
            if ((rd1Wins[key] ?: 0) >= 2) unlock("crk_powerplay", key)
            if (awards.silverCount >= 2) unlock("crk_purple_cap", key)
            if (nights >= 5) unlock("crk_series_mvp", key)
            if (breakRuns >= 3) unlock("crk_hat_trick_ball", key)
            if (distinctTagTypes >= 5) unlock("crk_all_rounder", key)
            if (nights >= 20) unlock("crk_icc_legend", key)

            // F1
            if (breakRuns >= 1) unlock("f1_fastest_lap", key, breakRuns)
            if (podiumTotal >= 2) unlock("f1_consistency", key)
            if (podiumTotal >= 3) unlock("f1_podium_streak", key)
            if ((breakWinsTotal[key] ?: 0) >= 5) unlock("f1_pit_crew", key)
            if ((rd1Wins[key] ?: 0) >= 3) unlock("f1_sprint_king", key)
            if ((playoffTopSeedBeats[key] ?: 0) >= 2) unlock("f1_drs_overtake", key)
            if (awards.goldCount >= 5) unlock("f1_world_champ", key)
            if (awards.goldCount >= 7) unlock("f1_seven_time", key)
            if (streak >= 10) unlock("f1_apex_predator", key)
            if ((topSeedNights[key] ?: 0) >= 5) unlock("f1_pole_king", key)

            // Football
            if (streak >= 3) unlock("fb_hat_trick", key)
            if (awards.goldCount >= 2) unlock("fb_ballon_dor", key)
            if (awards.goldCount >= 3) unlock("fb_treble", key)
            if (awards.goldCount >= 1 || wins >= 12) unlock("fb_golden_boot", key)
            if (cleanSheets >= 1) unlock("fb_park_the_bus", key, cleanSheets)
            if (cleanSheets >= 3) unlock("fb_clean_sheet_king", key)
            if ((lastPlaceCount[key] ?: 0) >= 2) unlock("fb_wooden_spoon", key)
            if ((afterIdleWins[key] ?: 0) >= 5) unlock("fb_super_sub", key)
            if (played >= 50) unlock("fb_century_caps", key)
            if (wins >= 150) unlock("fb_goat", key)
            if ((undefeatedNights[key] ?: 0) >= 2) unlock("fb_immortal", key)
            if ((maxConsecTitles[key] ?: 0) >= 3) unlock("fb_dynasty", key)

            // Clash Royale
            if (podiumTotal >= 3 || cleanSheets >= 3) unlock("cr_three_crown", key)
            if (clutches >= 1) unlock("cr_clutch_log", key, clutches)
            if (clutches >= 3) unlock("cr_log_bait", key)
            if (reverseSweeps >= 1) unlock("cr_reverse_sweep", key, reverseSweeps)
            if (nights >= 3) unlock("cr_arena_vet", key)
            if (streak >= 2) unlock("cr_win_streak", key)
            if (streak >= 6) unlock("cr_mega_streak", key)
            if (streak >= 12) unlock("cr_win_machine", key)
            if (awards.goldCount >= 4 || wins >= 75) unlock("cr_royal_champion", key)
            if (wins >= 50 && awards.goldCount >= 3) unlock("cr_ultimate_champ", key)
            if (podiumTotal >= 8) unlock("cr_grand_master", key)
            if (played >= 15) unlock("cr_clan_war", key)

            // MLBB
            if (streak >= 4) unlock("mlbb_maniac", key)
            if (streak >= 5) unlock("mlbb_savage", key)
            if (streak >= 7) unlock("mlbb_godlike", key)
            if (played >= 10) unlock("mlbb_team_player", key)
            if (played >= 30) unlock("mlbb_mythic", key)
            if (played >= 200) unlock("mlbb_mythical_glory", key)
            if (awards.goldCount >= 2 || wins >= 30) unlock("mlbb_legend", key)
            if ((hotNights60[key] ?: 0) >= 3) unlock("mlbb_wicked_sick", key)
            if ((hotNights60[key] ?: 0) >= 5) unlock("mlbb_supreme", key)
            if (distinctPartnersWon >= 4) unlock("mlbb_assist_king", key)

            // Minecraft
            if (wins >= 15 || awards.goldCount >= 2) unlock("mc_netherite", key)
            if (awards.goldCount >= 1 && awards.silverCount >= 1 && awards.bronzeCount >= 1) {
                unlock("mc_diamond", key)
                unlock("dc_trinity", key)
            }
            if (bankShots >= 1) unlock("mc_banker", key, bankShots)
            if (bankShots >= 3) unlock("mc_enchanted_cue", key)
            if (combos >= 1) unlock("mc_combo_crafter", key, combos)
            if (combos >= 3) unlock("mc_redstone_master", key)
            if (played >= 75) unlock("mc_obsidian", key)
            if (distinctPartnersWon >= 5) unlock("mc_emerald", key)
            if (awards.goldCount >= 4) unlock("mc_ender_dragon", key)
            if (nights >= 50) unlock("mc_bedrock_god", key)
            if (awards.bronzeCount >= 5) unlock("mc_beacon", key)

            // Mini Militia
            if (breakRuns >= 1) unlock("mm_airstrike", key)
            if (bankShots >= 1 || combos >= 1) unlock("mm_sniper", key)
            if (streak >= 3) unlock("mm_kill_streak", key)
            if (streak >= 8) unlock("mm_god_tier", key)
            if (nights >= 2 && played > 0 && leagueWins * 2 >= played) unlock("mm_deathmatch_pro", key)
            if (playoffWins >= 5) unlock("mm_headhunter", key)
            if (playoffWins >= 15) unlock("mm_commander", key)
            if (nights >= 12) unlock("mm_veteran_pilot", key)

            // Among Us
            if (clutches >= 1 || cleanSheets >= 1) unlock("sus_crewmate", key)
            if (leagueWins >= 8) unlock("sus_task_master", key)
            if ((bottomTwoCount[key] ?: 0) >= 2) unlock("sus_sabotage", key)
            if ((cleanNights[key] ?: 0) >= 3) unlock("sus_medbay_scan", key)
            if ((cleanNights[key] ?: 0) >= 10) unlock("sus_veteran_crew", key)
            if ((tiebreakerWins[key] ?: 0) >= 2) unlock("sus_shapeshifter", key)
            if (awards.silverCount >= 2) unlock("sus_engineer", key)
            if ((tiebreakerPlays[key] ?: 0) >= 2) unlock("sus_eject_vote", key)
            if (nemesisBeats >= 3) unlock("sus_detective", key)

            // Temple Run
            if (wins >= 50) unlock("tr_mega_coin", key)
            if (nights >= 10) unlock("tr_ancient_relic", key)
            if (nights >= 40) unlock("tr_eternal_runner", key)
            if (awards.goldCount >= 5 && awards.silverCount >= 3) unlock("tr_legend_idol", key)

            // Subway Surfers
            if (streak >= 4) unlock("ss_jetpack", key)
            if (maxPartnerWins >= 10) unlock("ss_coin_magnet", key)
            if (distinctPartnersWon >= 5) unlock("ss_mystery_box", key)
            if (played >= 15 && winRatePct >= 70.0) unlock("ss_score_multiplier", key)
            if (played >= 20 && winRatePct >= 80.0) unlock("ss_mega_multiplier", key)
            if (played >= 20) unlock("ss_world_tour", key)

            // Ludo King
            if (streak >= 3) unlock("ludo_triple_six", key)
            if (streak >= 6) unlock("ludo_unstoppable_roll", key)
            if (maxBestDuoCrowns >= 2) unlock("ludo_double_trouble", key)
            if (awards.goldCount >= 3) unlock("ludo_king", key)
            if (awards.goldCount >= 6) unlock("ludo_emperor", key)

            // Marvel
            if (breakRuns >= 5) unlock("mvl_infinity_snap", key)
            if (leagueWins >= 10) unlock("mvl_avengers", key)
            if (cleanSheets >= 2) unlock("mvl_vibranium", key)
            if (cleanSheets >= 5) unlock("mvl_vibranium_wall", key)
            if (combos >= 3) unlock("mvl_web_slinger", key)
            if (nights >= 15) unlock("mvl_multiverse", key)
            if (played >= 100) unlock("mvl_iron_will", key)
            if (wins >= 125) unlock("mvl_one_above_all", key)

            // DC
            if ((rd1Wins[key] ?: 0) >= 3) unlock("dc_speed_force", key)
            if (distinctPartnersWon >= 6) unlock("dc_justice_league", key)
            if (distinctPartnersWon >= 8) unlock("dc_white_lantern", key)
            if (maxPartnerWins >= 20) unlock("dc_bat_family", key)
            if (nemesisBeats >= 1) unlock("dc_kryptonite", key)
            if (distinctTagTypes >= 3) unlock("dc_batgadget", key)
            if (key == allTimeLeaderKey && awards.goldCount >= 3) unlock("dc_gotham_king", key)

            // Ben 10
            if (streak >= 5) unlock("ben_heatblast", key)
            if (wins >= 100 || (played >= 30 && winRatePct >= 75.0)) unlock("ben_alien_x", key)
            if ((bounceBackWins[key] ?: 0) >= 2) unlock("ben_swampfire", key)
            if (wins >= 60) unlock("ben_humungousaur", key)
            if (distinctTagTypes >= 5) unlock("ben_feedback", key)
            if (nights >= 25) unlock("ben_cannonbolt", key)
            if (played >= 150) unlock("ben_clockwork", key)
            if (awards.goldCount >= 10) unlock("ben_atomix", key)

            // Power Rangers
            if (nights >= 5) unlock("pr_morphin_time", key)
            if (maxPartnerWins >= 15) unlock("pr_megazord", key)
            if (key == allTimeLeaderKey) unlock("pr_red_ranger", key)
            if (awards.goldCount >= 3) unlock("pr_white_ranger", key)
            if (shotVariety >= 3) unlock("pr_zordons_chosen", key)
            if (played >= 20 && winRatePct >= 70.0) unlock("pr_blue_ranger", key)
            if (awards.silverCount >= 3) unlock("pr_pink_ranger", key)
            if (distinctPartnersWon >= 7) unlock("pr_yellow_ranger", key)
            if (awards.bronzeCount >= 3) unlock("pr_black_ranger", key)
            if (nights >= 30) unlock("pr_alpha_5", key)
            if (playoffWins >= 10) unlock("pr_dino_thunder", key)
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
