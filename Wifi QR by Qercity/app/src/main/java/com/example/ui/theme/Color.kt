package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.pow

// Default obsidian black, vivid yellow accent, and crisp white text.
val ObsidianBackground = Color(0xFF070709)
val SurfaceRaised = Color(0xFF17171D)
val SurfaceRaisedTop = Color(0xFF1F1F28)
val SurfaceRaisedBottom = Color(0xFF131318)
val SurfaceWell = Color(0xFF0E0E13)
val SurfaceWellHighlight = Color(0xFF1C1C24)
val SoftHighlightStroke = Color(0x1FFFFFFF)
val SoftBorderStroke = Color(0x12FFFFFF)
val SoftOuterShadow = Color(0xB8000000)

val DefaultAccentColor = Color(0xFFFFD600)
val PrimaryTextWhite = Color(0xFFFFFFFF)
val SecondaryTextGray = Color(0xFFA7A7B5)
val MutedTextGray = Color(0xFF7B7B89)
val DarkInk = Color(0xFF111114)
val ErrorCoral = Color(0xFFFF6E6E)
val SuccessMint = Color(0xFF69F0AE)
val DonateHeartRose = Color(0xFFFF5C8A)

/**
 * Computes WCAG 2.1 relative luminance for an sRGB color in [0.0, 1.0].
 */
fun relativeLuminance(color: Color): Double {
    fun linearize(channel: Float): Double {
        val c = channel.toDouble().coerceIn(0.0, 1.0)
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    val r = linearize(color.red)
    val g = linearize(color.green)
    val b = linearize(color.blue)
    return 0.2126 * r + 0.7152 * g + 0.0722 * b
}

/**
 * Computes WCAG contrast ratio between two colors (always >= 1.0).
 */
fun contrastRatio(first: Color, second: Color): Double {
    val l1 = relativeLuminance(first)
    val l2 = relativeLuminance(second)
    val lighter = maxOf(l1, l2)
    val darker = minOf(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
}

/**
 * Chooses crisp dark ink or pure white so text and icons always stay readable
 * on any user-chosen accent color.
 */
fun contrastInkFor(background: Color): Color {
    val darkContrast = contrastRatio(background, DarkInk)
    val whiteContrast = contrastRatio(background, PrimaryTextWhite)
    return if (darkContrast >= whiteContrast) DarkInk else PrimaryTextWhite
}

/**
 * Ensures an accent used for text/icons directly on the obsidian dark background
 * stays legible even if the user picks a very dark color on the wheel.
 */
fun readableAccentOnDark(
    accent: Color,
    darkSurface: Color = SurfaceRaised,
    minContrast: Double = 4.2,
): Color {
    if (contrastRatio(accent, darkSurface) >= minContrast) return accent
    // Blend gently toward white until readable on the dark surface.
    var factor = 0.15f
    while (factor <= 0.9f) {
        val candidate = Color(
            red = accent.red + (1f - accent.red) * factor,
            green = accent.green + (1f - accent.green) * factor,
            blue = accent.blue + (1f - accent.blue) * factor,
            alpha = 1f,
        )
        if (contrastRatio(candidate, darkSurface) >= minContrast) return candidate
        factor += 0.1f
    }
    return PrimaryTextWhite
}

/**
 * Shifts a color slightly brighter for top-left specular highlights.
 */
fun lightenColor(color: Color, amount: Float): Color {
    val f = amount.coerceIn(0f, 1f)
    return Color(
        red = color.red + (1f - color.red) * f,
        green = color.green + (1f - color.green) * f,
        blue = color.blue + (1f - color.blue) * f,
        alpha = color.alpha,
    )
}

/**
 * Shifts a color slightly darker for bottom-right depth shading.
 */
fun darkenColor(color: Color, amount: Float): Color {
    val f = 1f - amount.coerceIn(0f, 1f)
    return Color(
        red = color.red * f,
        green = color.green * f,
        blue = color.blue * f,
        alpha = color.alpha,
    )
}

/**
 * Formats an opaque color as uppercase `#RRGGBB`.
 */
fun colorToHex(color: Color): String {
    val rgb = color.toArgb() and 0xFFFFFF
    return String.format("#%06X", rgb)
}
