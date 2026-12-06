package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.regles.Regles
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBoiteDialogue
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpCouleursIcone
import fr.cesi.covoiturage.ui.xp.XpDetail
import fr.cesi.covoiturage.ui.xp.XpFenetre
import fr.cesi.covoiturage.ui.xp.XpHoteBulles
import fr.cesi.covoiturage.ui.xp.XpLienTache
import fr.cesi.covoiturage.ui.xp.XpOptionRadio
import fr.cesi.covoiturage.ui.xp.XpPanneau
import fr.cesi.covoiturage.ui.xp.XpSectionTitre
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.ui.xp.XpTuile
import fr.cesi.covoiturage.ui.xp.XpTypeIcone
import fr.cesi.covoiturage.viewmodel.MesVehiculesViewModel
import org.koin.compose.viewmodel.koinViewModel

/** « Mes véhicules » : liste, choix du véhicule affiché sur le profil, ajout et modification. */
@Composable
fun MesVehiculesScreen(
    messages: SnackbarHostState,
    retour: () -> Unit,
    versAjouter: () -> Unit,
    versModifier: (Int) -> Unit,
    vm: MesVehiculesViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    var aide by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(etat.erreur) { etat.erreur?.let { messages.showSnackbar(it); vm.erreurAffichee() } }

    val c = Xp.couleurs
    val vehicules = etat.vehicules
    val peutAjouter = vehicules.size < Regles.VEHICULES_MAX
    Box(Modifier.fillMaxSize()) {
        XpFenetre(
            titre = "Mes véhicules",
            icone = Icons.Filled.DirectionsCar,
            couleursIcone = XpCouleursIcone.ROUGE,
            onAide = { aide = true },
            onFermer = retour,
        ) {
            MiseEnPageExplorateur(
                volet = { large ->
                    XpPanneau("Tâches des véhicules", special = true) {
                        if (peutAjouter) XpLienTache("Ajouter un véhicule", Icons.Filled.Add, XpCouleursIcone.VERT, versAjouter)
                        else Text("Limite de ${Regles.VEHICULES_MAX} véhicules atteinte", fontSize = 14.sp, color = c.texte)
                    }
                    XpPanneau("Détails", ouvertParDefaut = large) {
                        XpDetail(
                            "${vehicules.size} véhicule(s) sur ${Regles.VEHICULES_MAX}",
                            listOf(vehicules.firstOrNull { it.principal }?.let { "Affiché : ${it.marque} ${it.modele}" } ?: "Aucun véhicule affiché"),
                        )
                    }
                },
            ) {
                if (vehicules.isEmpty()) {
                    XpSectionTitre("Aucun véhicule")
                    XpTuile(
                        "Ajouter un véhicule", Icons.Filled.Add, XpCouleursIcone.VERT,
                        lignes = listOf("Nécessaire pour proposer des trajets"), onClick = versAjouter,
                    )
                } else {
                    XpSectionTitre("Véhicule affiché sur mon profil")
                    vehicules.forEach { v ->
                        XpOptionRadio(
                            selectionne = v.principal,
                            onClick = { vm.afficher(v.id) },
                            titre = "${v.marque} ${v.modele}",
                            detail = if (etat.enCours == v.id) "Enregistrement…" else "${v.couleur} · ${v.immatriculation}",
                        )
                    }

                    XpSectionTitre("Mes véhicules (${vehicules.size}/${Regles.VEHICULES_MAX})")
                    vehicules.forEach { v ->
                        XpTuile(
                            "${v.marque} ${v.modele}", Icons.Filled.DirectionsCar,
                            if (v.principal) XpCouleursIcone.ROUGE else XpCouleursIcone.BLEU,
                            lignes = listOfNotNull(
                                "${v.couleur} · ${v.immatriculation}",
                                "${v.nbPlaces - 1} place(s) à proposer",
                                if (v.principal) "Affiché sur le profil" else null,
                            ),
                            onClick = { versModifier(v.id) },
                        )
                    }
                    if (peutAjouter) XpBouton(
                        "Ajouter un véhicule…", versAjouter, Modifier.padding(top = 8.dp),
                        icone = Icons.Filled.Add,
                    )
                }
            }
        }
        XpHoteBulles(messages, Modifier.align(Alignment.BottomEnd))
    }

    if (aide) {
        XpBoiteDialogue(
            titre = "Aide",
            onFermer = { aide = false },
            icone = XpTypeIcone.INFO,
            message = "Vous pouvez enregistrer jusqu'à ${Regles.VEHICULES_MAX} véhicules.\n\n" +
                "Le véhicule coché est celui affiché sur votre profil et utilisé par défaut pour proposer un trajet.\n\n" +
                "Touchez un véhicule pour le modifier ou le supprimer.",
            boutons = { XpBouton("OK", { aide = false }, style = XpStyleBouton.DEFAUT) },
        )
    }
}
