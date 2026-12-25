package dev.toufikforyou.steppyfundamental.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.toufikforyou.steppyfundamental.store.AppStore
import dev.toufikforyou.steppyfundamental.ui.screens.AlgorithmScreen
import dev.toufikforyou.steppyfundamental.ui.screens.HomeScreen
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.SteppyTheme
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data class AlgorithmRoute(val id: String)

@Composable
fun SteppyApp(app: AppStore) {
    val state = app.observe()
    SteppyTheme(state.speech) {
        val navigation = rememberNavController()
        NavHost(
            navController = navigation,
            startDestination = HomeRoute,
            modifier = Modifier.background(Steppy.colors.background),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
        ) {
            composable<HomeRoute> { HomeScreen(app, navigation::open) }
            composable<AlgorithmRoute> { entry -> AlgorithmScreen(app, app.algorithm(entry.toRoute<AlgorithmRoute>().id), navigation::leave) }
        }
    }
}

private fun NavHostController.open(route: Any) = navigate(route) { launchSingleTop = true }

private fun NavHostController.leave() {
    if (previousBackStackEntry != null) popBackStack()
}
