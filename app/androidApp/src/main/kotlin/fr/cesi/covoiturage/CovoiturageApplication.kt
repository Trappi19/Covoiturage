package fr.cesi.covoiturage

import android.app.Application
import fr.cesi.covoiturage.di.initKoin

class CovoiturageApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // URL par défaut définie dans app/androidApp/build.gradle.kts (modifiable dans l'app)
        initKoin(BuildConfig.API_BASE_URL)
    }
}
