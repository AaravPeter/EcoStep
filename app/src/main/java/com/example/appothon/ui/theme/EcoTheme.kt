package com.example.appothon.ui.theme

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

val DeepForestGreen = Color(0xFF1B4D3E)
val FreshLeafGreen = Color(0xFF2E7D32)
val MintGreen = Color(0xFFC8E6C9)
val SunlightGold = Color(0xFFFBC02D)
val OceanTeal = Color(0xFF00897B)
val LightBg = Color(0xFFF3F7F4)
val SurfaceWhite = Color(0xFFFFFFFF)
val TextDark = Color(0xFF1C2B22)

val DarkBg = Color(0xFF101914)
val DarkSurface = Color(0xFF1A2820)
val DarkText = Color(0xFFE2EFE7)

private val DarkColorScheme = darkColorScheme(
    primary = FreshLeafGreen,
    onPrimary = Color.White,
    secondary = OceanTeal,
    onSecondary = Color.White,
    tertiary = SunlightGold,
    background = DarkBg,
    surface = DarkSurface,
    onBackground = DarkText,
    onSurface = DarkText
)

private val LightColorScheme = lightColorScheme(
    primary = DeepForestGreen,
    onPrimary = Color.White,
    secondary = FreshLeafGreen,
    onSecondary = Color.White,
    tertiary = SunlightGold,
    background = LightBg,
    surface = SurfaceWhite,
    onBackground = TextDark,
    onSurface = TextDark
)

@Composable
fun EcoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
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
        content = content
    )
}
