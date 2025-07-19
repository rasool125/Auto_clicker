package com.example.autoclicker.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.autoclicker.Commons.Domain.Utils.ACTION_SHOW_FLOATING_VIEWS

private val DarkColorScheme = darkColorScheme(
    primary = primaryColor,
    secondary = secondaryDark,
    tertiary = Pink80,
    background = backgroundDark,
    onBackground = secondaryDark,
    onPrimary = primaryTextDark,
    onSecondary = secondaryTextDark,
    onSurface = primaryTextDark,


)

private val LightColorScheme = lightColorScheme(
    primary = primaryColor,
    secondary = secondaryLight,
    tertiary = Pink40,

    background = backgroundLight,
    onBackground = secondaryLight,
    onPrimary = primaryTextLight,
    onSecondary = secondaryTextLight,
    onSurface = primaryTextLight,
)

@Composable
fun AutoClickerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
