package fr.cesi.covoiturage.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val email: String,
    val motDePasse: String,
)

/** Inscription en une requête : identité → poste → adresse → véhicule (facultatif). */
@Serializable
data class RegisterRequest(
    val nom: String,
    val prenom: String,
    val email: String,
    val motDePasse: String,
    val telephone: String? = null,
    val posteId: Int,
    val adresse: String,
    val latitude: Double,
    val longitude: Double,
    val vehicule: VehiculeRequest? = null,
)

@Serializable
data class AuthResponse(
    /** JWT à envoyer dans l'en-tête Authorization: Bearer <token>. */
    val token: String,
    val salarie: SalarieDto,
)
