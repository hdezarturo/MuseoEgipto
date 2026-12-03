package com.museo.egipto.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.museo.egipto.MuseoViewModel

import com.museo.egipto.data.ContrastMode
import com.museo.egipto.data.GrupoEdad
import com.museo.egipto.ui.components.MuseoCard
import com.museo.egipto.ui.components.EncabezadoMuseo
import com.museo.egipto.ui.components.ReadingColumn
import com.museo.egipto.ui.components.SeccionEtiqueta
import com.museo.egipto.ui.components.SpeakButton
import com.museo.egipto.ui.theme.schemeFor
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(vm: MuseoViewModel, onBack: () -> Unit) {
    val s by vm.settings.collectAsState()
    val speaking by vm.describer.speakingKey.collectAsState()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { EncabezadoMuseo(title = "Accesibilidad y preferencias", onBack = onBack) }
    ) { padding ->
        ReadingColumn(Modifier.padding(padding)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // ---------------------------------------------------------- edad
                SeccionEtiqueta("¿Quién visita?", glyph = "𓀀")
                Column(Modifier.selectableGroup()) {
                    GrupoEdad.entries.forEach { age ->
                        RadioRow(
                            selected = s.ageGroup == age,
                            title = age.etiqueta,
                            subtitle = age.descripcion,
                            onClick = { vm.updateSettings { it.copy(ageGroup = age) } }
                        )
                    }
                }

                // ---------------------------------------------------------- texto
                SeccionEtiqueta("Tamaño del texto", glyph = "𓏞")
                MuseoCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Así se verá el texto de los artículos. El faraón Keops mandó construir la Gran Pirámide hace unos 4 500 años.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { vm.updateSettings { it.copy(textScale = (it.textScale - 0.1f).coerceAtLeast(TEXT_SCALE_MIN)) } },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .semantics { contentDescription = "Reducir texto" }
                            ) { Text("A−") }
                            Slider(
                                value = s.textScale,
                                onValueChange = { v -> vm.updateSettings { it.copy(textScale = v) } },
                                valueRange = TEXT_SCALE_MIN..TEXT_SCALE_MAX,
                                steps = 22,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp)
                                    .semantics {
                                        contentDescription = "Tamaño del texto"
                                        stateDescription = "${(s.textScale * 100).roundToInt()} por ciento"
                                    }
                            )
                            OutlinedButton(
                                onClick = { vm.updateSettings { it.copy(textScale = (it.textScale + 0.1f).coerceAtMost(TEXT_SCALE_MAX)) } },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .semantics { contentDescription = "Aumentar texto" }
                            ) { Text("A+") }
                        }
                        Text(
                            "${(s.textScale * 100).roundToInt()} % · se suma al tamaño de fuente de tu teléfono. También puedes pellizcar el texto de un artículo.",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                ToggleRow("Fuente de lectura fácil", "Cambia la tipografía decorativa por una sans serif muy legible", s.readableFont) { v ->
                    vm.updateSettings { it.copy(readableFont = v) }
                }
                ToggleRow("Texto en negrita", "Aumenta el grosor de las letras para mejorar la lectura", s.boldText) { v ->
                    vm.updateSettings { it.copy(boldText = v) }
                }

                // ---------------------------------------------------------- contraste
                SeccionEtiqueta("Colores y contraste", glyph = "𓇳")
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ContrastMode.entries.forEach { mode -> ContrastOption(mode, selected = s.contrast == mode) { vm.updateSettings { it.copy(contrast = mode) } } }
                }

                // ---------------------------------------------------------- audiodescripción
                SeccionEtiqueta("Audiodescripción y narración", glyph = "𓂋")
                ToggleRow(
                    "Describir imágenes automáticamente",
                    "En la galería, cada imagen se describe en voz alta al aparecer",
                    s.autoAudioDescription
                ) { v -> vm.updateSettings { it.copy(autoAudioDescription = v) } }
                Text("Velocidad de la voz: ${"%.1f".format(s.speechRate)}×", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 8.dp))
                Slider(
                    value = s.speechRate,
                    onValueChange = { v -> vm.updateSettings { it.copy(speechRate = v) } },
                    valueRange = 0.5f..1.8f,
                    steps = 12,
                    modifier = Modifier.semantics { contentDescription = "Velocidad de la voz" }
                )
                SpeakButton(
                    label = "Probar voz",
                    speaking = speaking == "test",
                    onClick = { vm.toggleSpeak("test", "Bienvenido al Museo Interactivo de Arte del Antiguo Egipto. Así sonará la narración y la audiodescripción de las imágenes.") }
                )
                Text(
                    "La voz usa el motor de texto a voz de tu teléfono. Si no se escucha en español, instala la voz «Español (México)» en Ajustes › Accesibilidad › Salida de texto a voz. Compatible con TalkBack.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )

                // ---------------------------------------------------------- sonido
                SeccionEtiqueta("Sonido", glyph = "𓄤")
                ToggleRow("Paisaje sonoro y música", "Ambiente y música de cada sala en bucle", s.soundscape) { v ->
                    vm.updateSettings { it.copy(soundscape = v) }
                }
                Text("Volumen del ambiente: ${(s.soundscapeVolume * 100).roundToInt()} %", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 8.dp))
                Slider(
                    value = s.soundscapeVolume,
                    onValueChange = { v -> vm.updateSettings { it.copy(soundscapeVolume = v) } },
                    enabled = s.soundscape,
                    modifier = Modifier.semantics { contentDescription = "Volumen del ambiente" }
                )
                ToggleRow("Sonidos de interfaz", "Un toque de sistro al cambiar de sala, artículo o imagen", s.uiSounds) { v ->
                    vm.updateSettings { it.copy(uiSounds = v) }
                }
                ToggleRow("Vibración", "Respuesta háptica al deslizar", s.haptics) { v ->
                    vm.updateSettings { it.copy(haptics = v) }
                }

                // ---------------------------------------------------------- guía de gestos
                SeccionEtiqueta("Gestos y sus alternativas", glyph = "𓂝")
                GestureGuide()

                Spacer(Modifier.height(20.dp))
                OutlinedButton(onClick = { vm.resetSettings() }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Icon(Icons.Filled.Restore, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Restablecer valores predeterminados")
                }
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun RadioRow(selected: Boolean, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(value = checked, onValueChange = onChange, role = Role.Switch)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun ContrastOption(mode: ContrastMode, selected: Boolean, onClick: () -> Unit) {
    val preview = schemeFor(mode)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                BorderStroke(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                RoundedCornerShape(12.dp)
            )
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(Modifier.width(8.dp))
        // Muestra de colores del esquema
        Box(
            Modifier
                .size(width = 64.dp, height = 44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(preview.background)
                .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
                .clearAndSetSemantics { },
            contentAlignment = Alignment.Center
        ) {
            Text("Aa", color = preview.onBackground, style = MaterialTheme.typography.titleMedium)
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(preview.primary)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(mode.label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
            Text(mode.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun GestureGuide() {
    val rows = listOf(
        Triple("Deslizar ← →", "Cambiar de sala, de artículo o de imagen", "Botones Anterior / Siguiente y flechas ‹ ›"),
        Triple("Pellizcar", "Ampliar una imagen (hasta 5×) o agrandar el texto", "Botones + / − / Ajustar y A− / A+"),
        Triple("Doble toque", "Ampliar 2.5× en el punto tocado", "Botón Acercar"),
        Triple("Arrastrar con zoom", "Recorrer los detalles de la imagen ampliada", "Acciones de TalkBack «Mover a la izquierda/derecha/arriba/abajo»"),
        Triple("Deslizar hacia abajo", "Cerrar la galería", "Botón ✕ o gesto «atrás» del sistema"),
        Triple("Tocar", "Seleccionar salas, artículos, imágenes y audios", "Compatible con TalkBack, Accesibilidad con interruptores y teclado")
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { (gesture, what, alternative) ->
            MuseoCard(
                Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) { }
            ) {
                Row(Modifier.padding(12.dp)) {
                    Icon(Icons.Filled.TouchApp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(gesture, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text(what, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        Text("Alternativa: $alternative", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
        Text(
            "Con TalkBack, en cada imagen de la galería abre el menú de acciones (desliza hacia arriba y a la derecha) para escuchar la descripción, cambiar de imagen, acercar, alejar o mover la vista.",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
