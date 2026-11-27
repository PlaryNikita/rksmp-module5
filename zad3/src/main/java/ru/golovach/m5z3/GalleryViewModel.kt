package ru.golovach.m5z3

import android.app.Application
import android.content.ContentValues
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.runtime.mutableStateListOf
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class GalleryViewModel(private val app: Application) : AndroidViewModel(app) {

    // External App-specific Storage: /Android/data/<package>/files/Pictures
    private val dir: File get() = app.getExternalFilesDir(Environment.DIRECTORY_PICTURES)!!
    val photos = mutableStateListOf<File>()
    private var pending: File? = null

    init { scan() }

    // сканирование папки: при запуске и после добавления нового фото
    fun scan() {
        photos.clear()
        photos.addAll(dir.listFiles { f -> f.extension == "jpg" && f.length() > 0 }.orEmpty().sortedByDescending { it.name })
    }

    // создаём пустой файл IMG_yyyyMMdd_HHmmss.jpg и content:// URI для камеры
    fun createPhotoUri(): Uri {
        val name = "IMG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.jpg"
        val file = File(dir, name).also { it.createNewFile() }
        pending = file
        return FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file)
    }

    fun onPhotoTaken(success: Boolean) {
        if (!success) pending?.delete()
        pending = null
        scan()
    }

    // Экспорт копии в общую галерею через MediaStore (разрешения на Android 10+ не нужны)
    suspend fun exportToGallery(file: File): Boolean = withContext(Dispatchers.IO) {
        val resolver = app.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, file.name)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= 29) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/MyGallery")
                put(MediaStore.Images.Media.IS_PENDING, 1)        // файл скрыт, пока пишется
            }
        }
        val collection = if (Build.VERSION.SDK_INT >= 29)
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val uri = resolver.insert(collection, values) ?: return@withContext false
        try {
            resolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
            if (Build.VERSION.SDK_INT >= 29) {
                values.clear(); values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)          // теперь фото видно в галерее
            }
            true
        } catch (e: Exception) {
            resolver.delete(uri, null, null); false
        }
    }
}
