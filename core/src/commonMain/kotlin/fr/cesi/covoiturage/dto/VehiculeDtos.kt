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
    /** Vrai pour le véhicule affiché sur le profil (et utilisé par défaut pour proposer un trajet). */
    val principal: Boolean = false,
)

@Serializable
data class VehiculeRequest(
    val marque: String,
    val modele: String,
    val couleur: String,
    val immatriculation: String,
    val nbPlaces: Int,
)
