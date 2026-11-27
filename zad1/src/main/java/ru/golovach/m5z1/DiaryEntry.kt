package ru.golovach.m5z1

// Одна запись дневника = один файл в context.filesDir
data class DiaryEntry(
    val fileName: String,   // уникальный идентификатор: timestamp_[заголовок].txt
    val timestamp: Long,    // время создания (из имени файла)
    val title: String,
    val text: String
) {
    val preview: String get() = text.replace('\n', ' ').let { if (it.length > 40) it.take(40) + "…" else it }
}
