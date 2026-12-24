package com.SysArchX.calculadora.data.system

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.SysArchX.calculadora.R

/** Toca o som de clique oficial do iOS (UISounds/key_press_click.ogg) em res/raw/click.ogg. */
class ClickSoundPlayer(context: Context) {

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val soundId: Int = try {
        soundPool.load(context, R.raw.click, 1)
    } catch (_: Throwable) {
        0
    }

    fun play() {
        if (soundId != 0) {
            try {
                soundPool.play(soundId, 0.45f, 0.45f, 1, 0, 1f)
            } catch (_: Throwable) {
                // som é opcional
            }
        }
    }

    fun release() {
        try {
            soundPool.release()
        } catch (_: Throwable) {
            // ignora
        }
    }
}
