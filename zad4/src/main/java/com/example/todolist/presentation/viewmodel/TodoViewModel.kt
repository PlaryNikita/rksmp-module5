package com.example.todolist.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import com.example.todolist.TodoApp
import com.example.todolist.data.preferences.UserPreferencesRepository
import com.example.todolist.domain.model.Todo
import com.example.todolist.domain.usecase.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TodoUiState(
    val todos: List<Todo> = emptyList(),
    val completedColorEnabled: Boolean = false,
    val completedColor: Long = UserPreferencesRepository.DEFAULT_COLOR,
    val message: String? = null
)

class TodoViewModel(
    getTodos: GetTodosUseCase,
    private val getTodo: GetTodoUseCase,
    private val addTodo: AddTodoUseCase,
    private val updateTodo: UpdateTodoUseCase,
    private val deleteTodo: DeleteTodoUseCase,
    private val importTodos: ImportTodosUseCase,
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    private val message = MutableStateFlow<String?>(null)

    val state: StateFlow<TodoUiState> = combine(
        getTodos(), prefs.completedColorEnabled, prefs.completedColor, message
    ) { todos, enabled, color, msg -> TodoUiState(todos, enabled, color, msg) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TodoUiState())

    init {
        viewModelScope.launch {
            val n = importTodos()                    // разовый импорт из JSON
            if (n > 0) message.value = "Импортировано задач из JSON: $n"
        }
    }

    fun messageShown() { message.value = null }
    suspend fun load(id: Int) = getTodo(id)
    fun add(title: String, description: String) = viewModelScope.launch { addTodo(title, description) }
    fun save(todo: Todo) = viewModelScope.launch { updateTodo(todo) }
    fun toggle(todo: Todo) = viewModelScope.launch { updateTodo(todo.copy(isCompleted = !todo.isCompleted)) }
    fun delete(todo: Todo) = viewModelScope.launch { deleteTodo(todo) }
    fun setColorEnabled(v: Boolean) = viewModelScope.launch { prefs.setCompletedColorEnabled(v) }
    fun setColor(c: Long) = viewModelScope.launch { prefs.setCompletedColor(c) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TodoApp
                val repo = app.repository
                TodoViewModel(
                    GetTodosUseCase(repo), GetTodoUseCase(repo), AddTodoUseCase(repo), UpdateTodoUseCase(repo),
                    DeleteTodoUseCase(repo), ImportTodosUseCase(repo), app.preferences
                )
            }
        }
    }
}
