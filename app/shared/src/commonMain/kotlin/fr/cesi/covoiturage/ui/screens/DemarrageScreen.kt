package fr.cesi.covoiturage.ui.screens

import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.components.DialogueServeur
import fr.cesi.covoiturage.ui.components.EtatChargement
import fr.cesi.covoiturage.ui.components.EtatErreur
import fr.cesi.covoiturage.viewmodel.DemarrageUiState
import fr.cesi.covoiturage.viewmodel.DemarrageViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DemarrageScreen(
    versConnexion: () -> Unit,
    versAccueil: () -> Unit,
    vm: DemarrageViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    var dialogueServeur by remember { mutableStateOf(false) }

    LaunchedEffect(etat) {
        when (etat) {
            DemarrageUiState.VersConnexion -> versConnexion()
            DemarrageUiState.VersAccueil -> versAccueil()
            else -> Unit
        }
    }

    Scaffold { padding ->
        when (val e = etat) {
            is DemarrageUiState.Erreur -> EtatErreur(e.message, vm::verifier, Modifier.padding(padding)) {
                TextButton(onClick = { dialogueServeur = true }) { Text("Changer l'adresse du serveur") }
                TextButton(onClick = vm::deconnecter) { Text("Se déconnecter") }
            }
            else -> EtatChargement(Modifier.padding(padding))
        }
    }
    if (dialogueServeur) DialogueServeur(onFermer = { dialogueServeur = false; vm.verifier() })
}
