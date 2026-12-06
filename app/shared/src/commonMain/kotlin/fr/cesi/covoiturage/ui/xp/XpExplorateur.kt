package fr.cesi.covoiturage.ui.xp

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.Image
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Dégradés prêts à l'emploi pour colorer les icônes façon années 2000. */
object XpCouleursIcone {
    val BLANC = listOf(Color.White, Color(0xFFE6EEFF))
    val BLEU = listOf(Color(0xFF8CC4FF), Color(0xFF2E6FE0), Color(0xFF1A4DB5))
    val VERT = listOf(Color(0xFFA8EA8E), Color(0xFF3DAF2C), Color(0xFF1F7A16))
    val JAUNE = listOf(Color(0xFFFFF3A8), Color(0xFFF6C843), Color(0xFFD69A10))
    val ORANGE = listOf(Color(0xFFFFD29A), Color(0xFFF2912E), Color(0xFFC9601A))
    val ROUGE = listOf(Color(0xFFFFA48F), Color(0xFFE2412A), Color(0xFFA9230F))
    val VIOLET = listOf(Color(0xFFD6B8FF), Color(0xFF8A5BD9), Color(0xFF5B2FA8))
    val GRIS = listOf(Color(0xFFF2F2F2), Color(0xFFB4B9C2), Color(0xFF7D838E))
    val CYAN = listOf(Color(0xFFB4F1FF), Color(0xFF2EB6E0), Color(0xFF117FA8))
}

/**
 * Icône « pixel » : l'icône vectorielle est dessinée en tout petit ([resolution] × [resolution] pixels),
 * avec une ombre décalée d'un pixel, puis agrandie sans lissage (gros pixels nets).
 */
@Composable
fun XpIconeCouleur(
    icone: ImageVector,
    couleurs: List<Color>,
    modifier: Modifier = Modifier,
    ombre: Boolean = true,
    resolution: Int = 16,
) {
    val peintre = rememberVectorPainter(icone)
    val couleur = aplat(couleurs)
    val sens = LocalLayoutDirection.current
    val image = remember(icone, couleur, ombre, resolution, sens) {
        val n = resolution.toFloat()
        val bitmap = ImageBitmap(resolution + 1, resolution + 1)
        CanvasDrawScope().draw(Density(1f), sens, Canvas(bitmap), Size(n + 1f, n + 1f)) {
            if (ombre) translate(1f, 1f) {
                with(peintre) { draw(Size(n, n), colorFilter = ColorFilter.tint(Color(0x70000000))) }
            }
            with(peintre) { draw(Size(n, n), colorFilter = ColorFilter.tint(couleur)) }
        }
        bitmap
    }
    Image(
        bitmap = image,
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit,
        filterQuality = FilterQuality.None,
    )
}

// ---------------------------------------------------------------- Barres

data class XpEntree(val titre: String, val action: () -> Unit, val actif: Boolean = true)
data class XpMenu(val titre: String, val entrees: List<XpEntree>)

/** Barre de menus « Fichier  Affichage  ? » avec menus déroulants. */
@Composable
fun XpBarreMenus(menus: List<XpMenu>, modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    Row(modifier.fillMaxWidth().background(c.fond).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        menus.forEach { menu ->
            var ouvert by remember { mutableStateOf(false) }
            Box {
                Text(
                    menu.titre, fontSize = 15.sp, color = if (ouvert) c.selectionTexte else c.texte,
                    modifier = Modifier.clip(RectangleShape)
                        .background(if (ouvert) c.selection else Color.Transparent)
                        .clickable(role = Role.Button) { ouvert = true }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                )
                DropdownMenu(
                    expanded = ouvert,
                    onDismissRequest = { ouvert = false },
                    shape = RectangleShape,
                    containerColor = c.contenuFond,
                    shadowElevation = 6.dp,
                    modifier = Modifier.border(1.dp, c.bordGris),
                ) {
                    menu.entrees.forEach { e ->
                        Text(
                            e.titre, fontSize = 15.sp, color = if (e.actif) c.texte else c.texteDesactive,
                            modifier = Modifier.widthIn(min = 200.dp)
                                .clickable(enabled = e.actif) { ouvert = false; e.action() }
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                        )
                    }
                }
            }
        }
    }
    XpSeparateur()
}

data class XpOutil(
    val titre: String,
    val icone: ImageVector,
    val couleurs: List<Color>,
    val action: () -> Unit,
    val actif: Boolean = true,
    /** Bouton rond (Précédente / Suivante). */
    val rond: Boolean = false,
)

/** Barre d'outils : grosses icônes colorées et libellés, bouton plat qui se creuse quand on appuie. */
@Composable
fun XpBarreOutils(outils: List<XpOutil>, modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    Row(
        modifier.fillMaxWidth().background(c.fond).horizontalScroll(rememberScrollState()).padding(horizontal = 4.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        outils.forEach { o ->
            val interaction = remember { MutableInteractionSource() }
            val appuye by interaction.collectIsPressedAsState()
            val forme = RectangleShape
            Row(
                Modifier.heightIn(min = 44.dp).clip(forme)
                    .then(if (appuye) Modifier.background(Color(0x22000000)).border(1.dp, c.bordGris, forme) else Modifier)
                    .clickable(interactionSource = interaction, indication = null, enabled = o.actif, role = Role.Button, onClick = o.action)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .graphicsLayer { alpha = if (o.actif) 1f else 0.45f },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (o.rond) {
                    Box(
                        Modifier.size(30.dp).clip(CircleShape).background(SolidColor(aplat(o.couleurs)))
                            .border(1.dp, Color(0x55000000), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Icon(o.icone, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                } else XpIconeCouleur(o.icone, o.couleurs, Modifier.size(28.dp))
                Text(o.titre, fontSize = 15.sp, color = c.texte, maxLines = 1, modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
    XpSeparateur()
}

/** Barre d'adresse (emplacement courant). */
@Composable
fun XpBarreAdresse(chemin: String, icone: ImageVector, couleurs: List<Color>, modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    Row(modifier.fillMaxWidth().background(c.fond).padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Adresse", fontSize = 14.sp, color = c.texteSecondaire)
        Row(
            Modifier.weight(1f).padding(start = 8.dp).height(34.dp).background(c.champFond).border(1.dp, c.champBord).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            XpIconeCouleur(icone, couleurs, Modifier.size(20.dp), ombre = false)
            Text(chemin, fontSize = 14.sp, color = c.texte, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 6.dp).weight(1f))
        }
    }
    XpSeparateur()
}

/** Barre d'état : cases en creux en bas de la fenêtre. */
@Composable
fun XpBarreEtat(cases: List<String>, modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    Row(
        modifier.fillMaxWidth().background(c.fond).padding(horizontal = 3.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        cases.forEachIndexed { i, texte ->
            Text(
                texte, fontSize = 12.sp, color = c.texte, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(if (i == 0) 1.6f else 1f).border(1.dp, c.bordGris.copy(alpha = 0.6f)).padding(horizontal = 6.dp, vertical = 3.dp),
            )
        }
    }
}

// ---------------------------------------------------------------- Volet des tâches

/** Volet bleu des tâches (à gauche dans l'Explorateur). */
@Composable
fun XpVolet(modifier: Modifier = Modifier, contenu: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.background(SolidColor(aplat(Xp.couleurs.voletDegrade))).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = contenu,
    )
}

/** Panneau repliable du volet : en-tête dégradé + bouton chevron rond, corps bleu pâle. */
@Composable
fun XpPanneau(
    titre: String,
    modifier: Modifier = Modifier,
    special: Boolean = false,
    ouvertParDefaut: Boolean = true,
    contenu: @Composable ColumnScope.() -> Unit,
) {
    val c = Xp.couleurs
    var ouvert by rememberSaveable(titre) { mutableStateOf(ouvertParDefaut) }
    val rotation by animateFloatAsState(if (ouvert) 180f else 0f, label = "chevron")
    val forme = RectangleShape
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().clip(forme)
                .background(SolidColor(aplat(if (special) c.panneauEnTeteSpecial else c.panneauEnTete)))
                .clickable(role = Role.Button, onClickLabel = if (ouvert) "Replier" else "Déplier") { ouvert = !ouvert }
                .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                titre, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                color = if (special) Color.White else c.panneauTitre, modifier = Modifier.weight(1f),
            )
            Box(
                Modifier.size(24.dp).clip(CircleShape).background(if (special) Color(0x33FFFFFF) else Color.White)
                    .border(1.dp, if (special) Color(0x88FFFFFF) else Color(0xFFB2C3EE), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.KeyboardArrowDown, contentDescription = null,
                    tint = if (special) Color.White else c.panneauTitre, modifier = Modifier.size(20.dp).rotate(rotation),
                )
            }
        }
        AnimatedVisibility(ouvert, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
            Column(
                Modifier.fillMaxWidth().background(c.panneauCorps).border(1.dp, Color.White.copy(alpha = if (c.sombre) 0.08f else 1f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                content = contenu,
            )
        }
    }
}

/** Lien de tâche du volet : petite icône colorée + texte bleu. */
@Composable
fun XpLienTache(texte: String, icone: ImageVector, couleurs: List<Color>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    val interaction = remember { MutableInteractionSource() }
    val appuye by interaction.collectIsPressedAsState()
    Row(
        modifier.fillMaxWidth().clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick).padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        XpIconeCouleur(icone, couleurs, Modifier.size(22.dp), ombre = false)
        Text(
            texte, fontSize = 15.sp,
            color = if (appuye) Color(0xFF428EFF) else c.panneauTitre,
            textDecoration = if (appuye) androidx.compose.ui.text.style.TextDecoration.Underline else null,
            modifier = Modifier.padding(start = 8.dp),
        )
    }
}

/** Texte du panneau « Détails ». */
@Composable
fun XpDetail(titre: String, lignes: List<String>) {
    val c = Xp.couleurs
    Text(titre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.texte)
    lignes.forEach { Text(it, fontSize = 14.sp, color = c.texte) }
}

// ---------------------------------------------------------------- Contenu

/** Titre de section de l'Explorateur : texte gras bleu nuit + trait dégradé. */
@Composable
fun XpSectionTitre(titre: String, modifier: Modifier = Modifier) {
    val c = Xp.couleurs
    Column(modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(titre, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = c.sectionTitre)
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(2.dp).background(SolidColor(aplat(listOf(c.sectionTrait, Color.Transparent)))))
    }
}

/** Élément en mosaïque : grande icône colorée, titre et lignes de détail. */
@Composable
fun XpTuile(
    titre: String,
    icone: ImageVector,
    couleurs: List<Color>,
    modifier: Modifier = Modifier,
    lignes: List<String> = emptyList(),
    onClick: (() -> Unit)? = null,
) {
    val c = Xp.couleurs
    val interaction = remember { MutableInteractionSource() }
    val appuye by interaction.collectIsPressedAsState()
    Row(
        modifier.fillMaxWidth().clip(RectangleShape)
            .background(if (appuye) c.selection.copy(alpha = 0.25f) else Color.Transparent)
            .then(if (onClick != null) Modifier.clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick) else Modifier)
            .padding(8.dp)
            .animateContentSize(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        XpIconeCouleur(icone, couleurs, Modifier.size(52.dp))
        Column(Modifier.padding(start = 12.dp)) {
            Text(titre, fontSize = 16.sp, color = c.texte, fontWeight = FontWeight.Medium)
            lignes.forEach { Text(it, fontSize = 14.sp, color = c.texteSecondaire) }
        }
    }
}

// ---------------------------------------------------------------- Onglets

/** Onglets de boîte de propriétés : onglet actif plus haut avec un liseré orange. */
@Composable
fun XpOnglets(
    titres: List<String>,
    selection: Int,
    onSelection: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enErreur: Set<Int> = emptySet(),
) {
    val c = Xp.couleurs
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.Bottom) {
        titres.forEachIndexed { i, t ->
            val actif = i == selection
            val forme = RectangleShape
            Column(
                Modifier.padding(end = 1.dp).clip(forme)
                    .background(if (actif) c.contenuFond else if (c.sombre) Color(0xFF333333) else Color(0xFFF4F3EE))
                    .border(1.dp, c.bordGris, forme)
                    .clickable(role = Role.Tab) { onSelection(i) },
            ) {
                if (actif) Box(Modifier.fillMaxWidth().height(3.dp).background(c.ongletSelection))
                Row(
                    Modifier.padding(horizontal = 14.dp, vertical = if (actif) 10.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (i in enErreur) { XpIcone(XpTypeIcone.ERREUR, taille = 14.dp); Spacer(Modifier.width(6.dp)) }
                    Text(t, fontSize = 15.sp, color = c.texte, fontWeight = if (actif) FontWeight.Medium else FontWeight.Normal)
                }
            }
        }
    }
}

/** Page d'onglet : fond clair bordé. */
@Composable
fun XpPageOnglet(modifier: Modifier = Modifier, contenu: @Composable ColumnScope.() -> Unit) {
    val c = Xp.couleurs
    Column(
        modifier.fillMaxWidth().background(c.contenuFond).border(1.dp, c.bordGris).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = contenu,
    )
}
