package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BillCollectLightColors = lightColorScheme(
    primary = NavyDeep,
    onPrimary = SurfaceWhite,
    primaryContainer = IceContainer,
    onPrimaryContainer = NavyDeep,
    secondary = SkyBlue,
    onSecondary = SurfaceWhite,
    secondaryContainer = IceSoft,
    onSecondaryContainer = NavyMid,
    tertiary = RoyalBlue,
    onTertiary = SurfaceWhite,
    background = AppBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = IceSoft,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    outlineVariant = CardBorder,
    error = WarningRose,
    onError = SurfaceWhite,
    errorContainer = WarningContainer,
    onErrorContainer = WarningRose
)

val BillCollectShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun BillCollectTheme(
    content: @Composable () -> Unit
) {
    // Deliberately keeps the signature Dark Blue, White & Light Blue corporate fintech look
    MaterialTheme(
        colorScheme = BillCollectLightColors,
        typography = BillCollectTypography,
        shapes = BillCollectShapes,
        content = content
    )
}
