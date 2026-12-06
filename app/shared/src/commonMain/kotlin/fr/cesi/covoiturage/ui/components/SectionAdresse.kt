package fr.cesi.covoiturage.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import fr.cesi.covoiturage.dto.EntrepriseDto
import fr.cesi.covoiturage.regles.Distance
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
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FilledTonalButton(onClick = onGps, enabled = !etat.enCours, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Filled.MyLocation, contentDescription = null)
            Text("Utiliser ma position actuelle", Modifier.padding(start = 8.dp))
        }
        ChampTexte(
            valeur = etat.adresse,
            onValeur = onTexte,
            label = "Adresse du domicile",
            icone = Icons.Filled.Home,
            erreur = etat.erreur,
            aide = etat.info,
            imeAction = ImeAction.Search,
            onIme = onLocaliser,
        )
        if (etat.enCours) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                Text("Recherche en cours…", Modifier.padding(start = 12.dp), style = MaterialTheme.typography.bodyMedium)
            }
        } else if (etat.localisee) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                val distance = entreprise?.let {
                    " · " + Distance.haversineKm(etat.latitude!!, etat.longitude!!, it.latitude, it.longitude).enKm() + " de l'entreprise"
                }.orEmpty()
                Text("Adresse localisée$distance", Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium)
            }
        } else if (etat.adresse.isNotBlank()) {
            OutlinedButton(onClick = onLocaliser, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Search, contentDescription = null)
                Text("Localiser cette adresse", Modifier.padding(start = 8.dp))
            }
        }
    }
}
