package fr.cesi.covoiturage

import androidx.compose.runtime.Composable
import fr.cesi.covoiturage.ui.navigation.AppNavigation
import fr.cesi.covoiturage.ui.theme.CovoiturageTheme

/** Point d'entrée commun Android / iOS (Koin doit avoir été initialisé via initKoin). */
@Composable
fun App() {
    CovoiturageTheme {
        AppNavigation()
    }
}
