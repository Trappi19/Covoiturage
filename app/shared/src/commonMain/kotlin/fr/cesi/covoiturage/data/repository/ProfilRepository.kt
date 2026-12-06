package fr.cesi.covoiturage.data.repository

import fr.cesi.covoiturage.data.api.ApiClient
import fr.cesi.covoiturage.data.api.ApiResult
import fr.cesi.covoiturage.data.api.onSuccess
import fr.cesi.covoiturage.dto.SalarieDto
import fr.cesi.covoiturage.dto.UpdateProfilRequest
import fr.cesi.covoiturage.dto.VehiculeDto
import fr.cesi.covoiturage.dto.VehiculeRequest
import io.ktor.client.request.setBody
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Profil du salarié connecté, partagé par tous les écrans (accueil, profil…). */
class ProfilRepository(private val api: ApiClient) {
    private val _profil = MutableStateFlow<SalarieDto?>(null)
    val profil: StateFlow<SalarieDto?> = _profil.asStateFlow()

    suspend fun rafraichir(): ApiResult<SalarieDto> =
        api.get<SalarieDto>("/me").onSuccess { _profil.value = it }

    suspend fun modifier(requete: UpdateProfilRequest): ApiResult<SalarieDto> =
        api.put<SalarieDto>("/me") { setBody(requete) }.onSuccess { _profil.value = it }

    // --- Véhicules : après chaque modification, le profil est rechargé (véhicule affiché + liste)

    suspend fun ajouterVehicule(requete: VehiculeRequest): ApiResult<VehiculeDto> =
        api.post<VehiculeDto>("/me/vehicules") { setBody(requete) }.apresVehicule()

    suspend fun modifierVehicule(id: Int, requete: VehiculeRequest): ApiResult<VehiculeDto> =
        api.put<VehiculeDto>("/me/vehicules/$id") { setBody(requete) }.apresVehicule()

    suspend fun supprimerVehicule(id: Int): ApiResult<Unit> =
        api.delete<Unit>("/me/vehicules/$id").apresVehicule()

    /** Choisit le véhicule affiché sur le profil. */
    suspend fun afficherVehicule(id: Int): ApiResult<List<VehiculeDto>> =
        api.put<List<VehiculeDto>>("/me/vehicules/$id/principal").apresVehicule()

    private suspend fun <T> ApiResult<T>.apresVehicule(): ApiResult<T> {
        if (this is ApiResult.Success) rafraichir()
        return this
    }

    fun mettreEnCache(salarie: SalarieDto) {
        _profil.value = salarie
    }

    fun vider() {
        _profil.value = null
    }
}
