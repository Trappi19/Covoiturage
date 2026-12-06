package fr.cesi.covoiturage.ui.xp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Fenêtre : barre de titre bleue dégradée + corps beige.
 * [plein] = fenêtre « agrandie » qui occupe l'écran (la barre de titre passe sous la barre d'état).
 * [onFermer] affiche le bouton rouge ✕ (sert de bouton retour).
 */
@Composable
fun XpFenetre(
    titre: String,
    modifier: Modifier = Modifier,
    icone: ImageVector? = null,
    onFermer: (() -> Unit)? = null,
    plein: Boolean = true,
    barreBas: @Composable () -> Unit = {},
    contenu: @Composable ColumnScope.() -> Unit,
) {
    val c = Xp.couleurs
    val forme = if (plein) RoundedCornerShape(0.dp) else RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 3.dp, bottomEnd = 3.dp)
    Column(
        modifier
            .clip(forme)
            .background(c.cadre)
            .then(if (plein) Modifier else Modifier.border(1.dp, c.cadre, forme)),
    ) {
        XpBarreTitre(titre, icone, onFermer, plein)
        val corps = Modifier
            .fillMaxWidth()
            .then(if (plein) Modifier.weight(1f) else Modifier.padding(start = 3.dp, end = 3.dp, bottom = 3.dp))
            .background(c.fond)
        CompositionLocalProvider(LocalContentColor provides c.texte) {
            Column(corps, content = contenu)
            barreBas()
        }
    }
}

@Composable
private fun XpBarreTitre(titre: String, icone: ImageVector?, onFermer: (() -> Unit)?, plein: Boolean) {
    val c = Xp.couleurs
    Box(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(c.titreDegrade))
            .then(if (plein) Modifier.statusBarsPadding() else Modifier),
    ) {
        Row(
            Modifier.fillMaxWidth().height(if (plein) 48.dp else 40.dp).padding(start = 10.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icone != null) {
                Icon(icone, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                titre,
                style = TextStyle(
                    color = c.titreTexte,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (plein) 17.sp else 15.sp,
                    shadow = Shadow(Color(0x99000000), Offset(1.5f, 1.5f), 1f),
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (onFermer != null) XpBoutonFermer(onFermer)
        }
    }
}

/** Bouton rouge ✕ de la barre de titre. */
@Composable
fun XpBoutonFermer(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val forme = RoundedCornerShape(4.dp)
    Box(
        modifier
            .size(34.dp)
            .clip(forme)
            .background(Brush.verticalGradient(listOf(Color(0xFFF2A08E), Color(0xFFE2552F), Color(0xFFC93A18), Color(0xFFDA5A39))))
            .border(1.5.dp, Color.White, forme)
            .clickable(role = Role.Button, onClickLabel = "Fermer", onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Filled.Close, contentDescription = "Fermer", tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

/** Bandeau blanc en haut d'un assistant (titre en gras + sous-titre + icône). */
@Composable
fun XpEnTeteAssistant(titre: String, sousTitre: String, icone: ImageVector?, modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    Column(modifier.fillMaxWidth().background(c.enTeteAssistant)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(titre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = c.texte)
                Text(sousTitre, fontSize = 14.sp, color = c.texteSecondaire, modifier = Modifier.padding(start = 12.dp))
            }
            if (icone != null) Icon(icone, contentDescription = null, tint = c.groupeTitre, modifier = Modifier.size(40.dp))
        }
        XpSeparateur()
    }
}

/** Trait gravé (gris foncé + blanc), comme dans les boîtes de dialogue. */
@Composable
fun XpSeparateur(modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(if (c.sombre) Color(0xFF151515) else Color(0xFFACA899)))
        Box(Modifier.fillMaxWidth().height(1.dp).background(if (c.sombre) Color(0xFF4A4A4A) else Color.White))
    }
}

/** Corps de fenêtre défilable occupant toute la place. */
@Composable
fun XpCorps(modifier: Modifier = Modifier, contenu: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize(), content = contenu)
}
