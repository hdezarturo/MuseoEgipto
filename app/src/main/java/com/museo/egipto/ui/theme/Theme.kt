package com.museo.egipto.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.museo.egipto.R
import com.museo.egipto.data.AppSettings
import com.museo.egipto.data.ContrastMode

// Paleta inspirada en los pigmentos egipcios
object Egipto {
    val Lapis = Color(0xFF1F3A93)        // lapislázuli
    val LapisDeep = Color(0xFF0E1B47)
    val Oro = Color(0xFFC9A227)         // oro
    val OroBrillante = Color(0xFFE9C46A)
    val Papiro = Color(0xFFFAF3DD)      // papiro
    val Arena = Color(0xFFF1E3BF)         // arena
    val SandDark = Color(0xFFE2CC94)
    val Ocre = Color(0xFFB5502E)        // ocre rojo
    val Turquesa = Color(0xFF1F7A70)    // turquesa / malaquita
    val Obsidiana = Color(0xFF14100D)     // obsidiana
    val Hollin = Color(0xFF2B1E12)          // tinta de hollín
}

/** Tipografías: Cinzel (inscripciones monumentales) y Noto Sans Egyptian Hieroglyphs. */
val CinzelFamily = FontFamily(Font(R.font.cinzel, FontWeight.Normal), Font(R.font.cinzel, FontWeight.Bold))
val HieroglyphFamily = FontFamily(Font(R.font.noto_hieroglyphs))

@Immutable
data class MuseumExtras(
    val headerBrush: Brush,
    val onHeader: Color,
    val accent: Color,
    val borderWidth: Dp,
    val highContrast: Boolean
)

val LocalMuseumExtras = staticCompositionLocalOf {
    MuseumExtras(Brush.verticalGradient(listOf(Egipto.Lapis, Egipto.LapisDeep)), Egipto.OroBrillante, Egipto.Oro, 1.dp, false)
}

private val PapiroScheme = lightColorScheme(
    primary = Egipto.Lapis, onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE3F7), onPrimaryContainer = Egipto.LapisDeep,
    secondary = Color(0xFF7A5D00), onSecondary = Color.White,
    secondaryContainer = Egipto.SandDark, onSecondaryContainer = Egipto.Hollin,
    tertiary = Egipto.Turquesa, onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCFEAE6), onTertiaryContainer = Color(0xFF00201C),
    background = Egipto.Papiro, onBackground = Egipto.Hollin,
    surface = Egipto.Papiro, onSurface = Egipto.Hollin,
    surfaceVariant = Egipto.Arena, onSurfaceVariant = Color(0xFF4A3A26),
    surfaceContainer = Egipto.Arena, surfaceContainerHigh = Egipto.SandDark,
    outline = Color(0xFF8C7650), error = Egipto.Ocre
)

private val NocheScheme = darkColorScheme(
    primary = Egipto.OroBrillante, onPrimary = Egipto.Obsidiana,
    primaryContainer = Color(0xFF3A2F10), onPrimaryContainer = Egipto.OroBrillante,
    secondary = Color(0xFF9DB4FF), onSecondary = Egipto.LapisDeep,
    secondaryContainer = Color(0xFF233163), onSecondaryContainer = Color(0xFFDDE3F7),
    tertiary = Color(0xFF7FD3C7), onTertiary = Color(0xFF00201C),
    tertiaryContainer = Color(0xFF0F3D38), onTertiaryContainer = Color(0xFFCFEAE6),
    background = Color(0xFF12100E), onBackground = Color(0xFFF1E6CF),
    surface = Color(0xFF12100E), onSurface = Color(0xFFF1E6CF),
    surfaceVariant = Color(0xFF2A241C), onSurfaceVariant = Color(0xFFDCCBA8),
    surfaceContainer = Color(0xFF1E1A15), surfaceContainerHigh = Color(0xFF2A241C),
    outline = Color(0xFF9C8B6A), error = Color(0xFFFFB4A1)
)

private val AltoContrasteOscuro = darkColorScheme(
    primary = Color(0xFFFFEB3B), onPrimary = Color.Black,
    primaryContainer = Color.Black, onPrimaryContainer = Color(0xFFFFEB3B),
    secondary = Color.White, onSecondary = Color.Black,
    secondaryContainer = Color.Black, onSecondaryContainer = Color.White,
    tertiary = Color(0xFF00FFFF), onTertiary = Color.Black,
    tertiaryContainer = Color.Black, onTertiaryContainer = Color(0xFF00FFFF),
    background = Color.Black, onBackground = Color.White,
    surface = Color.Black, onSurface = Color.White,
    surfaceVariant = Color.Black, onSurfaceVariant = Color.White,
    surfaceContainer = Color.Black, surfaceContainerHigh = Color.Black,
    outline = Color(0xFFFFEB3B), error = Color(0xFFFF8A80)
)

private val AltoContrasteClaro = lightColorScheme(
    primary = Color.Black, onPrimary = Color.White,
    primaryContainer = Color.White, onPrimaryContainer = Color.Black,
    secondary = Color(0xFF00007A), onSecondary = Color.White,
    secondaryContainer = Color.White, onSecondaryContainer = Color.Black,
    tertiary = Color(0xFF00007A), onTertiary = Color.White,
    tertiaryContainer = Color.White, onTertiaryContainer = Color.Black,
    background = Color.White, onBackground = Color.Black,
    surface = Color.White, onSurface = Color.Black,
    surfaceVariant = Color.White, onSurfaceVariant = Color.Black,
    surfaceContainer = Color.White, surfaceContainerHigh = Color.White,
    outline = Color.Black, error = Color(0xFF9B0000)
)

fun schemeFor(mode: ContrastMode): ColorScheme = when (mode) {
    ContrastMode.PAPIRO -> PapiroScheme
    ContrastMode.NOCHE_NILO -> NocheScheme
    ContrastMode.ALTO_CONTRASTE_OSCURO -> AltoContrasteOscuro
    ContrastMode.ALTO_CONTRASTE_CLARO -> AltoContrasteClaro
}

private fun extrasFor(mode: ContrastMode): MuseumExtras = when (mode) {
    ContrastMode.PAPIRO -> MuseumExtras(
        Brush.verticalGradient(listOf(Egipto.Lapis, Egipto.LapisDeep)), Egipto.OroBrillante, Egipto.Oro, 1.dp, false
    )
    ContrastMode.NOCHE_NILO -> MuseumExtras(
        Brush.verticalGradient(listOf(Color(0xFF1B2450), Color(0xFF0B0F24))), Egipto.OroBrillante, Egipto.OroBrillante, 1.dp, false
    )
    ContrastMode.ALTO_CONTRASTE_OSCURO -> MuseumExtras(
        Brush.verticalGradient(listOf(Color.Black, Color.Black)), Color(0xFFFFEB3B), Color(0xFFFFEB3B), 3.dp, true
    )
    ContrastMode.ALTO_CONTRASTE_CLARO -> MuseumExtras(
        Brush.verticalGradient(listOf(Color.White, Color.White)), Color.Black, Color.Black, 3.dp, true
    )
}

private fun typography(readable: Boolean, bold: Boolean): Typography {
    val display = if (readable) FontFamily.SansSerif else CinzelFamily
    val body = if (readable) FontFamily.SansSerif else FontFamily.Serif
    val bodyWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal
    val headWeight = FontWeight.Bold
    return Typography(
        displaySmall = TextStyle(fontFamily = display, fontWeight = headWeight, fontSize = 34.sp, lineHeight = 42.sp, letterSpacing = 0.5.sp),
        headlineMedium = TextStyle(fontFamily = display, fontWeight = headWeight, fontSize = 28.sp, lineHeight = 36.sp),
        headlineSmall = TextStyle(fontFamily = display, fontWeight = headWeight, fontSize = 24.sp, lineHeight = 32.sp),
        titleLarge = TextStyle(fontFamily = display, fontWeight = headWeight, fontSize = 21.sp, lineHeight = 28.sp),
        titleMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp),
        titleSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp),
        bodyLarge = TextStyle(fontFamily = body, fontWeight = bodyWeight, fontSize = 18.sp, lineHeight = 29.sp),
        bodyMedium = TextStyle(fontFamily = body, fontWeight = bodyWeight, fontSize = 16.sp, lineHeight = 25.sp),
        bodySmall = TextStyle(fontFamily = body, fontWeight = bodyWeight, fontSize = 14.sp, lineHeight = 20.sp),
        labelLarge = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp),
        labelMedium = TextStyle(fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp)
    )
}

/**
 * Tema del museo. El tamaño de texto del usuario se multiplica por el del sistema, de modo que
 * ambos ajustes de accesibilidad se respetan simultáneamente.
 */
@Composable
fun MuseumTheme(settings: AppSettings, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale * settings.textScale),
        LocalMuseumExtras provides extrasFor(settings.contrast)
    ) {
        MaterialTheme(
            colorScheme = schemeFor(settings.contrast),
            typography = typography(settings.readableFont, settings.boldText),
            content = content
        )
    }
}
