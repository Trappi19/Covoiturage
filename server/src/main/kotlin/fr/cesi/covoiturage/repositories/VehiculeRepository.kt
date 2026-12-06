package fr.cesi.covoiturage.repositories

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

/** Accès à la table vehicule. L'immatriculation reçue doit déjà être normalisée (AA-123-AA). */
class VehiculeRepository {

    fun parSalarie(salarieId: Int): VehiculeDto? =
        VehiculeTable.selectAll().where { VehiculeTable.salarieId eq salarieId }.singleOrNull()?.toVehiculeDto()

    /** Vrai si l'immatriculation appartient au véhicule d'un autre salarié. */
    fun immatriculationPrise(immatriculation: String, saufSalarieId: Int? = null): Boolean =
        VehiculeTable.select(VehiculeTable.id)
            .where {
                val memeImmat = VehiculeTable.immatriculation eq immatriculation
                if (saufSalarieId == null) memeImmat else memeImmat and (VehiculeTable.salarieId neq saufSalarieId)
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
