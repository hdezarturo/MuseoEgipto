package com.museo.egipto.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest

import com.museo.egipto.data.AudioKind
import com.museo.egipto.data.GrupoEdad
import com.museo.egipto.data.MuseoImagen
import com.museo.egipto.data.SoundTrack
import com.museo.egipto.ui.theme.Egipto
import com.museo.egipto.ui.theme.HieroglyphFamily
import com.museo.egipto.ui.theme.LocalMuseumExtras
import kotlin.math.abs

// ------------------------------------------------------------------------------------------
// Encabezado del museo: degradado de lapislázuli, título en Cinzel dorado y friso de jeroglíficos
// ------------------------------------------------------------------------------------------
@Composable
fun EncabezadoMuseo(
    title: String,
    onBack: (() -> Unit)? = null,
    onAccessibility: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val extras = LocalMuseumExtras.current
    Column(
        Modifier
            .fillMaxWidth()
            .background(extras.headerBrush)
            .statusBarsPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = extras.onHeader)
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                color = extras.onHeader,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .semantics { heading() }
            )
            actions()
            if (onAccessibility != null) {
                IconButton(onClick = onAccessibility) {
                    Icon(Icons.Filled.AccessibilityNew, contentDescription = "Ajustes de accesibilidad", tint = extras.onHeader)
                }
            }
        }
        BandaJeroglifico(color = extras.onHeader.copy(alpha = 0.75f))
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (extras.highContrast) 3.dp else 2.dp)
                .background(extras.accent)
        )
    }
}

/** Friso decorativo de jeroglíficos. Se oculta a TalkBack porque es solo ornamental. */
@Composable
fun BandaJeroglifico(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.secondary,
    glyphs: String = "𓂀  𓋹  𓆣  𓇳  𓊝  𓃭  𓅓  𓁹  𓋹  𓂀  𓆣  𓇳  𓊝  𓃭  𓅓  𓁹",
    size: Int = 18
) {
    Text(
        glyphs,
        fontFamily = HieroglyphFamily,
        fontSize = size.sp,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Clip,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .clearAndSetSemantics { }
    )
}

/** Título de bloque con un pequeño cartucho dorado, marcado como encabezado para TalkBack. */
@Composable
fun SeccionEtiqueta(text: String, glyph: String = "𓋹", modifier: Modifier = Modifier) {
    Row(modifier.padding(top = 20.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            glyph, fontFamily = HieroglyphFamily, fontSize = 22.sp,
            color = LocalMuseumExtras.current.accent,
            modifier = Modifier.clearAndSetSemantics { }
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.semantics { heading() }
        )
    }
}

/** Tarjeta con borde que se engrosa en los modos de alto contraste. */
@Composable
fun MuseoCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val extras = LocalMuseumExtras.current
    val border = BorderStroke(extras.borderWidth, if (extras.highContrast) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    val colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    val shape = RoundedCornerShape(14.dp)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, border = border, colors = colors) { content() }
    } else {
        Card(modifier = modifier, shape = shape, border = border, colors = colors) { content() }
    }
}

// ------------------------------------------------------------------------------------------
// Imagen remota de alta resolución con estados de carga y error
// ------------------------------------------------------------------------------------------
@Composable
fun MuseoFoto(
    image: MuseoImagen,
    modifier: Modifier = Modifier,
    width: Int = 1280,
    contentScale: ContentScale = ContentScale.Crop,
    contentDescription: String? = image.titulo
) {
    val context = LocalContext.current
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context).data(image.url(width)).crossfade(true).build(),
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = modifier,
        loading = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = LocalMuseumExtras.current.accent, strokeWidth = 3.dp, modifier = Modifier.size(32.dp))
            }
        },
        error = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("𓂀", fontFamily = HieroglyphFamily, fontSize = 34.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "Imagen no disponible. Revisa tu conexión a internet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    )
}

// ------------------------------------------------------------------------------------------
// Botones de narración / audiodescripción (alternan Escuchar ⇄ Detener)
// ------------------------------------------------------------------------------------------
@Composable
fun SpeakButton(
    label: String,
    speaking: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tonal: Boolean = true
) {
    val text = if (speaking) "Detener" else label
    val content: @Composable RowScope.() -> Unit = {
        Icon(if (speaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
    val m = modifier
        .heightIn(min = 48.dp)
        .semantics { stateDescription = if (speaking) "Reproduciendo" else "Detenido" }
    if (tonal) FilledTonalButton(onClick = onClick, modifier = m, content = content)
    else OutlinedButton(onClick = onClick, modifier = m, content = content)
}

// ------------------------------------------------------------------------------------------
// Selector de grupo de edad
// ------------------------------------------------------------------------------------------
@Composable
fun SeleccionEdad(selected: GrupoEdad, onSelect: (GrupoEdad) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            "Contenido para:",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GrupoEdad.entries.forEach { age ->
                FilterChip(
                    selected = age == selected,
                    onClick = { onSelect(age) },
                    label = { Text(age.etiqueta) },
                    leadingIcon = {
                        Text(age.glifo, fontFamily = HieroglyphFamily, fontSize = 16.sp, modifier = Modifier.clearAndSetSemantics { })
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .semantics { contentDescription = "Contenido para ${age.etiqueta}. ${age.descripcion}" }
                )
            }
        }
    }
}

// ------------------------------------------------------------------------------------------
// Barra "Sonando ahora" del paisaje sonoro
// ------------------------------------------------------------------------------------------
@Composable
fun NowPlayingBar(
    track: SoundTrack?,
    playing: Boolean,
    onToggle: () -> Unit,
    onStop: () -> Unit
) {
    if (track == null) {
        Spacer(Modifier.navigationBarsPadding())
        return
    }
    val extras = LocalMuseumExtras.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(extras.borderWidth, extras.accent.copy(alpha = if (extras.highContrast) 1f else 0.6f)))
    ) {
        Row(
            Modifier
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (track.kind == AudioKind.MUSICA) Icons.Filled.MusicNote else Icons.Filled.GraphicEq,
                contentDescription = null,
                tint = extras.accent
            )
            Spacer(Modifier.width(10.dp))
            Column(
                Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) { }
            ) {
                Text(
                    track.title, style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    (if (playing) "Sonando · " else "En pausa · ") + track.kind.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggle) {
                Icon(
                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (playing) "Pausar ${track.title}" else "Reproducir ${track.title}",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onStop) {
                Icon(Icons.Filled.Stop, contentDescription = "Detener sonido ambiental", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

// ------------------------------------------------------------------------------------------
// Fila de un audio de la sala
// ------------------------------------------------------------------------------------------
@Composable
fun SoundTrackRow(track: SoundTrack, isCurrent: Boolean, playing: Boolean, onToggle: () -> Unit) {
    val active = isCurrent && playing
    MuseoCard(
        onClick = onToggle,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics(mergeDescendants = true) {
                stateDescription = if (active) "Sonando" else "Detenido"
            }
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .background(
                        if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                        RoundedCornerShape(24.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (active) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(track.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    track.kind.label, style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold
                )
                Text(track.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ------------------------------------------------------------------------------------------
// Ilustración vectorial: amanecer sobre Guiza (portada del video de bienvenida)
// ------------------------------------------------------------------------------------------
@Composable
fun PyramidScene(modifier: Modifier = Modifier) {
    Canvas(modifier.clearAndSetSemantics { }) {
        val w = size.width; val h = size.height; val horizon = h * 0.7f
        drawRect(Brush.verticalGradient(listOf(Egipto.Lapis, Color(0xFFE9964A)), endY = horizon), size = size.copy(height = horizon))
        drawCircle(Color(0x55FFC85A), radius = h * 0.32f, center = Offset(w * 0.64f, horizon - h * 0.12f))
        drawCircle(Color(0xFFFFE28C), radius = h * 0.13f, center = Offset(w * 0.64f, horizon - h * 0.12f))
        drawRect(
            Brush.verticalGradient(listOf(Color(0xFFC9A05A), Color(0xFF966937)), startY = horizon, endY = h),
            topLeft = Offset(0f, horizon), size = size.copy(height = h - horizon)
        )
        listOf(Triple(0.28f, 0.34f, 0.42f), Triple(0.52f, 0.30f, 0.37f), Triple(0.74f, 0.17f, 0.22f)).forEach { (cx, base, height) ->
            val x = w * cx; val b = w * base / 2; val top = horizon - h * height
            drawPath(Path().apply { moveTo(x, top); lineTo(x - b, horizon); lineTo(x, horizon); close() }, Color(0xFF966C3E))
            drawPath(Path().apply { moveTo(x, top); lineTo(x + b, horizon); lineTo(x, horizon); close() }, Color(0xFFE2B469))
        }
        drawPath(
            Path().apply {
                moveTo(0f, h * 0.88f); lineTo(w * 0.4f, h * 0.83f); lineTo(w, h * 0.86f)
                lineTo(w, h * 0.93f); lineTo(w * 0.45f, h * 0.91f); lineTo(0f, h * 0.97f); close()
            },
            Egipto.Turquesa
        )
    }
}

@Composable
fun GoldDivider() {
    HorizontalDivider(
        thickness = if (LocalMuseumExtras.current.highContrast) 2.dp else 1.dp,
        color = LocalMuseumExtras.current.accent.copy(alpha = 0.6f),
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

/** Devuelve una función que da respuesta háptica y sonora según los ajustes. */
@Composable
fun rememberFeedback(haptics: Boolean, sound: () -> Unit): () -> Unit {
    val haptic = LocalHapticFeedback.current
    val hapticsOn by rememberUpdatedState(haptics)
    val playSound by rememberUpdatedState(sound)
    return {
        if (hapticsOn) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        playSound()
    }
}

/**
 * Pellizco con dos dedos sobre el texto para agrandarlo o reducirlo (zoom de texto).
 * Solo reacciona con dos o más dedos, así que el desplazamiento con un dedo sigue funcionando.
 * Alternativa accesible: botones A− / A+ y el control deslizante de Ajustes.
 */
fun Modifier.pinchToScaleText(onZoom: (Float) -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        do {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.changes.count { it.pressed } >= 2) {
                val zoom = event.calculateZoom()
                if (abs(zoom - 1f) > 0.002f) onZoom(zoom)
                event.changes.forEach { it.consume() }
            }
        } while (event.changes.any { it.pressed })
    }
}

/** Pequeño distintivo (chip) informativo. */
@Composable
fun InfoPill(text: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = RoundedCornerShape(50),
        border = if (LocalMuseumExtras.current.highContrast) BorderStroke(2.dp, MaterialTheme.colorScheme.outline) else null,
        modifier = modifier
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
    }
}

/** Contenedor que limita el ancho de lectura en tabletas. */
@Composable
fun ReadingColumn(modifier: Modifier = Modifier, maxWidth: Dp = 720.dp, content: @Composable () -> Unit) {
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = maxWidth).fillMaxWidth()) { content() }
    }
}
