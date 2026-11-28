package com.tamarin.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.tamarin.app.R
import com.tamarin.app.ui.screens.ExerciseEditorScreen
import com.tamarin.app.ui.screens.HistoryScreen
import com.tamarin.app.ui.screens.ProgramDetailScreen
import com.tamarin.app.ui.screens.ProgramsScreen
import com.tamarin.app.ui.screens.SettingsScreen
import com.tamarin.app.ui.screens.WorkoutRoute

sealed class Destination(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
) {
    data object Programs : Destination("programs", R.string.nav_programs, Icons.Filled.FitnessCenter)
    data object History : Destination("history", R.string.nav_history, Icons.Filled.BarChart)
    data object Settings : Destination("settings", R.string.nav_settings, Icons.Filled.Settings)
}

private val bottomDestinations = listOf(
    Destination.Programs,
    Destination.History,
    Destination.Settings
)

object Routes {
    const val PROGRAM = "program/{programId}"
    const val EXERCISE = "exercise/{programId}/{exerciseId}"
    const val WORKOUT = "workout/{programId}"
    const val NEW_EXERCISE_ID = -1L

    fun program(programId: Long) = "program/$programId"

    fun workout(programId: Long) = "workout/$programId"

    fun exercise(programId: Long, exerciseId: Long?) =
        "exercise/$programId/${exerciseId ?: NEW_EXERCISE_ID}"
}

@Composable
fun AppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val showBottomBar = bottomDestinations.any { destination ->
        currentDestination?.hierarchy?.any { it.route == destination.route } == true
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomDestinations.forEach { destination ->
                        val selected = currentDestination
                            ?.hierarchy
                            ?.any { it.route == destination.route } == true

                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.startDestinationId) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(stringResource(destination.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Programs.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Destination.Programs.route) {
                ProgramsScreen(
                    onOpenProgram = { programId ->
                        navController.navigate(Routes.program(programId))
                    }
                )
            }
            composable(Destination.History.route) { HistoryScreen() }
            composable(Destination.Settings.route) { SettingsScreen() }

            composable(
                route = Routes.PROGRAM,
                arguments = listOf(navArgument("programId") { type = NavType.LongType })
            ) { entry ->
                val programId = entry.arguments?.getLong("programId") ?: 0L
                ProgramDetailScreen(
                    programId = programId,
                    onBack = { navController.popBackStack() },
                    onAddExercise = {
                        navController.navigate(Routes.exercise(programId, null))
                    },
                    onStartWorkout = { navController.navigate(Routes.workout(programId)) },
                    onEditExercise = { exerciseId ->
                        navController.navigate(Routes.exercise(programId, exerciseId))
                    }
                )
            }

            composable(
                route = Routes.WORKOUT,
                arguments = listOf(navArgument("programId") { type = NavType.LongType })
            ) { entry ->
                val programId = entry.arguments?.getLong("programId") ?: 0L
                WorkoutRoute(
                    programId = programId,
                    onExit = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.EXERCISE,
                arguments = listOf(
                    navArgument("programId") { type = NavType.LongType },
                    navArgument("exerciseId") { type = NavType.LongType }
                )
            ) { entry ->
                val programId = entry.arguments?.getLong("programId") ?: 0L
                val rawExerciseId = entry.arguments?.getLong("exerciseId") ?: Routes.NEW_EXERCISE_ID
                ExerciseEditorScreen(
                    programId = programId,
                    exerciseId = rawExerciseId.takeIf { it != Routes.NEW_EXERCISE_ID },
                    onDone = { navController.popBackStack() }
                )
            }
        }
    }
}
