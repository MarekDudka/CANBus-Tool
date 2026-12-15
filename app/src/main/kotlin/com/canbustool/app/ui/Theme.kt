package com.canbustool.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.prefs.Preferences

/**
 * Two flat, Fluent/WPF-style palettes (hairline borders, 4 dp corners, one blue/cyan accent) with
 * a soft accent glow on primary actions and status lights. Dark is the default.
 */
private val DarkColors = darkColorScheme(
    primary = Color(0xFF22D3EE),
    onPrimary = Color(0xFF00131A),
    primaryContainer = Color(0xFF0B3A46),
    onPrimaryContainer = Color(0xFFA5F3FC),
    secondary = Color(0xFF3DFFB0),
    onSecondary = Color(0xFF00201A),
    background = Color(0xFF0A0E14),
    onBackground = Color(0xFFEAF2F9),
    surface = Color(0xFF0F1620),
    onSurface = Color(0xFFEAF2F9),
    surfaceVariant = Color(0xFF16212E),
    onSurfaceVariant = Color(0xFFA9BCCD),
    surfaceContainerHighest = Color(0xFF1B2938),
    outline = Color(0xFF2E4256),
    outlineVariant = Color(0xFF1F2E3E),
    error = Color(0xFFFF5C7A),
    onError = Color(0xFF2A0008),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF0A6CD6),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E8FB),
    onPrimaryContainer = Color(0xFF062B52),
    secondary = Color(0xFF0B8F6A),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF1F4F8),
    onBackground = Color(0xFF1B2430),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B2430),
    surfaceVariant = Color(0xFFE8EEF5),
    onSurfaceVariant = Color(0xFF55657A),
    surfaceContainerHighest = Color(0xFFDDE5EE),
    outline = Color(0xFFB8C4D2),
    outlineVariant = Color(0xFFD9E1EA),
    error = Color(0xFFC42B4B),
    onError = Color(0xFFFFFFFF),
)

private val CornerRadius = 4.dp
private val ControlShape = RoundedCornerShape(CornerRadius)

private val CanBusShapes = Shapes(
    extraSmall = ControlShape,
    small = ControlShape,
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
)

/**
 * Skia renders text with grayscale anti-aliasing and no hinting, which makes light, thin glyphs
 * on a dark background look soft. Medium weight (instead of Normal) restores crisp stems.
 */
private fun TextStyle.crisp() = if (fontWeight == null || fontWeight == FontWeight.Normal) copy(fontWeight = FontWeight.Medium) else this

private val Base = Typography()
private val CanBusTypography = Typography(
    bodyLarge = Base.bodyLarge.crisp(),
    bodyMedium = Base.bodyMedium.crisp(),
    bodySmall = Base.bodySmall.crisp(),
    labelLarge = Base.labelLarge.crisp(),
    labelMedium = Base.labelMedium.crisp(),
    labelSmall = Base.labelSmall.crisp(),
    titleMedium = Base.titleMedium.crisp(),
    titleSmall = Base.titleSmall.crisp(),
)

@Composable
fun CanBusTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors: ColorScheme = if (dark) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, shapes = CanBusShapes, typography = CanBusTypography) {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}

/** Remembers the chosen theme between runs; any storage failure just falls back to dark. */
object ThemePreference {
    private const val KEY = "dark"
    private val prefs get() = Preferences.userRoot().node("canbus-tool")

    fun loadDark(): Boolean = try {
        prefs.getBoolean(KEY, true)
    } catch (e: Exception) {
        true
    }

    fun saveDark(dark: Boolean) {
        try {
            prefs.putBoolean(KEY, dark)
            prefs.flush()
        } catch (e: Exception) {
            // Preferences unavailable; the choice simply won't persist.
        }
    }
}

/** A soft coloured halo behind the element; weaker on the light theme where glow reads as grime. */
@Composable
fun Modifier.glow(color: Color, radius: Dp = 10.dp, shape: Shape = ControlShape): Modifier {
    val strength = if (MaterialTheme.colorScheme.background.luminanceIsDark()) 0.75f else 0.35f
    val tint = color.copy(alpha = strength)
    return shadow(radius, shape, clip = false, ambientColor = tint, spotColor = tint)
}

private fun Color.luminanceIsDark(): Boolean = (red * 0.299f + green * 0.587f + blue * 0.114f) < 0.5f

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val base = if (enabled) modifier.glow(MaterialTheme.colorScheme.primary, 8.dp) else modifier
    androidx.compose.material3.Button(
        onClick = onClick,
        modifier = base,
        enabled = enabled,
        shape = ControlShape,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        content = content,
    )
}

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    androidx.compose.material3.OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = ControlShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        colors = ButtonDefaults.outlinedButtonColors(),
        content = content,
    )
}

@Composable
fun TextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    androidx.compose.material3.TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = ControlShape,
        content = content,
    )
}
