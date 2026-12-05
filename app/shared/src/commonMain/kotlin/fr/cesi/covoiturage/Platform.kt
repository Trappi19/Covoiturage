package fr.cesi.covoiturage

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform