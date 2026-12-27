package com.aicamerapro.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val OledBlack = Color(0xFF000000)
val OledSurface = Color(0xFF121212)
val OledCard = Color(0xFF161616)
val OledBorder = Color(0xFF262626)
val PureWhite = Color(0xFFFFFFFF)
val MutedGray = Color(0xFFA3A3A3)
val AmberGold = Color(0xFFFACC15)
val ErrorRed = Color(0xFFEF4444)

private val OledColorScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = OledBlack,
    secondary = PureWhite,
    onSecondary = OledBlack,
    background = OledBlack,
    onBackground = PureWhite,
    surface = OledSurface,
    onSurface = PureWhite,
    surfaceVariant = OledCard,
    onSurfaceVariant = MutedGray,
    error = ErrorRed,
    onError = PureWhite
)

@Composable
fun AICameraProTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OledColorScheme,
        content = content
    )
}
