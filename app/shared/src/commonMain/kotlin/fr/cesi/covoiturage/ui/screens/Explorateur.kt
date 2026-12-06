package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpVolet

/**
 * Mise en page de l'Explorateur : volet bleu des tâches + contenu blanc.
 * Écran large : volet à gauche ; écran étroit (téléphone) : volet au-dessus du contenu.
 * [volet] reçoit `large` pour adapter les panneaux ouverts par défaut.
 */
@Composable
fun MiseEnPageExplorateur(
    modifier: Modifier = Modifier,
    volet: @Composable ColumnScope.(large: Boolean) -> Unit,
    contenu: @Composable ColumnScope.() -> Unit,
) {
    val c = Xp.couleurs
    BoxWithConstraints(modifier.fillMaxSize()) {
        val large = maxWidth >= 600.dp
        if (large) {
            Row(Modifier.fillMaxSize()) {
                XpVolet(Modifier.width(260.dp).fillMaxHeight().verticalScroll(rememberScrollState())) { volet(true) }
                Column(
                    Modifier.weight(1f).fillMaxHeight().background(c.contenuFond).verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    content = contenu,
                )
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                XpVolet(Modifier.fillMaxWidth()) { volet(false) }
                Column(
                    Modifier.fillMaxWidth().background(c.contenuFond).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    content = contenu,
                )
            }
        }
    }
}
