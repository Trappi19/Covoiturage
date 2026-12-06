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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.model.Role
import fr.cesi.covoiturage.ui.components.CarteSection
import fr.cesi.covoiturage.ui.components.EtatChargement
import fr.cesi.covoiturage.ui.components.LigneInfo
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpLien
import fr.cesi.covoiturage.util.enHeure
import fr.cesi.covoiturage.util.initiales
import fr.cesi.covoiturage.viewmodel.ProfilViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProfilScreen(
    versModifierProfil: () -> Unit,
    versVehicule: () -> Unit,
    onServeur: () -> Unit,
    onDeconnexion: () -> Unit,
    modifier: Modifier = Modifier,
    vm: ProfilViewModel = koinViewModel(),
) {
    val profil by vm.profil.collectAsStateWithLifecycle()
    val apiUrl by vm.apiUrl.collectAsStateWithLifecycle()
    val c = Xp.couleurs

    val p = profil ?: return EtatChargement(modifier)
    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Image du compte + identité
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(72.dp).clip(RoundedCornerShape(8.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFFFC36B), Color(0xFFE8862A))))
                    .border(3.dp, Color.White, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(initiales(p.prenom, p.nom), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Column(Modifier.padding(start = 16.dp)) {
                Text("${p.prenom} ${p.nom}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.texte)
                Text(if (p.role == Role.ADMIN) "Administrateur de l'ordinateur" else "Compte limité", fontSize = 14.sp, color = c.texteSecondaire)
                Text(p.email, fontSize = 14.sp, color = c.texteSecondaire)
                p.telephone?.let { Text(it.chunked(2).joinToString(" "), fontSize = 14.sp, color = c.texteSecondaire) }
            }
        }

        CarteSection("Poste", Icons.Filled.Work, action = { XpLien("Modifier", versModifierProfil, icone = Icons.Filled.Edit) }) {
            LigneInfo("Service", p.poste.serviceNom)
            LigneInfo("Poste", p.poste.libelle.substringAfter("— ", p.poste.libelle))
            LigneInfo("Horaires", "${p.poste.heureDebut.enHeure()} → ${p.poste.heureFin.enHeure()}")
        }

        CarteSection("Domicile", Icons.Filled.Home) {
            Text(p.adresse, fontSize = 15.sp, color = c.texte)
        }

        CarteSection("Véhicule", Icons.Filled.DirectionsCar, action = { XpLien(if (p.vehicule == null) "Ajouter" else "Gérer", versVehicule) }) {
            val v = p.vehicule
            if (v == null) Text("Aucun véhicule enregistré", fontSize = 15.sp, color = c.texte)
            else {
                LigneInfo("Modèle", "${v.marque} ${v.modele}")
                LigneInfo("Couleur", v.couleur)
                LigneInfo("Immatriculation", v.immatriculation)
                LigneInfo("Places", "${v.nbPlaces} (dont conducteur)")
            }
        }

        CarteSection("Serveur", Icons.Filled.Dns, action = { XpLien("Changer", onServeur) }) {
            Text(apiUrl, fontSize = 15.sp, color = c.texte)
        }

        XpBouton("Se déconnecter", onDeconnexion, Modifier.fillMaxWidth(), icone = Icons.AutoMirrored.Filled.Logout)
    }
}
