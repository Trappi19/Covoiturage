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
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.UiState
import fr.cesi.covoiturage.ui.components.BandeauErreur
import fr.cesi.covoiturage.ui.components.BoutonChargement
import fr.cesi.covoiturage.ui.components.ChampTexte
import fr.cesi.covoiturage.ui.components.EtatChargement
import fr.cesi.covoiturage.ui.components.EtatErreur
import fr.cesi.covoiturage.ui.components.SectionAdresse
import fr.cesi.covoiturage.ui.components.SelecteurPoste
import fr.cesi.covoiturage.viewmodel.ModifierProfilViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModifierProfilScreen(
    retour: (message: String?) -> Unit,
    vm: ModifierProfilViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    val adresse by vm.adresse.etat.collectAsStateWithLifecycle()
    LaunchedEffect(etat.enregistre) { if (etat.enregistre) retour("Profil mis à jour") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Modifier mon profil") },
                navigationIcon = { IconButton(onClick = { retour(null) }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour") } },
            )
        },
        bottomBar = {
            BoutonChargement("Enregistrer", etat.chargement, vm::enregistrer, Modifier.imePadding().padding(16.dp), enabled = !adresse.enCours)
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            etat.erreur?.let { BandeauErreur(it, Modifier.padding(bottom = 12.dp)) }
            ChampTexte(etat.prenom, vm::prenom, "Prénom", erreur = etat.erreurChamp("prenom"), icone = Icons.Filled.Person,
                majuscules = KeyboardCapitalization.Words)
            ChampTexte(etat.nom, vm::nom, "Nom", erreur = etat.erreurChamp("nom"), icone = Icons.Filled.Badge,
                majuscules = KeyboardCapitalization.Words)
            ChampTexte(etat.telephone, vm::telephone, "Téléphone (facultatif)", erreur = etat.erreurChamp("telephone"),
                icone = Icons.Filled.Phone, clavier = KeyboardType.Phone)

            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            Text("Domicile", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 8.dp))
            SectionAdresse(adresse, vm.adresse::modifierTexte, vm.adresse::utiliserGps, vm.adresse::localiserAdresse, etat.entreprise)

            HorizontalDivider(Modifier.padding(vertical = 12.dp))
            Text("Poste", style = MaterialTheme.typography.titleMedium)
            Text(
                "Changer de poste n'est possible que sans trajet ni réservation à venir.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            when (val postes = etat.postes) {
                UiState.Chargement -> EtatChargement(Modifier.padding(top = 24.dp))
                is UiState.Erreur -> EtatErreur(postes.message, vm::chargerPostes)
                is UiState.Succes -> SelecteurPoste(postes.data, etat.posteId, vm::poste)
            }
        }
    }
}
