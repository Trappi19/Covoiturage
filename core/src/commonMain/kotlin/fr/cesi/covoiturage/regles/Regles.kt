package fr.cesi.covoiturage.regles

/**
 * Constantes métier partagées par l'app et l'API.
 * Modifier ici suffit pour changer une règle partout.
 */
object Regles {
    // --- Points (classement des conducteurs) ---
    /** Points gagnés par le conducteur pour chaque passager qui valide le trajet. */
    const val POINTS_PAR_PASSAGER = 10
    /** Bonus si la note donnée par le passager est ≥ [NOTE_MIN_BONUS]. */
    const val POINTS_BONUS_BONNE_NOTE = 2
    const val NOTE_MIN_BONUS = 4

    // --- Évaluation ---
    const val NOTE_MIN = 1
    const val NOTE_MAX = 5

    // --- Recherche ---
    /** Rayon de recherche par défaut entre deux domiciles (km). */
    const val RAYON_RECHERCHE_DEFAUT_KM = 15.0
    const val RAYON_RECHERCHE_MAX_KM = 50.0

    // --- Véhicule ---
    /** Places totales du véhicule, conducteur inclus. */
    const val NB_PLACES_MIN = 2
    const val NB_PLACES_MAX = 9
    /** Nombre maximum de véhicules enregistrés par salarié. */
    const val VEHICULES_MAX = 5

    // --- Compte ---
    const val MOT_DE_PASSE_MIN = 8
    const val MOT_DE_PASSE_MAX = 72 // limite de BCrypt

    // --- Tailles max (alignées sur les colonnes SQL) ---
    const val NOM_MAX = 80
    const val EMAIL_MAX = 150
    const val ADRESSE_MAX = 255
    const val TEXTE_LIBRE_MAX = 255
    const val MARQUE_MODELE_MAX = 50
    const val COULEUR_MAX = 30
}

object Points {
    /** Points attribués au conducteur pour une évaluation. 0 si le passager déclare le trajet non effectué. */
    fun calculer(trajetEffectue: Boolean, note: Int?): Int {
        if (!trajetEffectue) return 0
        val bonus = if (note != null && note >= Regles.NOTE_MIN_BONUS) Regles.POINTS_BONUS_BONNE_NOTE else 0
        return Regles.POINTS_PAR_PASSAGER + bonus
    }
}
