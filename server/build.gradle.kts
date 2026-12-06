plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlinSerialization)
}

group = "fr.cesi.covoiturage"
version = "1.0.0"
application {
    mainClass = "fr.cesi.covoiturage.ApplicationKt"
}

dependencies {
    api(project(":core"))
    implementation(libs.logback)
    implementation(libs.ktor.serverCore)
    implementation(libs.ktor.serverNetty)
    implementation(libs.ktor.serverContentNegotiation)
    implementation(libs.ktor.serverStatusPages)
    implementation(libs.ktor.serverCallLogging)
    implementation(libs.ktor.serializationKotlinxJson)
    implementation(libs.ktor.serverAuth)
    implementation(libs.ktor.serverAuthJwt)
    implementation(libs.bcrypt)
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.kotlinDatetime)
    implementation(libs.mariadb.client)
    implementation(libs.hikari)
    implementation(libs.flyway.core)
    implementation(libs.flyway.mysql)
    testImplementation(libs.ktor.serverTestHost)
    testImplementation(libs.ktor.clientContentNegotiation)
    testImplementation(libs.kotlin.testJunit)
}

/**
 * Lit le fichier .env à la racine du projet (s'il existe) et transmet ses variables
 * aux tâches "run" et "test". Une variable déjà définie dans l'environnement est prioritaire.
 */
val dotEnv: Map<String, String> = rootProject.file(".env").let { file ->
    if (!file.exists()) emptyMap()
    else file.readLines()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") && "=" in it }
        .associate { line ->
            val (key, value) = line.split("=", limit = 2)
            key.trim() to value.trim().removeSurrounding("\"")
        }
}

// Environnement lu à l'exécution (et non à la configuration) pour rester correct avec le cache de configuration
tasks.named<JavaExec>("run") {
    val fileEnv = dotEnv
    doFirst {
        val current = System.getenv()
        (this as JavaExec).environment(current + fileEnv.filterKeys { it !in current })
    }
}

tasks.test {
    val fileEnv = dotEnv
    doFirst {
        val current = System.getenv()
        (this as Test).environment(current + fileEnv.filterKeys { it !in current })
    }
}
