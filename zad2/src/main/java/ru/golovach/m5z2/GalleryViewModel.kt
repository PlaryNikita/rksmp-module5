package ru.golovach.m5z2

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

}
