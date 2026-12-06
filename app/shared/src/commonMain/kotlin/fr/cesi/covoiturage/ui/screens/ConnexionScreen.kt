package fr.cesi.covoiturage.ui.screens

import androidx.compose.ui.graphics.SolidColor
import fr.cesi.covoiturage.ui.xp.aplat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.TimeToLeave
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.components.BandeauErreur
import fr.cesi.covoiturage.ui.components.ChampMotDePasse
import fr.cesi.covoiturage.ui.components.ChampTexte
import fr.cesi.covoiturage.ui.components.DialogueServeur
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpBureau
import fr.cesi.covoiturage.ui.xp.XpFenetre
import fr.cesi.covoiturage.ui.xp.XpLien
import fr.cesi.covoiturage.ui.xp.XpSeparateur
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.viewmodel.ConnexionViewModel
import fr.cesi.covoiturage.viewmodel.ProfilViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Connexion : boîte « Ouverture de session » posée sur le bureau. */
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

    XpBureau {
        BoxWithConstraints(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().imePadding()) {
          Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            XpFenetre(
                "Ouverture de session",
                icone = Icons.Filled.Key,
                plein = false,
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
            ) {
                Banniere()
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    ChampTexte(etat.email, vm::modifierEmail, "Nom d'utilisateur (email) :", erreur = etat.erreurEmail,
                        icone = Icons.Filled.Email, clavier = KeyboardType.Email)
                    ChampMotDePasse(etat.motDePasse, vm::modifierMotDePasse, "Mot de passe :", erreur = etat.erreurMotDePasse,
                        icone = Icons.Filled.Lock, imeAction = ImeAction.Done, onIme = vm::connecter)
                    etat.erreur?.let { BandeauErreur(it, Modifier.padding(vertical = 8.dp)) }
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        XpBouton("OK", vm::connecter, Modifier.weight(1f), style = XpStyleBouton.DEFAUT, chargement = etat.chargement)
                        XpBouton("Créer un compte", versInscription, Modifier.weight(1.4f))
                    }
                    XpSeparateur(Modifier.padding(top = 12.dp))
                    XpLien("Serveur : $apiUrl", { dialogueServeur = true }, icone = Icons.Filled.Dns)
                }
            }
          }
        }
    }
    if (dialogueServeur) DialogueServeur(onFermer = { dialogueServeur = false })
}

/** Bandeau bleu avec le nom de l'application. */
@Composable
private fun Banniere() {
    val c = Xp.couleurs
    Box(
        Modifier.fillMaxWidth()
            .background(SolidColor(aplat(if (c.sombre) listOf(Color(0xFF1A1A1A), Color(0xFF3A3A3A)) else listOf(Color(0xFF5A7EDC), Color(0xFF8FB0F0)))))
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.TimeToLeave, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
            Column(Modifier.padding(start = 14.dp)) {
                Text(
                    "Covoiturage",
                    style = LocalTextStyle.current + TextStyle(
                        color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic,
                        shadow = Shadow(Color(0x88000000), Offset(2f, 2f), 0f),
                    ),
                )
                Text("Édition Entreprise", color = Color(0xFFFFC36B), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
