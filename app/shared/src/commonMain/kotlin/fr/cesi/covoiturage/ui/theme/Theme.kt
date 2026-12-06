package fr.cesi.covoiturage.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.materialkolor.PaletteStyle
import com.materialkolor.rememberDynamicColorScheme

/** Couleur de marque : toute la palette Material 3 (clair et sombre) en est dérivée. */
val CouleurMarque = Color(0xFF1B7F5C)

@Composable
fun CovoiturageTheme(
    sombre: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val schema = rememberDynamicColorScheme(
        seedColor = CouleurMarque,
        isDark = sombre,
        style = PaletteStyle.TonalSpot,
    )
    MaterialTheme(colorScheme = schema, content = content)
}
