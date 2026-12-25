package com.passforge.game

import com.passforge.game.engine.PasswordRules
import com.passforge.game.engine.RuleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordRulesTest {

    @Test
    fun digitSum_calculatesCorrectly() {
        assertEquals(0, PasswordRules.digitSum("abcdef!"))
        assertEquals(15, PasswordRules.digitSum("a1b2c3d4e5"))
        assertEquals(30, PasswordRules.digitSum("2000-998-2"))
    }

    @Test
    fun romanNumerals_extractAndMultiply() {
        assertEquals(listOf("V", "VII"), PasswordRules.extractRomanTokens("june-V-VII-paris"))
        assertEquals(5, PasswordRules.romanToInt("V"))
        assertEquals(7, PasswordRules.romanToInt("VII"))
        assertNull(PasswordRules.romanToInt("IIII"))
        assertNull(PasswordRules.romanToInt("VV"))
    }

    @Test
    fun leapYear_validationWorks() {
        assertTrue(PasswordRules.isLeapYear(2000))
        assertTrue(PasswordRules.isLeapYear(2024))
        assertFalse(PasswordRules.isLeapYear(1900))
        assertFalse(PasswordRules.isLeapYear(2023))
    }

    @Test
    fun palindrome_detectsThreePlusLetterWords() {
        assertEquals("level", PasswordRules.findPalindrome("june-level-2000"))
        assertEquals("radar", PasswordRules.findPalindrome("radar!"))
        assertNull(PasswordRules.findPalindrome("ab-cc-hello"))
    }

    @Test
    fun balancedBrackets_requiresNonEmptyMatchedPair() {
        assertTrue(PasswordRules.hasBalancedNonEmptyBrackets("hello(ok)"))
        assertTrue(PasswordRules.hasBalancedNonEmptyBrackets("[a]{b}"))
        assertFalse(PasswordRules.hasBalancedNonEmptyBrackets("hello()"))
        assertFalse(PasswordRules.hasBalancedNonEmptyBrackets("hello([)]"))
        assertFalse(PasswordRules.hasBalancedNonEmptyBrackets("hello(open"))
    }

    @Test
    fun safeElements_prefersTwoLetterSymbols() {
        val elems = PasswordRules.extractSafeElements("HeNeO")
        assertEquals(listOf("He", "Ne", "O"), elems.map { it.symbol })
        assertEquals(20, elems.sumOf { it.atomicNumber })
    }

    @Test
    fun caesarShift_roundTrips() {
        assertEquals("frgh", RuleData.caesarShift("code", 3))
        assertEquals("code", RuleData.caesarShift("frgh", 23))
    }

    @Test
    fun allThirtyTwoRules_canBeSatisfiedSimultaneously() {
        val challenge = RuleData.generateChallenge(seed = 123456L)
        val rules = PasswordRules.buildRules(challenge)
        assertEquals(32, rules.size)

        val safeMonth = if (challenge.forbiddenLetter == 'j') "may" else "june"
        // Assemble a valid base containing every required component except exact digit sum & length.
        val baseCore = buildString {
            append("$safeMonth-")
            append("V-VII-")
            append(challenge.sponsorOptions.first()).append("-")
            append(challenge.dayOfWeek.lowercase()).append("-")
            append("level-")
            append("2000-")
            append(challenge.chessPuzzle.answerMove).append("-")
            append(challenge.captchaCode).append("-")
            append(challenge.wordlePuzzle.answer).append("-")
            append(challenge.moonChallenge.emoji).append("-")
            append("🐣-")
            append("paris-")
            append("🧯-")
            append(challenge.colorChallenge.hex).append("-")
            append("NeNeNe-") // 10 + 10 + 10 = 30
            append("oo-")
            append("🐛🍓🍎-")
            append(challenge.cipherPuzzle.plaintext).append("-")
            append("♪-")
            append("(aeiou)-")
            append("★")
        }

        // Solve exact length + digit sum = 30 iteratively by appending length and padding digits.
        var winningPassword: String? = null
        var lastFailures = ""
        for (extraZeros in 0..3) {
            for (padLen in 1..6) {
                for (lenDigits in 2..3) {
                    val zeros = "0".repeat(extraZeros)
                    val guessedLen = baseCore.length + 1 + lenDigits + zeros.length + padLen + 1 // '-' + len + zeros + pad + '!'
                    if (guessedLen.toString().length != lenDigits) continue
                    val trialPrefix = "$baseCore-$guessedLen$zeros"
                    val remainingSum = PasswordRules.TARGET_DIGIT_SUM - PasswordRules.digitSum(trialPrefix)
                    if (remainingSum < 0) continue

                    val padDigits = buildDigitsSummingTo(remainingSum, padLen) ?: continue
                    val candidate = "$trialPrefix$padDigits!"
                    if (candidate.length == guessedLen) {
                        val failed = rules.filter { !it.evaluate(candidate).passed }
                        if (failed.isEmpty()) {
                            winningPassword = candidate
                            break
                        } else {
                            lastFailures = failed.joinToString("; ") { "R${it.number}:${it.evaluate(candidate).detail}" }
                        }
                    }
                }
                if (winningPassword != null) break
            }
            if (winningPassword != null) break
        }

        assertTrue(
            "Expected a valid password that passes all 32 rules for seed=${challenge.seed}. Last failures: $lastFailures",
            winningPassword != null
        )
    }

    private fun buildDigitsSummingTo(target: Int, count: Int): String? {
        if (target < 0 || target > count * 9) return null
        val digits = IntArray(count)
        var left = target
        for (i in 0 until count) {
            val d = minOf(9, left)
            digits[i] = d
            left -= d
        }
        return digits.joinToString("")
    }
}
