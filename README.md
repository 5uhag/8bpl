# 8BPL — 8-Ball Pool League

Offline-first, 100% native Android app built with **Kotlin**, **Jetpack Compose**, and **Material 3** for running IPL-style 8-ball pool leagues with friends—zero accounts, zero cloud servers, and zero trackers.

## Screenshots

<table align="center">
  <tr>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" alt="Setup / Tap-to-Select Roster" width="175" /></td>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" alt="Active Play & 2v2 Quick Tags" width="175" /></td>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" alt="IPL Playoff Bracket" width="175" /></td>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" alt="Leaderboard & History" width="175" /></td>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/5.png" alt="Achievements Vault" width="175" /></td>
  </tr>
  <tr>
    <td align="center"><sub>Setup / Roster Slots</sub></td>
    <td align="center"><sub>Active Play / Rounds</sub></td>
    <td align="center"><sub>IPL Playoff Bracket</sub></td>
    <td align="center"><sub>Ranks & History</sub></td>
    <td align="center"><sub>Achievements</sub></td>
  </tr>
</table>

## Features

- **Swiss-Brutalist Monochrome + Matte Gold UI:** High-contrast Dark (`#0A0A0A` / `#141414` / `#E5B94C`) and print-style Light (`#F4F4F2` / `#FFFFFF` / `#0D0D0D` + `#B8860B`) themes with tabular numerals (`tnum`), flat `1dp` hairlines, `40dp` touch targets, persistent Sun/Moon toggle, and a snappy fiery launch intro.
- **Hidden Master Roster & Tap-to-Select Setup:** Long-press the top `PLAY` header to manage saved players (`Name` + `NATIVE` / `OVERSEAS` only — zero permanent ball numbers). Setup slots use read-only tap-to-select cards from your saved roster (marking already-picked players `IN GAME`) while keeping ball numbers (`#1–#15`) strictly per-session with `#8` locked to the defending champion.
- **Overseas (`✈️`) vs. Native Transfers:** Track overseas players across active rounds, standings, playoffs, history, leaderboard, career cards, and shareable PNGs. Transfer players between `NATIVE` and `OVERSEAS` with confirmation dialogs inside `Players` or the Player Career card.
- **Flexible 4 / 5 / 6-Player Single-Table Formats:**
  - **4 Players:** Shuffled 2v2 pairings minimizing repeats.
  - **5 Players:** Shuffled 2v2 pairings with balanced idle rotation (`1 IDLE`).
  - **6 Players:** Single-table 2v2 pairings with balanced resting rotation (`2 IDLE`).
  - Fair active-only `BREAK` rotation, editable rounds anytime, and 4-second `UNDO` snackbar on winner taps.
- **2v2 Attributed Quick Tags:** Tag rounds with `BREAK & RUN`, `8-BALL FOUL`, `COMBO`, `BANK SHOT`, `REVERSE SWEEP`, `CLUTCH`, `CLEAN SHEET`, or `SNOOKERED`, attributed to `Player A`, `Player B`, or `BOTH`.
- **Achievements Vault (`AWARDS` tab):** 25 achievements across `F1`, `FOOTBALL`, `CLASH`, `MLBB`, and `MINECRAFT` — 19 `AUTO` computed deterministically from History/streaks/tags and 6 `MANUAL` badges with multi-select awarding.
- **Real Playable Tiebreaker Match Flow:** Surfaces cutoff and Top-4 seeding ties before playoffs (`+1 W / +1 L`, locks winner above loser, swap/undo, or skip to manual seed).
- **IPL-Style Top 4 Playoffs:** `Qualifier 1` (`#1 vs #2`), `Eliminator` (`#3 vs #4`), `Qualifier 2`, and `Grand Final` with auto-advance, editable winners, prize pools (₹), and one-click trophy award & archive.
- **3D Metallic Canvas Trophies & Placement Badges:** Custom `Canvas` Gold (**1st**), Silver (**2nd**), and Bronze (**3rd**) trophies plus icon-only prank badges for **4th (`🪣`)**, **5th (`🍆`)**, and **6th / last (`💩`)**.
- **Unified Leaderboard & History (`RANKS` tab):** `THIS NIGHT | ALL-TIME | HISTORY` segmented toggle with Player Career cards, `H2H` Compare tug-of-war modal, `Undo` delete with All-Time rollback, and a hidden **Tamper Lock** (long-press `LEADERBOARD` header, toggle bar, or bottom-nav `RANKS` tab; optional 4-digit offline PIN).
- **Live Scorecard Share & Host-Only LAN Sync:** Share current standings + upcoming rounds (`BREAK` & `IDLE`) as a PNG. Host a local Wi-Fi / hotspot session with a 4-digit PIN and optional **Host-Only Edit Mode** so friend phones auto-update as `READ-ONLY` viewers.
- **First-Time Onboarding Walkthrough:** One-time 4-slide guide on first launch, replayable anytime via `⋮ → How it works`.
- **JSON Backup:** Export, share, and import full lossless JSON backups via Android's native file picker and Share Sheet.

## Build Instructions

Prerequisites: JDK 17+ (or Android Studio JBR 21) and Android SDK (`compileSdk 35`, `minSdk 26`).

```bash
git clone https://github.com/5uhag/8bpl.git
cd 8bpl
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

Generated APK: `app/build/outputs/apk/debug/app-debug.apk`

## Privacy & F-Droid Compliance

- 100% offline-first; no analytics, ads, crash-reporting SDKs, or proprietary binaries.
- `dependenciesInfo` disabled in APK/bundle metadata for reproducible builds.
- Local cleartext HTTP is used exclusively for offline LAN / mobile hotspot peer-to-peer sync.

## License

Licensed under the [Apache License 2.0](LICENSE).
