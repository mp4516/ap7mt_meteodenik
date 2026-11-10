package cz.utb.meteodenik.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun WeatherTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (dark) darkColorScheme(primary = Color(0xFF9AD5BF)) else lightColorScheme(
        primary = Color(0xFF23685C), primaryContainer = Color(0xFFD8EEE3),
        background = Color(0xFFF7F8F3), surface = Color(0xFFF7F8F3))
    MaterialTheme(colorScheme = colors, content = content)
}
