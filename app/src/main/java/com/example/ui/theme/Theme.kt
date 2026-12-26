package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val IslaDarkColorScheme = darkColorScheme(
    primary = SapphirePrimary,
    onPrimary = Color(0xFF04132B),
    primaryContainer = SapphireContainer,
    onPrimaryContainer = Color(0xFFD6E6FF),
    secondary = AuroraCyan,
    onSecondary = Color(0xFF002029),
    secondaryContainer = Color(0xFF0B2B38),
    onSecondaryContainer = Color(0xFFC2F3FF),
    tertiary = EmeraldPulse,
    onTertiary = Color(0xFF032117),
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = Color(0xFFB5F7DC),
    error = CoralAlert,
    onError = Color(0xFF2D040E),
    errorContainer = CoralContainer,
    onErrorContainer = Color(0xFFFFD9E0),
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianPill,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianElevated,
    surfaceContainerHighest = Color(0xFF242836),
    outline = SpecularBorder,
    outlineVariant = SubtleDivider
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun IslaDinamicaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IslaDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
