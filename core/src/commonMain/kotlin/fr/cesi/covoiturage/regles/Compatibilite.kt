package fr.cesi.covoiturage.regles

import fr.cesi.covoiturage.model.Sens
import kotlinx.datetime.LocalTime

/**
 * Règles de compatibilité des horaires :
 * - ALLER : même heure de début de poste ;
 * - RETOUR : même heure de fin de poste.
 */
object Compatibilite {
    /** Heure du trajet pour un poste donné : début (aller) ou fin (retour). */
    fun heureTrajet(sens: Sens, heureDebut: LocalTime, heureFin: LocalTime): LocalTime =
        when (sens) {
            Sens.ALLER -> heureDebut
            Sens.RETOUR -> heureFin
        }

    fun horairesCompatibles(
        sens: Sens,
        debutA: LocalTime, finA: LocalTime,
        debutB: LocalTime, finB: LocalTime,
    ): Boolean = heureTrajet(sens, debutA, finA) == heureTrajet(sens, debutB, finB)
}
