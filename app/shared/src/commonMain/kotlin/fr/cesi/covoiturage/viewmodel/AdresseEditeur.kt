package fr.cesi.covoiturage.viewmodel

import fr.cesi.covoiturage.location.LocationService
import fr.cesi.covoiturage.location.PositionResult
import fr.cesi.covoiturage.regles.Validation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AdresseForm(
    val adresse: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val enCours: Boolean = false,
    /** Message d'information (ex. « Position trouvée »). */
    val info: String? = null,
    val erreur: String? = null,
) {
    val localisee: Boolean get() = latitude != null && longitude != null
}

/**
 * Saisie de l'adresse du domicile, partagée par l'inscription et la modification du profil :
 * - GPS → reverse geocoding → adresse pré-remplie et modifiable ;
 * - ou saisie manuelle → geocoding pour obtenir les coordonnées.
 * Modifier le texte invalide les coordonnées : il faut relocaliser l'adresse.
 */
class AdresseEditeur(
    private val location: LocationService,
    private val scope: CoroutineScope,
    initial: AdresseForm = AdresseForm(),
) {
    private val _etat = MutableStateFlow(initial)
    val etat: StateFlow<AdresseForm> = _etat.asStateFlow()

    fun reinitialiser(form: AdresseForm) {
        _etat.value = form
    }

    fun modifierTexte(texte: String) {
        _etat.update { it.copy(adresse = texte.replace('\n', ' '), latitude = null, longitude = null, info = null, erreur = null) }
    }

    fun utiliserGps() {
        if (_etat.value.enCours) return
        _etat.update { it.copy(enCours = true, info = null, erreur = null) }
        scope.launch {
            when (val position = location.positionActuelle()) {
                is PositionResult.Trouvee -> {
                    val adresse = location.adresseDe(position.latitude, position.longitude)
                    _etat.update {
                        it.copy(
                            adresse = adresse ?: it.adresse,
                            latitude = position.latitude,
                            longitude = position.longitude,
                            enCours = false,
                            info = if (adresse != null) "Position trouvée : vérifiez et corrigez l'adresse si besoin."
                            else "Position enregistrée. Saisissez l'adresse correspondante.",
                        )
                    }
                }
                is PositionResult.Refusee -> _etat.update {
                    it.copy(
                        enCours = false,
                        erreur = if (position.definitivement) "Localisation refusée : autorisez-la dans les paramètres de l'appareil ou saisissez votre adresse."
                        else "Localisation refusée. Vous pouvez saisir votre adresse à la place.",
                    )
                }
                is PositionResult.Indisponible -> _etat.update { it.copy(enCours = false, erreur = position.message) }
            }
        }
    }

    fun localiserAdresse() {
        val adresse = _etat.value.adresse.trim()
        Validation.adresse(adresse)?.let { msg -> _etat.update { it.copy(erreur = msg) }; return }
        if (_etat.value.enCours) return
        _etat.update { it.copy(enCours = true, info = null, erreur = null) }
        scope.launch {
            val coordonnees = location.coordonneesDe(adresse)
            _etat.update {
                if (coordonnees == null) it.copy(
                    enCours = false,
                    erreur = if (location.geocodageDisponible) "Adresse introuvable. Précisez-la (numéro, rue, code postal, ville) ou utilisez le GPS."
                    else "Recherche d'adresse indisponible sur cet appareil : utilisez le GPS.",
                )
                else it.copy(enCours = false, latitude = coordonnees.latitude, longitude = coordonnees.longitude)
            }
        }
    }

    /** Vérifie que l'adresse est saisie et localisée ; affiche l'erreur sinon. */
    fun valider(): Boolean {
        val e = _etat.value
        val erreur = Validation.adresse(e.adresse)
            ?: if (!e.localisee) "Localisez votre adresse (GPS ou bouton « Localiser »)" else null
        _etat.update { it.copy(erreur = erreur) }
        return erreur == null
    }
}
