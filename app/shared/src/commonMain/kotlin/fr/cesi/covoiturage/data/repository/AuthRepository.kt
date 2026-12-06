package fr.cesi.covoiturage.data.repository

import fr.cesi.covoiturage.data.api.ApiClient
import fr.cesi.covoiturage.data.api.ApiResult
import fr.cesi.covoiturage.data.api.map
import fr.cesi.covoiturage.data.api.onSuccess
import fr.cesi.covoiturage.data.session.SessionStore
import fr.cesi.covoiturage.dto.AuthResponse
import fr.cesi.covoiturage.dto.HealthResponse
import fr.cesi.covoiturage.dto.LoginRequest
import fr.cesi.covoiturage.dto.RegisterRequest
import fr.cesi.covoiturage.dto.SalarieDto
import io.ktor.client.request.setBody

class AuthRepository(
    private val api: ApiClient,
    private val session: SessionStore,
    private val profil: ProfilRepository,
) {
    suspend fun connecter(email: String, motDePasse: String): ApiResult<SalarieDto> =
        api.post<AuthResponse>("/auth/login") { setBody(LoginRequest(email, motDePasse)) }
            .ouvrirSession()

    suspend fun inscrire(requete: RegisterRequest): ApiResult<SalarieDto> =
        api.post<AuthResponse>("/auth/register") { setBody(requete) }
            .ouvrirSession()

    fun deconnecter() {
        session.deconnecter()
        profil.vider()
    }

    /** Teste une adresse de serveur avant de l'enregistrer (GET /health). */
    suspend fun testerServeur(url: String): ApiResult<HealthResponse> {
        val precedente = session.apiUrl.value
        session.changerApiUrl(url)
        val resultat = api.get<HealthResponse>("/health")
        if (resultat is ApiResult.Failure) session.changerApiUrl(precedente)
        return resultat
    }

    private fun ApiResult<AuthResponse>.ouvrirSession(): ApiResult<SalarieDto> =
        onSuccess {
            session.enregistrerToken(it.token)
            profil.mettreEnCache(it.salarie)
        }.map { it.salarie }
}
