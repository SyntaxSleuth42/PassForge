package com.passforge.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.passforge.game.engine.GameUiState
import com.passforge.game.ui.components.StatsSettingsSheet
import com.passforge.game.ui.theme.PassForgeThemeAccess

@Composable
fun MenuScreen(
    state: GameUiState,
    onResume: () -> Unit,
    onNewGame: () -> Unit,
    onOpenStats: () -> Unit,
    onCloseStats: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onCloseHowToPlay: () -> Unit,
    onThemeChange: (com.passforge.game.engine.ThemeMode) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit
) {
    val colors = PassForgeThemeAccess.colors
    val hasResume = state.hasSavedProgress || state.password.isNotEmpty() || state.unlockedCount > 1

    val mins = state.elapsedSeconds / 60
    val secs = state.elapsedSeconds % 60
    val resumeSubtitle = if (state.isWon) {
        "Cleared ${state.totalRules}/${state.totalRules} · ${String.format("%d:%02d", mins, secs)}"
    } else {
        "Rule ${state.unlockedCount}/${state.totalRules} · ${String.format("%d:%02d", mins, secs)}"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            // Minimalist TryAgain emblem (matches APK icon!)
            TryAgainLogoMark(modifier = Modifier.size(92.dp))

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "TryAgain",
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Black,
                fontSize = 40.sp,
                letterSpacing = (-1.0).sp,
                color = colors.ink
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${state.totalRules} escalating rules. One password.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.inkSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Primary actions
            if (hasResume) {
                MenuActionButton(
                    label = "Resume",
                    subtitle = resumeSubtitle,
                    icon = Icons.Rounded.PlayArrow,
                    isPrimary = true,
                    onClick = onResume
                )
                Spacer(modifier = Modifier.height(14.dp))
                MenuActionButton(
                    label = "New Game",
                    subtitle = "Fresh puzzles & clean slate",
                    icon = Icons.Rounded.Refresh,
                    isPrimary = false,
                    onClick = onNewGame
                )
            } else {
                MenuActionButton(
                    label = "New Game",
                    subtitle = "Begin Rule 1",
                    icon = Icons.Rounded.PlayArrow,
                    isPrimary = true,
                    onClick = onNewGame
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Compact secondary row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuCompactTile(
                    label = "Stats & Settings",
                    icon = Icons.Rounded.BarChart,
                    onClick = onOpenStats,
                    modifier = Modifier.weight(1f)
                )
                MenuCompactTile(
                    label = "How to Play",
                    icon = Icons.Rounded.HelpOutline,
                    onClick = onOpenHowToPlay,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Minimal footer stat pill
            if (state.stats.gamesWon > 0 || state.stats.bestRuleReached > 1) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(colors.surfaceAlt)
                        .border(1.dp, colors.border.copy(alpha = 0.25f), RoundedCornerShape(99.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    val bestText = if (state.stats.gamesWon > 0) {
                        "WINS ${state.stats.gamesWon}  ·  BEST ${state.stats.bestTimeSeconds?.let { String.format("%d:%02d", it / 60, it % 60) } ?: "—"}"
                    } else {
                        "BEST RULE ${state.stats.bestRuleReached}/${state.totalRules}"
                    }
                    Text(
                        text = bestText,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkSecondary
                    )
                }
                Spacer(modifier = Modifier.height(22.dp))
            }
        }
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

    if (state.showHowToPlay) {
        HowToPlayDialog(onDismiss = onCloseHowToPlay)
    }
}

@Composable
fun TryAgainLogoMark(modifier: Modifier = Modifier) {
    val colors = PassForgeThemeAccess.colors
    val shape = RoundedCornerShape(22.dp)

    Box(modifier = modifier) {
        // Offset shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 4.dp, y = 4.dp)
                .clip(shape)
                .background(colors.shadow.copy(alpha = 0.85f))
        )
        // Main tile
        Box(
            modifier = Modifier
                .matchParentSize()
                .clip(shape)
                .background(colors.accent)
                .border(2.5.dp, colors.border, shape),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                val w = size.width
                val h = size.height
                val cream = Color(0xFFFBF8F1)
                val strokeWidth = w * 0.105f

                // Retry arc wrapping the keyhole
                val inset = strokeWidth * 0.65f
                drawArc(
                    color = cream,
                    startAngle = -35f,
                    sweepAngle = -295f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(w - inset * 2, h - inset * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Arrowhead at top-right
                val arrowPath = Path().apply {
                    moveTo(w * 0.66f, h * 0.30f)
                    lineTo(w * 0.86f, h * 0.32f)
                    lineTo(w * 0.84f, h * 0.12f)
                }
                drawPath(
                    path = arrowPath,
                    color = cream,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Minimalist keyhole
                drawCircle(
                    color = cream,
                    radius = w * 0.135f,
                    center = Offset(w * 0.50f, h * 0.46f)
                )
                val slotPath = Path().apply {
                    moveTo(w * 0.44f, h * 0.52f)
                    lineTo(w * 0.56f, h * 0.52f)
                    lineTo(w * 0.59f, h * 0.72f)
                    lineTo(w * 0.41f, h * 0.72f)
                    close()
                }
                drawPath(path = slotPath, color = cream)

                // Mint-green pass dot accent
                drawCircle(
                    color = Color(0xFF34D399),
                    radius = w * 0.085f,
                    center = Offset(w * 0.87f, h * 0.11f)
                )
            }
        }
    }
}

@Composable
private fun MenuActionButton(
    label: String,
    subtitle: String,
    icon: ImageVector,
    isPrimary: Boolean,
    onClick: () -> Unit
) {
    val colors = PassForgeThemeAccess.colors
    val shape = RoundedCornerShape(15.dp)
    val bg = if (isPrimary) colors.accent else colors.surface
    val fg = if (isPrimary) Color.White else colors.ink
    val subFg = if (isPrimary) Color.White.copy(alpha = 0.82f) else colors.inkSecondary

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .clip(shape)
                .background(colors.shadow.copy(alpha = if (isPrimary) 0.35f else 0.16f))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(bg)
                .border(2.dp, if (isPrimary) colors.border else colors.border, shape)
                .clickable(onClick = onClick)
                .padding(horizontal = 18.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isPrimary) Color.White.copy(alpha = 0.2f) else colors.surfaceAlt),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontSize = 18.sp,
                    color = fg
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = subFg
                )
            }
        }
    }
}

@Composable
private fun MenuCompactTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PassForgeThemeAccess.colors
    val shape = RoundedCornerShape(14.dp)

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 2.dp, y = 2.dp)
                .clip(shape)
                .background(colors.shadow.copy(alpha = 0.14f))
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.surface)
                .border(1.5.dp, colors.border.copy(alpha = 0.85f), shape)
                .clickable(onClick = onClick)
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.accent,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.ink,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun HowToPlayDialog(onDismiss: () -> Unit) {
    val colors = PassForgeThemeAccess.colors
    val shape = RoundedCornerShape(18.dp)

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(colors.surface)
                .border(2.dp, colors.border, shape)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "How to Play",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.ink
            )

            HowToRow("1", "Rules unlock one by one — every rule you already passed must stay passing.")
            HowToRow("2", "Broken rules rise to the top so you can fix them fast.")
            HowToRow("3", "Use lowercase for words (months, days, capitals) so they never clash with uppercase Roman numerals.")
            HowToRow("4", "Stuck? Tap Hint on any rule card for a nudge.")
            HowToRow("5", "Your progress auto-saves. Come back anytime and hit Resume.")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Got it",
                        fontWeight = FontWeight.Bold,
                        color = colors.accent
                    )
                }
            }
        }
    }
}

@Composable
private fun HowToRow(step: String, text: String) {
    val colors = PassForgeThemeAccess.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(colors.accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelMedium,
                color = colors.accent
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.ink,
            modifier = Modifier.weight(1f)
        )
    }
}
