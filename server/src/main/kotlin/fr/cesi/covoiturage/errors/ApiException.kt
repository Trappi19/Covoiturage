package fr.cesi.covoiturage.errors

import io.ktor.http.HttpStatusCode

/** Erreur métier connue : convertie en réponse JSON par StatusPages. */
open class ApiException(
    val status: HttpStatusCode,
    val code: String,
    override val message: String,
    val details: Map<String, String> = emptyMap(),
) : RuntimeException(message)

class BadRequestException(message: String, details: Map<String, String> = emptyMap(), code: String = "REQUETE_INVALIDE") :
    ApiException(HttpStatusCode.BadRequest, code, message, details)

class UnauthorizedException(message: String = "Authentification requise", code: String = "NON_AUTHENTIFIE") :
    ApiException(HttpStatusCode.Unauthorized, code, message)

class ForbiddenException(message: String = "Action non autorisée", code: String = "INTERDIT") :
    ApiException(HttpStatusCode.Forbidden, code, message)

class NotFoundException(message: String, code: String = "INTROUVABLE") :
    ApiException(HttpStatusCode.NotFound, code, message)

class ConflictException(message: String, code: String = "CONFLIT") :
    ApiException(HttpStatusCode.Conflict, code, message)
