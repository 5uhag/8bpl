package com.suhag.poolleague.data

import java.util.Locale

object AchievementsEngine {

    /**
     * Exact 170-badge catalog: 124 AUTO + 46 MANUAL across 13 categories.
     * Existing 70 badge IDs are strictly preserved for 100% backward compatibility.
     */
    val ALL_ACHIEVEMENTS: List<AchievementDef> = listOf(
        // ---- CRICKET (17: 11 AUTO + 6 MANUAL) ----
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
            id = "crk_half_century",
            title = "HALF CENTURY",
            category = AchievementCategory.CRICKET,
            type = AchievementType.AUTO,
            description = "25+ all-time career wins"
        ),
        AchievementDef(
            id = "crk_double_century",
            title = "DOUBLE CENTURY",
            category = AchievementCategory.CRICKET,
            type = AchievementType.AUTO,
            description = "75+ all-time career wins"
        ),
        AchievementDef(
            id = "crk_purple_cap",
            title = "PURPLE CAP",
            category = AchievementCategory.CRICKET,
            type = AchievementType.AUTO,
            description = "Earned 2+ career Silver trophies"
        ),
        AchievementDef(
            id = "crk_series_mvp",
            title = "SERIES MVP",
            category = AchievementCategory.CRICKET,
            type = AchievementType.AUTO,
            description = "Played in 5+ completed nights"
        ),
        AchievementDef(
            id = "crk_hat_trick_ball",
            title = "HAT-TRICK BALL",
            category = AchievementCategory.CRICKET,
            type = AchievementType.AUTO,
            description = "Attributed 3+ career BREAK & RUN tags"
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
        AchievementDef(
            id = "crk_super_striker",
            title = "SUPER STRIKER",
            category = AchievementCategory.CRICKET,
            type = AchievementType.MANUAL,
            description = "Smashed a blazing break and relentless run"
        ),
        AchievementDef(
            id = "crk_gully_legend",
            title = "GULLY LEGEND",
            category = AchievementCategory.CRICKET,
            type = AchievementType.MANUAL,
            description = "Unstoppable backyard pool-hall aura all night"
        ),

        // ---- F1 (16: 10 AUTO + 6 MANUAL) ----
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
            id = "f1_podium_streak",
            title = "PODIUM COLLECTOR",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "Earned 3+ Bronze or better trophies"
        ),
        AchievementDef(
            id = "f1_pit_crew",
            title = "PIT CREW",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "Won 5+ career frames as the BREAK player"
        ),
        AchievementDef(
            id = "f1_sprint_king",
            title = "SPRINT KING",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "Won the opening round (RD 01) in 3+ nights"
        ),
        AchievementDef(
            id = "f1_drs_overtake",
            title = "DRS OVERTAKE",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "Beat the #1 league seed in playoffs 2+ times"
        ),
        AchievementDef(
            id = "f1_world_champ",
            title = "WORLD CHAMPION",
            category = AchievementCategory.F1,
            type = AchievementType.AUTO,
            description = "Earned 5+ career Gold trophies"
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
        AchievementDef(
            id = "f1_team_orders",
            title = "TEAM ORDERS",
            category = AchievementCategory.F1,
            type = AchievementType.MANUAL,
            description = "Passed the decisive hero shot to your teammate"
        ),
        AchievementDef(
            id = "f1_porpoising",
            title = "PORPOISING",
            category = AchievementCategory.F1,
            type = AchievementType.MANUAL,
            description = "Bounced between pure genius and wild blunders"
        ),

        // ---- FOOTBALL (16: 10 AUTO + 6 MANUAL) ----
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
            id = "fb_treble",
            title = "TREBLE",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Won 3+ Grand Final trophies"
        ),
        AchievementDef(
            id = "fb_wooden_spoon",
            title = "WOODEN SPOON",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Finished dead last in 2+ completed nights"
        ),
        AchievementDef(
            id = "fb_clean_sheet_king",
            title = "CLEAN SHEET KING",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Attributed 3+ career CLEAN SHEET tags"
        ),
        AchievementDef(
            id = "fb_super_sub",
            title = "SUPER SUB",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Won 5+ career frames right after sitting IDLE"
        ),
        AchievementDef(
            id = "fb_century_caps",
            title = "CENTURY CAPS",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.AUTO,
            description = "Played 50+ total league rounds"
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
        AchievementDef(
            id = "fb_rabona",
            title = "RABONA",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.MANUAL,
            description = "Showboated a behind-the-back or rest trick shot"
        ),
        AchievementDef(
            id = "fb_panenka",
            title = "PANENKA",
            category = AchievementCategory.FOOTBALL,
            type = AchievementType.MANUAL,
            description = "Ice-cold soft tap straight into the corner pocket"
        ),

        // ---- CLASH ROYALE (14: 10 AUTO + 4 MANUAL) ----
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
            id = "cr_royal_champion",
            title = "ROYAL CHAMPION",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "4+ Gold trophies or 75+ career wins"
        ),
        AchievementDef(
            id = "cr_mega_streak",
            title = "MEGA STREAK",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "6+ consecutive wins in a night"
        ),
        AchievementDef(
            id = "cr_log_bait",
            title = "LOG BAIT",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "Attributed 3+ career CLUTCH tags"
        ),
        AchievementDef(
            id = "cr_tower_trade",
            title = "TOWER TRADE",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "Finished a night at exactly 50% win rate (4+ rounds)"
        ),
        AchievementDef(
            id = "cr_clan_war",
            title = "CLAN WAR",
            category = AchievementCategory.CLASH,
            type = AchievementType.AUTO,
            description = "Played 15+ total league rounds"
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
        AchievementDef(
            id = "cr_goblin_barrel",
            title = "GOBLIN BARREL",
            category = AchievementCategory.CLASH,
            type = AchievementType.MANUAL,
            description = "Sneaky rail-hugger that caught everyone sleeping"
        ),

        // ---- MLBB (13: 10 AUTO + 3 MANUAL) ----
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
            id = "mlbb_mythic",
            title = "MYTHIC",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "Played 30+ total league rounds"
        ),
        AchievementDef(
            id = "mlbb_legend",
            title = "LEGEND",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "2+ Gold trophies or 30+ career wins"
        ),
        AchievementDef(
            id = "mlbb_godlike",
            title = "GODLIKE",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "7+ consecutive wins in a night"
        ),
        AchievementDef(
            id = "mlbb_wicked_sick",
            title = "WICKED SICK",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "60%+ win rate in 3+ completed nights (4+ games each)"
        ),
        AchievementDef(
            id = "mlbb_assist_king",
            title = "ASSIST KING",
            category = AchievementCategory.MLBB,
            type = AchievementType.AUTO,
            description = "Won with 4+ different 2v2 partners"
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
        AchievementDef(
            id = "mlbb_split_push",
            title = "SPLIT PUSH",
            category = AchievementCategory.MLBB,
            type = AchievementType.MANUAL,
            description = "Quietly cleared your balls while everyone watched drama"
        ),

        // ---- MINECRAFT (13: 9 AUTO + 4 MANUAL) ----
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
            id = "mc_obsidian",
            title = "OBSIDIAN",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "Played 75+ total league rounds"
        ),
        AchievementDef(
            id = "mc_emerald",
            title = "EMERALD TRADER",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "Won with 5+ different 2v2 partners"
        ),
        AchievementDef(
            id = "mc_enchanted_cue",
            title = "ENCHANTED CUE",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "Attributed 3+ career BANK SHOT tags"
        ),
        AchievementDef(
            id = "mc_redstone_master",
            title = "REDSTONE MASTER",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "Attributed 3+ career COMBO tags"
        ),
        AchievementDef(
            id = "mc_ender_dragon",
            title = "ENDER DRAGON",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.AUTO,
            description = "Won 4+ Grand Final trophies"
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
        ),
        AchievementDef(
            id = "mc_golden_apple",
            title = "GOLDEN APPLE",
            category = AchievementCategory.MINECRAFT,
            type = AchievementType.MANUAL,
            description = "Clutch save right when defeat looked guaranteed"
        ),

        // ---- MINI MILITIA (16: 12 AUTO + 4 MANUAL) ----
        AchievementDef(
            id = "mm_dual_wield",
            title = "DUAL WIELD",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "Won with 2+ different partners in one night"
        ),
        AchievementDef(
            id = "mm_airstrike",
            title = "AIRSTRIKE",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "BREAK & RUN tag or won RD 01 and RD 02"
        ),
        AchievementDef(
            id = "mm_solo_survivor",
            title = "SOLO SURVIVOR",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "Won a tiebreaker or reached Final from #4 seed"
        ),
        AchievementDef(
            id = "mm_rambo",
            title = "RAMBO",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "4+ total wins in a single night"
        ),
        AchievementDef(
            id = "mm_sniper",
            title = "SNIPER",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "Attributed a BANK SHOT or COMBO tag"
        ),
        AchievementDef(
            id = "mm_kill_streak",
            title = "KILL STREAK",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "3+ consecutive wins in a night"
        ),
        AchievementDef(
            id = "mm_deathmatch_pro",
            title = "DEATHMATCH PRO",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "Played 2+ nights with 50%+ career win rate"
        ),
        AchievementDef(
            id = "mm_headhunter",
            title = "HEADHUNTER",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "Won 5+ career playoff matches"
        ),
        AchievementDef(
            id = "mm_god_tier",
            title = "GOD TIER",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "8+ consecutive wins in a night"
        ),
        AchievementDef(
            id = "mm_lone_wolf",
            title = "LONE WOLF",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "Finished Top 2 in league stage (5+ rounds)"
        ),
        AchievementDef(
            id = "mm_veteran_pilot",
            title = "VETERAN PILOT",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "Played in 12+ completed nights"
        ),
        AchievementDef(
            id = "mm_nuke",
            title = "NUKE",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.AUTO,
            description = "5+ total wins in a single night"
        ),
        AchievementDef(
            id = "mm_out_of_ammo",
            title = "OUT OF AMMO",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.MANUAL,
            description = "Missed an easy 8-ball with the table wide open"
        ),
        AchievementDef(
            id = "mm_camper",
            title = "CAMPER",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.MANUAL,
            description = "Safety-locked every opponent until they cracked"
        ),
        AchievementDef(
            id = "mm_suicide_bomb",
            title = "SUICIDE BOMB",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.MANUAL,
            description = "Scratched on the 8-ball and lost on the spot"
        ),
        AchievementDef(
            id = "mm_friendly_fire",
            title = "FRIENDLY FIRE",
            category = AchievementCategory.MINI_MILITIA,
            type = AchievementType.MANUAL,
            description = "Accidental kiss that blocked or potted your partner"
        ),

        // ---- AMONG US (15: 12 AUTO + 3 MANUAL) ----
        AchievementDef(
            id = "sus_impostor",
            title = "IMPOSTOR",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Beat the #1 seed or defending champ in playoffs"
        ),
        AchievementDef(
            id = "sus_crewmate",
            title = "CREWMATE",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Attributed a CLUTCH or CLEAN SHEET tag"
        ),
        AchievementDef(
            id = "sus_task_master",
            title = "TASK MASTER",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Won 8+ total league frames across History"
        ),
        AchievementDef(
            id = "sus_hard_carry",
            title = "HARD CARRY",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Won 3+ frames as the BREAK player in one night"
        ),
        AchievementDef(
            id = "sus_emergency_meeting",
            title = "EMERGENCY MEETING",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Played in a Tiebreaker frame"
        ),
        AchievementDef(
            id = "sus_ejected",
            title = "EJECTED",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Finished in the prank-badge zone (4th–6th)"
        ),
        AchievementDef(
            id = "sus_clear",
            title = "CLEAR",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Completed a night (3+ games) with zero foul tags"
        ),
        AchievementDef(
            id = "sus_sabotage",
            title = "SABOTAGE",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Finished bottom 2 in 2+ completed nights"
        ),
        AchievementDef(
            id = "sus_medbay_scan",
            title = "MEDBAY SCAN",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Completed 3+ nights with zero foul tags (3+ games)"
        ),
        AchievementDef(
            id = "sus_shapeshifter",
            title = "SHAPESHIFTER",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Won 2+ career Tiebreaker frames"
        ),
        AchievementDef(
            id = "sus_engineer",
            title = "ENGINEER",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Earned 2+ career Silver trophies"
        ),
        AchievementDef(
            id = "sus_eject_vote",
            title = "EJECT VOTE",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.AUTO,
            description = "Played in 2+ career Tiebreaker frames"
        ),
        AchievementDef(
            id = "sus_self_report",
            title = "SELF REPORT",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.MANUAL,
            description = "Called your own foul before anyone even noticed"
        ),
        AchievementDef(
            id = "sus_vented",
            title = "VENTED",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.MANUAL,
            description = "Pulled off a sneaky fluke shot nobody saw coming"
        ),
        AchievementDef(
            id = "sus_sus",
            title = "SUS",
            category = AchievementCategory.AMONG_US,
            type = AchievementType.MANUAL,
            description = "Questionable pocket call or suspiciously lucky kiss"
        ),

        // ---- TEMPLE RUN (10: 8 AUTO + 2 MANUAL) ----
        AchievementDef(
            id = "tr_demon_monkey",
            title = "DEMON MONKEY",
            category = AchievementCategory.TEMPLE_RUN,
            type = AchievementType.AUTO,
            description = "Took 3+ losses in a single night"
        ),
        AchievementDef(
            id = "tr_idol_thief",
            title = "IDOL THIEF",
            category = AchievementCategory.TEMPLE_RUN,
            type = AchievementType.AUTO,
            description = "Won the championship on your debut night"
        ),
        AchievementDef(
            id = "tr_mega_coin",
            title = "MEGA COIN",
            category = AchievementCategory.TEMPLE_RUN,
            type = AchievementType.AUTO,
            description = "50+ all-time career wins"
        ),
        AchievementDef(
            id = "tr_shield_run",
            title = "SHIELD RUN",
            category = AchievementCategory.TEMPLE_RUN,
            type = AchievementType.AUTO,
            description = "Finished a night with ≤1 loss (min. 4 rounds)"
        ),
        AchievementDef(
            id = "tr_zip_line",
            title = "ZIP LINE",
            category = AchievementCategory.TEMPLE_RUN,
            type = AchievementType.AUTO,
            description = "Won 3 consecutive playoff/final matches"
        ),
        AchievementDef(
            id = "tr_resurrect",
            title = "RESURRECT",
            category = AchievementCategory.TEMPLE_RUN,
            type = AchievementType.AUTO,
            description = "Won a match immediately after a loss"
        ),
        AchievementDef(
            id = "tr_speed_boost",
            title = "SPEED BOOST",
            category = AchievementCategory.TEMPLE_RUN,
            type = AchievementType.AUTO,
            description = "Won both RD 01 and RD 02 of a night"
        ),
        AchievementDef(
            id = "tr_ancient_relic",
            title = "ANCIENT RELIC",
            category = AchievementCategory.TEMPLE_RUN,
            type = AchievementType.AUTO,
            description = "Played 10+ total completed nights"
        ),
        AchievementDef(
            id = "tr_stumbled",
            title = "STUMBLED",
            category = AchievementCategory.TEMPLE_RUN,
            type = AchievementType.MANUAL,
            description = "Tripped or fouled right before the final 8-ball"
        ),
        AchievementDef(
            id = "tr_cliff_drop",
            title = "CLIFF DROP",
            category = AchievementCategory.TEMPLE_RUN,
            type = AchievementType.MANUAL,
            description = "Blew a massive lead right off the edge"
        ),

        // ---- SUBWAY SURFERS (10: 8 AUTO + 2 MANUAL) ----
        AchievementDef(
            id = "ss_hoverboard",
            title = "HOVERBOARD",
            category = AchievementCategory.SUBWAY_SURFERS,
            type = AchievementType.AUTO,
            description = "Won a Tiebreaker to survive elimination"
        ),
        AchievementDef(
            id = "ss_jetpack",
            title = "JETPACK",
            category = AchievementCategory.SUBWAY_SURFERS,
            type = AchievementType.AUTO,
            description = "Won 4 rounds in a row in a night"
        ),
        AchievementDef(
            id = "ss_coin_magnet",
            title = "COIN MAGNET",
            category = AchievementCategory.SUBWAY_SURFERS,
            type = AchievementType.AUTO,
            description = "Won 10+ rounds with the same partner across nights"
        ),
        AchievementDef(
            id = "ss_super_sneakers",
            title = "SUPER SNEAKERS",
            category = AchievementCategory.SUBWAY_SURFERS,
            type = AchievementType.AUTO,
            description = "Beat the #1 league seed in playoffs"
        ),
        AchievementDef(
            id = "ss_mystery_box",
            title = "MYSTERY BOX",
            category = AchievementCategory.SUBWAY_SURFERS,
            type = AchievementType.AUTO,
            description = "Won with 5+ different 2v2 partners"
        ),
        AchievementDef(
            id = "ss_score_multiplier",
            title = "SCORE MULTIPLIER",
            category = AchievementCategory.SUBWAY_SURFERS,
            type = AchievementType.AUTO,
            description = "70%+ career win rate (min. 15 rounds)"
        ),
        AchievementDef(
            id = "ss_high_score",
            title = "HIGH SCORE",
            category = AchievementCategory.SUBWAY_SURFERS,
            type = AchievementType.AUTO,
            description = "Single-night best of 5+ wins"
        ),
        AchievementDef(
            id = "ss_world_tour",
            title = "WORLD TOUR",
            category = AchievementCategory.SUBWAY_SURFERS,
            type = AchievementType.AUTO,
            description = "Played 20+ total rounds across nights"
        ),
        AchievementDef(
            id = "ss_train_crash",
            title = "TRAIN CRASH",
            category = AchievementCategory.SUBWAY_SURFERS,
            type = AchievementType.MANUAL,
            description = "Scratched head-on into the final black ball"
        ),
        AchievementDef(
            id = "ss_inspector_caught",
            title = "INSPECTOR CAUGHT",
            category = AchievementCategory.SUBWAY_SURFERS,
            type = AchievementType.MANUAL,
            description = "Got busted on a foul or sneaky safety call"
        ),

        // ---- LUDO KING (10: 8 AUTO + 2 MANUAL) ----
        AchievementDef(
            id = "ludo_six_on_six",
            title = "SIX ON SIX",
            category = AchievementCategory.LUDO_KING,
            type = AchievementType.AUTO,
            description = "Won 6+ rounds in a single night"
        ),
        AchievementDef(
            id = "ludo_triple_six",
            title = "TRIPLE SIX",
            category = AchievementCategory.LUDO_KING,
            type = AchievementType.AUTO,
            description = "Won 3 consecutive rounds in a night"
        ),
        AchievementDef(
            id = "ludo_safe_zone",
            title = "SAFE ZONE",
            category = AchievementCategory.LUDO_KING,
            type = AchievementType.AUTO,
            description = "Finished a night without hitting bottom 2"
        ),
        AchievementDef(
            id = "ludo_capture",
            title = "CAPTURE",
            category = AchievementCategory.LUDO_KING,
            type = AchievementType.AUTO,
            description = "Defeated the defending champion in a match"
        ),
        AchievementDef(
            id = "ludo_home_run",
            title = "HOME RUN",
            category = AchievementCategory.LUDO_KING,
            type = AchievementType.AUTO,
            description = "Won the Grand Final"
        ),
        AchievementDef(
            id = "ludo_double_trouble",
            title = "DOUBLE TROUBLE",
            category = AchievementCategory.LUDO_KING,
            type = AchievementType.AUTO,
            description = "Won 2+ nights' best-duo crowns with the same partner"
        ),
        AchievementDef(
            id = "ludo_snake_eyes",
            title = "SNAKE EYES",
            category = AchievementCategory.LUDO_KING,
            type = AchievementType.AUTO,
            description = "2+ consecutive losses in a night"
        ),
        AchievementDef(
            id = "ludo_king",
            title = "LUDO KING",
            category = AchievementCategory.LUDO_KING,
            type = AchievementType.AUTO,
            description = "Earned 3+ career Gold trophies"
        ),
        AchievementDef(
            id = "ludo_cut_at_home",
            title = "CUT AT HOME",
            category = AchievementCategory.LUDO_KING,
            type = AchievementType.MANUAL,
            description = "Sniped someone's win right at the finish line"
        ),
        AchievementDef(
            id = "ludo_blockade",
            title = "BLOCKADE",
            category = AchievementCategory.LUDO_KING,
            type = AchievementType.MANUAL,
            description = "Stalled and locked the table with brutal safety play"
        ),

        // ---- MARVEL (10: 8 AUTO + 2 MANUAL) ----
        AchievementDef(
            id = "mvl_endgame",
            title = "ENDGAME",
            category = AchievementCategory.MARVEL,
            type = AchievementType.AUTO,
            description = "Won Grand Final after coming through Eliminator/Q2"
        ),
        AchievementDef(
            id = "mvl_infinity_snap",
            title = "INFINITY SNAP",
            category = AchievementCategory.MARVEL,
            type = AchievementType.AUTO,
            description = "Attributed 5+ career BREAK & RUN tags"
        ),
        AchievementDef(
            id = "mvl_avengers",
            title = "AVENGERS",
            category = AchievementCategory.MARVEL,
            type = AchievementType.AUTO,
            description = "Won 10+ total 2v2 league matches"
        ),
        AchievementDef(
            id = "mvl_vibranium",
            title = "VIBRANIUM",
            category = AchievementCategory.MARVEL,
            type = AchievementType.AUTO,
            description = "Attributed 2+ career CLEAN SHEET tags"
        ),
        AchievementDef(
            id = "mvl_web_slinger",
            title = "WEB-SLINGER",
            category = AchievementCategory.MARVEL,
            type = AchievementType.AUTO,
            description = "Attributed 3+ career COMBO tags"
        ),
        AchievementDef(
            id = "mvl_thunder_god",
            title = "THUNDER GOD",
            category = AchievementCategory.MARVEL,
            type = AchievementType.AUTO,
            description = "Won 2+ completed nights back-to-back"
        ),
        AchievementDef(
            id = "mvl_multiverse",
            title = "MULTIVERSE",
            category = AchievementCategory.MARVEL,
            type = AchievementType.AUTO,
            description = "Played 15+ total completed nights"
        ),
        AchievementDef(
            id = "mvl_iron_will",
            title = "IRON WILL",
            category = AchievementCategory.MARVEL,
            type = AchievementType.AUTO,
            description = "Played 100+ total league rounds"
        ),
        AchievementDef(
            id = "mvl_i_love_you_3000",
            title = "I LOVE YOU 3000",
            category = AchievementCategory.MARVEL,
            type = AchievementType.MANUAL,
            description = "All-time legendary clutch or wholesome night win"
        ),
        AchievementDef(
            id = "mvl_time_heist",
            title = "TIME HEIST",
            category = AchievementCategory.MARVEL,
            type = AchievementType.MANUAL,
            description = "Stole a game you had zero business winning"
        ),

        // ---- DC (10: 8 AUTO + 2 MANUAL) ----
        AchievementDef(
            id = "dc_dark_knight",
            title = "DARK KNIGHT",
            category = AchievementCategory.DC,
            type = AchievementType.AUTO,
            description = "Won a night without finishing #1 in league standings"
        ),
        AchievementDef(
            id = "dc_man_of_steel",
            title = "MAN OF STEEL",
            category = AchievementCategory.DC,
            type = AchievementType.AUTO,
            description = "Undefeated in league stage (min. 4 rounds)"
        ),
        AchievementDef(
            id = "dc_speed_force",
            title = "SPEED FORCE",
            category = AchievementCategory.DC,
            type = AchievementType.AUTO,
            description = "Won opening round (RD 01) in 3+ different nights"
        ),
        AchievementDef(
            id = "dc_justice_league",
            title = "JUSTICE LEAGUE",
            category = AchievementCategory.DC,
            type = AchievementType.AUTO,
            description = "Won with 6+ different 2v2 partners"
        ),
        AchievementDef(
            id = "dc_kryptonite",
            title = "KRYPTONITE",
            category = AchievementCategory.DC,
            type = AchievementType.AUTO,
            description = "Beat your career Nemesis in a match"
        ),
        AchievementDef(
            id = "dc_batgadget",
            title = "BATGADGET",
            category = AchievementCategory.DC,
            type = AchievementType.AUTO,
            description = "Attributed 3+ distinct quick tag types in career"
        ),
        AchievementDef(
            id = "dc_trinity",
            title = "TRINITY",
            category = AchievementCategory.DC,
            type = AchievementType.AUTO,
            description = "Earned Gold, Silver, AND Bronze at least once"
        ),
        AchievementDef(
            id = "dc_gotham_king",
            title = "GOTHAM KING",
            category = AchievementCategory.DC,
            type = AchievementType.AUTO,
            description = "Hold #1 on All-Time Leaderboard with 3+ trophies"
        ),
        AchievementDef(
            id = "dc_martha_moment",
            title = "MARTHA MOMENT",
            category = AchievementCategory.DC,
            type = AchievementType.MANUAL,
            description = "Weird truce or double-foul moment that saved the rack"
        ),
        AchievementDef(
            id = "dc_joker_chaos",
            title = "JOKER CHAOS",
            category = AchievementCategory.DC,
            type = AchievementType.MANUAL,
            description = "Total table chaos where a wild fluke pot won it"
        )
    )

    val DEF_BY_ID: Map<String, AchievementDef> = ALL_ACHIEVEMENTS.associateBy { it.id }

    /**
     * Deterministically computes all 124 AUTO + 46 MANUAL unlocks from History, Active Tournament,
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
        val totalLeagueWins = mutableMapOf<String, Int>()
        val totalLeaguePlayed = mutableMapOf<String, Int>()
        val rd1Wins = mutableMapOf<String, Int>()
        val breakWinsTotal = mutableMapOf<String, Int>()
        val tagCounts = mutableMapOf<String, MutableMap<String, Int>>()
        val bestWinStreak = mutableMapOf<String, Int>()
        val partnerWinsMap = mutableMapOf<String, MutableMap<String, Int>>() // player -> (partner -> wins)
        val oppRecordMap = mutableMapOf<String, MutableMap<String, Pair<Int, Int>>>() // player -> (opp -> W,L)
        val playoffWinsTotal = mutableMapOf<String, Int>()
        val playoffTopSeedBeats = mutableMapOf<String, Int>()
        val tiebreakerPlays = mutableMapOf<String, Int>()
        val tiebreakerWins = mutableMapOf<String, Int>()
        val playoffConsecWins = mutableMapOf<String, Int>()
        val afterIdleWins = mutableMapOf<String, Int>()
        val lastPlaceCount = mutableMapOf<String, Int>()
        val bottomTwoCount = mutableMapOf<String, Int>()
        val cleanNights = mutableMapOf<String, Int>()
        val hotNights60 = mutableMapOf<String, Int>()
        val bestDuoWinsByPartner = mutableMapOf<String, MutableMap<String, Int>>()
        val bestNightWins = mutableMapOf<String, Int>()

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
            val breakWinsTonight = mutableMapOf<String, Int>()
            val rd1WinKeys = mutableSetOf<String>()
            val rd2WinKeys = mutableSetOf<String>()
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
                        if (wasIdleLast[k] == true) {
                            afterIdleWins[k] = (afterIdleWins[k] ?: 0) + 1
                        }
                        if (r.roundNumber == 1) {
                            rd1Wins[k] = (rd1Wins[k] ?: 0) + 1
                            rd1WinKeys += k
                            unlock("mlbb_first_blood", k)
                        }
                        if (r.roundNumber == 2) rd2WinKeys += k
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
                        if (ws > (bestWinStreak[k] ?: 0)) bestWinStreak[k] = ws
                    } else {
                        hadLossPreviously[k] = true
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
                    unlock("f1_pole_position", registerName(nm))
                }
            }

            val nightWins = mutableMapOf<String, Int>()
            leagueOnly.forEach { row ->
                val k = registerName(row.playerName)
                totalWins[k] = (totalWins[k] ?: 0) + row.wins
                totalLeagueWins[k] = (totalLeagueWins[k] ?: 0) + row.wins
                nightWins[k] = (nightWins[k] ?: 0) + row.wins
                if (row.losses >= 3) unlock("tr_demon_monkey", k)
                if (row.played >= 3 && row.losses == 0) unlock("fb_invincible", k)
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
                        if (ck in debutKeys) unlock("tr_idol_thief", ck)
                        if (prevNightWinnerKey != null && prevNightWinnerKey == ck) unlock("mvl_thunder_god", ck)
                        if (id != topSeedId) unlock("dc_dark_knight", ck)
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
                    prevChampKey = nightChampKey
                    prevNightWinnerKey = nightChampKey
                }
            }

            nightWins.forEach { (k, nw) ->
                if (nw > (bestNightWins[k] ?: 0)) bestNightWins[k] = nw
                if (nw >= 4) unlock("mm_rambo", k)
                if (nw >= 5) {
                    unlock("mm_nuke", k)
                    unlock("ss_high_score", k)
                }
                if (nw >= 6) unlock("ludo_six_on_six", k)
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

        // Determine #1 All-Time Leaderboard leader for GOTHAM KING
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
            val nemesisKey = oppRecordMap[key]
                ?.filter { (_, wl) -> wl.second > 0 && wl.first < wl.second }
                ?.minByOrNull { (_, wl) -> wl.first.toDouble() / (wl.first + wl.second) }
                ?.key
            val beatNemesis = nemesisKey != null && (oppRecordMap[key]?.get(nemesisKey)?.first ?: 0) >= 1

            // Cricket
            if (wins >= 10) unlock("crk_centurion", key)
            if (wins >= 25) unlock("crk_half_century", key)
            if (wins >= 75) unlock("crk_double_century", key)
            if (shotVariety >= 2) unlock("crk_mr_360", key)
            if ((rd1Wins[key] ?: 0) >= 2) unlock("crk_powerplay", key)
            if (awards.silverCount >= 2) unlock("crk_purple_cap", key)
            if (nights >= 5) unlock("crk_series_mvp", key)
            if (breakRuns >= 3) unlock("crk_hat_trick_ball", key)

            // F1
            if (breakRuns >= 1) unlock("f1_fastest_lap", key, breakRuns)
            if (podiumTotal >= 2) unlock("f1_consistency", key)
            if (podiumTotal >= 3) unlock("f1_podium_streak", key)
            if ((breakWinsTotal[key] ?: 0) >= 5) unlock("f1_pit_crew", key)
            if ((rd1Wins[key] ?: 0) >= 3) unlock("f1_sprint_king", key)
            if ((playoffTopSeedBeats[key] ?: 0) >= 2) unlock("f1_drs_overtake", key)
            if (awards.goldCount >= 5) unlock("f1_world_champ", key)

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

            // Clash Royale
            if (podiumTotal >= 3 || cleanSheets >= 3) unlock("cr_three_crown", key)
            if (clutches >= 1) unlock("cr_clutch_log", key, clutches)
            if (clutches >= 3) unlock("cr_log_bait", key)
            if (reverseSweeps >= 1) unlock("cr_reverse_sweep", key, reverseSweeps)
            if (nights >= 3) unlock("cr_arena_vet", key)
            if (streak >= 2) unlock("cr_win_streak", key)
            if (streak >= 6) unlock("cr_mega_streak", key)
            if (awards.goldCount >= 4 || wins >= 75) unlock("cr_royal_champion", key)
            if (played >= 15) unlock("cr_clan_war", key)

            // MLBB
            if (streak >= 4) unlock("mlbb_maniac", key)
            if (streak >= 5) unlock("mlbb_savage", key)
            if (streak >= 7) unlock("mlbb_godlike", key)
            if (played >= 10) unlock("mlbb_team_player", key)
            if (played >= 30) unlock("mlbb_mythic", key)
            if (awards.goldCount >= 2 || wins >= 30) unlock("mlbb_legend", key)
            if ((hotNights60[key] ?: 0) >= 3) unlock("mlbb_wicked_sick", key)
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

            // Mini Militia
            if (breakRuns >= 1) unlock("mm_airstrike", key)
            if (bankShots >= 1 || combos >= 1) unlock("mm_sniper", key)
            if (streak >= 3) unlock("mm_kill_streak", key)
            if (streak >= 8) unlock("mm_god_tier", key)
            if (nights >= 2 && played > 0 && leagueWins * 2 >= played) unlock("mm_deathmatch_pro", key)
            if ((playoffWinsTotal[key] ?: 0) >= 5) unlock("mm_headhunter", key)
            if (nights >= 12) unlock("mm_veteran_pilot", key)

            // Among Us
            if (clutches >= 1 || cleanSheets >= 1) unlock("sus_crewmate", key)
            if (leagueWins >= 8) unlock("sus_task_master", key)
            if ((bottomTwoCount[key] ?: 0) >= 2) unlock("sus_sabotage", key)
            if ((cleanNights[key] ?: 0) >= 3) unlock("sus_medbay_scan", key)
            if ((tiebreakerWins[key] ?: 0) >= 2) unlock("sus_shapeshifter", key)
            if (awards.silverCount >= 2) unlock("sus_engineer", key)
            if ((tiebreakerPlays[key] ?: 0) >= 2) unlock("sus_eject_vote", key)

            // Temple Run
            if (wins >= 50) unlock("tr_mega_coin", key)
            if (nights >= 10) unlock("tr_ancient_relic", key)

            // Subway Surfers
            if (streak >= 4) unlock("ss_jetpack", key)
            if (maxPartnerWins >= 10) unlock("ss_coin_magnet", key)
            if (distinctPartnersWon >= 5) unlock("ss_mystery_box", key)
            if (played >= 15 && leagueWins * 10 >= played * 7) unlock("ss_score_multiplier", key)
            if (played >= 20) unlock("ss_world_tour", key)

            // Ludo King
            if (streak >= 3) unlock("ludo_triple_six", key)
            if (maxBestDuoCrowns >= 2) unlock("ludo_double_trouble", key)
            if (awards.goldCount >= 3) unlock("ludo_king", key)

            // Marvel
            if (breakRuns >= 5) unlock("mvl_infinity_snap", key)
            if (leagueWins >= 10) unlock("mvl_avengers", key)
            if (cleanSheets >= 2) unlock("mvl_vibranium", key)
            if (combos >= 3) unlock("mvl_web_slinger", key)
            if (nights >= 15) unlock("mvl_multiverse", key)
            if (played >= 100) unlock("mvl_iron_will", key)

            // DC
            if ((rd1Wins[key] ?: 0) >= 3) unlock("dc_speed_force", key)
            if (distinctPartnersWon >= 6) unlock("dc_justice_league", key)
            if (beatNemesis) unlock("dc_kryptonite", key)
            if (distinctTagTypes >= 3) unlock("dc_batgadget", key)
            if (key == allTimeLeaderKey && awards.goldCount >= 3) unlock("dc_gotham_king", key)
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
