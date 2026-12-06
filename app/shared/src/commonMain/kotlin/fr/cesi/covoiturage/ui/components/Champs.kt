package fr.cesi.covoiturage.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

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
) {
    OutlinedTextField(
        value = valeur,
        onValueChange = onValeur,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        isError = erreur != null,
        supportingText = (erreur ?: aide)?.let { { Text(it) } },
        leadingIcon = icone?.let { { Icon(it, contentDescription = null) } },
        keyboardOptions = KeyboardOptions(keyboardType = clavier, capitalization = majuscules, imeAction = imeAction),
        // Sans action spécifique, le clavier garde son comportement par défaut (« Suivant » passe au champ suivant)
        keyboardActions = onIme?.let { KeyboardActions(onAny = { it() }) } ?: KeyboardActions.Default,
        enabled = enabled,
        singleLine = singleLine,
    )
}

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
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = valeur,
        onValueChange = onValeur,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        isError = erreur != null,
        supportingText = (erreur ?: aide)?.let { { Text(it) } },
        leadingIcon = icone?.let { { Icon(it, contentDescription = null) } },
        trailingIcon = {
            // Non focalisable : « Suivant » sur le clavier doit aller au champ suivant, pas sur ce bouton
            IconButton(onClick = { visible = !visible }, modifier = Modifier.focusProperties { canFocus = false }) {
                Icon(
                    if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = if (visible) "Masquer le mot de passe" else "Afficher le mot de passe",
                )
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        // Sans action spécifique, le clavier garde son comportement par défaut (« Suivant » passe au champ suivant)
        keyboardActions = onIme?.let { KeyboardActions(onAny = { it() }) } ?: KeyboardActions.Default,
        singleLine = true,
    )
}

/** Bouton principal qui affiche un indicateur de chargement et se désactive pendant l'appel. */
@Composable
fun BoutonChargement(
    texte: String,
    chargement: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(onClick = onClick, enabled = enabled && !chargement, modifier = modifier.fillMaxWidth()) {
        Box(contentAlignment = Alignment.Center) {
            if (chargement) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text(texte)
        }
    }
}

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
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        androidx.compose.foundation.layout.Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            aide?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        FilledTonalIconButton(onClick = { onValeur(valeur - 1) }, enabled = valeur > min) {
            Icon(Icons.Filled.Remove, contentDescription = "Moins")
        }
        Text(valeur.toString(), style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding12())
        FilledTonalIconButton(onClick = { onValeur(valeur + 1) }, enabled = valeur < max) {
            Icon(Icons.Filled.Add, contentDescription = "Plus")
        }
    }
}

private fun Modifier.padding12() = this.then(Modifier.padding(horizontal = 12.dp))
