# 8BPL — 8-Ball Pool League

Offline-first, 100% native Android app built with **Kotlin**, **Jetpack Compose**, and **Material 3** for running IPL-style 8-ball pool leagues with friends—zero accounts, zero cloud servers, and zero trackers.

## Screenshots

<table align="center">
  <tr>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.jpg" alt="Setup / New Tournament" width="200" /></td>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.jpg" alt="Play / Shuffled Pairs" width="200" /></td>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.jpg" alt="IPL Playoff Bracket" width="200" /></td>
    <td align="center"><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.jpg" alt="Leaderboard / Standings" width="200" /></td>
  </tr>
  <tr>
    <td align="center"><sub>Setup / New Tournament</sub></td>
    <td align="center"><sub>Play / Shuffled Pairs</sub></td>
    <td align="center"><sub>IPL Playoff Bracket</sub></td>
    <td align="center"><sub>Leaderboard / Standings</sub></td>
  </tr>
</table>

## Features

- **Swiss-Brutalist Monochrome + Matte Gold UI:** Stark Dark (`#0A0A0A` / `#141414` / `#E5B94C`) and print-style Light (`#F4F4F2` / `#FFFFFF` / `#0D0D0D` + `#B8860B`) themes with tabular numerals (`tnum`), flat `1dp` hairlines, persistent Sun/Moon toggle, and a snappy animated fiery launch intro.
- **Flexible 4 / 5 / 6-Player League Formats:**
  - **4 Players:** Shuffled 2v2 pairings minimizing repeats.
  - **5 Players:** Shuffled 2v2 pairings with balanced idle rotation for equal playtime.
  - **6 Players:** 3 shuffled pairs per round.
  - Editable rounds anytime (swap players or idle slot, flip winners, add/delete rounds, reshuffle unplayed rounds).
- **Real Playable Tiebreaker Match Flow:** Automatically surfaces tied cutoff / Top-4 seeding matchups before playoffs. Recording a tiebreaker adds **+1 W / +1 L** toward tournament stats and the All-Time Leaderboard, locks the winner strictly above the loser, supports one-tap swap/undo, or optional skip to manual seeding.
- **IPL-Style Top 4 Playoffs:** `Qualifier 1` (`#1 vs #2`), `Eliminator` (`#3 vs #4`), `Qualifier 2`, and `Grand Final` with auto-advance, editable winners, prize pool tracking (₹), and one-click trophy award & archive.
- **3D Metallic Canvas Trophies & Playful Placement Badges:**
  - Custom `Canvas`-drawn metallic Gold (**1st**), Silver (**2nd**), and Bronze (**3rd**) trophy icons with multi-stop gradients, specular highlights, and centered rank numerals.
  - Icon-only prank badges for **4th (`🪣`)**, **5th (`🍆`)**, and **6th / last (`🖕`)**.
  - Cumulative earned awards computed directly from completed tournaments in History (never drifted from row index).
- **All-Time Leaderboard & Tournament History:** Ranked strictly by Gold → Silver → Bronze → Points → Win %, inline stat editing, expandable tournament archives with post-playoff standings, manual `FIX ORDER` override, tiebreaker logs, and `UNDO` on delete.
- **Offline Local LAN P2P Sync (`Sync Session`):** Host a session with a 4-digit Join PIN over the same Wi-Fi network or mobile hotspot and reconcile History, Active Tournament, Tiebreakers, and Leaderboard with one tap (`SYNC ALL DATA`).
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
- Cleartext traffic restricted via `network_security_config.xml` (only permitted for local loopback and common offline hotspot/LAN gateways; public internet cleartext denied).

## License

Licensed under the [Apache License 2.0](LICENSE).
