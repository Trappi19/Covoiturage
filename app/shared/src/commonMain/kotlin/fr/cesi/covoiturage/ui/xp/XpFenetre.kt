package fr.cesi.covoiturage.ui.xp

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Boutons de la barre de titre. */
enum class XpBoutonTitre { REDUIRE, AGRANDIR, RESTAURER, AIDE, FERMER }

/**
 * Fenêtre : barre de titre bleue (icône, titre, boutons), cadre bleu, corps beige.
 * [plein] = fenêtre agrandie qui occupe l'écran (la barre de titre passe sous la barre d'état).
 * [enTete] : barres de menus / d'outils / d'adresse ; [barreBas] : boutons ou barre d'état.
 */
@Composable
fun XpFenetre(
    titre: String,
    modifier: Modifier = Modifier,
    icone: ImageVector? = null,
    couleursIcone: List<Color> = XpCouleursIcone.BLANC,
    onFermer: (() -> Unit)? = null,
    onAide: (() -> Unit)? = null,
    onReduire: (() -> Unit)? = null,
    onAgrandir: (() -> Unit)? = null,
    plein: Boolean = true,
    enTete: @Composable ColumnScope.() -> Unit = {},
    barreBas: @Composable () -> Unit = {},
    contenu: @Composable ColumnScope.() -> Unit,
) {
    val c = Xp.couleurs
    val forme = if (plein) RectangleShape else RectangleShape
    val cadre = if (plein) 0.dp else 4.dp
    Column(modifier.clip(forme).background(SolidColor(aplat(c.titreDegrade.takeLast(2))))) {
        XpBarreTitre(titre, icone, couleursIcone, plein, onReduire, onAgrandir, onAide, onFermer)
        Column(
            Modifier.fillMaxWidth().then(if (plein) Modifier.weight(1f) else Modifier)
                .padding(start = cadre, end = cadre, bottom = cadre)
                .background(c.fond),
        ) {
            CompositionLocalProvider(LocalContentColor provides c.texte) {
                enTete()
                Column(Modifier.fillMaxWidth().then(if (plein) Modifier.weight(1f) else Modifier), content = contenu)
                barreBas()
            }
        }
    }
}

@Composable
private fun XpBarreTitre(
    titre: String,
    icone: ImageVector?,
    couleursIcone: List<Color>,
    plein: Boolean,
    onReduire: (() -> Unit)?,
    onAgrandir: (() -> Unit)?,
    onAide: (() -> Unit)?,
    onFermer: (() -> Unit)?,
) {
    val c = Xp.couleurs
    Box(
        Modifier.fillMaxWidth()
            .background(SolidColor(aplat(c.titreDegrade)))
            .then(if (plein) Modifier.statusBarsPadding() else Modifier),
    ) {
        Row(
            Modifier.fillMaxWidth().height(if (plein) 46.dp else 38.dp).padding(start = 8.dp, end = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            if (icone != null) {
                XpIconeCouleur(icone, couleursIcone, Modifier.size(20.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(
                titre,
                style = LocalTextStyle.current + TextStyle(
                    color = c.titreTexte, fontWeight = FontWeight.Bold, fontSize = if (plein) 16.sp else 15.sp,
                    shadow = Shadow(Color(0xCC0A1E5A), Offset(1.5f, 1.5f), 0f),
                ),
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
            )
            onReduire?.let { BoutonTitre(XpBoutonTitre.REDUIRE, it) }
            onAgrandir?.let { BoutonTitre(if (plein) XpBoutonTitre.RESTAURER else XpBoutonTitre.AGRANDIR, it) }
            onAide?.let { BoutonTitre(XpBoutonTitre.AIDE, it) }
            onFermer?.let { BoutonTitre(XpBoutonTitre.FERMER, it) }
        }
    }
}

/** Bouton carré arrondi de la barre de titre (bleu, ou rouge pour Fermer). */
@Composable
fun BoutonTitre(type: XpBoutonTitre, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    val interaction = remember { MutableInteractionSource() }
    val appuye by interaction.collectIsPressedAsState()
    val forme = RectangleShape
    val degrade = if (type == XpBoutonTitre.FERMER) listOf(Color(0xFFF0A28E), Color(0xFFE35B36), Color(0xFFC8401C), Color(0xFFD9573A))
    else c.boutonTitreDegrade
    val description = when (type) {
        XpBoutonTitre.REDUIRE -> "Réduire"
        XpBoutonTitre.AGRANDIR -> "Agrandir"
        XpBoutonTitre.RESTAURER -> "Restaurer"
        XpBoutonTitre.AIDE -> "Aide"
        XpBoutonTitre.FERMER -> "Fermer"
    }
    Box(
        modifier.size(32.dp).clip(forme)
            .background(SolidColor(aplat(if (appuye) degrade.reversed() else degrade)))
            .border(1.dp, Color.White, forme)
            .padding(1.dp)
            .biseau(enfonce = appuye, clair = Color(0x99FFFFFF), sombre = Color(0x66000033))
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (type == XpBoutonTitre.AIDE) {
            Text("?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            return@Box
        }
        Canvas(Modifier.size(16.dp)) {
            val e = 3.dp.toPx()
            val w = size.width
            val h = size.height
            when (type) {
                XpBoutonTitre.REDUIRE -> drawRect(Color.White, Offset(w * 0.1f, h - e - h * 0.05f), Size(w * 0.5f, e))
                XpBoutonTitre.AGRANDIR -> {
                    drawRect(Color.White, Offset(0f, 0f), Size(w, h), style = Stroke(1.5.dp.toPx()))
                    drawRect(Color.White, Offset(0f, 0f), Size(w, e))
                }
                XpBoutonTitre.RESTAURER -> {
                    drawRect(Color.White, Offset(w * 0.3f, 0f), Size(w * 0.7f, h * 0.7f), style = Stroke(1.5.dp.toPx()))
                    drawRect(Color.White, Offset(w * 0.3f, 0f), Size(w * 0.7f, e * 0.8f))
                    drawRect(Color(0xFF2F6CEB), Offset(0f, h * 0.3f), Size(w * 0.7f, h * 0.7f))
                    drawRect(Color.White, Offset(0f, h * 0.3f), Size(w * 0.7f, h * 0.7f), style = Stroke(1.5.dp.toPx()))
                    drawRect(Color.White, Offset(0f, h * 0.3f), Size(w * 0.7f, e * 0.8f))
                }
                else -> {
                    drawLine(Color.White, Offset(w * 0.1f, h * 0.1f), Offset(w * 0.9f, h * 0.9f), strokeWidth = e, cap = StrokeCap.Round)
                    drawLine(Color.White, Offset(w * 0.9f, h * 0.1f), Offset(w * 0.1f, h * 0.9f), strokeWidth = e, cap = StrokeCap.Round)
                }
            }
        }
    }
}

/** Bandeau blanc en haut d'un assistant (titre en gras + sous-titre + icône). */
@Composable
fun XpEnTeteAssistant(titre: String, sousTitre: String, icone: ImageVector?, modifier: Modifier = Modifier, couleursIcone: List<Color> = XpCouleursIcone.BLEU) {
    val c = Xp.couleurs
    Column(modifier.fillMaxWidth().background(c.enTeteAssistant)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(titre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = c.texte)
                Text(sousTitre, fontSize = 14.sp, color = c.texteSecondaire, modifier = Modifier.padding(start = 12.dp))
            }
            if (icone != null) XpIconeCouleur(icone, couleursIcone, Modifier.size(44.dp))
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

/** Corps de fenêtre occupant toute la place. */
@Composable
fun XpCorps(modifier: Modifier = Modifier, contenu: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize(), content = contenu)
}
