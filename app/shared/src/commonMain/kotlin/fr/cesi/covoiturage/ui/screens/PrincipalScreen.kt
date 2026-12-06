package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector

private enum class Onglet(val titre: String, val icone: ImageVector, val iconeSelection: ImageVector) {
    ACCUEIL("Accueil", Icons.Outlined.Home, Icons.Filled.Home),
    PROFIL("Profil", Icons.Outlined.Person, Icons.Filled.Person),
}

/** Écran principal avec la barre de navigation du bas. */
@Composable
fun PrincipalScreen(
    messages: SnackbarHostState,
    versModifierProfil: () -> Unit,
    versVehicule: () -> Unit,
) {
    var onglet by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        snackbarHost = { SnackbarHost(messages) },
        bottomBar = {
            NavigationBar {
                Onglet.entries.forEachIndexed { index, o ->
                    NavigationBarItem(
                        selected = onglet == index,
                        onClick = { onglet = index },
                        icon = { Icon(if (onglet == index) o.iconeSelection else o.icone, contentDescription = null) },
                        label = { Text(o.titre) },
                    )
                }
            }
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (Onglet.entries[onglet]) {
            Onglet.ACCUEIL -> AccueilScreen(versVehicule = versVehicule, versProfil = { onglet = Onglet.PROFIL.ordinal }, modifier = modifier)
            Onglet.PROFIL -> ProfilScreen(versModifierProfil, versVehicule, modifier)
        }
    }
}
