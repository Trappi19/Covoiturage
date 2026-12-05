package fr.cesi.covoiturage.plugins

import fr.cesi.covoiturage.routes.healthRoutes
import io.ktor.server.application.Application
import io.ktor.server.routing.routing

fun Application.configureRouting(dbCheck: () -> Boolean) {
    routing {
        healthRoutes(dbCheck)
    }
}
