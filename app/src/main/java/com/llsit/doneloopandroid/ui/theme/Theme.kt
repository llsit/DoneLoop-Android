package com.llsit.doneloopandroid.ui.theme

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

private val LightColorScheme = lightColorScheme(
    primary = Amber,
    onPrimary = AmberDark,
    primaryContainer = AmberXLight,
    onPrimaryContainer = AmberDark,

    secondary = DarkSurface,
    onSecondary = Cream,
    secondaryContainer = CreamCard,
    onSecondaryContainer = TextPrimary,

    tertiary = AmberMid,
    onTertiary = AmberDark,

    background = Cream,
    onBackground = TextPrimary,

    surface = CreamCard,
    onSurface = TextPrimary,
    surfaceVariant = CreamCard,
    onSurfaceVariant = TextSecondary,

    outline = CreamBorder,
    outlineVariant = CreamBorder,

    error = ErrorRed,
    onError = Cream,
    errorContainer = ErrorRedFill,
    onErrorContainer = ErrorRedText,
)

private val DarkColorScheme = darkColorScheme(
    primary = Amber,
    onPrimary = AmberDark,
    primaryContainer = Color(0xFF3A2E00),
    onPrimaryContainer = AmberLight,

    secondary = CreamCard,
    onSecondary = TextPrimary,
    secondaryContainer = CreamCardDark,
    onSecondaryContainer = TextPrimaryDark,

    tertiary = AmberMid,
    onTertiary = AmberDark,

    background = CreamDark,
    onBackground = TextPrimaryDark,

    surface = CreamCardDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = CreamCardDark,
    onSurfaceVariant = TextSecondaryDark,

    outline = CreamBorderDark,
    outlineVariant = CreamBorderDark,

    error = ErrorRed,
    onError = Cream,
    errorContainer = Color(0xFF4A1A1A),
    onErrorContainer = ErrorRedFill,
)

@Composable
fun DoneLoopAndroidTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,   // disable dynamic — we own the palette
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
        typography = DoneLoopTypography,
        content = content
    )
}