package com.example.todolist.data.repository

import android.content.Context
import com.example.todolist.data.local.TodoDao
import com.example.todolist.data.model.TodoEntity
import com.example.todolist.data.preferences.UserPreferencesRepository
import com.example.todolist.domain.model.Todo
import com.example.todolist.domain.repository.TodoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray

private fun TodoEntity.toDomain() = Todo(id, title, description, isCompleted)
private fun Todo.toEntity() = TodoEntity(id, title, description, isCompleted)

class TodoRepositoryImpl(
    private val ctx: Context,
    private val dao: TodoDao,
    private val prefs: UserPreferencesRepository
) : TodoRepository {

    override fun observeTodos(): Flow<List<Todo>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override suspend fun getTodo(id: Int) = dao.getById(id)?.toDomain()
    override suspend fun add(todo: Todo) { dao.insert(todo.copy(id = 0).toEntity()) }
    override suspend fun update(todo: Todo) = dao.update(todo.toEntity())
    override suspend fun delete(todo: Todo) = dao.delete(todo.toEntity())

    // Разовый импорт задач из assets/todos.json в SQLite (флаг в DataStore)
    override suspend fun importFromJsonOnce(): Int = withContext(Dispatchers.IO) {
        if (prefs.isImported()) return@withContext 0
        val arr = JSONArray(ctx.assets.open("todos.json").bufferedReader().readText())
        val todos = (0 until arr.length()).map { i ->
            arr.getJSONObject(i).run {
                TodoEntity(getInt("id"), getString("title"), optString("description"), optBoolean("isCompleted"))
            }
        }
        dao.insertAll(todos)
        prefs.setImported()
        todos.size
    }
}
