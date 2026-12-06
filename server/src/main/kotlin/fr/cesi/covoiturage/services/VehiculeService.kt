package fr.cesi.covoiturage.services

import fr.cesi.covoiturage.database.AppDatabase
import fr.cesi.covoiturage.database.query
import fr.cesi.covoiturage.dto.VehiculeDto
import fr.cesi.covoiturage.dto.VehiculeRequest
import fr.cesi.covoiturage.errors.ConflictException
import fr.cesi.covoiturage.errors.NotFoundException
import fr.cesi.covoiturage.regles.Validation
import fr.cesi.covoiturage.repositories.VehiculeRepository

/** Véhicule du salarié connecté (0 ou 1 par salarié). */
class VehiculeService(
    private val db: AppDatabase,
    private val vehicules: VehiculeRepository,
) {
    suspend fun monVehicule(salarieId: Int): VehiculeDto =
        db.query { vehicules.parSalarie(salarieId) } ?: throw aucunVehicule()

    /** Crée le véhicule ou remplace ses informations s'il existe déjà. */
    suspend fun enregistrer(salarieId: Int, requete: VehiculeRequest): VehiculeDto {
        val req = requete.copy(
            marque = requete.marque.trim(),
            modele = requete.modele.trim(),
            couleur = requete.couleur.trim(),
            immatriculation = Validation.normaliserImmatriculation(requete.immatriculation),
        )
        Validation.valider(req).verifier()

        return db.query {
            if (vehicules.immatriculationPrise(req.immatriculation, saufSalarieId = salarieId)) {
                throw ConflictException("Cette immatriculation est déjà enregistrée", "IMMATRICULATION_DEJA_UTILISEE")
            }
            val actuel = vehicules.parSalarie(salarieId)
            if (actuel == null) {
                vehicules.creer(salarieId, req)
            } else {
                // placesProposées ≤ nbPlaces - 1 doit rester vrai pour les trajets déjà proposés
                val maxProposees = vehicules.maxPlacesTrajetsAVenir(actuel.id)
                if (maxProposees != null && maxProposees > req.nbPlaces - 1) {
                    throw ConflictException(
                        "Un trajet à venir propose $maxProposees place(s) : le véhicule doit compter au moins ${maxProposees + 1} places",
                        "PLACES_INSUFFISANTES",
                    )
                }
                vehicules.modifier(actuel.id, req)
            }
            vehicules.parSalarie(salarieId)!!
        }
    }

    suspend fun supprimer(salarieId: Int) {
        db.query {
            val actuel = vehicules.parSalarie(salarieId) ?: throw aucunVehicule()
            if (vehicules.maxPlacesTrajetsAVenir(actuel.id) != null) {
                throw ConflictException("Annulez d'abord vos trajets à venir avant de supprimer votre véhicule", "TRAJETS_A_VENIR")
            }
            vehicules.supprimer(actuel.id)
        }
    }

    private fun aucunVehicule() = NotFoundException("Aucun véhicule enregistré", "AUCUN_VEHICULE")
}
