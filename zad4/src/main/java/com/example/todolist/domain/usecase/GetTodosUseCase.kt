package com.example.todolist.domain.usecase

import com.example.todolist.domain.model.Todo
import com.example.todolist.domain.repository.TodoRepository
import kotlinx.coroutines.flow.Flow

class GetTodosUseCase(private val repo: TodoRepository) {
    operator fun invoke(): Flow<List<Todo>> = repo.observeTodos()
}

class GetTodoUseCase(private val repo: TodoRepository) {
    suspend operator fun invoke(id: Int): Todo? = repo.getTodo(id)
}

class ImportTodosUseCase(private val repo: TodoRepository) {
    suspend operator fun invoke(): Int = repo.importFromJsonOnce()
}
