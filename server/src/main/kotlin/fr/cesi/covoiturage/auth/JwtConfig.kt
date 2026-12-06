package fr.cesi.covoiturage.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import fr.cesi.covoiturage.database.StartupException
import io.ktor.server.config.ApplicationConfig
import java.util.Date
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

/** Génération et vérification des tokens JWT (HMAC-SHA256). */
class JwtConfig(
    secret: String,
    val issuer: String = "covoiturage-api",
    val audience: String = "covoiturage-app",
    val validity: Duration = 7.days,
) {
    private val algorithm = Algorithm.HMAC256(secret)

    val verifier: JWTVerifier = JWT.require(algorithm)
        .withIssuer(issuer)
        .withAudience(audience)
        .build()

    fun generer(salarieId: Int): String {
        val now = System.currentTimeMillis()
        return JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim(CLAIM_SALARIE_ID, salarieId)
            .withIssuedAt(Date(now))
            .withExpiresAt(Date(now + validity.inWholeMilliseconds))
            .sign(algorithm)
    }

    companion object {
        const val CLAIM_SALARIE_ID = "sid"
        private const val SECRET_MIN = 32

        fun from(config: ApplicationConfig): JwtConfig {
            val secret = config.propertyOrNull("jwt.secret")?.getString()
            if (secret.isNullOrBlank() || secret.length < SECRET_MIN) {
                throw StartupException(
                    "la variable JWT_SECRET est absente ou trop courte ($SECRET_MIN caractères minimum). Renseignez-la dans votre fichier .env."
                )
            }
            return JwtConfig(
                secret = secret,
                issuer = config.property("jwt.issuer").getString(),
                audience = config.property("jwt.audience").getString(),
                validity = config.property("jwt.validityDays").getString().toInt().days,
            )
        }
    }
}
