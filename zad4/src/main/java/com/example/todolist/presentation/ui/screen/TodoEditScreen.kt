package com.example.todolist.presentation.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.todolist.domain.model.Todo

// Экран добавления (todo == null) и изменения задачи
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoEditScreen(todo: Todo?, onBack: () -> Unit, onSave: (title: String, description: String, completed: Boolean) -> Unit) {
    var title by remember(todo) { mutableStateOf(todo?.title ?: "") }
    var description by remember(todo) { mutableStateOf(todo?.description ?: "") }
    var completed by remember(todo) { mutableStateOf(todo?.isCompleted ?: false) }
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(if (todo == null) "Новая задача" else "Изменение задачи") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") } }
        )
    }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(title, { title = it }, label = { Text("Название") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(description, { description = it }, label = { Text("Описание") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            if (todo != null) Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(completed, { completed = it }); Text("Выполнена")
            }
            Button(onClick = { onSave(title, description, completed) }, enabled = title.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                Text("Сохранить")
            }
        }
    }
}
