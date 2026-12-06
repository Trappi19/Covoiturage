package fr.cesi.covoiturage.util

import fr.cesi.covoiturage.model.JourSemaine
import kotlinx.datetime.LocalTime

/** 05:00 → « 05h00 ». */
fun LocalTime.enHeure(): String = "${hour.toString().padStart(2, '0')}h${minute.toString().padStart(2, '0')}"

/** [LUN..VEN] → « Lundi au vendredi », sinon la liste abrégée. */
fun List<JourSemaine>.enTexte(): String {
    val tries = sorted()
    if (tries.isEmpty()) return "Aucun jour"
    val consecutifs = tries.zipWithNext().all { (a, b) -> b.ordinal == a.ordinal + 1 }
    return if (consecutifs && tries.size >= 3) "${tries.first().libelle} au ${tries.last().libelle.lowercase()}"
    else tries.joinToString(", ") { it.libelle.take(3) + "." }
}

/** 12.3 → « 12,3 km ». */
fun Double.enKm(): String {
    val arrondi = kotlin.math.round(this * 10) / 10
    return arrondi.toString().replace('.', ',') + " km"
}

/** Initiales pour l'avatar. */
fun initiales(prenom: String, nom: String): String =
    "${prenom.firstOrNull()?.uppercaseChar() ?: ""}${nom.firstOrNull()?.uppercaseChar() ?: ""}"
