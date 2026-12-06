package fr.cesi.covoiturage.ui.xp

import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.TimeToLeave
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

data class XpTache(val titre: String, val icone: ImageVector, val couleurs: List<Color> = XpCouleursIcone.BLANC)

/** Barre des tâches : bouton « démarrer », une tâche par fenêtre, zone de notification avec horloge. */
@Composable
fun XpBarreDesTaches(
    taches: List<XpTache>,
    tacheActive: Int?,
    onTache: (Int) -> Unit,
    menuOuvert: Boolean,
    onDemarrer: () -> Unit,
    modifier: Modifier = Modifier,
    connecte: Boolean = true,
) {
    val c = Xp.couleurs
    Box(
        modifier.fillMaxWidth()
            .background(SolidColor(aplat(c.tacheDegrade)))
            .navigationBarsPadding(),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x88FFFFFF)))
        Row(Modifier.fillMaxWidth().height(52.dp), verticalAlignment = Alignment.CenterVertically) {
            BoutonDemarrer(menuOuvert, onDemarrer)
            Row(Modifier.weight(1f).padding(horizontal = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                taches.forEachIndexed { i, t -> BoutonTache(t, i == tacheActive, { onTache(i) }, Modifier.weight(1f)) }
            }
            ZoneNotification(connecte)
        }
    }
}

@Composable
private fun BoutonDemarrer(enfonce: Boolean, onClick: () -> Unit) {
    val c = Xp.couleurs
    val interaction = remember { MutableInteractionSource() }
    val appuye by interaction.collectIsPressedAsState()
    val forme = RectangleShape
    val bas = appuye || enfonce
    Row(
        Modifier.fillMaxHeight().clip(forme)
            .background(SolidColor(aplat(if (bas) c.demarrerDegrade.reversed().map { it.copy(red = it.red * 0.85f, green = it.green * 0.85f, blue = it.blue * 0.85f) } else c.demarrerDegrade)))
            .biseau(enfonce = bas, clair = Color(0x99FFFFFF), sombre = Color(0x99003300))
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClickLabel = if (enfonce) "Fermer le menu" else "Ouvrir le menu", onClick = onClick)
            .padding(start = 10.dp, end = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(28.dp).clip(CircleShape).background(SolidColor(aplat(listOf(Color(0xFFFFFFFF), Color(0xFFDDF2D6))))),
            contentAlignment = Alignment.Center,
        ) { XpIconeCouleur(Icons.Filled.TimeToLeave, XpCouleursIcone.ROUGE, Modifier.size(20.dp), ombre = false) }
        Spacer(Modifier.width(6.dp))
        Text(
            "démarrer",
            style = LocalTextStyle.current + TextStyle(
                color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic,
                shadow = Shadow(Color(0x99000000), Offset(1.5f, 1.5f), 0f),
            ),
        )
    }
}

@Composable
private fun BoutonTache(tache: XpTache, actif: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val c = Xp.couleurs
    val forme = RectangleShape
    val fond = if (actif) listOf(c.tacheBoutonActif, c.tacheBoutonActif.copy(alpha = 0.85f))
    else listOf(c.tacheBouton.copy(alpha = 1f), c.tacheBouton.copy(red = c.tacheBouton.red * 0.85f, green = c.tacheBouton.green * 0.85f))
    BoxWithConstraints(
        modifier.height(40.dp).clip(forme)
            .background(SolidColor(aplat(fond)))
            .biseau(enfonce = actif, clair = Color(0x77FFFFFF), sombre = Color(0x88001040))
            .clickable(role = Role.Tab, onClickLabel = tache.titre, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        // Grande police ou écran étroit : l'icône seule plutôt qu'un texte tronqué
        val avecTexte = maxWidth >= 96.dp
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (avecTexte) Arrangement.Start else Arrangement.Center) {
            XpIconeCouleur(tache.icone, tache.couleurs, Modifier.size(22.dp), ombre = false)
            if (avecTexte) Text(
                tache.titre, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                fontWeight = if (actif) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.padding(start = 6.dp),
            )
        }
    }
}

@Composable
private fun ZoneNotification(connecte: Boolean) {
    val c = Xp.couleurs
    var heure by remember { mutableStateOf(heureActuelle()) }
    LaunchedEffect(Unit) {
        while (true) {
            heure = heureActuelle()
            delay(10_000)
        }
    }
    Row(
        Modifier.fillMaxHeight().background(SolidColor(aplat(c.zoneNotif))).padding(start = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(1.dp).fillMaxHeight().background(Color(0x66000000)))
        Icon(
            if (connecte) Icons.Filled.Wifi else Icons.Filled.WifiOff,
            contentDescription = if (connecte) "Connecté au serveur" else "Serveur injoignable",
            tint = Color.White, modifier = Modifier.padding(start = 10.dp).size(18.dp),
        )
        Text(heure, color = Color.White, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 10.dp))
    }
}

private fun heureActuelle(): String {
    val t = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
    return "${t.hour.toString().padStart(2, '0')}:${t.minute.toString().padStart(2, '0')}"
}

// ---------------------------------------------------------------- Menu « démarrer »

/** Entrée du menu « démarrer ». */
data class XpEntreeMenu(
    val titre: String,
    val icone: ImageVector,
    val couleurs: List<Color> = XpCouleursIcone.BLEU,
    val detail: String? = null,
    val action: () -> Unit,
)

/**
 * Menu « démarrer » animé (glisse depuis la barre des tâches), à placer dans un Box plein écran
 * au-dessus du contenu et sous la barre des tâches : un toucher en dehors le ferme.
 */
@Composable
fun BoxScope.XpMenuDemarrer(
    visible: Boolean,
    nomUtilisateur: String,
    initiales: String,
    epingles: List<XpEntreeMenu>,
    raccourcis: List<XpEntreeMenu>,
    tousLesProgrammes: List<XpEntreeMenu>,
    onFermerSession: () -> Unit,
    onFermer: () -> Unit,
) {
    val c = Xp.couleurs
    // Zone transparente qui ferme le menu au toucher
    if (visible) Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onFermer))

    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(Alignment.BottomStart),
        enter = slideInVertically(tween(220, easing = FastOutSlowInEasing)) { it / 3 } + fadeIn(tween(180)),
        exit = slideOutVertically(tween(160)) { it / 4 } + fadeOut(tween(140)),
    ) {
        var tout by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(visible) { if (!visible) tout = false }
        val forme = RectangleShape
        Column(
            Modifier.widthIn(max = 400.dp).fillMaxWidth(0.94f)
                .ombreDure().clip(forme).border(1.dp, c.cadre, forme)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        ) {
            // En-tête utilisateur
            Row(
                Modifier.fillMaxWidth().background(SolidColor(aplat(c.titreDegrade))).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(48.dp).clip(RectangleShape)
                        .background(SolidColor(aplat(listOf(Color(0xFFFFC36B), Color(0xFFE8862A)))))
                        .border(2.dp, Color.White, RectangleShape),
                    contentAlignment = Alignment.Center,
                ) { Text(initiales, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp) }
                Text(
                    nomUtilisateur,
                    style = LocalTextStyle.current + TextStyle(color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp, shadow = Shadow(Color(0x99000000), Offset(1.5f, 1.5f), 0f)),
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(SolidColor(aplat(listOf(Color.Transparent, Color(0xFFF8B330), Color.Transparent)))))
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                // Colonne blanche : programmes épinglés ou « Tous les programmes »
                Column(Modifier.weight(1.15f).fillMaxHeight().background(c.contenuFond).padding(vertical = 6.dp)) {
                    AnimatedContent(
                        targetState = tout,
                        transitionSpec = {
                            if (targetState) slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
                            else slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
                        },
                        label = "programmes",
                    ) { afficherTout ->
                        Column {
                            if (afficherTout) {
                                tousLesProgrammes.forEach { EntreeMenu(it, grande = false, onFermer) }
                            } else {
                                epingles.forEach { EntreeMenu(it, grande = true, onFermer) }
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Box(Modifier.fillMaxWidth().padding(horizontal = 10.dp).height(1.dp).background(SolidColor(aplat(listOf(Color.Transparent, c.bordGris, Color.Transparent)))))
                    Row(
                        Modifier.fillMaxWidth().clickable(role = Role.Button) { tout = !tout }.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (tout) Arrangement.Start else Arrangement.End,
                    ) {
                        if (tout) FlecheVerte(Icons.AutoMirrored.Filled.ArrowBack)
                        Text(
                            if (tout) "Précédent" else "Tous les programmes", fontWeight = FontWeight.Bold, fontSize = 15.sp,
                            color = c.texte, modifier = Modifier.padding(horizontal = 8.dp),
                        )
                        if (!tout) FlecheVerte(Icons.AutoMirrored.Filled.ArrowForward)
                    }
                }
                // Colonne bleu clair : raccourcis système
                Column(
                    Modifier.weight(1f).fillMaxHeight().background(c.menuColonneDroite)
                        .border(width = 1.dp, color = Color(0x2295BDEE), shape = RectangleShape).padding(vertical = 6.dp),
                ) {
                    raccourcis.forEach { EntreeMenu(it, grande = false, onFermer, gras = true) }
                }
            }
            // Pied : fermer la session
            Row(
                Modifier.fillMaxWidth().background(SolidColor(aplat(c.titreDegrade))).padding(6.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                Row(
                    Modifier.clip(RectangleShape).clickable(role = Role.Button) { onFermer(); onFermerSession() }.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(30.dp).clip(RectangleShape).background(SolidColor(aplat(listOf(Color(0xFFFFD27A), Color(0xFFE89A1E)))))
                            .border(1.dp, Color.White, RectangleShape),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Key, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                    Text("Fermer la session", color = Color.White, fontSize = 15.sp, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun FlecheVerte(icone: ImageVector) {
    Box(
        Modifier.size(24.dp).clip(CircleShape).background(SolidColor(aplat(XpCouleursIcone.VERT))),
        contentAlignment = Alignment.Center,
    ) { Icon(icone, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp)) }
}

@Composable
private fun EntreeMenu(entree: XpEntreeMenu, grande: Boolean, onFermer: () -> Unit, gras: Boolean = grande) {
    val c = Xp.couleurs
    val interaction = remember { MutableInteractionSource() }
    val appuye by interaction.collectIsPressedAsState()
    Row(
        Modifier.fillMaxWidth()
            .background(if (appuye) c.selection else Color.Transparent)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button) { onFermer(); entree.action() }
            .padding(horizontal = 10.dp, vertical = if (grande) 9.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        XpIconeCouleur(entree.icone, entree.couleurs, Modifier.size(if (grande) 32.dp else 24.dp))
        Column(Modifier.padding(start = 10.dp)) {
            Text(entree.titre, fontSize = 15.sp, color = if (appuye) c.selectionTexte else c.texte, fontWeight = if (gras) FontWeight.Bold else FontWeight.Normal)
            entree.detail?.let { Text(it, fontSize = 12.sp, color = if (appuye) c.selectionTexte else c.texteSecondaire) }
        }
    }
}

// ---------------------------------------------------------------- Bureau

/** Icône du bureau : grande icône colorée + libellé blanc ombré, surlignée au toucher. */
@Composable
fun XpIconeBureau(titre: String, icone: ImageVector, couleurs: List<Color>, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val appuye by interaction.collectIsPressedAsState()
    val echelle by animateFloatAsState(if (appuye) 0.92f else 1f, label = "icone")
    Column(
        modifier.width(92.dp).graphicsLayer { scaleX = echelle; scaleY = echelle }
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        XpIconeCouleur(icone, couleurs, Modifier.size(48.dp))
        Text(
            titre,
            style = LocalTextStyle.current + TextStyle(color = Color.White, fontSize = 13.sp, textAlign = TextAlign.Center, shadow = Shadow(Color.Black, Offset(1.5f, 1.5f), 0f)),
            modifier = Modifier.padding(top = 4.dp).clip(RectangleShape).background(if (appuye) Color(0xFF316AC5) else Color.Transparent).padding(horizontal = 3.dp),
            maxLines = 2,
        )
    }
}
