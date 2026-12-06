package fr.cesi.covoiturage

import fr.cesi.covoiturage.database.DatabaseConfig
import fr.cesi.covoiturage.dto.ErrorResponse
import fr.cesi.covoiturage.dto.HealthResponse
import fr.cesi.covoiturage.support.TestEnv
import fr.cesi.covoiturage.support.apiTest
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.testApplication
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ApplicationTest {

    @Test
    fun `health renvoie UP quand la base répond`() = apiTest { client ->
        val response = client.get("/health")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(HealthResponse("UP", "UP"), response.body())
    }

    @Test
    fun `health renvoie 503 quand la base est injoignable`() = testApplication {
        environment { config = MapApplicationConfig() }
        application { apiModule(TestEnv.database, TestEnv.jwt, healthCheck = { false }) }
        val client = createClient { install(ContentNegotiation) { json() } }
        val response = client.get("/health")
        assertEquals(HttpStatusCode.ServiceUnavailable, response.status)
        assertEquals("DOWN", response.body<HealthResponse>().database)
    }

    @Test
    fun `route inconnue renvoie une erreur JSON`() = apiTest { client ->
        val response = client.get("/inexistant")
        assertEquals(HttpStatusCode.NotFound, response.status)
        assertEquals("INTROUVABLE", response.body<ErrorResponse>().code)
    }

    @Test
    fun `les identifiants n'apparaissent jamais dans l'URL loggée`() {
        val config = DatabaseConfig("jdbc:mariadb://bob:secret@localhost:3306/covoiturage?password=secret", "bob", "secret", 5)
        assertEquals("jdbc:mariadb://localhost:3306/covoiturage", config.safeUrl)
        assertFalse("secret" in config.toString())
    }
}
