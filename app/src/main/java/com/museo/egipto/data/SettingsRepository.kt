package com.museo.egipto.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Esquemas de color: dos temáticos y dos de alto contraste (WCAG AAA). */
enum class ContrastMode(val label: String, val description: String) {
    PAPIRO("Papiro", "Claro, cálido, colores de lapislázuli y oro"),
    NOCHE_NILO("Noche del Nilo", "Oscuro, reduce el brillo"),
    ALTO_CONTRASTE_OSCURO("Alto contraste oscuro", "Amarillo y blanco sobre negro"),
    ALTO_CONTRASTE_CLARO("Alto contraste claro", "Negro sobre blanco, bordes gruesos")
}

data class AppSettings(
    val textScale: Float = 1f,
    val contrast: ContrastMode = ContrastMode.PAPIRO,
    val readableFont: Boolean = false,
    val boldText: Boolean = false,
    val autoAudioDescription: Boolean = false,
    val speechRate: Float = 1f,
    val soundscape: Boolean = true,
    val soundscapeVolume: Float = 0.5f,
    val uiSounds: Boolean = true,
    val haptics: Boolean = true,
    val ageGroup: GrupoEdad = GrupoEdad.ADOLESCENTES,
    val onboarded: Boolean = false
) {
    val isHighContrast: Boolean
        get() = contrast == ContrastMode.ALTO_CONTRASTE_OSCURO || contrast == ContrastMode.ALTO_CONTRASTE_CLARO
}

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("museo_ajustes", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun update(transform: (AppSettings) -> AppSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        save(next)
    }

    /** Restablece las preferencias pero conserva que el visitante ya vio la bienvenida. */
    fun reset() = update { AppSettings(onboarded = it.onboarded) }

    private fun load(): AppSettings {
        val d = AppSettings()
        return AppSettings(
            textScale = prefs.getFloat("textScale", d.textScale),
            contrast = runCatching { ContrastMode.valueOf(prefs.getString("contrast", d.contrast.name)!!) }.getOrDefault(d.contrast),
            readableFont = prefs.getBoolean("readableFont", d.readableFont),
            boldText = prefs.getBoolean("boldText", d.boldText),
            autoAudioDescription = prefs.getBoolean("autoAudio", d.autoAudioDescription),
            speechRate = prefs.getFloat("speechRate", d.speechRate),
            soundscape = prefs.getBoolean("soundscape", d.soundscape),
            soundscapeVolume = prefs.getFloat("soundscapeVolume", d.soundscapeVolume),
            uiSounds = prefs.getBoolean("uiSounds", d.uiSounds),
            haptics = prefs.getBoolean("haptics", d.haptics),
            ageGroup = runCatching { GrupoEdad.valueOf(prefs.getString("age", d.ageGroup.name)!!) }.getOrDefault(d.ageGroup),
            onboarded = prefs.getBoolean("onboarded", d.onboarded)
        )
    }

    private fun save(s: AppSettings) {
        prefs.edit()
            .putFloat("textScale", s.textScale)
            .putString("contrast", s.contrast.name)
            .putBoolean("readableFont", s.readableFont)
            .putBoolean("boldText", s.boldText)
            .putBoolean("autoAudio", s.autoAudioDescription)
            .putFloat("speechRate", s.speechRate)
            .putBoolean("soundscape", s.soundscape)
            .putFloat("soundscapeVolume", s.soundscapeVolume)
            .putBoolean("uiSounds", s.uiSounds)
            .putBoolean("haptics", s.haptics)
            .putString("age", s.ageGroup.name)
            .putBoolean("onboarded", s.onboarded)
            .apply()
    }
}
