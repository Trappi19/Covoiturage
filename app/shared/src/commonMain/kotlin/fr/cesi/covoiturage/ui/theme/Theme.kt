package fr.cesi.covoiturage.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import fr.cesi.covoiturage.ui.xp.XpTheme

/** Thème de l'app : direction artistique « bureau des années 2000 » (voir ui/xp), clair ou sombre. */
@Composable
fun CovoiturageTheme(
    sombre: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) = XpTheme(sombre, content)
