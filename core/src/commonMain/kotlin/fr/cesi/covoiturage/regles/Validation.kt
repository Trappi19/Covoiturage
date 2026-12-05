package fr.cesi.covoiturage.regles

import fr.cesi.covoiturage.dto.EvaluationRequest
import fr.cesi.covoiturage.dto.LoginRequest
import fr.cesi.covoiturage.dto.PosteRequest
import fr.cesi.covoiturage.dto.RegisterRequest
import fr.cesi.covoiturage.dto.UpdateProfilRequest
import fr.cesi.covoiturage.dto.VehiculeRequest

/**
 * Règles de validation partagées : l'app les utilise pour la validation en direct des formulaires,
 * l'API pour refuser les requêtes invalides (même résultat des deux côtés).
 * Chaque fonction renvoie une map champ → message d'erreur (vide si tout est valide).
 */
object Validation {
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val TELEPHONE = Regex("^0[1-9]\\d{8}$")
    /** Format SIV : AA-123-AA. */
    private val IMMATRICULATION = Regex("^[A-Z]{2}-\\d{3}-[A-Z]{2}$")
    private val MOIS = Regex("^\\d{4}-(0[1-9]|1[0-2])$")

    // ---------- Champs unitaires (null = valide) ----------

    fun nom(valeur: String, champ: String = "Le nom"): String? = when {
        valeur.isBlank() -> "$champ est obligatoire"
        valeur.trim().length > Regles.NOM_MAX -> "$champ ne doit pas dépasser ${Regles.NOM_MAX} caractères"
        else -> null
    }

    fun email(valeur: String): String? = when {
        valeur.isBlank() -> "L'email est obligatoire"
        valeur.trim().length > Regles.EMAIL_MAX -> "L'email est trop long"
        !EMAIL.matches(valeur.trim()) -> "Email invalide"
        else -> null
    }

    fun motDePasse(valeur: String): String? = when {
        valeur.length < Regles.MOT_DE_PASSE_MIN -> "Au moins ${Regles.MOT_DE_PASSE_MIN} caractères"
        valeur.length > Regles.MOT_DE_PASSE_MAX -> "Au plus ${Regles.MOT_DE_PASSE_MAX} caractères"
        valeur.none { it.isLetter() } || valeur.none { it.isDigit() } -> "Doit contenir au moins une lettre et un chiffre"
        else -> null
    }

    /** Téléphone facultatif ; espaces, points et tirets acceptés. */
    fun telephone(valeur: String?): String? =
        if (valeur.isNullOrBlank() || TELEPHONE.matches(normaliserTelephone(valeur))) null
        else "Numéro invalide (10 chiffres, ex. 06 12 34 56 78)"

    fun adresse(valeur: String): String? = when {
        valeur.isBlank() -> "L'adresse est obligatoire"
        valeur.trim().length > Regles.ADRESSE_MAX -> "L'adresse est trop longue"
        else -> null
    }

    fun coordonnees(latitude: Double, longitude: Double): String? =
        if (latitude in -90.0..90.0 && longitude in -180.0..180.0 && !(latitude == 0.0 && longitude == 0.0)) null
        else "Position GPS invalide"

    fun immatriculation(valeur: String): String? =
        if (IMMATRICULATION.matches(normaliserImmatriculation(valeur))) null
        else "Format attendu : AA-123-AA"

    fun nbPlaces(valeur: Int): String? =
        if (valeur in Regles.NB_PLACES_MIN..Regles.NB_PLACES_MAX) null
        else "Entre ${Regles.NB_PLACES_MIN} et ${Regles.NB_PLACES_MAX} places (conducteur inclus)"

    /** Places proposées : au moins 1, au plus nbPlaces - 1 (la place du conducteur). */
    fun placesProposees(valeur: Int, nbPlacesVehicule: Int): String? =
        if (valeur in 1..(nbPlacesVehicule - 1)) null
        else "Entre 1 et ${nbPlacesVehicule - 1} places"

    fun note(valeur: Int?): String? =
        if (valeur != null && valeur in Regles.NOTE_MIN..Regles.NOTE_MAX) null
        else "Note entre ${Regles.NOTE_MIN} et ${Regles.NOTE_MAX}"

    fun texteLibre(valeur: String?, champ: String = "Le texte"): String? =
        if (valeur == null || valeur.length <= Regles.TEXTE_LIBRE_MAX) null
        else "$champ ne doit pas dépasser ${Regles.TEXTE_LIBRE_MAX} caractères"

    fun mois(valeur: String): String? = if (MOIS.matches(valeur)) null else "Mois au format AAAA-MM"

    fun normaliserTelephone(valeur: String): String = valeur.filter { it.isDigit() || it == '+' }
        .let { if (it.startsWith("+33")) "0" + it.removePrefix("+33") else it }

    fun normaliserImmatriculation(valeur: String): String {
        val brut = valeur.uppercase().filter { it.isLetterOrDigit() }
        return if (brut.length == 7) "${brut.take(2)}-${brut.substring(2, 5)}-${brut.takeLast(2)}" else valeur.uppercase().trim()
    }

    fun normaliserEmail(valeur: String): String = valeur.trim().lowercase()

    // ---------- Formulaires complets ----------

    fun valider(req: LoginRequest): Map<String, String> = erreurs(
        "email" to email(req.email),
        "motDePasse" to if (req.motDePasse.isEmpty()) "Le mot de passe est obligatoire" else null,
    )

    fun valider(req: RegisterRequest): Map<String, String> = erreurs(
        "nom" to nom(req.nom),
        "prenom" to nom(req.prenom, "Le prénom"),
        "email" to email(req.email),
        "motDePasse" to motDePasse(req.motDePasse),
        "telephone" to telephone(req.telephone),
        "adresse" to adresse(req.adresse),
        "position" to coordonnees(req.latitude, req.longitude),
    ) + (req.vehicule?.let { valider(it).mapKeys { (k, _) -> "vehicule.$k" } } ?: emptyMap())

    fun valider(req: UpdateProfilRequest): Map<String, String> = erreurs(
        "nom" to nom(req.nom),
        "prenom" to nom(req.prenom, "Le prénom"),
        "telephone" to telephone(req.telephone),
        "adresse" to adresse(req.adresse),
        "position" to coordonnees(req.latitude, req.longitude),
    )

    fun valider(req: VehiculeRequest): Map<String, String> = erreurs(
        "marque" to champCourt(req.marque, "La marque", Regles.MARQUE_MODELE_MAX),
        "modele" to champCourt(req.modele, "Le modèle", Regles.MARQUE_MODELE_MAX),
        "couleur" to champCourt(req.couleur, "La couleur", Regles.COULEUR_MAX),
        "immatriculation" to immatriculation(req.immatriculation),
        "nbPlaces" to nbPlaces(req.nbPlaces),
    )

    fun valider(req: PosteRequest): Map<String, String> = erreurs(
        "libelle" to champCourt(req.libelle, "Le libellé", 100),
        "heureFin" to if (req.heureFin == req.heureDebut) "L'heure de fin doit différer de l'heure de début" else null,
        "joursTravailles" to if (req.joursTravailles.isEmpty()) "Au moins un jour travaillé" else null,
    )

    fun valider(req: EvaluationRequest): Map<String, String> = erreurs(
        // La note n'est demandée que si le trajet a été effectué
        "note" to if (req.trajetEffectue) note(req.note) else null,
        "commentaire" to texteLibre(req.commentaire, "Le commentaire"),
    )

    private fun champCourt(valeur: String, champ: String, max: Int): String? = when {
        valeur.isBlank() -> "$champ est obligatoire"
        valeur.trim().length > max -> "$champ ne doit pas dépasser $max caractères"
        else -> null
    }

    private fun erreurs(vararg champs: Pair<String, String?>): Map<String, String> =
        champs.mapNotNull { (k, v) -> v?.let { k to it } }.toMap()
}
