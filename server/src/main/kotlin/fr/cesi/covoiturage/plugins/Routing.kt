package fr.cesi.covoiturage.plugins

import fr.cesi.covoiturage.Services
import fr.cesi.covoiturage.routes.authRoutes
import fr.cesi.covoiturage.routes.healthRoutes
import fr.cesi.covoiturage.routes.meRoutes
import io.ktor.server.application.Application
import io.ktor.server.auth.authenticate
import io.ktor.server.routing.routing

fun Application.configureRouting(services: Services, healthCheck: () -> Boolean) {
    routing {
        // Routes publiques
        healthRoutes(healthCheck)
        authRoutes(services.auth)

        // Routes protégées : JWT obligatoire
        authenticate(AUTH_JWT) {
            meRoutes(services.salaries)
        }
    }
}
