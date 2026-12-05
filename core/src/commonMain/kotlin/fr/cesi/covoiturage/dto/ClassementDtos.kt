package fr.cesi.covoiturage.dto

import kotlinx.serialization.Serializable

@Serializable
data class ClassementEntreeDto(
    /** Rang (ex aequo : même rang pour le même total de points). */
    val rang: Int,
    val conducteurId: Int,
    val nom: String,
    val prenom: String,
    val serviceNom: String,
    val points: Int,
    /** Nombre de trajets distincts ayant rapporté des points sur le mois. */
    val nbTrajets: Int,
)

@Serializable
data class ClassementDto(
    /** Mois au format AAAA-MM. */
    val mois: String,
    val entrees: List<ClassementEntreeDto>,
)
