package fr.cesi.covoiturage.dto

import kotlinx.serialization.Serializable

@Serializable
data class VehiculeDto(
    val id: Int,
    val marque: String,
    val modele: String,
    val couleur: String,
    val immatriculation: String,
    /** Places totales, conducteur inclus. */
    val nbPlaces: Int,
)

@Serializable
data class VehiculeRequest(
    val marque: String,
    val modele: String,
    val couleur: String,
    val immatriculation: String,
    val nbPlaces: Int,
)
