package fr.cesi.covoiturage.dto

import fr.cesi.covoiturage.model.ActionReservation
import fr.cesi.covoiturage.model.StatutReservation
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/** Réservation vue par le conducteur (dans [TrajetDto.reservations]). */
@Serializable
data class ReservationDto(
    val id: Int,
    val trajetId: Int,
    val passager: SalarieResumeDto,
    val statut: StatutReservation,
    val message: String?,
    val dateDemande: LocalDateTime,
)

/** Réservation vue par le passager (GET /me/reservations). */
@Serializable
data class MaReservationDto(
    val id: Int,
    val trajet: TrajetDto,
    val statut: StatutReservation,
    val message: String?,
    val dateDemande: LocalDateTime,
    /** Évaluation déjà donnée, sinon null. */
    val evaluation: EvaluationDto?,
    /** Vrai si le trajet est passé, la réservation acceptée et pas encore évaluée. */
    val peutEvaluer: Boolean,
)

@Serializable
data class CreateReservationRequest(
    val message: String? = null,
)

@Serializable
data class UpdateReservationRequest(
    val action: ActionReservation,
)
