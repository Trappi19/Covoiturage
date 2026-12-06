package fr.cesi.covoiturage.ui.xp

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Style « pixel » : aucun dégradé, des aplats de couleur, des angles droits,
 * des reliefs dessinés en traits nets et des ombres sans flou.
 */

/** Couleur unique (aplat) tirée d'une palette prévue à l'origine pour un dégradé. */
fun aplat(couleurs: List<Color>): Color = couleurs[couleurs.size / 2]

/**
 * Relief façon pixel : trait clair en haut et à gauche, trait sombre en bas et à droite
 * (inversé quand le bouton est enfoncé).
 */
fun Modifier.biseau(
    enfonce: Boolean = false,
    clair: Color = Color(0xCCFFFFFF),
    sombre: Color = Color(0x88000000),
    epaisseur: Dp = 2.dp,
): Modifier = drawWithContent {
    drawContent()
    val e = epaisseur.toPx()
    val haut = if (enfonce) sombre else clair
    val bas = if (enfonce) clair else sombre
    drawRect(haut, Offset.Zero, Size(size.width, e))
    drawRect(haut, Offset.Zero, Size(e, size.height))
    drawRect(bas, Offset(0f, size.height - e), Size(size.width, e))
    drawRect(bas, Offset(size.width - e, 0f), Size(e, size.height))
}

/** Ombre portée nette (décalée, sans flou), dessinée derrière l'élément. */
fun Modifier.ombreDure(decalage: Dp = 4.dp, couleur: Color = Color(0x66000000)): Modifier = drawBehind {
    val d = decalage.toPx()
    drawRect(couleur, Offset(d, d), size)
}
