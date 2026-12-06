package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TimeToLeave
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.components.BandeauErreur
import fr.cesi.covoiturage.ui.components.BoutonChargement
import fr.cesi.covoiturage.ui.components.ChampMotDePasse
import fr.cesi.covoiturage.ui.components.ChampTexte
import fr.cesi.covoiturage.ui.components.DialogueServeur
import fr.cesi.covoiturage.viewmodel.ConnexionViewModel
import fr.cesi.covoiturage.viewmodel.ProfilViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ConnexionScreen(
    versAccueil: () -> Unit,
    versInscription: () -> Unit,
    vm: ConnexionViewModel = koinViewModel(),
    infos: ProfilViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    val apiUrl by infos.apiUrl.collectAsStateWithLifecycle()
    var dialogueServeur by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(etat.connecte) { if (etat.connecte) versAccueil() }

    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            Column(Modifier.widthIn(max = 480.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(
                    Icons.Filled.TimeToLeave, contentDescription = null,
                    Modifier.size(72.dp).align(Alignment.CenterHorizontally), tint = MaterialTheme.colorScheme.primary,
                )
                Text("Covoiturage", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.align(Alignment.CenterHorizontally))
                Text(
                    "Partagez vos trajets domicile – travail avec vos collègues",
                    style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                )
                ChampTexte(etat.email, vm::modifierEmail, "Email professionnel", erreur = etat.erreurEmail,
                    icone = Icons.Filled.Email, clavier = KeyboardType.Email)
                ChampMotDePasse(etat.motDePasse, vm::modifierMotDePasse, "Mot de passe", erreur = etat.erreurMotDePasse,
                    icone = Icons.Filled.Lock, imeAction = ImeAction.Done, onIme = vm::connecter)
                etat.erreur?.let { BandeauErreur(it) }
                BoutonChargement("Se connecter", etat.chargement, vm::connecter)
                OutlinedButton(onClick = versInscription, modifier = Modifier.fillMaxWidth()) { Text("Créer un compte") }
                TextButton(onClick = { dialogueServeur = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Icon(Icons.Filled.Dns, contentDescription = null, Modifier.size(18.dp))
                    Text("Serveur : $apiUrl", Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
    if (dialogueServeur) DialogueServeur(onFermer = { dialogueServeur = false })
}
