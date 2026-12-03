package com.museo.egipto.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.museo.egipto.data.MuseoImagen

import kotlinx.coroutines.launch

/**
 * Estado de zoom de una imagen. Se expone fuera del componente para que los botones
 * (alternativa accesible a los gestos) puedan acercar, alejar o restablecer la vista.
 */
@Stable
class ZoomState {
    var scale by mutableFloatStateOf(1f)
        private set
    var offset by mutableStateOf(Offset.Zero)
        private set
    internal var size: IntSize = IntSize.Zero

    val isZoomed: Boolean get() = scale > 1.01f

    fun applyGesture(zoom: Float, pan: Offset) {
        scale = (scale * zoom).coerceIn(MIN, MAX)
        offset = clamp(offset + pan)
        if (!isZoomed) offset = Offset.Zero
    }

    /** Acerca o aleja manteniendo el punto [focus] (coordenadas de la vista) bajo el dedo. */
    fun setScale(target: Float, focus: Offset? = null) {
        val old = scale
        scale = target.coerceIn(MIN, MAX)
        offset = if (focus != null && size != IntSize.Zero) {
            val center = Offset(size.width / 2f, size.height / 2f)
            clamp((offset - (focus - center)) * (scale / old) + (focus - center))
        } else clamp(offset * (scale / old))
        if (!isZoomed) offset = Offset.Zero
    }

    fun panBy(delta: Offset) {
        offset = clamp(offset + delta)
    }

    fun reset() {
        scale = 1f; offset = Offset.Zero
    }

    private fun clamp(o: Offset): Offset {
        val maxX = size.width * (scale - 1f) / 2f
        val maxY = size.height * (scale - 1f) / 2f
        return Offset(o.x.coerceIn(-maxX, maxX), o.y.coerceIn(-maxY, maxY))
    }

    companion object {
        const val MIN = 1f
        const val MAX = 5f
        const val STEP = 1.5f
    }
}

/**
 * Imagen ampliable:
 *  - Pellizcar con dos dedos: zoom (1× a 5×).
 *  - Arrastrar con un dedo cuando hay zoom: desplazar la imagen.
 *  - Doble toque: alterna entre 1× y 2.5× en el punto tocado.
 *  - Toque simple: [onTap] (por ejemplo, mostrar/ocultar controles).
 * Con zoom 1× no consume el arrastre de un dedo, así el carrusel puede deslizarse.
 */
@Composable
fun ZoomableImage(
    image: MuseoImagen,
    state: ZoomState,
    modifier: Modifier = Modifier,
    contentDescription: String? = image.titulo,
    onTap: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    Box(
        modifier
            .fillMaxSize()
            .onSizeChanged { state.size = it }
            .pointerInput(state) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val fingers = event.changes.count { it.pressed }
                        if (fingers > 1 || state.isZoomed) {
                            state.applyGesture(event.calculateZoom(), event.calculatePan())
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .pointerInput(state) {
                detectTapGestures(
                    onTap = { onTap() },
                    onDoubleTap = { tap ->
                        val target = if (state.isZoomed) 1f else 2.5f
                        scope.launch {
                            val anim = Animatable(state.scale)
                            anim.animateTo(target, tween(220)) { state.setScale(value, tap) }
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        MuseoFoto(
            image = image,
            width = 1920,
            contentScale = ContentScale.Fit,
            contentDescription = contentDescription,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = state.scale
                    scaleY = state.scale
                    translationX = state.offset.x
                    translationY = state.offset.y
                }
        )
    }
}

/** Animación de zoom para los botones +/−. */
suspend fun ZoomState.animateScaleTo(target: Float) {
    val anim = Animatable(scale)
    anim.animateTo(target.coerceIn(ZoomState.MIN, ZoomState.MAX), tween(200)) { setScale(value) }
}

/** Animación de desplazamiento para las acciones accesibles de mover la imagen. */
suspend fun ZoomState.animatePanBy(delta: Offset) {
    val anim = Animatable(Offset.Zero, Offset.VectorConverter)
    var last = Offset.Zero
    anim.animateTo(delta, tween(180)) {
        panBy(value - last); last = value
    }
}
