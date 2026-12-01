package echo.music.iad1tya.chat

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Strict black & white design tokens (greys only). */
@Immutable
class Palette(
    val background: Color,
    val surface: Color,
    val border: Color,
    val text: Color,
    val textMuted: Color,
    val accent: Color,
    val onAccent: Color
)

val LightPalette = Palette(
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFF5F5F5),
    border = Color(0xFFE2E2E2),
    text = Color(0xFF0A0A0A),
    textMuted = Color(0xFF6B6B6B),
    accent = Color(0xFF0A0A0A),
    onAccent = Color(0xFFFFFFFF)
)

val DarkPalette = Palette(
    background = Color(0xFF000000),
    surface = Color(0xFF141414),
    border = Color(0xFF2B2B2B),
    text = Color(0xFFF5F5F5),
    textMuted = Color(0xFF9B9B9B),
    accent = Color(0xFFF5F5F5),
    onAccent = Color(0xFF000000)
)

val LocalPalette = staticCompositionLocalOf { LightPalette }

@Composable
fun SelenovaTheme(content: @Composable () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val p = Palette(
        background = cs.surface,
        surface = cs.surfaceContainerHigh,
        border = cs.outlineVariant,
        text = cs.onSurface,
        textMuted = cs.onSurfaceVariant,
        accent = cs.primary,
        onAccent = cs.onPrimary
    )
    CompositionLocalProvider(LocalPalette provides p, content = content)
}
