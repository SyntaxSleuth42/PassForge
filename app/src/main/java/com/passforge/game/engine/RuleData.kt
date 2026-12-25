package com.passforge.game.engine

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object RuleData {

    val MONTHS = listOf(
        "january", "february", "march", "april", "may", "june",
        "july", "august", "september", "october", "november", "december"
    )

    val SPONSOR_POOL = listOf(
        "byte", "frog", "beep", "kite", "taco", "panda", "zap", "puff", "echo"
    )

    val FOOD_EMOJIS = listOf(
        "🐛", "🍓", "🍎", "🥨", "🍕", "🌮", "🍣", "🍉", "🍪", "🥕", "🍩", "🍇"
    )

    val MUSIC_SYMBOLS = listOf(
        "♪", "♫", "🎵", "🎶", "🎹", "🎸", "🎷", "🥁"
    )

    val SEAL_SYMBOLS = listOf(
        "✓", "✔", "⭐", "★", "✨"
    )

    val SAFE_ELEMENTS = listOf(
        ElementInfo("He", "Helium", 2),
        ElementInfo("Be", "Beryllium", 4),
        ElementInfo("Na", "Sodium", 11),
        ElementInfo("Mg", "Magnesium", 12),
        ElementInfo("Si", "Silicon", 14),
        ElementInfo("Ar", "Argon", 18),
        ElementInfo("Fe", "Iron", 26),
        ElementInfo("Ag", "Silver", 47),
        ElementInfo("Au", "Gold", 79),
        ElementInfo("Ne", "Neon", 10),
        ElementInfo("H", "Hydrogen", 1),
        ElementInfo("B", "Boron", 5),
        ElementInfo("N", "Nitrogen", 7),
        ElementInfo("O", "Oxygen", 8),
        ElementInfo("F", "Fluorine", 9),
        ElementInfo("P", "Phosphorus", 15),
        ElementInfo("S", "Sulfur", 16),
        ElementInfo("K", "Potassium", 19)
    )

    val TWO_LETTER_ELEMENTS = SAFE_ELEMENTS.filter { it.symbol.length == 2 }
    val ONE_LETTER_ELEMENTS = SAFE_ELEMENTS.filter { it.symbol.length == 1 }

    val CAPITALS = listOf(
        "tokyo", "paris", "london", "berlin", "madrid", "rome", "oslo", "bern",
        "vienna", "prague", "warsaw", "athens", "lisbon", "dublin", "cairo",
        "nairobi", "rabat", "accra", "ottawa", "havana", "lima", "quito",
        "bogota", "santiago", "seoul", "beijing", "hanoi", "bangkok", "manila",
        "jakarta", "delhi", "dhaka", "ankara", "doha", "muscat", "amman",
        "canberra", "wellington", "suva", "reykjavik", "helsinki", "stockholm"
    )

    val MOON_PHASES = listOf(
        MoonChallenge("New Moon", "🌑"),
        MoonChallenge("Waxing Crescent", "🌒"),
        MoonChallenge("First Quarter", "🌓"),
        MoonChallenge("Waxing Gibbous", "🌔"),
        MoonChallenge("Full Moon", "🌕"),
        MoonChallenge("Waning Gibbous", "🌖"),
        MoonChallenge("Last Quarter", "🌗"),
        MoonChallenge("Waning Crescent", "🌘")
    )

    // Hex digit sums are all <= 4 so Rule 5 (digit sum = 30) always stays easy!
    val COLOR_CHALLENGES = listOf(
        ColorChallenge("Electric Berry", "#ffaa02", 0xFFFFAA02),
        ColorChallenge("Neon Plum", "#ee01bb", 0xFFEE01BB),
        ColorChallenge("Violet Spark", "#aa11ee", 0xFFAA11EE),
        ColorChallenge("Hot Crimson", "#bb002f", 0xFFBB002F),
        ColorChallenge("Sky Cyan", "#20aaff", 0xFF20AAFF),
        ColorChallenge("Mint Surge", "#01ffaa", 0xFF01FFAA)
    )

    // All answers avoid uppercase Roman letters (I, V, X, L, C, D, M) and element B/K clashes.
    val CHESS_PUZZLES = listOf(
        ChessPuzzle(
            title = "Back-Rank Finish",
            turnPrompt = "White to move · Mate in 1",
            answerMove = "Re8#",
            board = listOf(
                "......k.",
                ".....ppp",
                "........",
                "........",
                "........",
                "........",
                ".....PPP",
                "....R.K."
            ),
            hint = "Slide your rook straight up the e-file for checkmate: Re8#"
        ),
        ChessPuzzle(
            title = "Queen's Final Kiss",
            turnPrompt = "White to move · Mate in 1",
            answerMove = "Qg7#",
            board = listOf(
                "......k.",
                "........",
                ".....Q.K",
                "........",
                "........",
                "........",
                "........",
                "........"
            ),
            hint = "Move the White queen right next to the Black king on g7: Qg7#"
        ),
        ChessPuzzle(
            title = "Corner Trap",
            turnPrompt = "White to move · Mate in 1",
            answerMove = "Qa8#",
            board = listOf(
                "......k.",
                ".....ppp",
                "........",
                "........",
                "........",
                "........",
                "Q....PPP",
                "......K."
            ),
            hint = "Deliver back-rank mate from the a-file corner: Qa8#"
        ),
        ChessPuzzle(
            title = "Rook Ladder",
            turnPrompt = "White to move · Mate in 1",
            answerMove = "Rh8#",
            board = listOf(
                "...k....",
                "R.......",
                "........",
                "........",
                "........",
                "........",
                ".......R",
                "......K."
            ),
            hint = "Lift the h-file rook all the way to the 8th rank: Rh8#"
        )
    )

    private val WORDLE_CANDIDATES = listOf(
        Triple("grape", "crane", "plane"),
        Triple("flame", "glare", "stare"),
        Triple("smile", "crisp", "shine"),
        Triple("peach", "beach", "heart"),
        Triple("frost", "stone", "ghost"),
        Triple("spark", "crisp", "sharp")
    )

    private val CIPHER_WORDS = listOf(
        "code", "luck", "nova", "hero", "mint", "echo", "star", "frog", "gold"
    )

    // Excludes Roman numerals (I,V,X,L,C,D,M), 1-letter safe elements (H,B,N,O,F,P,S,K), and ambiguous O.
    private const val CAPTCHA_LETTERS = "AEGJQRTUWYZ"

    fun currentDayOfWeek(): String {
        val sdf = SimpleDateFormat("EEEE", Locale.ENGLISH)
        return sdf.format(Date())
    }

    fun generateChallenge(seed: Long = System.currentTimeMillis()): ChallengeData {
        val rng = Random(seed)

        val sponsors = SPONSOR_POOL.shuffled(rng).take(3)

        // 4 safe uppercase letters + 1 small digit (2..4) at a random position (digit sum <= 4).
        val letters = (0 until 4).map { CAPTCHA_LETTERS[rng.nextInt(CAPTCHA_LETTERS.length)] }.toMutableList()
        val digitChar = ('2'..'4').toList()[rng.nextInt(3)]
        letters.add(rng.nextInt(letters.size + 1), digitChar)
        val captcha = letters.joinToString("")

        val chess = CHESS_PUZZLES[rng.nextInt(CHESS_PUZZLES.size)]

        val (answer, g1, g2) = WORDLE_CANDIDATES[rng.nextInt(WORDLE_CANDIDATES.size)]
        val wordle = WordlePuzzle(
            answer = answer,
            clueRows = listOf(
                scoreWordleGuess(g1, answer),
                scoreWordleGuess(g2, answer)
            )
        )

        val moon = MOON_PHASES[rng.nextInt(MOON_PHASES.size)]
        val color = COLOR_CHALLENGES[rng.nextInt(COLOR_CHALLENGES.size)]

        val plain = CIPHER_WORDS[rng.nextInt(CIPHER_WORDS.size)]
        val shift = listOf(1, 2, 3)[rng.nextInt(3)]
        val encoded = caesarShift(plain, shift)
        val cipher = CipherPuzzle(plaintext = plain, shift = shift, encoded = encoded)

        val day = currentDayOfWeek()

        // Pick a forbidden letter guaranteed NOT to appear in any mandatory lowercase/uppercase clue.
        val used = buildString {
            append(captcha)
            append(answer)
            append(plain)
            append(day)
            append(chess.answerMove)
            append(color.hex)
            append(sponsors.first())
        }.lowercase(Locale.ENGLISH)

        val candidateForbidden = listOf('z', 'q', 'j', 'x', 'w', 'y')
        val forbidden = candidateForbidden.firstOrNull { it !in used } ?: 'z'

        return ChallengeData(
            seed = seed,
            sponsorOptions = sponsors,
            captchaCode = captcha,
            chessPuzzle = chess,
            wordlePuzzle = wordle,
            moonChallenge = moon,
            colorChallenge = color,
            cipherPuzzle = cipher,
            dayOfWeek = day,
            forbiddenLetter = forbidden
        )
    }

    fun scoreWordleGuess(guess: String, answer: String): List<WordleTile> {
        val g = guess.uppercase(Locale.ENGLISH)
        val a = answer.uppercase(Locale.ENGLISH)
        val result = MutableList(a.length) { LetterTileState.ABSENT }
        val remaining = mutableMapOf<Char, Int>()

        for (i in a.indices) {
            if (g[i] == a[i]) {
                result[i] = LetterTileState.CORRECT
            } else {
                remaining[a[i]] = (remaining[a[i]] ?: 0) + 1
            }
        }
        for (i in a.indices) {
            if (result[i] == LetterTileState.CORRECT) continue
            val count = remaining[g[i]] ?: 0
            if (count > 0) {
                result[i] = LetterTileState.PRESENT
                remaining[g[i]] = count - 1
            }
        }
        return g.mapIndexed { idx, ch -> WordleTile(ch, result[idx]) }
    }

    fun caesarShift(text: String, shift: Int): String {
        return text.map { ch ->
            when {
                ch in 'a'..'z' -> ('a' + ((ch - 'a' + shift) % 26))
                ch in 'A'..'Z' -> ('A' + ((ch - 'A' + shift) % 26))
                else -> ch
            }
        }.joinToString("")
    }
}
