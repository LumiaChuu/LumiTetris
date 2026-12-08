package com.lumify.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.navigation
import com.lumify.app.ui.screens.AlarmsScreen
import com.lumify.app.ui.screens.ChatScreen
import com.lumify.app.ui.screens.HomeScreen
import com.lumify.app.ui.screens.NotesScreen
import com.lumify.app.ui.screens.TetrisScreen
import com.lumify.app.ui.screens.TodosScreen

sealed interface Route {
    data object Home : Route
    data object Notes : Route
    data object Alarms : Route
    data object Todos : Route
    data object Chat : Route
    data object Tetris : Route

    val route: String
        get() = when (this) {
            Home -> "home"
            Notes -> "notes"
            Alarms -> "alarms"
            Todos -> "todos"
            Chat -> "chat"
            Tetris -> "tetris"
        }
}

@Composable
fun LumiFYNavHost() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()

    Scaffold {
        innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Route.Home.route,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable(Route.Home.route) { HomeScreen(navController) }
                composable(Route.Notes.route) { NotesScreen() }
                composable(Route.Alarms.route) { AlarmsScreen() }
                composable(Route.Todos.route) { TodosScreen() }
                composable(Route.Chat.route) { ChatScreen() }
                composable(Route.Tetris.route) { TetrisScreen() }
            }
    }
}
