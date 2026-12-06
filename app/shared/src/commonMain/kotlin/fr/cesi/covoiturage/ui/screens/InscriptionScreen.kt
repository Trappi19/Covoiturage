package fr.cesi.covoiturage.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.UiState
import fr.cesi.covoiturage.ui.components.BandeauErreur
import fr.cesi.covoiturage.ui.components.BoutonChargement
import fr.cesi.covoiturage.ui.components.ChampMotDePasse
import fr.cesi.covoiturage.ui.components.ChampTexte
import fr.cesi.covoiturage.ui.components.EtatChargement
import fr.cesi.covoiturage.ui.components.EtatErreur
import fr.cesi.covoiturage.ui.components.FormulaireVehicule
import fr.cesi.covoiturage.ui.components.SectionAdresse
import fr.cesi.covoiturage.ui.components.SelecteurPoste
import fr.cesi.covoiturage.viewmodel.InscriptionUiState
import fr.cesi.covoiturage.viewmodel.InscriptionViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Inscription en 4 étapes : identité → poste → domicile (GPS) → véhicule facultatif. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InscriptionScreen(
    retour: () -> Unit,
    versAccueil: () -> Unit,
    vm: InscriptionViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    val adresse by vm.adresse.etat.collectAsStateWithLifecycle()

    LaunchedEffect(etat.inscrit) { if (etat.inscrit) versAccueil() }

    val derniere = etat.etape == InscriptionUiState.NB_ETAPES - 1
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text("Créer un compte")
                            Text(
                                "Étape ${etat.etape + 1}/${InscriptionUiState.NB_ETAPES} · ${InscriptionUiState.TITRES[etat.etape]}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { if (etat.etape == 0) retour() else vm.precedent() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                        }
                    },
                )
                LinearProgressIndicator(
                    progress = { (etat.etape + 1f) / InscriptionUiState.NB_ETAPES },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        bottomBar = {
            Row(
                Modifier.fillMaxWidth().imePadding().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (etat.etape > 0) {
                    OutlinedButton(onClick = vm::precedent, modifier = Modifier.weight(1f), enabled = !etat.chargement) { Text("Précédent") }
                }
                BoutonChargement(
                    texte = if (derniere) "Créer mon compte" else "Suivant",
                    chargement = etat.chargement,
                    onClick = vm::suivant,
                    modifier = Modifier.weight(1f),
                    enabled = !adresse.enCours,
                )
            }
        },
    ) { padding ->
        AnimatedContent(
            targetState = etat.etape,
            transitionSpec = {
                val sens = if (targetState > initialState) 1 else -1
                slideInHorizontally { it * sens } togetherWith slideOutHorizontally { -it * sens }
            },
            modifier = Modifier.padding(padding),
            label = "etape",
        ) { etape ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                etat.erreur?.let { BandeauErreur(it, Modifier.padding(bottom = 12.dp)) }
                when (etape) {
                    0 -> EtapeIdentite(etat, vm)
                    1 -> EtapePoste(etat, vm)
                    2 -> {
                        Text(
                            "Votre domicile sert à trouver les collègues les plus proches. Seule la distance est visible par les autres.",
                            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 12.dp),
                        )
                        SectionAdresse(adresse, vm.adresse::modifierTexte, vm.adresse::utiliserGps, vm.adresse::localiserAdresse, etat.entreprise)
                    }
                    else -> EtapeVehicule(etat, vm)
                }
            }
        }
    }
}

@Composable
private fun EtapeIdentite(etat: InscriptionUiState, vm: InscriptionViewModel) {
    ChampTexte(etat.prenom, vm::prenom, "Prénom", erreur = etat.erreurChamp("prenom", 0), icone = Icons.Filled.Person,
        majuscules = KeyboardCapitalization.Words)
    ChampTexte(etat.nom, vm::nom, "Nom", erreur = etat.erreurChamp("nom", 0), icone = Icons.Filled.Badge,
        majuscules = KeyboardCapitalization.Words)
    ChampTexte(etat.email, vm::email, "Email professionnel", erreur = etat.erreurChamp("email", 0), icone = Icons.Filled.Email,
        clavier = KeyboardType.Email)
    ChampTexte(etat.telephone, vm::telephone, "Téléphone (facultatif)", erreur = etat.erreurChamp("telephone", 0),
        aide = "Permet à vos collègues de vous appeler", icone = Icons.Filled.Phone, clavier = KeyboardType.Phone)
    ChampMotDePasse(etat.motDePasse, vm::motDePasse, "Mot de passe", erreur = etat.erreurChamp("motDePasse", 0),
        aide = "8 caractères minimum, dont une lettre et un chiffre", icone = Icons.Filled.Lock)
    ChampMotDePasse(etat.confirmation, vm::confirmation, "Confirmer le mot de passe", erreur = etat.erreurChamp("confirmation", 0),
        icone = Icons.Filled.Lock, imeAction = ImeAction.Done, onIme = vm::suivant)
}

@Composable
private fun EtapePoste(etat: InscriptionUiState, vm: InscriptionViewModel) {
    Text("Choisissez votre poste : vos horaires déterminent les collègues compatibles.", style = MaterialTheme.typography.bodyMedium)
    etat.erreurChamp("posteId", 1)?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    when (val postes = etat.postes) {
        UiState.Chargement -> EtatChargement(Modifier.padding(top = 32.dp))
        is UiState.Erreur -> EtatErreur(postes.message, vm::chargerPostes)
        is UiState.Succes -> SelecteurPoste(postes.data, etat.posteId, vm::poste)
    }
}

@Composable
private fun EtapeVehicule(etat: InscriptionUiState, vm: InscriptionViewModel) {
    ListItem(
        headlineContent = { Text("J'ai un véhicule") },
        supportingContent = { Text("Facultatif : nécessaire pour proposer des trajets. Vous pourrez l'ajouter plus tard.") },
        trailingContent = { Switch(checked = etat.aVehicule, onCheckedChange = vm::aVehicule) },
    )
    if (etat.aVehicule) {
        FormulaireVehicule(etat.vehicule, vm::vehicule, { champ -> etat.erreurChamp("vehicule.$champ", 3) ?: etat.erreurChamp(champ, 3) })
    }
}
