package com.museo.egipto.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.museo.egipto.MuseoViewModel

import com.museo.egipto.data.Articulo
import com.museo.egipto.data.ContenidoMuseo
import com.museo.egipto.data.GrupoEdad
import com.museo.egipto.data.MuseoImagen


import com.museo.egipto.data.SeccionId

import com.museo.egipto.ui.components.SeleccionEdad
import com.museo.egipto.ui.components.GoldDivider
import com.museo.egipto.ui.components.InfoPill
import com.museo.egipto.ui.components.EncabezadoMuseo
import com.museo.egipto.ui.components.MuseoFoto
import com.museo.egipto.ui.components.NowPlayingBar
import com.museo.egipto.ui.components.ReadingColumn
import com.museo.egipto.ui.components.SeccionEtiqueta
import com.museo.egipto.ui.components.SpeakButton
import com.museo.egipto.ui.components.pinchToScaleText
import com.museo.egipto.ui.components.rememberFeedback
import com.museo.egipto.ui.theme.LocalMuseumExtras
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs

const val TEXT_SCALE_MIN = 0.85f
const val TEXT_SCALE_MAX = 2.0f

/** Texto completo que se lee en voz alta para un artículo. */
fun Articulo.narration(age: GrupoEdad): String = buildString {
    append(titulo).append(". ").append(periodo).append(". ")
    append(contenido.forAge(age)).append(" ")
    append("Datos clave. ")
    datoImportante.forEach { append(it).append(" ") }
    append("¿Sabías que? ").append(datoCurioso)
}

@Composable
fun ArticleScreen(
    vm: MuseoViewModel,
    sectionId: SeccionId,
    startIndex: Int,
    onBack: () -> Unit,
    onOpenGallery: (Int) -> Unit,
    onOpenSettings: () -> Unit
) {
    val section = ContenidoMuseo.Seccion(sectionId)
    val settings by vm.settings.collectAsState()
    val speaking by vm.describer.speakingKey.collectAsState()
    val current by vm.sounds.current.collectAsState()
    val playing by vm.sounds.isPlaying.collectAsState()
    val pager = rememberPagerState(initialPage = startIndex.coerceIn(0, section.articulos.lastIndex)) { section.articulos.size }
    val scope = rememberCoroutineScope()
    val feedback = rememberFeedback(settings.haptics) { vm.feedback() }

    fun changeText(factor: Float) {
        val target = (vm.settings.value.textScale * factor).coerceIn(TEXT_SCALE_MIN, TEXT_SCALE_MAX)
        if (abs(target - vm.settings.value.textScale) > 0.004f) vm.updateSettings { it.copy(textScale = target) }
    }

    LaunchedEffect(section.id) { vm.enterSection(section) }
    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.drop(1).collect {
            vm.stopSpeaking()
            feedback()
        }
    }
    DisposableEffect(Unit) { onDispose { vm.stopSpeaking() } }

    val goPrev: () -> Unit = { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } }
    val goNext: () -> Unit = { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            EncabezadoMuseo(
                title = section.titulo,
                onBack = onBack,
                onAccessibility = onOpenSettings,
                actions = {
                    val onHeader = LocalMuseumExtras.current.onHeader
                    TextButton(
                        onClick = { changeText(1f / 1.15f) },
                        enabled = settings.textScale > TEXT_SCALE_MIN,
                        modifier = Modifier.semantics { contentDescription = "Reducir tamaño de texto" }
                    ) { Text("A−", color = onHeader, fontWeight = FontWeight.Bold) }
                    TextButton(
                        onClick = { changeText(1.15f) },
                        enabled = settings.textScale < TEXT_SCALE_MAX,
                        modifier = Modifier.semantics { contentDescription = "Aumentar tamaño de texto" }
                    ) { Text("A+", color = onHeader, fontWeight = FontWeight.Bold) }
                }
            )
        },
        bottomBar = {
            Column {
                ArticleNavBar(
                    page = pager.currentPage,
                    count = section.articulos.size,
                    prevTitle = section.articulos.getOrNull(pager.currentPage - 1)?.titulo,
                    nextTitle = section.articulos.getOrNull(pager.currentPage + 1)?.titulo,
                    onPrev = goPrev,
                    onNext = goNext
                )
                NowPlayingBar(current, playing, onToggle = { current?.let { vm.toggleTrack(it) } }, onStop = { vm.sounds.stop() })
            }
        }
    ) { padding ->
        HorizontalPager(
            state = pager,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            beyondViewportPageCount = 1
        ) { page ->
            val article = section.articulos[page]
            ArticlePage(
                article = article,
                age = settings.ageGroup,
                speakingKey = speaking,
                onAge = { edad -> vm.updateSettings { it.copy(ageGroup = edad) } },
                onSpeak = { key, text -> vm.toggleSpeak(key, text) },
                onOpenImage = { imgIndex -> onOpenGallery(section.flatImageIndex(page, imgIndex)) },
                onPinch = ::changeText,
                accessibilityActions = listOf(
                    CustomAccessibilityAction("Artículo siguiente") {
                        if (page < section.articulos.lastIndex) { goNext(); true } else false
                    },
                    CustomAccessibilityAction("Artículo anterior") {
                        if (page > 0) { goPrev(); true } else false
                    }
                )
            )
        }
    }
}

@Composable
private fun ArticlePage(
    article: Articulo,
    age: GrupoEdad,
    speakingKey: String?,
    onAge: (GrupoEdad) -> Unit,
    onSpeak: (String, String) -> Unit,
    onOpenImage: (Int) -> Unit,
    onPinch: (Float) -> Unit,
    accessibilityActions: List<CustomAccessibilityAction>
) {
    val articleKey = "art:${article.id}"
    ReadingColumn {
        Column(
            Modifier
                .fillMaxSize()
                .pinchToScaleText(onPinch)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            val hero = article.imagenes.first()
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClickLabel = "ampliar imagen") { onOpenImage(0) }
            ) {
                MuseoFoto(hero, width = 1280, contentDescription = "${hero.titulo}. Toca dos veces para ampliar.", modifier = Modifier.fillMaxSize())
                Surface(
                    color = Color.Black.copy(alpha = 0.55f),
                    contentColor = Color.White,
                    shape = RoundedCornerShape(topStart = 10.dp),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.ZoomIn, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Ampliar", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                article.titulo,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics {
                    heading()
                    customActions = accessibilityActions
                }
            )
            Spacer(Modifier.height(4.dp))
            InfoPill(article.periodo)
            Spacer(Modifier.height(12.dp))
            SeleccionEdad(age, onSelect = onAge)
            Spacer(Modifier.height(10.dp))
            SpeakButton(
                label = "Narrar artículo",
                speaking = speakingKey == articleKey,
                onClick = { onSpeak(articleKey, article.narration(age)) },
                tonal = false
            )
            Text(
                "Consejo: pellizca el texto con dos dedos para agrandarlo, o usa A− / A+.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )
            GoldDivider()
            Text(
                article.contenido.forAge(age),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )

            SeccionEtiqueta("Datos clave", glyph = "𓏞")
            article.datoImportante.forEach { fact ->
                Row(Modifier.padding(vertical = 4.dp)) {
                    Text("◆", color = LocalMuseumExtras.current.accent, modifier = Modifier.padding(end = 10.dp, top = 2.dp))
                    Text(fact, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                }
            }

            Spacer(Modifier.height(16.dp))
            FunFactCard(article.datoCurioso)

            SeccionEtiqueta(if (article.imagenes.size == 1) "Imagen" else "Imágenes (${article.imagenes.size})", glyph = "𓂀")
            article.imagenes.forEachIndexed { i, img ->
                ImageWithDescription(
                    image = img,
                    speaking = speakingKey == "img:${img.nombreArchivo}",
                    onSpeak = { onSpeak("img:${img.nombreArchivo}", "${img.titulo}. ${img.audioDescripcion}") },
                    onOpen = { onOpenImage(i) }
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun FunFactCard(text: String) {
    val extras = LocalMuseumExtras.current
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.tertiaryContainer)
            .border(BorderStroke(extras.borderWidth, MaterialTheme.colorScheme.tertiary), RoundedCornerShape(14.dp))
            .padding(14.dp)
            .semantics(mergeDescendants = true) { }
    ) {
        Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
        Spacer(Modifier.width(10.dp))
        Column {
            Text("¿Sabías que…?", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
        }
    }
}

@Composable
private fun ImageWithDescription(image: MuseoImagen, speaking: Boolean, onSpeak: () -> Unit, onOpen: () -> Unit) {
    var showText by rememberSaveable(image.nombreArchivo) { mutableStateOf(false) }
    Column(Modifier.padding(vertical = 8.dp)) {
        MuseoFoto(
            image, width = 1280,
            contentDescription = "${image.titulo}. Toca dos veces para ampliar.",
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClickLabel = "ampliar imagen") { onOpen() }
        )
        Text(image.titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 6.dp))
        Text(image.credito, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
            SpeakButton("Audiodescripción", speaking = speaking, onClick = onSpeak)
            OutlinedButton(onClick = { showText = !showText }, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(if (showText) "Ocultar texto" else "Leer descripción")
            }
        }
        AnimatedVisibility(showText) {
            Text(
                image.audioDescripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun ArticleNavBar(
    page: Int,
    count: Int,
    prevTitle: String?,
    nextTitle: String?,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onPrev,
                enabled = prevTitle != null,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = prevTitle?.let { "Artículo anterior: $it" } ?: "No hay artículo anterior" }
            ) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                Text("Anterior")
            }
            Text(
                "${page + 1} / $count",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = "Artículo ${page + 1} de $count. Desliza o usa los botones para cambiar de artículo." },
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Button(
                onClick = onNext,
                enabled = nextTitle != null,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = nextTitle?.let { "Artículo siguiente: $it" } ?: "No hay artículo siguiente" }
            ) {
                Text("Siguiente")
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
        }
    }
}
