package fr.cesi.covoiturage.ui.xp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Fond d'écran du « bureau », en pixel art (aplats, pas de dégradé) :
 * ciel en bandes, nuages en blocs, colline en escalier, vitre brisée laissant voir
 * un écran bleu d'erreur, et « 2001 – 2014 ». Entièrement dessiné, aucune image externe.
 */
@Composable
fun XpBureau(modifier: Modifier = Modifier, contenu: @Composable BoxScope.() -> Unit) {
    val nuit = Xp.couleurs.sombre
    val mesure = rememberTextMeasurer()
    Box(modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val px = min(w, h) / 90f // taille d'un « pixel » du dessin

            // Ciel : bandes de couleur unie, plus claires vers l'horizon
            val ciel = if (nuit) listOf(Color(0xFF07102A), Color(0xFF0C1A40), Color(0xFF13285A), Color(0xFF1C3670))
            else listOf(Color(0xFF1C5FD8), Color(0xFF2C72E6), Color(0xFF4A8BEE), Color(0xFF74A9F3))
            val horizon = h * 0.62f
            ciel.forEachIndexed { i, couleur ->
                drawRect(couleur, Offset(0f, horizon * i / ciel.size), Size(w, horizon / ciel.size + 1f))
            }

            // Nuages en blocs (ou étoiles la nuit)
            if (nuit) {
                listOf(0.08f to 0.06f, 0.3f to 0.14f, 0.55f to 0.05f, 0.78f to 0.18f, 0.92f to 0.09f, 0.18f to 0.32f, 0.68f to 0.3f)
                    .forEach { (x, y) -> drawRect(Color.White, Offset(w * x, h * y), Size(px, px)) }
            } else {
                nuage(w * 0.06f, h * 0.10f, px, 9)
                nuage(w * 0.62f, h * 0.06f, px, 12)
                nuage(w * 0.70f, h * 0.30f, px, 8)
                nuage(w * 0.10f, h * 0.42f, px, 7)
            }

            // Colline en escalier : colonnes de « pixels »
            val vert = if (nuit) listOf(Color(0xFF1F4A1A), Color(0xFF173A14), Color(0xFF112D0F))
            else listOf(Color(0xFF6CC93A), Color(0xFF4FAE28), Color(0xFF3A8F1D))
            val col = px * 2
            var x = 0f
            while (x < w) {
                val t = x / w
                val sommet = h * (0.60f - 0.06f * sin(t * PI.toFloat()) + 0.05f * t)
                val y = (sommet / px).toInt() * px
                drawRect(vert[0], Offset(x, y), Size(col + 1f, h - y))
                drawRect(vert[1], Offset(x, y + px * 6), Size(col + 1f, h - y))
                drawRect(vert[2], Offset(x, y + px * 22), Size(col + 1f, h - y))
                x += col
            }

            // Vitre brisée : trou en étoile avec l'écran bleu d'erreur derrière
            val centre = Offset(w * 0.56f, h * 0.40f)
            val r = min(w, h)
            val rayons = listOf(0.17f, 0.06f, 0.13f, 0.05f, 0.2f, 0.07f, 0.12f, 0.05f, 0.16f, 0.06f, 0.11f, 0.07f)
            val trou = Path().apply {
                rayons.forEachIndexed { i, ray ->
                    val a = i * 2 * PI.toFloat() / rayons.size + 0.3f
                    val p = Offset(centre.x + cos(a) * ray * r, centre.y + sin(a) * ray * r)
                    if (i == 0) moveTo(p.x, p.y) else lineTo(p.x, p.y)
                }
                close()
            }
            clipPath(trou) {
                drawRect(Color(0xFF0000AA), Offset(centre.x - r * 0.25f, centre.y - r * 0.25f), Size(r * 0.5f, r * 0.5f))
                val lignes = listOf(
                    "Une erreur fatale s'est produite.",
                    "*** ARRET : 0x0000002A",
                    "Appuyez sur une touche pour",
                    "redemarrer l'ordinateur.",
                )
                lignes.forEachIndexed { i, ligne ->
                    drawText(
                        mesure, ligne,
                        topLeft = Offset(centre.x - r * 0.2f, centre.y - r * 0.08f + i * r * 0.04f),
                        style = TextStyle(color = Color.White, fontSize = 9.sp, fontFamily = FontFamily.Monospace),
                    )
                }
            }
            fissures(centre, r, trou)

            // « 2001 – 2014 »
            val texte = mesure.measure(
                "2001 – 2014",
                TextStyle(
                    color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace,
                    shadow = Shadow(Color.Black, Offset(4f, 4f), 0f),
                ),
            )
            drawText(texte, topLeft = Offset((w - texte.size.width) / 2f, h * 0.80f))
        }
        contenu()
    }
}

/** Nuage en blocs : rangées de rectangles blancs. */
private fun DrawScope.nuage(x: Float, y: Float, px: Float, largeur: Int) {
    val blanc = Color(0xEEFFFFFF)
    val ombre = Color(0xFFD8E6FA)
    val bloc = px * 1.5f
    drawRect(blanc, Offset(x + bloc * 2, y), Size(bloc * (largeur - 4), bloc))
    drawRect(blanc, Offset(x, y + bloc), Size(bloc * largeur, bloc * 2))
    drawRect(ombre, Offset(x + bloc, y + bloc * 3), Size(bloc * (largeur - 2), bloc))
}

/** Fissures blanches qui rayonnent depuis le trou, avec quelques arcs entre elles. */
private fun DrawScope.fissures(centre: Offset, r: Float, trou: Path) {
    val blanc = Color(0xF0FFFFFF)
    val epaisseur = r / 260f
    val angles = listOf(-2.6f, -1.9f, -1.2f, -0.5f, 0.2f, 0.8f, 1.5f, 2.2f, 2.9f)
    val longueurs = listOf(0.55f, 0.7f, 0.45f, 0.8f, 0.6f, 0.75f, 0.5f, 0.65f, 0.4f)
    angles.forEachIndexed { i, a ->
        var p = Offset(centre.x + cos(a) * r * 0.08f, centre.y + sin(a) * r * 0.08f)
        val segments = 4
        for (s in 1..segments) {
            val dev = if (s % 2 == 0) 0.06f else -0.05f
            val dist = r * longueurs[i] * s / segments
            val q = Offset(centre.x + cos(a + dev) * dist, centre.y + sin(a + dev) * dist)
            drawLine(blanc, p, q, strokeWidth = epaisseur * (segments - s + 1), cap = StrokeCap.Square)
            p = q
        }
    }
    listOf(0.24f, 0.38f).forEach { anneau ->
        for (i in 0 until angles.size - 1 step 2) {
            val a1 = angles[i]
            val a2 = angles[i + 1]
            drawLine(
                blanc,
                Offset(centre.x + cos(a1) * r * anneau, centre.y + sin(a1) * r * anneau),
                Offset(centre.x + cos(a2) * r * (anneau + 0.03f), centre.y + sin(a2) * r * (anneau + 0.03f)),
                strokeWidth = epaisseur,
            )
        }
    }
    drawPath(trou, blanc, style = Stroke(epaisseur * 3))
}
