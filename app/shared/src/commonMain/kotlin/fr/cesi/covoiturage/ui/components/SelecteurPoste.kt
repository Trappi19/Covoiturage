package fr.cesi.covoiturage.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.cesi.covoiturage.dto.PosteDto
import fr.cesi.covoiturage.ui.xp.XpGroupe
import fr.cesi.covoiturage.ui.xp.XpOptionRadio
import fr.cesi.covoiturage.util.enHeure
import fr.cesi.covoiturage.util.enTexte

/** Liste des postes regroupés par service (un cadre par service), sélection unique. */
@Composable
fun SelecteurPoste(
    postes: List<PosteDto>,
    selection: Int?,
    onSelection: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        postes.groupBy { it.serviceNom }.forEach { (service, postesDuService) ->
            XpGroupe(service, icone = Icons.Filled.Groups) {
                postesDuService.forEach { poste ->
                    XpOptionRadio(
                        selectionne = poste.id == selection,
                        onClick = { onSelection(poste.id) },
                        titre = poste.libelle,
                        detail = "${poste.heureDebut.enHeure()} → ${poste.heureFin.enHeure()} · ${poste.joursTravailles.enTexte()}",
                    )
                }
            }
        }
    }
}
