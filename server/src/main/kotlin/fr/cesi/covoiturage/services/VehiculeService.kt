package fr.cesi.covoiturage.services

import fr.cesi.covoiturage.database.AppDatabase
import fr.cesi.covoiturage.database.query
import fr.cesi.covoiturage.dto.VehiculeDto
import fr.cesi.covoiturage.dto.VehiculeRequest
import fr.cesi.covoiturage.errors.ConflictException
import fr.cesi.covoiturage.errors.NotFoundException
import fr.cesi.covoiturage.regles.Regles
import fr.cesi.covoiturage.regles.Validation
import fr.cesi.covoiturage.repositories.VehiculeRepository

/**
 * Véhicules du salarié connecté : jusqu'à [Regles.VEHICULES_MAX], dont un « principal »
 * affiché sur le profil. Un salarié ne peut agir que sur ses propres véhicules (sinon 404).
 */
class VehiculeService(
    private val db: AppDatabase,
    private val vehicules: VehiculeRepository,
) {
    suspend fun mesVehicules(salarieId: Int): List<VehiculeDto> = db.query { vehicules.liste(salarieId) }

    /** Ajoute un véhicule ; le premier devient automatiquement le véhicule affiché. */
    suspend fun ajouter(salarieId: Int, requete: VehiculeRequest): VehiculeDto {
        val req = requete.normaliser()
        Validation.valider(req).verifier()
        return db.query {
            if (vehicules.compter(salarieId) >= Regles.VEHICULES_MAX) {
                throw ConflictException("Vous avez déjà ${Regles.VEHICULES_MAX} véhicules enregistrés", "NB_VEHICULES_MAX")
            }
            verifierImmatriculation(req.immatriculation, saufVehiculeId = null)
            val id = vehicules.creer(salarieId, req)
            if (vehicules.principal(salarieId) == null) vehicules.definirPrincipal(salarieId, id)
            vehicules.duSalarie(salarieId, id)!!
        }
    }

    suspend fun modifier(salarieId: Int, vehiculeId: Int, requete: VehiculeRequest): VehiculeDto {
        val req = requete.normaliser()
        Validation.valider(req).verifier()
        return db.query {
            vehicules.duSalarie(salarieId, vehiculeId) ?: throw introuvable()
            verifierImmatriculation(req.immatriculation, saufVehiculeId = vehiculeId)
            // placesProposées ≤ nbPlaces - 1 doit rester vrai pour les trajets déjà proposés
            val maxProposees = vehicules.maxPlacesTrajetsAVenir(vehiculeId)
            if (maxProposees != null && maxProposees > req.nbPlaces - 1) {
                throw ConflictException(
                    "Un trajet à venir propose $maxProposees place(s) : le véhicule doit compter au moins ${maxProposees + 1} places",
                    "PLACES_INSUFFISANTES",
                )
            }
            vehicules.modifier(vehiculeId, req)
            vehicules.duSalarie(salarieId, vehiculeId)!!
        }
    }

    /** Supprime un véhicule ; si c'était le véhicule affiché, le plus ancien restant le remplace. */
    suspend fun supprimer(salarieId: Int, vehiculeId: Int) {
        db.query {
            val vehicule = vehicules.duSalarie(salarieId, vehiculeId) ?: throw introuvable()
            if (vehicules.maxPlacesTrajetsAVenir(vehiculeId) != null) {
                throw ConflictException("Annulez d'abord les trajets à venir qui utilisent ce véhicule", "TRAJETS_A_VENIR")
            }
            vehicules.supprimer(vehiculeId)
            if (vehicule.principal) {
                vehicules.definirPrincipal(salarieId, vehicules.liste(salarieId).firstOrNull()?.id)
            }
        }
    }

    /** Choisit le véhicule affiché sur le profil ; renvoie la liste à jour. */
    suspend fun definirPrincipal(salarieId: Int, vehiculeId: Int): List<VehiculeDto> = db.query {
        vehicules.duSalarie(salarieId, vehiculeId) ?: throw introuvable()
        vehicules.definirPrincipal(salarieId, vehiculeId)
        vehicules.liste(salarieId)
    }

    private fun verifierImmatriculation(immatriculation: String, saufVehiculeId: Int?) {
        if (vehicules.immatriculationPrise(immatriculation, saufVehiculeId)) {
            throw ConflictException("Cette immatriculation est déjà enregistrée", "IMMATRICULATION_DEJA_UTILISEE")
        }
    }

    private fun VehiculeRequest.normaliser() = copy(
        marque = marque.trim(),
        modele = modele.trim(),
        couleur = couleur.trim(),
        immatriculation = Validation.normaliserImmatriculation(immatriculation),
    )

    private fun introuvable() = NotFoundException("Véhicule introuvable", "VEHICULE_INTROUVABLE")
}
