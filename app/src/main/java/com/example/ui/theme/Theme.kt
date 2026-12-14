package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Immutable
data class BentoColors(
    val heroBackground: Color,
    val heroText: Color,
    val heroSubtext: Color,
    val heroBadgeBackground: Color,
    val heroBadgeText: Color,
    val accent: Color,
    val redAccent: Color,
    val dotGridColor: Color,
    val chipBackground: Color,
    val cardBackground: Color,
    val cardBorder: Color,
    val borderSubtle: Color,
    val surfaceContainer: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean,
    val heroGradient: androidx.compose.ui.graphics.Brush,
    val activeCardGradient: androidx.compose.ui.graphics.Brush
)

val LocalBentoColors = staticCompositionLocalOf {
    BentoColors(
        heroBackground = NothingSurfaceDark,
        heroText = NothingTextPrimaryDark,
        heroSubtext = NothingTextSecondaryDark,
        heroBadgeBackground = NothingRed,
        heroBadgeText = Color.White,
        accent = Color.White,
        redAccent = NothingRed,
        dotGridColor = Color.White.copy(alpha = 0.08f),
        chipBackground = NothingSurfaceAltDark,
        cardBackground = NothingSurfaceDark,
        cardBorder = NothingBorderDark,
        borderSubtle = NothingBorderSubtleDark,
        surfaceContainer = NothingSurfaceAltDark,
        textPrimary = NothingTextPrimaryDark,
        textSecondary = NothingTextSecondaryDark,
        isDark = true,
        heroGradient = BentoHeroGradientDark,
        activeCardGradient = BentoCardActiveGradientDark
    )
}

object BentoTheme {
    val colors: BentoColors
        @Composable
        @ReadOnlyComposable
        get() = LocalBentoColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    primaryContainer = NothingSurfaceAltDark,
    onPrimaryContainer = Color.White,
    secondary = NothingTextSecondaryDark,
    onSecondary = Color.Black,
    secondaryContainer = NothingSurfaceSubtleDark,
    onSecondaryContainer = Color.White,
    tertiary = NothingRedBright,
    onTertiary = Color.White,
    tertiaryContainer = NothingRedSubtle,
    onTertiaryContainer = NothingRedBright,
    background = NothingBgDark,
    onBackground = NothingTextPrimaryDark,
    surface = NothingSurfaceDark,
    onSurface = NothingTextPrimaryDark,
    surfaceVariant = NothingSurfaceAltDark,
    onSurfaceVariant = NothingTextSecondaryDark,
    outline = NothingBorderDark,
    outlineVariant = NothingBorderSubtleDark
)

private val LightColorScheme = lightColorScheme(
    primary = Color.Black,
    onPrimary = Color.White,
    primaryContainer = NothingSurfaceAltLight,
    onPrimaryContainer = Color.Black,
    secondary = NothingTextSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = NothingSurfaceSubtleLight,
    onSecondaryContainer = Color.Black,
    tertiary = NothingRed,
    onTertiary = Color.White,
    tertiaryContainer = NothingRedSubtle,
    onTertiaryContainer = NothingRed,
    background = NothingBgLight,
    onBackground = NothingTextPrimaryLight,
    surface = NothingSurfaceLight,
    onSurface = NothingTextPrimaryLight,
    surfaceVariant = NothingSurfaceAltLight,
    onSurfaceVariant = NothingTextSecondaryLight,
    outline = NothingBorderLight,
    outlineVariant = NothingBorderSubtleLight
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val bentoColors = if (darkTheme) {
        BentoColors(
            heroBackground = NothingSurfaceDark,
            heroText = NothingTextPrimaryDark,
            heroSubtext = NothingTextSecondaryDark,
            heroBadgeBackground = NothingRed,
            heroBadgeText = Color.White,
            accent = Color.White,
            redAccent = NothingRed,
            dotGridColor = Color.White.copy(alpha = 0.07f),
            chipBackground = NothingSurfaceAltDark,
            cardBackground = NothingSurfaceDark,
            cardBorder = NothingBorderDark,
            borderSubtle = NothingBorderSubtleDark,
            surfaceContainer = NothingSurfaceAltDark,
            textPrimary = NothingTextPrimaryDark,
            textSecondary = NothingTextSecondaryDark,
            isDark = true,
            heroGradient = BentoHeroGradientDark,
            activeCardGradient = BentoCardActiveGradientDark
        )
    } else {
        BentoColors(
            heroBackground = NothingSurfaceLight,
            heroText = NothingTextPrimaryLight,
            heroSubtext = NothingTextSecondaryLight,
            heroBadgeBackground = NothingRed,
            heroBadgeText = Color.White,
            accent = Color.Black,
            redAccent = NothingRed,
            dotGridColor = Color.Black.copy(alpha = 0.05f),
            chipBackground = NothingSurfaceAltLight,
            cardBackground = NothingSurfaceLight,
            cardBorder = NothingBorderLight,
            borderSubtle = NothingBorderSubtleLight,
            surfaceContainer = NothingSurfaceAltLight,
            textPrimary = NothingTextPrimaryLight,
            textSecondary = NothingTextSecondaryLight,
            isDark = false,
            heroGradient = BentoHeroGradientLight,
            activeCardGradient = BentoCardActiveGradientLight
        )
    }

    CompositionLocalProvider(LocalBentoColors provides bentoColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}


