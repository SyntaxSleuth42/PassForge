package com.passforge.game.engine

enum class RuleCategory(val label: String) {
    BASICS("Basics"),
    MATH("Math"),
    WORDS("Words"),
    PUZZLE("Puzzle"),
    FUN("Story"),
    META("Meta")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class LetterTileState {
    CORRECT,
    PRESENT,
    ABSENT
}

data class WordleTile(
    val letter: Char,
    val state: LetterTileState
)

data class WordlePuzzle(
    val answer: String,
    val clueRows: List<List<WordleTile>>
)

data class ChessPuzzle(
    val title: String,
    val turnPrompt: String,
    val answerMove: String,
    /**
     * 8 rows (rank 8 down to rank 1), each 8 chars:
     * Uppercase = White (K Q R B N P), Lowercase = Black (k q r b n p), '.' = empty.
     */
    val board: List<String>,
    val hint: String
)

data class ColorChallenge(
    val name: String,
    val hex: String,
    val argb: Long
)

data class CipherPuzzle(
    val plaintext: String,
    val shift: Int,
    val encoded: String
)

data class MoonChallenge(
    val name: String,
    val emoji: String
)

data class ElementInfo(
    val symbol: String,
    val name: String,
    val atomicNumber: Int
)

data class ChallengeData(
    val seed: Long,
    val sponsorOptions: List<String>,
    val captchaCode: String,
    val chessPuzzle: ChessPuzzle,
    val wordlePuzzle: WordlePuzzle,
    val moonChallenge: MoonChallenge,
    val colorChallenge: ColorChallenge,
    val cipherPuzzle: CipherPuzzle,
    val dayOfWeek: String,
    val forbiddenLetter: Char
)

data class RuleEvaluation(
    val passed: Boolean,
    val detail: String? = null
)

sealed interface RuleWidget {
    data object None : RuleWidget
    data class SponsorChips(val options: List<String>) : RuleWidget
    data class Captcha(val code: String) : RuleWidget
    data class Chess(val puzzle: ChessPuzzle) : RuleWidget
    data class Wordle(val puzzle: WordlePuzzle) : RuleWidget
    data class Moon(val moon: MoonChallenge) : RuleWidget
    data class ColorSwatch(val color: ColorChallenge) : RuleWidget
    data class Cipher(val puzzle: CipherPuzzle) : RuleWidget
    data class QuickTokens(val tokens: List<String>) : RuleWidget
}

data class PasswordRule(
    val number: Int,
    val title: String,
    val description: String,
    val hint: String,
    val category: RuleCategory,
    val widget: RuleWidget = RuleWidget.None,
    val evaluate: (String) -> RuleEvaluation
)

data class EvaluatedRule(
    val rule: PasswordRule,
    val passed: Boolean,
    val detail: String?,
    val isNewlyUnlocked: Boolean = false
)

data class GameStats(
    val gamesWon: Int = 0,
    val bestTimeSeconds: Int? = null,
    val bestRuleReached: Int = 1,
    val fewestHintsOnWin: Int? = null
)

data class GameSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true
)

data class GameUiState(
    val password: String = "",
    val challenge: ChallengeData,
    val unlockedCount: Int = 1,
    val evaluatedRules: List<EvaluatedRule> = emptyList(),
    val passedCount: Int = 0,
    val totalRules: Int = 32,
    val elapsedSeconds: Int = 0,
    val hintsRevealed: Set<Int> = emptySet(),
    val isWon: Boolean = false,
    val showWinDialog: Boolean = false,
    val showCompletedRules: Boolean = false,
    val showStatsSheet: Boolean = false,
    val showMenu: Boolean = true,
    val showHowToPlay: Boolean = false,
    val hasSavedProgress: Boolean = false,
    val newlyUnlockedRule: Int? = null,
    val digitSum: Int = 0,
    val stats: GameStats = GameStats(),
    val settings: GameSettings = GameSettings()
)
