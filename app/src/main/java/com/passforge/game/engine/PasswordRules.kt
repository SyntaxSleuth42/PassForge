package com.passforge.game.engine

import java.util.Locale

object PasswordRules {

    const val TARGET_DIGIT_SUM = 30
    const val TARGET_ROMAN_PRODUCT = 35
    const val TARGET_ELEMENT_SUM = 30
    const val MIN_LENGTH = 6
    const val REQUIRED_FOOD_COUNT = 3

    private val ROMAN_CHARS = setOf('I', 'V', 'X', 'L', 'C', 'D', 'M')
    private val ROMAN_VALUES = mapOf(
        'I' to 1, 'V' to 5, 'X' to 10, 'L' to 50,
        'C' to 100, 'D' to 500, 'M' to 1000
    )

    private val SPECIAL_REGEX = Regex("""[^A-Za-z0-9\s]""")
    private val LEAP_YEAR_REGEX = Regex("""\d{4}""")
    private val WORD_REGEX = Regex("""[A-Za-z]+""")
    private val VOWELS = setOf('a', 'e', 'i', 'o', 'u')

    fun buildRules(challenge: ChallengeData): List<PasswordRule> = listOf(
        PasswordRule(
            number = 1,
            title = "At least $MIN_LENGTH characters",
            description = "Your password must be at least $MIN_LENGTH characters long.",
            hint = "Just keep typing — it gets much longer soon!",
            category = RuleCategory.BASICS,
            evaluate = { pw ->
                RuleEvaluation(pw.length >= MIN_LENGTH, "Length: ${pw.length} / $MIN_LENGTH")
            }
        ),
        PasswordRule(
            number = 2,
            title = "Include a digit",
            description = "Your password must include at least one number (0–9).",
            hint = "Try adding a digit like 5 or 7.",
            category = RuleCategory.BASICS,
            evaluate = { pw ->
                val count = pw.count { it.isDigit() }
                RuleEvaluation(count > 0, if (count > 0) "Digits: $count" else "No digits yet")
            }
        ),
        PasswordRule(
            number = 3,
            title = "Include an uppercase letter",
            description = "Your password must include an uppercase letter (A–Z).",
            hint = "Capitalize any letter like A or R.",
            category = RuleCategory.BASICS,
            evaluate = { pw ->
                val count = pw.count { it.isUpperCase() }
                RuleEvaluation(count > 0, if (count > 0) "Uppercase: $count" else "Need A–Z")
            }
        ),
        PasswordRule(
            number = 4,
            title = "Include a special character",
            description = "Your password must include a special character (e.g. ! @ # \$ %).",
            hint = "Tap ! or @ or _ anywhere in your password.",
            category = RuleCategory.BASICS,
            evaluate = { pw ->
                val has = SPECIAL_REGEX.containsMatchIn(pw)
                RuleEvaluation(has, if (has) "Symbol found" else "Try ! @ # \$")
            }
        ),
        PasswordRule(
            number = 5,
            title = "Digits add up to $TARGET_DIGIT_SUM",
            description = "Every digit in your password must add up to exactly $TARGET_DIGIT_SUM.",
            hint = "Watch the live sum badge as you type. Remember: leap years, CAPTCHAs, and length digits count too!",
            category = RuleCategory.MATH,
            evaluate = { pw ->
                val sum = digitSum(pw)
                val diff = TARGET_DIGIT_SUM - sum
                val detail = when {
                    diff == 0 -> "Sum: $sum / $TARGET_DIGIT_SUM ✓"
                    diff > 0 -> "Sum: $sum / $TARGET_DIGIT_SUM (add $diff)"
                    else -> "Sum: $sum / $TARGET_DIGIT_SUM (drop ${-diff})"
                }
                RuleEvaluation(sum == TARGET_DIGIT_SUM, detail)
            }
        ),
        PasswordRule(
            number = 6,
            title = "Include a month",
            description = "Your password must include a month of the year.",
            hint = "Write it in lowercase (like \"june\" or \"may\") so it won't mess with Roman numerals later.",
            category = RuleCategory.WORDS,
            evaluate = { pw ->
                val lower = pw.lowercase(Locale.ENGLISH)
                val found = RuleData.MONTHS.firstOrNull { it in lower }
                RuleEvaluation(found != null, found?.let { "Found: $it" } ?: "Try june, april, may...")
            }
        ),
        PasswordRule(
            number = 7,
            title = "Include a Roman numeral",
            description = "Your password must include an uppercase Roman numeral (I, V, X, L, C, D, or M).",
            hint = "Use uppercase V (5) and VII (7) — you'll thank yourself at Rule 13!",
            category = RuleCategory.MATH,
            evaluate = { pw ->
                val tokens = extractRomanTokens(pw)
                RuleEvaluation(
                    tokens.isNotEmpty(),
                    if (tokens.isNotEmpty()) "Found: ${tokens.joinToString(", ")}" else "Use uppercase I, V, X..."
                )
            }
        ),
        PasswordRule(
            number = 8,
            title = "Include a sponsor",
            description = "Your password must include one of our playful sponsors (lowercase is best!).",
            hint = "Pick one of the three chips shown in this card: ${challenge.sponsorOptions.joinToString(", ")}.",
            category = RuleCategory.FUN,
            widget = RuleWidget.SponsorChips(challenge.sponsorOptions),
            evaluate = { pw ->
                val lower = pw.lowercase(Locale.ENGLISH)
                val found = challenge.sponsorOptions.firstOrNull { it in lower }
                RuleEvaluation(found != null, found?.let { "Sponsor: $it" } ?: "Pick a sponsor above")
            }
        ),
        PasswordRule(
            number = 9,
            title = "Two-letter element symbol",
            description = "Include a two-letter periodic table symbol (exact case, e.g. He, Ne, Fe).",
            hint = "Try He (2), Ne (10), or Na (11) — they also help with Rule 22!",
            category = RuleCategory.WORDS,
            evaluate = { pw ->
                val found = RuleData.TWO_LETTER_ELEMENTS.firstOrNull { pw.contains(it.symbol) }
                RuleEvaluation(
                    found != null,
                    found?.let { "Found: ${it.symbol} (${it.name})" } ?: "Try He, Ne, Na, Mg"
                )
            }
        ),
        PasswordRule(
            number = 10,
            title = "Today's day of the week",
            description = "Include today's day of the week (${challenge.dayOfWeek}).",
            hint = "Type \"${challenge.dayOfWeek.lowercase(Locale.ENGLISH)}\" in lowercase to avoid extra Roman numerals.",
            category = RuleCategory.WORDS,
            evaluate = { pw ->
                val has = pw.contains(challenge.dayOfWeek, ignoreCase = true)
                RuleEvaluation(has, if (has) "Includes ${challenge.dayOfWeek}" else "Add ${challenge.dayOfWeek.lowercase(Locale.ENGLISH)}")
            }
        ),
        PasswordRule(
            number = 11,
            title = "Include a palindrome word",
            description = "Include a word of 3+ letters that reads the same forwards and backwards.",
            hint = "Easy examples: level, radar, mom, wow, pop, noon.",
            category = RuleCategory.WORDS,
            evaluate = { pw ->
                val found = findPalindrome(pw)
                RuleEvaluation(found != null, found?.let { "Palindrome: $it" } ?: "Try level, mom, or radar")
            }
        ),
        PasswordRule(
            number = 12,
            title = "Include a leap year",
            description = "Your password must include a valid 4-digit leap year.",
            hint = "2000 is the sneakiest choice — its digits only add up to 2!",
            category = RuleCategory.MATH,
            evaluate = { pw ->
                val leap = LEAP_YEAR_REGEX.findAll(pw)
                    .mapNotNull { it.value.toIntOrNull() }
                    .firstOrNull { isLeapYear(it) }
                RuleEvaluation(leap != null, leap?.let { "Leap year: $it" } ?: "Try 2000 or 2024")
            }
        ),
        PasswordRule(
            number = 13,
            title = "Roman numerals multiply to $TARGET_ROMAN_PRODUCT",
            description = "All uppercase Roman numerals in your password must multiply to exactly $TARGET_ROMAN_PRODUCT.",
            hint = "Separate them with a non-Roman character, e.g. V-VII (5 × 7 = 35). Keep words lowercase!",
            category = RuleCategory.MATH,
            evaluate = { pw ->
                val tokens = extractRomanTokens(pw)
                if (tokens.isEmpty()) {
                    RuleEvaluation(false, "No uppercase Roman numerals found")
                } else {
                    val values = tokens.map { romanToInt(it) }
                    if (values.any { it == null }) {
                        RuleEvaluation(false, "Invalid Roman numeral: ${tokens.joinToString(", ")}")
                    } else {
                        val product = values.filterNotNull().fold(1L) { acc, v -> acc * v }
                        val expr = tokens.zip(values).joinToString(" × ") { (t, v) -> "$t($v)" }
                        RuleEvaluation(product == TARGET_ROMAN_PRODUCT.toLong(), "$expr = $product / $TARGET_ROMAN_PRODUCT")
                    }
                }
            }
        ),
        PasswordRule(
            number = 14,
            title = "Best move in Chess",
            description = "Include the winning chess move in standard algebraic notation.",
            hint = challenge.chessPuzzle.hint,
            category = RuleCategory.PUZZLE,
            widget = RuleWidget.Chess(challenge.chessPuzzle),
            evaluate = { pw ->
                val has = pw.contains(challenge.chessPuzzle.answerMove, ignoreCase = false)
                RuleEvaluation(
                    has,
                    if (has) "Checkmate found: ${challenge.chessPuzzle.answerMove}" else "Look for mate in 1 (include #)"
                )
            }
        ),
        PasswordRule(
            number = 15,
            title = "Solve the CAPTCHA",
            description = "Include the distorted CAPTCHA code shown below (exact match).",
            hint = "Read each tilted character left-to-right: ${challenge.captchaCode}",
            category = RuleCategory.PUZZLE,
            widget = RuleWidget.Captcha(challenge.captchaCode),
            evaluate = { pw ->
                val has = pw.contains(challenge.captchaCode)
                RuleEvaluation(has, if (has) "CAPTCHA verified" else "Type the 5 characters shown")
            }
        ),
        PasswordRule(
            number = 16,
            title = "Mini-Wordle answer",
            description = "Deduce the 5-letter Wordle word from the clue grid and include it.",
            hint = "Green = right spot, yellow = wrong spot. Answer: ${challenge.wordlePuzzle.answer}",
            category = RuleCategory.PUZZLE,
            widget = RuleWidget.Wordle(challenge.wordlePuzzle),
            evaluate = { pw ->
                val has = pw.contains(challenge.wordlePuzzle.answer, ignoreCase = true)
                RuleEvaluation(has, if (has) "Wordle solved!" else "5-letter word (lowercase)")
            }
        ),
        PasswordRule(
            number = 17,
            title = "Moon phase emoji",
            description = "Include the emoji for: ${challenge.moonChallenge.name}.",
            hint = "Tap the ${challenge.moonChallenge.emoji} chip in the quick bar or card.",
            category = RuleCategory.PUZZLE,
            widget = RuleWidget.Moon(challenge.moonChallenge),
            evaluate = { pw ->
                val has = pw.contains(challenge.moonChallenge.emoji)
                RuleEvaluation(
                    has,
                    if (has) "${challenge.moonChallenge.emoji} matched" else "Need ${challenge.moonChallenge.name}"
                )
            }
        ),
        PasswordRule(
            number = 18,
            title = "Meet Paul the egg",
            description = "This is my egg Paul 🥚. Please include him and keep him safe!",
            hint = "Tap 🥚 in this card (once Paul hatches at Rule 24, 🐣 also counts!).",
            category = RuleCategory.FUN,
            widget = RuleWidget.QuickTokens(listOf("🥚")),
            evaluate = { pw ->
                val has = pw.contains("🥚") || pw.contains("🐣")
                RuleEvaluation(has, if (has) "Paul is safe!" else "Add 🥚")
            }
        ),
        PasswordRule(
            number = 19,
            title = "Include a country capital",
            description = "Your password must include the capital city of any country.",
            hint = "Try a short lowercase one like tokyo, paris, rome, oslo, or lima.",
            category = RuleCategory.WORDS,
            evaluate = { pw ->
                val lower = pw.lowercase(Locale.ENGLISH)
                val found = RuleData.CAPITALS.firstOrNull { it in lower }
                RuleEvaluation(found != null, found?.let { "Capital: $it" } ?: "Try tokyo, paris, oslo...")
            }
        ),
        PasswordRule(
            number = 20,
            title = "Fire safety!",
            description = "Uh oh, sparks are flying! Include 🧯 or 💧 and keep 🔥 out of your password.",
            hint = "Tap 🧯 or 💧 to add protection and remove any 🔥 emoji.",
            category = RuleCategory.FUN,
            widget = RuleWidget.QuickTokens(listOf("🧯", "💧")),
            evaluate = { pw ->
                val safe = (pw.contains("🧯") || pw.contains("💧")) && !pw.contains("🔥")
                val detail = when {
                    pw.contains("🔥") -> "Remove 🔥!"
                    safe -> "Protected from fire"
                    else -> "Add 🧯 or 💧"
                }
                RuleEvaluation(safe, detail)
            }
        ),
        PasswordRule(
            number = 21,
            title = "Match the color hex",
            description = "Include this color's hex code (${challenge.colorChallenge.name}).",
            hint = "Use lowercase ${challenge.colorChallenge.hex} — its digits only add a tiny amount!",
            category = RuleCategory.PUZZLE,
            widget = RuleWidget.ColorSwatch(challenge.colorChallenge),
            evaluate = { pw ->
                val has = pw.contains(challenge.colorChallenge.hex, ignoreCase = true)
                RuleEvaluation(has, if (has) "Hex matched!" else "Include ${challenge.colorChallenge.hex}")
            }
        ),
        PasswordRule(
            number = 22,
            title = "Element atomic numbers = $TARGET_ELEMENT_SUM",
            description = "Exact-case element symbols (like He, Ne, O, N) in your password must sum to $TARGET_ELEMENT_SUM.",
            hint = "Current symbols count once each occurrence. Tip: add Ne (10), O (8), or H (1) to dial in exactly 30!",
            category = RuleCategory.MATH,
            evaluate = { pw ->
                val matches = extractSafeElements(pw)
                val sum = matches.sumOf { it.atomicNumber }
                val summary = if (matches.isEmpty()) {
                    "Sum: 0 / $TARGET_ELEMENT_SUM"
                } else {
                    val breakdown = matches.joinToString("+") { "${it.symbol}(${it.atomicNumber})" }
                    "$breakdown = $sum / $TARGET_ELEMENT_SUM"
                }
                RuleEvaluation(sum == TARGET_ELEMENT_SUM, summary)
            }
        ),
        PasswordRule(
            number = 23,
            title = "Twin letters",
            description = "Include two consecutive identical letters (like \"oo\", \"ee\", or \"ll\").",
            hint = "Words like \"cool\", \"level\"? No — \"beep\", \"tree\", or \"oo\" work great.",
            category = RuleCategory.WORDS,
            evaluate = { pw ->
                val pair = Regex("([a-zA-Z])\\1").find(pw)?.value
                RuleEvaluation(pair != null, pair?.let { "Found: $it" } ?: "Try ee, oo, ll, ss")
            }
        ),
        PasswordRule(
            number = 24,
            title = "Paul has hatched!",
            description = "Paul cracked out of his shell! Replace 🥚 with 🐣.",
            hint = "Remove 🥚 and add 🐣 (Rule 18 accepts 🐣 too!).",
            category = RuleCategory.FUN,
            widget = RuleWidget.QuickTokens(listOf("🐣")),
            evaluate = { pw ->
                val hatched = pw.contains("🐣") && !pw.contains("🥚")
                val detail = when {
                    pw.contains("🥚") -> "Remove 🥚 after hatching"
                    hatched -> "Paul is thriving!"
                    else -> "Add 🐣"
                }
                RuleEvaluation(hatched, detail)
            }
        ),
        PasswordRule(
            number = 25,
            title = "Feed Paul!",
            description = "Paul is hungry! Include at least $REQUIRED_FOOD_COUNT food emojis.",
            hint = "Tap any 3 tasty chips below (repeats count too!).",
            category = RuleCategory.FUN,
            widget = RuleWidget.QuickTokens(RuleData.FOOD_EMOJIS.take(6)),
            evaluate = { pw ->
                val count = RuleData.FOOD_EMOJIS.sumOf { countOccurrences(pw, it) }
                RuleEvaluation(count >= REQUIRED_FOOD_COUNT, "Snacks: $count / $REQUIRED_FOOD_COUNT")
            }
        ),
        PasswordRule(
            number = 26,
            title = "Decode the cipher",
            description = "Each letter below was shifted forward by +${challenge.cipherPuzzle.shift}. Include the decoded word.",
            hint = "Shift each letter back by ${challenge.cipherPuzzle.shift}: \"${challenge.cipherPuzzle.plaintext}\".",
            category = RuleCategory.PUZZLE,
            widget = RuleWidget.Cipher(challenge.cipherPuzzle),
            evaluate = { pw ->
                val has = pw.contains(challenge.cipherPuzzle.plaintext, ignoreCase = true)
                RuleEvaluation(has, if (has) "Cipher cracked!" else "Decode ${challenge.cipherPuzzle.encoded}")
            }
        ),
        PasswordRule(
            number = 27,
            title = "Add a musical note",
            description = "Paul likes tunes! Include at least one music symbol (♪ ♫ 🎵 🎶).",
            hint = "Tap one of the music chips below.",
            category = RuleCategory.FUN,
            widget = RuleWidget.QuickTokens(RuleData.MUSIC_SYMBOLS.take(5)),
            evaluate = { pw ->
                val has = RuleData.MUSIC_SYMBOLS.any { pw.contains(it) }
                RuleEvaluation(has, if (has) "Music playing!" else "Pick a music symbol")
            }
        ),
        PasswordRule(
            number = 28,
            title = "Forbidden letter: '${challenge.forbiddenLetter}'",
            description = "Your password must NOT contain the letter '${challenge.forbiddenLetter}' (upper or lower case).",
            hint = "Search your password for '${challenge.forbiddenLetter}' and swap that word or letter out.",
            category = RuleCategory.WORDS,
            evaluate = { pw ->
                val count = pw.count { it.equals(challenge.forbiddenLetter, ignoreCase = true) }
                RuleEvaluation(count == 0, if (count == 0) "Clean — 0 found" else "Remove $count '${challenge.forbiddenLetter}'")
            }
        ),
        PasswordRule(
            number = 29,
            title = "Balanced brackets",
            description = "Include a non-empty pair of (), [], or {} and keep all brackets balanced.",
            hint = "Wrapping something short like [ok] or (hi) satisfies this cleanly.",
            category = RuleCategory.BASICS,
            evaluate = { pw ->
                val ok = hasBalancedNonEmptyBrackets(pw)
                RuleEvaluation(ok, if (ok) "Brackets balanced" else "Try wrapping text in () or []")
            }
        ),
        PasswordRule(
            number = 30,
            title = "Vowel harmony",
            description = "Your password must contain all 5 English vowels: a, e, i, o, and u.",
            hint = "Missing any? Just add it inside your brackets!",
            category = RuleCategory.WORDS,
            evaluate = { pw ->
                val lower = pw.lowercase(Locale.ENGLISH)
                val missing = VOWELS.filter { it !in lower }
                val detail = if (missing.isEmpty()) "All 5 vowels!" else "Missing: ${missing.joinToString(", ")}"
                RuleEvaluation(missing.isEmpty(), detail)
            }
        ),
        PasswordRule(
            number = 31,
            title = "Include password length",
            description = "Your password must contain its own exact character length as a number.",
            hint = "Keep an eye on the live length counter — adding digits shifts length by 1, and affects Rule 5's sum!",
            category = RuleCategory.META,
            evaluate = { pw ->
                val lenStr = pw.length.toString()
                val has = pw.contains(lenStr)
                RuleEvaluation(has, if (has) "Length $lenStr found!" else "Current length: ${pw.length}")
            }
        ),
        PasswordRule(
            number = 32,
            title = "Final Seal",
            description = "Include a seal symbol (✓, ★, ⭐, ✨) and end your password with !, ?, or .",
            hint = "Almost there! Tap ★ below and put a ! at the very end.",
            category = RuleCategory.META,
            widget = RuleWidget.QuickTokens(RuleData.SEAL_SYMBOLS),
            evaluate = { pw ->
                val hasSeal = RuleData.SEAL_SYMBOLS.any { pw.contains(it) }
                val endsPunct = pw.endsWith("!") || pw.endsWith("?") || pw.endsWith(".")
                val ok = hasSeal && endsPunct
                val detail = when {
                    ok -> "Ready to lock in!"
                    !hasSeal && !endsPunct -> "Add seal & end with ! ? ."
                    !hasSeal -> "Add ✓ ★ ⭐ or ✨"
                    else -> "End with ! ? or ."
                }
                RuleEvaluation(ok, detail)
            }
        )
    )

    fun digitSum(password: String): Int {
        return password.sumOf { if (it.isDigit()) it.digitToInt() else 0 }
    }

    fun isLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }

    fun extractRomanTokens(password: String): List<String> {
        val tokens = mutableListOf<String>()
        val current = StringBuilder()
        for (ch in password) {
            if (ch in ROMAN_CHARS) {
                current.append(ch)
            } else if (current.isNotEmpty()) {
                tokens.add(current.toString())
                current.clear()
            }
        }
        if (current.isNotEmpty()) tokens.add(current.toString())
        return tokens
    }

    fun romanToInt(roman: String): Int? {
        if (roman.isEmpty()) return null
        var total = 0
        var prev = 0
        for (i in roman.length - 1 downTo 0) {
            val value = ROMAN_VALUES[roman[i]] ?: return null
            if (value < prev) {
                total -= value
            } else {
                total += value
            }
            prev = value
        }
        // Reject malformed repeats like "IIII" or "VV" by round-trip checking up to 3999.
        if (total <= 0 || total > 3999) return null
        return if (intToRoman(total) == roman) total else null
    }

    private fun intToRoman(num: Int): String {
        val pairs = listOf(
            1000 to "M", 900 to "CM", 500 to "D", 400 to "CD",
            100 to "C", 90 to "XC", 50 to "L", 40 to "XL",
            10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I"
        )
        var n = num
        val sb = StringBuilder()
        for ((v, s) in pairs) {
            while (n >= v) {
                sb.append(s)
                n -= v
            }
        }
        return sb.toString()
    }

    fun extractSafeElements(password: String): List<ElementInfo> {
        val result = mutableListOf<ElementInfo>()
        var i = 0
        while (i < password.length) {
            var matched = false
            if (i + 1 < password.length) {
                val two = password.substring(i, i + 2)
                val elem = RuleData.TWO_LETTER_ELEMENTS.firstOrNull { it.symbol == two }
                if (elem != null) {
                    result.add(elem)
                    i += 2
                    matched = true
                }
            }
            if (!matched) {
                val one = password[i].toString()
                val elem = RuleData.ONE_LETTER_ELEMENTS.firstOrNull { it.symbol == one }
                if (elem != null) {
                    result.add(elem)
                }
                i += 1
            }
        }
        return result
    }

    fun findPalindrome(password: String): String? {
        return WORD_REGEX.findAll(password)
            .map { it.value.lowercase(Locale.ENGLISH) }
            .firstOrNull { word -> word.length >= 3 && word == word.reversed() }
    }

    fun hasBalancedNonEmptyBrackets(password: String): Boolean {
        val stack = ArrayDeque<Pair<Char, Boolean>>() // (openChar, sawContent)
        val pairs = mapOf(')' to '(', ']' to '[', '}' to '{')
        var foundNonEmptyPair = false

        for (ch in password) {
            when (ch) {
                '(', '[', '{' -> stack.addLast(ch to false)
                ')', ']', '}' -> {
                    val expected = pairs[ch] ?: return false
                    if (stack.isEmpty()) return false
                    val (open, hasContent) = stack.removeLast()
                    if (open != expected) return false
                    if (hasContent) foundNonEmptyPair = true
                    if (stack.isNotEmpty()) {
                        val parent = stack.removeLast()
                        stack.addLast(parent.first to true)
                    }
                }
                else -> {
                    if (stack.isNotEmpty()) {
                        val top = stack.removeLast()
                        stack.addLast(top.first to true)
                    }
                }
            }
        }
        return stack.isEmpty() && foundNonEmptyPair
    }

    private fun countOccurrences(text: String, sub: String): Int {
        if (sub.isEmpty()) return 0
        var count = 0
        var index = 0
        while (true) {
            val found = text.indexOf(sub, index)
            if (found == -1) break
            count++
            index = found + sub.length
        }
        return count
    }
}
