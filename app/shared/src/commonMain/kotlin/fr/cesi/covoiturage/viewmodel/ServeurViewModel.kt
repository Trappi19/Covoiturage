package fr.cesi.covoiturage.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.cesi.covoiturage.data.api.ApiResult
import fr.cesi.covoiturage.data.repository.AuthRepository
import fr.cesi.covoiturage.data.session.SessionStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ServeurUiState(
    val url: String,
    val parDefaut: String,
    val test: Boolean = false,
    val resultat: String? = null,
    val succes: Boolean = false,
    val enregistre: Boolean = false,
)

/** Choix de l'adresse de l'API (émulateur, téléphone en Wi-Fi ou en USB). */
class ServeurViewModel(
    private val session: SessionStore,
    private val auth: AuthRepository,
) : ViewModel() {
    private val _etat = MutableStateFlow(ServeurUiState(session.apiUrl.value, session.apiUrlParDefaut))
    val etat: StateFlow<ServeurUiState> = _etat.asStateFlow()

    fun modifierUrl(url: String) = _etat.update { it.copy(url = url, resultat = null, succes = false) }

    fun parDefaut() = modifierUrl(session.apiUrlParDefaut)

    /** Teste GET /health puis enregistre l'adresse si le serveur répond. */
    fun testerEtEnregistrer() {
        val url = _etat.value.url.trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            _etat.update { it.copy(resultat = "L'adresse doit commencer par http:// (ex. http://192.168.1.20:8080)", succes = false) }
            return
        }
        _etat.update { it.copy(test = true, resultat = null) }
        viewModelScope.launch {
            when (val r = auth.testerServeur(url)) {
                is ApiResult.Success -> _etat.update {
                    it.copy(test = false, succes = true, enregistre = true, resultat = if (r.data.database == "UP") "Serveur joignable ✓" else "Serveur joignable, mais la base de données ne répond pas")
                }
                is ApiResult.Failure -> _etat.update { it.copy(test = false, succes = false, resultat = r.error.message) }
            }
        }
    }

    /** Enregistre sans test (serveur pas encore démarré). */
    fun enregistrerSansTester() {
        session.changerApiUrl(_etat.value.url)
        _etat.update { it.copy(enregistre = true) }
    }

    fun reinitialiser() {
        _etat.value = ServeurUiState(session.apiUrl.value, session.apiUrlParDefaut)
    }
}
