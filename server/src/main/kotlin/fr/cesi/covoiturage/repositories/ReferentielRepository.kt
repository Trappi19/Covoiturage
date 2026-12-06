package fr.cesi.covoiturage.repositories

import fr.cesi.covoiturage.database.PosteTable
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.select

/** Accès aux tables entreprise, service et poste. */
class ReferentielRepository {
    fun posteExiste(id: Int): Boolean =
        PosteTable.select(PosteTable.id).where { PosteTable.id eq id }.limit(1).any()
}
