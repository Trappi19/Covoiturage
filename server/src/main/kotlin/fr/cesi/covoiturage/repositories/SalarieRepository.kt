package fr.cesi.covoiturage.repositories

import fr.cesi.covoiturage.database.PosteTable
import fr.cesi.covoiturage.database.ReservationTable
import fr.cesi.covoiturage.database.SalarieTable
import fr.cesi.covoiturage.database.ServiceTable
import fr.cesi.covoiturage.database.TrajetTable
import fr.cesi.covoiturage.database.VehiculeTable
import fr.cesi.covoiturage.database.maintenant
import fr.cesi.covoiturage.dto.SalarieDto
import fr.cesi.covoiturage.model.StatutReservation
import fr.cesi.covoiturage.model.StatutTrajet
import kotlinx.datetime.LocalDateTime
import org.jetbrains.exposed.v1.core.JoinType
import org.jetbrains.exposed.v1.core.Op
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greater
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.update

/** Accès à la table salarie. Les fonctions doivent être appelées dans une transaction. */
class SalarieRepository {

    data class Identifiants(val id: Int, val motDePasseHash: String)

    data class NouveauSalarie(
        val nom: String,
        val prenom: String,
        val email: String,
        val motDePasseHash: String,
        val telephone: String?,
        val posteId: Int,
        val adresse: String,
        val latitude: Double,
        val longitude: Double,
        val dateInscription: LocalDateTime,
    )

    fun emailExiste(email: String): Boolean =
        SalarieTable.select(SalarieTable.id).where { SalarieTable.email eq email }.limit(1).any()

    fun identifiantsParEmail(email: String): Identifiants? =
        SalarieTable.select(SalarieTable.id, SalarieTable.motDePasseHash)
            .where { SalarieTable.email eq email }
            .singleOrNull()
            ?.let { Identifiants(it[SalarieTable.id], it[SalarieTable.motDePasseHash]) }

    fun creer(s: NouveauSalarie): Int = SalarieTable.insert {
        it[nom] = s.nom
        it[prenom] = s.prenom
        it[email] = s.email
        it[motDePasseHash] = s.motDePasseHash
        it[telephone] = s.telephone
        it[posteId] = s.posteId
        it[adresse] = s.adresse
        it[latitude] = s.latitude.toCoordonnee()
        it[longitude] = s.longitude.toCoordonnee()
        it[dateInscription] = s.dateInscription
    }[SalarieTable.id]

    fun mettreAJour(id: Int, nom: String, prenom: String, telephone: String?, posteId: Int, adresse: String, latitude: Double, longitude: Double) {
        SalarieTable.update({ SalarieTable.id eq id }) {
            it[SalarieTable.nom] = nom
            it[SalarieTable.prenom] = prenom
            it[SalarieTable.telephone] = telephone
            it[SalarieTable.posteId] = posteId
            it[SalarieTable.adresse] = adresse
            it[SalarieTable.latitude] = latitude.toCoordonnee()
            it[SalarieTable.longitude] = longitude.toCoordonnee()
        }
    }

    fun posteId(id: Int): Int? =
        SalarieTable.select(SalarieTable.posteId).where { SalarieTable.id eq id }.singleOrNull()?.get(SalarieTable.posteId)

    /** Profil complet (poste, service, véhicule éventuel). */
    fun profil(id: Int): SalarieDto? =
        SalarieTable
            .join(PosteTable, JoinType.INNER, SalarieTable.posteId, PosteTable.id)
            .join(ServiceTable, JoinType.INNER, PosteTable.serviceId, ServiceTable.id)
            .join(VehiculeTable, JoinType.LEFT, SalarieTable.id, VehiculeTable.salarieId)
            .selectAll()
            .where { SalarieTable.id eq id }
            .singleOrNull()
            ?.let { row ->
                SalarieDto(
                    id = row[SalarieTable.id],
                    nom = row[SalarieTable.nom],
                    prenom = row[SalarieTable.prenom],
                    email = row[SalarieTable.email],
                    telephone = row[SalarieTable.telephone],
                    poste = row.toPosteDto(),
                    adresse = row[SalarieTable.adresse],
                    latitude = row[SalarieTable.latitude].toDouble(),
                    longitude = row[SalarieTable.longitude].toDouble(),
                    dateInscription = row[SalarieTable.dateInscription],
                    vehicule = row.getOrNull(VehiculeTable.id)?.let { row.toVehiculeDto() },
                )
            }

    /**
     * Vrai si le salarié a des engagements à venir dont l'heure dépend de son poste :
     * trajets planifiés en tant que conducteur, ou réservations en attente / acceptées en tant que passager.
     */
    fun aDesEngagementsAVenir(id: Int): Boolean {
        val now = maintenant()
        val aVenir: Op<Boolean> = (TrajetTable.dateTrajet greater now.date) or
            ((TrajetTable.dateTrajet eq now.date) and (TrajetTable.heure greater now.time))

        val commeConducteur = TrajetTable.select(TrajetTable.id)
            .where { (TrajetTable.conducteurId eq id) and (TrajetTable.statut eq StatutTrajet.PLANIFIE.name) and aVenir }
            .limit(1).any()
        if (commeConducteur) return true

        return ReservationTable.join(TrajetTable, JoinType.INNER, ReservationTable.trajetId, TrajetTable.id)
            .select(ReservationTable.id)
            .where {
                (ReservationTable.passagerId eq id) and
                    (ReservationTable.statut inList listOf(StatutReservation.EN_ATTENTE.name, StatutReservation.ACCEPTEE.name)) and
                    (TrajetTable.statut eq StatutTrajet.PLANIFIE.name) and aVenir
            }
            .limit(1).any()
    }
}
