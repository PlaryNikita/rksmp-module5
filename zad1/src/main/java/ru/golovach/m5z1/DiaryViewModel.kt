package ru.golovach.m5z1

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class DiaryViewModel(app: Application) : AndroidViewModel(app) {

    private val dir: File = app.filesDir                 // приватная папка приложения
    private val _entries = MutableStateFlow<List<DiaryEntry>>(emptyList())
    val entries: StateFlow<List<DiaryEntry>> = _entries.asStateFlow()
    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    init {
        // ЕДИНСТВЕННОЕ полное сканирование папки — при запуске
        viewModelScope.launch {
            _entries.value = withContext(Dispatchers.IO) {
                dir.listFiles { f -> f.isFile && f.name.endsWith(".txt") }
                    .orEmpty()
                    .mapNotNull { parse(it) }
                    .sortedByDescending { it.timestamp }
            }
            _loaded.value = true
        }
    }

    // имя файла: timestamp_[заголовок].txt
    private fun parse(f: File): DiaryEntry? {
        val base = f.name.removeSuffix(".txt")
        val ts = base.substringBefore('_').toLongOrNull() ?: return null
        val title = base.substringAfter('_', "").replace('-', ' ')
        return DiaryEntry(f.name, ts, title, f.readText())
    }

    private fun safeTitle(title: String) =
        title.trim().take(40).replace(Regex("[^\\p{L}\\p{N} ]"), "").replace(' ', '-')

    fun save(title: String, text: String) = viewModelScope.launch {
        val ts = System.currentTimeMillis()
        val t = safeTitle(title)
        val name = if (t.isEmpty()) "$ts.txt" else "${ts}_$t.txt"
        withContext(Dispatchers.IO) { File(dir, name).writeText(text) }
        // добавляем вручную в начало списка — без пересканирования папки
        _entries.update { listOf(DiaryEntry(name, ts, t.replace('-', ' '), text)) + it }
    }

    fun update(entry: DiaryEntry, title: String, text: String) = viewModelScope.launch {
        val t = safeTitle(title)
        val newName = if (t.isEmpty()) "${entry.timestamp}.txt" else "${entry.timestamp}_$t.txt"
        withContext(Dispatchers.IO) {
            if (newName != entry.fileName) File(dir, entry.fileName).delete()
            File(dir, newName).writeText(text)
        }
        val updated = entry.copy(fileName = newName, title = t.replace('-', ' '), text = text)
        _entries.update { list -> list.map { if (it.fileName == entry.fileName) updated else it } }
    }

    fun delete(entry: DiaryEntry) = viewModelScope.launch {
        withContext(Dispatchers.IO) { File(dir, entry.fileName).delete() }
        // удаляем из текущего списка по имени файла — без пересканирования
        _entries.update { list -> list.filterNot { it.fileName == entry.fileName } }
    }
}
