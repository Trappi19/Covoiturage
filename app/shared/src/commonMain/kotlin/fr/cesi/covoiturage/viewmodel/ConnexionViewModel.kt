package fr.cesi.covoiturage.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.cesi.covoiturage.data.api.ApiResult
import fr.cesi.covoiturage.data.repository.AuthRepository
import fr.cesi.covoiturage.data.session.SessionStore
import fr.cesi.covoiturage.regles.Validation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ConnexionUiState(
    val email: String = "",
    val motDePasse: String = "",
    val verifier: Boolean = false,
    val chargement: Boolean = false,
    val erreur: String? = null,
    val connecte: Boolean = false,
) {
    val erreurEmail: String? get() = if (verifier) Validation.email(email) else null
    val erreurMotDePasse: String? get() = if (verifier && motDePasse.isEmpty()) "Le mot de passe est obligatoire" else null
}

class ConnexionViewModel(
    private val auth: AuthRepository,
    private val session: SessionStore,
) : ViewModel() {
    private val _etat = MutableStateFlow(
        ConnexionUiState(erreur = if (session.sessionExpiree.value) "Votre session a expiré, veuillez vous reconnecter." else null)
    )
    val etat: StateFlow<ConnexionUiState> = _etat.asStateFlow()

    init {
        session.messageExpirationAffiche()
    }

    fun modifierEmail(v: String) = _etat.update { it.copy(email = v.trim(), erreur = null) }
    fun modifierMotDePasse(v: String) = _etat.update { it.copy(motDePasse = v, erreur = null) }

    fun connecter() {
        val e = _etat.value
        if (e.chargement) return
        _etat.update { it.copy(verifier = true) }
        if (_etat.value.erreurEmail != null || _etat.value.erreurMotDePasse != null) return

        _etat.update { it.copy(chargement = true, erreur = null) }
        viewModelScope.launch {
            when (val r = auth.connecter(e.email, e.motDePasse)) {
                is ApiResult.Success -> _etat.update { it.copy(chargement = false, connecte = true) }
                is ApiResult.Failure -> _etat.update { it.copy(chargement = false, erreur = r.error.message) }
            }
        }
    }
}
