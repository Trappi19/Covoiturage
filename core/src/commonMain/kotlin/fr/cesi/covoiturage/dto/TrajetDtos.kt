package fr.cesi.covoiturage.dto

import fr.cesi.covoiturage.model.Sens
import fr.cesi.covoiturage.model.StatutTrajet
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable

@Serializable
data class TrajetDto(
    val id: Int,
    val conducteur: SalarieResumeDto,
    /** Null uniquement pour un trajet passé dont le véhicule a été supprimé depuis. */
    val vehicule: VehiculeDto?,
    val date: LocalDate,
    val sens: Sens,
    /** Début du poste (aller) ou fin du poste (retour). */
    val heure: LocalTime,
    val placesProposees: Int,
    /** placesProposees - réservations acceptées. */
    val placesRestantes: Int,
    val statut: StatutTrajet,
    val commentaire: String?,
    /** Rempli uniquement pour le conducteur du trajet (GET /trajets/mes-trajets). */
    val reservations: List<ReservationDto> = emptyList(),
)

/** L'heure n'est pas envoyée : l'API la déduit du poste du conducteur et du sens. */
@Serializable
data class CreateTrajetRequest(
    val date: LocalDate,
    val sens: Sens,
    val placesProposees: Int,
    val commentaire: String? = null,
)

@Serializable
data class UpdateTrajetRequest(
    val placesProposees: Int,
    val commentaire: String? = null,
)

/** Résultat de GET /trajets/compatibles, trié par distance croissante. */
@Serializable
data class TrajetCompatibleDto(
    val trajet: TrajetDto,
    /** Distance domicile du passager ⇄ domicile du conducteur, en km. */
    val distanceKm: Double,
)
