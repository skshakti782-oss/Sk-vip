package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SkVipColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = SoftBlueSurface,
    onPrimaryContainer = DeepSapphire,
    secondary = NeonCyan,
    onSecondary = DeepSapphire,
    secondaryContainer = BigBadgeSoft,
    onSecondaryContainer = RoyalCobalt,
    tertiary = WingoViolet,
    onTertiary = PureWhite,
    tertiaryContainer = WingoVioletSoft,
    onTertiaryContainer = DeepSapphire,
    background = IceCanvas,
    onBackground = InkNavy,
    surface = PureWhite,
    onSurface = InkNavy,
    surfaceVariant = SoftBlueSurface,
    onSurfaceVariant = SlateText,
    outline = HairlineBlue,
    outlineVariant = MutedBlueBorder,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorRed
)

val SkVipShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SkVipTheme(
    content: @Composable () -> Unit
) {
    // Dedicated premium white & neon blue theme aligned with SK VIP AI PANEL branding.
    MaterialTheme(
        colorScheme = SkVipColorScheme,
        typography = SkVipTypography,
        shapes = SkVipShapes,
        content = content
    )
}
