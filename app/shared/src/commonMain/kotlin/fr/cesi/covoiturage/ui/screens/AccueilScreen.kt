package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.regles.Distance
import fr.cesi.covoiturage.ui.components.CarteSection
import fr.cesi.covoiturage.ui.components.EtatChargement
import fr.cesi.covoiturage.ui.components.LigneInfo
import fr.cesi.covoiturage.util.enHeure
import fr.cesi.covoiturage.util.enKm
import fr.cesi.covoiturage.util.enTexte
import fr.cesi.covoiturage.viewmodel.AccueilViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Accueil : mon poste et mes horaires, l'entreprise, mon véhicule. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccueilScreen(
    versVehicule: () -> Unit,
    versProfil: () -> Unit,
    modifier: Modifier = Modifier,
    vm: AccueilViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(etat.erreur) {
        etat.erreur?.let { snackbar.showSnackbar(it); vm.erreurAffichee() }
    }

    val profil = etat.profil
    Box(modifier.fillMaxSize()) {
        if (profil == null) {
            EtatChargement()
        } else {
            PullToRefreshBox(isRefreshing = etat.rafraichissement, onRefresh = { vm.rafraichir() }) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text("Bonjour ${profil.prenom} 👋", style = MaterialTheme.typography.headlineSmall)
                    Text(profil.poste.libelle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    val poste = profil.poste
                    CarteSection("Mes horaires", Icons.Filled.Schedule) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Horaire("Aller", "Arrivée à ${poste.heureDebut.enHeure()}", Icons.AutoMirrored.Filled.Login, Modifier.weight(1f))
                            Horaire("Retour", "Départ à ${poste.heureFin.enHeure()}", Icons.AutoMirrored.Filled.Logout, Modifier.weight(1f))
                        }
                        LigneInfo("Service", poste.serviceNom)
                        LigneInfo("Jours travaillés", poste.joursTravailles.enTexte())
                    }

                    etat.entreprise?.let { e ->
                        CarteSection("Entreprise", Icons.Filled.Business) {
                            Text(e.nom, style = MaterialTheme.typography.bodyLarge)
                            Text(e.adresse, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            LigneInfo(
                                "Distance du domicile",
                                Distance.haversineKm(profil.latitude, profil.longitude, e.latitude, e.longitude).enKm() + " (à vol d'oiseau)",
                            )
                        }
                    }

                    CarteSection("Mon véhicule", Icons.Filled.DirectionsCar) {
                        val v = profil.vehicule
                        if (v == null) {
                            Text("Ajoutez votre véhicule pour proposer des trajets à vos collègues.", style = MaterialTheme.typography.bodyMedium)
                            FilledTonalButton(onClick = versVehicule) { Text("Ajouter un véhicule") }
                        } else {
                            Text("${v.marque} ${v.modele} · ${v.couleur}", style = MaterialTheme.typography.bodyLarge)
                            LigneInfo("Immatriculation", v.immatriculation)
                            LigneInfo("Places à proposer", "${v.nbPlaces - 1}")
                            TextButton(onClick = versVehicule, modifier = Modifier.align(Alignment.End)) { Text("Modifier") }
                        }
                    }
                }
            }
        }
        SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun Horaire(titre: String, detail: String, icone: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier) {
    androidx.compose.material3.Surface(modifier, color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium) {
        Column(Modifier.padding(12.dp)) {
            Icon(icone, contentDescription = null)
            Text(titre, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp))
            Text(detail, style = MaterialTheme.typography.titleMedium)
        }
    }
}
