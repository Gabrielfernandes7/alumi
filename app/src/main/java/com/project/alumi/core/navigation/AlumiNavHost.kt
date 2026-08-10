package com.project.alumi.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.project.alumi.feature.about.AboutScreen
import com.project.alumi.feature.importbook.ImportBookScreen
import com.project.alumi.feature.importbook.ImportBookViewModel
import com.project.alumi.feature.library.LibraryScreen
import com.project.alumi.feature.library.LibraryViewModel
import com.project.alumi.feature.reader.ReaderScreen
import com.project.alumi.feature.reader.ReaderViewModel
import com.project.alumi.feature.settings.SettingsScreen
import com.project.alumi.feature.settings.SettingsViewModel
import com.project.alumi.feature.about.AboutViewModel

@Composable
fun AlumiNavHost(
    navController: NavHostController = rememberNavController()
) {
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    NavHost(
        navController = navController,
        startDestination = AlumiDestination.Library.route,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(durationMillis = 280)
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = tween(durationMillis = 280)
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(durationMillis = 280)
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = tween(durationMillis = 280)
            )
        }
    ) {
        composable(AlumiDestination.Library.route) {
            val viewModel: LibraryViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LibraryScreen(
                state = state,
                onImportClick = { navController.navigate(AlumiDestination.ImportBook.route) },
                onBookClick = { book -> navController.navigate("reader/${book.id}") },
                onRemoveBook = viewModel::removeBook,
                bottomBar = {
                    AlumiNavigationBar(currentRoute) { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(AlumiDestination.Library.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
        composable(
            route = AlumiDestination.Reader.route,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) {
            val viewModel: ReaderViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            ReaderScreen(
                state = state,
                onNavigateBack = { navController.popBackStack() },
                onToggleControls = viewModel::toggleControls,
                onSelectChapter = viewModel::selectChapter,
                onPositionChanged = viewModel::onPositionChanged
            )
        }
        composable(AlumiDestination.ImportBook.route) {
            val viewModel: ImportBookViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            ImportBookScreen(
                state = state,
                onNavigateBack = { navController.popBackStack() },
                onUriSelected = { uri ->
                    viewModel.importUri(uri) { navController.popBackStack() }
                }
            )
        }
        composable(AlumiDestination.Settings.route) {
            val viewModel: SettingsViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            SettingsScreen(
                state = state,
                bottomBar = {
                    AlumiNavigationBar(currentRoute) { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(AlumiDestination.Library.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
        composable(AlumiDestination.About.route) {
            val viewModel: AboutViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            AboutScreen(
                state = state,
                bottomBar = {
                    AlumiNavigationBar(currentRoute) { destination ->
                        navController.navigate(destination.route) {
                            popUpTo(AlumiDestination.Library.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}
