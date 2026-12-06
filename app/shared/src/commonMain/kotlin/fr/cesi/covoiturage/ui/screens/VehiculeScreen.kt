package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.components.BandeauErreur
import fr.cesi.covoiturage.ui.components.FormulaireVehicule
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
import fr.cesi.covoiturage.viewmodel.VehiculeViewModel
import org.koin.compose.viewmodel.koinViewModel

private const val AIDE_VEHICULE =
    "Un seul véhicule par salarié : il vous permet de proposer des trajets.\n\n" +
        "Le nombre de places inclut le conducteur.\n\n" +
        "Le véhicule ne peut pas être supprimé tant que des trajets à venir l'utilisent."

/** Propriétés du véhicule : boîte à onglet « Général », boutons OK / Annuler. */
@Composable
fun VehiculeScreen(
    retour: (message: String?) -> Unit,
    vm: VehiculeViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    var confirmerSuppression by rememberSaveable { mutableStateOf(false) }
    var aide by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(etat.termine) { etat.termine?.let { retour(it) } }

    XpFenetre(
        titre = if (etat.existant) "Propriétés du véhicule" else "Ajouter un véhicule",
        icone = Icons.Filled.DirectionsCar,
        couleursIcone = XpCouleursIcone.ROUGE,
        onAide = { aide = true },
        onFermer = { retour(null) },
        barreBas = { BarreOkAnnuler("OK", etat.chargement, true, vm::enregistrer) { retour(null) } },
    ) {
        Column(Modifier.fillMaxSize().padding(10.dp)) {
            etat.erreur?.let { BandeauErreur(it, Modifier.padding(bottom = 8.dp)) }
            XpOnglets(listOf("Général"), 0, {})
            XpPageOnglet(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
                    XpIconeCouleur(Icons.Filled.DirectionsCar, XpCouleursIcone.ROUGE, Modifier.size(48.dp))
                    Column(Modifier.padding(start = 12.dp)) {
                        Text(
                            listOf(etat.form.marque, etat.form.modele).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Nouveau véhicule" },
                            fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Xp.couleurs.texte,
                        )
                        Text("Un seul véhicule par salarié", fontSize = 13.sp, color = Xp.couleurs.texteSecondaire)
                    }
                }
                XpSeparateur()
                FormulaireVehicule(etat.form, vm::modifier, etat::erreurChamp)
                if (etat.existant) {
                    XpSeparateur()
                    XpBouton(
                        "Supprimer ce véhicule…", { confirmerSuppression = true }, Modifier.fillMaxWidth(),
                        enabled = !etat.chargement, icone = Icons.Filled.Delete,
                    )
                }
            }
        }
    }

    if (confirmerSuppression) {
        XpBoiteDialogue(
            titre = "Confirmer la suppression",
            onFermer = { confirmerSuppression = false },
            icone = XpTypeIcone.AVERTISSEMENT,
            message = "Voulez-vous vraiment supprimer ce véhicule ? Vous ne pourrez plus proposer de trajets. Vos trajets passés sont conservés.",
            boutons = {
                XpBouton("Oui", { confirmerSuppression = false; vm.supprimer() }, style = XpStyleBouton.DEFAUT)
                XpBouton("Non", { confirmerSuppression = false })
            },
        )
    }
    if (aide) {
        XpBoiteDialogue(
            titre = "Aide",
            onFermer = { aide = false },
            icone = XpTypeIcone.INFO,
            message = AIDE_VEHICULE,
            boutons = { XpBouton("OK", { aide = false }, style = XpStyleBouton.DEFAUT) },
        )
    }
}
