package com.drivenova.auto.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.audiofx.Equalizer
import android.view.KeyEvent
import com.drivenova.auto.model.EqPreset

class CarAudioController(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var equalizer: Equalizer? = null
    private var navDuckRequest: AudioFocusRequest? = null

    fun applyEqPreset(preset: EqPreset) {
        runCatching {
            if (equalizer == null) {
                equalizer = Equalizer(0, 0).apply { enabled = true }
            }
            val eq = equalizer ?: return
            val bands = eq.numberOfBands.toInt()
            for (i in 0 until bands) {
                val gain = preset.gainsMb.getOrElse(i) { 0 }.toShort()
                val clamped = gain.coerceIn(eq.bandLevelRange[0], eq.bandLevelRange[1])
                eq.setBandLevel(i.toShort(), clamped)
            }
        }
    }

    fun adjustMediaVolume(deltaSteps: Int): Int {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val target = (current + deltaSteps).coerceIn(0, max)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        return ((target.toFloat() / max.coerceAtLeast(1)) * 100).toInt()
    }

    fun getMediaVolumePercent(): Int {
        val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return ((current.toFloat() / max.coerceAtLeast(1)) * 100).toInt()
    }

    fun requestNavigationDucking() {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build()
        navDuckRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attrs)
            .build()
        navDuckRequest?.let { audioManager.requestAudioFocus(it) }
    }

    fun releaseNavigationDucking() {
        navDuckRequest?.let { audioManager.abandonAudioFocusRequest(it) }
    }

    fun pauseActiveMedia() {
        val down = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE)
        val up = KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE)
        audioManager.dispatchMediaKeyEvent(down)
        audioManager.dispatchMediaKeyEvent(up)
    }

    fun release() {
        releaseNavigationDucking()
        runCatching { equalizer?.release() }
        equalizer = null
    }
}
