package com.passforge.game.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.passforge.game.engine.ThemeMode

@Immutable
data class PassForgeColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val ink: Color,
    val inkSecondary: Color,
    val border: Color,
    val shadow: Color,
    val accent: Color,
    val pass: Color,
    val passBg: Color,
    val fail: Color,
    val failBg: Color,
    val hint: Color,
    val hintBg: Color,
    val wordleAbsent: Color
)

private val LightExtraColors = PassForgeColors(
    isDark = false,
    background = PaperBackground,
    surface = PaperSurface,
    surfaceAlt = PaperSurfaceAlt,
    ink = InkPrimary,
    inkSecondary = InkSecondary,
    border = InkBorder,
    shadow = InkBorder,
    accent = BrandIndigo,
    pass = PassGreen,
    passBg = PassGreenBgLight,
    fail = FailCoral,
    failBg = FailCoralBgLight,
    hint = HintAmber,
    hintBg = HintAmberBgLight,
    wordleAbsent = WordleGrayLight
)

private val DarkExtraColors = PassForgeColors(
    isDark = true,
    background = NightBackground,
    surface = NightSurface,
    surfaceAlt = NightSurfaceAlt,
    ink = NightInkPrimary,
    inkSecondary = NightInkSecondary,
    border = NightBorder,
    shadow = Color(0xFF06070A),
    accent = BrandIndigoDark,
    pass = Color(0xFF34D399),
    passBg = PassGreenBgDark,
    fail = Color(0xFFF87171),
    failBg = FailCoralBgDark,
    hint = Color(0xFFFBBF24),
    hintBg = HintAmberBgDark,
    wordleAbsent = WordleGrayDark
)

val LocalPassForgeColors = staticCompositionLocalOf { LightExtraColors }

private val LightScheme = lightColorScheme(
    primary = BrandIndigo,
    onPrimary = Color.White,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = PaperSurface,
    onSurface = InkPrimary,
    surfaceVariant = PaperSurfaceAlt,
    onSurfaceVariant = InkSecondary,
    outline = InkBorder
)

private val DarkScheme = darkColorScheme(
    primary = BrandIndigoDark,
    onPrimary = NightBackground,
    background = NightBackground,
    onBackground = NightInkPrimary,
    surface = NightSurface,
    onSurface = NightInkPrimary,
    surfaceVariant = NightSurfaceAlt,
    onSurfaceVariant = NightInkSecondary,
    outline = NightBorder
)

@Composable
fun PassForgeTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val extra = if (useDark) DarkExtraColors else LightExtraColors
    val scheme = if (useDark) DarkScheme else LightScheme

    CompositionLocalProvider(LocalPassForgeColors provides extra) {
        MaterialTheme(
            colorScheme = scheme,
            typography = PassForgeTypography,
            content = content
        )
    }
}

object PassForgeThemeAccess {
    val colors: PassForgeColors
        @Composable get() = LocalPassForgeColors.current
}
