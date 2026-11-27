package com.example.todolist.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todolist.domain.model.Todo
import com.example.todolist.presentation.ui.screen.TodoEditScreen
import com.example.todolist.presentation.ui.screen.TodoListScreen
import com.example.todolist.presentation.viewmodel.TodoViewModel

object Routes {
    const val LIST = "list"
    const val ADD = "add"
    const val EDIT = "edit/{id}"
    fun edit(id: Int) = "edit/$id"
}

@Composable
fun NavGraph(vm: TodoViewModel) {
    val nav = rememberNavController()
    val state by vm.state.collectAsStateWithLifecycle()
    NavHost(nav, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            TodoListScreen(
                state = state,
                onAdd = { nav.navigate(Routes.ADD) },
                onOpen = { nav.navigate(Routes.edit(it.id)) },
                onToggle = vm::toggle,
                onDelete = vm::delete,
                onColorEnabled = vm::setColorEnabled,
                onColor = vm::setColor,
                onMessageShown = vm::messageShown
            )
        }
        composable(Routes.ADD) {
            TodoEditScreen(null, onBack = { nav.popBackStack() }) { t, d, _ -> vm.add(t, d); nav.popBackStack() }
        }
        composable(Routes.EDIT, arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
            val id = entry.arguments?.getInt("id") ?: 0
            val todo by produceState<Todo?>(null, id) { value = vm.load(id) }
            todo?.let { t ->
                TodoEditScreen(t, onBack = { nav.popBackStack() }) { title, d, c ->
                    vm.save(t.copy(title = title, description = d, isCompleted = c)); nav.popBackStack()
                }
            }
        }
    }
}
