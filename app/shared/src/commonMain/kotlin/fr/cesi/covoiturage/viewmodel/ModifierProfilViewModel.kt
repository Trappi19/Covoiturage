package fr.cesi.covoiturage.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.cesi.covoiturage.data.api.ApiError
import fr.cesi.covoiturage.data.api.ApiResult
import fr.cesi.covoiturage.data.repository.ProfilRepository
import fr.cesi.covoiturage.data.repository.ReferentielRepository
import fr.cesi.covoiturage.dto.EntrepriseDto
import fr.cesi.covoiturage.dto.PosteDto
import fr.cesi.covoiturage.dto.UpdateProfilRequest
import fr.cesi.covoiturage.location.LocationService
import fr.cesi.covoiturage.regles.Validation
import fr.cesi.covoiturage.ui.UiState
import fr.cesi.covoiturage.ui.versUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ModifierProfilUiState(
    val nom: String = "",
    val prenom: String = "",
    val telephone: String = "",
    val posteId: Int? = null,
    val postes: UiState<List<PosteDto>> = UiState.Chargement,
    val entreprise: EntrepriseDto? = null,
    val verifier: Boolean = false,
    val erreursServeur: Map<String, String> = emptyMap(),
    val chargement: Boolean = false,
    val erreur: String? = null,
    val enregistre: Boolean = false,
) {
    private fun erreursLocales(): Map<String, String> = buildMap {
        Validation.nom(nom)?.let { put("nom", it) }
        Validation.nom(prenom, "Le prénom")?.let { put("prenom", it) }
        Validation.telephone(telephone)?.let { put("telephone", it) }
    }

    fun erreurChamp(champ: String): String? = erreursServeur[champ] ?: if (verifier) erreursLocales()[champ] else null
    val valide: Boolean get() = erreursLocales().isEmpty() && posteId != null
}

class ModifierProfilViewModel(
    private val profil: ProfilRepository,
    private val referentiel: ReferentielRepository,
    location: LocationService,
) : ViewModel() {
    private val _etat = MutableStateFlow(ModifierProfilUiState())
    val etat: StateFlow<ModifierProfilUiState> = _etat.asStateFlow()

    val adresse = AdresseEditeur(location, viewModelScope)

    init {
        profil.profil.value?.let { p ->
            _etat.update { it.copy(nom = p.nom, prenom = p.prenom, telephone = p.telephone.orEmpty(), posteId = p.poste.id) }
            adresse.reinitialiser(AdresseForm(p.adresse, p.latitude, p.longitude))
        }
        chargerPostes()
        viewModelScope.launch {
            (referentiel.entreprise() as? ApiResult.Success)?.let { r -> _etat.update { it.copy(entreprise = r.data) } }
        }
    }

    fun chargerPostes() {
        _etat.update { it.copy(postes = UiState.Chargement) }
        viewModelScope.launch { _etat.update { it.copy(postes = referentiel.postes().versUiState()) } }
    }

    private fun modifier(champ: String, t: (ModifierProfilUiState) -> ModifierProfilUiState) =
        _etat.update { t(it).copy(erreursServeur = it.erreursServeur - champ, erreur = null) }

    fun nom(v: String) = modifier("nom") { it.copy(nom = v) }
    fun prenom(v: String) = modifier("prenom") { it.copy(prenom = v) }
    fun telephone(v: String) = modifier("telephone") { it.copy(telephone = v) }
    fun poste(id: Int) = modifier("posteId") { it.copy(posteId = id) }

    fun enregistrer() {
        _etat.update { it.copy(verifier = true) }
        val adresseValide = adresse.valider()
        val e = _etat.value
        val a = adresse.etat.value
        if (!e.valide || !adresseValide || e.chargement || a.latitude == null || a.longitude == null) return

        _etat.update { it.copy(chargement = true, erreur = null) }
        viewModelScope.launch {
            val r = profil.modifier(
                UpdateProfilRequest(e.nom, e.prenom, e.telephone.ifBlank { null }, e.posteId!!, a.adresse, a.latitude, a.longitude)
            )
            _etat.update {
                when (r) {
                    is ApiResult.Success -> it.copy(chargement = false, enregistre = true)
                    is ApiResult.Failure -> {
                        val details = (r.error as? ApiError.Http)?.details.orEmpty()
                        it.copy(chargement = false, erreursServeur = details, erreur = r.error.message)
                    }
                }
            }
        }
    }
}
