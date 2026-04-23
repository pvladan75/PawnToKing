package com.program.pawntoking.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.program.pawntoking.ui.screens.ChessBoardScreen
import com.program.pawntoking.ui.screens.LessonBoardScreen
import com.program.pawntoking.ui.screens.ModuleSelectionScreen
import com.program.pawntoking.ui.viewmodel.ChessViewModel
import com.program.pawntoking.ui.viewmodel.GameViewModelFactory
import com.program.pawntoking.ui.viewmodel.LessonViewModel
import com.program.pawntoking.ui.viewmodel.ModuleViewModel
import kotlinx.coroutines.launch

@Composable
fun AppNavigation(factory: GameViewModelFactory) {
    val navController = rememberNavController()
    val scope = rememberCoroutineScope()

    NavHost(navController = navController, startDestination = "module_selection") {
        composable("module_selection") {
            val viewModel: ModuleViewModel = viewModel(factory = factory)
            ModuleSelectionScreen(
                viewModel = viewModel,
                onModuleClick = { moduleId ->
                    // For now, if moduleId is "lesson_mate", navigate to lesson_play
                    if (moduleId == "lesson_mate") {
                        navController.navigate("lesson_play/lesson_mate_in_2")
                    } else {
                        scope.launch {
                            val levelId = viewModel.getFirstLevelId(moduleId)
                            if (levelId != null) {
                                navController.navigate("chess_board/$levelId")
                            }
                        }
                    }
                }
            )
        }
        composable(
            route = "chess_board/{levelId}",
            arguments = listOf(navArgument("levelId") { type = NavType.StringType })
        ) { backStackEntry ->
            val levelId = backStackEntry.arguments?.getString("levelId") ?: return@composable
            val viewModel: ChessViewModel = viewModel(factory = factory)
            
            LaunchedEffect(levelId) {
                viewModel.loadLevel(levelId)
            }
            
            ChessBoardScreen(viewModel = viewModel)
        }
        composable(
            route = "lesson_play/{lessonId}",
            arguments = listOf(navArgument("lessonId") { type = NavType.StringType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getString("lessonId") ?: return@composable
            val viewModel: LessonViewModel = viewModel(factory = factory)
            
            LessonBoardScreen(
                viewModel = viewModel,
                lessonId = lessonId
            )
        }
    }
}
