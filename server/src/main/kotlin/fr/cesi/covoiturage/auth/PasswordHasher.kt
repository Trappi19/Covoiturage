package fr.cesi.covoiturage.auth

import at.favre.lib.crypto.bcrypt.BCrypt
import at.favre.lib.crypto.bcrypt.LongPasswordStrategies

/** Hachage BCrypt des mots de passe (coût 10, format $2a$ comme le jeu de données). */
object PasswordHasher {
    private const val COUT = 10
    private val version = BCrypt.Version.VERSION_2A
    // Au-delà de 72 octets, BCrypt tronque : on l'accepte explicitement plutôt que de lever une exception
    private val strategie = LongPasswordStrategies.truncate(version)
    private val hasher = BCrypt.with(version, strategie)
    private val verifier = BCrypt.verifyer(version, strategie)

    fun hacher(motDePasse: String): String = hasher.hashToString(COUT, motDePasse.toCharArray())

    fun verifier(motDePasse: String, hash: String): Boolean =
        verifier.verify(motDePasse.toCharArray(), hash.toCharArray()).verified

    /** Hash factice : vérifié quand l'email est inconnu, pour que le temps de réponse ne révèle pas si un compte existe. */
    val HASH_FACTICE: String by lazy { hacher("mot-de-passe-factice-0") }
}
