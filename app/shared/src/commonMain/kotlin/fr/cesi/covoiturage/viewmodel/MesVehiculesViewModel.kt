package fr.cesi.covoiturage.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.cesi.covoiturage.data.api.ApiResult
import fr.cesi.covoiturage.data.repository.ProfilRepository
import fr.cesi.covoiturage.dto.VehiculeDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MesVehiculesUiState(
    val vehicules: List<VehiculeDto> = emptyList(),
    /** Identifiant du véhicule en cours de sélection comme véhicule affiché. */
    val enCours: Int? = null,
    val erreur: String? = null,
)

/** Liste des véhicules du salarié et choix du véhicule affiché sur le profil. */
class MesVehiculesViewModel(private val profil: ProfilRepository) : ViewModel() {
    private val enCours = MutableStateFlow<Int?>(null)
    private val erreur = MutableStateFlow<String?>(null)

    val etat: StateFlow<MesVehiculesUiState> = combine(profil.profil, enCours, erreur) { p, c, e ->
        MesVehiculesUiState(p?.vehicules.orEmpty(), c, e)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MesVehiculesUiState(profil.profil.value?.vehicules.orEmpty()))

    fun afficher(id: Int) {
        if (enCours.value != null || etat.value.vehicules.firstOrNull { it.id == id }?.principal == true) return
        enCours.value = id
        viewModelScope.launch {
            val r = profil.afficherVehicule(id)
            if (r is ApiResult.Failure) erreur.value = r.error.message
            enCours.value = null
        }
    }

    fun erreurAffichee() {
        erreur.value = null
    }
}
