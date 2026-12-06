package fr.cesi.covoiturage.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pin
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import fr.cesi.covoiturage.regles.Regles
import fr.cesi.covoiturage.viewmodel.VehiculeForm

/** Champs du véhicule. [erreur] reçoit le nom du champ (marque, modele, couleur, immatriculation, nbPlaces). */
@Composable
fun FormulaireVehicule(
    form: VehiculeForm,
    onForm: (VehiculeForm) -> Unit,
    erreur: (String) -> String?,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChampTexte(form.marque, { onForm(form.copy(marque = it)) }, "Marque :", Modifier.weight(1f),
                erreur = erreur("marque"), icone = Icons.Filled.DirectionsCar, majuscules = KeyboardCapitalization.Words)
            ChampTexte(form.modele, { onForm(form.copy(modele = it)) }, "Modèle :", Modifier.weight(1f),
                erreur = erreur("modele"), majuscules = KeyboardCapitalization.Words)
        }
        ChampTexte(form.couleur, { onForm(form.copy(couleur = it)) }, "Couleur :",
            erreur = erreur("couleur"), icone = Icons.Filled.Palette, majuscules = KeyboardCapitalization.Sentences)
        ChampTexte(form.immatriculation, { onForm(form.copy(immatriculation = it)) }, "Immatriculation :",
            erreur = erreur("immatriculation"), aide = "Format AA-123-AA (tirets facultatifs)", icone = Icons.Filled.Pin,
            majuscules = KeyboardCapitalization.Characters)
        Compteur(
            valeur = form.nbPlaces,
            onValeur = { onForm(form.copy(nbPlaces = it)) },
            min = Regles.NB_PLACES_MIN,
            max = Regles.NB_PLACES_MAX,
            label = "Places du véhicule",
            aide = erreur("nbPlaces") ?: "Conducteur inclus : ${form.nbPlaces - 1} place(s) à proposer",
        )
    }
}
