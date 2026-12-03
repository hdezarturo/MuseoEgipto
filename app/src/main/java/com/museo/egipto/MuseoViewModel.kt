package com.museo.egipto

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.museo.egipto.audio.AudioDescriber
import com.museo.egipto.audio.SoundscapePlayer
import com.museo.egipto.data.AppSettings
import com.museo.egipto.data.ContenidoMuseo

import com.museo.egipto.data.Seccion

import com.museo.egipto.data.SettingsRepository
import com.museo.egipto.data.SoundTrack
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MuseoViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = SettingsRepository(app)
    val settings: StateFlow<AppSettings> = repo.settings

    val describer = AudioDescriber(app)
    val sounds = SoundscapePlayer(app)

    /** Indica si la app está visible; evita reproducir audio en segundo plano. */
    private var foreground = false

    /** Mientras se ve un documental, la música ambiental no se reanuda sola. */
    private var watchingVideo = false

    init {
        viewModelScope.launch {
            var previous: Boolean? = null
            settings.collect { s ->
                describer.speechRate = s.speechRate
                sounds.setVolume(s.soundscapeVolume)
                if (previous != null && previous != s.soundscape) {
                    if (s.soundscape && foreground && !watchingVideo) {
                        if (sounds.current.value != null) sounds.resume() else sounds.play(ContenidoMuseo.homeAmbient)
                    } else if (!s.soundscape) {
                        sounds.pause()
                    }
                }
                previous = s.soundscape
            }
        }
        viewModelScope.launch {
            describer.speakingKey.collect { key -> sounds.duck(key != null) }
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) = repo.update(transform)
    fun resetSettings() = repo.reset()

    // ---------------------------------------------------------------- narración
    fun toggleSpeak(key: String, text: String) = describer.toggle(key, text)
    fun speak(key: String, text: String) = describer.speak(key, text)
    fun stopSpeaking() = describer.stop()

    // ---------------------------------------------------------------- paisaje sonoro
    private fun canAutoPlay() = settings.value.soundscape && foreground && !watchingVideo

    /** Al entrar a una sala inicia su ambiente, salvo que ya suene una pista de esa sala. */
    fun enterSection(section: Seccion) {
        if (!canAutoPlay()) return
        val current = sounds.current.value
        if (current == null || section.soundtracks.none { it.id == current.id }) {
            sounds.play(section.soundtracks.first())
        } else {
            sounds.resume()
        }
    }

    fun enterHome() {
        if (!canAutoPlay()) return
        if (sounds.current.value == null) sounds.play(ContenidoMuseo.homeAmbient) else sounds.resume()
    }

    fun toggleTrack(track: SoundTrack) {
        if (!settings.value.soundscape) updateSettings { it.copy(soundscape = true) }
        sounds.toggle(track)
    }

    fun pauseForVideo() {
        watchingVideo = true
        sounds.pause()
        describer.stop()
    }

    fun resumeAfterVideo() {
        watchingVideo = false
        if (canAutoPlay() && sounds.current.value != null) sounds.resume()
    }

    fun onAppForeground() {
        foreground = true
        if (!canAutoPlay()) return
        if (sounds.current.value == null) sounds.play(ContenidoMuseo.homeAmbient) else sounds.resume()
    }

    fun onAppBackground() {
        foreground = false
        sounds.pause()
        describer.stop()
    }

    fun feedback() {
        if (settings.value.uiSounds) sounds.playChime()
    }

    override fun onCleared() {
        describer.shutdown()
        sounds.release()
    }
}
