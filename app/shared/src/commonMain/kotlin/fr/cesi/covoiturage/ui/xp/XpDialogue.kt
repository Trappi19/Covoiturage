package fr.cesi.covoiturage.ui.xp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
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
    onAide: (() -> Unit)? = null,
    contenu: @Composable ColumnScope.() -> Unit = {},
) {
    Dialog(onDismissRequest = onFermer, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        XpFenetre(
            titre = titre,
            onFermer = onFermer,
            onAide = onAide,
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

/** Bulle jaune d'information avec pointe vers la zone de notification (remplace le « snackbar »). */
@Composable
fun XpBulle(
    message: String,
    modifier: Modifier = Modifier,
    titre: String = "Covoiturage",
    type: XpTypeIcone = XpTypeIcone.INFO,
    onFermer: (() -> Unit)? = null,
    pointe: Boolean = false,
) {
    val c = Xp.couleurs
    val bord = if (c.sombre) Color(0xFF8C8660) else Color.Black
    val forme = RoundedCornerShape(8.dp)
    Column(modifier.widthIn(max = 420.dp), horizontalAlignment = Alignment.End) {
        Row(
            Modifier.shadow(6.dp, forme).clip(forme).background(c.bulleFond).border(1.dp, bord, forme).padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            XpIcone(type, taille = 22.dp)
            Column(Modifier.weight(1f, fill = false).padding(start = 10.dp, end = 6.dp)) {
                Text(titre, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = c.bulleTexte)
                Text(message, fontSize = 14.sp, color = c.bulleTexte)
            }
            onFermer?.let {
                Box(
                    Modifier.size(22.dp).clip(RoundedCornerShape(3.dp)).border(1.dp, c.bordGris, RoundedCornerShape(3.dp))
                        .clickable(role = Role.Button, onClickLabel = "Fermer", onClick = it),
                    contentAlignment = Alignment.Center,
                ) { Text("✕", fontSize = 12.sp, color = c.bulleTexte) }
            }
        }
        if (pointe) Canvas(Modifier.padding(end = 28.dp).size(width = 22.dp, height = 14.dp)) {
            val p = Path().apply { moveTo(0f, -1f); lineTo(size.width, -1f); lineTo(size.width * 0.85f, size.height); close() }
            drawPath(p, c.bulleFond)
            drawLine(bord, Offset(0f, 0f), Offset(size.width * 0.85f, size.height), 1.dp.toPx())
            drawLine(bord, Offset(size.width, 0f), Offset(size.width * 0.85f, size.height), 1.dp.toPx())
        }
    }
}

/** Hôte des bulles d'information, à placer en bas à droite au-dessus de la barre des tâches. */
@Composable
fun XpHoteBulles(etat: SnackbarHostState, modifier: Modifier = Modifier) {
    SnackbarHost(etat, modifier) { data: SnackbarData ->
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp), contentAlignment = Alignment.BottomEnd) {
            XpBulle(data.visuals.message, onFermer = { data.dismiss() }, pointe = true)
        }
    }
}

/** Encadré d'erreur dans un formulaire (bulle avec icône rouge). */
@Composable
fun XpEncartErreur(message: String, modifier: Modifier = Modifier) {
    XpBulle(message, modifier.fillMaxWidth(), titre = "Impossible de continuer", type = XpTypeIcone.ERREUR)
}
