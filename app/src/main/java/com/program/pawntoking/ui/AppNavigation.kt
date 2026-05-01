package com.program.pawntoking.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.program.pawntoking.ui.screens.*
import com.program.pawntoking.ui.viewmodel.*

@Composable
fun AppNavigation(factory: GameViewModelFactory) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "module_selection") {
        composable("module_selection") {
            val viewModel: ModuleViewModel = viewModel(factory = factory)
            val profileViewModel: ProfileViewModel = viewModel(factory = factory)
            val activeUser by profileViewModel.activeUser.collectAsState()

            ModuleSelectionScreen(
                viewModel = viewModel,
                activeUser = activeUser,
                onModuleClick = { moduleId ->
                    navController.navigate("subsection_selection/$moduleId")
                },
                onSettingsClick = {
                    navController.navigate("settings")
                },
                onHelpClick = {
                    navController.navigate("help")
                },
                onProfileClick = {
                    navController.navigate("profile")
                }
            )
        }

        composable("profile") {
            val viewModel: ProfileViewModel = viewModel(factory = factory)
            ProfileScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("help") {
            HelpScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable("settings") {
            val viewModel: SettingsViewModel = viewModel(factory = factory)
            SettingsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = "subsection_selection/{moduleId}",
            arguments = listOf(navArgument("moduleId") { type = NavType.StringType })
        ) { backStackEntry ->
            val moduleId = backStackEntry.arguments?.getString("moduleId") ?: return@composable
            val viewModel: SubsectionViewModel = viewModel(factory = factory)
            SubsectionSelectionScreen(
                viewModel = viewModel,
                moduleId = moduleId,
                onBackClick = { navController.popBackStack() },
                onLessonTheoryClick = { lessonId ->
                    navController.navigate("theory_view/$lessonId")
                },
                onLessonExerciseClick = { lessonId ->
                    navController.navigate("lesson_play/$lessonId")
                },
                onEndgameClick = { subsectionId ->
                    navController.navigate("endgame_play/$subsectionId")
                }
            )
        }

        composable(
            route = "endgame_play/{subsectionId}",
            arguments = listOf(navArgument("subsectionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subsectionId = backStackEntry.arguments?.getString("subsectionId") ?: return@composable
            val viewModel: EndgameViewModel = viewModel(factory = factory)
            
            EndgameBoardScreen(
                viewModel = viewModel,
                subsectionId = subsectionId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = "theory_view/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: return@composable
            val viewModel: TheoryViewModel = viewModel(factory = factory)
            TheoryScreen(
                viewModel = viewModel,
                lessonId = lessonId,
                onBackClick = { navController.popBackStack() },
                onStartExercise = { id ->
                    navController.navigate("lesson_play/$id")
                }
            )
        }

        composable(
            route = "lesson_play/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: return@composable
            val viewModel: LessonViewModel = viewModel(factory = factory)
            
            LessonBoardScreen(
                viewModel = viewModel,
                lessonId = lessonId,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = "chess_board/{levelId}",
            arguments = listOf(navArgument("levelId") { type = NavType.StringType })
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getString("levelId") ?: return@composable
            val viewModel: ChessViewModel = viewModel(factory = factory)
            
            ChessBoardScreen(viewModel = viewModel)
        }
    }
}
