package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ArenaDarkColorScheme = darkColorScheme(
    primary = BlazeOrange,
    onPrimary = Color(0xFF1A0900),
    primaryContainer = BlazeOrangeContainer,
    onPrimaryContainer = Color(0xFFFFD8C4),
    secondary = TrophyGold,
    onSecondary = Color(0xFF241A00),
    secondaryContainer = TrophyGoldContainer,
    onSecondaryContainer = Color(0xFFFFE59E),
    tertiary = EmeraldNeon,
    onTertiary = Color(0xFF002116),
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = Color(0xFFA8FFE0),
    background = ArenaObsidian,
    onBackground = TextPrimary,
    surface = ArenaSurface,
    onSurface = TextPrimary,
    surfaceVariant = ArenaSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ArenaObsidian,
    surfaceContainerLow = ArenaSurface,
    surfaceContainer = ArenaSurfaceElevated,
    surfaceContainerHigh = ArenaSurfaceHighest,
    outline = ArenaOutline,
    outlineVariant = Color(0xFF232B3A),
    error = CrimsonAlert,
    onError = Color(0xFF2B0007),
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFFFFC7D0)
)

val ArenaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RakinTourTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ArenaDarkColorScheme,
        typography = RakinTourTypography,
        shapes = ArenaShapes,
        content = content
    )
}
