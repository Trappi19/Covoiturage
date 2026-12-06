package fr.cesi.covoiturage.repositories

import fr.cesi.covoiturage.database.VehiculeTable
import fr.cesi.covoiturage.dto.VehiculeRequest
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select

/** Accès à la table vehicule. L'immatriculation reçue doit déjà être normalisée (AA-123-AA). */
class VehiculeRepository {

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
}
