package org.bangkkuser.cattennis

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

data class GameAssets(
    val cat: ImageBitmap,
    val racket: ImageBitmap,
    val ball: ImageBitmap,
)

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
        racket = decode("mainRacket.png"),
        ball = decode("tenisBall.png"),
    )
}
