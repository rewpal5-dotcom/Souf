package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SamvadaLightColorScheme = lightColorScheme(
    primary = SamvadaYellow,
    onPrimary = SamvadaInk,
    primaryContainer = SamvadaYellowDeep,
    onPrimaryContainer = SamvadaInk,
    secondary = SamvadaInk,
    onSecondary = SamvadaPureWhite,
    secondaryContainer = SamvadaCardGray,
    onSecondaryContainer = SamvadaInk,
    tertiary = SamvadaBadgeOrange,
    onTertiary = SamvadaPureWhite,
    background = SamvadaPureWhite,
    onBackground = SamvadaInk,
    surface = SamvadaPureWhite,
    onSurface = SamvadaInk,
    surfaceVariant = SamvadaSoftGray,
    onSurfaceVariant = SamvadaMutedText,
    outline = SamvadaChipBorder,
    outlineVariant = SamvadaDivider,
    error = SamvadaDangerRed,
    onError = SamvadaPureWhite
)

val SamvadaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SamvadaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SamvadaLightColorScheme,
        typography = AppTypography,
        shapes = SamvadaShapes,
        content = content
    )
}
