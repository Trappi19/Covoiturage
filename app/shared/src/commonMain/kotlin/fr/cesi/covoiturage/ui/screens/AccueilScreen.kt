package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.regles.Distance
import fr.cesi.covoiturage.ui.components.EtatChargement
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpCouleursIcone
import fr.cesi.covoiturage.ui.xp.XpDetail
import fr.cesi.covoiturage.ui.xp.XpHoteBulles
import fr.cesi.covoiturage.ui.xp.XpLienTache
import fr.cesi.covoiturage.ui.xp.XpPanneau
import fr.cesi.covoiturage.ui.xp.XpSectionTitre
import fr.cesi.covoiturage.ui.xp.XpTuile
import fr.cesi.covoiturage.util.enHeure
import fr.cesi.covoiturage.util.enKm
import fr.cesi.covoiturage.util.enTexte
import fr.cesi.covoiturage.viewmodel.AccueilViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Accueil façon Explorateur : volet de tâches + horaires, entreprise et véhicule en mosaïque. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccueilScreen(
    versVehicule: () -> Unit,
    versModifierProfil: () -> Unit,
    versProfil: () -> Unit,
    onServeur: () -> Unit,
    modifier: Modifier = Modifier,
    vm: AccueilViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    val erreurs = remember { SnackbarHostState() }
    LaunchedEffect(etat.erreur) {
        etat.erreur?.let { erreurs.showSnackbar(it); vm.erreurAffichee() }
    }
    val c = Xp.couleurs
    val profil = etat.profil
    Box(modifier.fillMaxSize()) {
        if (profil == null) {
            EtatChargement()
        } else PullToRefreshBox(isRefreshing = etat.rafraichissement, onRefresh = { vm.rafraichir() }) {
            val poste = profil.poste
            MiseEnPageExplorateur(
                volet = { large ->
                    XpPanneau("Tâches de covoiturage", special = true) {
                        XpLienTache("Actualiser", Icons.Filled.Refresh, XpCouleursIcone.VERT, { vm.rafraichir() })
                        XpLienTache(if (profil.vehicules.isEmpty()) "Ajouter un véhicule" else "Gérer mes véhicules", Icons.Filled.DirectionsCar, XpCouleursIcone.ROUGE, versVehicule)
                        XpLienTache("Modifier mon profil", Icons.Filled.Edit, XpCouleursIcone.JAUNE, versModifierProfil)
                    }
                    XpPanneau("Autres emplacements", ouvertParDefaut = large) {
                        XpLienTache("Mon profil", Icons.Filled.Person, XpCouleursIcone.ORANGE, versProfil)
                        XpLienTache("Serveur", Icons.Filled.Dns, XpCouleursIcone.GRIS, onServeur)
                    }
                    XpPanneau("Détails", ouvertParDefaut = large) {
                        XpDetail("${profil.prenom} ${profil.nom}", listOf(poste.libelle, "${poste.heureDebut.enHeure()} → ${poste.heureFin.enHeure()}"))
                    }
                },
            ) {
                Text("Bienvenue, ${profil.prenom} !", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.sectionTitre)

                XpSectionTitre("Mes horaires")
                XpTuile(
                    "Aller : arrivée à ${poste.heureDebut.enHeure()}", Icons.AutoMirrored.Filled.Login, XpCouleursIcone.VERT,
                    lignes = listOf("Début du poste", poste.joursTravailles.enTexte()),
                )
                XpTuile(
                    "Retour : départ à ${poste.heureFin.enHeure()}", Icons.AutoMirrored.Filled.Logout, XpCouleursIcone.BLEU,
                    lignes = listOf("Fin du poste", poste.joursTravailles.enTexte()),
                )
                XpTuile(poste.libelle, Icons.Filled.Groups, XpCouleursIcone.VIOLET, lignes = listOf("Service ${poste.serviceNom}"), onClick = versProfil)

                etat.entreprise?.let { e ->
                    XpSectionTitre("Entreprise")
                    XpTuile(
                        e.nom, Icons.Filled.Business, XpCouleursIcone.JAUNE,
                        lignes = listOf(
                            e.adresse,
                            "À " + Distance.haversineKm(profil.latitude, profil.longitude, e.latitude, e.longitude).enKm() + " de chez vous (à vol d'oiseau)",
                        ),
                    )
                }

                XpSectionTitre(if (profil.vehicules.size > 1) "Mes véhicules" else "Mon véhicule")
                val v = profil.vehicule
                if (v == null) {
                    XpTuile(
                        "Ajouter un véhicule", Icons.Filled.DirectionsCar, XpCouleursIcone.GRIS,
                        lignes = listOf("Nécessaire pour proposer des trajets"), onClick = versVehicule,
                    )
                } else {
                    XpTuile(
                        "${v.marque} ${v.modele}", Icons.Filled.DirectionsCar, XpCouleursIcone.ROUGE,
                        lignes = listOfNotNull(
                            "${v.couleur} · ${v.immatriculation}",
                            "${v.nbPlaces - 1} place(s) à proposer",
                            (profil.vehicules.size - 1).takeIf { it > 0 }?.let { "et $it autre(s) véhicule(s)" },
                        ),
                        onClick = versVehicule,
                    )
                }
            }
        }
        XpHoteBulles(erreurs, Modifier.align(Alignment.BottomEnd))
    }
}
