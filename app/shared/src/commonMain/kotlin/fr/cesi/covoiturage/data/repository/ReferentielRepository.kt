package fr.cesi.covoiturage.data.repository

import fr.cesi.covoiturage.data.api.ApiClient
import fr.cesi.covoiturage.data.api.ApiResult
import fr.cesi.covoiturage.data.api.onSuccess
import fr.cesi.covoiturage.dto.EntrepriseDto
import fr.cesi.covoiturage.dto.PosteDto

/** Entreprise et postes : données qui changent rarement, gardées en mémoire après le premier chargement. */
class ReferentielRepository(private val api: ApiClient) {
    private var entreprise: EntrepriseDto? = null
    private var postes: List<PosteDto>? = null

    suspend fun entreprise(): ApiResult<EntrepriseDto> =
        entreprise?.let { ApiResult.Success(it) }
            ?: api.get<EntrepriseDto>("/entreprise").onSuccess { entreprise = it }

    suspend fun postes(forcer: Boolean = false): ApiResult<List<PosteDto>> =
        postes?.takeIf { !forcer }?.let { ApiResult.Success(it) }
            ?: api.get<List<PosteDto>>("/postes").onSuccess { postes = it }
}
