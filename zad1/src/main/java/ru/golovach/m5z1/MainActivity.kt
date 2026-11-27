package ru.golovach.m5z1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Навигация между экранами
sealed interface Screen {
    data object List : Screen
    data object NewEntry : Screen
    data class Edit(val entry: DiaryEntry) : Screen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { DiaryApp() } } }
    }
}

@Composable
fun DiaryApp(vm: DiaryViewModel = viewModel()) {
    var screen by remember { mutableStateOf<Screen>(Screen.List) }
    val entries by vm.entries.collectAsStateWithLifecycle()
    when (val s = screen) {
        Screen.List -> ListScreen(entries, onAdd = { screen = Screen.NewEntry },
            onOpen = { screen = Screen.Edit(it) }, onDelete = { vm.delete(it) })
        Screen.NewEntry -> EntryScreen(null, onBack = { screen = Screen.List }) { t, x -> vm.save(t, x); screen = Screen.List }
        is Screen.Edit -> EntryScreen(s.entry, onBack = { screen = Screen.List }) { t, x -> vm.update(s.entry, t, x); screen = Screen.List }
    }
}

private val fmt = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("ru"))

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ListScreen(entries: List<DiaryEntry>, onAdd: () -> Unit, onOpen: (DiaryEntry) -> Unit, onDelete: (DiaryEntry) -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Личный дневник") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAdd, icon = { Icon(Icons.Default.Add, null) }, text = { Text("Новая запись") })
        }
    ) { pad ->
        if (entries.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(pad), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("У вас пока нет записей", style = MaterialTheme.typography.titleLarge)
                Text("Нажмите +, чтобы создать первую", color = MaterialTheme.colorScheme.outline, modifier = Modifier.padding(top = 8.dp))
            }
        } else LazyColumn(
            Modifier.padding(pad), contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(entries, key = { it.fileName }) { e ->
                var menu by remember { mutableStateOf(false) }
                Box {
                    Card(Modifier.fillMaxWidth().combinedClickable(onClick = { onOpen(e) }, onLongClick = { menu = true })) {
                        Column(Modifier.padding(14.dp)) {
                            Text(fmt.format(Date(e.timestamp)), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            if (e.title.isNotBlank()) Text(e.title, fontWeight = FontWeight.Bold)
                            Text(e.preview, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    // контекстное меню по долгому нажатию
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(text = { Text("Удалить") }, leadingIcon = { Icon(Icons.Default.Delete, null) },
                            onClick = { menu = false; onDelete(e) })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryScreen(entry: DiaryEntry?, onBack: () -> Unit, onSave: (String, String) -> Unit) {
    var title by remember { mutableStateOf(entry?.title ?: "") }
    var text by remember { mutableStateOf(entry?.text ?: "") }
    BackHandler(onBack = onBack)
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(if (entry == null) "Новая запись" else "Чтение / редактирование") },
            navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") } }
        )
    }) { pad ->
        Column(Modifier.padding(pad).padding(16.dp).fillMaxSize()) {
            entry?.let { Text("Создано: ${fmt.format(Date(it.timestamp))} • файл ${it.fileName}", style = MaterialTheme.typography.labelSmall) }
            OutlinedTextField(title, { title = it }, label = { Text("Заголовок (необязательно)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            OutlinedTextField(text, { text = it }, label = { Text("Текст заметки") },
                modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 8.dp))
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Назад") }
                Button(onClick = { onSave(title, text) }, enabled = text.isNotBlank(), modifier = Modifier.weight(1f)) {
                    Text(if (entry == null) "Сохранить запись" else "Сохранить", textAlign = TextAlign.Center)
                }
            }
        }
    }
}
