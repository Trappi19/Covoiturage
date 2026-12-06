package fr.cesi.covoiturage.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import fr.cesi.covoiturage.data.session.SessionStore
import fr.cesi.covoiturage.ui.screens.ConnexionScreen
import fr.cesi.covoiturage.ui.screens.DemarrageScreen
import fr.cesi.covoiturage.ui.screens.InscriptionScreen
import fr.cesi.covoiturage.ui.screens.ModifierProfilScreen
import fr.cesi.covoiturage.ui.screens.PrincipalScreen
import fr.cesi.covoiturage.ui.screens.MesVehiculesScreen
import fr.cesi.covoiturage.ui.screens.VehiculeScreen
import fr.cesi.covoiturage.viewmodel.VehiculeViewModel
import androidx.navigation.toRoute
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable object RouteDemarrage
@Serializable object RouteConnexion
@Serializable object RouteInscription
@Serializable object RoutePrincipal
@Serializable object RouteModifierProfil
@Serializable object RouteVehicules
/** Ajout ([id] = -1) ou modification d'un véhicule. */
@Serializable data class RouteVehicule(val id: Int = VehiculeViewModel.NOUVEAU)

/** Remplace toute la pile de navigation par [route]. */
private fun NavHostController.reinitialiserVers(route: Any) = navigate(route) {
    popUpTo(graph.id) { inclusive = true }
    launchSingleTop = true
}

@Composable
fun AppNavigation(session: SessionStore = koinInject()) {
    val nav = rememberNavController()
    val messages = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val token by session.token.collectAsStateWithLifecycle()

    // Déconnexion ou token expiré : retour à l'écran de connexion depuis n'importe quel écran
    LaunchedEffect(token) {
        val destination = nav.currentBackStackEntry?.destination ?: return@LaunchedEffect
        val ecranPublic = destination.hasRoute(RouteConnexion::class) || destination.hasRoute(RouteInscription::class) ||
            destination.hasRoute(RouteDemarrage::class)
        if (token == null && !ecranPublic) nav.reinitialiserVers(RouteConnexion)
    }

    val retourAvecMessage: (String?) -> Unit = { message ->
        nav.popBackStack()
        message?.let { scope.launch { messages.showSnackbar(it) } }
    }

    // Ouverture d'écran : la nouvelle fenêtre « s'ouvre » (fondu + léger zoom) ; retour : elle se referme
    NavHost(
        nav,
        startDestination = RouteDemarrage,
        enterTransition = { fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.92f) },
        exitTransition = { fadeOut(tween(160)) },
        popEnterTransition = { fadeIn(tween(200)) },
        popExitTransition = { fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.92f) },
    ) {
        composable<RouteDemarrage> {
            DemarrageScreen(
                versConnexion = { nav.reinitialiserVers(RouteConnexion) },
                versAccueil = { nav.reinitialiserVers(RoutePrincipal) },
            )
        }
        composable<RouteConnexion> {
            ConnexionScreen(
                versAccueil = { nav.reinitialiserVers(RoutePrincipal) },
                versInscription = { nav.navigate(RouteInscription) },
            )
        }
        composable<RouteInscription> {
            InscriptionScreen(
                retour = { nav.popBackStack() },
                versAccueil = { nav.reinitialiserVers(RoutePrincipal) },
            )
        }
        composable<RoutePrincipal> {
            PrincipalScreen(
                messages = messages,
                versModifierProfil = { nav.navigate(RouteModifierProfil) },
                versVehicule = { nav.navigate(RouteVehicules) },
            )
        }
        composable<RouteModifierProfil> { ModifierProfilScreen(retour = retourAvecMessage) }
        composable<RouteVehicules> {
            MesVehiculesScreen(
                messages = messages,
                retour = { nav.popBackStack() },
                versAjouter = { nav.navigate(RouteVehicule()) },
                versModifier = { id -> nav.navigate(RouteVehicule(id)) },
            )
        }
        composable<RouteVehicule> { entree ->
            VehiculeScreen(vehiculeId = entree.toRoute<RouteVehicule>().id, retour = retourAvecMessage)
        }
    }
}
