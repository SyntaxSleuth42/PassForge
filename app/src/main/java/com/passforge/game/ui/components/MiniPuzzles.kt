package com.passforge.game.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.passforge.game.engine.ChessPuzzle
import com.passforge.game.engine.CipherPuzzle
import com.passforge.game.engine.ColorChallenge
import com.passforge.game.engine.LetterTileState
import com.passforge.game.engine.MoonChallenge
import com.passforge.game.engine.WordlePuzzle
import com.passforge.game.ui.theme.ChessDarkSquare
import com.passforge.game.ui.theme.ChessLightSquare
import com.passforge.game.ui.theme.PassForgeThemeAccess
import com.passforge.game.ui.theme.WordleGreen
import com.passforge.game.ui.theme.WordleYellow
import kotlin.random.Random

@Composable
fun SponsorChipsWidget(
    options: List<String>,
    onInsert: (String) -> Unit
) {
    val colors = PassForgeThemeAccess.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { sponsor ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceAlt)
                    .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                    .clickable { onInsert(sponsor) }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = sponsor,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.ink
                )
            }
        }
    }
}

@Composable
fun QuickTokenChipsWidget(
    tokens: List<String>,
    onInsert: (String) -> Unit
) {
    val colors = PassForgeThemeAccess.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tokens.forEach { token ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceAlt)
                    .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
                    .clickable { onInsert(token) }
                    .padding(horizontal = 13.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(text = token, fontSize = 20.sp)
            }
        }
    }
}

@Composable
fun CaptchaCanvasWidget(
    code: String,
    onRefresh: () -> Unit
) {
    val colors = PassForgeThemeAccess.colors
    val seed = remember(code) { code.hashCode() }
    val bgColor = if (colors.isDark) Color(0xFF1F2430) else Color(0xFFEDE7D9)
    val inkColor = if (colors.isDark) Color(0xFFF3F4F6) else Color(0xFF1E222A)
    val noiseColor = if (colors.isDark) Color(0xFF566078) else Color(0xFF9E9788)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(68.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bgColor)
                .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
        ) {
            val rng = Random(seed)
            // Background diagonal hatch lines
            for (i in 0..8) {
                val y1 = rng.nextFloat() * size.height
                val y2 = rng.nextFloat() * size.height
                drawLine(
                    color = noiseColor.copy(alpha = 0.45f),
                    start = Offset(0f, y1),
                    end = Offset(size.width, y2),
                    strokeWidth = 2f
                )
            }

            // Distorted sine-like curve
            val path = Path().apply {
                moveTo(0f, size.height * 0.5f)
                cubicTo(
                    size.width * 0.25f, size.height * 0.1f,
                    size.width * 0.7f, size.height * 0.9f,
                    size.width, size.height * 0.45f
                )
            }
            drawPath(path, color = colors.accent.copy(alpha = 0.45f), style = Stroke(width = 4f))

            // Draw rotated retro monospace characters
            val paint = Paint().apply {
                isAntiAlias = true
                textSize = size.height * 0.54f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD_ITALIC)
                color = inkColor.toArgb()
                textAlign = Paint.Align.CENTER
            }

            val spacing = size.width / (code.length + 1)
            code.forEachIndexed { idx, ch ->
                val x = spacing * (idx + 1)
                val y = size.height * 0.68f + rng.nextInt(-10, 11)
                val angle = rng.nextInt(-18, 19).toFloat()
                drawContext.canvas.nativeCanvas.save()
                drawContext.canvas.nativeCanvas.rotate(angle, x, y)
                drawContext.canvas.nativeCanvas.drawText(ch.toString(), x, y, paint)
                drawContext.canvas.nativeCanvas.restore()
            }
        }

        IconButton(
            onClick = onRefresh,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surfaceAlt)
                .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "New CAPTCHA",
                tint = colors.ink
            )
        }
    }
}

@Composable
fun ChessBoardWidget(puzzle: ChessPuzzle) {
    val colors = PassForgeThemeAccess.colors
    val files = listOf("a", "b", "c", "d", "e", "f", "g", "h")

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${puzzle.title} — ${puzzle.turnPrompt}",
            style = MaterialTheme.typography.labelMedium,
            color = colors.inkSecondary,
            modifier = Modifier.padding(bottom = 6.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .clip(RoundedCornerShape(8.dp))
                .border(2.dp, colors.border, RoundedCornerShape(8.dp))
        ) {
            puzzle.board.forEachIndexed { rankIdx, row ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    row.forEachIndexed { fileIdx, piece ->
                        val isLight = (rankIdx + fileIdx) % 2 == 0
                        val bg = if (isLight) ChessLightSquare else ChessDarkSquare
                        val unicode = chessPieceToUnicode(piece)
                        val isWhite = piece.isUpperCase()

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(bg),
                            contentAlignment = Alignment.Center
                        ) {
                            if (fileIdx == 0) {
                                Text(
                                    text = (8 - rankIdx).toString(),
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLight) ChessDarkSquare else ChessLightSquare,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(1.dp)
                                )
                            }
                            if (rankIdx == 7) {
                                Text(
                                    text = files[fileIdx],
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLight) ChessDarkSquare else ChessLightSquare,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(1.dp)
                                )
                            }
                            if (unicode != null) {
                                Text(
                                    text = unicode,
                                    fontSize = 20.sp,
                                    color = if (isWhite) Color(0xFFFFFFFF) else Color(0xFF1A1A1A),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun chessPieceToUnicode(ch: Char): String? = when (ch) {
    'K' -> "♔"
    'Q' -> "♕"
    'R' -> "♖"
    'B' -> "♗"
    'N' -> "♘"
    'P' -> "♙"
    'k' -> "♚"
    'q' -> "♛"
    'r' -> "♜"
    'b' -> "♝"
    'n' -> "♞"
    'p' -> "♟"
    else -> null
}

@Composable
fun WordleClueWidget(puzzle: WordlePuzzle) {
    val colors = PassForgeThemeAccess.colors
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        puzzle.clueRows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { tile ->
                    val bg = when (tile.state) {
                        LetterTileState.CORRECT -> WordleGreen
                        LetterTileState.PRESENT -> WordleYellow
                        LetterTileState.ABSENT -> colors.wordleAbsent
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(bg)
                            .border(1.5.dp, colors.border.copy(alpha = 0.35f), RoundedCornerShape(7.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tile.letter.toString(),
                            color = Color.White,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                    }
                }
            }
        }
        Text(
            text = "Green = exact spot · Yellow = in word · Gray = absent",
            style = MaterialTheme.typography.bodyMedium,
            fontSize = 11.sp,
            color = colors.inkSecondary
        )
    }
}

@Composable
fun MoonPhaseWidget(
    moon: MoonChallenge,
    onInsert: (String) -> Unit
) {
    val colors = PassForgeThemeAccess.colors
    val allMoons = listOf("🌑", "🌒", "🌓", "🌔", "🌕", "🌖", "🌗", "🌘")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Target: ${moon.name}",
            style = MaterialTheme.typography.labelLarge,
            color = colors.accent
        )
        QuickTokenChipsWidget(tokens = allMoons, onInsert = onInsert)
    }
}

@Composable
fun ColorSwatchWidget(
    colorChallenge: ColorChallenge,
    onInsert: (String) -> Unit
) {
    val colors = PassForgeThemeAccess.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(colorChallenge.argb))
                .border(2.dp, colors.border, RoundedCornerShape(10.dp))
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = colorChallenge.name,
                style = MaterialTheme.typography.titleMedium,
                color = colors.ink
            )
            Text(
                text = "Tap chip to copy hex code",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(colors.surfaceAlt)
                .border(1.5.dp, colors.border, RoundedCornerShape(9.dp))
                .clickable { onInsert(colorChallenge.hex) }
                .padding(horizontal = 10.dp, vertical = 7.dp)
        ) {
            Text(
                text = colorChallenge.hex,
                style = MaterialTheme.typography.labelLarge,
                color = colors.ink
            )
        }
    }
}

@Composable
fun CipherWidget(puzzle: CipherPuzzle) {
    val colors = PassForgeThemeAccess.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surfaceAlt)
            .border(1.5.dp, colors.border, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "ENCRYPTED WORD",
                style = MaterialTheme.typography.labelMedium,
                color = colors.inkSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = puzzle.encoded.uppercase(),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                letterSpacing = 3.sp,
                color = colors.ink
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(colors.accent.copy(alpha = 0.14f))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(
                text = "SHIFT +${puzzle.shift}",
                style = MaterialTheme.typography.labelMedium,
                color = colors.accent
            )
        }
    }
}
