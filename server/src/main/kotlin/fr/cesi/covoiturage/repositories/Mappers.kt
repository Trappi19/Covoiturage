package fr.cesi.covoiturage.repositories

import fr.cesi.covoiturage.database.PosteTable
import fr.cesi.covoiturage.database.SalarieTable
import fr.cesi.covoiturage.database.ServiceTable
import fr.cesi.covoiturage.database.VehiculeTable
import fr.cesi.covoiturage.dto.PosteDto
import fr.cesi.covoiturage.dto.SalarieResumeDto
import fr.cesi.covoiturage.dto.VehiculeDto
import fr.cesi.covoiturage.model.JourSemaine
import org.jetbrains.exposed.v1.core.ResultRow
import java.math.BigDecimal
import java.math.RoundingMode

/** Conversions ResultRow → DTO (la ligne doit contenir les colonnes jointes nécessaires). */

fun ResultRow.toPosteDto() = PosteDto(
    id = this[PosteTable.id],
    serviceId = this[PosteTable.serviceId],
    serviceNom = this[ServiceTable.nom],
    libelle = this[PosteTable.libelle],
    heureDebut = this[PosteTable.heureDebut],
    heureFin = this[PosteTable.heureFin],
    joursTravailles = JourSemaine.parse(this[PosteTable.joursTravailles]),
)

fun ResultRow.toVehiculeDto() = VehiculeDto(
    id = this[VehiculeTable.id],
    marque = this[VehiculeTable.marque],
    modele = this[VehiculeTable.modele],
    couleur = this[VehiculeTable.couleur],
    immatriculation = this[VehiculeTable.immatriculation],
    nbPlaces = this[VehiculeTable.nbPlaces],
)

/** Nécessite la jointure salarie → poste → service. */
fun ResultRow.toSalarieResumeDto() = SalarieResumeDto(
    id = this[SalarieTable.id],
    nom = this[SalarieTable.nom],
    prenom = this[SalarieTable.prenom],
    email = this[SalarieTable.email],
    telephone = this[SalarieTable.telephone],
    serviceNom = this[ServiceTable.nom],
    posteLibelle = this[PosteTable.libelle],
)

/** DECIMAL(9,6) ⇄ Double. */
fun Double.toCoordonnee(): BigDecimal = BigDecimal.valueOf(this).setScale(6, RoundingMode.HALF_UP)
