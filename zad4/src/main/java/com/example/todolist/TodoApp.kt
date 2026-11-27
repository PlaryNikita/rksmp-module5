package com.example.todolist

import android.app.Application
import com.example.todolist.data.local.TodoDatabase
import com.example.todolist.data.preferences.UserPreferencesRepository
import com.example.todolist.data.repository.TodoRepositoryImpl
import com.example.todolist.domain.repository.TodoRepository

// Простой контейнер зависимостей (ручной DI)
class TodoApp : Application() {
    lateinit var repository: TodoRepository
    lateinit var preferences: UserPreferencesRepository

    override fun onCreate() {
        super.onCreate()
        preferences = UserPreferencesRepository(this)
        repository = TodoRepositoryImpl(this, TodoDatabase.get(this).todoDao(), preferences)
    }
}
