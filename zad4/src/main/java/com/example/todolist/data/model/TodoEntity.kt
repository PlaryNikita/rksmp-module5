package com.example.todolist.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Таблица todos в SQLite (Room)
@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val isCompleted: Boolean
)
