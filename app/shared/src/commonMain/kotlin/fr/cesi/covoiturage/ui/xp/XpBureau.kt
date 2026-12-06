package fr.cesi.covoiturage.ui.xp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

/**
 * Fond d'écran du « bureau » : ciel dégradé, nuages et collines vertes,
 * entièrement dessiné (aucune image externe). Version nocturne en mode sombre.
 */
@Composable
fun XpBureau(modifier: Modifier = Modifier, contenu: @Composable BoxScope.() -> Unit) {
    val nuit = Xp.couleurs.sombre
    Box(modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Ciel
            drawRect(
                Brush.verticalGradient(
                    if (nuit) listOf(Color(0xFF050B1E), Color(0xFF13254D), Color(0xFF2B4A7A))
                    else listOf(Color(0xFF1F63D3), Color(0xFF4F93E8), Color(0xFFA9D0F5)),
                    endY = h * 0.75f,
                ),
            )
            // Nuages (ou étoiles la nuit)
            if (nuit) {
                val etoiles = listOf(0.1f to 0.08f, 0.3f to 0.15f, 0.55f to 0.06f, 0.75f to 0.2f, 0.9f to 0.1f, 0.2f to 0.3f, 0.65f to 0.33f, 0.45f to 0.24f)
                etoiles.forEach { (x, y) -> drawCircle(Color.White.copy(alpha = 0.8f), radius = w * 0.004f, center = Offset(w * x, h * y)) }
            } else {
                fun nuage(cx: Float, cy: Float, r: Float) {
                    val blanc = Color.White.copy(alpha = 0.55f)
                    drawOval(blanc, Offset(cx - r * 1.6f, cy - r * 0.45f), Size(r * 3.2f, r * 0.9f))
                    drawOval(blanc, Offset(cx - r * 0.8f, cy - r * 0.85f), Size(r * 1.7f, r * 1.0f))
                }
                nuage(w * 0.25f, h * 0.14f, w * 0.09f)
                nuage(w * 0.72f, h * 0.24f, w * 0.12f)
                nuage(w * 0.45f, h * 0.36f, w * 0.07f)
            }
            // Colline arrière
            val arriere = Path().apply {
                moveTo(0f, h * 0.62f)
                cubicTo(w * 0.3f, h * 0.52f, w * 0.65f, h * 0.58f, w, h * 0.66f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(
                arriere,
                Brush.verticalGradient(
                    if (nuit) listOf(Color(0xFF1B3A1E), Color(0xFF0E2311)) else listOf(Color(0xFF6CC24A), Color(0xFF3E8E2A)),
                    startY = h * 0.52f, endY = h,
                ),
            )
            // Colline avant
            val avant = Path().apply {
                moveTo(0f, h * 0.78f)
                cubicTo(w * 0.25f, h * 0.66f, w * 0.6f, h * 0.70f, w, h * 0.80f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(
                avant,
                Brush.verticalGradient(
                    if (nuit) listOf(Color(0xFF26502A), Color(0xFF102A13)) else listOf(Color(0xFF8AD65A), Color(0xFF4FA535), Color(0xFF2E7A22)),
                    startY = h * 0.66f, endY = h,
                ),
            )
        }
        contenu()
    }
}
