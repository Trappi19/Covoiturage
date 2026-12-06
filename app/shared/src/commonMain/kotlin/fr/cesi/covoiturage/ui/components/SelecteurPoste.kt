package fr.cesi.covoiturage.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import fr.cesi.covoiturage.dto.PosteDto
import fr.cesi.covoiturage.util.enHeure
import fr.cesi.covoiturage.util.enTexte

/** Liste des postes regroupés par service, sélection unique. */
@Composable
fun SelecteurPoste(
    postes: List<PosteDto>,
    selection: Int?,
    onSelection: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        postes.groupBy { it.serviceNom }.forEach { (service, postesDuService) ->
            Text(service, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
            postesDuService.forEach { poste ->
                val choisi = poste.id == selection
                Card(
                    modifier = Modifier.fillMaxWidth().selectable(choisi, role = Role.RadioButton, onClick = { onSelection(poste.id) }),
                    colors = if (choisi) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    else CardDefaults.outlinedCardColors(),
                    border = if (choisi) null else CardDefaults.outlinedCardBorder(),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = choisi, onClick = null)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(poste.libelle, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                "${poste.heureDebut.enHeure()} → ${poste.heureFin.enHeure()} · ${poste.joursTravailles.enTexte()}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}
