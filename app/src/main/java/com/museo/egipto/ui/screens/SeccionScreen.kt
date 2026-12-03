package com.museo.egipto.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.museo.egipto.MuseoViewModel
import com.museo.egipto.data.ContenidoMuseo
import com.museo.egipto.data.MuseoImagen

import com.museo.egipto.data.Seccion
import com.museo.egipto.data.SeccionId
import com.museo.egipto.ui.components.SeleccionEdad
import com.museo.egipto.ui.components.InfoPill
import com.museo.egipto.ui.components.MuseoCard
import com.museo.egipto.ui.components.EncabezadoMuseo
import com.museo.egipto.ui.components.MuseoFoto
import com.museo.egipto.ui.components.NowPlayingBar
import com.museo.egipto.ui.components.ReadingColumn
import com.museo.egipto.ui.components.SeccionEtiqueta
import com.museo.egipto.ui.components.SoundTrackRow
import com.museo.egipto.ui.components.SpeakButton
import com.museo.egipto.ui.theme.LocalMuseumExtras

/** Todas las imágenes de la sala en orden (las usa la galería a pantalla completa). */
val Seccion.allImages: List<MuseoImagen> get() = articulos.flatMap { it.imagenes }

/** Posición de una imagen de un artículo dentro de [allImages]. */
fun Seccion.flatImageIndex(articleIndex: Int, imageIndex: Int): Int =
    articulos.take(articleIndex).sumOf { it.imagenes.size } + imageIndex

@Composable
fun SectionScreen(
    vm: MuseoViewModel,
    sectionId: SeccionId,
    onBack: () -> Unit,
    onOpenArticle: (Int) -> Unit,
    onOpenGallery: (Int) -> Unit,
    onOpenVideo: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val section = ContenidoMuseo.Seccion(sectionId)
    val settings by vm.settings.collectAsState()
    val speaking by vm.describer.speakingKey.collectAsState()
    val current by vm.sounds.current.collectAsState()
    val playing by vm.sounds.isPlaying.collectAsState()
    val introKey = "sec:${section.id}"

    LaunchedEffect(section.id) { vm.enterSection(section) }
    DisposableEffect(Unit) { onDispose { if (vm.describer.speakingKey.value == introKey) vm.stopSpeaking() } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { EncabezadoMuseo(title = "Sala · ${section.titulo}", onBack = onBack, onAccessibility = onOpenSettings) },
        bottomBar = {
            NowPlayingBar(current, playing, onToggle = { current?.let { vm.toggleTrack(it) } }, onStop = { vm.sounds.stop() })
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding() + 24.dp)
        ) {
            item {
                ReadingColumn {
                    Column(Modifier.padding(16.dp)) {
                        MuseoFoto(
                            section.cover, width = 1280,
                            contentDescription = section.cover.titulo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(section.subtitulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(6.dp))
                        Text(section.intro.forAge(settings.ageGroup), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                        Spacer(Modifier.height(10.dp))
                        SpeakButton(
                            label = "Escuchar introducción",
                            speaking = speaking == introKey,
                            onClick = {
                                vm.toggleSpeak(
                                    introKey,
                                    "Sala ${section.titulo}. ${section.subtitulo}. ${section.intro.forAge(settings.ageGroup)} " +
                                        "Esta sala tiene ${section.articulos.size} artículos, ${section.contadorImagen} imágenes, " +
                                        "${section.soundtracks.size} audios y documentales en video."
                                )
                            }
                        )
                        Spacer(Modifier.height(12.dp))
                        SeleccionEdad(settings.ageGroup, onSelect = { age -> vm.updateSettings { it.copy(ageGroup = age) } })
                    }
                }
            }

            // --------------------------------------------------------------- artículos
            item { ReadingColumn { SeccionEtiqueta("Artículos", modifier = Modifier.padding(horizontal = 16.dp)) } }
            section.articulos.forEachIndexed { index, article ->
                item(key = article.id) {
                    ReadingColumn {
                        MuseoCard(
                            onClick = { onOpenArticle(index) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 5.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Artículo ${index + 1} de ${section.articulos.size}: ${article.titulo}. ${article.periodo}. ${article.imagenes.size} imágenes."
                                }
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                MuseoFoto(
                                    article.imagenes.first(), width = 500, contentDescription = null,
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clip(RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp))
                                )
                                Column(
                                    Modifier
                                        .weight(1f)
                                        .padding(12.dp)
                                ) {
                                    Text(article.titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                    Text(article.periodo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(4.dp))
                                    InfoPill("${article.imagenes.size} " + if (article.imagenes.size == 1) "imagen" else "imágenes")
                                }
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null,
                                    tint = LocalMuseumExtras.current.accent, modifier = Modifier.padding(end = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // --------------------------------------------------------------- galería
            item {
                ReadingColumn {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        SeccionEtiqueta("Galería (${section.contadorImagen} imágenes)", glyph = "𓂀")
                        Text(
                            "Toca una imagen para verla en pantalla completa, ampliarla y escuchar su descripción.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        val images = section.allImages
                        images.chunked(2).forEachIndexed { row, pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
                                pair.forEachIndexed { col, img ->
                                    val flat = row * 2 + col
                                    MuseoCard(
                                        onClick = { onOpenGallery(flat) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .semantics(mergeDescendants = true) {
                                                contentDescription = "Imagen ${flat + 1} de ${images.size}: ${img.titulo}. Toca para ampliar."
                                            }
                                    ) {
                                        Column {
                                            MuseoFoto(
                                                img, width = 500, contentDescription = null,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(1f)
                                            )
                                            Text(
                                                img.titulo, style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface, maxLines = 2,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }
                                if (pair.size == 1) Box(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // --------------------------------------------------------------- sonidos
            item {
                ReadingColumn {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        SeccionEtiqueta("Sonidos de la sala", glyph = "𓄤")
                        Text(
                            "Paisajes sonoros y música original inspirada en los instrumentos egipcios. Suenan en bucle mientras recorres el museo; la música baja sola cuando habla la narración.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        section.soundtracks.forEach { track ->
                            SoundTrackRow(track, isCurrent = current?.id == track.id, playing = playing) { vm.toggleTrack(track) }
                        }
                    }
                }
            }

            // --------------------------------------------------------------- documentales
            item {
                ReadingColumn {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        SeccionEtiqueta("Documentales", glyph = "𓊝")
                        ContenidoMuseo.documentariesFor(section.id).forEach { doc ->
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
                                        Text(doc.resumen.forAge(settings.ageGroup), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text("${doc.produjo} · ${doc.duracion}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
