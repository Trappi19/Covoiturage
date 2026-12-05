package fr.cesi.covoiturage

import fr.cesi.covoiturage.database.DatabaseConfig
import fr.cesi.covoiturage.dto.ErrorResponse
import fr.cesi.covoiturage.dto.HealthResponse
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ApplicationTest {

    private fun ApplicationTestBuilder.jsonClient() = createClient {
        install(ContentNegotiation) { json() }
    }

    @Test
    fun `health renvoie UP quand la base répond`() = testApplication {
        application { apiModule(dbCheck = { true }) }
        val response = jsonClient().get("/health")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(HealthResponse("UP", "UP"), response.body())
    }

    @Test
    fun `health renvoie 503 quand la base est injoignable`() = testApplication {
        application { apiModule(dbCheck = { false }) }
        val response = jsonClient().get("/health")
        assertEquals(HttpStatusCode.ServiceUnavailable, response.status)
        assertEquals("DOWN", response.body<HealthResponse>().database)
    }

    @Test
    fun `route inconnue renvoie une erreur JSON`() = testApplication {
        application { apiModule(dbCheck = { true }) }
        val response = jsonClient().get("/inexistant")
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
