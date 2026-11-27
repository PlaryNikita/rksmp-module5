package com.example.todolist.presentation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.todolist.presentation.ui.component.TodoItem
import com.example.todolist.presentation.viewmodel.TodoUiState
import com.example.todolist.domain.model.Todo

val PALETTE = listOf(0xFFC8E6C9, 0xFFBBDEFB, 0xFFFFF9C4, 0xFFF8BBD0, 0xFFE1BEE7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    state: TodoUiState,
    onAdd: () -> Unit,
    onOpen: (Todo) -> Unit,
    onToggle: (Todo) -> Unit,
    onDelete: (Todo) -> Unit,
    onColorEnabled: (Boolean) -> Unit,
    onColor: (Long) -> Unit,
    onMessageShown: () -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    var paletteMenu by remember { mutableStateOf(false) }
    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); onMessageShown() }
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TodoList") },
                actions = {
                    // управляющий элемент в TopAppBar: «Цвет завершённых»
                    Text("Цвет завершённых", style = MaterialTheme.typography.labelMedium)
                    Switch(
                        checked = state.completedColorEnabled, onCheckedChange = onColorEnabled,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    Box {
                        IconButton(onClick = { paletteMenu = true }) { Icon(Icons.Default.MoreVert, "Выбор цвета") }
                        DropdownMenu(expanded = paletteMenu, onDismissRequest = { paletteMenu = false }) {
                            PALETTE.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(if (c == state.completedColor) "Выбран" else "") },
                                    leadingIcon = {
                                        Box(Modifier.size(28.dp).clip(CircleShape).background(Color(c)).border(1.dp, Color.Gray, CircleShape))
                                    },
                                    onClick = { onColor(c); onColorEnabled(true); paletteMenu = false }
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = { FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, "Добавить") } },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { pad ->
        if (state.todos.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(pad), contentAlignment = Alignment.Center) { Text("Задач нет. Нажмите +") }
        } else LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val done = state.todos.count { it.isCompleted }
                Text("Всего: ${state.todos.size}, выполнено: $done", style = MaterialTheme.typography.labelLarge)
            }
            items(state.todos, key = { it.id }) { t ->
                TodoItem(
                    todo = t,
                    completedColor = if (state.completedColorEnabled) Color(state.completedColor) else null,
                    onToggle = { onToggle(t) }, onClick = { onOpen(t) }, onDelete = { onDelete(t) }
                )
            }
        }
    }
}
