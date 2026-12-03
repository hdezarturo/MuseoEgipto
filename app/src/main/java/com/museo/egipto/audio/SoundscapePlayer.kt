package com.museo.egipto.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import com.museo.egipto.R
import com.museo.egipto.data.SoundTrack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Reproduce los paisajes sonoros y la música de cada sala (MediaPlayer, en bucle)
 * y los efectos cortos de interfaz (SoundPool). Atenúa la música mientras habla la narración.
 */
class SoundscapePlayer(context: Context) {

    private val app = context.applicationContext
    private var player: MediaPlayer? = null

    private val _current = MutableStateFlow<SoundTrack?>(null)
    val current: StateFlow<SoundTrack?> = _current.asStateFlow()
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private var baseVolume = 0.5f
    private var ducked = false

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        ).build()
    private val chimeId = soundPool.load(app, R.raw.ui_toque, 1)

    fun play(track: SoundTrack) {
        if (_current.value?.id == track.id && player != null) {
            resume(); return
        }
        releasePlayer()
        player = MediaPlayer.create(app, track.resId)?.apply {
            isLooping = true
            applyVolume(this)
            start()
        }
        _current.value = track
        _isPlaying.value = player != null
    }

    fun toggle(track: SoundTrack) {
        if (_current.value?.id == track.id && _isPlaying.value) pause() else play(track)
    }

    fun pause() {
        player?.takeIf { it.isPlaying }?.pause()
        _isPlaying.value = false
    }

    fun resume() {
        player?.let { if (!it.isPlaying) it.start() }
        _isPlaying.value = player != null
    }

    fun stop() {
        releasePlayer()
        _current.value = null
        _isPlaying.value = false
    }

    fun setVolume(volume: Float) {
        baseVolume = volume.coerceIn(0f, 1f)
        player?.let { applyVolume(it) }
    }

    /** Baja el volumen mientras se reproduce la audiodescripción. */
    fun duck(enabled: Boolean) {
        ducked = enabled
        player?.let { applyVolume(it) }
    }

    fun playChime() {
        soundPool.play(chimeId, 0.5f, 0.5f, 1, 0, 1f)
    }

    private fun applyVolume(mp: MediaPlayer) {
        val v = if (ducked) baseVolume * 0.2f else baseVolume
        mp.setVolume(v, v)
    }

    private fun releasePlayer() {
        player?.run {
            runCatching { stop() }
            release()
        }
        player = null
    }

    fun release() {
        releasePlayer()
        soundPool.release()
    }
}
