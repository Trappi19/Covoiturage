package fr.cesi.covoiturage.services

import fr.cesi.covoiturage.auth.JwtConfig
import fr.cesi.covoiturage.auth.PasswordHasher
import fr.cesi.covoiturage.database.AppDatabase
import fr.cesi.covoiturage.database.maintenant
import fr.cesi.covoiturage.database.query
import fr.cesi.covoiturage.dto.AuthResponse
import fr.cesi.covoiturage.dto.LoginRequest
import fr.cesi.covoiturage.dto.RegisterRequest
import fr.cesi.covoiturage.errors.BadRequestException
import fr.cesi.covoiturage.errors.ConflictException
import fr.cesi.covoiturage.errors.UnauthorizedException
import fr.cesi.covoiturage.regles.Validation
import fr.cesi.covoiturage.repositories.ReferentielRepository
import fr.cesi.covoiturage.repositories.SalarieRepository
import fr.cesi.covoiturage.repositories.VehiculeRepository

class AuthService(
    private val db: AppDatabase,
    private val jwt: JwtConfig,
    private val salaries: SalarieRepository,
    private val referentiel: ReferentielRepository,
    private val vehicules: VehiculeRepository,
) {

    /** Inscription complète (salarié + véhicule facultatif) dans une seule transaction. */
    suspend fun inscrire(requete: RegisterRequest): AuthResponse {
        val req = requete.normaliser()
        Validation.valider(req).verifier()

        val profil = db.query {
            if (!referentiel.posteExiste(req.posteId)) {
                throw BadRequestException("Poste inconnu", mapOf("posteId" to "Poste inconnu"))
            }
            if (salaries.emailExiste(req.email)) {
                throw ConflictException("Un compte existe déjà avec cet email", "EMAIL_DEJA_UTILISE")
            }
            req.vehicule?.let {
                if (vehicules.immatriculationPrise(it.immatriculation)) {
                    throw ConflictException("Cette immatriculation est déjà enregistrée", "IMMATRICULATION_DEJA_UTILISEE")
                }
            }
            val id = salaries.creer(
                SalarieRepository.NouveauSalarie(
                    nom = req.nom,
                    prenom = req.prenom,
                    email = req.email,
                    motDePasseHash = PasswordHasher.hacher(req.motDePasse),
                    telephone = req.telephone,
                    posteId = req.posteId,
                    adresse = req.adresse,
                    latitude = req.latitude,
                    longitude = req.longitude,
                    dateInscription = maintenant(),
                )
            )
            // Le véhicule saisi à l'inscription devient le véhicule affiché sur le profil
            req.vehicule?.let { vehicules.definirPrincipal(id, vehicules.creer(id, it)) }
            salaries.profil(id)!!
        }
        return AuthResponse(jwt.generer(profil.id), profil)
    }

    suspend fun connecter(requete: LoginRequest): AuthResponse {
        val req = requete.copy(email = Validation.normaliserEmail(requete.email))
        Validation.valider(req).verifier()

        val profil = db.query {
            val identifiants = salaries.identifiantsParEmail(req.email)
            // Vérification systématique (même si l'email est inconnu) : temps de réponse constant
            val valide = PasswordHasher.verifier(req.motDePasse, identifiants?.motDePasseHash ?: PasswordHasher.HASH_FACTICE)
            if (identifiants == null || !valide) {
                throw UnauthorizedException("Email ou mot de passe incorrect", "IDENTIFIANTS_INVALIDES")
            }
            salaries.profil(identifiants.id)!!
        }
        return AuthResponse(jwt.generer(profil.id), profil)
    }

    private fun RegisterRequest.normaliser() = copy(
        nom = nom.trim(),
        prenom = prenom.trim(),
        email = Validation.normaliserEmail(email),
        telephone = telephone?.takeIf { it.isNotBlank() }?.let(Validation::normaliserTelephone),
        adresse = adresse.trim(),
        vehicule = vehicule?.let { it.copy(immatriculation = Validation.normaliserImmatriculation(it.immatriculation)) },
    )
}

/** Lève une erreur 400 avec le détail par champ si la map d'erreurs n'est pas vide. */
fun Map<String, String>.verifier() {
    if (isNotEmpty()) throw BadRequestException("Certains champs sont invalides", this, "VALIDATION")
}
