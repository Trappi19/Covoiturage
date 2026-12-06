package fr.cesi.covoiturage.plugins

import fr.cesi.covoiturage.auth.JwtConfig
import fr.cesi.covoiturage.dto.ErrorResponse
import fr.cesi.covoiturage.errors.UnauthorizedException
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.auth.principal
import io.ktor.server.response.respond

const val AUTH_JWT = "auth-jwt"

fun Application.configureSecurity(jwtConfig: JwtConfig) {
    install(Authentication) {
        jwt(AUTH_JWT) {
            realm = "covoiturage"
            verifier(jwtConfig.verifier)
            validate { credential ->
                credential.payload.getClaim(JwtConfig.CLAIM_SALARIE_ID).asInt()?.let { JWTPrincipal(credential.payload) }
            }
            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ErrorResponse("TOKEN_INVALIDE", "Session expirée ou invalide, veuillez vous reconnecter"),
                )
            }
        }
    }
}

/** Identifiant du salarié connecté (extrait du JWT). */
fun ApplicationCall.salarieId(): Int =
    principal<JWTPrincipal>()?.payload?.getClaim(JwtConfig.CLAIM_SALARIE_ID)?.asInt()
        ?: throw UnauthorizedException()
