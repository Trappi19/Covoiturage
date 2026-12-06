package fr.cesi.covoiturage

import androidx.compose.ui.window.ComposeUIViewController
import fr.cesi.covoiturage.di.initKoin
import platform.UIKit.UIViewController

/** URL par défaut sur iOS (simulateur sur le Mac qui fait tourner l'API) ; modifiable dans l'app. */
private const val API_URL_IOS = "http://localhost:8080"

fun MainViewController(): UIViewController {
    initKoin(API_URL_IOS)
    return ComposeUIViewController { App() }
}
