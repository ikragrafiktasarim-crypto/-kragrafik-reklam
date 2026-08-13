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

private val IkraLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavySecondary,
    onPrimaryContainer = Color.White,
    secondary = LogoOrange,
    onSecondary = Color.White,
    secondaryContainer = OrangeLight,
    onSecondaryContainer = LogoOrange,
    tertiary = NavyLight,
    onTertiary = Color.White,
    background = Color.White,
    onBackground = TextPrimaryLight,
    surface = Color.White,
    onSurface = TextPrimaryLight,
    surfaceVariant = OffWhiteBackground,
    onSurfaceVariant = TextSecondaryLight,
    outline = CardBorder
)

private val IkraDarkColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavySecondary,
    onPrimaryContainer = Color.White,
    secondary = LogoOrange,
    onSecondary = Color.White,
    secondaryContainer = OrangeLight,
    onSecondaryContainer = LogoOrange,
    tertiary = NavyLight,
    onTertiary = Color.White,
    background = Color.White,
    onBackground = TextPrimaryLight,
    surface = Color.White,
    onSurface = TextPrimaryLight,
    surfaceVariant = OffWhiteBackground,
    onSurfaceVariant = TextSecondaryLight,
    outline = CardBorder
)

@Composable
fun IkraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Preserve brand navy/gold theme by default
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> IkraDarkColorScheme
        else -> IkraLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    IkraTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
}
