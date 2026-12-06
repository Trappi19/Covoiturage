package fr.cesi.covoiturage.repositories

import fr.cesi.covoiturage.database.PosteTable
import fr.cesi.covoiturage.database.ReservationTable
import fr.cesi.covoiturage.database.SalarieTable
import fr.cesi.covoiturage.database.ServiceTable
import fr.cesi.covoiturage.database.TrajetTable
import fr.cesi.covoiturage.database.VehiculeTable
import fr.cesi.covoiturage.database.maintenant
import fr.cesi.covoiturage.dto.SalarieDto
import fr.cesi.covoiturage.model.Role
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
        it[role] = Role.SALARIE.name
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

    fun role(id: Int): Role? =
        SalarieTable.select(SalarieTable.role).where { SalarieTable.id eq id }.singleOrNull()?.let { Role.valueOf(it[SalarieTable.role]) }

    fun posteId(id: Int): Int? =
        SalarieTable.select(SalarieTable.posteId).where { SalarieTable.id eq id }.singleOrNull()?.get(SalarieTable.posteId)

    /** Profil complet (poste, service, véhicule éventuel). */
    fun profil(id: Int): SalarieDto? =
        SalarieTable
            .join(PosteTable, JoinType.INNER, SalarieTable.posteId, PosteTable.id)
            .join(ServiceTable, JoinType.INNER, PosteTable.serviceId, ServiceTable.id)
            .join(VehiculeTable, JoinType.LEFT, SalarieTable.vehiculePrincipalId, VehiculeTable.id)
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
                    vehicule = row.getOrNull(VehiculeTable.id)?.let { row.toVehiculeDto().copy(principal = true) },
                    role = Role.valueOf(row[SalarieTable.role]),
                    vehicules = VehiculeTable.selectAll()
                        .where { VehiculeTable.salarieId eq id }
                        .orderBy(VehiculeTable.id)
                        .map { v -> v.toVehiculeDto().let { it.copy(principal = it.id == row[SalarieTable.vehiculePrincipalId]) } },
                )
            }

    /**
     * Vrai si le salarié a des engagements à venir dont l'heure dépend de son poste :
     * trajets planifiés en tant que conducteur, ou réservations en attente / acceptées en tant que passager.
     */
    fun aDesEngagementsAVenir(id: Int): Boolean = aDesEngagementsAVenir(SalarieTable.id eq id)

    /** Idem pour tous les salariés d'un poste (modification des horaires d'un poste). */
    fun posteADesEngagementsAVenir(posteId: Int): Boolean = aDesEngagementsAVenir(SalarieTable.posteId eq posteId)

    private fun aDesEngagementsAVenir(filtreSalarie: Op<Boolean>): Boolean {
        val now = maintenant()
        val aVenir: Op<Boolean> = (TrajetTable.dateTrajet greater now.date) or
            ((TrajetTable.dateTrajet eq now.date) and (TrajetTable.heure greater now.time))

        val commeConducteur = TrajetTable.join(SalarieTable, JoinType.INNER, TrajetTable.conducteurId, SalarieTable.id)
            .select(TrajetTable.id)
            .where { filtreSalarie and (TrajetTable.statut eq StatutTrajet.PLANIFIE.name) and aVenir }
            .limit(1).any()
        if (commeConducteur) return true

        return ReservationTable.join(TrajetTable, JoinType.INNER, ReservationTable.trajetId, TrajetTable.id)
            .join(SalarieTable, JoinType.INNER, ReservationTable.passagerId, SalarieTable.id)
            .select(ReservationTable.id)
            .where {
                filtreSalarie and
                    (ReservationTable.statut inList listOf(StatutReservation.EN_ATTENTE.name, StatutReservation.ACCEPTEE.name)) and
                    (TrajetTable.statut eq StatutTrajet.PLANIFIE.name) and aVenir
            }
            .limit(1).any()
    }
}
