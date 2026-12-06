package fr.cesi.covoiturage.support

import fr.cesi.covoiturage.apiModule
import fr.cesi.covoiturage.auth.JwtConfig
import fr.cesi.covoiturage.database.AppDatabase
import fr.cesi.covoiturage.database.DatabaseConfig
import fr.cesi.covoiturage.database.DatabaseFactory
import fr.cesi.covoiturage.dto.AuthResponse
import fr.cesi.covoiturage.dto.LoginRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import java.util.concurrent.atomic.AtomicInteger

/**
 * Environnement de test : base MariaDB séparée "covoiturage_test" (jamais "covoiturage"),
 * vidée puis recréée par Flyway (schéma + jeu de données) une fois par exécution des tests.
 * Identifiants : DB_USER / DB_PASSWORD (fichier .env). URL modifiable via TEST_DB_URL.
 */
object TestEnv {
    const val MOT_DE_PASSE_DEMO = "Covoit2026!"
    const val EMAIL_CONDUCTEUR = "lucas.martin@entreprise.example"
    const val EMAIL_PASSAGER = "emma.leroy@entreprise.example"

    val jwt = JwtConfig(secret = "secret-de-test-uniquement-0123456789-abcdef")

    val database: AppDatabase by lazy {
        val url = System.getenv("TEST_DB_URL")
            ?: (System.getenv("DB_URL") ?: "jdbc:mariadb://localhost:3306/covoiturage")
                .substringBefore('?').substringBeforeLast('/') + "/covoiturage_test"
        val user = System.getenv("DB_USER")
            ?: error("DB_USER absent : renseignez le fichier .env pour lancer les tests (base covoiturage_test)")
        DatabaseFactory.connect(
            DatabaseConfig("$url?createDatabaseIfNotExist=true", user, System.getenv("DB_PASSWORD").orEmpty(), 4),
            viderAvant = true,
        )
    }

    private val compteur = AtomicInteger()

    /** Email unique pour les comptes créés pendant les tests. */
    fun emailUnique(prefixe: String = "test") = "$prefixe.${System.nanoTime()}.${compteur.incrementAndGet()}@test.example"
}

/** Lance l'API complète sur la base de test et fournit un client JSON. */
fun apiTest(block: suspend ApplicationTestBuilder.(HttpClient) -> Unit) = testApplication {
    environment { config = MapApplicationConfig() }
    application { apiModule(TestEnv.database, TestEnv.jwt) }
    val client = createClient {
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        defaultRequest { contentType(ContentType.Application.Json) }
    }
    block(client)
}

suspend fun HttpClient.login(email: String, motDePasse: String = TestEnv.MOT_DE_PASSE_DEMO): AuthResponse =
    post("/auth/login") { setBody(LoginRequest(email, motDePasse)) }.body()

fun HttpRequestBuilder.auth(token: String) = bearerAuth(token)
