package fr.cesi.covoiturage.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.cesi.covoiturage.dto.EntrepriseDto
import fr.cesi.covoiturage.regles.Distance
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpIcone
import fr.cesi.covoiturage.ui.xp.XpProgression
import fr.cesi.covoiturage.ui.xp.XpTypeIcone
import fr.cesi.covoiturage.util.enKm
import fr.cesi.covoiturage.viewmodel.AdresseForm

/** Adresse du domicile : bouton GPS, saisie modifiable, localisation de l'adresse saisie. */
@Composable
fun SectionAdresse(
    etat: AdresseForm,
    onTexte: (String) -> Unit,
    onGps: () -> Unit,
    onLocaliser: () -> Unit,
    entreprise: EntrepriseDto?,
    modifier: Modifier = Modifier,
) {
    val c = Xp.couleurs
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        XpBouton("Utiliser ma position actuelle", onGps, Modifier.fillMaxWidth(), enabled = !etat.enCours, icone = Icons.Filled.MyLocation)
        ChampTexte(
            valeur = etat.adresse,
            onValeur = onTexte,
            label = "Adresse du domicile :",
            icone = Icons.Filled.Home,
            erreur = etat.erreur,
            aide = etat.info,
            imeAction = ImeAction.Search,
            onIme = onLocaliser,
        )
        when {
            etat.enCours -> Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Recherche en cours…", fontSize = 14.sp, color = c.texte)
                XpProgression(null)
            }
            etat.localisee -> Row(verticalAlignment = Alignment.CenterVertically) {
                XpIcone(XpTypeIcone.INFO, taille = 22.dp)
                val distance = entreprise?.let {
                    " · " + Distance.haversineKm(etat.latitude!!, etat.longitude!!, it.latitude, it.longitude).enKm() + " de l'entreprise"
                }.orEmpty()
                Text("Adresse localisée$distance", fontSize = 14.sp, color = c.texte, modifier = Modifier.padding(start = 8.dp))
            }
            etat.adresse.isNotBlank() -> XpBouton("Localiser cette adresse", onLocaliser, Modifier.fillMaxWidth(), icone = Icons.Filled.Search)
        }
    }
}
