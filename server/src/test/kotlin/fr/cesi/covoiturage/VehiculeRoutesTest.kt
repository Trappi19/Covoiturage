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
import fr.cesi.covoiturage.support.TestEnv
import fr.cesi.covoiturage.support.apiTest
import fr.cesi.covoiturage.support.auth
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
import kotlin.test.assertNull

class VehiculeRoutesTest {

    private fun immatUnique() = "V" + ('A'..'Z').random() + "-" + (100..999).random() + "-" + ('A'..'Z').random() + ('A'..'Z').random()

    private suspend fun HttpClient.nouveauSalarie(vehicule: VehiculeRequest? = null): AuthResponse = post("/auth/register") {
        setBody(
            RegisterRequest(
                "Conducteur", "Test", TestEnv.emailUnique("vehicule"), "MotDePasse1", null, 2,
                "1 rue de Bayeux, 14000 Caen", 49.1850, -0.3800, vehicule,
            )
        )
    }.body()

    /** Insère directement un trajet en base (la création de trajets via l'API arrive à l'étape suivante). */
    private fun insererTrajet(salarie: SalarieDto, joursDecalage: Int, places: Int): Int = transaction(TestEnv.database.exposed) {
        TrajetTable.insert {
            it[conducteurId] = salarie.id
            it[vehiculeId] = salarie.vehicule!!.id
            it[dateTrajet] = maintenant().date.plus(DatePeriod(days = joursDecalage))
            it[sens] = Sens.ALLER.name
            it[heure] = LocalTime(5, 0)
            it[placesProposees] = places
            it[statut] = (if (joursDecalage < 0) StatutTrajet.TERMINE else StatutTrajet.PLANIFIE).name
            it[dateCreation] = maintenant()
        }[TrajetTable.id]
    }

    @Test
    fun `cycle complet du vehicule`() = apiTest { client ->
        val token = client.nouveauSalarie().token
        assertEquals("AUCUN_VEHICULE", client.get("/me/vehicule") { auth(token) }.body<ErrorResponse>().code)

        val immat = immatUnique()
        val cree = client.put("/me/vehicule") { auth(token); setBody(VehiculeRequest("Renault", "Mégane", "Noir", immat.replace("-", ""), 5)) }
        assertEquals(HttpStatusCode.OK, cree.status)
        val vehicule = cree.body<VehiculeDto>()
        assertEquals(immat, vehicule.immatriculation)

        val modifie = client.put("/me/vehicule") { auth(token); setBody(VehiculeRequest("Renault", "Mégane", "Rouge", immat, 4)) }.body<VehiculeDto>()
        assertEquals(vehicule.id, modifie.id, "même véhicule mis à jour")
        assertEquals("Rouge", modifie.couleur)

        assertEquals(modifie, client.get("/me/vehicule") { auth(token) }.body<VehiculeDto>())
        assertEquals(HttpStatusCode.NoContent, client.delete("/me/vehicule") { auth(token) }.status)
        assertEquals(HttpStatusCode.NotFound, client.delete("/me/vehicule") { auth(token) }.status)
    }

    @Test
    fun `immatriculation d'un autre salarie refusee`() = apiTest { client ->
        val immat = immatUnique()
        client.nouveauSalarie(VehiculeRequest("Peugeot", "308", "Blanc", immat, 5))
        val token = client.nouveauSalarie().token
        val reponse = client.put("/me/vehicule") { auth(token); setBody(VehiculeRequest("Citroën", "C3", "Bleu", immat, 5)) }
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("IMMATRICULATION_DEJA_UTILISEE", reponse.body<ErrorResponse>().code)
    }

    @Test
    fun `vehicule invalide refuse`() = apiTest { client ->
        val token = client.nouveauSalarie().token
        val reponse = client.put("/me/vehicule") { auth(token); setBody(VehiculeRequest("", "C3", "Bleu", "12345", 12)) }
        assertEquals(HttpStatusCode.BadRequest, reponse.status)
        assertEquals(setOf("marque", "immatriculation", "nbPlaces"), reponse.body<ErrorResponse>().details.keys)
    }

    @Test
    fun `places insuffisantes pour un trajet a venir`() = apiTest { client ->
        val auth = client.nouveauSalarie(VehiculeRequest("Dacia", "Jogger", "Gris", immatUnique(), 7))
        insererTrajet(auth.salarie, joursDecalage = 3, places = 5)
        val v = auth.salarie.vehicule!!
        val reponse = client.put("/me/vehicule") { auth(auth.token); setBody(VehiculeRequest(v.marque, v.modele, v.couleur, v.immatriculation, 5)) }
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("PLACES_INSUFFISANTES", reponse.body<ErrorResponse>().code)
        // 6 places = 5 proposées + conducteur : accepté
        assertEquals(HttpStatusCode.OK, client.put("/me/vehicule") { auth(auth.token); setBody(VehiculeRequest(v.marque, v.modele, v.couleur, v.immatriculation, 6)) }.status)
    }

    @Test
    fun `suppression refusee avec un trajet a venir`() = apiTest { client ->
        val auth = client.nouveauSalarie(VehiculeRequest("Toyota", "Yaris", "Blanc", immatUnique(), 5))
        insererTrajet(auth.salarie, joursDecalage = 2, places = 2)
        val reponse = client.delete("/me/vehicule") { auth(auth.token) }
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("TRAJETS_A_VENIR", reponse.body<ErrorResponse>().code)
    }

    @Test
    fun `suppression conserve les trajets passes`() = apiTest { client ->
        val auth = client.nouveauSalarie(VehiculeRequest("Skoda", "Fabia", "Vert", immatUnique(), 5))
        val trajetPasse = insererTrajet(auth.salarie, joursDecalage = -7, places = 3)
        assertEquals(HttpStatusCode.NoContent, client.delete("/me/vehicule") { auth(auth.token) }.status)
        val vehiculeDuTrajet = transaction(TestEnv.database.exposed) {
            TrajetTable.select(TrajetTable.vehiculeId).where { TrajetTable.id eq trajetPasse }.single()[TrajetTable.vehiculeId]
        }
        assertNull(vehiculeDuTrajet)
        assertNull(client.get("/me") { auth(auth.token) }.body<SalarieDto>().vehicule)
    }

    @Test
    fun `vehicule inaccessible sans token`() = apiTest { client ->
        assertEquals(HttpStatusCode.Unauthorized, client.get("/me/vehicule").status)
        assertEquals(HttpStatusCode.Unauthorized, client.delete("/me/vehicule").status)
    }
}
