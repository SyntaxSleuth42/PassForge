# TryAgain 🔐

A minimalist, retro-modern **Password Game** puzzle app built natively for Android using **Kotlin + Jetpack Compose + Material 3**.

Craft a password that survives **32 escalating, interlocking rules** — including Roman numeral math, a custom Canvas CAPTCHA, a mate-in-1 chess board, a Mini-Wordle clue grid, a hex color swatch, a Caesar cipher, periodic table atomic sums, and raising Paul the hatchling (`🥚` → `🐣`).

---

## Features

- **32 carefully balanced, non-contradictory rules** (verified by an automated end-to-end solvability test)
- **Interactive mini-puzzles built right into rule cards:**
  - Distorted retro **CAPTCHA** rendered on Compose `Canvas` (with refresh button)
  - 8×8 **Chess** mate-in-1 board with Unicode pieces
  - Color-coded **Mini-Wordle** clue grid
  - **Moon phase** emoji selector
  - **Hex color swatch** challenge (with tap-to-insert)
  - **Caesar cipher** decoder card
  - Quick-insert emoji chips for Paul (`🥚`, `🐣`), fire safety (`🧯`, `💧`), snacks, music notes, and seals
- **Smart failing-first layout:** Broken rules rise to the top while passing rules collapse cleanly below
- **Live diagnostics:** Real-time badges for length, digit sum, Roman numeral product, and element atomic number sum
- **Toggleable hints** on every rule
- **Synthesized retro sound effects & haptics** (zero external audio assets required)
- **Light / Dark / System themes** with warm cream paper & crisp charcoal palettes
- **Auto-saved session & lifetime stats** via `SharedPreferences`
- **Shareable victory dialog** with animated confetti and Android share sheet

---

## Cloud Build & Play in Browser (No Local Install!)

You can build the real Android APK on GitHub Actions and play it right in your browser on **Appetize.io** — without installing Android Studio or the Android SDK.

1. **Create a GitHub repo** (e.g., `PassForge`) and push this folder to `main` (or upload the files via GitHub's web UI).
2. Open the **Actions** tab in your repo — the included workflow (`.github/workflows/android-build.yml`) runs automatically on push (or click **Run workflow**).
3. Wait ~2–3 minutes for **Test & Build Debug APK** to finish. It runs `PasswordRulesTest.kt` and builds `app-debug.apk`.
4. Download the **`PassForge-debug-apk`** artifact zip and unzip it to get `app-debug.apk`.
5. Go to [Appetize.io](https://appetize.io/upload) (free tier), upload `app-debug.apk`, and click **Launch** to play **PassForge** live in an Android emulator in your browser!
   - *(Optional)* You can also install `app-debug.apk` directly on any Android phone.

---

## How to Open & Run Locally (Optional)

1. Open **Android Studio** (Ladybug or newer recommended).
2. Click **Open** and select this folder:
   `C:\Users\sachi\.gemini\antigravity\scratch\PassForge`
3. Wait for Gradle Sync to finish (it will automatically download dependencies and configure Android SDK 35).
4. Press **Run ▶** on an Android emulator or physical device (Android 7.0 / API 24+).

### Run Unit Tests
From Android Studio, right-click `PasswordRulesTest.kt` → **Run**, or run `./gradlew test` once Gradle is installed.

---

## Project Structure

```
PassForge/
├── app/src/main/java/com/passforge/game/
│   ├── MainActivity.kt
│   ├── audio/SoundManager.kt         # Synthesized retro SFX + haptics
│   ├── data/GamePreferences.kt       # SharedPreferences persistence
│   ├── engine/
│   │   ├── GameModels.kt             # Data classes & UI state
│   │   ├── RuleData.kt               # Wordle, chess, cipher, colors, sponsors
│   │   └── PasswordRules.kt          # All 32 rules & live evaluators
│   └── ui/
│       ├── GameViewModel.kt          # Game loop, timer, progression, stats
│       ├── MainScreen.kt             # Main layout, HUD, failing-first feed
│       ├── components/
│       │   ├── MiniPuzzles.kt        # CAPTCHA, Chess, Wordle, Cipher, Swatch
│       │   ├── RuleCard.kt           # Neo-brutalist rule cards + hints
│       │   ├── WinDialog.kt          # Confetti victory & share card
│       │   └── StatsSheet.kt         # Stats, theme & audio settings
│       └── theme/                    # Color, Type, Theme
└── app/src/test/java/com/passforge/game/
    └── PasswordRulesTest.kt          # Unit & 32-rule solvability tests
```

---

## Adding Your Own Rules

Open [PasswordRules.kt](app/src/main/java/com/passforge/game/engine/PasswordRules.kt) and append a new `PasswordRule(...)` inside `buildRules(challenge)`. The UI, progress bar, persistence, and rule unlocking automatically adapt to the new count!
