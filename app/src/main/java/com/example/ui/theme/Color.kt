package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Instagram Official Gradient Brand Accents
val IgViolet = Color(0xFF833AB4)
val IgPurple = Color(0xFF5B51D8)
val IgPink = Color(0xFFE1306C)
val IgOrange = Color(0xFFF77737)
val IgYellow = Color(0xFFFCAF45)
val IgAmber = Color(0xFFF59E0B)
val IgEmerald = Color(0xFF10B981)
val IgRed = Color(0xFFEF4444)
val IgCyan = Color(0xFF0284C7)
val IgBlue = Color(0xFF005AC1)

val IgBrandGradient = Brush.horizontalGradient(
    colors = listOf(IgViolet, IgPink, IgOrange, IgYellow)
)

val IgBrandGradientVertical = Brush.verticalGradient(
    colors = listOf(IgPurple, IgPink, IgOrange)
)

// Bento Grid Specific Pastel Container Tokens
val BentoBgLight = Color(0xFFFDFBFF)
val BentoBgDark = Color(0xFF0F1218)

val BentoSurfaceLight = Color(0xFFFFFFFF)
val BentoSurfaceDark = Color(0xFF171B24)

val BentoPrimaryBlue = Color(0xFF005AC1)

// Bento Pastel Cell Backgrounds (Light mode)
val BentoNeutral = Color(0xFFE1E2EC)
val BentoNeutralText = Color(0xFF44474E)

val BentoBlue = Color(0xFFD1E4FF)
val BentoBlueText = Color(0xFF001D36)

val BentoPurple = Color(0xFFF7D8FF)
val BentoPurpleText = Color(0xFF2B1233)

val BentoGreen = Color(0xFFD3FBDB)
val BentoGreenText = Color(0xFF00210B)

val BentoOrange = Color(0xFFFFE2D3)
val BentoOrangeText = Color(0xFF3E1800)

val BentoAmber = Color(0xFFFFDE99)
val BentoAmberText = Color(0xFF322000)

val BentoRose = Color(0xFFFFD8E4)
val BentoRoseText = Color(0xFF3B071E)

// Bento Dark Cell Backgrounds
val BentoDarkCard1 = Color(0xFF1E2330)
val BentoDarkCard2 = Color(0xFF232A3B)
val BentoDarkCard3 = Color(0xFF282338)
val BentoDarkCard4 = Color(0xFF1E2F26)
val BentoDarkCard5 = Color(0xFF33261F)
val BentoDarkBorder = Color(0xFF2D3446)

// Base Theme text colors
val DarkTextPrimary = Color(0xFFF1F3FB)
val DarkTextSecondary = Color(0xFFA2A7B5)
val DarkTextMuted = Color(0xFF6E7485)

val LightTextPrimary = Color(0xFF1A1C1E)
val LightTextSecondary = Color(0xFF44474E)
val LightTextMuted = Color(0xFF74777F)
