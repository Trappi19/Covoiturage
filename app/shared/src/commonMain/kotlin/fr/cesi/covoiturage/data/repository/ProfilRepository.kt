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
import kotlinx.coroutines.flow.update

/** Profil du salarié connecté, partagé par tous les écrans (accueil, profil…). */
class ProfilRepository(private val api: ApiClient) {
    private val _profil = MutableStateFlow<SalarieDto?>(null)
    val profil: StateFlow<SalarieDto?> = _profil.asStateFlow()

    suspend fun rafraichir(): ApiResult<SalarieDto> =
        api.get<SalarieDto>("/me").onSuccess { _profil.value = it }

    suspend fun modifier(requete: UpdateProfilRequest): ApiResult<SalarieDto> =
        api.put<SalarieDto>("/me") { setBody(requete) }.onSuccess { _profil.value = it }

    suspend fun enregistrerVehicule(requete: VehiculeRequest): ApiResult<VehiculeDto> =
        api.put<VehiculeDto>("/me/vehicule") { setBody(requete) }
            .onSuccess { v -> _profil.update { it?.copy(vehicule = v) } }

    suspend fun supprimerVehicule(): ApiResult<Unit> =
        api.delete<Unit>("/me/vehicule").onSuccess { _profil.update { it?.copy(vehicule = null) } }

    fun mettreEnCache(salarie: SalarieDto) {
        _profil.value = salarie
    }

    fun vider() {
        _profil.value = null
    }
}
