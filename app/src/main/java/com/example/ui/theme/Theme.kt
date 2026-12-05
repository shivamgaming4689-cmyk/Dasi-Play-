package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DesiPlayLightColorScheme = lightColorScheme(
    primary = MarigoldPrimary,
    onPrimary = Color.White,
    primaryContainer = MarigoldContainer,
    onPrimaryContainer = OnMarigoldContainer,
    secondary = PeacockSecondary,
    onSecondary = Color.White,
    secondaryContainer = PeacockContainer,
    onSecondaryContainer = OnPeacockContainer,
    tertiary = TurmericGold,
    onTertiary = CocoaInk,
    tertiaryContainer = TurmericContainer,
    onTertiaryContainer = OnTurmericContainer,
    background = VillageIvory,
    onBackground = CocoaInk,
    surface = VillageSurfaceCard,
    onSurface = CocoaInk,
    surfaceVariant = VillageSandWarm,
    onSurfaceVariant = CocoaMuted,
    outline = VillageOutline,
    outlineVariant = VillageSandWarm
)

private val DesiPlayDarkColorScheme = darkColorScheme(
    primary = MarigoldLight,
    onPrimary = OnMarigoldContainer,
    primaryContainer = Color(0xFF702400),
    onPrimaryContainer = MarigoldContainer,
    secondary = Color(0xFF4CDAD1),
    onSecondary = OnPeacockContainer,
    secondaryContainer = Color(0xFF00504C),
    onSecondaryContainer = PeacockContainer,
    tertiary = TurmericBright,
    onTertiary = OnTurmericContainer,
    tertiaryContainer = Color(0xFF5D3E00),
    onTertiaryContainer = TurmericContainer,
    background = LanternNightBg,
    onBackground = LanternIvoryText,
    surface = LanternSurface,
    onSurface = LanternIvoryText,
    surfaceVariant = LanternSurfaceHigh,
    onSurfaceVariant = LanternMutedText,
    outline = LanternOutline,
    outlineVariant = LanternSurfaceHigh
)

val DesiPlayShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun DesiPlayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DesiPlayDarkColorScheme else DesiPlayLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DesiPlayTypography,
        shapes = DesiPlayShapes,
        content = content
    )
}
