package fr.cesi.covoiturage.data.session

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Données persistées sur l'appareil : token JWT et adresse du serveur.
 * Le token n'est jamais affiché ni loggé.
 */
class SessionStore(
    private val settings: Settings,
    /** URL par défaut, fournie par la plateforme (BuildConfig Android, constante iOS). */
    val apiUrlParDefaut: String,
) {
    private val _token = MutableStateFlow(settings.getStringOrNull(CLE_TOKEN))
    val token: StateFlow<String?> = _token.asStateFlow()

    private val _apiUrl = MutableStateFlow(settings.getStringOrNull(CLE_URL) ?: apiUrlParDefaut)
    val apiUrl: StateFlow<String> = _apiUrl.asStateFlow()

    /** Vrai quand la dernière déconnexion vient d'un token expiré (message à afficher sur l'écran de connexion). */
    private val _sessionExpiree = MutableStateFlow(false)
    val sessionExpiree: StateFlow<Boolean> = _sessionExpiree.asStateFlow()

    fun enregistrerToken(token: String) {
        settings.putString(CLE_TOKEN, token)
        _sessionExpiree.value = false
        _token.value = token
    }

    fun deconnecter(expiree: Boolean = false) {
        settings.remove(CLE_TOKEN)
        _sessionExpiree.value = expiree
        _token.value = null
    }

    fun messageExpirationAffiche() {
        _sessionExpiree.value = false
    }

    fun changerApiUrl(url: String) {
        val propre = url.trim().trimEnd('/')
        if (propre == apiUrlParDefaut) settings.remove(CLE_URL) else settings.putString(CLE_URL, propre)
        _apiUrl.value = propre
    }

    private companion object {
        const val CLE_TOKEN = "jwt"
        const val CLE_URL = "api_url"
    }
}
