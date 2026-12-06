package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.components.BandeauErreur
import fr.cesi.covoiturage.ui.components.FormulaireVehicule
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBoiteDialogue
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpFenetre
import fr.cesi.covoiturage.ui.xp.XpGroupe
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.ui.xp.XpTypeIcone
import fr.cesi.covoiturage.viewmodel.VehiculeViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun VehiculeScreen(
    retour: (message: String?) -> Unit,
    vm: VehiculeViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    var confirmerSuppression by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(etat.termine) { etat.termine?.let { retour(it) } }

    XpFenetre(
        titre = if (etat.existant) "Propriétés du véhicule" else "Ajouter un véhicule",
        icone = Icons.Filled.DirectionsCar,
        onFermer = { retour(null) },
        barreBas = { BarreOkAnnuler("Enregistrer", etat.chargement, true, vm::enregistrer) { retour(null) } },
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            etat.erreur?.let { BandeauErreur(it) }
            Text(
                "Un seul véhicule par salarié. Il vous permet de proposer des trajets à vos collègues.",
                fontSize = 14.sp, color = Xp.couleurs.texteSecondaire,
            )
            XpGroupe("Caractéristiques", icone = Icons.Filled.DirectionsCar) {
                FormulaireVehicule(etat.form, vm::modifier, etat::erreurChamp)
            }
            if (etat.existant) {
                XpBouton("Supprimer ce véhicule…", { confirmerSuppression = true }, Modifier.fillMaxWidth(), enabled = !etat.chargement, icone = Icons.Filled.Delete)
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
}
