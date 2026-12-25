package com.passforge.game.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.passforge.game.engine.GameUiState
import com.passforge.game.engine.PasswordRules
import com.passforge.game.ui.components.RuleCard
import com.passforge.game.ui.components.StatsSettingsSheet
import com.passforge.game.ui.components.WinDialog
import com.passforge.game.ui.theme.PassForgeThemeAccess

@Composable
fun MainScreen(
    state: GameUiState,
    onPasswordChange: (String) -> Unit,
    onInsertToken: (String) -> Unit,
    onClearPassword: () -> Unit,
    onToggleHint: (Int) -> Unit,
    onToggleCompletedRules: () -> Unit,
    onRefreshCaptcha: () -> Unit,
    onOpenStats: () -> Unit,
    onCloseStats: () -> Unit,
    onThemeChange: (com.passforge.game.engine.ThemeMode) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onNewGame: () -> Unit,
    onOpenMenu: () -> Unit,
    onDismissWin: () -> Unit,
    onReopenWin: () -> Unit,
    shareText: () -> String
) {
    val colors = PassForgeThemeAccess.colors
    val context = LocalContext.current

    val failingRules = state.evaluatedRules.filter { !it.passed }.reversed()
    val passingRules = state.evaluatedRules.filter { it.passed }.reversed()
    val progressTarget = state.passedCount.toFloat() / state.totalRules.coerceAtLeast(1)
    val animatedProgress by animateFloatAsState(targetValue = progressTarget, label = "progressBar")

    val mins = state.elapsedSeconds / 60
    val secs = state.elapsedSeconds % 60
    val timerText = String.format("%d:%02d", mins, secs)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .imePadding()
    ) {
        // Top header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onOpenMenu) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back to Menu",
                    tint = colors.ink
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "TryAgain",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.ink
                )
                Text(
                    text = "Craft the impossible password",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary
                )
            }

            // Timer badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceAlt)
                    .border(1.5.dp, colors.border.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = timerText,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.ink
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            if (state.isWon) {
                IconButton(onClick = onReopenWin) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Victory Card",
                        tint = colors.hint
                    )
                }
            }

            IconButton(onClick = onOpenStats) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Stats & Settings",
                    tint = colors.ink
                )
            }
        }

        // Progress bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${state.passedCount} / ${state.totalRules} rules passed",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (state.isWon) colors.pass else colors.inkSecondary
                )
                Text(
                    text = "${(progressTarget * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accent
                )
            }
            Spacer(modifier = Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(colors.surfaceAlt)
                    .border(1.5.dp, colors.border.copy(alpha = 0.4f), RoundedCornerShape(99.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                        .height(10.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (state.isWon) colors.pass else colors.accent)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Pinned password input card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surface)
                .border(2.dp, if (state.isWon) colors.pass else colors.border, RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = state.password,
                    onValueChange = onPasswordChange,
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.dp),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colors.ink,
                        lineHeight = 25.sp
                    ),
                    cursorBrush = SolidColor(colors.accent),
                    decorationBox = { inner ->
                        Box {
                            if (state.password.isEmpty()) {
                                Text(
                                    text = "Type your password here...",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 17.sp,
                                        color = colors.inkSecondary.copy(alpha = 0.65f)
                                    )
                                )
                            }
                            inner()
                        }
                    }
                )

                if (state.password.isNotEmpty()) {
                    IconButton(
                        onClick = { copyToClipboard(context, state.password) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy password",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onClearPassword,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Clear,
                            contentDescription = "Clear",
                            tint = colors.inkSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Live HUD pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudPill(
                    label = "LEN ${state.password.length}",
                    highlight = false
                )
                if (state.unlockedCount >= 5) {
                    val isSumOk = state.digitSum == PasswordRules.TARGET_DIGIT_SUM
                    HudPill(
                        label = "SUM ${state.digitSum}/${PasswordRules.TARGET_DIGIT_SUM}",
                        highlight = true,
                        isGood = isSumOk
                    )
                }
                if (state.unlockedCount >= 13) {
                    HudPill(label = "ROMAN: V-VII", highlight = false)
                }
                HudPill(label = "HINTS ${state.hintsRevealed.size}", highlight = false)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Scrollable rules feed
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (state.isWon) {
                item(key = "won_banner") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.passBg)
                            .border(2.dp, colors.pass, RoundedCornerShape(14.dp))
                            .clickable { onReopenWin() }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "🎉 All 32 rules cleared!",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.pass
                            )
                            Text(
                                text = "Tap here to view or share your victory card",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.ink
                            )
                        }
                    }
                }
            }

            // Failing rules always at the top
            items(failingRules, key = { "fail_${it.rule.number}" }) { item ->
                RuleCard(
                    evaluated = item,
                    hintRevealed = item.rule.number in state.hintsRevealed,
                    onToggleHint = { onToggleHint(item.rule.number) },
                    onInsertToken = onInsertToken,
                    onRefreshCaptcha = onRefreshCaptcha
                )
            }

            // Collapsible passed rules header
            if (passingRules.isNotEmpty()) {
                item(key = "passed_toggle") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceAlt)
                            .border(1.5.dp, colors.border.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable { onToggleCompletedRules() }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Passed Rules (${passingRules.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.pass
                        )
                        Icon(
                            imageVector = if (state.showCompletedRules) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = "Toggle passed rules",
                            tint = colors.pass
                        )
                    }
                }
            }

            if (state.showCompletedRules) {
                items(passingRules, key = { "pass_${it.rule.number}" }) { item ->
                    AnimatedVisibility(visible = true) {
                        RuleCard(
                            evaluated = item,
                            hintRevealed = false,
                            onToggleHint = {},
                            onInsertToken = onInsertToken,
                            onRefreshCaptcha = onRefreshCaptcha
                        )
                    }
                }
            }
        }
    }

    if (state.showWinDialog) {
        WinDialog(
            elapsedSeconds = state.elapsedSeconds,
            passwordLength = state.password.length,
            rulesCleared = state.passedCount,
            hintsUsed = state.hintsRevealed.size,
            onCopyPassword = { copyToClipboard(context, state.password) },
            onShare = { shareResult(context, shareText()) },
            onNewGame = onNewGame,
            onDismiss = onDismissWin
        )
    }

    if (state.showStatsSheet) {
        StatsSettingsSheet(
            stats = state.stats,
            settings = state.settings,
            onThemeChange = onThemeChange,
            onToggleSound = onToggleSound,
            onToggleHaptics = onToggleHaptics,
            onNewGame = onNewGame,
            onDismiss = onCloseStats
        )
    }
}

@Composable
private fun HudPill(
    label: String,
    highlight: Boolean,
    isGood: Boolean = false
) {
    val colors = PassForgeThemeAccess.colors
    val bg = when {
        highlight && isGood -> colors.passBg
        highlight && !isGood -> colors.failBg
        else -> colors.surfaceAlt
    }
    val textColor = when {
        highlight && isGood -> colors.pass
        highlight && !isGood -> colors.fail
        else -> colors.inkSecondary
    }
    val borderColor = when {
        highlight && isGood -> colors.pass
        highlight && !isGood -> colors.fail.copy(alpha = 0.6f)
        else -> colors.border.copy(alpha = 0.25f)
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(7.dp))
            .background(bg)
            .border(1.dp, borderColor, RoundedCornerShape(7.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = textColor
        )
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("TryAgain Password", text))
    Toast.makeText(context, "Password copied!", Toast.LENGTH_SHORT).show()
}

private fun shareResult(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(intent, "Share TryAgain Result"))
}
