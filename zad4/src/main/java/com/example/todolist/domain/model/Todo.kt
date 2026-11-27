package com.example.todolist.domain.model

// Доменная модель — не зависит от Room/Android
data class Todo(
    val id: Int = 0,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false
)
