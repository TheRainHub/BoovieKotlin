package com.example.boovie.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.boovie.presentation.edit.EditBookScreen
import com.example.boovie.presentation.home.HomeScreen
import com.example.boovie.presentation.notes.NotesScreen
import com.example.boovie.presentation.player.PlayerScreen
import com.example.boovie.presentation.search.SearchScreen


sealed class Screen(val route: String) {
    object Home   : Screen("home")
    object Search : Screen("search")
    object Notes  : Screen("notes")

    object Player : Screen("player/{audiobookId}") {
        fun createRoute(id: Long) = "player/$id"
    }

    object EditBook : Screen("edit/{audiobookId}") {
        fun createRoute(id: Long) = "edit/$id"
        const val NEW_BOOK_ID = -1L
        fun createRouteForNew() = "edit/$NEW_BOOK_ID"
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {

    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToPlayer = { id ->
                    navController.navigate(Screen.Player.createRoute(id))
                },
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.EditBook.createRoute(id))
                },
                onNavigateToEditNew = {
                    navController.navigate(Screen.EditBook.createRouteForNew())
                },
                navController = navController
            )
        }

        composable(Screen.Search.route) {
            SearchScreen(
                onNavigateToPlayer = { id ->
                    navController.navigate(Screen.Player.createRoute(id))
                },
                navController = navController
            )
        }

        composable(Screen.Notes.route) {
            NotesScreen(
                onNavigateToEdit = { id ->
                    navController.navigate(Screen.EditBook.createRoute(id))
                },
                navController = navController
            )
        }

        composable(
            route = Screen.Player.route,
            arguments = listOf(
                navArgument("audiobookId") {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("audiobookId") ?: 0L
            PlayerScreen(
                audiobookId = id,
                onNavigateBack = { navController.popBackStack() },
                navController = navController
            )
        }

        composable(
            route = Screen.EditBook.route,
            arguments = listOf(
                navArgument("audiobookId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("audiobookId") ?: Screen.EditBook.NEW_BOOK_ID
            EditBookScreen(
                audiobookId = id,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
