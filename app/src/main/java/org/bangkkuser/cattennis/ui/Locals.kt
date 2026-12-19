package org.bangkkuser.cattennis.ui

import androidx.compose.runtime.staticCompositionLocalOf
import org.bangkkuser.cattennis.GameAssets
import org.bangkkuser.cattennis.audio.SoundManager
import org.bangkkuser.cattennis.data.AppPreferences

val LocalGameAssets = staticCompositionLocalOf<GameAssets> {
    error("GameAssets not provided")
}

val LocalSound = staticCompositionLocalOf<SoundManager> {
    error("SoundManager not provided")
}

val LocalPrefs = staticCompositionLocalOf<AppPreferences> {
    error("AppPreferences not provided")
}
