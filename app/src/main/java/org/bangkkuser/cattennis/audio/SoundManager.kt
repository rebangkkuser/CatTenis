package org.bangkkuser.cattennis.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.annotation.RawRes
import org.bangkkuser.cattennis.R

enum class SoundEvent(
    @RawRes val resId: Int,
    val volume: Float = 1f,
    val rate: Float = 1f,
) {
    CLICK(R.raw.click, volume = 0.7f),
    RACKET_HIT(R.raw.racket_hit, volume = 0.9f),
    CAT_HIT(R.raw.cat_hit, volume = 0.85f),
    BOUNCE(R.raw.bounce, volume = 0.55f),
    MEOW(R.raw.meow, volume = 0.7f, rate = 1.02f),
    SCORE(R.raw.score, volume = 0.9f),
    POINT(R.raw.point, volume = 0.8f),
    WIN(R.raw.win, volume = 0.95f),
    LOSE(R.raw.lose, volume = 0.9f),
}

class SoundManager(context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(8)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val soundIds: Map<SoundEvent, Int> = SoundEvent.entries.associateWith { event ->
        pool.load(context.applicationContext, event.resId, 1)
    }

    fun play(event: SoundEvent, enabled: Boolean = true) {
        if (!enabled) return
        val id = soundIds[event] ?: return
        pool.play(id, event.volume, event.volume, 1, 0, event.rate)
    }

    fun release() {
        pool.release()
    }
}
