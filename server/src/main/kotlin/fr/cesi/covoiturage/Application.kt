package fr.cesi.covoiturage

import fr.cesi.covoiturage.auth.JwtConfig
import fr.cesi.covoiturage.database.AppDatabase
import fr.cesi.covoiturage.database.DatabaseConfig
import fr.cesi.covoiturage.database.DatabaseFactory
import fr.cesi.covoiturage.database.StartupException
import fr.cesi.covoiturage.plugins.configureMonitoring
import fr.cesi.covoiturage.plugins.configureRouting
import fr.cesi.covoiturage.plugins.configureSecurity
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

/** Module principal : lecture de la configuration, connexion à la base puis configuration de l'API. */
fun Application.module() {
    val (database, jwt) = try {
        val jwt = JwtConfig.from(environment.config)
        DatabaseFactory.connect(DatabaseConfig.from(environment.config)) to jwt
    } catch (e: StartupException) {
        log.error("\n\n  ❌ Démarrage impossible : ${e.message}\n")
        exitProcess(1)
    }
    monitor.subscribe(ApplicationStopped) { database.close() }

    apiModule(database, jwt)
}

/** Configuration de l'API à partir d'une base déjà connectée (utilisé aussi par les tests). */
fun Application.apiModule(
    database: AppDatabase,
    jwt: JwtConfig,
    healthCheck: () -> Boolean = database::isHealthy,
) {
    configureSerialization()
    configureMonitoring()
    configureStatusPages()
    configureSecurity(jwt)
    configureRouting(Services(database, jwt), healthCheck)
}
