package fr.cesi.covoiturage.database

import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.datetime.date
import org.jetbrains.exposed.v1.datetime.datetime
import org.jetbrains.exposed.v1.datetime.time

/*
 * Correspondance Exposed des tables créées par les migrations Flyway (db/migration).
 * Le schéma est géré uniquement par Flyway : ces objets servent aux requêtes, jamais à créer les tables.
 */

object EntrepriseTable : Table("entreprise") {
    val id = integer("id").autoIncrement()
    val nom = varchar("nom", 100)
    val adresse = varchar("adresse", 255)
    val latitude = decimal("latitude", 9, 6)
    val longitude = decimal("longitude", 9, 6)
    override val primaryKey = PrimaryKey(id)
}

object ServiceTable : Table("service") {
    val id = integer("id").autoIncrement()
    val nom = varchar("nom", 50)
    override val primaryKey = PrimaryKey(id)
}

object PosteTable : Table("poste") {
    val id = integer("id").autoIncrement()
    val serviceId = integer("service_id").references(ServiceTable.id)
    val libelle = varchar("libelle", 100)
    val heureDebut = time("heure_debut")
    val heureFin = time("heure_fin")
    val joursTravailles = varchar("jours_travailles", 27)
    override val primaryKey = PrimaryKey(id)
}

object SalarieTable : Table("salarie") {
    val id = integer("id").autoIncrement()
    val nom = varchar("nom", 80)
    val prenom = varchar("prenom", 80)
    val email = varchar("email", 150)
    val motDePasseHash = varchar("mot_de_passe_hash", 100)
    val role = varchar("role", 10)
    val telephone = varchar("telephone", 20).nullable()
    val posteId = integer("poste_id").references(PosteTable.id)
    /** Véhicule affiché sur le profil (clé étrangère déclarée dans la migration V6). */
    val vehiculePrincipalId = integer("vehicule_principal_id").nullable()
    val adresse = varchar("adresse", 255)
    val latitude = decimal("latitude", 9, 6)
    val longitude = decimal("longitude", 9, 6)
    val dateInscription = datetime("date_inscription")
    override val primaryKey = PrimaryKey(id)
}

object VehiculeTable : Table("vehicule") {
    val id = integer("id").autoIncrement()
    val salarieId = integer("salarie_id").references(SalarieTable.id)
    val marque = varchar("marque", 50)
    val modele = varchar("modele", 50)
    val couleur = varchar("couleur", 30)
    val immatriculation = varchar("immatriculation", 9)
    val nbPlaces = integer("nb_places")
    override val primaryKey = PrimaryKey(id)
}

object TrajetTable : Table("trajet") {
    val id = integer("id").autoIncrement()
    val conducteurId = integer("conducteur_id").references(SalarieTable.id)
    /** Null si le véhicule a été supprimé depuis (trajets passés uniquement). */
    val vehiculeId = integer("vehicule_id").references(VehiculeTable.id).nullable()
    val dateTrajet = date("date_trajet")
    val sens = varchar("sens", 10)
    val heure = time("heure")
    val placesProposees = integer("places_proposees")
    val statut = varchar("statut", 10)
    val commentaire = varchar("commentaire", 255).nullable()
    val dateCreation = datetime("date_creation")
    override val primaryKey = PrimaryKey(id)
}

object ReservationTable : Table("reservation") {
    val id = integer("id").autoIncrement()
    val trajetId = integer("trajet_id").references(TrajetTable.id)
    val passagerId = integer("passager_id").references(SalarieTable.id)
    val statut = varchar("statut", 12)
    val message = varchar("message", 255).nullable()
    val dateDemande = datetime("date_demande")
    override val primaryKey = PrimaryKey(id)
}

object EvaluationTable : Table("evaluation") {
    val id = integer("id").autoIncrement()
    val trajetId = integer("trajet_id").references(TrajetTable.id)
    val passagerId = integer("passager_id").references(SalarieTable.id)
    val conducteurId = integer("conducteur_id").references(SalarieTable.id)
    val trajetEffectue = bool("trajet_effectue")
    val note = integer("note").nullable()
    val commentaire = varchar("commentaire", 255).nullable()
    val dateEvaluation = datetime("date_evaluation")
    val pointsAttribues = integer("points_attribues")
    override val primaryKey = PrimaryKey(id)
}
