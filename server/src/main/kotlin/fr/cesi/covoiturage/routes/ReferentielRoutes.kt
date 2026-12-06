package fr.cesi.covoiturage.routes

import fr.cesi.covoiturage.dto.PosteRequest
import fr.cesi.covoiturage.errors.BadRequestException
import fr.cesi.covoiturage.plugins.AUTH_JWT
import fr.cesi.covoiturage.plugins.salarieId
import fr.cesi.covoiturage.services.ReferentielService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

/**
 * Lecture publique : l'écran d'inscription a besoin des postes AVANT que le compte existe
 * (données non sensibles). Écriture : JWT + rôle ADMIN.
 */
fun Route.referentielRoutes(referentiel: ReferentielService) {
    get("/entreprise") { call.respond(referentiel.entreprise()) }
    get("/services") { call.respond(referentiel.services()) }

    route("/postes") {
        get { call.respond(referentiel.postes()) }

        authenticate(AUTH_JWT) {
            post {
                call.respond(HttpStatusCode.Created, referentiel.creerPoste(call.salarieId(), call.receive<PosteRequest>()))
            }
            put("/{id}") {
                call.respond(referentiel.modifierPoste(call.salarieId(), call.idParam(), call.receive<PosteRequest>()))
            }
            delete("/{id}") {
                referentiel.supprimerPoste(call.salarieId(), call.idParam())
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}

/** Paramètre de chemin {id} entier, sinon 400. */
fun ApplicationCall.idParam(nom: String = "id"): Int =
    parameters[nom]?.toIntOrNull() ?: throw BadRequestException("Identifiant invalide")
