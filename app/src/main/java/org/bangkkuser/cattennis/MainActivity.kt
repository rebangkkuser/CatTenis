package org.bangkkuser.cattennis

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.bangkkuser.cattennis.data.AppPreferences
import org.bangkkuser.cattennis.ui.CatTennisTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        val prefs = newBase.getSharedPreferences(AppPreferences.PREFS_NAME, Context.MODE_PRIVATE)
        val language = AppPreferences.canonicalLanguage(
            prefs.getString(AppPreferences.KEY_LANGUAGE, AppPreferences.LANGUAGE_AUTO),
        )
        val locale = when (language) {
            AppPreferences.LANGUAGE_EN -> Locale.forLanguageTag("en")
            AppPreferences.LANGUAGE_PT_BR -> Locale.forLanguageTag("pt-BR")
            AppPreferences.LANGUAGE_PT_PT -> Locale.forLanguageTag("pt-PT")
            else -> null
        }
        val context = if (locale != null) {
            val configuration = Configuration(newBase.resources.configuration)
            configuration.setLocale(locale)
            newBase.createConfigurationContext(configuration)
        } else {
            newBase
        }
        super.attachBaseContext(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val assets by produceState<GameAssets?>(initialValue = null) {
                value = withContext(Dispatchers.IO) {
                    loadGameAssets(context.applicationContext)
                }
            }
            CatTennisTheme {
                val loaded = assets
                if (loaded == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    CatTennisApp(loaded)
                }
            }
        }
    }
}
