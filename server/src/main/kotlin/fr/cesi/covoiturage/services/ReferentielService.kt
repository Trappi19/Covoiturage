package fr.cesi.covoiturage.services

import fr.cesi.covoiturage.database.AppDatabase
import fr.cesi.covoiturage.database.query
import fr.cesi.covoiturage.dto.EntrepriseDto
import fr.cesi.covoiturage.dto.PosteDto
import fr.cesi.covoiturage.dto.PosteRequest
import fr.cesi.covoiturage.dto.ServiceDto
import fr.cesi.covoiturage.errors.BadRequestException
import fr.cesi.covoiturage.errors.ConflictException
import fr.cesi.covoiturage.errors.ForbiddenException
import fr.cesi.covoiturage.errors.NotFoundException
import fr.cesi.covoiturage.model.Role
import fr.cesi.covoiturage.regles.Validation
import fr.cesi.covoiturage.repositories.ReferentielRepository
import fr.cesi.covoiturage.repositories.SalarieRepository

/** Entreprise, services et gestion des postes (création / modification / suppression réservées aux admins). */
class ReferentielService(
    private val db: AppDatabase,
    private val referentiel: ReferentielRepository,
    private val salaries: SalarieRepository,
) {
    suspend fun entreprise(): EntrepriseDto =
        db.query { referentiel.entreprise() } ?: throw NotFoundException("Entreprise non configurée")

    suspend fun services(): List<ServiceDto> = db.query { referentiel.services() }

    suspend fun postes(): List<PosteDto> = db.query { referentiel.postes() }

    suspend fun creerPoste(adminId: Int, requete: PosteRequest): PosteDto {
        val req = requete.normaliser()
        return db.query {
            verifierAdmin(adminId)
            verifierPoste(req, posteId = null)
            referentiel.poste(referentiel.creerPoste(req))!!
        }
    }

    suspend fun modifierPoste(adminId: Int, posteId: Int, requete: PosteRequest): PosteDto {
        val req = requete.normaliser()
        return db.query {
            verifierAdmin(adminId)
            val actuel = referentiel.poste(posteId) ?: throw NotFoundException("Poste introuvable")
            verifierPoste(req, posteId)
            val horairesModifies = actuel.heureDebut != req.heureDebut || actuel.heureFin != req.heureFin
            if (horairesModifies && salaries.posteADesEngagementsAVenir(posteId)) {
                throw ConflictException(
                    "Des trajets ou réservations à venir dépendent de ces horaires : modification impossible",
                    "ENGAGEMENTS_A_VENIR",
                )
            }
            referentiel.modifierPoste(posteId, req)
            referentiel.poste(posteId)!!
        }
    }

    suspend fun supprimerPoste(adminId: Int, posteId: Int) {
        db.query {
            verifierAdmin(adminId)
            if (!referentiel.posteExiste(posteId)) throw NotFoundException("Poste introuvable")
            val nb = referentiel.nbSalariesDuPoste(posteId)
            if (nb > 0) throw ConflictException("$nb salarié(s) occupent ce poste : suppression impossible", "POSTE_UTILISE")
            referentiel.supprimerPoste(posteId)
        }
    }

    private fun verifierAdmin(salarieId: Int) {
        if (salaries.role(salarieId) != Role.ADMIN) throw ForbiddenException("Réservé aux administrateurs")
    }

    private fun verifierPoste(req: PosteRequest, posteId: Int?) {
        Validation.valider(req).verifier()
        if (!referentiel.serviceExiste(req.serviceId)) {
            throw BadRequestException("Service inconnu", mapOf("serviceId" to "Service inconnu"))
        }
        if (referentiel.libelleExiste(req.libelle, posteId)) {
            throw ConflictException("Un poste porte déjà ce libellé", "LIBELLE_DEJA_UTILISE")
        }
    }

    private fun PosteRequest.normaliser() = copy(libelle = libelle.trim(), joursTravailles = joursTravailles.distinct())
}
