package fr.cesi.covoiturage.dto

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class EvaluationRequest(
    val trajetEffectue: Boolean,
    /** Obligatoire (1 à 5) si le trajet a été effectué, ignorée sinon. */
    val note: Int? = null,
    val commentaire: String? = null,
)

@Serializable
data class EvaluationDto(
    val id: Int,
    val trajetId: Int,
    val passagerId: Int,
    val conducteurId: Int,
    val trajetEffectue: Boolean,
    val note: Int?,
    val commentaire: String?,
    val dateEvaluation: LocalDateTime,
    val pointsAttribues: Int,
)
