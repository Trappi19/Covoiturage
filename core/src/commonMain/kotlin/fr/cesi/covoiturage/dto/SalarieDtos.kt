package fr.cesi.covoiturage.dto

import fr.cesi.covoiturage.model.Role
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/** Profil complet du salarié connecté (GET /me). */
@Serializable
data class SalarieDto(
    val id: Int,
    val nom: String,
    val prenom: String,
    val email: String,
    val telephone: String?,
    val poste: PosteDto,
    val adresse: String,
    val latitude: Double,
    val longitude: Double,
    val dateInscription: LocalDateTime,
    /** Véhicule affiché sur le profil (null si aucun véhicule). */
    val vehicule: VehiculeDto?,
    val role: Role = Role.SALARIE,
    /** Tous les véhicules du salarié (le véhicule affiché a principal = true). */
    val vehicules: List<VehiculeDto> = emptyList(),
)

/** Informations d'un collègue visibles par les autres (contact, sans adresse exacte). */
@Serializable
data class SalarieResumeDto(
    val id: Int,
    val nom: String,
    val prenom: String,
    val email: String,
    val telephone: String?,
    val serviceNom: String,
    val posteLibelle: String,
)

@Serializable
data class UpdateProfilRequest(
    val nom: String,
    val prenom: String,
    val telephone: String? = null,
    val posteId: Int,
    val adresse: String,
    val latitude: Double,
    val longitude: Double,
)

/** Collègue aux horaires compatibles (GET /salaries/compatibles), avec ou sans trajet proposé. */
@Serializable
data class SalarieCompatibleDto(
    val salarie: SalarieResumeDto,
    /** Distance domicile ⇄ domicile, en km. */
    val distanceKm: Double,
    val aUnVehicule: Boolean,
)
