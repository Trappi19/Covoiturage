package fr.cesi.covoiturage.plugins

import fr.cesi.covoiturage.dto.ErrorResponse
import fr.cesi.covoiturage.errors.ApiException
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import io.ktor.server.response.respond

/** Toutes les erreurs sont renvoyées au format [ErrorResponse]. */
fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<ApiException> { call, e ->
            call.respond(e.status, ErrorResponse(e.code, e.message, e.details))
        }
        // Corps JSON illisible, paramètre manquant ou mal typé
        exception<BadRequestException> { call, _ ->
            call.respond(HttpStatusCode.BadRequest, ErrorResponse("REQUETE_INVALIDE", "Requête invalide ou incomplète"))
        }
        exception<Throwable> { call, e ->
            call.application.log.error("Erreur inattendue sur ${call.request.httpMethod.value} ${call.request.path()}", e)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("ERREUR_SERVEUR", "Erreur interne du serveur"))
        }
        status(HttpStatusCode.NotFound) { call, status ->
            call.respond(status, ErrorResponse("INTROUVABLE", "Ressource introuvable"))
        }
        status(HttpStatusCode.MethodNotAllowed) { call, status ->
            call.respond(status, ErrorResponse("METHODE_NON_AUTORISEE", "Méthode non autorisée"))
        }
        status(HttpStatusCode.UnsupportedMediaType) { call, status ->
            call.respond(status, ErrorResponse("FORMAT_NON_SUPPORTE", "Le corps de la requête doit être en JSON"))
        }
    }
}
