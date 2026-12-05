package fr.cesi.covoiturage.regles

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object Distance {
    private const val RAYON_TERRE_KM = 6371.0

    /** Distance à vol d'oiseau (formule de Haversine) entre deux points GPS, en km. */
    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val dLat = (lat2 - lat1).toRadians()
        val dLon = (lon2 - lon1).toRadians()
        val a = sin(dLat / 2).pow(2) + cos(lat1.toRadians()) * cos(lat2.toRadians()) * sin(dLon / 2).pow(2)
        return 2 * RAYON_TERRE_KM * asin(min(1.0, sqrt(a)))
    }

    /** Arrondi à 0,1 km pour l'affichage. */
    fun arrondir(km: Double): Double = (km * 10).roundToInt() / 10.0

    private fun Double.toRadians() = this * kotlin.math.PI / 180.0
}
