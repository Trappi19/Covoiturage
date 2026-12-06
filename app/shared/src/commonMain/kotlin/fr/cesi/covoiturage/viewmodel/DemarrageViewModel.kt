package fr.cesi.covoiturage.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.cesi.covoiturage.data.api.ApiError
import fr.cesi.covoiturage.data.api.ApiResult
import fr.cesi.covoiturage.data.repository.AuthRepository
import fr.cesi.covoiturage.data.repository.ProfilRepository
import fr.cesi.covoiturage.data.session.SessionStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DemarrageUiState {
    data object Chargement : DemarrageUiState
    data object VersConnexion : DemarrageUiState
    data object VersAccueil : DemarrageUiState
    data class Erreur(val message: String) : DemarrageUiState
}

/** Au lancement : session existante → vérification du token via GET /me, sinon écran de connexion. */
class DemarrageViewModel(
    private val session: SessionStore,
    private val profil: ProfilRepository,
    private val auth: AuthRepository,
) : ViewModel() {
    private val _etat = MutableStateFlow<DemarrageUiState>(DemarrageUiState.Chargement)
    val etat: StateFlow<DemarrageUiState> = _etat.asStateFlow()

    init {
        verifier()
    }

    fun verifier() {
        if (session.token.value == null) {
            _etat.value = DemarrageUiState.VersConnexion
            return
        }
        _etat.value = DemarrageUiState.Chargement
        viewModelScope.launch {
            _etat.value = when (val r = profil.rafraichir()) {
                is ApiResult.Success -> DemarrageUiState.VersAccueil
                is ApiResult.Failure ->
                    if (r.error is ApiError.SessionExpiree) DemarrageUiState.VersConnexion
                    else DemarrageUiState.Erreur(r.error.message)
            }
        }
    }

    fun deconnecter() {
        auth.deconnecter()
        _etat.value = DemarrageUiState.VersConnexion
    }
}
