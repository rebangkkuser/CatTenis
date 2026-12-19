package org.bangkkuser.cattennis.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC6F06A),
    onPrimary = Color(0xFF1A2E05),
    primaryContainer = Color(0xFF324D0E),
    onPrimaryContainer = Color(0xFFD9F99D),
    secondary = Color(0xFF8CE0B0),
    onSecondary = Color(0xFF06301C),
    secondaryContainer = Color(0xFF1B4630),
    onSecondaryContainer = Color(0xFFB6F2CE),
    tertiary = Color(0xFFFFB86B),
    onTertiary = Color(0xFF3B2200),
    tertiaryContainer = Color(0xFF55320A),
    onTertiaryContainer = Color(0xFFFFDCBE),
    background = Color(0xFF0F1A12),
    onBackground = Color(0xFFE8F5E9),
    surface = Color(0xFF14231A),
    onSurface = Color(0xFFE8F5E9),
    surfaceVariant = Color(0xFF1E3427),
    onSurfaceVariant = Color(0xFFB6CCBB),
    outline = Color(0xFF5A7563),
    outlineVariant = Color(0xFF2E4636),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF3F6B0F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC8F08F),
    onPrimaryContainer = Color(0xFF102000),
    secondary = Color(0xFF2E6B48),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFC0EFD3),
    onSecondaryContainer = Color(0xFF002114),
    tertiary = Color(0xFF8A5200),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDCBE),
    onTertiaryContainer = Color(0xFF2C1600),
    background = Color(0xFFF5F9EF),
    onBackground = Color(0xFF172014),
    surface = Color(0xFFF5F9EF),
    onSurface = Color(0xFF172014),
    surfaceVariant = Color(0xFFDCE8D7),
    onSurfaceVariant = Color(0xFF404F3E),
    outline = Color(0xFF707E6C),
    outlineVariant = Color(0xFFC0CCBC),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
)

@Composable
fun CatTennisTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
