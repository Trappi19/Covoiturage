package fr.cesi.covoiturage.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.viewmodel.ServeurViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Dialogue de choix de l'adresse du serveur, avec test de connexion. */
@Composable
fun DialogueServeur(onFermer: () -> Unit, vm: ServeurViewModel = koinViewModel()) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.reinitialiser() }

    AlertDialog(
        onDismissRequest = onFermer,
        icon = { Icon(Icons.Filled.Dns, contentDescription = null) },
        title = { Text("Adresse du serveur") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Émulateur : http://10.0.2.2:8080\nTéléphone en Wi-Fi : http://<IP du PC>:8080\nTéléphone en USB (adb reverse) : http://localhost:8080",
                    style = MaterialTheme.typography.bodySmall,
                )
                ChampTexte(
                    valeur = etat.url,
                    onValeur = vm::modifierUrl,
                    label = "URL de l'API",
                    clavier = KeyboardType.Uri,
                    imeAction = ImeAction.Done,
                    onIme = vm::testerEtEnregistrer,
                    erreur = etat.resultat?.takeIf { !etat.succes },
                    aide = etat.resultat?.takeIf { etat.succes },
                )
                TextButton(onClick = vm::parDefaut) { Text("Valeur par défaut : ${etat.parDefaut}") }
                if (etat.resultat != null && !etat.succes) {
                    TextButton(onClick = { vm.enregistrerSansTester(); onFermer() }) { Text("Enregistrer quand même") }
                }
            }
        },
        confirmButton = {
            if (etat.enregistre && etat.succes) TextButton(onClick = onFermer) { Text("Fermer") }
            else TextButton(onClick = vm::testerEtEnregistrer, enabled = !etat.test) { Text(if (etat.test) "Test…" else "Tester et enregistrer") }
        },
        dismissButton = { TextButton(onClick = onFermer) { Text("Annuler") } },
    )
}
