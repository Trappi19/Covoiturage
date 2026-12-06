package fr.cesi.covoiturage.routes

import fr.cesi.covoiturage.dto.UpdateProfilRequest
import fr.cesi.covoiturage.dto.VehiculeRequest
import fr.cesi.covoiturage.plugins.salarieId
import fr.cesi.covoiturage.services.SalarieService
import fr.cesi.covoiturage.services.VehiculeService
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

/** Routes du salarié connecté (protégées par JWT) : il ne peut agir que sur ses propres données. */
fun Route.meRoutes(salaries: SalarieService, vehicules: VehiculeService) {
    route("/me") {
        get {
            call.respond(salaries.profil(call.salarieId()))
        }
        put {
            call.respond(salaries.modifierProfil(call.salarieId(), call.receive<UpdateProfilRequest>()))
        }

        route("/vehicules") {
            get {
                call.respond(vehicules.mesVehicules(call.salarieId()))
            }
            post {
                call.respond(HttpStatusCode.Created, vehicules.ajouter(call.salarieId(), call.receive<VehiculeRequest>()))
            }
            route("/{id}") {
                put {
                    call.respond(vehicules.modifier(call.salarieId(), call.idParam(), call.receive<VehiculeRequest>()))
                }
                delete {
                    vehicules.supprimer(call.salarieId(), call.idParam())
                    call.respond(HttpStatusCode.NoContent)
                }
                // Véhicule affiché sur le profil
                put("/principal") {
                    call.respond(vehicules.definirPrincipal(call.salarieId(), call.idParam()))
                }
            }
        }
    }
}
