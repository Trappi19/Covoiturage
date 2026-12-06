package fr.cesi.covoiturage.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.cesi.covoiturage.data.api.ApiError
import fr.cesi.covoiturage.data.api.ApiResult
import fr.cesi.covoiturage.data.repository.AuthRepository
import fr.cesi.covoiturage.data.repository.ReferentielRepository
import fr.cesi.covoiturage.dto.EntrepriseDto
import fr.cesi.covoiturage.dto.PosteDto
import fr.cesi.covoiturage.dto.RegisterRequest
import fr.cesi.covoiturage.dto.VehiculeRequest
import fr.cesi.covoiturage.location.LocationService
import fr.cesi.covoiturage.regles.Validation
import fr.cesi.covoiturage.ui.UiState
import fr.cesi.covoiturage.ui.versUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Champs du véhicule, partagés par l'inscription et l'écran véhicule. */
data class VehiculeForm(
    val marque: String = "",
    val modele: String = "",
    val couleur: String = "",
    val immatriculation: String = "",
    val nbPlaces: Int = 5,
) {
    fun versRequete() = VehiculeRequest(marque.trim(), modele.trim(), couleur.trim(), Validation.normaliserImmatriculation(immatriculation), nbPlaces)
    fun erreurs(): Map<String, String> = Validation.valider(versRequete())
}

data class InscriptionUiState(
    val etape: Int = 0,
    // Étape 1 : identité
    val nom: String = "",
    val prenom: String = "",
    val email: String = "",
    val telephone: String = "",
    val motDePasse: String = "",
    val confirmation: String = "",
    // Étape 2 : poste
    val postes: UiState<List<PosteDto>> = UiState.Chargement,
    val posteId: Int? = null,
    // Étape 4 : véhicule
    val aVehicule: Boolean = false,
    val vehicule: VehiculeForm = VehiculeForm(),
    // Divers
    val entreprise: EntrepriseDto? = null,
    /** Étapes dont les erreurs sont affichées (après un premier « Suivant »). */
    val etapesVerifiees: Set<Int> = emptySet(),
    /** Erreurs renvoyées par l'API, par champ. */
    val erreursServeur: Map<String, String> = emptyMap(),
    val chargement: Boolean = false,
    val erreur: String? = null,
    val inscrit: Boolean = false,
) {
    fun erreursEtape(etape: Int): Map<String, String> = when (etape) {
        0 -> buildMap {
            Validation.nom(nom)?.let { put("nom", it) }
            Validation.nom(prenom, "Le prénom")?.let { put("prenom", it) }
            Validation.email(email)?.let { put("email", it) }
            Validation.telephone(telephone)?.let { put("telephone", it) }
            Validation.motDePasse(motDePasse)?.let { put("motDePasse", it) }
            if (confirmation != motDePasse) put("confirmation", "Les mots de passe ne correspondent pas")
        }
        1 -> if (posteId == null) mapOf("posteId" to "Choisissez votre poste") else emptyMap()
        3 -> if (aVehicule) vehicule.erreurs() else emptyMap()
        else -> emptyMap()
    }

    /** Erreur à afficher sous un champ : validation locale (si l'étape a été vérifiée) ou retour de l'API. */
    fun erreurChamp(champ: String, etape: Int = this.etape): String? =
        erreursServeur[champ] ?: if (etape in etapesVerifiees) erreursEtape(etape)[champ] else null

    companion object {
        const val NB_ETAPES = 4
        val TITRES = listOf("Identité", "Poste", "Domicile", "Véhicule")
    }
}

class InscriptionViewModel(
    private val auth: AuthRepository,
    private val referentiel: ReferentielRepository,
    location: LocationService,
) : ViewModel() {
    private val _etat = MutableStateFlow(InscriptionUiState())
    val etat: StateFlow<InscriptionUiState> = _etat.asStateFlow()

    val adresse = AdresseEditeur(location, viewModelScope)

    init {
        chargerPostes()
        viewModelScope.launch {
            (referentiel.entreprise() as? ApiResult.Success)?.let { r -> _etat.update { it.copy(entreprise = r.data) } }
        }
    }

    fun chargerPostes() {
        _etat.update { it.copy(postes = UiState.Chargement) }
        viewModelScope.launch {
            val r = referentiel.postes()
            _etat.update { it.copy(postes = r.versUiState()) }
        }
    }

    private fun modifier(champ: String, transformation: (InscriptionUiState) -> InscriptionUiState) =
        _etat.update { transformation(it).copy(erreursServeur = it.erreursServeur - champ, erreur = null) }

    fun nom(v: String) = modifier("nom") { it.copy(nom = v) }
    fun prenom(v: String) = modifier("prenom") { it.copy(prenom = v) }
    fun email(v: String) = modifier("email") { it.copy(email = v.trim()) }
    fun telephone(v: String) = modifier("telephone") { it.copy(telephone = v) }
    fun motDePasse(v: String) = modifier("motDePasse") { it.copy(motDePasse = v) }
    fun confirmation(v: String) = modifier("confirmation") { it.copy(confirmation = v) }
    fun poste(id: Int) = modifier("posteId") { it.copy(posteId = id) }
    fun aVehicule(v: Boolean) = modifier("vehicule") { it.copy(aVehicule = v) }
    fun vehicule(v: VehiculeForm) = _etat.update { it.copy(vehicule = v, erreursServeur = it.erreursServeur.filterKeys { k -> !k.startsWith("vehicule") }, erreur = null) }

    fun precedent() = _etat.update { if (it.etape > 0) it.copy(etape = it.etape - 1, erreur = null) else it }

    fun suivant() {
        val e = _etat.value
        _etat.update { it.copy(etapesVerifiees = it.etapesVerifiees + e.etape) }
        val etapeValide = when (e.etape) {
            2 -> adresse.valider()
            else -> e.erreursEtape(e.etape).isEmpty()
        }
        if (!etapeValide) return
        if (e.etape < InscriptionUiState.NB_ETAPES - 1) _etat.update { it.copy(etape = it.etape + 1) }
        else inscrire()
    }

    private fun inscrire() {
        val e = _etat.value
        val a = adresse.etat.value
        if (e.chargement || a.latitude == null || a.longitude == null) return
        val requete = RegisterRequest(
            nom = e.nom, prenom = e.prenom, email = e.email, motDePasse = e.motDePasse,
            telephone = e.telephone.ifBlank { null }, posteId = e.posteId ?: return,
            adresse = a.adresse, latitude = a.latitude, longitude = a.longitude,
            vehicule = if (e.aVehicule) e.vehicule.versRequete() else null,
        )
        _etat.update { it.copy(chargement = true, erreur = null) }
        viewModelScope.launch {
            when (val r = auth.inscrire(requete)) {
                is ApiResult.Success -> _etat.update { it.copy(chargement = false, inscrit = true) }
                is ApiResult.Failure -> gererErreur(r.error)
            }
        }
    }

    /** Ramène l'utilisateur à l'étape du champ en erreur. */
    private fun gererErreur(erreur: ApiError) {
        val (champs, etape) = when {
            erreur is ApiError.Http && erreur.code == "EMAIL_DEJA_UTILISE" -> mapOf("email" to erreur.message) to 0
            erreur is ApiError.Http && erreur.code == "IMMATRICULATION_DEJA_UTILISEE" -> mapOf("vehicule.immatriculation" to erreur.message) to 3
            erreur is ApiError.Http && erreur.details.isNotEmpty() -> {
                val d = erreur.details
                d to when {
                    d.keys.any { it in setOf("nom", "prenom", "email", "telephone", "motDePasse") } -> 0
                    "posteId" in d -> 1
                    d.keys.any { it in setOf("adresse", "position") } -> 2
                    else -> 3
                }
            }
            else -> emptyMap<String, String>() to _etat.value.etape
        }
        _etat.update {
            it.copy(
                chargement = false,
                etape = etape,
                erreursServeur = champs,
                erreur = if (champs.isEmpty()) erreur.message else null,
            )
        }
    }
}
