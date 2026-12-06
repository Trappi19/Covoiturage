package fr.cesi.covoiturage.repositories

import fr.cesi.covoiturage.database.EntrepriseTable
import fr.cesi.covoiturage.database.PosteTable
import fr.cesi.covoiturage.database.SalarieTable
import fr.cesi.covoiturage.database.ServiceTable
import fr.cesi.covoiturage.dto.EntrepriseDto
import fr.cesi.covoiturage.dto.PosteDto
import fr.cesi.covoiturage.dto.PosteRequest
import fr.cesi.covoiturage.dto.ServiceDto
import fr.cesi.covoiturage.model.JourSemaine
import org.jetbrains.exposed.v1.core.JoinType
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

/** Accès aux tables entreprise, service et poste. */
class ReferentielRepository {

    fun entreprise(): EntrepriseDto? = EntrepriseTable.selectAll().limit(1).singleOrNull()?.let {
        EntrepriseDto(
            id = it[EntrepriseTable.id],
            nom = it[EntrepriseTable.nom],
            adresse = it[EntrepriseTable.adresse],
            latitude = it[EntrepriseTable.latitude].toDouble(),
            longitude = it[EntrepriseTable.longitude].toDouble(),
        )
    }

    fun services(): List<ServiceDto> =
        ServiceTable.selectAll().orderBy(ServiceTable.nom).map { ServiceDto(it[ServiceTable.id], it[ServiceTable.nom]) }

    fun serviceExiste(id: Int): Boolean =
        ServiceTable.select(ServiceTable.id).where { ServiceTable.id eq id }.limit(1).any()

    private val postesAvecService get() = PosteTable.join(ServiceTable, JoinType.INNER, PosteTable.serviceId, ServiceTable.id)

    fun postes(): List<PosteDto> = postesAvecService.selectAll()
        .orderBy(ServiceTable.nom to SortOrder.ASC, PosteTable.heureDebut to SortOrder.ASC)
        .map { it.toPosteDto() }

    fun poste(id: Int): PosteDto? = postesAvecService.selectAll().where { PosteTable.id eq id }.singleOrNull()?.toPosteDto()

    fun posteExiste(id: Int): Boolean =
        PosteTable.select(PosteTable.id).where { PosteTable.id eq id }.limit(1).any()

    fun libelleExiste(libelle: String, saufPosteId: Int? = null): Boolean =
        PosteTable.select(PosteTable.id)
            .where {
                val meme = PosteTable.libelle eq libelle
                if (saufPosteId == null) meme else meme and (PosteTable.id neq saufPosteId)
            }
            .limit(1).any()

    fun creerPoste(req: PosteRequest): Int = PosteTable.insert {
        it[serviceId] = req.serviceId
        it[libelle] = req.libelle
        it[heureDebut] = req.heureDebut
        it[heureFin] = req.heureFin
        it[joursTravailles] = JourSemaine.toCsv(req.joursTravailles)
    }[PosteTable.id]

    fun modifierPoste(id: Int, req: PosteRequest) {
        PosteTable.update({ PosteTable.id eq id }) {
            it[serviceId] = req.serviceId
            it[libelle] = req.libelle
            it[heureDebut] = req.heureDebut
            it[heureFin] = req.heureFin
            it[joursTravailles] = JourSemaine.toCsv(req.joursTravailles)
        }
    }

    fun supprimerPoste(id: Int) {
        PosteTable.deleteWhere { PosteTable.id eq id }
    }

    fun nbSalariesDuPoste(id: Int): Long =
        SalarieTable.select(SalarieTable.id).where { SalarieTable.posteId eq id }.count()
}
