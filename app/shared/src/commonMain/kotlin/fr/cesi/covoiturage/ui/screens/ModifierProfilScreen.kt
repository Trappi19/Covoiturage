package fr.cesi.covoiturage.ui.screens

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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpFenetre
import fr.cesi.covoiturage.ui.xp.XpGroupe
import fr.cesi.covoiturage.ui.xp.XpSeparateur
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.viewmodel.ModifierProfilViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ModifierProfilScreen(
    retour: (message: String?) -> Unit,
    vm: ModifierProfilViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    val adresse by vm.adresse.etat.collectAsStateWithLifecycle()
    LaunchedEffect(etat.enregistre) { if (etat.enregistre) retour("Profil mis à jour") }

    XpFenetre(
        titre = "Propriétés du compte",
        icone = Icons.Filled.Edit,
        onFermer = { retour(null) },
        barreBas = { BarreOkAnnuler("Enregistrer", etat.chargement, !adresse.enCours, vm::enregistrer) { retour(null) } },
    ) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            etat.erreur?.let { BandeauErreur(it) }
            XpGroupe("Identité", icone = Icons.Filled.Person) {
                ChampTexte(etat.prenom, vm::prenom, "Prénom :", erreur = etat.erreurChamp("prenom"), icone = Icons.Filled.Person,
                    majuscules = KeyboardCapitalization.Words)
                ChampTexte(etat.nom, vm::nom, "Nom :", erreur = etat.erreurChamp("nom"), icone = Icons.Filled.Badge,
                    majuscules = KeyboardCapitalization.Words)
                ChampTexte(etat.telephone, vm::telephone, "Téléphone (facultatif) :", erreur = etat.erreurChamp("telephone"),
                    icone = Icons.Filled.Phone, clavier = KeyboardType.Phone)
            }
            XpGroupe("Domicile", icone = Icons.Filled.Home) {
                SectionAdresse(adresse, vm.adresse::modifierTexte, vm.adresse::utiliserGps, vm.adresse::localiserAdresse, etat.entreprise)
            }
            XpGroupe("Poste", icone = Icons.Filled.Work) {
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

/** Pied de boîte de dialogue : bouton principal + « Annuler ». */
@Composable
fun BarreOkAnnuler(texte: String, chargement: Boolean, actif: Boolean, onOk: () -> Unit, onAnnuler: () -> Unit) {
    Column(Modifier.fillMaxWidth().imePadding().navigationBarsPadding()) {
        XpSeparateur()
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            XpBouton(texte, onOk, Modifier.weight(1f), enabled = actif, style = XpStyleBouton.DEFAUT, chargement = chargement)
            XpBouton("Annuler", onAnnuler, Modifier.weight(1f), enabled = !chargement)
        }
    }
}
