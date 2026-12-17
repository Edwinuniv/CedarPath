package com.cedarpath.ui.theme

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
    primary = ForestGreenDark,
    secondary = TrailBrownDark,
    tertiary = SkyBlueDark
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    primaryContainer = ForestGreenLight,
    onPrimaryContainer = ForestGreenDeep,
    secondary = TrailBrown,
    secondaryContainer = TrailBrownLight,
    onSecondaryContainer = TrailBrownDeep,
    tertiary = SkyBlue,
    // The chosen AM / PM in the clock. Without it Material3 uses its default pink.
    tertiaryContainer = ForestGreenLight,
    onTertiaryContainer = ForestGreenDeep,
    background = Sand,
    surface = Sand,
    surfaceVariant = MossDark,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Sand,
    surfaceContainer = MossLight,
    surfaceContainerHigh = MossMedium,
    surfaceContainerHighest = MossDark
)

@Composable
fun CedarPathTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color (Android 12+) would take the colors of the phone's wallpaper.
    // It is off, so CedarPath always has its own forest colors.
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
