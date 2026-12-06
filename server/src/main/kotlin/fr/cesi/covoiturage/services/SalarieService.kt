package fr.cesi.covoiturage.services

import fr.cesi.covoiturage.database.AppDatabase
import fr.cesi.covoiturage.database.query
import fr.cesi.covoiturage.dto.SalarieDto
import fr.cesi.covoiturage.dto.UpdateProfilRequest
import fr.cesi.covoiturage.errors.BadRequestException
import fr.cesi.covoiturage.errors.ConflictException
import fr.cesi.covoiturage.errors.UnauthorizedException
import fr.cesi.covoiturage.regles.Validation
import fr.cesi.covoiturage.repositories.ReferentielRepository
import fr.cesi.covoiturage.repositories.SalarieRepository

class SalarieService(
    private val db: AppDatabase,
    private val salaries: SalarieRepository,
    private val referentiel: ReferentielRepository,
) {

    /** Un token valide dont le compte n'existe plus est traité comme une session invalide. */
    suspend fun profil(salarieId: Int): SalarieDto =
        db.query { salaries.profil(salarieId) } ?: throw compteIntrouvable()

    suspend fun modifierProfil(salarieId: Int, requete: UpdateProfilRequest): SalarieDto {
        val req = requete.copy(
            nom = requete.nom.trim(),
            prenom = requete.prenom.trim(),
            telephone = requete.telephone?.takeIf { it.isNotBlank() }?.let(Validation::normaliserTelephone),
            adresse = requete.adresse.trim(),
        )
        Validation.valider(req).verifier()

        return db.query {
            val posteActuel = salaries.posteId(salarieId) ?: throw compteIntrouvable()
            if (req.posteId != posteActuel) {
                if (!referentiel.posteExiste(req.posteId)) {
                    throw BadRequestException("Poste inconnu", mapOf("posteId" to "Poste inconnu"))
                }
                // Les horaires des trajets dépendent du poste : on évite les trajets incohérents
                if (salaries.aDesEngagementsAVenir(salarieId)) {
                    throw ConflictException(
                        "Annulez d'abord vos trajets et réservations à venir avant de changer de poste",
                        "ENGAGEMENTS_A_VENIR",
                    )
                }
            }
            salaries.mettreAJour(salarieId, req.nom, req.prenom, req.telephone, req.posteId, req.adresse, req.latitude, req.longitude)
            salaries.profil(salarieId)!!
        }
    }

    private fun compteIntrouvable() = UnauthorizedException("Compte introuvable, veuillez vous reconnecter", "TOKEN_INVALIDE")
}
