package fr.cesi.covoiturage.database

import fr.cesi.covoiturage.FUSEAU_HORAIRE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.time.Clock

/** Exécute [block] dans une transaction, hors du thread de Ktor (JDBC est bloquant). */
suspend fun <T> AppDatabase.query(block: JdbcTransaction.() -> T): T =
    withContext(Dispatchers.IO) { transaction(exposed) { block() } }

/** Date et heure courantes à Paris (référence pour « passé » / « à venir »). */
fun maintenant(): LocalDateTime = Clock.System.now().toLocalDateTime(TimeZone.of(FUSEAU_HORAIRE))
