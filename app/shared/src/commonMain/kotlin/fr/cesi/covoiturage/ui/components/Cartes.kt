package fr.cesi.covoiturage.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpGroupe

/** Section : cadre de groupe à titre bleu. */
@Composable
fun CarteSection(
    titre: String,
    icone: ImageVector,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
    contenu: @Composable () -> Unit,
) = XpGroupe(titre, modifier, icone, action) { contenu() }

/** Ligne « libellé : valeur ». */
@Composable
fun LigneInfo(libelle: String, valeur: String, modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("$libelle :", fontSize = 15.sp, color = c.texteSecondaire)
        Text(valeur, fontSize = 15.sp, color = c.texte, fontWeight = FontWeight.Medium, textAlign = TextAlign.End, modifier = Modifier.padding(start = 16.dp))
    }
}
