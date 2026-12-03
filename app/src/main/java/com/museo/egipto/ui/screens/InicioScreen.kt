package com.museo.egipto.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.museo.egipto.MuseoViewModel
import com.museo.egipto.data.ContenidoMuseo

import com.museo.egipto.data.GrupoEdad

import com.museo.egipto.data.Seccion
import com.museo.egipto.data.SeccionId

import com.museo.egipto.ui.components.SeleccionEdad
import com.museo.egipto.ui.components.BandaJeroglifico
import com.museo.egipto.ui.components.InfoPill
import com.museo.egipto.ui.components.MuseoCard
import com.museo.egipto.ui.components.MuseoFoto
import com.museo.egipto.ui.components.NowPlayingBar
import com.museo.egipto.ui.components.PyramidScene
import com.museo.egipto.ui.components.ReadingColumn
import com.museo.egipto.ui.components.SeccionEtiqueta
import com.museo.egipto.ui.components.rememberFeedback
import com.museo.egipto.ui.theme.HieroglyphFamily
import com.museo.egipto.ui.theme.LocalMuseumExtras
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    vm: MuseoViewModel,
    onOpenSection: (SeccionId) -> Unit,
    onOpenVideo: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val settings by vm.settings.collectAsState()
    val current by vm.sounds.current.collectAsState()
    val playing by vm.sounds.isPlaying.collectAsState()
    val feedback = rememberFeedback(settings.haptics) { vm.feedback() }

    LaunchedEffect(Unit) { vm.enterHome() }

    if (!settings.onboarded) {
        WelcomeDialog(
            selected = settings.ageGroup,
            onSelect = { edad -> vm.updateSettings { it.copy(ageGroup = edad) } },
            onStart = { watchIntro ->
                vm.updateSettings { it.copy(onboarded = true) }
                if (watchIntro) onOpenVideo(ContenidoMuseo.introVideo.id)
            },
            onAccessibility = {
                vm.updateSettings { it.copy(onboarded = true) }
                onOpenSettings()
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NowPlayingBar(
                track = current, playing = playing,
                onToggle = { current?.let { vm.toggleTrack(it) } },
                onStop = { vm.sounds.stop() }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = padding.calculateBottomPadding() + 24.dp)
        ) {
            item { HomeHero(onOpenSettings) }
            item {
                ReadingColumn {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        Spacer(Modifier.height(12.dp))
                        SeleccionEdad(settings.ageGroup, onSelect = { age -> vm.updateSettings { it.copy(ageGroup = age) } })
                        SeccionEtiqueta("Salas del museo", glyph = "𓉐")
                        Text(
                            "Desliza a la izquierda o a la derecha para recorrer las salas, o usa las flechas. Toca una sala para entrar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item { HallCarousel(settings.ageGroup, onOpenSection, feedback) }
            item {
                ReadingColumn {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        SeccionEtiqueta("Bienvenida", glyph = "𓇳")
                        IntroVideoCard { onOpenVideo(ContenidoMuseo.introVideo.id) }
                        SeccionEtiqueta("Documentales", glyph = "𓊝")
                        ContenidoMuseo.documentales.forEach { doc ->
                            MuseoCard(
                                onClick = { onOpenVideo(doc.id) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Movie, contentDescription = null, tint = LocalMuseumExtras.current.accent)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(doc.titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                        Text(
                                            "${ContenidoMuseo.Seccion(doc.seccionId).titulo} · ${doc.duracion} · ${doc.lenguaje}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        SeccionEtiqueta("Accesibilidad", glyph = "𓁹")
                        MuseoCard(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AccessibilityNew, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Ajustes de lectura y sonido", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "Tamaño de texto, alto contraste, fuente legible, audiodescripción automática y guía de gestos.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHero(onOpenSettings: () -> Unit) {
    val extras = LocalMuseumExtras.current
    Box(
        Modifier
            .fillMaxWidth()
            .background(extras.headerBrush)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 20.dp, bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BandaJeroglifico(color = extras.onHeader.copy(alpha = 0.8f), size = 22)
            Spacer(Modifier.height(16.dp))
            Text(
                "Museo Interactivo\nde Arte del\nAntiguo Egipto",
                style = MaterialTheme.typography.displaySmall,
                color = extras.onHeader,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .semantics { heading() }
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Un viaje de 5 000 años por el valle del Nilo",
                style = MaterialTheme.typography.titleMedium,
                color = extras.onHeader.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "𓋹 𓁹 𓋹",
                fontFamily = HieroglyphFamily, fontSize = 26.sp, color = extras.accent,
                modifier = Modifier.clearAndSetSemantics { }
            )
        }
        FilledIconButton(
            onClick = onOpenSettings,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.Black.copy(alpha = 0.25f), contentColor = extras.onHeader),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 4.dp, end = 8.dp)
        ) {
            Icon(Icons.Filled.AccessibilityNew, contentDescription = "Ajustes de accesibilidad")
        }
    }
}

/** Carrusel de salas: deslizar + flechas + acciones de TalkBack. */
@Composable
private fun HallCarousel(age: GrupoEdad, onOpen: (SeccionId) -> Unit, feedback: () -> Unit) {
    val sections = ContenidoMuseo.Secciones
    val pager = rememberPagerState { sections.size }
    val scope = rememberCoroutineScope()

    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.drop(1).collect { feedback() }
    }

    Column {
        HorizontalPager(
            state = pager,
            contentPadding = PaddingValues(horizontal = 28.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.padding(top = 12.dp)
        ) { page ->
            val section = sections[page]
            HallCard(
                section, age,
                onClick = { feedback(); onOpen(section.id) },
                modifier = Modifier.semantics {
                    customActions = listOf(
                        CustomAccessibilityAction("Sala siguiente") {
                            if (page < sections.lastIndex) { scope.launch { pager.animateScrollToPage(page + 1) }; true } else false
                        },
                        CustomAccessibilityAction("Sala anterior") {
                            if (page > 0) { scope.launch { pager.animateScrollToPage(page - 1) }; true } else false
                        }
                    )
                }
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            FilledIconButton(
                onClick = { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } },
                enabled = pager.currentPage > 0
            ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Sala anterior") }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.semantics {
                    contentDescription = "Sala ${pager.currentPage + 1} de ${sections.size}: ${sections[pager.currentPage].titulo}"
                }
            ) {
                sections.indices.forEach { i ->
                    Box(
                        Modifier
                            .size(if (i == pager.currentPage) 12.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (i == pager.currentPage) LocalMuseumExtras.current.accent
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                    )
                }
            }
            FilledIconButton(
                onClick = { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
                enabled = pager.currentPage < sections.lastIndex
            ) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Sala siguiente") }
        }
    }
}

@Composable
private fun HallCard(section: Seccion, age: GrupoEdad, onClick: () -> Unit, modifier: Modifier = Modifier) {
    MuseoCard(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Column {
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            ) {
                MuseoFoto(section.cover, width = 960, contentDescription = null, modifier = Modifier.fillMaxSize())
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)), startY = 220f))
                )
                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(section.glifo, fontFamily = HieroglyphFamily, fontSize = 30.sp, color = Color(0xFFE9C46A), modifier = Modifier.clearAndSetSemantics { })
                    Text(
                        section.titulo, style = MaterialTheme.typography.headlineMedium, color = Color.White,
                        modifier = Modifier.semantics { heading() }
                    )
                    Text(section.subtitulo, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.92f))
                }
            }
            Column(Modifier.padding(16.dp)) {
                Text(section.intro.forAge(age), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    InfoPill("${section.articulos.size} artículos")
                    InfoPill("${section.contadorImagen} imágenes")
                    InfoPill("${section.soundtracks.size} audios")
                }
            }
        }
    }
}

@Composable
private fun IntroVideoCard(onClick: () -> Unit) {
    MuseoCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { contentDescription = "Ver video de bienvenida: amanecer sobre Guiza, 14 segundos" }
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            PyramidScene(Modifier.fillMaxSize())
            Box(
                Modifier
                    .align(Alignment.Center)
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
            }
            Text(
                "Amanecer sobre Guiza · 14 s",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun WelcomeDialog(
    selected: GrupoEdad,
    onSelect: (GrupoEdad) -> Unit,
    onStart: (watchIntro: Boolean) -> Unit,
    onAccessibility: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onStart(false) },
        title = { Text("Bienvenido al museo", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("¿Quién nos visita? Adaptaremos los textos y las narraciones. Puedes cambiarlo en cualquier momento.")
                GrupoEdad.entries.forEach { age ->
                    val isSel = age == selected
                    OutlinedButton(
                        onClick = { onSelect(age) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .semantics { contentDescription = "${age.etiqueta}. ${age.descripcion}" + if (isSel) ". Seleccionado" else "" },
                        border = androidx.compose.foundation.BorderStroke(
                            if (isSel) 3.dp else 1.dp,
                            if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Text(age.glifo, fontFamily = HieroglyphFamily, fontSize = 22.sp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(age.etiqueta, style = MaterialTheme.typography.titleMedium)
                            Text(age.descripcion, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                TextButton(onClick = onAccessibility, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.AccessibilityNew, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Primero, ajustar texto, contraste y audio")
                }
            }
        },
        confirmButton = {
            Button(onClick = { onStart(true) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Ver bienvenida") }
        },
        dismissButton = {
            TextButton(onClick = { onStart(false) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Entrar") }
        }
    )
}
