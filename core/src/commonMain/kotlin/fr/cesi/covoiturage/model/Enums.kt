package fr.cesi.covoiturage.model

import kotlinx.serialization.Serializable

/** Sens du trajet par rapport à l'entreprise. Les valeurs sont celles stockées en base. */
@Serializable
enum class Sens(val libelle: String) {
    /** Domicile → entreprise : heure = début du poste. */
    ALLER("Aller"),
    /** Entreprise → domicile : heure = fin du poste. */
    RETOUR("Retour"),
}

@Serializable
enum class StatutTrajet(val libelle: String) {
    PLANIFIE("Planifié"),
    TERMINE("Terminé"),
    ANNULE("Annulé"),
}

@Serializable
enum class StatutReservation(val libelle: String) {
    EN_ATTENTE("En attente"),
    ACCEPTEE("Acceptée"),
    REFUSEE("Refusée"),
    ANNULEE("Annulée"),
}

/** Action demandée sur une réservation (PUT /reservations/{id}). */
@Serializable
enum class ActionReservation {
    /** Conducteur uniquement. */
    ACCEPTER,
    /** Conducteur uniquement. */
    REFUSER,
    /** Passager uniquement. */
    ANNULER,
}

/** Jours travaillés d'un poste (colonne poste.jours_travailles : "LUN,MAR,MER,JEU,VEN"). */
@Serializable
enum class JourSemaine(val libelle: String) {
    LUN("Lundi"), MAR("Mardi"), MER("Mercredi"), JEU("Jeudi"), VEN("Vendredi"), SAM("Samedi"), DIM("Dimanche");

    companion object {
        fun parse(csv: String): List<JourSemaine> =
            csv.split(',').map { it.trim() }.filter { it.isNotEmpty() }.map { valueOf(it) }

        fun toCsv(jours: Collection<JourSemaine>): String = jours.sorted().joinToString(",") { it.name }
    }
}

@Serializable
enum class Role {
    SALARIE,
    /** Peut gérer les postes (création, modification, suppression). */
    ADMIN,
}
