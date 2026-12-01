package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val CourtFuelDarkColorScheme = darkColorScheme(
    primary = OpticLime,
    onPrimary = OnOpticLime,
    primaryContainer = OpticLimeDim,
    onPrimaryContainer = OpticLime,
    secondary = HydrationCyan,
    onSecondary = OnOpticLime,
    secondaryContainer = HydrationCyanDim,
    onSecondaryContainer = HydrationCyan,
    tertiary = CortisolAmber,
    onTertiary = OnOpticLime,
    tertiaryContainer = CortisolAmberDim,
    onTertiaryContainer = CortisolAmber,
    error = CrimsonAlert,
    onError = TextPrimary,
    errorContainer = CrimsonAlertDim,
    onErrorContainer = CrimsonAlert,
    background = ObsidianCanvas,
    onBackground = TextPrimary,
    surface = GlassCard,
    onSurface = TextPrimary,
    surfaceVariant = GlassCardElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorderStrong,
    outlineVariant = GlassBorder
)

private val CourtFuelShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CourtFuelProTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = CourtFuelDarkColorScheme,
        typography = CourtFuelTypography,
        shapes = CourtFuelShapes,
        content = content
    )
}
