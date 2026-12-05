package fr.cesi.covoiturage

import fr.cesi.covoiturage.database.DatabaseConfig
import fr.cesi.covoiturage.database.DatabaseFactory
import fr.cesi.covoiturage.database.DatabaseStartupException
import fr.cesi.covoiturage.plugins.configureMonitoring
import fr.cesi.covoiturage.plugins.configureRouting
import fr.cesi.covoiturage.plugins.configureSerialization
import fr.cesi.covoiturage.plugins.configureStatusPages
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStopped
import io.ktor.server.application.log
import io.ktor.server.netty.EngineMain
import java.util.TimeZone
import kotlin.system.exitProcess

const val FUSEAU_HORAIRE = "Europe/Paris"

fun main(args: Array<String>) {
    TimeZone.setDefault(TimeZone.getTimeZone(FUSEAU_HORAIRE))
    EngineMain.main(args)
}

/** Module principal : connexion à la base puis configuration de l'API. */
fun Application.module() {
    val database = try {
        DatabaseFactory.connect(DatabaseConfig.from(environment.config))
    } catch (e: DatabaseStartupException) {
        log.error("\n\n  ❌ Démarrage impossible : ${e.message}\n")
        exitProcess(1)
    }
    monitor.subscribe(ApplicationStopped) { database.close() }

    apiModule(dbCheck = database::isHealthy)
}

/** Configuration de l'API, sans dépendance directe à la base (testable). */
fun Application.apiModule(dbCheck: () -> Boolean) {
    configureSerialization()
    configureMonitoring()
    configureStatusPages()
    configureRouting(dbCheck)
}
