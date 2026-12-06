package fr.cesi.covoiturage.ui

import fr.cesi.covoiturage.data.api.ApiResult

/** État d'un contenu chargé depuis l'API. */
sealed interface UiState<out T> {
    data object Chargement : UiState<Nothing>
    data class Succes<T>(val data: T) : UiState<T>
    data class Erreur(val message: String) : UiState<Nothing>
}

fun <T> ApiResult<T>.versUiState(): UiState<T> = when (this) {
    is ApiResult.Success -> UiState.Succes(data)
    is ApiResult.Failure -> UiState.Erreur(error.message)
}
