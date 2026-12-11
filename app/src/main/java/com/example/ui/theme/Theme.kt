package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MedicareLightColorScheme = lightColorScheme(
    primary = PrimaryNavy,
    onPrimary = Color.White,
    primaryContainer = NavySurface,
    onPrimaryContainer = PrimaryNavy,
    secondary = PrimaryTeal,
    onSecondary = Color.White,
    secondaryContainer = LightTeal,
    onSecondaryContainer = PrimaryNavy,
    tertiary = PrimaryTeal,
    onTertiary = Color.White,
    tertiaryContainer = LightTeal,
    onTertiaryContainer = PrimaryText,
    background = AppBackground,
    onBackground = PrimaryText,
    surface = CardBackground,
    onSurface = PrimaryText,
    surfaceVariant = AppBackground,
    onSurfaceVariant = SecondaryText,
    outline = BorderColor,
    outlineVariant = BorderColor,
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerContainer,
    onErrorContainer = DangerRed
)

val MedicareShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MedicareAiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MedicareLightColorScheme,
        typography = MedicareTypography,
        shapes = MedicareShapes,
        content = content
    )
}
