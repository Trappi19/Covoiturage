package fr.cesi.covoiturage.database

import io.ktor.server.config.ApplicationConfig

/** Paramètres de connexion, lus depuis application.conf (alimenté par les variables d'environnement). */
data class DatabaseConfig(
    val url: String,
    val user: String,
    val password: String,
    val maxPoolSize: Int,
) {
    /** URL sans paramètres ni identifiants : seule forme autorisée dans les logs. */
    val safeUrl: String
        get() = url.substringBefore('?').replace(Regex("//[^/@]*@"), "//")

    override fun toString() = "DatabaseConfig(url=$safeUrl, user=$user, password=***, maxPoolSize=$maxPoolSize)"

    companion object {
        fun from(config: ApplicationConfig): DatabaseConfig {
            val user = config.propertyOrNull("database.user")?.getString()
            if (user.isNullOrBlank()) {
                throw StartupException(
                    "la variable DB_USER n'est pas définie. Copiez .env.example en .env et renseignez vos identifiants MariaDB."
                )
            }
            return DatabaseConfig(
                url = config.property("database.url").getString(),
                user = user,
                password = config.propertyOrNull("database.password")?.getString().orEmpty(),
                maxPoolSize = config.propertyOrNull("database.maxPoolSize")?.getString()?.toInt() ?: 8,
            )
        }
    }
}

/** Erreur de configuration ou d'environnement empêchant le démarrage (message destiné au développeur). */
class StartupException(message: String, cause: Throwable? = null) : Exception(message, cause)
