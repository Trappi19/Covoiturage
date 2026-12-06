package fr.cesi.covoiturage.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import fr.cesi.covoiturage.ui.xp.XpTypeIcone
import fr.cesi.covoiturage.ui.xp.XpBoiteDialogue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.UiState
import fr.cesi.covoiturage.ui.components.BandeauErreur
import fr.cesi.covoiturage.ui.components.ChampMotDePasse
import fr.cesi.covoiturage.ui.components.ChampTexte
import fr.cesi.covoiturage.ui.components.EtatChargement
import fr.cesi.covoiturage.ui.components.EtatErreur
import fr.cesi.covoiturage.ui.components.FormulaireVehicule
import fr.cesi.covoiturage.ui.components.SectionAdresse
import fr.cesi.covoiturage.ui.components.SelecteurPoste
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpCaseACocher
import fr.cesi.covoiturage.ui.xp.XpEnTeteAssistant
import fr.cesi.covoiturage.ui.xp.XpFenetre
import fr.cesi.covoiturage.ui.xp.XpProgression
import fr.cesi.covoiturage.ui.xp.XpSeparateur
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.viewmodel.InscriptionUiState
import fr.cesi.covoiturage.viewmodel.InscriptionViewModel
import org.koin.compose.viewmodel.koinViewModel

private val SOUS_TITRES = listOf(
    "Indiquez qui vous êtes et choisissez un mot de passe.",
    "Vos horaires déterminent les collègues compatibles.",
    "Votre domicile sert à trouver les collègues les plus proches.",
    "Facultatif : nécessaire pour proposer des trajets.",
)
private val ICONES = listOf(Icons.Filled.PersonAdd, Icons.Filled.Work, Icons.Filled.Home, Icons.Filled.DirectionsCar)

/** Inscription : assistant en 4 étapes (identité → poste → domicile → véhicule facultatif). */
@Composable
fun InscriptionScreen(
    retour: () -> Unit,
    versAccueil: () -> Unit,
    vm: InscriptionViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    val adresse by vm.adresse.etat.collectAsStateWithLifecycle()

    LaunchedEffect(etat.inscrit) { if (etat.inscrit) versAccueil() }

    var aide by rememberSaveable { mutableStateOf(false) }
    val derniere = etat.etape == InscriptionUiState.NB_ETAPES - 1
    XpFenetre(
        titre = "Assistant Création de compte",
        icone = Icons.Filled.PersonAdd,
        onFermer = retour,
        onAide = { aide = true },
        barreBas = {
            Column(Modifier.fillMaxWidth().imePadding().navigationBarsPadding()) {
                XpSeparateur()
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    XpBouton("< Retour", vm::precedent, Modifier.weight(1f), enabled = etat.etape > 0 && !etat.chargement)
                    XpBouton(
                        if (derniere) "Terminer" else "Suivant >",
                        vm::suivant,
                        Modifier.weight(1f),
                        enabled = !adresse.enCours,
                        style = XpStyleBouton.DEFAUT,
                        chargement = etat.chargement,
                    )
                    XpBouton("Annuler", retour, Modifier.weight(0.9f), enabled = !etat.chargement)
                }
            }
        },
    ) {
        XpEnTeteAssistant(
            titre = "Étape ${etat.etape + 1} sur ${InscriptionUiState.NB_ETAPES} : ${InscriptionUiState.TITRES[etat.etape]}",
            sousTitre = SOUS_TITRES[etat.etape],
            icone = ICONES[etat.etape],
        )
        XpProgression(
            (etat.etape + 1f) / InscriptionUiState.NB_ETAPES,
            Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
        AnimatedContent(
            targetState = etat.etape,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.weight(1f),
            label = "etape",
        ) { etape ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                etat.erreur?.let { BandeauErreur(it, Modifier.padding(bottom = 8.dp)) }
                when (etape) {
                    0 -> EtapeIdentite(etat, vm)
                    1 -> EtapePoste(etat, vm)
                    2 -> SectionAdresse(adresse, vm.adresse::modifierTexte, vm.adresse::utiliserGps, vm.adresse::localiserAdresse, etat.entreprise)
                    else -> EtapeVehicule(etat, vm)
                }
            }
        }
    }

    if (aide) {
        XpBoiteDialogue(
            titre = "Aide",
            onFermer = { aide = false },
            icone = XpTypeIcone.INFO,
            message = "Cet assistant crée votre compte en 4 étapes : identité, poste, domicile, puis véhicule (facultatif).\n\n" +
                "Votre poste détermine vos horaires, et donc les collègues avec qui vous pourrez covoiturer.\n\n" +
                "Votre adresse sert uniquement à calculer les distances : vos collègues ne voient pas votre adresse exacte.",
            boutons = { XpBouton("OK", { aide = false }, style = XpStyleBouton.DEFAUT) },
        )
    }
}

@Composable
private fun EtapeIdentite(etat: InscriptionUiState, vm: InscriptionViewModel) {
    ChampTexte(etat.prenom, vm::prenom, "Prénom :", erreur = etat.erreurChamp("prenom", 0), icone = Icons.Filled.Person,
        majuscules = KeyboardCapitalization.Words)
    ChampTexte(etat.nom, vm::nom, "Nom :", erreur = etat.erreurChamp("nom", 0), icone = Icons.Filled.Badge,
        majuscules = KeyboardCapitalization.Words)
    ChampTexte(etat.email, vm::email, "Email professionnel :", erreur = etat.erreurChamp("email", 0), icone = Icons.Filled.Email,
        clavier = KeyboardType.Email)
    ChampTexte(etat.telephone, vm::telephone, "Téléphone (facultatif) :", erreur = etat.erreurChamp("telephone", 0),
        aide = "Permet à vos collègues de vous appeler", icone = Icons.Filled.Phone, clavier = KeyboardType.Phone)
    ChampMotDePasse(etat.motDePasse, vm::motDePasse, "Mot de passe :", erreur = etat.erreurChamp("motDePasse", 0),
        aide = "8 caractères minimum, dont une lettre et un chiffre", icone = Icons.Filled.Lock)
    ChampMotDePasse(etat.confirmation, vm::confirmation, "Confirmer le mot de passe :", erreur = etat.erreurChamp("confirmation", 0),
        icone = Icons.Filled.Lock, imeAction = ImeAction.Done, onIme = vm::suivant)
}

@Composable
private fun EtapePoste(etat: InscriptionUiState, vm: InscriptionViewModel) {
    etat.erreurChamp("posteId", 1)?.let { Text(it, color = Xp.couleurs.erreur, fontSize = 14.sp) }
    when (val postes = etat.postes) {
        UiState.Chargement -> EtatChargement()
        is UiState.Erreur -> EtatErreur(postes.message, vm::chargerPostes)
        is UiState.Succes -> SelecteurPoste(postes.data, etat.posteId, vm::poste)
    }
}

@Composable
private fun EtapeVehicule(etat: InscriptionUiState, vm: InscriptionViewModel) {
    XpCaseACocher(
        coche = etat.aVehicule,
        onChange = vm::aVehicule,
        libelle = "J'ai un véhicule",
        description = "Vous pourrez aussi l'ajouter plus tard depuis votre profil.",
    )
    if (etat.aVehicule) {
        FormulaireVehicule(etat.vehicule, vm::vehicule, { champ -> etat.erreurChamp("vehicule.$champ", 3) ?: etat.erreurChamp(champ, 3) })
    }
}
