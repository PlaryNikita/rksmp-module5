package ru.golovach.m5z3

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { GalleryApp() } } }
    }
}

// загрузка уменьшенной копии фото (без сторонних библиотек)
@Composable
fun rememberBitmap(file: File, maxSize: Int): ImageBitmap? {
    val bmp by produceState<ImageBitmap?>(null, file, file.lastModified()) {
        value = withContext(Dispatchers.IO) {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, opts)
            var sample = 1
            while (opts.outWidth / (sample * 2) >= maxSize && opts.outHeight / (sample * 2) >= maxSize) sample *= 2
            BitmapFactory.decodeFile(file.absolutePath, BitmapFactory.Options().apply { inSampleSize = sample })?.asImageBitmap()
        }
    }
    return bmp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryApp(vm: GalleryViewModel = viewModel()) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    var opened by remember { mutableStateOf<File?>(null) }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok -> vm.onPhotoTaken(ok) }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) camera.launch(vm.createPhotoUri())
        else scope.launch { snackbar.showSnackbar("Без разрешения CAMERA сделать фото нельзя") }
    }
    fun takePhoto() {
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
            camera.launch(vm.createPhotoUri())
        else cameraPermission.launch(Manifest.permission.CAMERA)
    }
    fun export(f: File) = scope.launch {
        val ok = vm.exportToGallery(f)
        snackbar.showSnackbar(if (ok) "Фото добавлено в галерею" else "Не удалось экспортировать фото")
    }

    opened?.let { file ->
        BackHandler { opened = null }
        Scaffold(
            topBar = {
                TopAppBar(title = { Text(file.name) },
                    navigationIcon = { IconButton(onClick = { opened = null }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад") } })
            },
            snackbarHost = { SnackbarHost(snackbar) }
        ) { pad ->
            Column(Modifier.padding(pad).fillMaxSize().background(Color.Black), horizontalAlignment = Alignment.CenterHorizontally) {
                rememberBitmap(file, 1600)?.let {
                    Image(it, null, contentScale = ContentScale.Fit, modifier = Modifier.weight(1f).fillMaxWidth())
                }
                Button(onClick = { export(file) }, modifier = Modifier.padding(16.dp)) {
                    Icon(Icons.Default.Share, null); Text("  Экспорт в галерею")
                }
            }
        }
        return
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Моя фотогалерея") }) },
        floatingActionButton = {
            if (vm.photos.isNotEmpty())
                ExtendedFloatingActionButton(onClick = ::takePhoto, icon = { Icon(Icons.Default.Add, null) }, text = { Text("Сделать фото") })
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { pad ->
        if (vm.photos.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(pad), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("У вас пока нет фото", style = MaterialTheme.typography.titleLarge)
                Button(onClick = ::takePhoto, modifier = Modifier.padding(top = 16.dp)) { Text("Сделать первое фото") }
            }
        } else LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.padding(pad),
            contentPadding = PaddingValues(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(vm.photos, key = { it.name }) { f ->
                Box(Modifier.aspectRatio(1f).background(Color.LightGray).clickable { opened = f }) {
                    rememberBitmap(f, 300)?.let { Image(it, f.name, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize()) }
                    var menu by remember { mutableStateOf(false) }
                    Box(Modifier.align(Alignment.TopEnd)) {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, "Меню", tint = Color.White) }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(text = { Text("Экспорт в галерею") }, onClick = { menu = false; export(f) })
                        }
                    }
                }
            }
        }
    }
}
