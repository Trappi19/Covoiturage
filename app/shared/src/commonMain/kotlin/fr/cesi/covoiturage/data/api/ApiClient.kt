package fr.cesi.covoiturage.data.api

import co.touchlab.kermit.Logger
import fr.cesi.covoiturage.data.session.SessionStore
import fr.cesi.covoiturage.dto.ErrorResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.request
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.ContentConvertException
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

val AppJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

/**
 * Client HTTP unique de l'app. L'URL du serveur est lue à chaque appel (modifiable dans l'app)
 * et le token JWT est ajouté automatiquement.
 */
class ApiClient(val session: SessionStore) {
    @PublishedApi internal val log = Logger.withTag("API")

    @PublishedApi internal val http = HttpClient {
        expectSuccess = false
        install(ContentNegotiation) { json(AppJson) }
        install(HttpTimeout) {
            connectTimeoutMillis = 5_000
            requestTimeoutMillis = 15_000
            socketTimeoutMillis = 15_000
        }
        install(Logging) {
            // INFO : méthode, URL et statut uniquement (jamais le corps : mots de passe, tokens)
            level = LogLevel.INFO
            logger = object : io.ktor.client.plugins.logging.Logger {
                override fun log(message: String) = Logger.withTag("HTTP").d(message)
            }
            sanitizeHeader { it == "Authorization" }
        }
    }

    @PublishedApi internal fun urlComplete(chemin: String) = session.apiUrl.value.trimEnd('/') + chemin

    suspend inline fun <reified T> get(chemin: String, noinline bloc: HttpRequestBuilder.() -> Unit = {}): ApiResult<T> =
        execute(HttpMethod.Get, chemin, bloc)

    suspend inline fun <reified T> post(chemin: String, noinline bloc: HttpRequestBuilder.() -> Unit = {}): ApiResult<T> =
        execute(HttpMethod.Post, chemin, bloc)

    suspend inline fun <reified T> put(chemin: String, noinline bloc: HttpRequestBuilder.() -> Unit = {}): ApiResult<T> =
        execute(HttpMethod.Put, chemin, bloc)

    suspend inline fun <reified T> delete(chemin: String, noinline bloc: HttpRequestBuilder.() -> Unit = {}): ApiResult<T> =
        execute(HttpMethod.Delete, chemin, bloc)

    suspend inline fun <reified T> execute(
        methode: HttpMethod,
        chemin: String,
        noinline bloc: HttpRequestBuilder.() -> Unit,
    ): ApiResult<T> {
        val token = session.token.value
        return try {
            val reponse = http.request {
                method = methode
                url(urlComplete(chemin))
                contentType(ContentType.Application.Json)
                token?.let { bearerAuth(it) }
                bloc()
            }
            if (reponse.status.isSuccess()) {
                @Suppress("UNCHECKED_CAST")
                ApiResult.Success(if (T::class == Unit::class) Unit as T else reponse.body<T>())
            } else {
                ApiResult.Failure(erreurHttp(reponse, token != null))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ApiResult.Failure(erreurTechnique(e, chemin))
        }
    }

    @PublishedApi internal suspend fun erreurHttp(reponse: HttpResponse, authentifie: Boolean): ApiError {
        val erreur = try {
            reponse.body<ErrorResponse>()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        if (reponse.status == HttpStatusCode.Unauthorized && authentifie && erreur?.code == "TOKEN_INVALIDE") {
            session.deconnecter(expiree = true)
            return ApiError.SessionExpiree
        }
        return ApiError.Http(
            status = reponse.status.value,
            code = erreur?.code ?: "HTTP_${reponse.status.value}",
            message = erreur?.message ?: when (reponse.status.value) {
                in 500..599 -> "Le serveur a rencontré une erreur. Réessayez plus tard."
                else -> "Requête refusée par le serveur (${reponse.status.value})."
            },
            details = erreur?.details.orEmpty(),
        )
    }

    @PublishedApi internal fun erreurTechnique(e: Exception, chemin: String): ApiError {
        log.w { "Échec de l'appel $chemin : ${e::class.simpleName}" }
        return when (e) {
            is HttpRequestTimeoutException, is ConnectTimeoutException -> ApiError.DelaiDepasse
            is SerializationException, is ContentConvertException -> ApiError.Inattendue("Réponse du serveur inattendue. L'app et l'API sont-elles à jour ?")
            else -> ApiError.Reseau
        }
    }
}
