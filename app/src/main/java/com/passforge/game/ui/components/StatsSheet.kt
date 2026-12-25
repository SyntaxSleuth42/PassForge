package com.passforge.game.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.passforge.game.engine.GameSettings
import com.passforge.game.engine.GameStats
import com.passforge.game.engine.ThemeMode
import com.passforge.game.ui.theme.PassForgeThemeAccess

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsSettingsSheet(
    stats: GameStats,
    settings: GameSettings,
    onThemeChange: (ThemeMode) -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onNewGame: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = PassForgeThemeAccess.colors

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Stats & Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.ink
            )

            // Stats grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatBox("WINS", "${stats.gamesWon}", Modifier.weight(1f))
                MiniStatBox("BEST RULE", "${stats.bestRuleReached}/32", Modifier.weight(1f))
                MiniStatBox(
                    "BEST TIME",
                    stats.bestTimeSeconds?.let { String.format("%d:%02d", it / 60, it % 60) } ?: "—",
                    Modifier.weight(1f)
                )
            }

            HorizontalDivider(color = colors.border.copy(alpha = 0.2f))

            // Theme selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Appearance",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.ink
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        val selected = settings.themeMode == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) colors.accent else colors.surfaceAlt)
                                .border(
                                    1.5.dp,
                                    if (selected) colors.accent else colors.border.copy(alpha = 0.4f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onThemeChange(mode) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.label,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else colors.ink
                            )
                        }
                    }
                }
            }

            // Toggles
            SettingSwitchRow(
                title = "Sound Effects",
                subtitle = "Retro chimes on pass, unlock & victory",
                checked = settings.soundEnabled,
                onCheckedChange = { onToggleSound() }
            )
            SettingSwitchRow(
                title = "Haptics",
                subtitle = "Subtle vibration feedback",
                checked = settings.hapticsEnabled,
                onCheckedChange = { onToggleHaptics() }
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = onNewGame,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.fail)
            ) {
                Text("Start New Puzzle (Reset Progress)", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
private fun MiniStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = PassForgeThemeAccess.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceAlt)
            .border(1.dp, colors.border.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = colors.inkSecondary)
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = colors.ink)
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = PassForgeThemeAccess.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = colors.ink)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.inkSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = colors.accent)
        )
    }
}
