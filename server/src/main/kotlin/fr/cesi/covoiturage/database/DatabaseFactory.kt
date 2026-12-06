package fr.cesi.covoiturage.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import com.zaxxer.hikari.pool.HikariPool
import org.flywaydb.core.Flyway
import org.flywaydb.core.api.FlywayException
import org.jetbrains.exposed.v1.jdbc.Database
import org.slf4j.LoggerFactory
import java.net.ConnectException
import java.sql.SQLException

/** Base de données prête à l'emploi : pool de connexions + Exposed. */
class AppDatabase(private val dataSource: HikariDataSource, val exposed: Database) {

    fun isHealthy(): Boolean = try {
        dataSource.connection.use { it.isValid(2) }
    } catch (_: SQLException) {
        false
    }

    fun close() = dataSource.close()
}

object DatabaseFactory {
    private val log = LoggerFactory.getLogger(DatabaseFactory::class.java)

    /**
     * Ouvre le pool, applique les migrations Flyway (schéma + jeu de données) puis branche Exposed.
     * [viderAvant] (tests uniquement) supprime tout le contenu de la base avant migration :
     * refusé si le nom de la base ne se termine pas par "_test".
     */
    fun connect(config: DatabaseConfig, viderAvant: Boolean = false): AppDatabase {
        require(!viderAvant || config.safeUrl.endsWith("_test")) { "Nettoyage interdit hors d'une base *_test" }
        log.info("Connexion à ${config.safeUrl} (utilisateur ${config.user})")
        val dataSource = openPool(config)
        try {
            migrate(dataSource, viderAvant)
        } catch (e: FlywayException) {
            dataSource.close()
            throw StartupException("échec des migrations Flyway : ${e.message?.lineSequence()?.firstOrNull()}", e)
        }
        return AppDatabase(dataSource, Database.connect(dataSource))
    }

    private fun openPool(config: DatabaseConfig): HikariDataSource {
        val hikari = HikariConfig().apply {
            jdbcUrl = config.url
            username = config.user
            password = config.password
            driverClassName = "org.mariadb.jdbc.Driver"
            maximumPoolSize = config.maxPoolSize
            minimumIdle = 2
            poolName = "covoiturage"
            connectionTimeout = 5_000
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
        }
        return try {
            HikariDataSource(hikari)
        } catch (e: HikariPool.PoolInitializationException) {
            throw StartupException(explain(e, config), e)
        }
    }

    private fun migrate(dataSource: HikariDataSource, viderAvant: Boolean) {
        val flyway = Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .cleanDisabled(!viderAvant)
            .load()
        if (viderAvant) flyway.clean()
        val result = flyway.migrate()
        log.info("Migrations Flyway : ${result.migrationsExecuted} appliquée(s), schéma en version ${result.targetSchemaVersion ?: "à jour"}")
    }

    /** Traduit l'erreur de connexion en message compréhensible (sans identifiants). */
    private fun explain(e: Throwable, config: DatabaseConfig): String {
        val causes = generateSequence(e) { it.cause }.toList()
        val messages = causes.mapNotNull { it.message }.joinToString(" | ")
        val database = config.safeUrl.substringAfterLast('/')
        return when {
            causes.any { it is ConnectException } || "Connection refused" in messages || "Socket fail" in messages ->
                "MariaDB est injoignable (${config.safeUrl}). Vérifiez que le service MariaDB est démarré."
            "Unknown database" in messages ->
                "la base '$database' n'existe pas. Créez-la avec :\n" +
                    "     CREATE DATABASE $database CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
            "Access denied" in messages || "authentication" in messages.lowercase() ->
                "accès refusé pour l'utilisateur '${config.user}'. Vérifiez DB_USER / DB_PASSWORD dans votre fichier .env."
            else -> "connexion à MariaDB impossible (${config.safeUrl}) : ${causes.last().message}"
        }
    }
}
