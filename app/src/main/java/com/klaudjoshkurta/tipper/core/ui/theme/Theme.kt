package com.klaudjoshkurta.tipper.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class NeoBrutalColors(
    val canvas: Color,
    val surface: Color,
    val ink: Color,
    val inkMuted: Color,
    val border: Color,
    val shadow: Color,
    val yellow: Color,
    val mint: Color,
    val coral: Color,
    val sky: Color,
    val lilac: Color,
    val onAccent: Color,
    val disabledSurface: Color,
    val disabledInk: Color
)

private val LightNeoBrutalColors = NeoBrutalColors(
    canvas = NeoCreamCanvas,
    surface = NeoPaperWhite,
    ink = NeoInkBlack,
    inkMuted = NeoInkMuted,
    border = NeoBorderBlack,
    shadow = NeoBorderBlack,
    yellow = NeoSunYellow,
    mint = NeoElectricMint,
    coral = NeoPopCoral,
    sky = NeoSkyBlue,
    lilac = NeoLilac,
    onAccent = NeoInkBlack,
    disabledSurface = NeoDisabledSurface,
    disabledInk = NeoDisabledInk
)

private val DarkNeoBrutalColors = NeoBrutalColors(
    canvas = NeoDarkCanvas,
    surface = NeoDarkSurface,
    ink = NeoDarkInk,
    inkMuted = NeoDarkInkMuted,
    border = NeoDarkBorder,
    shadow = NeoDarkBorder,
    yellow = NeoSunYellow,
    mint = NeoElectricMint,
    coral = NeoPopCoral,
    sky = NeoSkyBlue,
    lilac = NeoLilac,
    onAccent = NeoInkBlack,
    disabledSurface = NeoDarkDisabledSurface,
    disabledInk = NeoDarkDisabledInk
)

val LocalNeoBrutalColors = staticCompositionLocalOf { LightNeoBrutalColors }

private val LightColorScheme = lightColorScheme(
    primary = NeoSunYellow,
    onPrimary = NeoInkBlack,
    secondary = NeoElectricMint,
    onSecondary = NeoInkBlack,
    tertiary = NeoPopCoral,
    onTertiary = NeoInkBlack,
    background = NeoCreamCanvas,
    onBackground = NeoInkBlack,
    surface = NeoPaperWhite,
    onSurface = NeoInkBlack,
    outline = NeoBorderBlack
)

private val DarkColorScheme = darkColorScheme(
    primary = NeoSunYellow,
    onPrimary = NeoInkBlack,
    secondary = NeoElectricMint,
    onSecondary = NeoInkBlack,
    tertiary = NeoPopCoral,
    onTertiary = NeoInkBlack,
    background = NeoDarkCanvas,
    onBackground = NeoDarkInk,
    surface = NeoDarkSurface,
    onSurface = NeoDarkInk,
    outline = NeoDarkBorder
)

object TipperThemeTokens {
    val colors: NeoBrutalColors
        @Composable
        get() = LocalNeoBrutalColors.current
}

@Composable
fun TipperTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val neoColors = if (darkTheme) DarkNeoBrutalColors else LightNeoBrutalColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(LocalNeoBrutalColors provides neoColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
