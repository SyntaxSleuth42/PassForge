package com.passforge.game.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.passforge.game.audio.SoundManager
import com.passforge.game.data.GamePreferences
import com.passforge.game.engine.ChallengeData
import com.passforge.game.engine.EvaluatedRule
import com.passforge.game.engine.GameSettings
import com.passforge.game.engine.GameStats
import com.passforge.game.engine.GameUiState
import com.passforge.game.engine.PasswordRule
import com.passforge.game.engine.PasswordRules
import com.passforge.game.engine.RuleData
import com.passforge.game.engine.ThemeMode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = GamePreferences(application)
    private val sound = SoundManager(application)

    private var rules: List<PasswordRule> = emptyList()
    private var timerJob: Job? = null

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        val current = _uiState.value
        sound.soundEnabled = current.settings.soundEnabled
        sound.hapticsEnabled = current.settings.hapticsEnabled
        rules = PasswordRules.buildRules(current.challenge)
        recompute(
            password = current.password,
            unlockedCount = current.unlockedCount,
            silent = true
        )
        startTimer()
    }

    private fun createInitialState(): GameUiState {
        val settings = prefs.loadSettings()
        val stats = prefs.loadStats()
        val saved = prefs.loadSession()
        val challenge = if (saved != null) {
            RuleData.generateChallenge(saved.seed)
        } else {
            RuleData.generateChallenge()
        }
        return GameUiState(
            password = saved?.password ?: "",
            challenge = challenge,
            unlockedCount = saved?.unlockedCount ?: 1,
            elapsedSeconds = saved?.elapsedSeconds ?: 0,
            hintsRevealed = saved?.hintsRevealed ?: emptySet(),
            showMenu = true,
            hasSavedProgress = saved != null && (saved.password.isNotEmpty() || saved.unlockedCount > 1),
            stats = stats,
            settings = settings
        )
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                val s = _uiState.value
                if (!s.showMenu && !s.isWon && s.password.isNotEmpty()) {
                    _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                    if ((s.elapsedSeconds + 1) % 5 == 0) {
                        persistCurrentSession()
                    }
                }
            }
        }
    }

    fun resumeGame() {
        sound.playTap()
        _uiState.update { it.copy(showMenu = false, showStatsSheet = false, showHowToPlay = false) }
    }

    fun openMenu() {
        sound.playTap()
        persistCurrentSession()
        _uiState.update {
            it.copy(
                showMenu = true,
                showStatsSheet = false,
                showWinDialog = false,
                hasSavedProgress = it.password.isNotEmpty() || it.unlockedCount > 1
            )
        }
    }

    fun setShowHowToPlay(show: Boolean) {
        sound.playTap()
        _uiState.update { it.copy(showHowToPlay = show) }
    }

    fun onPasswordChange(newPassword: String) {
        recompute(
            password = newPassword,
            unlockedCount = _uiState.value.unlockedCount,
            silent = false
        )
        persistCurrentSession()
    }

    fun insertToken(token: String) {
        sound.playTap()
        val current = _uiState.value.password
        val updated = current + token
        onPasswordChange(updated)
    }

    fun clearPassword() {
        sound.playTap()
        onPasswordChange("")
    }

    fun toggleHint(ruleNumber: Int) {
        sound.playHint()
        _uiState.update { state ->
            val updated = if (ruleNumber in state.hintsRevealed) {
                state.hintsRevealed - ruleNumber
            } else {
                state.hintsRevealed + ruleNumber
            }
            state.copy(hintsRevealed = updated)
        }
        persistCurrentSession()
    }

    fun toggleCompletedRules() {
        sound.playTap()
        _uiState.update { it.copy(showCompletedRules = !it.showCompletedRules) }
    }

    fun setShowStatsSheet(show: Boolean) {
        _uiState.update { it.copy(showStatsSheet = show) }
    }

    fun dismissWinDialog() {
        _uiState.update { it.copy(showWinDialog = false) }
    }

    fun reopenWinDialog() {
        if (_uiState.value.isWon) {
            _uiState.update { it.copy(showWinDialog = true) }
        }
    }

    fun refreshCaptcha() {
        sound.playTap()
        val current = _uiState.value
        val newSeed = System.currentTimeMillis()
        val refreshed = RuleData.generateChallenge(newSeed).captchaCode
        val updatedChallenge = current.challenge.copy(captchaCode = refreshed)
        rules = PasswordRules.buildRules(updatedChallenge)
        _uiState.update { it.copy(challenge = updatedChallenge) }
        recompute(
            password = current.password,
            unlockedCount = current.unlockedCount,
            silent = true
        )
    }

    fun updateThemeMode(mode: ThemeMode) {
        val next = _uiState.value.settings.copy(themeMode = mode)
        prefs.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun toggleSound() {
        val next = _uiState.value.settings.copy(soundEnabled = !_uiState.value.settings.soundEnabled)
        sound.soundEnabled = next.soundEnabled
        prefs.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun toggleHaptics() {
        val next = _uiState.value.settings.copy(hapticsEnabled = !_uiState.value.settings.hapticsEnabled)
        sound.hapticsEnabled = next.hapticsEnabled
        prefs.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun startNewGame() {
        sound.playTap()
        val freshChallenge = RuleData.generateChallenge(System.currentTimeMillis())
        rules = PasswordRules.buildRules(freshChallenge)
        _uiState.update { state ->
            state.copy(
                password = "",
                challenge = freshChallenge,
                unlockedCount = 1,
                elapsedSeconds = 0,
                hintsRevealed = emptySet(),
                isWon = false,
                showWinDialog = false,
                showCompletedRules = false,
                showStatsSheet = false,
                showMenu = false,
                showHowToPlay = false,
                hasSavedProgress = false,
                newlyUnlockedRule = null,
                digitSum = 0
            )
        }
        recompute(password = "", unlockedCount = 1, silent = true)
        persistCurrentSession()
    }

    fun buildShareText(): String {
        val s = _uiState.value
        val mins = s.elapsedSeconds / 60
        val secs = s.elapsedSeconds % 60
        val timeFormatted = String.format("%d:%02d", mins, secs)
        return buildString {
            appendLine("🔐 TryAgain Victory!")
            appendLine("✅ ${s.passedCount} / ${s.totalRules} rules cleared")
            appendLine("⏱️ Time: $timeFormatted")
            appendLine("📏 Length: ${s.password.length} chars")
            appendLine("💡 Hints used: ${s.hintsRevealed.size}")
            appendLine()
            append("Think you can survive all 32 rules? #TryAgain")
        }
    }

    private fun recompute(password: String, unlockedCount: Int, silent: Boolean) {
        val prevState = _uiState.value
        val prevPassedMap = prevState.evaluatedRules.associate { it.rule.number to it.passed }
        val prevUnlocked = prevState.unlockedCount
        val prevWon = prevState.isWon

        var currentUnlocked = unlockedCount.coerceIn(1, rules.size)
        var evaluated: List<EvaluatedRule>

        // Unlock sequentially whenever all currently visible rules pass.
        while (true) {
            val active = rules.take(currentUnlocked)
            evaluated = active.map { rule ->
                val res = rule.evaluate(password)
                EvaluatedRule(
                    rule = rule,
                    passed = res.passed,
                    detail = res.detail,
                    isNewlyUnlocked = false
                )
            }
            if (evaluated.all { it.passed } && currentUnlocked < rules.size) {
                currentUnlocked++
            } else {
                break
            }
        }

        val unlockedNew = currentUnlocked > prevUnlocked
        val newlyUnlockedNumber = if (unlockedNew) currentUnlocked else null
        evaluated = evaluated.map { item ->
            item.copy(isNewlyUnlocked = (item.rule.number == newlyUnlockedNumber))
        }

        val passedCount = evaluated.count { it.passed }
        val allPassed = currentUnlocked == rules.size && passedCount == rules.size
        val digitSum = PasswordRules.digitSum(password)

        // Play feedback sounds.
        if (!silent) {
            when {
                allPassed && !prevWon -> sound.playWin()
                unlockedNew -> sound.playUnlock()
                else -> {
                    val gainedPass = evaluated.any { it.passed && prevPassedMap[it.rule.number] == false }
                    val lostPass = evaluated.any { !it.passed && prevPassedMap[it.rule.number] == true }
                    if (gainedPass) sound.playRulePass()
                    else if (lostPass) sound.playRuleFail()
                }
            }
        }

        var nextStats = prevState.stats
        if (currentUnlocked > nextStats.bestRuleReached) {
            nextStats = nextStats.copy(bestRuleReached = currentUnlocked)
            prefs.saveStats(nextStats)
        }
        if (allPassed && !prevWon) {
            val elapsed = prevState.elapsedSeconds
            val hints = prevState.hintsRevealed.size
            nextStats = nextStats.copy(
                gamesWon = nextStats.gamesWon + 1,
                bestTimeSeconds = minOfNullable(nextStats.bestTimeSeconds, elapsed),
                bestRuleReached = rules.size,
                fewestHintsOnWin = minOfNullable(nextStats.fewestHintsOnWin, hints)
            )
            prefs.saveStats(nextStats)
        }

        _uiState.update { state ->
            state.copy(
                password = password,
                unlockedCount = currentUnlocked,
                evaluatedRules = evaluated,
                passedCount = passedCount,
                totalRules = rules.size,
                digitSum = digitSum,
                isWon = allPassed,
                showWinDialog = if (allPassed && !prevWon) true else state.showWinDialog,
                newlyUnlockedRule = newlyUnlockedNumber ?: state.newlyUnlockedRule,
                stats = nextStats
            )
        }
    }

    private fun persistCurrentSession() {
        val s = _uiState.value
        prefs.saveSession(
            password = s.password,
            unlockedCount = s.unlockedCount,
            seed = s.challenge.seed,
            elapsedSeconds = s.elapsedSeconds,
            hintsRevealed = s.hintsRevealed
        )
    }

    private fun minOfNullable(current: Int?, candidate: Int): Int {
        return if (current == null || candidate < current) candidate else current
    }

    override fun onCleared() {
        persistCurrentSession()
        timerJob?.cancel()
        super.onCleared()
    }
}
