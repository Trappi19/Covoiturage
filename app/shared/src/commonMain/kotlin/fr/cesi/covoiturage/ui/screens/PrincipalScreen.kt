package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.components.DialogueServeur
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpBoiteDialogue
import fr.cesi.covoiturage.ui.xp.XpBarreDesTaches
import fr.cesi.covoiturage.ui.xp.XpEntreeMenu
import fr.cesi.covoiturage.ui.xp.XpFenetre
import fr.cesi.covoiturage.ui.xp.XpHoteBulles
import fr.cesi.covoiturage.ui.xp.XpMenuDemarrer
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.ui.xp.XpTache
import fr.cesi.covoiturage.ui.xp.XpTypeIcone
import fr.cesi.covoiturage.util.initiales
import fr.cesi.covoiturage.viewmodel.ProfilViewModel
import org.koin.compose.viewmodel.koinViewModel

private enum class Onglet(val titre: String, val icone: ImageVector) {
    ACCUEIL("Accueil", Icons.Filled.Home),
    PROFIL("Profil", Icons.Filled.Person),
}

/** Écran principal : fenêtre agrandie + barre des tâches (un onglet = une tâche) + menu « démarrer ». */
@Composable
fun PrincipalScreen(
    messages: SnackbarHostState,
    versModifierProfil: () -> Unit,
    versVehicule: () -> Unit,
    vm: ProfilViewModel = koinViewModel(),
) {
    var onglet by rememberSaveable { mutableIntStateOf(0) }
    var menuOuvert by rememberSaveable { mutableStateOf(false) }
    var dialogueServeur by rememberSaveable { mutableStateOf(false) }
    var confirmerDeconnexion by rememberSaveable { mutableStateOf(false) }
    val profil by vm.profil.collectAsStateWithLifecycle()
    val courant = Onglet.entries[onglet]

    Box(Modifier.fillMaxSize()) {
        XpFenetre(
            titre = "${courant.titre} — Covoiturage",
            icone = courant.icone,
            barreBas = {
                XpBarreDesTaches(
                    taches = Onglet.entries.map { XpTache(it.titre, it.icone) },
                    selection = onglet,
                    onSelection = { onglet = it },
                    onDemarrer = { menuOuvert = !menuOuvert },
                )
            },
        ) {
            when (courant) {
                Onglet.ACCUEIL -> AccueilScreen(versVehicule = versVehicule, versProfil = { onglet = Onglet.PROFIL.ordinal })
                Onglet.PROFIL -> ProfilScreen(versModifierProfil, versVehicule, onServeur = { dialogueServeur = true }, onDeconnexion = { confirmerDeconnexion = true })
            }
        }
        XpHoteBulles(messages, Modifier.align(Alignment.BottomEnd))
    }

    if (menuOuvert) {
        val p = profil
        XpMenuDemarrer(
            nomUtilisateur = p?.let { "${it.prenom} ${it.nom}" } ?: "Covoiturage",
            initiales = p?.let { initiales(it.prenom, it.nom) } ?: "",
            raccourcis = listOf(
                XpEntreeMenu("Accueil", Icons.Filled.Home, "Mes horaires") { onglet = Onglet.ACCUEIL.ordinal },
                XpEntreeMenu("Mon profil", Icons.Filled.Person, "Poste, domicile") { onglet = Onglet.PROFIL.ordinal },
                XpEntreeMenu("Mon véhicule", Icons.Filled.DirectionsCar, if (p?.vehicule == null) "Ajouter" else "Gérer", versVehicule),
            ),
            reglages = listOf(
                XpEntreeMenu("Modifier mon profil", Icons.Filled.Edit, action = versModifierProfil),
                XpEntreeMenu("Serveur", Icons.Filled.Dns, "Adresse de l'API") { dialogueServeur = true },
            ),
            onDeconnexion = { confirmerDeconnexion = true },
            onFermer = { menuOuvert = false },
        )
    }
    if (dialogueServeur) DialogueServeur(onFermer = { dialogueServeur = false })
    if (confirmerDeconnexion) {
        XpBoiteDialogue(
            titre = "Fermeture de session",
            onFermer = { confirmerDeconnexion = false },
            icone = XpTypeIcone.QUESTION,
            message = "Voulez-vous vraiment vous déconnecter ?",
            boutons = {
                XpBouton("Se déconnecter", { confirmerDeconnexion = false; vm.deconnecter() }, style = XpStyleBouton.DEFAUT)
                XpBouton("Annuler", { confirmerDeconnexion = false })
            },
        )
    }
}
