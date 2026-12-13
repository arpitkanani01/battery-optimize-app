package com.example.batterycoach.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * "Kiln" palette (see docs/DESIGN.md section 2).
 * Ember = cost, moss = healthy, ochre = warning, plum = data series.
 */
data class KilnColors(
    val paper: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val ink: Color,
    val inkMuted: Color,
    val line: Color,
    val ember: Color,
    val ochre: Color,
    val moss: Color,
    val plum: Color,
    val isDark: Boolean,
)

private val Paper = KilnColors(
    paper = Color(0xFFF2EBDD),
    surface = Color(0xFFFBF7EF),
    surfaceHigh = Color(0xFFEAE1CF),
    ink = Color(0xFF1F1B16),
    inkMuted = Color(0xFF6B6257),
    line = Color(0xFFD9CFBD),
    ember = Color(0xFFD8532E),
    ochre = Color(0xFFC98A1B),
    moss = Color(0xFF4F7A52),
    plum = Color(0xFF5B4A74),
    isDark = false,
)

private val KilnAtNight = KilnColors(
    paper = Color(0xFF14120F),
    surface = Color(0xFF1E1B17),
    surfaceHigh = Color(0xFF2A251F),
    ink = Color(0xFFF2EBDD),
    inkMuted = Color(0xFFA39A8A),
    line = Color(0xFF3A342C),
    ember = Color(0xFFF07A52),
    ochre = Color(0xFFE7B04E),
    moss = Color(0xFF8DB38A),
    plum = Color(0xFFB9A6D6),
    isDark = true,
)

val LocalKiln = staticCompositionLocalOf { Paper }

/** Serif for titles, monospace for every number (design section 3). */
object KilnType {
    val Serif: FontFamily = FontFamily.Serif
    val Mono: FontFamily = FontFamily.Monospace

    val Display = TextStyle(fontFamily = Mono, fontSize = 64.sp, fontWeight = FontWeight.Medium)
    val Title = TextStyle(fontFamily = Serif, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
    val Section = TextStyle(fontFamily = Serif, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    val Body = TextStyle(fontSize = 16.sp)
    val Caption = TextStyle(fontSize = 13.sp)
    val Figure = TextStyle(fontFamily = Mono, fontSize = 15.sp, fontWeight = FontWeight.Medium)
}

@Composable
fun BatteryCoachTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val kiln = if (dark) KilnAtNight else Paper

    val scheme = if (dark) {
        darkColorScheme(
            background = kiln.paper, surface = kiln.surface, onSurface = kiln.ink,
            primary = kiln.ink, onPrimary = kiln.paper, outline = kiln.line,
        )
    } else {
        lightColorScheme(
            background = kiln.paper, surface = kiln.surface, onSurface = kiln.ink,
            primary = kiln.ink, onPrimary = kiln.surface, outline = kiln.line,
        )
    }

    CompositionLocalProvider(LocalKiln provides kiln) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

/** Shorthand: `Kiln.ember` inside any composable. */
object Kiln {
    val colors: KilnColors
        @Composable get() = LocalKiln.current
}
