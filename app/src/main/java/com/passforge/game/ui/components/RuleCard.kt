package com.passforge.game.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.passforge.game.engine.EvaluatedRule
import com.passforge.game.engine.RuleWidget
import com.passforge.game.ui.theme.PassForgeThemeAccess

@Composable
fun RuleCard(
    evaluated: EvaluatedRule,
    hintRevealed: Boolean,
    onToggleHint: () -> Unit,
    onInsertToken: (String) -> Unit,
    onRefreshCaptcha: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PassForgeThemeAccess.colors
    val rule = evaluated.rule

    val headerBg by animateColorAsState(
        targetValue = if (evaluated.passed) colors.passBg else colors.failBg,
        label = "ruleHeaderBg"
    )
    val statusColor by animateColorAsState(
        targetValue = if (evaluated.passed) colors.pass else colors.fail,
        label = "ruleStatusColor"
    )
    val borderColor by animateColorAsState(
        targetValue = if (evaluated.passed) colors.pass else colors.border,
        label = "ruleBorderColor"
    )

    val cardShape = RoundedCornerShape(14.dp)

    Box(modifier = modifier.fillMaxWidth()) {
        // Crisp retro-modern offset shadow
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 3.dp)
                .clip(cardShape)
                .background(if (evaluated.passed) colors.pass.copy(alpha = 0.25f) else colors.shadow.copy(alpha = 0.16f))
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(colors.surface)
                .border(2.dp, borderColor, cardShape)
        ) {
            // Card header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBg)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(statusColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (evaluated.passed) Icons.Rounded.Check else Icons.Rounded.Close,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "RULE ${rule.number}",
                            style = MaterialTheme.typography.labelMedium,
                            color = statusColor
                        )
                        Text(
                            text = "· ${rule.category.label.uppercase()}",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.inkSecondary
                        )
                        if (evaluated.isNewlyUnlocked && !evaluated.passed) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(colors.accent)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "NEW",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                    Text(
                        text = rule.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.ink
                    )
                }

                if (!evaluated.passed) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (hintRevealed) colors.hintBg else colors.surface.copy(alpha = 0.7f))
                            .border(1.dp, if (hintRevealed) colors.hint else colors.border.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .clickable { onToggleHint() }
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = "Toggle Hint",
                                tint = if (hintRevealed) colors.hint else colors.inkSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Hint",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hintRevealed) colors.hint else colors.inkSecondary
                            )
                        }
                    }
                }
            }

            // Card body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = rule.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.ink
                )

                // Embedded mini-puzzle widget
                when (val w = rule.widget) {
                    is RuleWidget.None -> Unit
                    is RuleWidget.SponsorChips -> SponsorChipsWidget(w.options, onInsertToken)
                    is RuleWidget.Captcha -> CaptchaCanvasWidget(w.code, onRefreshCaptcha)
                    is RuleWidget.Chess -> ChessBoardWidget(w.puzzle)
                    is RuleWidget.Wordle -> WordleClueWidget(w.puzzle)
                    is RuleWidget.Moon -> MoonPhaseWidget(w.moon, onInsertToken)
                    is RuleWidget.ColorSwatch -> ColorSwatchWidget(w.color, onInsertToken)
                    is RuleWidget.Cipher -> CipherWidget(w.puzzle)
                    is RuleWidget.QuickTokens -> QuickTokenChipsWidget(w.tokens, onInsertToken)
                }

                // Live diagnostic status pill
                if (!evaluated.detail.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (evaluated.passed) colors.passBg else colors.surfaceAlt)
                            .border(
                                1.dp,
                                if (evaluated.passed) colors.pass.copy(alpha = 0.5f) else colors.border.copy(alpha = 0.25f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = evaluated.detail,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (evaluated.passed) colors.pass else colors.ink
                        )
                    }
                }

                // Animated hint drawer
                AnimatedVisibility(
                    visible = hintRevealed && !evaluated.passed,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.hintBg)
                            .border(1.dp, colors.hint.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "💡 ${rule.hint}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.ink
                        )
                    }
                }
            }
        }
    }
}
