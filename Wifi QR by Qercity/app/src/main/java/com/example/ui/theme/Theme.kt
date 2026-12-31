package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class SoftPalette(
    val background: Color = ObsidianBackground,
    val surfaceRaised: Color = SurfaceRaised,
    val surfaceRaisedTop: Color = SurfaceRaisedTop,
    val surfaceRaisedBottom: Color = SurfaceRaisedBottom,
    val surfaceWell: Color = SurfaceWell,
    val surfaceWellHighlight: Color = SurfaceWellHighlight,
    val accent: Color = DefaultAccentColor,
    val onAccent: Color = contrastInkFor(DefaultAccentColor),
    val accentOnDark: Color = readableAccentOnDark(DefaultAccentColor),
    val textPrimary: Color = PrimaryTextWhite,
    val textSecondary: Color = SecondaryTextGray,
    val textMuted: Color = MutedTextGray,
    val error: Color = ErrorCoral,
    val success: Color = SuccessMint,
    val donateHeart: Color = DonateHeartRose,
)

val LocalSoftPalette = staticCompositionLocalOf { SoftPalette() }

private val WifiQrShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
)

@Composable
fun WifiQrTheme(
    accentColor: Color = DefaultAccentColor,
    content: @Composable () -> Unit,
) {
    val opaqueAccent = accentColor.copy(alpha = 1f)
    val onAccent = contrastInkFor(opaqueAccent)
    val accentOnDark = readableAccentOnDark(opaqueAccent)

    val palette = SoftPalette(
        accent = opaqueAccent,
        onAccent = onAccent,
        accentOnDark = accentOnDark,
    )

    val colorScheme = darkColorScheme(
        primary = opaqueAccent,
        onPrimary = onAccent,
        primaryContainer = darkenColor(opaqueAccent, 0.55f),
        onPrimaryContainer = PrimaryTextWhite,
        secondary = accentOnDark,
        onSecondary = contrastInkFor(accentOnDark),
        background = ObsidianBackground,
        onBackground = PrimaryTextWhite,
        surface = SurfaceRaised,
        onSurface = PrimaryTextWhite,
        surfaceVariant = SurfaceWell,
        onSurfaceVariant = SecondaryTextGray,
        outline = SoftHighlightStroke,
        error = ErrorCoral,
        onError = DarkInk,
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    CompositionLocalProvider(LocalSoftPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = WifiQrTypography,
            shapes = WifiQrShapes,
            content = content,
        )
    }
}
