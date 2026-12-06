package com.project.alumi.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.project.alumi.core.ui.AlumiMotion
import com.project.alumi.feature.about.AboutScreen
import com.project.alumi.feature.about.AboutViewModel
import com.project.alumi.feature.importbook.ImportBookScreen
import com.project.alumi.feature.importbook.ImportBookViewModel
import com.project.alumi.feature.library.LibraryScreen
import com.project.alumi.feature.library.LibraryViewModel
import com.project.alumi.feature.reader.ReaderActions
import com.project.alumi.feature.reader.ReaderScreen
import com.project.alumi.feature.reader.ReaderViewModel
import com.project.alumi.feature.settings.SettingsScreen
import com.project.alumi.feature.settings.SettingsViewModel

@Composable
fun AlumiNavHost(
    navController: NavHostController = rememberNavController()
) {
    // Short fade with a small drift: enough to show where you went, never a show.
    val enter = tween<Float>(AlumiMotion.EnterMillis)
    val exit = tween<Float>(AlumiMotion.ExitMillis)
    NavHost(
        navController = navController,
        startDestination = AlumiDestination.Library.route,
        enterTransition = {
            fadeIn(enter) + slideIntoContainer(
                SlideDirection.Start,
                tween(AlumiMotion.EnterMillis),
                initialOffset = { it / 12 }
            )
        },
        exitTransition = { fadeOut(exit) },
        popEnterTransition = { fadeIn(enter) },
        popExitTransition = {
            fadeOut(exit) + slideOutOfContainer(
                SlideDirection.End,
                tween(AlumiMotion.ExitMillis),
                targetOffset = { it / 12 }
            )
        }
    ) {
        composable(AlumiDestination.Library.route) {
            val viewModel: LibraryViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LibraryScreen(
                state = state,
                onImportClick = { navController.navigate(AlumiDestination.ImportBook.route) },
                onBookClick = { book -> navController.navigate(AlumiDestination.Reader.route(book.id)) },
                onRemoveBook = viewModel::removeBook,
                onOpenSettings = { navController.navigate(AlumiDestination.Settings.route) },
                onOpenAbout = { navController.navigate(AlumiDestination.About.route) }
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
                actions = ReaderActions(
                    onNavigateBack = { navController.popBackStack() },
                    onToggleControls = viewModel::toggleControls,
                    onHideControls = viewModel::hideControls,
                    onSelectChapter = viewModel::selectChapter,
                    onPositionChanged = viewModel::onPositionChanged,
                    onConsumeJump = viewModel::consumeJump,
                    onOpenTocEntry = viewModel::openTocEntry,
                    onOpenLink = viewModel::openLink,
                    onToggleBookmark = viewModel::toggleBookmark,
                    onOpenBookmark = viewModel::openBookmark,
                    onRemoveBookmark = viewModel::removeBookmark,
                    onAddHighlight = viewModel::addHighlight,
                    onOpenHighlight = viewModel::openHighlight,
                    onOpenHighlightInText = viewModel::openHighlightInText,
                    onCloseHighlight = viewModel::closeHighlight,
                    onHighlightStyle = viewModel::setHighlightStyle,
                    onHighlightNote = viewModel::setHighlightNote,
                    onDeleteHighlight = viewModel::deleteHighlight
                )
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
                onNavigateBack = { navController.popBackStack() },
                onThemeSelected = viewModel::setTheme,
                onFontSelected = viewModel::setFont,
                onTextSizeChanged = viewModel::setTextSize,
                onMarginSelected = viewModel::setMargin,
                onReadingModeSelected = viewModel::setReadingMode,
                onResetDefaults = viewModel::resetDefaults
            )
        }
        composable(AlumiDestination.About.route) {
            val viewModel: AboutViewModel = hiltViewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            AboutScreen(state = state, onNavigateBack = { navController.popBackStack() })
        }
    }
}
