package fr.cesi.covoiturage

import fr.cesi.covoiturage.dto.EntrepriseDto
import fr.cesi.covoiturage.dto.ErrorResponse
import fr.cesi.covoiturage.dto.PosteDto
import fr.cesi.covoiturage.dto.PosteRequest
import fr.cesi.covoiturage.dto.ServiceDto
import fr.cesi.covoiturage.model.JourSemaine
import fr.cesi.covoiturage.model.Role
import fr.cesi.covoiturage.support.TestEnv
import fr.cesi.covoiturage.support.apiTest
import fr.cesi.covoiturage.support.auth
import fr.cesi.covoiturage.support.login
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.HttpStatusCode
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReferentielRoutesTest {
    private val admin = "admin@entreprise.example"

    private fun nouveauPoste(libelle: String = "Poste test ${System.nanoTime()}") = PosteRequest(
        serviceId = 3, libelle = libelle, heureDebut = LocalTime(6, 0), heureFin = LocalTime(14, 0),
        joursTravailles = listOf(JourSemaine.LUN, JourSemaine.MAR, JourSemaine.MER),
    )

    @Test
    fun `referentiel lisible sans authentification`() = apiTest { client ->
        val entreprise = client.get("/entreprise").body<EntrepriseDto>()
        assertTrue(entreprise.adresse.contains("Caen"))
        assertEquals(listOf("Comptabilité", "Entretien", "Production"), client.get("/services").body<List<ServiceDto>>().map { it.nom })
        val postes = client.get("/postes").body<List<PosteDto>>()
        val matin = postes.first { it.libelle == "Production — équipe matin" }
        assertEquals(LocalTime(5, 0), matin.heureDebut)
        assertEquals(LocalTime(13, 0), matin.heureFin)
        assertEquals(5, matin.joursTravailles.size)
    }

    @Test
    fun `compte admin de demo`() = apiTest { client ->
        assertEquals(Role.ADMIN, client.login(admin).salarie.role)
        assertEquals(Role.SALARIE, client.login(TestEnv.EMAIL_PASSAGER).salarie.role)
    }

    @Test
    fun `admin cree modifie et supprime un poste`() = apiTest { client ->
        val token = client.login(admin).token
        val creation = client.post("/postes") { auth(token); setBody(nouveauPoste()) }
        assertEquals(HttpStatusCode.Created, creation.status)
        val poste = creation.body<PosteDto>()
        assertEquals("Entretien", poste.serviceNom)

        val modif = client.put("/postes/${poste.id}") { auth(token); setBody(nouveauPoste(poste.libelle).copy(heureDebut = LocalTime(7, 0), heureFin = LocalTime(15, 0))) }
        assertEquals(HttpStatusCode.OK, modif.status)
        assertEquals(LocalTime(7, 0), modif.body<PosteDto>().heureDebut)

        assertEquals(HttpStatusCode.NoContent, client.delete("/postes/${poste.id}") { auth(token) }.status)
        assertEquals(HttpStatusCode.NotFound, client.delete("/postes/${poste.id}") { auth(token) }.status)
    }

    @Test
    fun `gestion des postes interdite sans role admin`() = apiTest { client ->
        assertEquals(HttpStatusCode.Unauthorized, client.post("/postes") { setBody(nouveauPoste()) }.status)
        val token = client.login(TestEnv.EMAIL_PASSAGER).token
        val reponse = client.post("/postes") { auth(token); setBody(nouveauPoste()) }
        assertEquals(HttpStatusCode.Forbidden, reponse.status)
        assertEquals(HttpStatusCode.Forbidden, client.delete("/postes/1") { auth(token) }.status)
    }

    @Test
    fun `libelle en double refuse`() = apiTest { client ->
        val token = client.login(admin).token
        val reponse = client.post("/postes") { auth(token); setBody(nouveauPoste("Production — équipe matin")) }
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("LIBELLE_DEJA_UTILISE", reponse.body<ErrorResponse>().code)
    }

    @Test
    fun `poste invalide refuse`() = apiTest { client ->
        val token = client.login(admin).token
        val reponse = client.post("/postes") { auth(token); setBody(nouveauPoste().copy(heureFin = LocalTime(6, 0), joursTravailles = emptyList(), serviceId = 1)) }
        assertEquals(HttpStatusCode.BadRequest, reponse.status)
        assertEquals(setOf("heureFin", "joursTravailles"), reponse.body<ErrorResponse>().details.keys)
        val serviceInconnu = client.post("/postes") { auth(token); setBody(nouveauPoste().copy(serviceId = 999)) }
        assertEquals(HttpStatusCode.BadRequest, serviceInconnu.status)
    }

    @Test
    fun `poste occupe non supprimable`() = apiTest { client ->
        val token = client.login(admin).token
        val reponse = client.delete("/postes/1") { auth(token) }
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("POSTE_UTILISE", reponse.body<ErrorResponse>().code)
    }

    @Test
    fun `horaires non modifiables si des trajets a venir en dependent`() = apiTest { client ->
        val token = client.login(admin).token
        val matin = client.get("/postes").body<List<PosteDto>>().first { it.libelle == "Production — équipe matin" }
        val req = PosteRequest(matin.serviceId, matin.libelle, LocalTime(6, 0), matin.heureFin, matin.joursTravailles)
        val reponse = client.put("/postes/${matin.id}") { auth(token); setBody(req) }
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("ENGAGEMENTS_A_VENIR", reponse.body<ErrorResponse>().code)

        // Changer seulement les jours ou le libellé reste possible
        val ok = client.put("/postes/${matin.id}") { auth(token); setBody(req.copy(heureDebut = matin.heureDebut)) }
        assertEquals(HttpStatusCode.OK, ok.status)
    }

    @Test
    fun `identifiant non numerique renvoie 400`() = apiTest { client ->
        val token = client.login(admin).token
        assertEquals(HttpStatusCode.BadRequest, client.delete("/postes/abc") { auth(token) }.status)
    }
}
