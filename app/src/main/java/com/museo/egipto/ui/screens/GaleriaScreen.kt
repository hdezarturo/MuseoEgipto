package com.museo.egipto.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.museo.egipto.MuseoViewModel
import com.museo.egipto.data.ContenidoMuseo

import com.museo.egipto.data.SeccionId

import com.museo.egipto.ui.components.ZoomState
import com.museo.egipto.ui.components.ZoomableImage
import com.museo.egipto.ui.components.animatePanBy
import com.museo.egipto.ui.components.animateScaleTo
import com.museo.egipto.ui.components.rememberFeedback
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.collections.lastIndex
import kotlin.math.abs

private val GalleryGold = Color(0xFFE9C46A)

/**
 * Galería a pantalla completa de una sala.
 * Gestos → alternativa accesible:
 *  - Deslizar izq./der.: cambiar imagen → botones ‹ › y acciones "Imagen siguiente/anterior".
 *  - Pellizcar / doble toque: zoom → botones + / − / ajustar y acciones "Acercar/Alejar".
 *  - Arrastrar con zoom: mover → acciones "Mover a la izquierda/derecha/arriba/abajo".
 *  - Deslizar hacia abajo: cerrar → botón ✕ y gesto "atrás" del sistema.
 *  - Toque simple: mostrar u ocultar controles.
 */
@Composable
fun GalleryScreen(vm: MuseoViewModel, sectionId: SeccionId, startIndex: Int, onClose: () -> Unit) {
    val section = ContenidoMuseo.Seccion(sectionId)
    val images = section.allImages
    val settings by vm.settings.collectAsState()
    val speaking by vm.describer.speakingKey.collectAsState()
    val pager = rememberPagerState(initialPage = startIndex.coerceIn(0, images.lastIndex)) { images.size }
    val scope = rememberCoroutineScope()
    val zoomStates = remember { HashMap<Int, ZoomState>() }
    fun zoomOf(page: Int) = zoomStates.getOrPut(page) { ZoomState() }
    val currentZoom = zoomOf(pager.currentPage)
    var controlsVisible by remember { mutableStateOf(true) }
    var showDescription by remember { mutableStateOf(false) }
    val dismissOffset = remember { Animatable(0f) }
    val feedback = rememberFeedback(settings.haptics) { vm.feedback() }

    val describe: (Int) -> Unit = { page ->
        val img = images[page]
        vm.speak("img:${img.nombreArchivo}", "Imagen ${page + 1} de ${images.size}. ${img.titulo}. ${img.audioDescripcion}")
    }

    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.collect { page ->
            zoomStates.forEach { (p, z) -> if (p != page) z.reset() }
            if (vm.settings.value.autoAudioDescription) describe(page) else vm.stopSpeaking()
        }
    }
    LaunchedEffect(pager) { snapshotFlow { pager.currentPage }.drop(1).collect { feedback() } }
    DisposableEffect(Unit) { onDispose { vm.stopSpeaking() } }

    val goTo: (Int) -> Unit = { target -> scope.launch { pager.animateScrollToPage(target.coerceIn(0, images.lastIndex)) } }
    val zoomBy: (Float) -> Unit = { f -> scope.launch { currentZoom.animateScaleTo(currentZoom.scale * f) } }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = (1f - abs(dismissOffset.value) / 1200f).coerceIn(0.3f, 1f)))
    ) {
        HorizontalPager(
            state = pager,
            userScrollEnabled = !currentZoom.isZoomed,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationY = dismissOffset.value }
                // Deslizar hacia abajo (sin zoom) para cerrar
                .draggable(
                    orientation = Orientation.Vertical,
                    enabled = !currentZoom.isZoomed,
                    state = rememberDraggableState { delta ->
                        scope.launch { dismissOffset.snapTo((dismissOffset.value + delta).coerceAtLeast(0f)) }
                    },
                    onDragStopped = { velocity ->
                        if (dismissOffset.value > 280f || velocity > 2500f) onClose()
                        else dismissOffset.animateTo(0f)
                    }
                )
        ) { page ->
            val img = images[page]
            val zoom = zoomOf(page)
            ZoomableImage(
                image = img,
                state = zoom,
                contentDescription = "Imagen ${page + 1} de ${images.size}: ${img.titulo}",
                onTap = { controlsVisible = !controlsVisible },
                modifier = Modifier.semantics {
                    customActions = listOf(
                        CustomAccessibilityAction("Escuchar audiodescripción") { describe(page); true },
                        CustomAccessibilityAction("Imagen siguiente") {
                            if (page < images.lastIndex) { goTo(page + 1); true } else false
                        },
                        CustomAccessibilityAction("Imagen anterior") {
                            if (page > 0) { goTo(page - 1); true } else false
                        },
                        CustomAccessibilityAction("Acercar") { scope.launch { zoom.animateScaleTo(zoom.scale * ZoomState.STEP) }; true },
                        CustomAccessibilityAction("Alejar") { scope.launch { zoom.animateScaleTo(zoom.scale / ZoomState.STEP) }; true },
                        CustomAccessibilityAction("Mover a la izquierda") { scope.launch { zoom.animatePanBy(Offset(250f, 0f)) }; zoom.isZoomed },
                        CustomAccessibilityAction("Mover a la derecha") { scope.launch { zoom.animatePanBy(Offset(-250f, 0f)) }; zoom.isZoomed },
                        CustomAccessibilityAction("Mover hacia arriba") { scope.launch { zoom.animatePanBy(Offset(0f, 250f)) }; zoom.isZoomed },
                        CustomAccessibilityAction("Mover hacia abajo") { scope.launch { zoom.animatePanBy(Offset(0f, -250f)) }; zoom.isZoomed },
                        CustomAccessibilityAction("Cerrar galería") { onClose(); true }
                    )
                }
            )
        }

        // ---------------------------------------------------------------- barra superior
        AnimatedVisibility(controlsVisible, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.TopCenter)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GalleryButton(Icons.Filled.Close, "Cerrar galería", onClick = onClose)
                Text(
                    "${pager.currentPage + 1} / ${images.size} · ${section.titulo}",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                )
                GalleryButton(Icons.Filled.ZoomOut, "Alejar", enabled = currentZoom.isZoomed) { zoomBy(1f / ZoomState.STEP) }
                GalleryButton(Icons.Filled.FitScreen, "Ajustar a la pantalla", enabled = currentZoom.isZoomed) {
                    scope.launch { currentZoom.animateScaleTo(1f) }
                }
                GalleryButton(Icons.Filled.ZoomIn, "Acercar", enabled = currentZoom.scale < ZoomState.MAX) { zoomBy(ZoomState.STEP) }
            }
        }

        // ---------------------------------------------------------------- flechas laterales
        AnimatedVisibility(controlsVisible && pager.currentPage > 0, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.CenterStart)) {
            GalleryButton(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "Imagen anterior", modifier = Modifier.padding(6.dp)) {
                goTo(pager.currentPage - 1)
            }
        }
        AnimatedVisibility(controlsVisible && pager.currentPage < images.lastIndex, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.CenterEnd)) {
            GalleryButton(Icons.AutoMirrored.Filled.KeyboardArrowRight, "Imagen siguiente", modifier = Modifier.padding(6.dp)) {
                goTo(pager.currentPage + 1)
            }
        }

        // ---------------------------------------------------------------- pie con título y descripción
        AnimatedVisibility(controlsVisible, enter = fadeIn(), exit = fadeOut(), modifier = Modifier.align(Alignment.BottomCenter)) {
            val img = images[pager.currentPage]
            val key = "img:${img.nombreArchivo}"
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.72f))
                    .navigationBarsPadding()
                    .padding(14.dp)
            ) {
                Text(img.titulo, color = Color.White, style = MaterialTheme.typography.titleLarge)
                Text(img.credito, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelMedium)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    val isSpeaking = speaking == key
                    TextButton(
                        onClick = { if (isSpeaking) vm.stopSpeaking() else describe(pager.currentPage) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Icon(if (isSpeaking) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = GalleryGold)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSpeaking) "Detener" else "Audiodescripción", color = GalleryGold)
                    }
                    TextButton(onClick = { showDescription = !showDescription }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(if (showDescription) "Ocultar texto" else "Leer descripción", color = GalleryGold)
                    }
                }
                AnimatedVisibility(showDescription) {
                    Text(
                        img.audioDescripcion,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState())
                    )
                }
                Text(
                    "Desliza para cambiar de imagen · pellizca o toca dos veces para ampliar · desliza hacia abajo para cerrar",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun GalleryButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = Color.Black.copy(alpha = 0.55f),
            contentColor = GalleryGold,
            disabledContainerColor = Color.Black.copy(alpha = 0.3f),
            disabledContentColor = Color.White.copy(alpha = 0.35f)
        ),
        modifier = modifier.semantics { contentDescription = description }
    ) {
        Icon(icon, contentDescription = null)
    }
}
