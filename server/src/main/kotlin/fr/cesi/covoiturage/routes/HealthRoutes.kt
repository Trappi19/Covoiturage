package fr.cesi.covoiturage.routes

import fr.cesi.covoiturage.dto.HealthResponse
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get

/** GET /health : 200 si l'API et la base répondent, 503 si la base est injoignable. */
fun Route.healthRoutes(dbCheck: () -> Boolean) {
    get("/health") {
        val dbUp = dbCheck()
        call.respond(
            if (dbUp) HttpStatusCode.OK else HttpStatusCode.ServiceUnavailable,
            HealthResponse(status = if (dbUp) "UP" else "DEGRADED", database = if (dbUp) "UP" else "DOWN"),
        )
    }
}
