package fr.cesi.covoiturage.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.UiState
import fr.cesi.covoiturage.ui.components.BandeauErreur
import fr.cesi.covoiturage.ui.components.ChampTexte
import fr.cesi.covoiturage.ui.components.EtatChargement
import fr.cesi.covoiturage.ui.components.EtatErreur
import fr.cesi.covoiturage.ui.components.SectionAdresse
import fr.cesi.covoiturage.ui.components.SelecteurPoste
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBoiteDialogue
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpCouleursIcone
import fr.cesi.covoiturage.ui.xp.XpFenetre
import fr.cesi.covoiturage.ui.xp.XpIconeCouleur
import fr.cesi.covoiturage.ui.xp.XpOnglets
import fr.cesi.covoiturage.ui.xp.XpPageOnglet
import fr.cesi.covoiturage.ui.xp.XpSeparateur
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.ui.xp.XpTypeIcone
import fr.cesi.covoiturage.viewmodel.ModifierProfilViewModel
import org.koin.compose.viewmodel.koinViewModel

private val ONGLETS_PROFIL = listOf("Général", "Domicile", "Poste")

private const val AIDE_PROFIL =
    "Général : votre nom et votre téléphone sont visibles par vos collègues.\n\n" +
        "Domicile : sert à calculer la distance avec vos collègues. Utilisez le GPS, ou saisissez l'adresse puis « Localiser ».\n\n" +
        "Poste : détermine vos horaires. Impossible d'en changer s'il vous reste des trajets ou des réservations à venir."

/** Propriétés du compte : boîte à onglets Général / Domicile / Poste. */
@Composable
fun ModifierProfilScreen(
    retour: (message: String?) -> Unit,
    vm: ModifierProfilViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    val adresse by vm.adresse.etat.collectAsStateWithLifecycle()
    var onglet by rememberSaveable { mutableIntStateOf(0) }
    var aide by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(etat.enregistre) { if (etat.enregistre) retour("Profil mis à jour") }

    // Onglets contenant une erreur : marqués d'une croix rouge ; on y bascule après « OK »
    val enErreur = buildSet {
        if (listOf("prenom", "nom", "telephone").any { etat.erreurChamp(it) != null }) add(0)
        if (adresse.erreur != null) add(1)
        if (etat.erreurChamp("posteId") != null) add(2)
    }
    LaunchedEffect(enErreur) { if (enErreur.isNotEmpty() && onglet !in enErreur) onglet = enErreur.min() }

    XpFenetre(
        titre = "Propriétés de ${etat.prenom} ${etat.nom}".trim(),
        icone = Icons.Filled.Person,
        couleursIcone = XpCouleursIcone.ORANGE,
        onAide = { aide = true },
        onFermer = { retour(null) },
        barreBas = { BarreOkAnnuler("OK", etat.chargement, !adresse.enCours, vm::enregistrer) { retour(null) } },
    ) {
        Column(Modifier.fillMaxSize().padding(10.dp)) {
            etat.erreur?.let { BandeauErreur(it, Modifier.padding(bottom = 8.dp)) }
            XpOnglets(ONGLETS_PROFIL, onglet, { onglet = it }, enErreur = enErreur)
            AnimatedContent(
                targetState = onglet,
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                modifier = Modifier.weight(1f),
                label = "onglet",
            ) { page ->
                XpPageOnglet(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    when (page) {
                        0 -> {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
                                XpIconeCouleur(Icons.Filled.Person, XpCouleursIcone.ORANGE, Modifier.size(48.dp))
                                Text(
                                    "${etat.prenom} ${etat.nom}", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                                    color = Xp.couleurs.texte, modifier = Modifier.padding(start = 12.dp),
                                )
                            }
                            XpSeparateur()
                            ChampTexte(etat.prenom, vm::prenom, "Prénom :", erreur = etat.erreurChamp("prenom"), icone = Icons.Filled.Person,
                                majuscules = KeyboardCapitalization.Words)
                            ChampTexte(etat.nom, vm::nom, "Nom :", erreur = etat.erreurChamp("nom"), icone = Icons.Filled.Badge,
                                majuscules = KeyboardCapitalization.Words)
                            ChampTexte(etat.telephone, vm::telephone, "Téléphone (facultatif) :", erreur = etat.erreurChamp("telephone"),
                                icone = Icons.Filled.Phone, clavier = KeyboardType.Phone)
                        }
                        1 -> SectionAdresse(adresse, vm.adresse::modifierTexte, vm.adresse::utiliserGps, vm.adresse::localiserAdresse, etat.entreprise)
                        else -> {
                            Text(
                                "Changer de poste n'est possible que sans trajet ni réservation à venir.",
                                fontSize = 13.sp, color = Xp.couleurs.texteSecondaire,
                            )
                            when (val postes = etat.postes) {
                                UiState.Chargement -> EtatChargement()
                                is UiState.Erreur -> EtatErreur(postes.message, vm::chargerPostes)
                                is UiState.Succes -> SelecteurPoste(postes.data, etat.posteId, vm::poste)
                            }
                        }
                    }
                }
            }
        }
    }

    if (aide) {
        XpBoiteDialogue(
            titre = "Aide",
            onFermer = { aide = false },
            icone = XpTypeIcone.INFO,
            message = AIDE_PROFIL,
            boutons = { XpBouton("OK", { aide = false }, style = XpStyleBouton.DEFAUT) },
        )
    }
}

/** Pied de boîte de propriétés : bouton principal + « Annuler », alignés à droite. */
@Composable
fun BarreOkAnnuler(texte: String, chargement: Boolean, actif: Boolean, onOk: () -> Unit, onAnnuler: () -> Unit) {
    Column(Modifier.fillMaxWidth().imePadding().navigationBarsPadding()) {
        XpSeparateur()
        Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)) {
            XpBouton(texte, onOk, Modifier.weight(1f), enabled = actif, style = XpStyleBouton.DEFAUT, chargement = chargement)
            XpBouton("Annuler", onAnnuler, Modifier.weight(1f), enabled = !chargement)
        }
    }
}
