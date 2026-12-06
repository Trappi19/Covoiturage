package fr.cesi.covoiturage.repositories

import fr.cesi.covoiturage.database.SalarieTable
import fr.cesi.covoiturage.database.TrajetTable
import fr.cesi.covoiturage.database.VehiculeTable
import fr.cesi.covoiturage.database.maintenant
import fr.cesi.covoiturage.dto.VehiculeDto
import fr.cesi.covoiturage.dto.VehiculeRequest
import fr.cesi.covoiturage.model.StatutTrajet
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greater
import org.jetbrains.exposed.v1.core.max
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

/**
 * Accès à la table vehicule (plusieurs véhicules par salarié) et au véhicule affiché
 * sur le profil (salarie.vehicule_principal_id). L'immatriculation doit être normalisée (AA-123-AA).
 */
class VehiculeRepository {

    /** Véhicules du salarié, le véhicule affiché marqué `principal`. */
    fun liste(salarieId: Int): List<VehiculeDto> {
        val principal = principal(salarieId)
        return VehiculeTable.selectAll()
            .where { VehiculeTable.salarieId eq salarieId }
            .orderBy(VehiculeTable.id)
            .map { it.toVehiculeDto().let { v -> v.copy(principal = v.id == principal) } }
    }

    /** Véhicule [vehiculeId] s'il appartient bien à [salarieId], sinon null. */
    fun duSalarie(salarieId: Int, vehiculeId: Int): VehiculeDto? =
        liste(salarieId).firstOrNull { it.id == vehiculeId }

    fun compter(salarieId: Int): Long =
        VehiculeTable.select(VehiculeTable.id).where { VehiculeTable.salarieId eq salarieId }.count()

    /** Vrai si l'immatriculation est déjà utilisée par un autre véhicule. */
    fun immatriculationPrise(immatriculation: String, saufVehiculeId: Int? = null): Boolean =
        VehiculeTable.select(VehiculeTable.id)
            .where {
                val memeImmat = VehiculeTable.immatriculation eq immatriculation
                if (saufVehiculeId == null) memeImmat else memeImmat and (VehiculeTable.id neq saufVehiculeId)
            }
            .limit(1).any()

    fun creer(salarieId: Int, v: VehiculeRequest): Int = VehiculeTable.insert {
        it[VehiculeTable.salarieId] = salarieId
        it[marque] = v.marque.trim()
        it[modele] = v.modele.trim()
        it[couleur] = v.couleur.trim()
        it[immatriculation] = v.immatriculation
        it[nbPlaces] = v.nbPlaces
    }[VehiculeTable.id]

    fun modifier(vehiculeId: Int, v: VehiculeRequest) {
        VehiculeTable.update({ VehiculeTable.id eq vehiculeId }) {
            it[marque] = v.marque.trim()
            it[modele] = v.modele.trim()
            it[couleur] = v.couleur.trim()
            it[immatriculation] = v.immatriculation
            it[nbPlaces] = v.nbPlaces
        }
    }

    fun supprimer(vehiculeId: Int) {
        VehiculeTable.deleteWhere { VehiculeTable.id eq vehiculeId }
    }

    fun principal(salarieId: Int): Int? =
        SalarieTable.select(SalarieTable.vehiculePrincipalId).where { SalarieTable.id eq salarieId }
            .singleOrNull()?.get(SalarieTable.vehiculePrincipalId)

    fun definirPrincipal(salarieId: Int, vehiculeId: Int?) {
        SalarieTable.update({ SalarieTable.id eq salarieId }) { it[vehiculePrincipalId] = vehiculeId }
    }

    /** Plus grand nombre de places proposées sur les trajets planifiés à venir du véhicule (null si aucun). */
    fun maxPlacesTrajetsAVenir(vehiculeId: Int): Int? {
        val now = maintenant()
        val max = TrajetTable.placesProposees.max()
        return TrajetTable.select(max)
            .where {
                (TrajetTable.vehiculeId eq vehiculeId) and
                    (TrajetTable.statut eq StatutTrajet.PLANIFIE.name) and
                    ((TrajetTable.dateTrajet greater now.date) or ((TrajetTable.dateTrajet eq now.date) and (TrajetTable.heure greater now.time)))
            }
            .single()[max]
    }
}
