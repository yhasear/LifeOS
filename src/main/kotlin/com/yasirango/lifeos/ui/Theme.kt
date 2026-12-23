package com.yasirango.lifeos.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class LifeOSPalette(
    val bg: Color = Color(0xFF070B1A),
    val sidebar: Color = Color(0xFF0A1024),
    val p1: Color = Color(0xFF10162F),
    val p2: Color = Color(0xFF171F42),
    val line: Color = Color(0xFF242D5A),
    val text: Color = Color(0xFFEEF0FF),
    val muted: Color = Color(0xFF8F98C4),
    val amber: Color = Color(0xFFFFB547),
    val red: Color = Color(0xFFFF6B86),
    val green: Color = Color(0xFF4ADE80),
    val primary: Color = Color(0xFF8B6BFF),
    val accent: Color = Color(0xFF2EE6D6)
)

val ThemeAccents = mapOf(
    "Violet" to (Color(0xFF8B6BFF) to Color(0xFF2EE6D6)),
    "Emerald" to (Color(0xFF22C55E) to Color(0xFF5EEAD4)),
    "Gold" to (Color(0xFFF59E0B) to Color(0xFFFDE68A)),
    "Crimson" to (Color(0xFFF43F5E) to Color(0xFFFB923C))
)

val LocalPalette = staticCompositionLocalOf { LifeOSPalette() }

@Composable
fun LifeOSTheme(themeName: String, content: @Composable () -> Unit) {
    val (vi, cy) = ThemeAccents[themeName] ?: ThemeAccents["Violet"]!!
    val palette = LifeOSPalette(primary = vi, accent = cy)
    CompositionLocalProvider(LocalPalette provides palette, content = content)
}
