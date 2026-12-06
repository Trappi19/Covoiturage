package fr.cesi.covoiturage

import fr.cesi.covoiturage.auth.JwtConfig
import fr.cesi.covoiturage.database.AppDatabase
import fr.cesi.covoiturage.repositories.ReferentielRepository
import fr.cesi.covoiturage.repositories.SalarieRepository
import fr.cesi.covoiturage.repositories.VehiculeRepository
import fr.cesi.covoiturage.services.AuthService
import fr.cesi.covoiturage.services.ReferentielService
import fr.cesi.covoiturage.services.SalarieService
import fr.cesi.covoiturage.services.VehiculeService

/** Assemblage des dépendances de l'API (injection manuelle, suffisante côté serveur). */
class Services(db: AppDatabase, jwt: JwtConfig) {
    private val salarieRepository = SalarieRepository()
    private val referentielRepository = ReferentielRepository()
    private val vehiculeRepository = VehiculeRepository()

    val auth = AuthService(db, jwt, salarieRepository, referentielRepository, vehiculeRepository)
    val salaries = SalarieService(db, salarieRepository, referentielRepository)
    val vehicules = VehiculeService(db, vehiculeRepository)
    val referentiel = ReferentielService(db, referentielRepository, salarieRepository)
}
