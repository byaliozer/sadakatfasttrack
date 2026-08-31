package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView

private val DarkColorScheme = darkColorScheme(
    primary = BoldPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = BoldPurpleCard,
    onPrimaryContainer = BoldPurpleDarkText,
    secondary = BoldBlueDarkText,
    onSecondary = Color.White,
    secondaryContainer = BoldBlueCard,
    background = BoldBgLight,
    surface = BoldSurfaceWhite,
    onBackground = BoldTextDark,
    onSurface = BoldTextDark
)

private val LightColorScheme = lightColorScheme(
    primary = BoldPurplePrimary,
    onPrimary = Color.White,
    primaryContainer = BoldPurpleCard,
    onPrimaryContainer = BoldPurpleDarkText,
    secondary = BoldBlueDarkText,
    onSecondary = Color.White,
    secondaryContainer = BoldBlueCard,
    onSecondaryContainer = BoldBlueDarkText,
    tertiary = BoldPurplePrimary,
    background = BoldBgLight,
    surface = BoldSurfaceWhite,
    onBackground = BoldTextDark,
    onSurface = BoldTextDark,
    surfaceVariant = Color(0xFFF4EFF4),
    outline = BoldBorderColor
)

@Composable
fun PlazaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
