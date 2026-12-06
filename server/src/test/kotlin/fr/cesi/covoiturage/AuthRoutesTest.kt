package fr.cesi.covoiturage

import fr.cesi.covoiturage.dto.AuthResponse
import fr.cesi.covoiturage.dto.ErrorResponse
import fr.cesi.covoiturage.dto.LoginRequest
import fr.cesi.covoiturage.dto.RegisterRequest
import fr.cesi.covoiturage.dto.SalarieDto
import fr.cesi.covoiturage.dto.UpdateProfilRequest
import fr.cesi.covoiturage.dto.VehiculeRequest
import fr.cesi.covoiturage.support.TestEnv
import fr.cesi.covoiturage.support.apiTest
import fr.cesi.covoiturage.support.auth
import fr.cesi.covoiturage.support.login
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AuthRoutesTest {

    private fun inscription(email: String = TestEnv.emailUnique(), vehicule: VehiculeRequest? = null) = RegisterRequest(
        nom = "  Testeur ", prenom = "Jean", email = email, motDePasse = "MotDePasse1",
        telephone = "06 11 22 33 44", posteId = 1, adresse = "1 place Saint-Pierre, 14000 Caen",
        latitude = 49.1829, longitude = -0.3707, vehicule = vehicule,
    )

    private suspend fun HttpClient.inscrire(req: RegisterRequest) = post("/auth/register") { setBody(req) }

    @Test
    fun `inscription puis connexion`() = apiTest { client ->
        val email = TestEnv.emailUnique()
        val reponse = client.inscrire(inscription(email.uppercase()))
        assertEquals(HttpStatusCode.Created, reponse.status)
        val auth = reponse.body<AuthResponse>()
        assertEquals(email, auth.salarie.email, "email normalisé en minuscules")
        assertEquals("Testeur", auth.salarie.nom, "espaces supprimés")
        assertEquals("0611223344", auth.salarie.telephone)
        assertEquals("Comptabilité", auth.salarie.poste.serviceNom)
        assertNull(auth.salarie.vehicule)

        val login = client.login(email, "MotDePasse1")
        assertEquals(auth.salarie.id, login.salarie.id)
    }

    @Test
    fun `inscription avec vehicule`() = apiTest { client ->
        val immat = "T" + ('A'..'Z').random() + "-" + (100..999).random() + "-" + ('A'..'Z').random() + ('A'..'Z').random()
        val reponse = client.inscrire(inscription(vehicule = VehiculeRequest("Peugeot", "208", "Gris", immat.lowercase().replace("-", " "), 5)))
        assertEquals(HttpStatusCode.Created, reponse.status)
        val vehicule = assertNotNull(reponse.body<AuthResponse>().salarie.vehicule)
        assertEquals(immat, vehicule.immatriculation, "immatriculation normalisée")
    }

    @Test
    fun `email deja utilise refuse`() = apiTest { client ->
        val reponse = client.inscrire(inscription(TestEnv.EMAIL_CONDUCTEUR))
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("EMAIL_DEJA_UTILISE", reponse.body<ErrorResponse>().code)
    }

    @Test
    fun `immatriculation deja utilisee refusee sans creer le compte`() = apiTest { client ->
        val immat = "TS-" + (100..999).random() + "-AA"
        assertEquals(HttpStatusCode.Created, client.inscrire(inscription(vehicule = VehiculeRequest("Renault", "Clio", "Bleu", immat, 5))).status)

        val email = TestEnv.emailUnique()
        val reponse = client.inscrire(inscription(email, VehiculeRequest("Fiat", "500", "Blanc", immat, 4)))
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("IMMATRICULATION_DEJA_UTILISEE", reponse.body<ErrorResponse>().code)
        assertEquals(HttpStatusCode.Unauthorized, client.post("/auth/login") { setBody(LoginRequest(email, "MotDePasse1")) }.status)
    }

    @Test
    fun `formulaire invalide renvoie le detail par champ`() = apiTest { client ->
        val reponse = client.inscrire(inscription().copy(email = "invalide", motDePasse = "court", posteId = 1))
        assertEquals(HttpStatusCode.BadRequest, reponse.status)
        val erreur = reponse.body<ErrorResponse>()
        assertEquals("VALIDATION", erreur.code)
        assertEquals(setOf("email", "motDePasse"), erreur.details.keys)
    }

    @Test
    fun `poste inconnu refuse`() = apiTest { client ->
        val reponse = client.inscrire(inscription().copy(posteId = 9999))
        assertEquals(HttpStatusCode.BadRequest, reponse.status)
        assertTrue("posteId" in reponse.body<ErrorResponse>().details)
    }

    @Test
    fun `corps JSON invalide renvoie 400`() = apiTest { client ->
        val reponse = client.post("/auth/login") { setBody("""{"email": 12""") }
        assertEquals(HttpStatusCode.BadRequest, reponse.status)
        assertEquals("REQUETE_INVALIDE", reponse.body<ErrorResponse>().code)
    }

    @Test
    fun `compte de demo se connecte`() = apiTest { client ->
        val auth = client.login(TestEnv.EMAIL_CONDUCTEUR)
        assertEquals("Lucas", auth.salarie.prenom)
        assertNotNull(auth.salarie.vehicule)
    }

    @Test
    fun `mauvais mot de passe ou email inconnu donnent la meme erreur`() = apiTest { client ->
        val r1 = client.post("/auth/login") { setBody(LoginRequest(TestEnv.EMAIL_CONDUCTEUR, "Mauvais123")) }
        val r2 = client.post("/auth/login") { setBody(LoginRequest("inconnu@test.example", "Mauvais123")) }
        assertEquals(HttpStatusCode.Unauthorized, r1.status)
        assertEquals(r1.body<ErrorResponse>(), r2.body<ErrorResponse>())
    }

    @Test
    fun `me sans token ou avec token invalide renvoie 401`() = apiTest { client ->
        assertEquals(HttpStatusCode.Unauthorized, client.get("/me").status)
        val reponse = client.get("/me") { header(HttpHeaders.Authorization, "Bearer abc.def.ghi") }
        assertEquals(HttpStatusCode.Unauthorized, reponse.status)
        assertEquals("TOKEN_INVALIDE", reponse.body<ErrorResponse>().code)
    }

    @Test
    fun `me renvoie le profil du salarie connecte`() = apiTest { client ->
        val auth = client.login(TestEnv.EMAIL_PASSAGER)
        val profil = client.get("/me") { auth(auth.token) }.body<SalarieDto>()
        assertEquals(auth.salarie, profil)
    }

    @Test
    fun `modifier son profil`() = apiTest { client ->
        val auth = client.inscrire(inscription()).body<AuthResponse>()
        val maj = UpdateProfilRequest("Nouveau", "Nom", null, posteId = 2, adresse = "2 rue Écuyère, 14000 Caen", latitude = 49.1840, longitude = -0.3720)
        val reponse = client.put("/me") { auth(auth.token); setBody(maj) }
        assertEquals(HttpStatusCode.OK, reponse.status)
        val profil = reponse.body<SalarieDto>()
        assertEquals("Nouveau", profil.nom)
        assertNull(profil.telephone)
        assertEquals(2, profil.poste.id)
        assertEquals(49.184, profil.latitude)
    }

    @Test
    fun `changer de poste avec des trajets a venir est refuse`() = apiTest { client ->
        // Lucas Martin (jeu de données) a des trajets planifiés dans les 2 semaines à venir
        val auth = client.login(TestEnv.EMAIL_CONDUCTEUR)
        val p = auth.salarie
        val autrePoste = if (p.poste.id == 1) 2 else 1
        val reponse = client.put("/me") {
            auth(auth.token)
            setBody(UpdateProfilRequest(p.nom, p.prenom, p.telephone, autrePoste, p.adresse, p.latitude, p.longitude))
        }
        assertEquals(HttpStatusCode.Conflict, reponse.status)
        assertEquals("ENGAGEMENTS_A_VENIR", reponse.body<ErrorResponse>().code)
    }
}
