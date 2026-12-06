package fr.cesi.covoiturage.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import fr.cesi.covoiturage.ui.xp.Xp
import fr.cesi.covoiturage.ui.xp.XpBouton
import fr.cesi.covoiturage.ui.xp.XpBoutonCarre
import fr.cesi.covoiturage.ui.xp.XpChampTexte
import fr.cesi.covoiturage.ui.xp.XpStyleBouton

/** Sans action spécifique, le clavier garde son comportement par défaut (« Suivant » passe au champ suivant). */
private fun actionsClavier(onIme: (() -> Unit)?) = onIme?.let { KeyboardActions(onAny = { it() }) } ?: KeyboardActions.Default

/** Champ de saisie avec message d'erreur sous le champ (validation en direct). */
@Composable
fun ChampTexte(
    valeur: String,
    onValeur: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    erreur: String? = null,
    aide: String? = null,
    icone: ImageVector? = null,
    clavier: KeyboardType = KeyboardType.Text,
    majuscules: KeyboardCapitalization = KeyboardCapitalization.None,
    imeAction: ImeAction = ImeAction.Next,
    onIme: (() -> Unit)? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    surFonce: Boolean = false,
) = XpChampTexte(
    valeur = valeur,
    onValeur = onValeur,
    libelle = label,
    modifier = modifier,
    erreur = erreur,
    aide = aide,
    icone = icone,
    clavier = KeyboardOptions(keyboardType = clavier, capitalization = majuscules, imeAction = imeAction),
    actions = actionsClavier(onIme),
    enabled = enabled,
    singleLine = singleLine,
    surFonce = surFonce,
)

@Composable
fun ChampMotDePasse(
    valeur: String,
    onValeur: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    erreur: String? = null,
    aide: String? = null,
    icone: ImageVector? = null,
    imeAction: ImeAction = ImeAction.Next,
    onIme: (() -> Unit)? = null,
    surFonce: Boolean = false,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    XpChampTexte(
        valeur = valeur,
        onValeur = onValeur,
        libelle = label,
        modifier = modifier,
        erreur = erreur,
        aide = aide,
        icone = icone,
        clavier = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        actions = actionsClavier(onIme),
        transformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        surFonce = surFonce,
        finLigne = {
            // Non focalisable : « Suivant » sur le clavier doit aller au champ suivant, pas sur ce bouton
            Icon(
                if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                contentDescription = if (visible) "Masquer le mot de passe" else "Afficher le mot de passe",
                tint = Xp.couleurs.texteSecondaire,
                modifier = Modifier.focusProperties { canFocus = false }
                    .clickable(role = Role.Button) { visible = !visible }.padding(12.dp),
            )
        },
    )
}

/** Bouton principal (vert) qui affiche un sablier et se désactive pendant l'appel. */
@Composable
fun BoutonChargement(
    texte: String,
    chargement: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) = XpBouton(texte, onClick, modifier.fillMaxWidth(), enabled = enabled, style = XpStyleBouton.VERT, chargement = chargement)

/** Sélecteur numérique « − n + ». */
@Composable
fun Compteur(
    valeur: Int,
    onValeur: (Int) -> Unit,
    min: Int,
    max: Int,
    label: String,
    modifier: Modifier = Modifier,
    aide: String? = null,
) {
    val c = Xp.couleurs
    Row(modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 15.sp, color = c.texte)
            aide?.let { Text(it, fontSize = 13.sp, color = c.texteSecondaire) }
        }
        XpBoutonCarre("−", { onValeur(valeur - 1) }, valeur > min, "Moins")
        Text(valeur.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.texte, modifier = Modifier.padding(horizontal = 14.dp))
        XpBoutonCarre("+", { onValeur(valeur + 1) }, valeur < max, "Plus")
    }
}
