package com.museo.egipto.data

import android.net.Uri
import androidx.annotation.RawRes

/** Público al que se adapta el contenido educativo. */
enum class GrupoEdad(val etiqueta: String, val glifo: String, val descripcion: String) {
    NINOS("Niños", "𓃭", "6 a 11 años: frases cortas y curiosidades"),
    ADOLESCENTES("Adolescentes", "𓅓", "12 a 17 años: contexto histórico y datos"),
    ADULTOS("Adultos", "𓁹", "18+: análisis, cronología y debate académico")
}

enum class SeccionId { VIDA_COTIDIANA, ARQUITECTURA, ARTE }

/** Imagen de alta resolución con su audiodescripción detallada y créditos. */
data class MuseoImagen(
    val nombreArchivo: String,
    val titulo: String,
    val audioDescripcion: String,
    val credito: String
) {
    /** URL de Wikimedia Commons escalada a un ancho estándar de miniatura (500, 960, 1280 o 1920 px). */
    fun url(width: Int = 1280): String =
        "https://commons.wikimedia.org/wiki/Special:FilePath/${Uri.encode(nombreArchivo)}?width=$width"
}

/** Texto adaptado a cada grupo de edad. */
data class EdadTexto(val ninos: String, val adolescentes: String, val adultos: String) {
    fun forAge(edad: GrupoEdad) = when (edad) {
        GrupoEdad.NINOS -> ninos
        GrupoEdad.ADOLESCENTES -> adolescentes
        GrupoEdad.ADULTOS -> adultos
    }
}

data class Articulo(
    val id: String,
    val titulo: String,
    val periodo: String,
    val contenido: EdadTexto,
    val datoImportante: List<String>,
    val datoCurioso: String,
    val imagenes: List<MuseoImagen>
)

enum class AudioKind(val label: String) { AMBIENTE("Sonido ambiental"), MUSICA("Música tradicional") }

data class SoundTrack(
    val id: String,
    @RawRes val resId: Int,
    val title: String,
    val kind: AudioKind,
    val description: String
)

/** Fuente de un documental: YouTube o recurso local en res/raw. */
sealed interface VideoSource {
    data class YouTube(val videoId: String) : VideoSource
    data class Local(@RawRes val resId: Int) : VideoSource
}

data class Documental(
    val id: String,
    val seccionId: SeccionId,
    val titulo: String,
    val produjo: String,
    val lenguaje: String,
    val duracion: String,
    val fuente: VideoSource,
    val resumen: EdadTexto
)

data class Seccion(
    val id: SeccionId,
    val titulo: String,
    val subtitulo: String,
    val glifo: String,
    val intro: EdadTexto,
    val cover: MuseoImagen,
    val articulos: List<Articulo>,
    val soundtracks: List<SoundTrack>
) {
    val contadorImagen: Int get() = articulos.sumOf { it.imagenes.size }
}
