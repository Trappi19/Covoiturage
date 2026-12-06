package fr.cesi.covoiturage.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.components.DialogueServeur
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBarreAdresse
import fr.cesi.covoiturage.ui.xp.XpBarreDesTaches
import fr.cesi.covoiturage.ui.xp.XpBarreEtat
import fr.cesi.covoiturage.ui.xp.XpBarreMenus
import fr.cesi.covoiturage.ui.xp.XpBarreOutils
import fr.cesi.covoiturage.ui.xp.XpBoiteDialogue
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpBureau
import fr.cesi.covoiturage.ui.xp.XpCouleursIcone
import fr.cesi.covoiturage.ui.xp.XpEntree
import fr.cesi.covoiturage.ui.xp.XpEntreeMenu
import fr.cesi.covoiturage.ui.xp.XpFenetre
import fr.cesi.covoiturage.ui.xp.XpHoteBulles
import fr.cesi.covoiturage.ui.xp.XpIconeBureau
import fr.cesi.covoiturage.ui.xp.XpMenu
import fr.cesi.covoiturage.ui.xp.XpMenuDemarrer
import fr.cesi.covoiturage.ui.xp.XpOutil
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.ui.xp.XpTache
import fr.cesi.covoiturage.ui.xp.XpTypeIcone
import fr.cesi.covoiturage.util.initiales
import fr.cesi.covoiturage.viewmodel.AccueilViewModel
import fr.cesi.covoiturage.viewmodel.ProfilViewModel
import org.koin.compose.viewmodel.koinViewModel

enum class Onglet(val titre: String, val icone: ImageVector, val couleurs: List<Color>) {
    ACCUEIL("Accueil", Icons.Filled.Home, XpCouleursIcone.BLEU),
    PROFIL("Mon profil", Icons.Filled.Person, XpCouleursIcone.ORANGE),
}

/**
 * Écran principal façon bureau : une fenêtre Explorateur (réductible et agrandissable),
 * les icônes du bureau, la barre des tâches et le menu « démarrer ».
 */
@Composable
fun PrincipalScreen(
    messages: SnackbarHostState,
    versModifierProfil: () -> Unit,
    versVehicule: () -> Unit,
    vm: ProfilViewModel = koinViewModel(),
    accueilVm: AccueilViewModel = koinViewModel(),
) {
    var onglet by rememberSaveable { mutableIntStateOf(0) }
    var reduite by rememberSaveable { mutableStateOf(false) }
    var agrandie by rememberSaveable { mutableStateOf(true) }
    var menuOuvert by rememberSaveable { mutableStateOf(false) }
    var dialogueServeur by rememberSaveable { mutableStateOf(false) }
    var confirmerDeconnexion by rememberSaveable { mutableStateOf(false) }
    var aPropos by rememberSaveable { mutableStateOf(false) }
    val profil by vm.profil.collectAsStateWithLifecycle()
    val apiUrl by vm.apiUrl.collectAsStateWithLifecycle()
    val courant = Onglet.entries[onglet]

    fun ouvrir(o: Onglet) {
        onglet = o.ordinal
        reduite = false
    }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            XpBureau {
                // Icônes du bureau (visibles quand la fenêtre est réduite ou restaurée)
                Column(Modifier.statusBarsPadding().padding(8.dp)) {
                    XpIconeBureau("Accueil", Icons.Filled.Home, XpCouleursIcone.BLEU, { ouvrir(Onglet.ACCUEIL) })
                    XpIconeBureau("Mon profil", Icons.Filled.Person, XpCouleursIcone.ORANGE, { ouvrir(Onglet.PROFIL) })
                    XpIconeBureau("Mon véhicule", Icons.Filled.DirectionsCar, XpCouleursIcone.ROUGE, versVehicule)
                    XpIconeBureau("Serveur", Icons.Filled.Dns, XpCouleursIcone.GRIS, { dialogueServeur = true })
                }

                FenetreAnimee(visible = !reduite) {
                    val marge by animateDpAsState(if (agrandie) 0.dp else 12.dp, tween(220), label = "marge")
                    XpFenetre(
                        titre = "${courant.titre} — Covoiturage",
                        icone = courant.icone,
                        couleursIcone = courant.couleurs,
                        plein = agrandie,
                        onReduire = { reduite = true },
                        onAgrandir = { agrandie = !agrandie },
                        onFermer = { confirmerDeconnexion = true },
                        modifier = Modifier.fillMaxSize().then(if (agrandie) Modifier else Modifier.statusBarsPadding()).padding(marge),
                        enTete = {
                            XpBarreMenus(
                                listOf(
                                    XpMenu("Fichier", listOf(
                                        XpEntree("Actualiser", { accueilVm.rafraichir() }),
                                        XpEntree("Fermer la session", { confirmerDeconnexion = true }),
                                    )),
                                    XpMenu("Affichage", listOf(
                                        XpEntree("Accueil", { ouvrir(Onglet.ACCUEIL) }),
                                        XpEntree("Mon profil", { ouvrir(Onglet.PROFIL) }),
                                        XpEntree(if (agrandie) "Restaurer la fenêtre" else "Agrandir la fenêtre", { agrandie = !agrandie }),
                                    )),
                                    XpMenu("Outils", listOf(
                                        XpEntree("Modifier mon profil…", versModifierProfil),
                                        XpEntree("Mon véhicule…", versVehicule),
                                        XpEntree("Adresse du serveur…", { dialogueServeur = true }),
                                    )),
                                    XpMenu("?", listOf(XpEntree("À propos de Covoiturage", { aPropos = true }))),
                                ),
                            )
                            XpBarreOutils(
                                listOf(
                                    XpOutil("Précédente", Icons.AutoMirrored.Filled.ArrowBack, XpCouleursIcone.VERT, { ouvrir(Onglet.ACCUEIL) }, actif = courant != Onglet.ACCUEIL, rond = true),
                                    XpOutil("Actualiser", Icons.Filled.Refresh, XpCouleursIcone.VERT, { accueilVm.rafraichir() }),
                                    XpOutil("Véhicule", Icons.Filled.DirectionsCar, XpCouleursIcone.ROUGE, versVehicule),
                                    XpOutil("Serveur", Icons.Filled.Dns, XpCouleursIcone.GRIS, { dialogueServeur = true }),
                                ),
                            )
                            XpBarreAdresse("Covoiturage\\${courant.titre}", courant.icone, courant.couleurs)
                        },
                        barreBas = {
                            XpBarreEtat(
                                listOf(
                                    profil?.let { "Connecté : ${it.prenom} ${it.nom}" } ?: "Connexion…",
                                    apiUrl.removePrefix("http://").removePrefix("https://"),
                                ),
                            )
                        },
                    ) {
                        AnimatedContent(
                            targetState = courant,
                            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                            label = "onglet",
                        ) { o ->
                            when (o) {
                                Onglet.ACCUEIL -> AccueilScreen(
                                    versVehicule = versVehicule,
                                    versModifierProfil = versModifierProfil,
                                    versProfil = { ouvrir(Onglet.PROFIL) },
                                    onServeur = { dialogueServeur = true },
                                    vm = accueilVm,
                                )
                                Onglet.PROFIL -> ProfilScreen(
                                    versModifierProfil = versModifierProfil,
                                    versVehicule = versVehicule,
                                    onServeur = { dialogueServeur = true },
                                    onDeconnexion = { confirmerDeconnexion = true },
                                )
                            }
                        }
                    }
                }
            }
            XpHoteBulles(messages, Modifier.align(Alignment.BottomEnd))

            val p = profil
            XpMenuDemarrer(
                visible = menuOuvert,
                nomUtilisateur = p?.let { "${it.prenom} ${it.nom}" } ?: "Covoiturage",
                initiales = p?.let { initiales(it.prenom, it.nom) } ?: "",
                epingles = listOf(
                    XpEntreeMenu("Accueil", Icons.Filled.Home, XpCouleursIcone.BLEU, "Mes horaires et mon trajet") { ouvrir(Onglet.ACCUEIL) },
                    XpEntreeMenu("Mon profil", Icons.Filled.Person, XpCouleursIcone.ORANGE, "Poste, domicile, compte") { ouvrir(Onglet.PROFIL) },
                    XpEntreeMenu("Mon véhicule", Icons.Filled.DirectionsCar, XpCouleursIcone.ROUGE, p?.vehicule?.let { "${it.marque} ${it.modele}" } ?: "Ajouter un véhicule", versVehicule),
                ),
                raccourcis = listOf(
                    XpEntreeMenu("Mes horaires", Icons.Filled.Schedule, XpCouleursIcone.BLEU) { ouvrir(Onglet.ACCUEIL) },
                    XpEntreeMenu("Modifier mon profil", Icons.Filled.Edit, XpCouleursIcone.JAUNE, action = versModifierProfil),
                    XpEntreeMenu("Serveur", Icons.Filled.Dns, XpCouleursIcone.GRIS) { dialogueServeur = true },
                    XpEntreeMenu("Aide et support", Icons.Filled.Help, XpCouleursIcone.BLEU) { aPropos = true },
                ),
                tousLesProgrammes = listOf(
                    XpEntreeMenu("Accueil", Icons.Filled.Home, XpCouleursIcone.BLEU) { ouvrir(Onglet.ACCUEIL) },
                    XpEntreeMenu("Mon profil", Icons.Filled.Person, XpCouleursIcone.ORANGE) { ouvrir(Onglet.PROFIL) },
                    XpEntreeMenu("Modifier mon profil", Icons.Filled.Edit, XpCouleursIcone.JAUNE, action = versModifierProfil),
                    XpEntreeMenu("Mon véhicule", Icons.Filled.DirectionsCar, XpCouleursIcone.ROUGE, action = versVehicule),
                    XpEntreeMenu("Serveur", Icons.Filled.Dns, XpCouleursIcone.GRIS) { dialogueServeur = true },
                    XpEntreeMenu("À propos", Icons.Filled.Info, XpCouleursIcone.BLEU) { aPropos = true },
                ),
                onFermerSession = { confirmerDeconnexion = true },
                onFermer = { menuOuvert = false },
            )
        }
        XpBarreDesTaches(
            taches = Onglet.entries.map { XpTache(it.titre, it.icone, it.couleurs) },
            tacheActive = if (reduite) null else onglet,
            onTache = { i ->
                menuOuvert = false
                // Comme sur un vrai bureau : toucher la tâche active réduit la fenêtre
                if (i == onglet && !reduite) reduite = true else ouvrir(Onglet.entries[i])
            },
            menuOuvert = menuOuvert,
            onDemarrer = { menuOuvert = !menuOuvert },
        )
    }

    if (dialogueServeur) DialogueServeur(onFermer = { dialogueServeur = false })
    if (confirmerDeconnexion) {
        XpBoiteDialogue(
            titre = "Fermer la session",
            onFermer = { confirmerDeconnexion = false },
            icone = XpTypeIcone.QUESTION,
            message = "Voulez-vous vraiment fermer votre session ?",
            boutons = {
                XpBouton("Fermer la session", { confirmerDeconnexion = false; vm.deconnecter() }, style = XpStyleBouton.DEFAUT)
                XpBouton("Annuler", { confirmerDeconnexion = false })
            },
        )
    }
    if (aPropos) {
        XpBoiteDialogue(
            titre = "À propos de Covoiturage",
            onFermer = { aPropos = false },
            icone = XpTypeIcone.INFO,
            boutons = { XpBouton("OK", { aPropos = false }, style = XpStyleBouton.DEFAUT) },
        ) {
            Text("Covoiturage — Édition Entreprise", fontSize = 16.sp, color = Xp.couleurs.texte)
            Text("Version 0.1", fontSize = 14.sp, color = Xp.couleurs.texteSecondaire)
            Text("Partagez vos trajets domicile – travail avec vos collègues.", fontSize = 14.sp, color = Xp.couleurs.texte)
            Text("Projet CESI — application Kotlin Multiplatform.", fontSize = 14.sp, color = Xp.couleurs.texteSecondaire)
        }
    }
}

/** Fenêtre qui se réduit vers la barre des tâches (et en ressort) avec une animation. */
@Composable
private fun FenetreAnimee(visible: Boolean, contenu: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn(tween(240, easing = FastOutSlowInEasing), initialScale = 0.4f, transformOrigin = TransformOrigin(0.35f, 1f)) + fadeIn(tween(200)),
        exit = scaleOut(tween(220, easing = FastOutSlowInEasing), targetScale = 0.4f, transformOrigin = TransformOrigin(0.35f, 1f)) + fadeOut(tween(200)),
    ) { contenu() }
}
