package fr.cesi.covoiturage.plugins

import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import org.slf4j.event.Level

/** Une ligne de log par requête : méthode, chemin (sans query string) et statut. Jamais le corps. */
fun Application.configureMonitoring() {
    install(CallLogging) {
        level = Level.INFO
        filter { it.request.path() != "/health" }
        format { call -> "${call.request.httpMethod.value} ${call.request.path()} → ${call.response.status()?.value}" }
    }
}
