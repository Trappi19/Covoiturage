package fr.cesi.covoiturage.routes

import fr.cesi.covoiturage.dto.LoginRequest
import fr.cesi.covoiturage.dto.RegisterRequest
import fr.cesi.covoiturage.services.AuthService
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

fun Route.authRoutes(auth: AuthService) {
    route("/auth") {
        post("/register") {
            call.respond(HttpStatusCode.Created, auth.inscrire(call.receive<RegisterRequest>()))
        }
        post("/login") {
            call.respond(auth.connecter(call.receive<LoginRequest>()))
        }
    }
}
