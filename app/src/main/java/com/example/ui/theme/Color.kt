package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// --- Iconic Nothing OS Palette ---

// Nothing Signature Red & Accents
val NothingRed = Color(0xFFD71921)
val NothingRedBright = Color(0xFFFF2A3B)
val NothingRedSubtle = Color(0x33D71921)
val NothingRedGlow = Color(0x66D71921)

// --- Nothing OS Light Theme ---
val NothingBgLight = Color(0xFFF2F2F2)
val NothingSurfaceLight = Color(0xFFFFFFFF)
val NothingSurfaceAltLight = Color(0xFFE8E8E8)
val NothingSurfaceSubtleLight = Color(0xFFECECEC)
val NothingBorderLight = Color(0xFFD6D6D6)
val NothingBorderSubtleLight = Color(0xFFE2E2E2)
val NothingTextPrimaryLight = Color(0xFF111111)
val NothingTextSecondaryLight = Color(0xFF6E6E73)
val NothingTextTertiaryLight = Color(0xFF9E9E9E)

// --- Nothing OS Dark Theme (Pure Obsidian & Matte Industrial) ---
val NothingBgDark = Color(0xFF000000)
val NothingSurfaceDark = Color(0xFF111111)
val NothingSurfaceAltDark = Color(0xFF1A1A1A)
val NothingSurfaceSubtleDark = Color(0xFF161616)
val NothingBorderDark = Color(0xFF2C2C2C)
val NothingBorderSubtleDark = Color(0xFF222222)
val NothingTextPrimaryDark = Color(0xFFFFFFFF)
val NothingTextSecondaryDark = Color(0xFFA1A1AA)
val NothingTextTertiaryDark = Color(0xFF71717A)

// Backward compatibility / semantic tokens mapped to Nothing OS
val BentoBackgroundLight = NothingBgLight
val BentoOnBackgroundLight = NothingTextPrimaryLight
val BentoSurfaceLight = NothingSurfaceLight
val BentoOnSurfaceLight = NothingTextPrimaryLight
val BentoSurfaceVariantLight = NothingSurfaceAltLight
val BentoOnSurfaceVariantLight = NothingTextSecondaryLight

val BentoPrimaryLight = NothingTextPrimaryLight
val BentoOnPrimaryLight = Color(0xFFFFFFFF)
val BentoPrimaryContainerLight = NothingSurfaceAltLight
val BentoOnPrimaryContainerLight = NothingTextPrimaryLight

val BentoHighlightLilacLight = NothingSurfaceAltLight
val BentoDeepPurpleLight = NothingTextPrimaryLight
val BentoChipBackgroundLight = Color(0xFFE5E5E5)
val BentoBorderLight = NothingBorderLight
val BentoBorderSubtleLight = NothingBorderSubtleLight

val BentoSecondaryLight = NothingTextSecondaryLight
val BentoOnSecondaryLight = Color(0xFFFFFFFF)
val BentoSecondaryContainerLight = NothingSurfaceSubtleLight
val BentoOnSecondaryContainerLight = NothingTextPrimaryLight

val BentoTertiaryLight = NothingRed
val BentoOnTertiaryLight = Color(0xFFFFFFFF)
val BentoTertiaryContainerLight = NothingRedSubtle
val BentoOnTertiaryContainerLight = NothingRed

// Dark Theme tokens
val BentoBackgroundDark = NothingBgDark
val BentoOnBackgroundDark = NothingTextPrimaryDark
val BentoSurfaceDark = NothingSurfaceDark
val BentoOnSurfaceDark = NothingTextPrimaryDark
val BentoSurfaceVariantDark = NothingSurfaceAltDark
val BentoOnSurfaceVariantDark = NothingTextSecondaryDark

val BentoPrimaryDark = Color(0xFFFFFFFF)
val BentoOnPrimaryDark = Color(0xFF000000)
val BentoPrimaryContainerDark = NothingSurfaceAltDark
val BentoOnPrimaryContainerDark = Color(0xFFFFFFFF)

val BentoHighlightLilacDark = NothingSurfaceAltDark
val BentoDeepPurpleDark = Color(0xFFFFFFFF)
val BentoChipBackgroundDark = Color(0xFF1E1E1E)
val BentoBorderDark = NothingBorderDark
val BentoBorderSubtleDark = NothingBorderSubtleDark

val BentoSecondaryDark = NothingTextSecondaryDark
val BentoOnSecondaryDark = Color(0xFF000000)
val BentoSecondaryContainerDark = NothingSurfaceSubtleDark
val BentoOnSecondaryContainerDark = Color(0xFFFFFFFF)

val BentoTertiaryDark = NothingRedBright
val BentoOnTertiaryDark = Color(0xFFFFFFFF)
val BentoTertiaryContainerDark = NothingRedSubtle
val BentoOnTertiaryContainerDark = NothingRedBright

// Category Colors in Nothing OS (Monochrome + Red Accent approach)
val CategoryWork = Color(0xFFD71921)     // Nothing Red
val CategoryStudy = Color(0xFFFFFFFF)    // Nothing White / Sharp Grey
val CategoryFitness = Color(0xFFE11D48)  // Crimson
val CategoryMeal = Color(0xFFA1A1AA)     // Tech Grey
val CategoryRoutine = Color(0xFFE4E4E7)  // Silver
val CategoryRest = Color(0xFF71717A)     // Dark Silver
val CategoryPersonal = Color(0xFFD71921) // Red
val CategoryHealth = Color(0xFFFFFFFF)   // White

// Nothing OS Gradients
val BentoHeroGradientLight = Brush.linearGradient(
    listOf(Color(0xFF1A1A1A), Color(0xFF111111))
)
val BentoHeroGradientDark = Brush.linearGradient(
    listOf(Color(0xFF141414), Color(0xFF0A0A0A))
)

val BentoCardActiveGradientLight = Brush.linearGradient(
    listOf(Color(0xFFFFFFFF), Color(0xFFF5F5F5))
)
val BentoCardActiveGradientDark = Brush.linearGradient(
    listOf(Color(0xFF171717), Color(0xFF121212))
)





