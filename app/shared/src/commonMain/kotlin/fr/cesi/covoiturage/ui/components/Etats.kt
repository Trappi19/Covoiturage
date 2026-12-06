package fr.cesi.covoiturage.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpEncartErreur
import fr.cesi.covoiturage.ui.xp.XpIcone
import fr.cesi.covoiturage.ui.xp.XpProgression
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.ui.xp.XpTypeIcone

/** Chargement : barre de progression à blocs qui défile. */
@Composable
fun EtatChargement(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.widthIn(max = 320.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Chargement en cours…", fontSize = 15.sp, color = Xp.couleurs.texte)
            XpProgression(null)
        }
    }
}

/** Erreur pleine page avec bouton « Réessayer ». */
@Composable
fun EtatErreur(
    message: String,
    onReessayer: () -> Unit,
    modifier: Modifier = Modifier,
    actionsSupplementaires: @Composable () -> Unit = {},
) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        XpIcone(XpTypeIcone.ERREUR, taille = 48.dp)
        Text(message, fontSize = 16.sp, textAlign = TextAlign.Center, color = Xp.couleurs.texte)
        XpBouton("Réessayer", onReessayer, icone = Icons.Filled.Refresh, style = XpStyleBouton.DEFAUT)
        actionsSupplementaires()
    }
}

/** Message d'erreur dans un formulaire. */
@Composable
fun BandeauErreur(message: String, modifier: Modifier = Modifier) = XpEncartErreur(message, modifier)
