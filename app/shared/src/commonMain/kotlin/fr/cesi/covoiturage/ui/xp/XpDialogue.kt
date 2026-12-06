package fr.cesi.covoiturage.ui.xp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * Boîte de dialogue en forme de petite fenêtre : icône + message, boutons alignés à droite.
 */
@Composable
fun XpBoiteDialogue(
    titre: String,
    onFermer: () -> Unit,
    boutons: @Composable RowScope.() -> Unit,
    icone: XpTypeIcone? = null,
    message: String? = null,
    contenu: @Composable ColumnScope.() -> Unit = {},
) {
    Dialog(onDismissRequest = onFermer, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        XpFenetre(
            titre = titre,
            onFermer = onFermer,
            plein = false,
            modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(0.92f).shadow(16.dp, RoundedCornerShape(8.dp)),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    icone?.let { XpIcone(it, Modifier.padding(end = 14.dp)) }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        message?.let { Text(it, fontSize = 15.sp, color = Xp.couleurs.texte) }
                        contenu()
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), content = boutons)
            }
        }
    }
}

/** Bulle jaune d'information (remplace le « snackbar »). */
@Composable
fun XpBulle(message: String, modifier: Modifier = Modifier, titre: String = "Covoiturage", type: XpTypeIcone = XpTypeIcone.INFO) {
    val c = Xp.couleurs
    val forme = RoundedCornerShape(8.dp)
    Row(
        modifier
            .widthIn(max = 420.dp)
            .shadow(6.dp, forme)
            .clip(forme)
            .background(c.bulleFond)
            .border(1.dp, if (c.sombre) Color(0xFF8C8660) else Color.Black, forme)
            .padding(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        XpIcone(type, taille = 22.dp)
        Column(Modifier.padding(start = 10.dp)) {
            Text(titre, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = c.bulleTexte)
            Text(message, fontSize = 14.sp, color = c.bulleTexte)
        }
    }
}

/** Hôte des bulles d'information, à placer en bas à droite au-dessus de la barre des tâches. */
@Composable
fun XpHoteBulles(etat: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(etat, modifier) { data: SnackbarData ->
        Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.BottomEnd) {
            XpBulle(data.visuals.message)
        }
    }
}

/** Encadré d'erreur dans un formulaire (bulle avec icône rouge). */
@Composable
fun XpEncartErreur(message: String, modifier: Modifier = Modifier) {
    XpBulle(message, modifier.fillMaxWidth(), titre = "Impossible de continuer", type = XpTypeIcone.ERREUR)
}
