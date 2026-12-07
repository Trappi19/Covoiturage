package fr.cesi.covoiturage.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.TimeToLeave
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.cesi.covoiturage.ui.components.BandeauErreur
import fr.cesi.covoiturage.ui.components.ChampMotDePasse
import fr.cesi.covoiturage.ui.components.ChampTexte
import fr.cesi.covoiturage.ui.components.DialogueServeur
import fr.cesi.covoiturage.ui.xp.XpCouleursIcone
import fr.cesi.covoiturage.ui.xp.XpIconeCouleur
import fr.cesi.covoiturage.ui.xp.XpSablier
import fr.cesi.covoiturage.ui.xp.biseau
import fr.cesi.covoiturage.viewmodel.ConnexionViewModel
import fr.cesi.covoiturage.viewmodel.ProfilViewModel
import org.koin.compose.viewmodel.koinViewModel

// Couleurs de l'écran d'accueil (identiques en mode clair et sombre)
private val BandeauFonce = Color(0xFF00309C)
private val FondAccueil = Color(0xFF5A7EDC)
private val TuileSelection = Color(0xFF2D53C2)
private val TexteClair = Color(0xFFDDE6FF)
private val Orange = Color(0xFFF5A623)

/** Connexion façon écran « Bienvenue » : bandeaux bleu foncé, vignettes d'utilisateur, bouton flèche vert. */
@Composable
fun ConnexionScreen(
    versAccueil: () -> Unit,
    versInscription: () -> Unit,
    vm: ConnexionViewModel = koinViewModel(),
    infos: ProfilViewModel = koinViewModel(),
) {
    val etat by vm.etat.collectAsStateWithLifecycle()
    val apiUrl by infos.apiUrl.collectAsStateWithLifecycle()
    var dialogueServeur by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(etat.connecte) { if (etat.connecte) versAccueil() }

    // Clavier ouvert : tout l'écran remonte au-dessus et le bandeau du bas est masqué pour laisser la place au formulaire
    val clavierOuvert = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    Column(Modifier.fillMaxSize().background(FondAccueil).imePadding()) {
        // Bandeau du haut
        Column(Modifier.fillMaxWidth().background(BandeauFonce).statusBarsPadding()) {
            Box(Modifier.fillMaxWidth().height(36.dp))
            Box(Modifier.fillMaxWidth().height(2.dp).background(Color.White))
            Box(Modifier.fillMaxWidth().height(2.dp).background(Orange))
        }

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        XpIconeCouleur(Icons.Filled.TimeToLeave, XpCouleursIcone.BLANC, Modifier.size(56.dp))
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(
                                "Covoiturage",
                                style = LocalTextStyle.current + TextStyle(
                                    color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic,
                                    shadow = Shadow(Color(0xFF0A246A), Offset(3f, 3f), 0f),
                                ),
                            )
                            Text("Édition Entreprise", color = Orange, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        "Pour commencer, saisissez vos identifiants",
                        color = Color.White, fontSize = 17.sp, modifier = Modifier.padding(top = 18.dp),
                    )
                    // Séparateur vertical de l'écran d'origine, ici horizontal (écran en portrait)
                    Box(Modifier.padding(top = 14.dp).fillMaxWidth().height(1.dp).background(Color(0x88FFFFFF)))
                }

                // Vignette de l'utilisateur sélectionné : formulaire de connexion
                Column(
                    Modifier.widthIn(max = 480.dp).fillMaxWidth().background(TuileSelection).border(1.dp, Color(0x88FFFFFF)).padding(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(Icons.Filled.TimeToLeave, XpCouleursIcone.ROUGE)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text("Salarié", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("Ouvrir ma session", color = TexteClair, fontSize = 14.sp)
                        }
                    }
                    ChampTexte(
                        etat.email, vm::modifierEmail, "Email professionnel :", erreur = etat.erreurEmail,
                        icone = Icons.Filled.Email, clavier = KeyboardType.Email, surFonce = true,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        ChampMotDePasse(
                            etat.motDePasse, vm::modifierMotDePasse, "Mot de passe :", erreur = etat.erreurMotDePasse,
                            icone = Icons.Filled.Lock, imeAction = ImeAction.Done, onIme = vm::connecter, surFonce = true,
                            modifier = Modifier.weight(1f),
                        )
                        BoutonFleche(etat.chargement, vm::connecter, Modifier.padding(start = 8.dp, bottom = if (etat.erreurMotDePasse != null) 26.dp else 4.dp))
                    }
                    etat.erreur?.let { BandeauErreur(it, Modifier.padding(top = 8.dp)) }
                }

                // Vignette « nouvel utilisateur »
                VignetteAction(
                    titre = "Nouvel utilisateur",
                    detail = "Créer un compte",
                    icone = Icons.Filled.PersonAdd,
                    couleurs = XpCouleursIcone.VERT,
                    onClick = versInscription,
                    modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                )
            }
        }

        // Bandeau du bas : serveur + message
        if (!clavierOuvert) Column(Modifier.fillMaxWidth().background(BandeauFonce).navigationBarsPadding()) {
            Box(Modifier.fillMaxWidth().height(2.dp).background(Orange))
            // Empilé verticalement : une adresse longue (https://…ts.net) ne doit pas écraser le texte voisin
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    Modifier.fillMaxWidth()
                        .clickable(role = Role.Button, onClickLabel = "Changer de serveur") { dialogueServeur = true }.padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(32.dp).background(Color(0xFFE2412A)).biseau(clair = Color(0x99FFFFFF), sombre = Color(0x99000000)),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Dns, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                    Column(Modifier.weight(1f).padding(start = 8.dp)) {
                        Text("Serveur", color = Color.White, fontSize = 15.sp)
                        Text(
                            apiUrl.removePrefix("http://").removePrefix("https://"),
                            color = TexteClair, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Text(
                    "Après l'ouverture de session, gérez votre profil et votre véhicule depuis le menu démarrer.",
                    color = TexteClair, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
    if (dialogueServeur) DialogueServeur(onFermer = { dialogueServeur = false })
}

/** Image de compte : carré coloré à bord blanc. */
@Composable
private fun Avatar(icone: ImageVector, couleurs: List<Color>) {
    Box(
        Modifier.size(56.dp).background(Color(0xFFFFE7B8)).border(3.dp, Color.White),
        contentAlignment = Alignment.Center,
    ) { XpIconeCouleur(icone, couleurs, Modifier.size(40.dp)) }
}

/** Gros bouton carré vert avec une flèche : valide la connexion. */
@Composable
private fun BoutonFleche(chargement: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val appuye by interaction.collectIsPressedAsState()
    Box(
        modifier.size(46.dp).background(if (appuye) Color(0xFF2F8E2B) else Color(0xFF3FA13A))
            .border(1.dp, Color(0xFF1E6B1B))
            .biseau(enfonce = appuye, clair = Color(0x99FFFFFF), sombre = Color(0x99003300))
            .clickable(interactionSource = interaction, indication = null, enabled = !chargement, role = Role.Button, onClickLabel = "Se connecter", onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (chargement) XpSablier(Modifier.size(24.dp), Color.White)
        else Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Se connecter", tint = Color.White, modifier = Modifier.size(28.dp))
    }
}

/** Vignette d'utilisateur cliquable (fond transparent, surlignée au toucher). */
@Composable
private fun VignetteAction(titre: String, detail: String, icone: ImageVector, couleurs: List<Color>, onClick: () -> Unit, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val appuye by interaction.collectIsPressedAsState()
    Row(
        modifier.background(if (appuye) TuileSelection else Color.Transparent)
            .border(1.dp, if (appuye) Color(0x88FFFFFF) else Color.Transparent)
            .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(icone, couleurs)
        Column(Modifier.padding(start = 12.dp)) {
            Text(titre, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = TexteClair, fontSize = 14.sp)
        }
    }
}
