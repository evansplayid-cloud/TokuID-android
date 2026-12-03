package com.evansstudio.tokuid.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TokuidRed = Color(0xFFE50914)

private val DarkColors = darkColorScheme(
    primary = TokuidRed,
    background = Color(0xFF0A0A0C),
    surface = Color(0xFF16161A),
    onBackground = Color.White,
    onSurface = Color.White,
    secondary = Color(0xFFA0A0AB)
)

private val LightColors = lightColorScheme(
    primary = TokuidRed,
    background = Color(0xFFF8F9FA),
    surface = Color.White,
    onBackground = Color(0xFF111115),
    onSurface = Color(0xFF111115),
    secondary = Color(0xFF686872)
)

@Composable
fun TokuTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
