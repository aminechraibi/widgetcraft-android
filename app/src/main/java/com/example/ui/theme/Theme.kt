package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.preferences.AppThemeMode

private val WidgetCraftLightColorScheme = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = StudioSurface,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = CoralAccent,
    onSecondary = StudioSurface,
    secondaryContainer = CoralContainer,
    onSecondaryContainer = OnCoralContainer,
    tertiary = MintSuccess,
    onTertiary = StudioSurface,
    tertiaryContainer = MintContainer,
    onTertiaryContainer = OnMintContainer,
    background = StudioCanvas,
    onBackground = InkPrimary,
    surface = StudioSurface,
    onSurface = InkPrimary,
    surfaceVariant = StudioSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = StudioSurface,
    surfaceContainerLow = StudioSurfaceElevated,
    surfaceContainer = StudioSurfaceVariant,
    surfaceContainerHigh = ColorTokens.ContainerHigh,
    surfaceContainerHighest = ColorTokens.ContainerHighest,
    outline = HairlineStrong,
    outlineVariant = HairlineBorder,
    error = ErrorRed,
    onError = StudioSurface,
    errorContainer = ErrorContainer,
    onErrorContainer = InkPrimary
)

private val WidgetCraftDarkColorScheme = darkColorScheme(
    primary = DarkCobaltPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkCobaltContainer,
    onPrimaryContainer = DarkOnCobaltContainer,
    secondary = DarkCoralAccent,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkCoralContainer,
    onSecondaryContainer = DarkOnCoralContainer,
    tertiary = DarkMintSuccess,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkMintContainer,
    onTertiaryContainer = DarkOnMintContainer,
    background = DarkCanvas,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    surfaceContainerLowest = DarkCanvas,
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = DarkSurfaceHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkCanvas,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkInkPrimary
)

private object ColorTokens {
    val ContainerHigh = androidx.compose.ui.graphics.Color(0xFFE5ECF5)
    val ContainerHighest = androidx.compose.ui.graphics.Color(0xFFDBE4F0)
}

val WidgetCraftShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun WidgetCraftTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (useDarkTheme) WidgetCraftDarkColorScheme else WidgetCraftLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !useDarkTheme
            controller.isAppearanceLightNavigationBars = !useDarkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = WidgetCraftTypography,
        shapes = WidgetCraftShapes,
        content = content
    )
}
