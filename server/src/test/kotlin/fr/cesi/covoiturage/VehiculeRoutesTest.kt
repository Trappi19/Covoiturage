package fr.cesi.covoiturage

import fr.cesi.covoiturage.database.TrajetTable
import fr.cesi.covoiturage.database.maintenant
import fr.cesi.covoiturage.dto.AuthResponse
import fr.cesi.covoiturage.dto.ErrorResponse
import fr.cesi.covoiturage.dto.RegisterRequest
import fr.cesi.covoiturage.dto.SalarieDto
import fr.cesi.covoiturage.dto.VehiculeDto
import fr.cesi.covoiturage.dto.VehiculeRequest
import fr.cesi.covoiturage.model.Sens
import fr.cesi.covoiturage.model.StatutTrajet
import fr.cesi.covoiturage.regles.Regles
import fr.cesi.covoiturage.support.TestEnv
import fr.cesi.covoiturage.support.apiTest
import fr.cesi.covoiturage.support.auth
import fr.cesi.covoiturage.support.login
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalTime
import kotlinx.datetime.plus
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class VehiculeRoutesTest {

    private fun immatUnique() = "V" + ('A'..'Z').random() + "-" + (100..999).random() + "-" + ('A'..'Z').random() + ('A'..'Z').random()

    private fun vehicule(marque: String = "Renault", places: Int = 5, immat: String = immatUnique()) =
        VehiculeRequest(marque, "Modèle", "Gris", immat, places)

    private suspend fun HttpClient.nouveauSalarie(vehicule: VehiculeRequest? = null): AuthResponse = post("/auth/register") {
        setBody(
            RegisterRequest(
                "Conducteur", "Test", TestEnv.emailUnique("vehicule"), "MotDePasse1", null, 2,
                "1 rue de Bayeux, 14000 Caen", 49.1850, -0.3800, vehicule,
            )
        )
    }.body()

    private suspend fun HttpClient.ajouter(token: String, v: VehiculeRequest) = post("/me/vehicules") { auth(token); setBody(v) }

    private suspend fun HttpClient.profil(token: String): SalarieDto = get("/me") { auth(token) }.body()

    /** Insère directement un trajet en base (la création de trajets via l'API arrive à l'étape suivante). */
    private fun insererTrajet(conducteurId: Int, vehiculeId: Int, joursDecalage: Int, places: Int): Int = transaction(TestEnv.database.exposed) {
        TrajetTable.insert {
            it[TrajetTable.conducteurId] = conducteurId
            it[TrajetTable.vehiculeId] = vehiculeId
            it[dateTrajet] = maintenant().date.plus(DatePeriod(days = joursDecalage))
            it[sens] = Sens.ALLER.name
            it[heure] = LocalTime(5, 0)
            it[placesProposees] = places
            it[statut] = (if (joursDecalage < 0) StatutTrajet.TERMINE else StatutTrajet.PLANIFIE).name
            it[dateCreation] = maintenant()
        }[TrajetTable.id]
    }

    @Test
    fun `le premier vehicule devient le vehicule affiche`() = apiTest { client ->
        val token = client.nouveauSalarie().token
        assertEquals(emptyList(), client.get("/me/vehicules") { auth(token) }.body<List<VehiculeDto>>())

        val reponse = client.ajouter(token, vehicule("Peugeot", immat = "vb 123 cd".let { immatUnique() }))
        assertEquals(HttpStatusCode.Created, reponse.status)
        val premier = reponse.body<VehiculeDto>()
        assertTrue(premier.principal)

        val second = client.ajouter(token, vehicule("Citroën")).body<VehiculeDto>()
        assertFalse(second.principal, "le second n'est pas affiché par défaut")

        val profil = client.profil(token)
        assertEquals(premier.id, profil.vehicule?.id)
        assertEquals(2, profil.vehicules.size)
    }

    @Test
    fun `choisir le vehicule affiche sur le profil`() = apiTest { client ->
        val token = client.nouveauSalarie(vehicule("Toyota")).token
        val second = client.ajouter(token, vehicule("Fiat")).body<VehiculeDto>()

        val liste = client.put("/me/vehicules/${second.id}/principal") { auth(token) }.body<List<VehiculeDto>>()
        assertEquals(listOf(second.id), liste.filter { it.principal }.map { it.id })
        assertEquals("Fiat", client.profil(token).vehicule?.marque)
    }

    @Test
    fun `immatriculation normalisee et unique`() = apiTest { client ->
        val immat = immatUnique()
        val token = client.nouveauSalarie().token
        assertEquals(immat, client.ajouter(token, vehicule(immat = immat.lowercase().replace("-", ""))).body<VehiculeDto>().immatriculation)

        val autre = client.nouveauSalarie().token
        val reponse = client.ajouter(autre, vehicule(immat = immat))
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("IMMATRICULATION_DEJA_UTILISEE", reponse.body<ErrorResponse>().code)
    }

    @Test
    fun `modifier garde la meme immatriculation`() = apiTest { client ->
        val token = client.nouveauSalarie().token
        val v = client.ajouter(token, vehicule()).body<VehiculeDto>()
        val reponse = client.put("/me/vehicules/${v.id}") { auth(token); setBody(VehiculeRequest(v.marque, v.modele, "Rouge", v.immatriculation, 4)) }
        assertEquals(HttpStatusCode.OK, reponse.status)
        assertEquals("Rouge", reponse.body<VehiculeDto>().couleur)
        assertTrue(reponse.body<VehiculeDto>().principal)
    }

    @Test
    fun `limite du nombre de vehicules`() = apiTest { client ->
        val token = client.nouveauSalarie().token
        repeat(Regles.VEHICULES_MAX) { assertEquals(HttpStatusCode.Created, client.ajouter(token, vehicule()).status) }
        val reponse = client.ajouter(token, vehicule())
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("NB_VEHICULES_MAX", reponse.body<ErrorResponse>().code)
    }

    @Test
    fun `impossible d'agir sur le vehicule d'un autre salarie`() = apiTest { client ->
        val autre = client.login(TestEnv.EMAIL_CONDUCTEUR)
        val vehiculeAutre = assertNotNull(autre.salarie.vehicule)
        val token = client.nouveauSalarie().token
        assertEquals(HttpStatusCode.NotFound, client.put("/me/vehicules/${vehiculeAutre.id}") { auth(token); setBody(vehicule()) }.status)
        assertEquals(HttpStatusCode.NotFound, client.delete("/me/vehicules/${vehiculeAutre.id}") { auth(token) }.status)
        assertEquals(HttpStatusCode.NotFound, client.put("/me/vehicules/${vehiculeAutre.id}/principal") { auth(token) }.status)
    }

    @Test
    fun `supprimer le vehicule affiche le remplace par un autre`() = apiTest { client ->
        val auth = client.nouveauSalarie(vehicule("Skoda"))
        val premier = assertNotNull(auth.salarie.vehicule)
        val second = client.ajouter(auth.token, vehicule("Dacia")).body<VehiculeDto>()

        assertEquals(HttpStatusCode.NoContent, client.delete("/me/vehicules/${premier.id}") { auth(auth.token) }.status)
        assertEquals(second.id, client.profil(auth.token).vehicule?.id)

        assertEquals(HttpStatusCode.NoContent, client.delete("/me/vehicules/${second.id}") { auth(auth.token) }.status)
        val profil = client.profil(auth.token)
        assertNull(profil.vehicule)
        assertEquals(emptyList(), profil.vehicules)
    }

    @Test
    fun `vehicule invalide refuse`() = apiTest { client ->
        val token = client.nouveauSalarie().token
        val reponse = client.ajouter(token, VehiculeRequest("", "C3", "Bleu", "12345", 12))
        assertEquals(HttpStatusCode.BadRequest, reponse.status)
        assertEquals(setOf("marque", "immatriculation", "nbPlaces"), reponse.body<ErrorResponse>().details.keys)
    }

    @Test
    fun `places insuffisantes pour un trajet a venir`() = apiTest { client ->
        val auth = client.nouveauSalarie(vehicule("Dacia", places = 7))
        val v = assertNotNull(auth.salarie.vehicule)
        insererTrajet(auth.salarie.id, v.id, joursDecalage = 3, places = 5)
        val reponse = client.put("/me/vehicules/${v.id}") { auth(auth.token); setBody(VehiculeRequest(v.marque, v.modele, v.couleur, v.immatriculation, 5)) }
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("PLACES_INSUFFISANTES", reponse.body<ErrorResponse>().code)
        assertEquals(HttpStatusCode.OK, client.put("/me/vehicules/${v.id}") { auth(auth.token); setBody(VehiculeRequest(v.marque, v.modele, v.couleur, v.immatriculation, 6)) }.status)
    }

    @Test
    fun `suppression refusee avec un trajet a venir`() = apiTest { client ->
        val auth = client.nouveauSalarie(vehicule("Toyota"))
        val v = assertNotNull(auth.salarie.vehicule)
        insererTrajet(auth.salarie.id, v.id, joursDecalage = 2, places = 2)
        val reponse = client.delete("/me/vehicules/${v.id}") { auth(auth.token) }
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("TRAJETS_A_VENIR", reponse.body<ErrorResponse>().code)
    }

    @Test
    fun `suppression conserve les trajets passes`() = apiTest { client ->
        val auth = client.nouveauSalarie(vehicule("Skoda"))
        val v = assertNotNull(auth.salarie.vehicule)
        val trajetPasse = insererTrajet(auth.salarie.id, v.id, joursDecalage = -7, places = 3)
        assertEquals(HttpStatusCode.NoContent, client.delete("/me/vehicules/${v.id}") { auth(auth.token) }.status)
        val vehiculeDuTrajet = transaction(TestEnv.database.exposed) {
            TrajetTable.select(TrajetTable.vehiculeId).where { TrajetTable.id eq trajetPasse }.single()[TrajetTable.vehiculeId]
        }
        assertNull(vehiculeDuTrajet)
    }

    @Test
    fun `jeu de donnees chaque conducteur affiche son vehicule`() = apiTest { client ->
        val profil = client.login(TestEnv.EMAIL_CONDUCTEUR).salarie
        val v = assertNotNull(profil.vehicule)
        assertTrue(v.principal)
        assertEquals(listOf(v.id), profil.vehicules.map { it.id })
    }

    @Test
    fun `vehicules inaccessibles sans token`() = apiTest { client ->
        assertEquals(HttpStatusCode.Unauthorized, client.get("/me/vehicules").status)
        assertEquals(HttpStatusCode.Unauthorized, client.delete("/me/vehicules/1").status)
    }
}
