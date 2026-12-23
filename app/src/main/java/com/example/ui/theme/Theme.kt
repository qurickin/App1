package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.ReaderTheme

private val QurickLightColorScheme = lightColorScheme(
    primary = RoyalMid,
    onPrimary = Color.White,
    primaryContainer = RoyalSoft,
    onPrimaryContainer = RoyalDark,
    secondary = AmberPrimary,
    onSecondary = Color(0xFF1F1600),
    secondaryContainer = AmberSoft,
    onSecondaryContainer = AmberText,
    tertiary = OrangeAccent,
    onTertiary = Color.White,
    tertiaryContainer = OrangeSoft,
    onTertiaryContainer = OrangeDeep,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineStrong,
    error = RoseAccent,
    onError = Color.White,
    errorContainer = RoseSoft,
    onErrorContainer = RoseText
)

private val QurickDarkColorScheme = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF0B1221),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = AmberLight,
    onSecondary = Color(0xFF1F1600),
    secondaryContainer = AmberDarkContainer,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = OrangeAccent,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF431E09),
    onTertiaryContainer = Color(0xFFFED7AA),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = Color(0xFF33476B),
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519),
    errorContainer = RoseDarkContainer,
    onErrorContainer = Color(0xFFFECDD3)
)

@Immutable
data class QurickSemanticColors(
    val isDark: Boolean,
    val royalStart: Color,
    val royalMid: Color,
    val royalEnd: Color,
    val emeraldBg: Color,
    val emeraldFg: Color,
    val emeraldBorder: Color,
    val cyanBg: Color,
    val cyanFg: Color,
    val cyanBorder: Color,
    val indigoBg: Color,
    val indigoFg: Color,
    val indigoBorder: Color,
    val orangeBg: Color,
    val orangeFg: Color,
    val orangeBorder: Color,
    val amberBg: Color,
    val amberFg: Color,
    val roseBg: Color,
    val roseFg: Color,
    val subtleText: Color,
    val cardBorder: Color,
    val pillInactiveBg: Color,
    val pillInactiveFg: Color,
    val pillActiveBg: Color,
    val pillActiveFg: Color
)

private val LightSemanticColors = QurickSemanticColors(
    isDark = false,
    royalStart = RoyalDark,
    royalMid = RoyalMid,
    royalEnd = RoyalLight,
    emeraldBg = EmeraldSoft,
    emeraldFg = EmeraldText,
    emeraldBorder = EmeraldBorder,
    cyanBg = CyanSoft,
    cyanFg = CyanText,
    cyanBorder = CyanBorder,
    indigoBg = IndigoSoft,
    indigoFg = IndigoText,
    indigoBorder = IndigoBorder,
    orangeBg = OrangeSoft,
    orangeFg = OrangeText,
    orangeBorder = OrangeBorder,
    amberBg = AmberSoft,
    amberFg = AmberText,
    roseBg = RoseSoft,
    roseFg = RoseText,
    subtleText = LightOnSurfaceMuted,
    cardBorder = LightOutline,
    pillInactiveBg = LightSurface,
    pillInactiveFg = Color(0xFF475569),
    pillActiveBg = SlateDarkPill,
    pillActiveFg = Color.White
)

private val DarkSemanticColors = QurickSemanticColors(
    isDark = true,
    royalStart = RoyalDark,
    royalMid = RoyalMid,
    royalEnd = RoyalLight,
    emeraldBg = EmeraldDarkContainer,
    emeraldFg = Color(0xFF6EE7B7),
    emeraldBorder = Color(0xFF065F46),
    cyanBg = CyanDarkContainer,
    cyanFg = Color(0xFF67E8F9),
    cyanBorder = Color(0xFF155E75),
    indigoBg = IndigoDarkContainer,
    indigoFg = Color(0xFFA5B4FC),
    indigoBorder = Color(0xFF312E81),
    orangeBg = Color(0xFF3A1D0D),
    orangeFg = Color(0xFFFDBA74),
    orangeBorder = Color(0xFF7C2D12),
    amberBg = AmberDarkContainer,
    amberFg = Color(0xFFFCD34D),
    roseBg = RoseDarkContainer,
    roseFg = Color(0xFFFDA4AF),
    subtleText = Color(0xFF64748B),
    cardBorder = DarkOutline,
    pillInactiveBg = DarkSurface,
    pillInactiveFg = Color(0xFFCBD5E1),
    pillActiveBg = Color(0xFF3B82F6),
    pillActiveFg = Color.White
)

val LocalQurickColors = staticCompositionLocalOf { LightSemanticColors }

val QurickShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object QurickThemeTokens {
    val colors: QurickSemanticColors
        @Composable get() = LocalQurickColors.current

    fun readerPalette(theme: ReaderTheme): ReaderPalette = when (theme) {
        ReaderTheme.LIGHT -> LightReaderPalette
        ReaderTheme.SEPIA -> SepiaReaderPalette
        ReaderTheme.DARK -> DarkReaderPalette
    }
}

@Composable
fun QurickTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) QurickDarkColorScheme else QurickLightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                // Top curved royal header is dark royal blue in both light and dark modes
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = false
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalQurickColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = QurickTypography,
            shapes = QurickShapes,
            content = content
        )
    }
}
