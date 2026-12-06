package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TimeToLeave
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.components.DialogueServeur
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBoiteDialogue
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpBureau
import fr.cesi.covoiturage.ui.xp.XpFenetre
import fr.cesi.covoiturage.ui.xp.XpProgression
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.ui.xp.XpTypeIcone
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

    XpBureau {
        Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            XpFenetre("Covoiturage", icone = Icons.Filled.TimeToLeave, plein = false, modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Ouverture de votre session…", fontSize = 15.sp, color = Xp.couleurs.texte)
                    XpProgression(null)
                }
            }
        }
    }

    (etat as? DemarrageUiState.Erreur)?.let { erreur ->
        XpBoiteDialogue(
            titre = "Covoiturage",
            onFermer = vm::verifier,
            icone = XpTypeIcone.ERREUR,
            message = erreur.message,
            boutons = {
                XpBouton("Réessayer", vm::verifier, style = XpStyleBouton.DEFAUT)
                XpBouton("Déconnexion", vm::deconnecter)
            },
        ) {
            fr.cesi.covoiturage.ui.xp.XpLien("Changer l'adresse du serveur…", { dialogueServeur = true })
        }
    }
    if (dialogueServeur) DialogueServeur(onFermer = { dialogueServeur = false; vm.verifier() })
}
