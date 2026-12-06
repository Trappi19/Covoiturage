package fr.cesi.covoiturage.ui.xp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import covoiturage.app.shared.generated.resources.Res
import covoiturage.app.shared.generated.resources.pixelify_sans
import org.jetbrains.compose.resources.Font
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Direction artistique « bureau des années 2000 » : fenêtres à barre de titre bleue,
 * boutons en relief, barre des tâches. Une palette claire (bleu) et une sombre (noir).
 */
@Immutable
data class XpPalette(
    val sombre: Boolean,
    // Fenêtres
    val titreDegrade: List<Color>,
    val titreTexte: Color,
    val cadre: Color,
    val fond: Color,
    val texte: Color,
    val texteSecondaire: Color,
    val texteDesactive: Color,
    // Boutons
    val boutonDegrade: List<Color>,
    val boutonDegradeAppui: List<Color>,
    val boutonBord: Color,
    val boutonTexte: Color,
    val focus: Color,
    val boutonDefaut: Color,
    // Champs et sélection
    val champFond: Color,
    val champBord: Color,
    val champBordFocus: Color,
    val selection: Color,
    val selectionTexte: Color,
    val coche: Color,
    // Cadres de groupe
    val groupeBord: Color,
    val groupeTitre: Color,
    // Barre des tâches
    val tacheDegrade: List<Color>,
    val tacheBouton: Color,
    val tacheBoutonActif: Color,
    val zoneNotif: List<Color>,
    val demarrerDegrade: List<Color>,
    // Divers
    val lien: Color,
    val erreur: Color,
    val bulleFond: Color,
    val bulleTexte: Color,
    val progression: List<Color>,
    val enTeteAssistant: Color,
    val menuColonneDroite: Color,
    // Explorateur
    val contenuFond: Color,
    val voletDegrade: List<Color>,
    val panneauEnTete: List<Color>,
    val panneauEnTeteSpecial: List<Color>,
    val panneauCorps: Color,
    val panneauTitre: Color,
    val sectionTitre: Color,
    val sectionTrait: Color,
    val bordGris: Color,
    val ongletSelection: Color,
    val boutonTitreDegrade: List<Color>,
)

val XpBleu = XpPalette(
    sombre = false,
    titreDegrade = listOf(Color(0xFF3B8CFF), Color(0xFF0058EE), Color(0xFF0054E3), Color(0xFF0055EA), Color(0xFF0061FF), Color(0xFF0046C9)),
    titreTexte = Color.White,
    cadre = Color(0xFF0831D9),
    fond = Color(0xFFECE9D8),
    texte = Color.Black,
    texteSecondaire = Color(0xFF4D4D4D),
    texteDesactive = Color(0xFFA19F8E),
    boutonDegrade = listOf(Color(0xFFFFFFFF), Color(0xFFF3F2EC), Color(0xFFE2DFD4), Color(0xFFD6D0C5)),
    boutonDegradeAppui = listOf(Color(0xFFD9D7CE), Color(0xFFE5E4DE), Color(0xFFF0F0EA)),
    boutonBord = Color(0xFF003C74),
    boutonTexte = Color.Black,
    focus = Color(0xFFF8B330),
    boutonDefaut = Color(0xFF6982EE),
    champFond = Color.White,
    champBord = Color(0xFF7F9DB9),
    champBordFocus = Color(0xFF316AC5),
    selection = Color(0xFF316AC5),
    selectionTexte = Color.White,
    coche = Color(0xFF21A121),
    groupeBord = Color(0xFFD0D0BF),
    groupeTitre = Color(0xFF0046D5),
    tacheDegrade = listOf(Color(0xFF3D86F2), Color(0xFF2A6BE6), Color(0xFF245EDC), Color(0xFF225AD9), Color(0xFF1E52C4)),
    tacheBouton = Color(0xFF3C81F3),
    tacheBoutonActif = Color(0xFF1E52B7),
    zoneNotif = listOf(Color(0xFF16A3F2), Color(0xFF0D8DEB), Color(0xFF0C80DC)),
    demarrerDegrade = listOf(Color(0xFF5FC75A), Color(0xFF3C9E37), Color(0xFF2F8E2B), Color(0xFF3FA13A)),
    lien = Color(0xFF0046D5),
    erreur = Color(0xFFC00000),
    bulleFond = Color(0xFFFFFFE1),
    bulleTexte = Color.Black,
    progression = listOf(Color(0xFFB6F2B4), Color(0xFF2FB62F), Color(0xFF2CA52C), Color(0xFF9EE59C)),
    enTeteAssistant = Color.White,
    menuColonneDroite = Color(0xFFD3E5FA),
    contenuFond = Color.White,
    voletDegrade = listOf(Color(0xFF7BA2E7), Color(0xFF6375D6)),
    panneauEnTete = listOf(Color.White, Color(0xFFC6D3F7)),
    panneauEnTeteSpecial = listOf(Color(0xFF0C32D5), Color(0xFF2D63D8)),
    panneauCorps = Color(0xFFD6DFF7),
    panneauTitre = Color(0xFF215DC6),
    sectionTitre = Color(0xFF0C327D),
    sectionTrait = Color(0xFF7BA2E7),
    bordGris = Color(0xFF919B9C),
    ongletSelection = Color(0xFFFFC73C),
    boutonTitreDegrade = listOf(Color(0xFF8DB2FF), Color(0xFF3D79F2), Color(0xFF225EE6), Color(0xFF2F6CEB)),
)

/** Variante sombre (fenêtres noires, accents verts et bleus). */
val XpNoir = XpPalette(
    sombre = true,
    titreDegrade = listOf(Color(0xFF5A5A5A), Color(0xFF2A2A2A), Color(0xFF141414), Color(0xFF0A0A0A), Color(0xFF262626)),
    titreTexte = Color.White,
    cadre = Color(0xFF000000),
    fond = Color(0xFF2B2B2B),
    texte = Color(0xFFEDEDED),
    texteSecondaire = Color(0xFFB4B4B4),
    texteDesactive = Color(0xFF6E6E6E),
    boutonDegrade = listOf(Color(0xFF5C5C5C), Color(0xFF474747), Color(0xFF3A3A3A), Color(0xFF303030)),
    boutonDegradeAppui = listOf(Color(0xFF252525), Color(0xFF303030), Color(0xFF3A3A3A)),
    boutonBord = Color(0xFF0F0F0F),
    boutonTexte = Color(0xFFEDEDED),
    focus = Color(0xFF8FD16E),
    boutonDefaut = Color(0xFF5F8FE6),
    champFond = Color(0xFF1E1E1E),
    champBord = Color(0xFF6A6A6A),
    champBordFocus = Color(0xFF6FA8FF),
    selection = Color(0xFF2F5FB3),
    selectionTexte = Color.White,
    coche = Color(0xFF63D45F),
    groupeBord = Color(0xFF4A4A4A),
    groupeTitre = Color(0xFF7DB2FF),
    tacheDegrade = listOf(Color(0xFF4A4A4A), Color(0xFF222222), Color(0xFF111111), Color(0xFF0A0A0A), Color(0xFF000000)),
    tacheBouton = Color(0xFF3A3A3A),
    tacheBoutonActif = Color(0xFF151515),
    zoneNotif = listOf(Color(0xFF2E3E52), Color(0xFF1C2838), Color(0xFF111A26)),
    demarrerDegrade = listOf(Color(0xFF5FC75A), Color(0xFF3C9E37), Color(0xFF2F8E2B), Color(0xFF3FA13A)),
    lien = Color(0xFF7DB2FF),
    erreur = Color(0xFFFF7070),
    bulleFond = Color(0xFF3A3826),
    bulleTexte = Color(0xFFF5F1C8),
    progression = listOf(Color(0xFFB6F2B4), Color(0xFF2FB62F), Color(0xFF2CA52C), Color(0xFF9EE59C)),
    enTeteAssistant = Color(0xFF202020),
    menuColonneDroite = Color(0xFF233448),
    contenuFond = Color(0xFF1E1E1E),
    voletDegrade = listOf(Color(0xFF2C3E5C), Color(0xFF1B2638)),
    panneauEnTete = listOf(Color(0xFF4A4A4A), Color(0xFF2E2E2E)),
    panneauEnTeteSpecial = listOf(Color(0xFF1C3E8A), Color(0xFF2F5FB3)),
    panneauCorps = Color(0xFF262B33),
    panneauTitre = Color(0xFF9CC3FF),
    sectionTitre = Color(0xFF9CC3FF),
    sectionTrait = Color(0xFF3F5F94),
    bordGris = Color(0xFF5A5A5A),
    ongletSelection = Color(0xFF8FD16E),
    boutonTitreDegrade = listOf(Color(0xFF6A6A6A), Color(0xFF3A3A3A), Color(0xFF242424), Color(0xFF333333)),
)

val LocalXp = staticCompositionLocalOf { XpBleu }

/** Accès à la palette courante : `Xp.couleurs.fond`. */
object Xp {
    val couleurs: XpPalette
        @Composable get() = LocalXp.current
}

@Composable
fun XpTheme(sombre: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val p = if (sombre) XpNoir else XpBleu
    // Schéma Material aligné sur la palette, pour les rares composants Material encore utilisés
    val schema = if (sombre) darkColorScheme(
        primary = p.groupeTitre, onPrimary = Color.Black,
        primaryContainer = p.selection, onPrimaryContainer = Color.White,
        secondaryContainer = p.selection, onSecondaryContainer = Color.White,
        background = p.fond, onBackground = p.texte, surface = p.fond, onSurface = p.texte,
        surfaceVariant = p.champFond, onSurfaceVariant = p.texteSecondaire,
        surfaceContainerHigh = p.champFond, error = p.erreur, outline = p.champBord,
    ) else lightColorScheme(
        primary = p.selection, onPrimary = Color.White,
        primaryContainer = Color(0xFFC1D2EE), onPrimaryContainer = Color.Black,
        secondaryContainer = Color(0xFFC1D2EE), onSecondaryContainer = Color.Black,
        background = p.fond, onBackground = p.texte, surface = p.fond, onSurface = p.texte,
        surfaceVariant = p.champFond, onSurfaceVariant = p.texteSecondaire,
        surfaceContainerHigh = Color.White, error = p.erreur, outline = p.champBord,
    )
    CompositionLocalProvider(LocalXp provides p) {
        MaterialTheme(colorScheme = schema, typography = typographiePixel(), content = content)
    }
}

/** Police pixel « Pixelify Sans » (licence SIL OFL, voir docs/licences), police variable de 400 à 700. */
@OptIn(ExperimentalTextApi::class)
@Composable
fun policePixel(): FontFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.Black).map { poids ->
        Font(
            Res.font.pixelify_sans,
            weight = poids,
            variationSettings = FontVariation.Settings(FontVariation.weight(poids.weight.coerceIn(400, 700))),
        )
    },
)

/** Typographie Material dont tous les styles utilisent la police pixel. */
@Composable
private fun typographiePixel(): Typography {
    val police = policePixel()
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = police),
        displayMedium = base.displayMedium.copy(fontFamily = police),
        displaySmall = base.displaySmall.copy(fontFamily = police),
        headlineLarge = base.headlineLarge.copy(fontFamily = police),
        headlineMedium = base.headlineMedium.copy(fontFamily = police),
        headlineSmall = base.headlineSmall.copy(fontFamily = police),
        titleLarge = base.titleLarge.copy(fontFamily = police),
        titleMedium = base.titleMedium.copy(fontFamily = police),
        titleSmall = base.titleSmall.copy(fontFamily = police),
        bodyLarge = base.bodyLarge.copy(fontFamily = police),
        bodyMedium = base.bodyMedium.copy(fontFamily = police),
        bodySmall = base.bodySmall.copy(fontFamily = police),
        labelLarge = base.labelLarge.copy(fontFamily = police),
        labelMedium = base.labelMedium.copy(fontFamily = police),
        labelSmall = base.labelSmall.copy(fontFamily = police),
    )
}
