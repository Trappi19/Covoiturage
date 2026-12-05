package fr.cesi.covoiturage.regles

import fr.cesi.covoiturage.dto.EvaluationRequest
import fr.cesi.covoiturage.dto.RegisterRequest
import fr.cesi.covoiturage.dto.VehiculeRequest
import fr.cesi.covoiturage.model.JourSemaine
import fr.cesi.covoiturage.model.Sens
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PointsTest {
    @Test fun `trajet effectue avec bonne note`() = assertEquals(12, Points.calculer(true, 4))
    @Test fun `trajet effectue avec note moyenne`() = assertEquals(10, Points.calculer(true, 3))
    @Test fun `trajet effectue note maximale`() = assertEquals(12, Points.calculer(true, 5))
    @Test fun `trajet non effectue ne rapporte rien`() = assertEquals(0, Points.calculer(false, 5))
}

class DistanceTest {
    @Test
    fun `distance nulle entre un point et lui-meme`() =
        assertEquals(0.0, Distance.haversineKm(49.18, -0.37, 49.18, -0.37))

    @Test
    fun `Caen - Bayeux environ 27 km`() {
        val km = Distance.haversineKm(49.1829, -0.3707, 49.2764, -0.7024)
        assertTrue(km in 25.0..28.0, "obtenu $km")
    }

    @Test
    fun `distance symetrique`() = assertEquals(
        Distance.haversineKm(49.1, -0.4, 49.2, -0.3),
        Distance.haversineKm(49.2, -0.3, 49.1, -0.4),
    )

    @Test fun `arrondi au dixieme`() = assertEquals(12.3, Distance.arrondir(12.345))
}

class CompatibiliteTest {
    private val matin = LocalTime(5, 0) to LocalTime(13, 0)
    private val apresMidi = LocalTime(13, 0) to LocalTime(21, 0)
    private val compta = LocalTime(9, 0) to LocalTime(17, 0)

    @Test fun `heure aller = debut du poste`() =
        assertEquals(LocalTime(5, 0), Compatibilite.heureTrajet(Sens.ALLER, matin.first, matin.second))

    @Test fun `heure retour = fin du poste`() =
        assertEquals(LocalTime(13, 0), Compatibilite.heureTrajet(Sens.RETOUR, matin.first, matin.second))

    @Test fun `meme poste compatible dans les deux sens`() {
        assertTrue(Compatibilite.horairesCompatibles(Sens.ALLER, compta.first, compta.second, compta.first, compta.second))
        assertTrue(Compatibilite.horairesCompatibles(Sens.RETOUR, compta.first, compta.second, compta.first, compta.second))
    }

    @Test fun `postes differents incompatibles`() =
        assertFalse(Compatibilite.horairesCompatibles(Sens.ALLER, matin.first, matin.second, compta.first, compta.second))

    @Test fun `fin du matin ne correspond pas au debut de l'apres-midi`() {
        // 13h00 = fin du matin et début de l'après-midi, mais pas dans le même sens
        assertFalse(Compatibilite.horairesCompatibles(Sens.RETOUR, matin.first, matin.second, apresMidi.first, apresMidi.second))
        assertFalse(Compatibilite.horairesCompatibles(Sens.ALLER, matin.first, matin.second, apresMidi.first, apresMidi.second))
    }
}

class ValidationTest {
    private val inscriptionValide = RegisterRequest(
        nom = "Martin", prenom = "Lucas", email = "lucas.martin@entreprise.example",
        motDePasse = "Covoit2026!", telephone = "06 12 34 56 78", posteId = 1,
        adresse = "1 rue de Caen, 14000 Caen", latitude = 49.18, longitude = -0.37,
    )

    @Test fun `inscription valide`() = assertEquals(emptyMap(), Validation.valider(inscriptionValide))

    @Test fun `inscription invalide liste chaque champ`() {
        val erreurs = Validation.valider(
            inscriptionValide.copy(nom = " ", email = "pas-un-email", motDePasse = "court", telephone = "123", latitude = 0.0, longitude = 0.0)
        )
        assertEquals(setOf("nom", "email", "motDePasse", "telephone", "position"), erreurs.keys)
    }

    @Test fun `vehicule invalide prefixe les champs`() {
        val erreurs = Validation.valider(
            inscriptionValide.copy(vehicule = VehiculeRequest("Renault", "Clio", "Bleu", "ABC123", 1))
        )
        assertEquals(setOf("vehicule.immatriculation", "vehicule.nbPlaces"), erreurs.keys)
    }

    @Test fun `mot de passe sans chiffre refuse`() {
        assertNotNull(Validation.motDePasse("motdepasse"))
    }

    @Test fun `telephone facultatif`() {
        assertNull(Validation.telephone(null))
        assertNull(Validation.telephone("+33 6 12 34 56 78"))
    }

    @Test fun `immatriculation normalisee`() {
        assertEquals("AB-123-CD", Validation.normaliserImmatriculation("ab 123 cd"))
        assertNull(Validation.immatriculation("ab123cd"))
        assertNotNull(Validation.immatriculation("1234-AB-14"))
    }

    @Test fun `places proposees limitees par le vehicule`() {
        assertNull(Validation.placesProposees(4, nbPlacesVehicule = 5))
        assertNotNull(Validation.placesProposees(5, nbPlacesVehicule = 5))
        assertNotNull(Validation.placesProposees(0, nbPlacesVehicule = 5))
    }

    @Test fun `note obligatoire seulement si trajet effectue`() {
        assertEquals(setOf("note"), Validation.valider(EvaluationRequest(trajetEffectue = true, note = null)).keys)
        assertEquals(setOf("note"), Validation.valider(EvaluationRequest(trajetEffectue = true, note = 6)).keys)
        assertEquals(emptyMap(), Validation.valider(EvaluationRequest(trajetEffectue = false)))
    }

    @Test fun `format du mois`() {
        assertNull(Validation.mois("2026-12"))
        assertNotNull(Validation.mois("2026-13"))
        assertNotNull(Validation.mois("12-2026"))
    }

    @Test fun `jours travailles csv aller-retour`() {
        val jours = JourSemaine.parse("LUN,MAR,MER,JEU,VEN")
        assertEquals(5, jours.size)
        assertEquals("LUN,MAR,MER,JEU,VEN", JourSemaine.toCsv(jours.reversed()))
    }
}
