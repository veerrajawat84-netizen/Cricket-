package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CricketColorScheme = darkColorScheme(
    primary = StadiumGold,
    onPrimary = TurfDeep,
    primaryContainer = TurfElevated,
    onPrimaryContainer = StadiumGoldBright,
    secondary = EmeraldLive,
    onSecondary = TurfDeep,
    secondaryContainer = TurfSurface,
    onSecondaryContainer = PureWhite,
    tertiary = CricketCrimson,
    onTertiary = PureWhite,
    background = TurfDeep,
    onBackground = PureWhite,
    surface = TurfMid,
    onSurface = PureWhite,
    surfaceVariant = TurfSurface,
    onSurfaceVariant = MistText,
    outline = TurfBorder,
    outlineVariant = TurfElevated,
    error = CricketCrimson,
    onError = PureWhite
)

private val CricketShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RealCricketTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CricketColorScheme,
        typography = CricketTypography,
        shapes = CricketShapes,
        content = content
    )
}
