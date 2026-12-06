package fr.cesi.covoiturage.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBoiteDialogue
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpLien
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.ui.xp.XpTypeIcone
import fr.cesi.covoiturage.viewmodel.ServeurViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Dialogue de choix de l'adresse du serveur, avec test de connexion. */
@Composable
fun DialogueServeur(onFermer: () -> Unit, vm: ServeurViewModel = koinViewModel()) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.reinitialiser() }

    XpBoiteDialogue(
        titre = "Connexion au serveur",
        onFermer = onFermer,
        icone = XpTypeIcone.QUESTION,
        boutons = {
            if (etat.enregistre && etat.succes) XpBouton("OK", onFermer, style = XpStyleBouton.DEFAUT)
            else {
                XpBouton("Tester", vm::testerEtEnregistrer, style = XpStyleBouton.DEFAUT, chargement = etat.test)
                XpBouton("Annuler", onFermer)
            }
        },
    ) {
        Text(
            "Émulateur : http://10.0.2.2:8080\nWi-Fi : http://<IP du PC>:8080\nUSB (adb reverse) : http://localhost:8080",
            fontSize = 13.sp, color = Xp.couleurs.texteSecondaire,
        )
        ChampTexte(
            valeur = etat.url,
            onValeur = vm::modifierUrl,
            label = "Adresse de l'API :",
            clavier = KeyboardType.Uri,
            imeAction = ImeAction.Done,
            onIme = vm::testerEtEnregistrer,
            erreur = etat.resultat?.takeIf { !etat.succes },
            aide = etat.resultat?.takeIf { etat.succes },
        )
        XpLien("Valeur par défaut : ${etat.parDefaut}", vm::parDefaut)
        if (etat.resultat != null && !etat.succes) {
            XpLien("Enregistrer quand même", { vm.enregistrerSansTester(); onFermer() })
        }
    }
}
