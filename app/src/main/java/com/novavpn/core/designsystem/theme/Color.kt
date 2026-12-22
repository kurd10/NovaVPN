package com.novavpn.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Placeholder brand palette until the final visual identity is decided (plan §11).
private val Blue10 = Color(0xFF001B3F)
private val Blue40 = Color(0xFF0D4A8F)
private val Blue80 = Color(0xFFA9C7FF)
private val Blue90 = Color(0xFFD6E3FF)
private val Teal10 = Color(0xFF002020)
private val Teal30 = Color(0xFF005052)
private val Teal40 = Color(0xFF00696B)
private val Teal80 = Color(0xFF80D5D6)
private val Teal90 = Color(0xFF9CF1F1)
private val Slate10 = Color(0xFF0B343E)
private val Slate30 = Color(0xFF274C57)
private val Slate40 = Color(0xFF3E6470)
private val Slate80 = Color(0xFFA6CDDB)
private val Slate90 = Color(0xFFC1E9F7)

internal val NovaLightColorScheme = lightColorScheme(
    primary = Blue40,
    onPrimary = Color.White,
    primaryContainer = Blue90,
    onPrimaryContainer = Blue10,
    secondary = Slate40,
    onSecondary = Color.White,
    secondaryContainer = Slate90,
    onSecondaryContainer = Slate10,
    tertiary = Teal40,
    onTertiary = Color.White,
    tertiaryContainer = Teal90,
    onTertiaryContainer = Teal10,
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF8FAFD),
    onBackground = Color(0xFF171C22),
    surface = Color(0xFFF8FAFD),
    onSurface = Color(0xFF171C22),
    surfaceVariant = Color(0xFFDFE3EB),
    onSurfaceVariant = Color(0xFF43474E),
    outline = Color(0xFF73777F),
    outlineVariant = Color(0xFFC3C7CF),
    inverseSurface = Color(0xFF2C3137),
    inverseOnSurface = Color(0xFFEFF1F6),
    inversePrimary = Blue80,
)

internal val NovaDarkColorScheme = darkColorScheme(
    primary = Blue80,
    onPrimary = Color(0xFF003063),
    primaryContainer = Blue40,
    onPrimaryContainer = Blue90,
    secondary = Slate80,
    onSecondary = Slate10,
    secondaryContainer = Slate30,
    onSecondaryContainer = Slate90,
    tertiary = Teal80,
    onTertiary = Color(0xFF003737),
    tertiaryContainer = Teal30,
    onTertiaryContainer = Teal90,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F141A),
    onBackground = Color(0xFFDFE3EB),
    surface = Color(0xFF0F141A),
    onSurface = Color(0xFFDFE3EB),
    surfaceVariant = Color(0xFF43474E),
    onSurfaceVariant = Color(0xFFC3C7CF),
    outline = Color(0xFF8D9199),
    outlineVariant = Color(0xFF3A3F46),
    inverseSurface = Color(0xFFDFE3EB),
    inverseOnSurface = Color(0xFF2C3137),
    inversePrimary = Blue40,
)

@Immutable
data class StatusColor(val container: Color, val content: Color)

/** Semantic colors for connection and demo states, themed for light/dark. */
@Immutable
data class NovaStatusColors(
    val connected: StatusColor,
    val connecting: StatusColor,
    val disconnected: StatusColor,
    val error: StatusColor,
    val demo: StatusColor,
)

internal val LightStatusColors = NovaStatusColors(
    connected = StatusColor(container = Color(0xFFD7F5DF), content = Color(0xFF0B5223)),
    connecting = StatusColor(container = Color(0xFFFFEFC2), content = Color(0xFF6A4B00)),
    disconnected = StatusColor(container = Color(0xFFE7EAF0), content = Color(0xFF3C4652)),
    error = StatusColor(container = Color(0xFFFFDAD6), content = Color(0xFF93000A)),
    demo = StatusColor(container = Color(0xFFFFE7B3), content = Color(0xFF5C4200)),
)

internal val DarkStatusColors = NovaStatusColors(
    connected = StatusColor(container = Color(0xFF0E3D1D), content = Color(0xFF9BE7B0)),
    connecting = StatusColor(container = Color(0xFF4A3800), content = Color(0xFFFFD97A)),
    disconnected = StatusColor(container = Color(0xFF2A313A), content = Color(0xFFC3C9D4)),
    error = StatusColor(container = Color(0xFF5C0F0F), content = Color(0xFFFFB4AB)),
    demo = StatusColor(container = Color(0xFF4A3600), content = Color(0xFFFFD97A)),
)
