package fr.cesi.covoiturage.routes

import fr.cesi.covoiturage.dto.UpdateProfilRequest
import fr.cesi.covoiturage.plugins.salarieId
import fr.cesi.covoiturage.services.SalarieService
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import io.ktor.server.routing.put
import io.ktor.server.routing.route

/** Routes du salarié connecté (protégées par JWT). */
fun Route.meRoutes(salaries: SalarieService) {
    route("/me") {
        get {
            call.respond(salaries.profil(call.salarieId()))
        }
        put {
            call.respond(salaries.modifierProfil(call.salarieId(), call.receive<UpdateProfilRequest>()))
        }
    }
}
