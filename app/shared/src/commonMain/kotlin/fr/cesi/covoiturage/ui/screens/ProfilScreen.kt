package fr.cesi.covoiturage.ui.screens

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.RectangleShape
import fr.cesi.covoiturage.ui.xp.aplat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Phone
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
import fr.cesi.covoiturage.ui.components.EtatChargement
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpCouleursIcone
import fr.cesi.covoiturage.ui.xp.XpDetail
import fr.cesi.covoiturage.ui.xp.XpLienTache
import fr.cesi.covoiturage.ui.xp.XpPanneau
import fr.cesi.covoiturage.ui.xp.XpSectionTitre
import fr.cesi.covoiturage.ui.xp.XpTuile
import fr.cesi.covoiturage.util.enHeure
import fr.cesi.covoiturage.util.initiales
import fr.cesi.covoiturage.viewmodel.ProfilViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Profil façon « Comptes d'utilisateurs » : image du compte, puis les propriétés en mosaïque. */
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

    MiseEnPageExplorateur(
        modifier = modifier,
        volet = { large ->
            XpPanneau("Tâches du compte", special = true) {
                XpLienTache("Modifier mon profil", Icons.Filled.Edit, XpCouleursIcone.JAUNE, versModifierProfil)
                XpLienTache(if (p.vehicules.isEmpty()) "Ajouter un véhicule" else "Gérer mes véhicules", Icons.Filled.DirectionsCar, XpCouleursIcone.ROUGE, versVehicule)
                XpLienTache("Changer de serveur", Icons.Filled.Dns, XpCouleursIcone.GRIS, onServeur)
                XpLienTache("Fermer la session", Icons.Filled.Key, XpCouleursIcone.ORANGE, onDeconnexion)
            }
            XpPanneau("Détails", ouvertParDefaut = large) {
                XpDetail("${p.prenom} ${p.nom}", listOf(if (p.role == Role.ADMIN) "Administrateur" else "Compte limité", p.email))
            }
        },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(72.dp).clip(RectangleShape)
                    .background(SolidColor(aplat(listOf(Color(0xFFFFC36B), Color(0xFFE8862A)))))
                    .border(3.dp, Color.White, RectangleShape),
                contentAlignment = Alignment.Center,
            ) { Text(initiales(p.prenom, p.nom), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White) }
            Column(Modifier.padding(start = 16.dp)) {
                Text("${p.prenom} ${p.nom}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.texte)
                Text(if (p.role == Role.ADMIN) "Administrateur de l'ordinateur" else "Compte limité", fontSize = 14.sp, color = c.texteSecondaire)
            }
        }

        XpSectionTitre("Coordonnées")
        XpTuile(p.email, Icons.Filled.Mail, XpCouleursIcone.BLEU, lignes = listOf("Adresse email"))
        XpTuile(
            p.telephone?.chunked(2)?.joinToString(" ") ?: "Aucun numéro", Icons.Filled.Phone, XpCouleursIcone.VERT,
            lignes = listOf("Téléphone"), onClick = versModifierProfil,
        )

        XpSectionTitre("Poste")
        XpTuile(
            p.poste.libelle, Icons.Filled.Groups, XpCouleursIcone.VIOLET,
            lignes = listOf("Service ${p.poste.serviceNom}", "${p.poste.heureDebut.enHeure()} → ${p.poste.heureFin.enHeure()}"),
            onClick = versModifierProfil,
        )

        XpSectionTitre("Domicile")
        XpTuile(p.adresse, Icons.Filled.Home, XpCouleursIcone.ORANGE, onClick = versModifierProfil)

        XpSectionTitre("Véhicule affiché")
        val v = p.vehicule
        XpTuile(
            v?.let { "${it.marque} ${it.modele}" } ?: "Aucun véhicule",
            Icons.Filled.DirectionsCar, if (v == null) XpCouleursIcone.GRIS else XpCouleursIcone.ROUGE,
            lignes = v?.let {
                listOfNotNull(
                    "${it.couleur} · ${it.immatriculation}",
                    "${it.nbPlaces} places (dont conducteur)",
                    (p.vehicules.size - 1).takeIf { n -> n > 0 }?.let { n -> "et $n autre(s) véhicule(s) : touchez pour changer" },
                )
            } ?: listOf("Touchez pour en ajouter un"),
            onClick = versVehicule,
        )

        XpSectionTitre("Serveur")
        XpTuile(apiUrl, Icons.Filled.Dns, XpCouleursIcone.GRIS, lignes = listOf("Adresse de l'API"), onClick = onServeur)
    }
}
