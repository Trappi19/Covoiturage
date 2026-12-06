package fr.cesi.covoiturage.dto

import kotlinx.serialization.Serializable

/** Réponse d'erreur homogène renvoyée par l'API pour tout code HTTP 4xx / 5xx. */
@Serializable
data class ErrorResponse(
    /** Code stable exploitable par l'app (ex. "NOT_FOUND", "EMAIL_DEJA_UTILISE"). */
    val code: String,
    /** Message lisible, affichable tel quel à l'utilisateur. */
    val message: String,
    /** Erreurs par champ pour les formulaires (nom du champ → message). */
    val details: Map<String, String> = emptyMap(),
)

/** Réponse de GET /health. */
@Serializable
data class HealthResponse(
    val status: String,
    val database: String,
)
