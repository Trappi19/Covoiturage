package fr.cesi.covoiturage.ui.xp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.TimeToLeave
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

data class XpTache(val titre: String, val icone: ImageVector)

/** Barre des tâches : bouton « démarrer » vert, une tâche par onglet, horloge à droite. */
@Composable
fun XpBarreDesTaches(
    taches: List<XpTache>,
    selection: Int,
    onSelection: (Int) -> Unit,
    onDemarrer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Xp.couleurs
    Box(
        modifier.fillMaxWidth()
            .background(Brush.verticalGradient(c.tacheDegrade))
            .navigationBarsPadding(),
    ) {
        Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
            BoutonDemarrer(onDemarrer)
            Row(
                Modifier.weight(1f).padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                taches.forEachIndexed { i, t -> BoutonTache(t, i == selection, { onSelection(i) }, Modifier.weight(1f)) }
            }
            Horloge()
        }
    }
}

@Composable
private fun BoutonDemarrer(onClick: () -> Unit) {
    val c = Xp.couleurs
    val forme = RoundedCornerShape(topEnd = 18.dp, bottomEnd = 18.dp)
    Row(
        Modifier.fillMaxHeight().clip(forme)
            .background(Brush.verticalGradient(c.demarrerDegrade))
            .clickable(role = Role.Button, onClickLabel = "Ouvrir le menu", onClick = onClick)
            .padding(start = 10.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.TimeToLeave, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            "démarrer",
            style = TextStyle(
                color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic,
                shadow = Shadow(Color(0x99000000), Offset(1.5f, 1.5f), 1f),
            ),
        )
    }
}

@Composable
private fun BoutonTache(tache: XpTache, actif: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val c = Xp.couleurs
    val forme = RoundedCornerShape(3.dp)
    BoxWithConstraints(
        modifier.height(40.dp).clip(forme)
            .background(if (actif) c.tacheBoutonActif else c.tacheBouton)
            .border(1.dp, if (actif) Color(0x55000000) else Color(0x40FFFFFF), forme)
            .clickable(role = Role.Tab, onClickLabel = tache.titre, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Grande police ou écran étroit : l'icône seule plutôt qu'un texte tronqué
        val avecTexte = maxWidth >= 96.dp
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(tache.icone, contentDescription = if (avecTexte) null else tache.titre, tint = Color.White, modifier = Modifier.size(24.dp))
            if (avecTexte) Text(
                tache.titre, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                fontWeight = if (actif) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}

@Composable
private fun Horloge() {
    val c = Xp.couleurs
    var heure by remember { mutableStateOf(heureActuelle()) }
    LaunchedEffect(Unit) {
        while (true) {
            heure = heureActuelle()
            delay(10_000)
        }
    }
    Box(
        Modifier.fillMaxHeight().background(Brush.verticalGradient(c.zoneNotif))
            .border(width = 1.dp, color = Color(0x66000000), shape = RoundedCornerShape(0.dp))
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(heure, color = Color.White, fontSize = 15.sp)
    }
}

private fun heureActuelle(): String {
    val t = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    return "${t.hour.toString().padStart(2, '0')}:${t.minute.toString().padStart(2, '0')}"
}

/** Entrée du menu « démarrer ». */
data class XpEntreeMenu(val titre: String, val icone: ImageVector, val detail: String? = null, val action: () -> Unit)

/**
 * Menu « démarrer » : en-tête bleu avec l'utilisateur, colonne blanche (raccourcis),
 * colonne bleu clair (réglages), pied avec « Se déconnecter ».
 */
@Composable
fun XpMenuDemarrer(
    nomUtilisateur: String,
    initiales: String,
    raccourcis: List<XpEntreeMenu>,
    reglages: List<XpEntreeMenu>,
    onDeconnexion: () -> Unit,
    onFermer: () -> Unit,
) {
    val c = Xp.couleurs
    Popup(
        alignment = Alignment.BottomStart,
        offset = IntOffset(0, 0),
        onDismissRequest = onFermer,
        properties = PopupProperties(focusable = true),
    ) {
        val forme = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)
        Column(
            Modifier.navigationBarsPadding().padding(bottom = 52.dp).widthIn(max = 380.dp).fillMaxWidth(0.92f)
                .shadow(12.dp, forme).clip(forme).border(1.dp, c.cadre, forme),
        ) {
            // En-tête utilisateur
            Row(
                Modifier.fillMaxWidth().background(Brush.verticalGradient(c.titreDegrade)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(44.dp).clip(RoundedCornerShape(6.dp)).background(Brush.linearGradient(listOf(Color(0xFFFFC36B), Color(0xFFE8862A))))
                        .border(2.dp, Color.White, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center,
                ) { Text(initiales, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp) }
                Text(
                    nomUtilisateur,
                    style = TextStyle(color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, shadow = Shadow(Color(0x99000000), Offset(1.5f, 1.5f), 1f)),
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFF8B330), Color.Transparent))))
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                Column(Modifier.weight(1.1f).fillMaxHeight().background(if (c.sombre) Color(0xFF1E1E1E) else Color.White).padding(vertical = 6.dp)) {
                    raccourcis.forEach { EntreeMenu(it, gras = true, onFermer = onFermer) }
                }
                Column(
                    Modifier.weight(1f).fillMaxHeight().background(c.menuColonneDroite)
                        .border(width = 1.dp, color = Color(0x2295BDEE), shape = RoundedCornerShape(0.dp)).padding(vertical = 6.dp),
                ) {
                    reglages.forEach { EntreeMenu(it, gras = false, onFermer = onFermer) }
                }
            }
            Row(
                Modifier.fillMaxWidth().background(Brush.verticalGradient(c.titreDegrade)).padding(8.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                Row(
                    Modifier.clip(RoundedCornerShape(4.dp)).clickable(role = Role.Button) { onFermer(); onDeconnexion() }.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(28.dp).clip(CircleShape).background(Brush.verticalGradient(listOf(Color(0xFFF7A35C), Color(0xFFD9541A)))),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.PowerSettingsNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                    Text("Se déconnecter", color = Color.White, fontSize = 15.sp, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun EntreeMenu(entree: XpEntreeMenu, gras: Boolean, onFermer: () -> Unit) {
    val c = Xp.couleurs
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button) { onFermer(); entree.action() }.padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(entree.icone, contentDescription = null, tint = c.lien, modifier = Modifier.size(26.dp))
        Column(Modifier.padding(start = 10.dp)) {
            Text(entree.titre, fontSize = 15.sp, color = c.texte, fontWeight = if (gras) FontWeight.Bold else FontWeight.Normal)
            entree.detail?.let { Text(it, fontSize = 12.sp, color = c.texteSecondaire) }
        }
    }
}
