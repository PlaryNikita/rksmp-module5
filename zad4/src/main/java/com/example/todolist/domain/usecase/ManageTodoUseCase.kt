package com.example.todolist.domain.usecase

import com.example.todolist.domain.model.Todo
import com.example.todolist.domain.repository.TodoRepository

class AddTodoUseCase(private val repo: TodoRepository) {
    suspend operator fun invoke(title: String, description: String) {
        require(title.isNotBlank()) { "Название задачи не может быть пустым" }
        repo.add(Todo(title = title.trim(), description = description.trim()))
    }
}

class UpdateTodoUseCase(private val repo: TodoRepository) {
    suspend operator fun invoke(todo: Todo) = repo.update(todo)
}

class DeleteTodoUseCase(private val repo: TodoRepository) {
    suspend operator fun invoke(todo: Todo) = repo.delete(todo)
}
