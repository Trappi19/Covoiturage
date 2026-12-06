package fr.cesi.covoiturage.ui.xp

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import covoiturage.app.shared.generated.resources.Res
import covoiturage.app.shared.generated.resources.fond_bureau
import org.jetbrains.compose.resources.painterResource

/**
 * Fond d'écran du « bureau » (composeResources/drawable/fond_bureau.webp),
 * recadré pour remplir l'écran. Légèrement assombri en mode sombre.
 */
@Composable
fun XpBureau(modifier: Modifier = Modifier, contenu: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize().background(Color(0xFF3A6EA5))) {
        Image(
            painter = painterResource(Res.drawable.fond_bureau),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize(),
        )
        if (Xp.couleurs.sombre) Box(Modifier.fillMaxSize().background(Color(0x66000000)))
        contenu()
    }
}
