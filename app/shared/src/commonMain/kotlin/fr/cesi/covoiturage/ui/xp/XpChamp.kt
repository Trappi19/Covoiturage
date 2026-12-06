package fr.cesi.covoiturage.ui.xp

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Zone de saisie : libellé au-dessus, cadre blanc bordé de bleu-gris,
 * message d'erreur rouge (ou d'aide grise) en dessous.
 */
@Composable
fun XpChampTexte(
    valeur: String,
    onValeur: (String) -> Unit,
    libelle: String,
    modifier: Modifier = Modifier,
    erreur: String? = null,
    aide: String? = null,
    icone: ImageVector? = null,
    clavier: KeyboardOptions = KeyboardOptions.Default,
    actions: KeyboardActions = KeyboardActions.Default,
    transformation: VisualTransformation = VisualTransformation.None,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    finLigne: @Composable (() -> Unit)? = null,
    /** Champ posé sur un fond foncé (écran de connexion) : libellé et messages en clair. */
    surFonce: Boolean = false,
) {
    val c = Xp.couleurs
    val couleurLibelle = if (surFonce) Color.White else if (enabled) c.texte else c.texteDesactive
    val couleurErreur = if (surFonce) Color(0xFFFFE08A) else c.erreur
    val couleurAide = if (surFonce) Color(0xFFDDE6FF) else c.texteSecondaire
    val interaction = remember { MutableInteractionSource() }
    val focus by interaction.collectIsFocusedAsState()
    val bord = when {
        erreur != null -> couleurErreur
        focus -> c.champBordFocus
        else -> c.champBord
    }
    Column(modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(libelle, fontSize = 14.sp, color = couleurLibelle, modifier = Modifier.padding(bottom = 4.dp))
        BasicTextField(
            value = valeur,
            onValueChange = onValeur,
            enabled = enabled,
            singleLine = singleLine,
            textStyle = LocalTextStyle.current + TextStyle(fontSize = 16.sp, color = if (enabled) c.texte else c.texteDesactive),
            cursorBrush = SolidColor(c.texte),
            keyboardOptions = clavier,
            keyboardActions = actions,
            visualTransformation = transformation,
            interactionSource = interaction,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = libelle },
            decorationBox = { champ ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 46.dp)
                        .background(if (enabled) c.champFond else c.fond)
                        .border(if (focus || erreur != null) 1.5.dp else 1.dp, bord)
                        .biseau(enfonce = true, clair = Color(0x22FFFFFF), sombre = Color(0x22000000), epaisseur = 2.dp)
                        .padding(start = 10.dp, end = if (finLigne != null) 0.dp else 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    icone?.let {
                        Icon(it, contentDescription = null, tint = c.texteSecondaire, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                    }
                    Box(Modifier.weight(1f).padding(vertical = 10.dp)) { champ() }
                    finLigne?.invoke()
                }
            },
        )
        when {
            erreur != null -> Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                XpIcone(XpTypeIcone.ERREUR, taille = 16.dp)
                Text(erreur, color = couleurErreur, fontSize = 13.sp, modifier = Modifier.padding(start = 6.dp))
            }
            aide != null -> Text(aide, color = couleurAide, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
        }
    }
}
