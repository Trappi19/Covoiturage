package fr.cesi.covoiturage.dto

import fr.cesi.covoiturage.model.JourSemaine
import kotlinx.datetime.LocalTime
import kotlinx.serialization.Serializable

@Serializable
data class EntrepriseDto(
    val id: Int,
    val nom: String,
    val adresse: String,
    val latitude: Double,
    val longitude: Double,
)

@Serializable
data class ServiceDto(
    val id: Int,
    val nom: String,
)

/** Poste = créneau horaire d'un service (ex. « Production — équipe matin », 05:00 → 13:00). */
@Serializable
data class PosteDto(
    val id: Int,
    val serviceId: Int,
    val serviceNom: String,
    val libelle: String,
    val heureDebut: LocalTime,
    val heureFin: LocalTime,
    val joursTravailles: List<JourSemaine>,
)

@Serializable
data class PosteRequest(
    val serviceId: Int,
    val libelle: String,
    val heureDebut: LocalTime,
    val heureFin: LocalTime,
    val joursTravailles: List<JourSemaine>,
)
