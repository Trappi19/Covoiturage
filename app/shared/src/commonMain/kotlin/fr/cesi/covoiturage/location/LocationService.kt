package fr.cesi.covoiturage.location

import co.touchlab.kermit.Logger
import dev.jordond.compass.Coordinates
import dev.jordond.compass.Place
import dev.jordond.compass.Priority
import dev.jordond.compass.geocoder.Geocoder
import dev.jordond.compass.geocoder.MobileGeocoder
import dev.jordond.compass.geocoder.coordinatesOrNull
import dev.jordond.compass.geocoder.placeOrNull
import dev.jordond.compass.geolocation.Geolocator
import dev.jordond.compass.geolocation.GeolocatorResult
import dev.jordond.compass.geolocation.mobile
import kotlinx.coroutines.CancellationException

sealed interface PositionResult {
    data class Trouvee(val latitude: Double, val longitude: Double) : PositionResult
    data class Refusee(val definitivement: Boolean) : PositionResult
    data class Indisponible(val message: String) : PositionResult
}

/** Géolocalisation (GPS) et (reverse) geocoding via Compass, avec gestion des permissions intégrée. */
class LocationService {
    private val log = Logger.withTag("Localisation")
    private val geolocator: Geolocator by lazy { Geolocator.mobile() }
    private val geocoder: Geocoder by lazy { MobileGeocoder() }

    suspend fun positionActuelle(): PositionResult = try {
        when (val r = geolocator.current(Priority.HighAccuracy)) {
            is GeolocatorResult.Success -> PositionResult.Trouvee(r.data.coordinates.latitude, r.data.coordinates.longitude)
            is GeolocatorResult.PermissionDenied -> PositionResult.Refusee(r.forever)
            is GeolocatorResult.NotSupported -> PositionResult.Indisponible("La géolocalisation n'est pas disponible sur cet appareil.")
            is GeolocatorResult.NotFound -> PositionResult.Indisponible("Position introuvable. Activez la localisation et réessayez.")
            is GeolocatorResult.GeolocationFailed -> PositionResult.Indisponible("Impossible d'obtenir votre position. Activez la localisation et réessayez.")
            else -> PositionResult.Indisponible("Impossible d'obtenir votre position.")
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        log.w(e) { "Échec de la géolocalisation" }
        PositionResult.Indisponible("Impossible d'obtenir votre position.")
    }

    /** Coordonnées → adresse lisible (null si le service de geocoding est indisponible). */
    suspend fun adresseDe(latitude: Double, longitude: Double): String? = try {
        if (!geocoder.isAvailable()) null else geocoder.placeOrNull(Coordinates(latitude, longitude))?.formater()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        log.w(e) { "Échec du reverse geocoding" }
        null
    }

    /** Adresse saisie → coordonnées (null si introuvable). */
    suspend fun coordonneesDe(adresse: String): Coordinates? = try {
        if (!geocoder.isAvailable()) null else geocoder.coordinatesOrNull(adresse)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        log.w(e) { "Échec du geocoding" }
        null
    }

    val geocodageDisponible: Boolean get() = try { geocoder.isAvailable() } catch (_: Exception) { false }

    private fun Place.formater(): String? {
        val rue = listOfNotNull(subThoroughfare?.takeIf { it.isNotBlank() }, thoroughfare?.takeIf { it.isNotBlank() })
            .joinToString(" ")
            .ifBlank { name?.takeIf { it.isNotBlank() }.orEmpty() }
        val ville = listOfNotNull(postalCode?.takeIf { it.isNotBlank() }, locality?.takeIf { it.isNotBlank() }).joinToString(" ")
        return listOf(rue, ville).filter { it.isNotBlank() }.joinToString(", ").ifBlank { null }
    }
}
