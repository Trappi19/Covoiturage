package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.components.BandeauErreur
import fr.cesi.covoiturage.ui.components.BoutonChargement
import fr.cesi.covoiturage.ui.components.FormulaireVehicule
import fr.cesi.covoiturage.viewmodel.VehiculeViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehiculeScreen(
    retour: (message: String?) -> Unit,
    vm: VehiculeViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    var confirmerSuppression by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(etat.termine) { etat.termine?.let { retour(it) } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (etat.existant) "Mon véhicule" else "Ajouter un véhicule") },
                navigationIcon = { IconButton(onClick = { retour(null) }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour") } },
                actions = {
                    if (etat.existant) IconButton(onClick = { confirmerSuppression = true }, enabled = !etat.chargement) {
                        Icon(Icons.Filled.Delete, contentDescription = "Supprimer le véhicule")
                    }
                },
            )
        },
        bottomBar = { BoutonChargement("Enregistrer", etat.chargement, vm::enregistrer, Modifier.imePadding().padding(16.dp)) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            etat.erreur?.let { BandeauErreur(it) }
            Text(
                "Un seul véhicule par salarié. Il vous permet de proposer des trajets à vos collègues.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FormulaireVehicule(etat.form, vm::modifier, etat::erreurChamp)
        }
    }

    if (confirmerSuppression) {
        AlertDialog(
            onDismissRequest = { confirmerSuppression = false },
            title = { Text("Supprimer le véhicule ?") },
            text = { Text("Vous ne pourrez plus proposer de trajets. Vos trajets passés sont conservés.") },
            confirmButton = { TextButton(onClick = { confirmerSuppression = false; vm.supprimer() }) { Text("Supprimer") } },
            dismissButton = { TextButton(onClick = { confirmerSuppression = false }) { Text("Annuler") } },
        )
    }
}
