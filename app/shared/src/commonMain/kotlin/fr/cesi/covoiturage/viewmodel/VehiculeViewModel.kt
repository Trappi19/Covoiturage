package fr.cesi.covoiturage.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.cesi.covoiturage.data.api.ApiError
import fr.cesi.covoiturage.data.api.ApiResult
import fr.cesi.covoiturage.data.repository.ProfilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VehiculeUiState(
    val existant: Boolean = false,
    val principal: Boolean = false,
    val form: VehiculeForm = VehiculeForm(),
    val verifier: Boolean = false,
    val erreursServeur: Map<String, String> = emptyMap(),
    val chargement: Boolean = false,
    val erreur: String? = null,
    /** Message de fin (enregistré / supprimé) : l'écran se ferme. */
    val termine: String? = null,
) {
    fun erreurChamp(champ: String): String? = erreursServeur[champ] ?: if (verifier) form.erreurs()[champ] else null
}

/** Ajout ([vehiculeId] = [NOUVEAU]) ou modification d'un véhicule du salarié connecté. */
class VehiculeViewModel(
    private val profil: ProfilRepository,
    private val vehiculeId: Int,
) : ViewModel() {
    private val _etat = MutableStateFlow(VehiculeUiState())
    val etat: StateFlow<VehiculeUiState> = _etat.asStateFlow()

    init {
        profil.profil.value?.vehicules?.firstOrNull { it.id == vehiculeId }?.let { v ->
            _etat.update {
                it.copy(existant = true, principal = v.principal, form = VehiculeForm(v.marque, v.modele, v.couleur, v.immatriculation, v.nbPlaces))
            }
        }
    }

    fun modifier(form: VehiculeForm) = _etat.update {
        val champsModifies = setOf("marque", "modele", "couleur", "immatriculation", "nbPlaces")
        it.copy(form = form, erreursServeur = it.erreursServeur - champsModifies, erreur = null)
    }

    fun enregistrer() {
        _etat.update { it.copy(verifier = true) }
        val e = _etat.value
        if (e.form.erreurs().isNotEmpty() || e.chargement) return
        _etat.update { it.copy(chargement = true, erreur = null) }
        viewModelScope.launch {
            val r = if (e.existant) profil.modifierVehicule(vehiculeId, e.form.versRequete())
            else profil.ajouterVehicule(e.form.versRequete())
            when (r) {
                is ApiResult.Success -> _etat.update { it.copy(chargement = false, termine = if (e.existant) "Véhicule enregistré" else "Véhicule ajouté") }
                is ApiResult.Failure -> _etat.update { it.copy(chargement = false, erreursServeur = r.error.champs(), erreur = r.error.message) }
            }
        }
    }

    fun supprimer() {
        if (_etat.value.chargement || !_etat.value.existant) return
        _etat.update { it.copy(chargement = true, erreur = null) }
        viewModelScope.launch {
            when (val r = profil.supprimerVehicule(vehiculeId)) {
                is ApiResult.Success -> _etat.update { it.copy(chargement = false, termine = "Véhicule supprimé") }
                is ApiResult.Failure -> _etat.update { it.copy(chargement = false, erreur = r.error.message) }
            }
        }
    }

    private fun ApiError.champs(): Map<String, String> = when {
        this is ApiError.Http && code == "IMMATRICULATION_DEJA_UTILISEE" -> mapOf("immatriculation" to message)
        this is ApiError.Http && code == "PLACES_INSUFFISANTES" -> mapOf("nbPlaces" to message)
        this is ApiError.Http -> details
        else -> emptyMap()
    }

    companion object {
        /** Identifiant utilisé pour l'ajout d'un nouveau véhicule. */
        const val NOUVEAU = -1
    }
}
