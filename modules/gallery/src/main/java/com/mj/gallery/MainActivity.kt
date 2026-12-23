package com.mj.gallery

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.ContentUris
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.IntentSenderRequest
import androidx.compose.foundation.*
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.example.ui.theme.MJSharedLookTheme

data class Photo(val model: Any, val album: String, val name: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { MJSharedLookTheme { Gallery() } }
    }
}

fun loadPhotos(c: Context): List<Photo> = runCatching {
    val uri = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
    val cols = arrayOf("_id", "bucket_display_name", "_display_name")
    val list = mutableListOf<Photo>()
    c.contentResolver.query(uri, cols, null, null, "date_added DESC")?.use {
        while (it.moveToNext()) list += Photo(
            ContentUris.withAppendedId(uri, it.getLong(0)),
            it.getString(1) ?: "Other", it.getString(2) ?: "")
    }
    list.toList()
}.getOrDefault(emptyList())

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Gallery() {
    val c = LocalContext.current
    val prefs = remember { c.getSharedPreferences("mj", Context.MODE_PRIVATE) }
    var favs by remember { mutableStateOf(prefs.getStringSet("favs", emptySet())!!.toSet()) }
    var device by remember { mutableStateOf(emptyList<Photo>()) }
    var tab by remember { mutableIntStateOf(0) }   // Open directly to Photos
    var nav by remember { mutableIntStateOf(0) }
    var album by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf<String?>(null) }
    var open by remember { mutableStateOf<Any?>((c as? Activity)?.intent?.data) }
    var menu by remember { mutableStateOf(false) }

    val deleteLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { device = loadPhotos(c); open = null }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        device = loadPhotos(c)
    }
    LaunchedEffect(Unit) {
        ask.launch(when {
            Build.VERSION.SDK_INT >= 34 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
            Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
            else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        })
    }

    val all = device
    val shown = all.filter {
        (tab != 2 || it.model.toString() in favs) && (album == null || it.album == album) &&
            (query == null || it.name.contains(query!!, true) || it.album.contains(query!!, true))
    }
    val accent = MaterialTheme.colorScheme.primary
    val bg = listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background)
    val glass = MaterialTheme.colorScheme.surface
    val edge = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    fun go(t: Int) { tab = t; album = null; nav = if (t == 1) 1 else 0 }

    BackHandler(open != null || album != null || query != null) {
        when { open != null -> open = null; query != null -> query = null; else -> go(1) }
    }

    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(bg)).statusBarsPadding().animateContentSize()) {
        Row(Modifier.fillMaxWidth().padding(end = 6.dp), horizontalArrangement = Arrangement.End) {
            IconButton({ device = loadPhotos(c) }) { Icon(Icons.Filled.Refresh, "Refresh", tint = MaterialTheme.colorScheme.onSurface) }
            IconButton({ query = if (query == null) "" else null }) { Icon(Icons.Filled.Search, "Search", tint = MaterialTheme.colorScheme.onSurface) }
            IconButton({ c.startActivity(Intent().setClassName(c, "com.example.MainActivity").putExtra("com.example.OPEN_SETTINGS", true)) }) { Icon(Icons.Filled.Palette, "Look settings", tint = MaterialTheme.colorScheme.primary) }
            Box {
                IconButton({ menu = true }) { Icon(Icons.Filled.MoreVert, "Menu", tint = MaterialTheme.colorScheme.onSurface) }
                DropdownMenu(menu, { menu = false }) {
                    DropdownMenuItem(text = { Text("Look & feel settings") }, onClick = {
                        menu = false
                        c.startActivity(Intent().setClassName(c, "com.example.MainActivity").putExtra("com.example.OPEN_SETTINGS", true))
                    })
                }
            }
        }
        Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(androidx.compose.ui.res.painterResource(R.drawable.d_logo), null,
                Modifier.size(46.dp).clip(CircleShape))
            Column(Modifier.padding(start = 10.dp)) {
                Text("MJ Gallery", color = MaterialTheme.colorScheme.onSurface, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Your memories, beautifully organised", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
        }
        query?.let { q ->
            OutlinedTextField(q, { query = it }, Modifier.fillMaxWidth().padding(16.dp, 8.dp), placeholder = { Text("Search photos") }, singleLine = true)
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.padding(18.dp, 20.dp, 18.dp, 12.dp), horizontalArrangement = Arrangement.spacedBy(13.dp)) {
            listOf("Photos", "Albums", "Favorites").forEachIndexed { i, label ->
                Box(Modifier.weight(1f).height(42.dp).clip(CircleShape).background(if (tab == i) accent else glass)
                    .border(edge, CircleShape).clickable { go(i) }, Alignment.Center) {
                    Text(label, color = if (tab == i) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        val tile = RoundedCornerShape(10.dp)
        LazyVerticalGrid(GridCells.Fixed(3), Modifier.weight(1f).padding(horizontal = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (shown.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Outlined.PhotoLibrary, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(44.dp))
                        Spacer(Modifier.height(10.dp))
                        Text(if (device.isEmpty()) "No photos available" else "No matching photos", color = MaterialTheme.colorScheme.onSurface, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text("Allow photo access or refresh to load your device gallery.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = {
                            ask.launch(when {
                                Build.VERSION.SDK_INT >= 34 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
                                Build.VERSION.SDK_INT >= 33 -> arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
                                else -> arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                            })
                        }) { Text("Allow photo access") }
                    }
                }
            }
            if (tab == 1 && album == null && all.isNotEmpty()) {
                items(all.groupBy { it.album }.toList()) { (name, photos) ->
                    Box(Modifier.aspectRatio(.96f).clip(tile).animateItemPlacement().clickable { album = name }) {
                        AsyncImage(photos[0].model, name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        Text(
                            text = "$name (${photos.size})",
                            modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()
                                .background(Color.Black.copy(alpha = .45f)).padding(5.dp),
                            color = Color.White,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            } else items(shown) { p ->
                val key = p.model.toString()
                Box(Modifier.aspectRatio(.96f).clip(tile).animateItemPlacement().combinedClickable(
                    onClick = { open = p.model },
                    onLongClick = {
                        favs = if (key in favs) favs - key else favs + key
                        prefs.edit().putStringSet("favs", favs).apply()
                    })) {
                    AsyncImage(p.model, p.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                    IconButton(onClick = {
                        favs = if (key in favs) favs - key else favs + key
                        prefs.edit().putStringSet("favs", favs).apply()
                    }, modifier = Modifier.align(Alignment.TopEnd).padding(1.dp).size(34.dp)) {
                        Icon(if (key in favs) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, "Toggle favorite",
                            tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
        val navBg = MaterialTheme.colorScheme.surface
        val on = MaterialTheme.colorScheme.primary
        Row(Modifier.fillMaxWidth().background(navBg).navigationBarsPadding().padding(vertical = 10.dp)) {
            val items: List<Pair<String, ImageVector>> = listOf("Photos" to Icons.Filled.Image, "Albums" to Icons.Outlined.PhotoAlbum,
                "Favorites" to Icons.Filled.Favorite, "More" to Icons.Filled.MoreHoriz)
            items.forEachIndexed { i, (label, icon) ->
                val tint = if (nav == i) on else MaterialTheme.colorScheme.onSurfaceVariant
                Column(Modifier.weight(1f).clickable {
                    when (i) { 0 -> go(0); 1 -> go(1); 2 -> { go(2); nav = 2 }; else -> menu = true }
                }, horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(icon, null, tint = tint)
                    Text(label, color = tint, fontSize = 12.sp)
                }
            }
        }
    }
    open?.let { selected ->
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            AsyncImage(selected, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            Row(Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    val key = selected.toString()
                    favs = if (key in favs) favs - key else favs + key
                    prefs.edit().putStringSet("favs", favs).apply()
                }) { Icon(if (selected.toString() in favs) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder, "Favorite", tint = Color.White) }
                IconButton(onClick = {
                    (selected as? android.net.Uri)?.let { uri ->
                        runCatching {
                            val send = Intent(Intent.ACTION_SEND).setType("image/*").putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            c.startActivity(Intent.createChooser(send, "Share image"))
                        }
                    }
                }) { Icon(Icons.Filled.Share, "Share", tint = Color.White) }
                IconButton(onClick = {
                    (selected as? android.net.Uri)?.let { uri ->
                        runCatching { c.startActivity(Intent.createChooser(Intent(Intent.ACTION_EDIT).setDataAndType(uri, "image/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION), "Edit photo")) }
                    }
                }) { Icon(Icons.Filled.Edit, "Edit photo", tint = Color.White) }
                IconButton(onClick = {
                    (selected as? android.net.Uri)?.let { uri ->
                        runCatching {
                            if (Build.VERSION.SDK_INT >= 30) {
                                val request = MediaStore.createDeleteRequest(c.contentResolver, listOf(uri))
                                deleteLauncher.launch(IntentSenderRequest.Builder(request.intentSender).build())
                            } else {
                                c.contentResolver.delete(uri, null, null)
                                device = loadPhotos(c)
                                open = null
                            }
                        }
                    }
                }) { Icon(Icons.Filled.Delete, "Delete", tint = Color.White) }
                IconButton(onClick = { open = null }) { Icon(Icons.Filled.Close, "Close", tint = Color.White) }
            }
        }
    }
}
