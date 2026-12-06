package fr.cesi.covoiturage.ui.navigation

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
import fr.cesi.covoiturage.ui.screens.VehiculeScreen
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.koinInject

@Serializable object RouteDemarrage
@Serializable object RouteConnexion
@Serializable object RouteInscription
@Serializable object RoutePrincipal
@Serializable object RouteModifierProfil
@Serializable object RouteVehicule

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

    NavHost(nav, startDestination = RouteDemarrage) {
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
                versVehicule = { nav.navigate(RouteVehicule) },
            )
        }
        composable<RouteModifierProfil> { ModifierProfilScreen(retour = retourAvecMessage) }
        composable<RouteVehicule> { VehiculeScreen(retour = retourAvecMessage) }
    }
}
