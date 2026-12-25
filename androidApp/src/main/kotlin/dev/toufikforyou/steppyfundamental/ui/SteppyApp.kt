package dev.toufikforyou.steppyfundamental.ui

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.toufikforyou.steppyfundamental.store.AppStore
import dev.toufikforyou.steppyfundamental.ui.screens.AlgorithmScreen
import dev.toufikforyou.steppyfundamental.ui.screens.CodeScreen
import dev.toufikforyou.steppyfundamental.ui.screens.HomeScreen
import dev.toufikforyou.steppyfundamental.ui.screens.LanguagesScreen
import dev.toufikforyou.steppyfundamental.ui.screens.LessonScreen
import dev.toufikforyou.steppyfundamental.ui.screens.LevelScreen
import dev.toufikforyou.steppyfundamental.ui.screens.LinkedScreen
import dev.toufikforyou.steppyfundamental.ui.screens.ProblemScreen
import dev.toufikforyou.steppyfundamental.ui.screens.WatchScreen
import dev.toufikforyou.steppyfundamental.ui.screens.WelcomeScreen
import dev.toufikforyou.steppyfundamental.ui.theme.Steppy
import dev.toufikforyou.steppyfundamental.ui.theme.SteppyTheme
import kotlinx.serialization.Serializable

@Serializable data object WelcomeRoute
@Serializable data object LevelRoute
@Serializable data class LanguagesRoute(val stage: Int)
@Serializable data object HomeRoute
@Serializable data class LessonRoute(val id: String)
@Serializable data object ReviewRoute
@Serializable data class AlgorithmRoute(val id: String)
@Serializable data class ProblemRoute(val id: String)
@Serializable data class WatchRoute(val id: String)
@Serializable data class CodeRoute(val id: String)

@Composable
fun SteppyApp(app: AppStore) {
    val state = app.observe()
    SteppyTheme(state.speech) {
        val navigation = rememberNavController()
        val first: Any = remember { if (app.state.started) HomeRoute else WelcomeRoute }
        NavHost(
            navController = navigation,
            startDestination = first,
            modifier = Modifier.background(Steppy.colors.background),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
            popEnterTransition = { EnterTransition.None },
            popExitTransition = { ExitTransition.None },
        ) {
            composable<WelcomeRoute> {
                WelcomeScreen { speech ->
                    app.speak(speech)
                    navigation.navigate(LevelRoute)
                }
            }
            composable<LevelRoute> { LevelScreen { stage -> navigation.navigate(LanguagesRoute(stage)) } }
            composable<LanguagesRoute> { entry ->
                val stage = entry.toRoute<LanguagesRoute>().stage
                LanguagesScreen(app, first = stage > 0) {
                    if (stage > 0) {
                        app.begin(stage)
                        navigation.navigate(HomeRoute) { popUpTo(navigation.graph.id) { inclusive = true } }
                    } else {
                        navigation.popBackStack()
                    }
                }
            }
            composable<HomeRoute> { HomeScreen(app, state, navigation::open) }
            composable<LessonRoute> { entry ->
                LessonScreen(keep("lesson") { app.lesson(entry.toRoute<LessonRoute>().id) }, navigation::leave)
            }
            composable<ReviewRoute> { LessonScreen(keep("review") { app.review() }, navigation::leave) }
            composable<AlgorithmRoute> { entry -> AlgorithmScreen(app, app.algorithm(entry.toRoute<AlgorithmRoute>().id), navigation::leave) }
            composable<ProblemRoute> { entry ->
                val problem = app.problem(entry.toRoute<ProblemRoute>().id)
                if (problem.linked) LinkedScreen(app, state, problem, navigation::leave)
                else ProblemScreen(app, problem, navigation::open, navigation::leave)
            }
            composable<WatchRoute> { entry ->
                val id = entry.toRoute<WatchRoute>().id
                WatchScreen(app.problem(id), keep("watch") { app.problemPlayer(id) }, onCode = { navigation.open(CodeRoute(id)) }, onBack = navigation::leave)
            }
            composable<CodeRoute> { entry ->
                val id = entry.toRoute<CodeRoute>().id
                CodeScreen(app.problem(id), keep("code") { app.code(id) }, onDone = { navigation.popBackStack(HomeRoute, inclusive = false) }, onBack = navigation::leave)
            }
        }
    }
}

private fun NavHostController.open(route: Any) = navigate(route) { launchSingleTop = true }

private fun NavHostController.leave() {
    if (previousBackStackEntry != null) popBackStack()
}
