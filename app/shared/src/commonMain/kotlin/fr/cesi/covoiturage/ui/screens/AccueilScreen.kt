package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.regles.Distance
import fr.cesi.covoiturage.ui.components.CarteSection
import fr.cesi.covoiturage.ui.components.EtatChargement
import fr.cesi.covoiturage.ui.components.LigneInfo
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpHoteBulles
import fr.cesi.covoiturage.ui.xp.XpLien
import fr.cesi.covoiturage.ui.xp.XpSeparateur
import fr.cesi.covoiturage.ui.xp.XpStyleBouton
import fr.cesi.covoiturage.util.enHeure
import fr.cesi.covoiturage.util.enKm
import fr.cesi.covoiturage.util.enTexte
import fr.cesi.covoiturage.viewmodel.AccueilViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Accueil : mon poste et mes horaires, l'entreprise, mon véhicule. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccueilScreen(
    versVehicule: () -> Unit,
    versProfil: () -> Unit,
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
        } else {
            Column(Modifier.fillMaxSize()) {
                // Barre d'outils
                Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    XpLien("Actualiser", { vm.rafraichir() }, icone = Icons.Filled.Refresh)
                    XpLien("Mon profil", versProfil)
                }
                XpSeparateur()
                PullToRefreshBox(isRefreshing = etat.rafraichissement, onRefresh = { vm.rafraichir() }, modifier = Modifier.weight(1f)) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text("Bienvenue, ${profil.prenom} !", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.groupeTitre)
                        Text(profil.poste.libelle, fontSize = 15.sp, color = c.texteSecondaire)

                        val poste = profil.poste
                        CarteSection("Mes horaires", Icons.Filled.Schedule) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Horaire("Aller", "Arrivée", poste.heureDebut.enHeure(), Icons.AutoMirrored.Filled.Login, Modifier.weight(1f))
                                Horaire("Retour", "Départ", poste.heureFin.enHeure(), Icons.AutoMirrored.Filled.Logout, Modifier.weight(1f))
                            }
                            LigneInfo("Service", poste.serviceNom)
                            LigneInfo("Jours travaillés", poste.joursTravailles.enTexte())
                        }

                        etat.entreprise?.let { e ->
                            CarteSection("Entreprise", Icons.Filled.Business) {
                                Text(e.nom, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.texte)
                                Text(e.adresse, fontSize = 15.sp, color = c.texteSecondaire)
                                LigneInfo(
                                    "Distance du domicile",
                                    Distance.haversineKm(profil.latitude, profil.longitude, e.latitude, e.longitude).enKm() + " (à vol d'oiseau)",
                                )
                            }
                        }

                        CarteSection("Mon véhicule", Icons.Filled.DirectionsCar) {
                            val v = profil.vehicule
                            if (v == null) {
                                Text("Ajoutez votre véhicule pour proposer des trajets à vos collègues.", fontSize = 15.sp, color = c.texte)
                                XpBouton("Ajouter un véhicule", versVehicule, icone = Icons.Filled.DirectionsCar, style = XpStyleBouton.DEFAUT)
                            } else {
                                Text("${v.marque} ${v.modele} · ${v.couleur}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.texte)
                                LigneInfo("Immatriculation", v.immatriculation)
                                LigneInfo("Places à proposer", "${v.nbPlaces - 1}")
                                XpBouton("Modifier…", versVehicule, Modifier.align(Alignment.End))
                            }
                        }
                    }
                }
            }
        }
        XpHoteBulles(erreurs, Modifier.align(Alignment.BottomEnd))
    }
}

/** Tuile d'horaire bleutée. */
@Composable
private fun Horaire(titre: String, verbe: String, heure: String, icone: ImageVector, modifier: Modifier) {
    val c = Xp.couleurs
    val forme = RoundedCornerShape(6.dp)
    Column(
        modifier.clip(forme)
            .background(Brush.verticalGradient(if (c.sombre) listOf(c.zoneNotif[0], c.zoneNotif[2]) else listOf(androidx.compose.ui.graphics.Color(0xFFF1F6FE), androidx.compose.ui.graphics.Color(0xFFC6D9F7))))
            .border(1.dp, c.champBord, forme)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icone, contentDescription = null, tint = c.groupeTitre, modifier = Modifier.size(20.dp))
            Text(titre, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.groupeTitre, modifier = Modifier.padding(start = 6.dp))
        }
        Text(verbe, fontSize = 13.sp, color = c.texteSecondaire, modifier = Modifier.padding(top = 4.dp))
        Text(heure, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = c.texte)
    }
}
