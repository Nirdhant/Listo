package com.example.listo

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.listo.presentation.AddEditNoteScreen
import com.example.listo.presentation.AgentBottomSheet
import com.example.listo.presentation.HomeScreen
import com.example.listo.presentation.NoteViewModel
import org.koin.androidx.compose.koinViewModel

enum class Routes {
    HOME,
    ADD_EDIT_NOTE
}

@Composable
fun ListoNavigation() {
    val navController = rememberNavController()
    val viewModel: NoteViewModel = koinViewModel()
    val isAgentVisible by viewModel.isAgentVisible.collectAsState()

    if (isAgentVisible) {
        AgentBottomSheet(
            viewModel = viewModel,
            onDismiss = { viewModel.toggleAgentSheet(false) }
        )
    }
    NavHost(navController = navController, startDestination = Routes.HOME.name) {
        composable(Routes.HOME.name) {
            HomeScreen(
                viewModel = viewModel,
                onOpenAgentMode = { viewModel.toggleAgentSheet(true) },
                onNavigateToAddNote = { navController.navigate(Routes.ADD_EDIT_NOTE.name) },
                onNavigateToEditNote = { noteId ->
                    navController.navigate("${Routes.ADD_EDIT_NOTE.name}?noteId=$noteId")
                }
            )
        }
        composable(
            route = "${Routes.ADD_EDIT_NOTE.name}?noteId={noteId}",
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getLong("noteId") ?: -1L
            AddEditNoteScreen(
                viewModel = viewModel,
                noteId = if (noteId == -1L) null else noteId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
