package org.bangkkuser.cattennis

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import org.bangkkuser.cattennis.game.RacketSkin

data class GameAssets(
    val cat: ImageBitmap,
    val rackets: Map<RacketSkin, ImageBitmap>,
    val ball: ImageBitmap,
) {
    val defaultRacket: ImageBitmap get() = rackets.getValue(RacketSkin.CLASSIC)
    fun racket(skin: RacketSkin): ImageBitmap = rackets[skin] ?: defaultRacket
}

fun loadGameAssets(context: Context): GameAssets {
    val options = BitmapFactory.Options().apply { inScaled = false }
    fun decode(name: String): ImageBitmap {
        val stream = context.assets.open(name)
        val bitmap = stream.use { BitmapFactory.decodeStream(it, null, options) }
        requireNotNull(bitmap) { "Missing game asset: $name" }
        return bitmap.asImageBitmap()
    }
    return GameAssets(
        cat = decode("mainCat.png"),
        rackets = RacketSkin.entries.associateWith { skin ->
            decode("rackets/${skin.fileName}")
        },
        ball = decode("tenisBall.png"),
    )
}
