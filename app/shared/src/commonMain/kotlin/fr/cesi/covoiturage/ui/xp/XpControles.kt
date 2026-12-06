package fr.cesi.covoiturage.ui.xp

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class XpStyleBouton {
    /** Bouton gris en relief. */
    NORMAL,

    /** Bouton par défaut de la boîte de dialogue (liseré bleu). */
    DEFAUT,

    /** Gros bouton vert façon « démarrer » pour l'action principale d'un écran. */
    VERT,
}

/** Bouton en relief : dégradé clair, bord bleu nuit, liseré orange quand on appuie. */
@Composable
fun XpBouton(
    texte: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icone: ImageVector? = null,
    style: XpStyleBouton = XpStyleBouton.NORMAL,
    chargement: Boolean = false,
) {
    val c = Xp.couleurs
    val interaction = remember { MutableInteractionSource() }
    val appuye by interaction.collectIsPressedAsState()
    val focus by interaction.collectIsFocusedAsState()
    val actif = enabled && !chargement
    val vert = style == XpStyleBouton.VERT
    val forme = if (vert) RoundedCornerShape(topStart = 6.dp, bottomStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp) else RoundedCornerShape(4.dp)

    val fond = when {
        !actif && !vert -> Brush.verticalGradient(listOf(if (c.sombre) Color(0xFF353535) else Color(0xFFF5F4EA), if (c.sombre) Color(0xFF353535) else Color(0xFFF5F4EA)))
        vert -> Brush.verticalGradient(if (appuye) c.demarrerDegrade.reversed() else c.demarrerDegrade)
        appuye -> Brush.verticalGradient(c.boutonDegradeAppui)
        else -> Brush.verticalGradient(c.boutonDegrade)
    }
    val bord = when {
        vert -> Color(0xFF1E6B1B)
        !actif -> if (c.sombre) Color(0xFF4A4A4A) else Color(0xFFC9C7BA)
        else -> c.boutonBord
    }
    val couleurTexte = when {
        vert -> Color.White
        !actif -> c.texteDesactive
        else -> c.boutonTexte
    }

    Box(
        modifier
            .heightIn(min = if (vert) 48.dp else 42.dp)
            .clip(forme)
            .background(fond)
            .border(1.dp, bord, forme)
            .then(
                when {
                    !actif || vert -> Modifier
                    appuye || focus -> Modifier.padding(1.dp).border(2.dp, c.focus, forme)
                    style == XpStyleBouton.DEFAUT -> Modifier.padding(1.dp).border(1.5.dp, c.boutonDefaut, forme)
                    else -> Modifier
                }
            )
            .clickable(interactionSource = interaction, indication = null, enabled = actif, role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (chargement) {
                XpSablier(Modifier.size(18.dp), couleurTexte)
                Spacer(Modifier.width(8.dp))
            } else if (icone != null) {
                Icon(icone, contentDescription = null, tint = if (vert) Color.White else if (actif) c.lien else c.texteDesactive, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                if (chargement) "Veuillez patienter…" else texte,
                color = couleurTexte,
                fontSize = if (vert) 17.sp else 15.sp,
                fontWeight = if (vert) FontWeight.Bold else FontWeight.Normal,
                fontStyle = if (vert) FontStyle.Italic else FontStyle.Normal,
                textAlign = TextAlign.Center,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

/** Petit sablier animé (attente). */
@Composable
fun XpSablier(modifier: Modifier = Modifier, couleur: Color = Xp.couleurs.texte) {
    val rotation by rememberInfiniteTransition(label = "sablier").animateFloat(
        0f, 180f, infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart), label = "rotation",
    )
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        rotate(rotation) {
            val haut = Path().apply { moveTo(w * 0.2f, h * 0.08f); lineTo(w * 0.8f, h * 0.08f); lineTo(w * 0.5f, h * 0.5f); close() }
            val bas = Path().apply { moveTo(w * 0.5f, h * 0.5f); lineTo(w * 0.8f, h * 0.92f); lineTo(w * 0.2f, h * 0.92f); close() }
            drawPath(haut, Color(0xFFE8C068))
            drawPath(bas, Color(0xFFE8C068))
            drawPath(haut, couleur, style = Stroke(1.5f))
            drawPath(bas, couleur, style = Stroke(1.5f))
        }
    }
}


/** Case à cocher carrée avec coche verte. */
@Composable
fun XpCaseACocher(
    coche: Boolean,
    onChange: (Boolean) -> Unit,
    libelle: String,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    val c = Xp.couleurs
    Row(
        modifier.fillMaxWidth().toggleable(coche, role = Role.Checkbox, onValueChange = onChange).padding(vertical = 8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier.padding(top = 2.dp).size(20.dp)
                .background(Brush.linearGradient(listOf(if (c.sombre) Color(0xFF2A2A2A) else Color(0xFFDCDCD7), c.champFond)))
                .border(1.dp, if (c.sombre) Color(0xFF8A8A8A) else Color(0xFF1C5180)),
        ) {
            if (coche) Canvas(Modifier.fillMaxWidth().fillMaxHeight().padding(3.dp)) {
                val p = Path().apply {
                    moveTo(size.width * 0.1f, size.height * 0.5f)
                    lineTo(size.width * 0.4f, size.height * 0.8f)
                    lineTo(size.width * 0.9f, size.height * 0.15f)
                }
                drawPath(p, c.coche, style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        Column(Modifier.padding(start = 10.dp)) {
            Text(libelle, fontSize = 15.sp, color = c.texte)
            description?.let { Text(it, fontSize = 13.sp, color = c.texteSecondaire) }
        }
    }
}

/** Bouton radio rond avec pastille verte. */
@Composable
fun XpRadio(selectionne: Boolean, modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    Box(
        modifier.size(20.dp).clip(CircleShape)
            .background(Brush.linearGradient(listOf(if (c.sombre) Color(0xFF2A2A2A) else Color(0xFFDCDCD7), c.champFond)))
            .border(1.dp, if (c.sombre) Color(0xFF8A8A8A) else Color(0xFF1C5180), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selectionne) Box(
            Modifier.size(10.dp).clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color(0xFFA6EF9E), Color(0xFF2FB62F), Color(0xFF1C7A1C)))),
        )
    }
}

/** Ligne sélectionnable avec un bouton radio. */
@Composable
fun XpOptionRadio(
    selectionne: Boolean,
    onClick: () -> Unit,
    titre: String,
    modifier: Modifier = Modifier,
    detail: String? = null,
) {
    val c = Xp.couleurs
    Row(
        modifier.fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .background(if (selectionne) c.selection.copy(alpha = if (c.sombre) 0.45f else 0.15f) else Color.Transparent)
            .selectable(selectionne, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        XpRadio(selectionne)
        Column(Modifier.padding(start = 12.dp)) {
            Text(titre, fontSize = 15.sp, color = c.texte, fontWeight = if (selectionne) FontWeight.Bold else FontWeight.Normal)
            detail?.let { Text(it, fontSize = 13.sp, color = c.texteSecondaire) }
        }
    }
}

/**
 * Barre de progression à blocs verts.
 * [fraction] null = défilement continu (attente indéterminée).
 */
@Composable
fun XpProgression(fraction: Float?, modifier: Modifier = Modifier, hauteur: Dp = 20.dp) {
    val c = Xp.couleurs
    val forme = RoundedCornerShape(4.dp)
    val decalage by rememberInfiniteTransition(label = "progression").animateFloat(
        -0.3f, 1.1f, infiniteRepeatable(tween(1600, easing = LinearEasing)), label = "defilement",
    )
    Box(
        modifier.fillMaxWidth().height(hauteur).clip(forme).background(c.champFond)
            .border(1.dp, if (c.sombre) Color(0xFF777777) else Color(0xFF686868), forme).padding(3.dp),
    ) {
        Canvas(Modifier.fillMaxWidth().fillMaxHeight()) {
            val bloc = 9.dp.toPx()
            val espace = 2.dp.toPx()
            val debut = if (fraction == null) size.width * decalage else 0f
            val fin = if (fraction == null) debut + size.width * 0.25f else size.width * fraction.coerceIn(0f, 1f)
            var x = 0f
            val degrade = Brush.verticalGradient(c.progression, startY = 0f, endY = size.height)
            while (x + bloc <= size.width) {
                if (x >= debut - bloc && x + bloc <= fin + bloc && x < fin) drawRect(degrade, Offset(x, 0f), androidx.compose.ui.geometry.Size(bloc, size.height))
                x += bloc + espace
            }
        }
    }
}

/** Cadre de groupe : bordure fine et titre bleu posé sur le trait. */
@Composable
fun XpGroupe(
    titre: String,
    modifier: Modifier = Modifier,
    icone: ImageVector? = null,
    action: @Composable () -> Unit = {},
    contenu: @Composable ColumnScope.() -> Unit,
) {
    val c = Xp.couleurs
    Box(modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(top = 12.dp).fillMaxWidth()
                .border(1.dp, c.groupeBord, RoundedCornerShape(5.dp))
                .padding(start = 12.dp, end = 12.dp, top = 20.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = contenu,
        )
        Row(
            Modifier.padding(start = 10.dp).background(c.fond).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            icone?.let { Icon(it, contentDescription = null, tint = c.groupeTitre, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(6.dp)) }
            Text(titre, color = c.groupeTitre, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.align(Alignment.TopEnd).offset(y = (-4).dp).padding(end = 8.dp).background(c.fond)) { action() }
    }
}

/** Lien texte bleu souligné au toucher. */
@Composable
fun XpLien(texte: String, onClick: () -> Unit, modifier: Modifier = Modifier, icone: ImageVector? = null) {
    val c = Xp.couleurs
    Row(
        modifier.clip(RoundedCornerShape(3.dp)).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icone?.let { Icon(it, contentDescription = null, tint = c.lien, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)) }
        Text(texte, color = c.lien, fontSize = 15.sp)
    }
}

enum class XpTypeIcone { ERREUR, INFO, QUESTION, AVERTISSEMENT }

/** Icônes de boîte de dialogue (cercle rouge ✕, bulle bleue « i », point d'interrogation, triangle jaune). */
@Composable
fun XpIcone(type: XpTypeIcone, modifier: Modifier = Modifier, taille: Dp = 36.dp) {
    if (type == XpTypeIcone.AVERTISSEMENT) {
        Box(modifier.size(taille), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(taille)) {
                val p = Path().apply { moveTo(size.width / 2, size.height * 0.05f); lineTo(size.width * 0.97f, size.height * 0.92f); lineTo(size.width * 0.03f, size.height * 0.92f); close() }
                drawPath(p, Brush.verticalGradient(listOf(Color(0xFFFFF07A), Color(0xFFF7C600))))
                drawPath(p, Color(0xFF8A6A00), style = Stroke(2f, join = StrokeJoin.Round))
            }
            Text("!", fontWeight = FontWeight.Black, fontSize = (taille.value * 0.5f).sp, color = Color.Black, modifier = Modifier.offset(y = 3.dp))
        }
        return
    }
    val (couleurs, glyphe) = when (type) {
        XpTypeIcone.ERREUR -> listOf(Color(0xFFFF9C8A), Color(0xFFE5321B), Color(0xFFB01E0C)) to "✕"
        XpTypeIcone.INFO -> listOf(Color(0xFFA9D2FF), Color(0xFF2F7CE8), Color(0xFF1A4FB5)) to "i"
        else -> listOf(Color(0xFFA9D2FF), Color(0xFF2F7CE8), Color(0xFF1A4FB5)) to "?"
    }
    Box(
        modifier.size(taille).clip(CircleShape)
            .background(Brush.radialGradient(couleurs, center = Offset(taille.value * 0.9f, taille.value * 0.8f)))
            .border(1.dp, Color(0x66000000), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (type == XpTypeIcone.ERREUR) {
            Canvas(Modifier.size(taille * 0.5f)) {
                val e = size.minDimension * 0.18f
                drawLine(Color.White, Offset(0f, 0f), Offset(size.width, size.height), strokeWidth = e, cap = StrokeCap.Round)
                drawLine(Color.White, Offset(size.width, 0f), Offset(0f, size.height), strokeWidth = e, cap = StrokeCap.Round)
            }
            return@Box
        }
        Text(glyphe, color = Color.White, fontWeight = FontWeight.Bold, fontSize = (taille.value * 0.5f).sp, fontStyle = if (type == XpTypeIcone.INFO) FontStyle.Italic else FontStyle.Normal)
    }
}

/** Petit bouton carré (ex. « − » / « + » d'un compteur). */
@Composable
fun XpBoutonCarre(texte: String, onClick: () -> Unit, enabled: Boolean, description: String, modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    val forme = RoundedCornerShape(4.dp)
    Box(
        modifier.size(40.dp).clip(forme)
            .background(Brush.verticalGradient(if (enabled) c.boutonDegrade else listOf(c.fond, c.fond)))
            .border(1.dp, if (enabled) c.boutonBord else c.groupeBord, forme)
            .clickable(enabled = enabled, role = Role.Button, onClickLabel = description, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(texte, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = if (enabled) c.boutonTexte else c.texteDesactive)
    }
}
