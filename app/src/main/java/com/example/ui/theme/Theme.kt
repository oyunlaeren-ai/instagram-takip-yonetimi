package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = IgPink,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3B1E40),
    onPrimaryContainer = Color(0xFFFFD7F2),
    secondary = IgViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF261D4A),
    onSecondaryContainer = Color(0xFFE2D9FF),
    tertiary = IgOrange,
    background = BentoBgDark,
    onBackground = DarkTextPrimary,
    surface = BentoSurfaceDark,
    onSurface = DarkTextPrimary,
    surfaceVariant = BentoDarkCard1,
    onSurfaceVariant = DarkTextSecondary,
    outline = BentoDarkBorder,
    error = IgRed
)

private val LightColorScheme = lightColorScheme(
    primary = BentoPrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = BentoBlue,
    onPrimaryContainer = BentoBlueText,
    secondary = IgPink,
    onSecondary = Color.White,
    secondaryContainer = BentoPurple,
    onSecondaryContainer = BentoPurpleText,
    tertiary = IgOrange,
    background = BentoBgLight,
    onBackground = LightTextPrimary,
    surface = BentoSurfaceLight,
    onSurface = LightTextPrimary,
    surfaceVariant = BentoNeutral,
    onSurfaceVariant = LightTextSecondary,
    outline = Color(0xFFC4C6D0),
    error = IgRed
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
