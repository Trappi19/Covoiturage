package fr.cesi.covoiturage.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.cesi.covoiturage.data.api.ApiResult
import fr.cesi.covoiturage.data.repository.ProfilRepository
import fr.cesi.covoiturage.data.repository.ReferentielRepository
import fr.cesi.covoiturage.dto.EntrepriseDto
import fr.cesi.covoiturage.dto.SalarieDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AccueilUiState(
    val profil: SalarieDto? = null,
    val entreprise: EntrepriseDto? = null,
    val rafraichissement: Boolean = false,
    val erreur: String? = null,
)

class AccueilViewModel(
    private val profilRepo: ProfilRepository,
    private val referentiel: ReferentielRepository,
) : ViewModel() {
    private val entreprise = MutableStateFlow<EntrepriseDto?>(null)
    private val rafraichissement = MutableStateFlow(false)
    private val erreur = MutableStateFlow<String?>(null)

    val etat: StateFlow<AccueilUiState> = combine(profilRepo.profil, entreprise, rafraichissement, erreur) { p, e, r, err ->
        AccueilUiState(p, e, r, err)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccueilUiState(profilRepo.profil.value))

    init {
        rafraichir(silencieux = profilRepo.profil.value != null)
    }

    fun rafraichir(silencieux: Boolean = false) {
        if (rafraichissement.value) return
        rafraichissement.value = !silencieux
        viewModelScope.launch {
            val p = if (silencieux) null else profilRepo.rafraichir()
            val e = referentiel.entreprise()
            if (e is ApiResult.Success) entreprise.value = e.data
            erreur.value = ((p as? ApiResult.Failure) ?: (e as? ApiResult.Failure))?.error?.message
            rafraichissement.value = false
        }
    }

    fun erreurAffichee() {
        erreur.value = null
    }
}
