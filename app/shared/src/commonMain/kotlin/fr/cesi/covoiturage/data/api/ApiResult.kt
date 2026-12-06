package fr.cesi.covoiturage.data.api

/** Résultat d'un appel à l'API : jamais d'exception remontée aux écrans. */
sealed interface ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>
    data class Failure(val error: ApiError) : ApiResult<Nothing>
}

/** Erreur d'appel, avec un message affichable tel quel. */
sealed class ApiError(open val message: String) {
    /** Serveur injoignable : PC éteint, mauvais réseau, mauvaise adresse… */
    data object Reseau : ApiError("Serveur injoignable. Vérifiez votre connexion et l'adresse du serveur.")

    data object DelaiDepasse : ApiError("Le serveur met trop de temps à répondre. Réessayez.")

    /** Token absent, expiré ou invalide : l'utilisateur doit se reconnecter. */
    data object SessionExpiree : ApiError("Votre session a expiré, veuillez vous reconnecter.")

    /** Erreur renvoyée par l'API (4xx / 5xx) au format ErrorResponse. */
    data class Http(
        val status: Int,
        val code: String,
        override val message: String,
        val details: Map<String, String> = emptyMap(),
    ) : ApiError(message)

    data class Inattendue(override val message: String = "Une erreur inattendue est survenue.") : ApiError(message)
}

inline fun <T, R> ApiResult<T>.map(transform: (T) -> R): ApiResult<R> = when (this) {
    is ApiResult.Success -> ApiResult.Success(transform(data))
    is ApiResult.Failure -> this
}

inline fun <T> ApiResult<T>.onSuccess(action: (T) -> Unit): ApiResult<T> = also { if (it is ApiResult.Success) action(it.data) }
