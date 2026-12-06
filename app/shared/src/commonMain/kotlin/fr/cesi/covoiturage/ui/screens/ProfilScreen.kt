package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.model.Role
import fr.cesi.covoiturage.ui.components.CarteSection
import fr.cesi.covoiturage.ui.components.DialogueServeur
import fr.cesi.covoiturage.ui.components.EtatChargement
import fr.cesi.covoiturage.ui.components.LigneInfo
import fr.cesi.covoiturage.util.enHeure
import fr.cesi.covoiturage.util.initiales
import fr.cesi.covoiturage.viewmodel.ProfilViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfilScreen(
    versModifierProfil: () -> Unit,
    versVehicule: () -> Unit,
    modifier: Modifier = Modifier,
    vm: ProfilViewModel = koinViewModel(),
) {
    val profil by vm.profil.collectAsStateWithLifecycle()
    val apiUrl by vm.apiUrl.collectAsStateWithLifecycle()
    var confirmerDeconnexion by rememberSaveable { mutableStateOf(false) }
    var dialogueServeur by rememberSaveable { mutableStateOf(false) }

    val p = profil ?: return EtatChargement(modifier)
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(88.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Text(initiales(p.prenom, p.nom), style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Text("${p.prenom} ${p.nom}", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 12.dp))
            Text(p.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            p.telephone?.let { Text(it.chunked(2).joinToString(" "), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            if (p.role == Role.ADMIN) Text("Administrateur", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }

        CarteSection("Poste", Icons.Filled.Work, action = {
            TextButton(onClick = versModifierProfil) { Icon(Icons.Filled.Edit, contentDescription = null); Text("Modifier", Modifier.padding(start = 4.dp)) }
        }) {
            LigneInfo("Service", p.poste.serviceNom)
            LigneInfo("Poste", p.poste.libelle.substringAfter("— ", p.poste.libelle))
            LigneInfo("Horaires", "${p.poste.heureDebut.enHeure()} → ${p.poste.heureFin.enHeure()}")
        }

        CarteSection("Domicile", Icons.Filled.Home) {
            Text(p.adresse, style = MaterialTheme.typography.bodyMedium)
        }

        CarteSection("Véhicule", Icons.Filled.DirectionsCar, action = {
            TextButton(onClick = versVehicule) { Text(if (p.vehicule == null) "Ajouter" else "Gérer") }
        }) {
            val v = p.vehicule
            if (v == null) Text("Aucun véhicule enregistré", style = MaterialTheme.typography.bodyMedium)
            else {
                LigneInfo("Modèle", "${v.marque} ${v.modele}")
                LigneInfo("Couleur", v.couleur)
                LigneInfo("Immatriculation", v.immatriculation)
                LigneInfo("Places", "${v.nbPlaces} (dont conducteur)")
            }
        }

        CarteSection("Serveur", Icons.Filled.Dns, action = { TextButton(onClick = { dialogueServeur = true }) { Text("Changer") } }) {
            Text(apiUrl, style = MaterialTheme.typography.bodyMedium)
        }

        OutlinedButton(onClick = { confirmerDeconnexion = true }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Text("Se déconnecter", Modifier.padding(start = 8.dp))
        }
    }

    if (confirmerDeconnexion) {
        AlertDialog(
            onDismissRequest = { confirmerDeconnexion = false },
            title = { Text("Se déconnecter ?") },
            confirmButton = { TextButton(onClick = { confirmerDeconnexion = false; vm.deconnecter() }) { Text("Se déconnecter") } },
            dismissButton = { TextButton(onClick = { confirmerDeconnexion = false }) { Text("Annuler") } },
        )
    }
    if (dialogueServeur) DialogueServeur(onFermer = { dialogueServeur = false })
}
