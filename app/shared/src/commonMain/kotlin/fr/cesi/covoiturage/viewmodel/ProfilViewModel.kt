package fr.cesi.covoiturage.viewmodel

import androidx.lifecycle.ViewModel
import fr.cesi.covoiturage.data.repository.AuthRepository
import fr.cesi.covoiturage.data.repository.ProfilRepository
import fr.cesi.covoiturage.data.session.SessionStore
import fr.cesi.covoiturage.dto.SalarieDto
import kotlinx.coroutines.flow.StateFlow

class ProfilViewModel(
    profil: ProfilRepository,
    session: SessionStore,
    private val auth: AuthRepository,
) : ViewModel() {
    val profil: StateFlow<SalarieDto?> = profil.profil
    val apiUrl: StateFlow<String> = session.apiUrl

    fun deconnecter() = auth.deconnecter()
}
