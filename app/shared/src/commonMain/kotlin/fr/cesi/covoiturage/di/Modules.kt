package fr.cesi.covoiturage.di

import com.russhwolf.settings.Settings
import fr.cesi.covoiturage.data.api.ApiClient
import fr.cesi.covoiturage.data.repository.AuthRepository
import fr.cesi.covoiturage.data.repository.ProfilRepository
import fr.cesi.covoiturage.data.repository.ReferentielRepository
import fr.cesi.covoiturage.data.session.SessionStore
import fr.cesi.covoiturage.location.LocationService
import fr.cesi.covoiturage.viewmodel.AccueilViewModel
import fr.cesi.covoiturage.viewmodel.ConnexionViewModel
import fr.cesi.covoiturage.viewmodel.DemarrageViewModel
import fr.cesi.covoiturage.viewmodel.InscriptionViewModel
import fr.cesi.covoiturage.viewmodel.MesVehiculesViewModel
import fr.cesi.covoiturage.viewmodel.ModifierProfilViewModel
import fr.cesi.covoiturage.viewmodel.ProfilViewModel
import fr.cesi.covoiturage.viewmodel.ServeurViewModel
import fr.cesi.covoiturage.viewmodel.VehiculeViewModel
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

fun appModule(apiUrlParDefaut: String): Module = module {
    single { SessionStore(Settings(), apiUrlParDefaut) }
    singleOf(::ApiClient)
    singleOf(::ProfilRepository)
    singleOf(::AuthRepository)
    singleOf(::ReferentielRepository)
    singleOf(::LocationService)

    viewModelOf(::DemarrageViewModel)
    viewModelOf(::ConnexionViewModel)
    viewModelOf(::InscriptionViewModel)
    viewModelOf(::AccueilViewModel)
    viewModelOf(::ProfilViewModel)
    viewModelOf(::ModifierProfilViewModel)
    viewModel { (vehiculeId: Int) -> VehiculeViewModel(get(), vehiculeId) }
    viewModelOf(::MesVehiculesViewModel)
    viewModelOf(::ServeurViewModel)
}

private var koinDemarre = false

/** Appelé une seule fois au lancement par chaque plateforme, avec l'URL de l'API par défaut. */
fun initKoin(apiUrlParDefaut: String) {
    if (koinDemarre) return
    koinDemarre = true
    startKoin { modules(appModule(apiUrlParDefaut)) }
}
