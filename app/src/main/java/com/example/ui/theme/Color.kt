package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Royal Blue brand palette from Qurick web portal
val RoyalDark = Color(0xFF142864)
val RoyalMid = Color(0xFF1E3B8B)
val RoyalLight = Color(0xFF294EB5)
val RoyalSoft = Color(0xFFEFF4FF)
val RoyalBorder = Color(0xFFC7D7FE)

val RoyalGradientBrush: Brush
    get() = Brush.linearGradient(listOf(RoyalDark, RoyalMid, RoyalLight))

// Light theme surfaces
val LightBackground = Color(0xFFF9FAFC)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF1F5F9)
val LightOutline = Color(0xFFE2E8F0)
val LightOutlineStrong = Color(0xFFCBD5E1)
val LightOnSurface = Color(0xFF0F172A)
val LightOnSurfaceVariant = Color(0xFF64748B)
val LightOnSurfaceMuted = Color(0xFF94A3B8)

// Dark theme surfaces
val DarkBackground = Color(0xFF0B1221)
val DarkSurface = Color(0xFF131E35)
val DarkSurfaceVariant = Color(0xFF1A2742)
val DarkOutline = Color(0xFF243352)
val DarkOnSurface = Color(0xFFF1F5F9)
val DarkOnSurfaceVariant = Color(0xFF94A3B8)

// Semantic accents matching the web portal
val AmberPrimary = Color(0xFFF59E0B)
val AmberLight = Color(0xFFFBBF24)
val AmberSoft = Color(0xFFFEF3C7)
val AmberText = Color(0xFF92400E)
val AmberDarkContainer = Color(0xFF3B2806)

val OrangeAccent = Color(0xFFF97316)
val OrangeSoft = Color(0xFFFFF7ED)
val OrangeBorder = Color(0xFFFED7AA)
val OrangeText = Color(0xFFEA580C)
val OrangeDeep = Color(0xFFC2410C)

val EmeraldAccent = Color(0xFF059669)
val EmeraldSoft = Color(0xFFECFDF5)
val EmeraldBorder = Color(0xFFA7F3D0)
val EmeraldText = Color(0xFF047857)
val EmeraldDarkContainer = Color(0xFF063A2A)

val CyanAccent = Color(0xFF0891B2)
val CyanSoft = Color(0xFFECFEFF)
val CyanBorder = Color(0xFFA5F3FC)
val CyanText = Color(0xFF0E7490)
val CyanDarkContainer = Color(0xFF0B323D)

val IndigoAccent = Color(0xFF4338CA)
val IndigoSoft = Color(0xFFEEF2FF)
val IndigoBorder = Color(0xFFC7D2FE)
val IndigoText = Color(0xFF3730A3)
val IndigoDarkContainer = Color(0xFF1E1B4B)

val RoseAccent = Color(0xFFE11D48)
val RoseSoft = Color(0xFFFFF1F2)
val RoseBorder = Color(0xFFFECDD3)
val RoseText = Color(0xFFBE123C)
val RoseDarkContainer = Color(0xFF421220)

val SlateDarkPill = Color(0xFF0F172A)

// Reader theme colors
data class ReaderPalette(
    val background: Color,
    val headerBackground: Color,
    val headerBorder: Color,
    val metaBackground: Color,
    val metaText: Color,
    val bodyText: Color,
    val headingText: Color
)

val LightReaderPalette = ReaderPalette(
    background = Color(0xFFFFFFFF),
    headerBackground = Color(0xFFFFFFFF),
    headerBorder = Color(0xFFE2E8F0),
    metaBackground = Color(0xFFF1F5F9),
    metaText = Color(0xFF475569),
    bodyText = Color(0xFF1E293B),
    headingText = Color(0xFF142864)
)

val SepiaReaderPalette = ReaderPalette(
    background = Color(0xFFFBF4E4),
    headerBackground = Color(0xFFF3E9D2),
    headerBorder = Color(0xFFE2D1B3),
    metaBackground = Color(0xFFF2E6CC),
    metaText = Color(0xFF5C4738),
    bodyText = Color(0xFF3B2F2F),
    headingText = Color(0xFF4E342E)
)

val DarkReaderPalette = ReaderPalette(
    background = Color(0xFF0F172A),
    headerBackground = Color(0xFF0B1221),
    headerBorder = Color(0xFF1E293B),
    metaBackground = Color(0xFF1E293B),
    metaText = Color(0xFF94A3B8),
    bodyText = Color(0xFFE2E8F0),
    headingText = Color(0xFF93C5FD)
)
