package com.museo.egipto.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.museo.egipto.MuseoViewModel
import com.museo.egipto.data.ContenidoMuseo
import com.museo.egipto.data.Documental

import com.museo.egipto.data.VideoSource
import com.museo.egipto.ui.components.SeleccionEdad
import com.museo.egipto.ui.components.GoldDivider
import com.museo.egipto.ui.components.InfoPill
import com.museo.egipto.ui.components.EncabezadoMuseo
import com.museo.egipto.ui.components.ReadingColumn
import com.museo.egipto.ui.components.SpeakButton
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

@Composable
fun VideoScreen(vm: MuseoViewModel, documentaryId: String, onBack: () -> Unit, onOpenSettings: () -> Unit) {
    val doc = ContenidoMuseo.documentary(documentaryId)
    if (doc == null) {
        Text("Documental no encontrado", modifier = Modifier.padding(24.dp))
        return
    }
    val settings by vm.settings.collectAsState()
    val speaking by vm.describer.speakingKey.collectAsState()
    val context = LocalContext.current
    val key = "doc:${doc.id}"

    // La música ambiental y la narración se detienen mientras se ve el documental
    DisposableEffect(Unit) {
        vm.pauseForVideo()
        onDispose { vm.resumeAfterVideo() }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { EncabezadoMuseo(title = "Documental", onBack = onBack, onAccessibility = onOpenSettings) }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
            ) {
                when (val src = doc.fuente) {
                    is VideoSource.Local -> LocalVideoPlayer(src.resId, doc.titulo)
                    is VideoSource.YouTube -> YouTubeVideoPlayer(src.videoId, doc.titulo)
                }
            }
            ReadingColumn {
                Column(Modifier.padding(16.dp)) {
                    Text(doc.titulo, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(6.dp))
                    InfoPill("${doc.produjo} · ${doc.duracion}")
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Idioma: ${doc.lenguaje}. " +
                            if (doc.fuente is VideoSource.YouTube) "Activa los subtítulos con el botón CC del reproductor." else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    GoldDivider()
                    SeleccionEdad(settings.ageGroup, onSelect = { edad -> vm.updateSettings { it.copy(ageGroup = edad) } })
                    Spacer(Modifier.height(10.dp))
                    Text(doc.resumen.forAge(settings.ageGroup), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(10.dp))
                    SpeakButton(
                        label = "Escuchar resumen",
                        speaking = speaking == key,
                        onClick = { vm.toggleSpeak(key, "${doc.titulo}. ${doc.produjo}. ${doc.resumen.forAge(settings.ageGroup)}") }
                    )
                    if (doc.fuente is VideoSource.YouTube) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = {
                                val id = (doc.fuente as VideoSource.YouTube).videoId
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$id")))
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.Language, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Abrir en la app de YouTube")
                        }
                    }
                    OtherDocumentaries(doc)
                }
            }
        }
    }
}

@Composable
private fun OtherDocumentaries(current: Documental) {
    val others = ContenidoMuseo.documentales.filter { it.id != current.id }
    if (others.isEmpty()) return
    GoldDivider()
    Text("Más documentales del museo", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
    others.forEach {
        Text(
            "• ${it.titulo} (${ContenidoMuseo.Seccion(it.seccionId).titulo})",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

/** Video local de res/raw reproducido con Media3 ExoPlayer y sus controles accesibles. */
@Composable
private fun LocalVideoPlayer(resId: Int, title: String) {
    val context = LocalContext.current
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse("android.resource://${context.packageName}/$resId")))
            prepare()
            playWhenReady = true
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        // Pausa el video si la app pasa a segundo plano
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) player.pause()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.release()
        }
    }
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = true
                contentDescription = "Reproductor de video: $title"
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .semantics { contentDescription = "Reproductor de video: $title" }
    )
}

/** Documental de YouTube con el reproductor IFrame oficial envuelto en una vista nativa. */
@Composable
private fun YouTubeVideoPlayer(videoId: String, title: String) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val view = remember { mutableListOf<YouTubePlayerView>() }
    DisposableEffect(lifecycleOwner) {
        onDispose {
            view.forEach {
                lifecycleOwner.lifecycle.removeObserver(it)
                // Si la actividad ya se destruyó, la propia vista se liberó al recibir ON_DESTROY
                if (lifecycleOwner.lifecycle.currentState != Lifecycle.State.DESTROYED) it.release()
            }
        }
    }
    Box(contentAlignment = Alignment.Center) {
        Icon(Icons.Filled.Movie, contentDescription = null, tint = Color.White.copy(alpha = 0.4f))
        AndroidView(
            factory = { ctx ->
                YouTubePlayerView(ctx).apply {
                    contentDescription = "Reproductor de YouTube: $title"
                    lifecycleOwner.lifecycle.addObserver(this)
                    addYouTubePlayerListener(object : AbstractYouTubePlayerListener() {
                        override fun onReady(youTubePlayer: YouTubePlayer) {
                            youTubePlayer.cueVideo(videoId, 0f)
                        }
                    })
                    view += this
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )
    }
}
