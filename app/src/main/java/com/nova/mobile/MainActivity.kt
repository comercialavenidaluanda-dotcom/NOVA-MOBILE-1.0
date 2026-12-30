package com.nova.mobile

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Context.novaDataStore by preferencesDataStore(name = "nova_settings")
private val FavoriteAppsKey = stringSetPreferencesKey("favorite_apps")
private val NovaBlue = Color(0xFF1769E0)
private val NovaInk = Color(0xFF10213D)
private val NovaSurface = Color(0xFFF3F7FD)

private data class LaunchableApp(val label: String, val packageName: String, val icon: Drawable)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(13, 39, 83)
        window.navigationBarColor = android.graphics.Color.rgb(13, 39, 83)
        val apps = loadApps()
        val favorites = applicationContext.novaDataStore.data.map { it[FavoriteAppsKey] ?: emptySet() }
        setContent {
            val savedFavorites by favorites.collectAsState(initial = emptySet())
            MaterialTheme(colorScheme = lightColorScheme(primary = NovaBlue, background = NovaSurface, surface = Color.White)) {
                NovaHome(
                    apps = apps,
                    favorites = savedFavorites,
                    onLaunch = ::launchApp,
                    onToggleFavorite = { packageName ->
                        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                            applicationContext.novaDataStore.edit { preferences ->
                                val updated = (preferences[FavoriteAppsKey] ?: emptySet()).toMutableSet()
                                if (!updated.add(packageName)) updated.remove(packageName)
                                preferences[FavoriteAppsKey] = updated
                            }
                        }
                    }
                )
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun loadApps(): List<LaunchableApp> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .mapNotNull { info ->
                val activity = info.activityInfo ?: return@mapNotNull null
                LaunchableApp(info.loadLabel(packageManager).toString(), activity.packageName, info.loadIcon(packageManager))
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }

    private fun launchApp(packageName: String) {
        packageManager.getLaunchIntentForPackage(packageName)?.let(::startActivity)
    }
}

@Composable
private fun NovaHome(
    apps: List<LaunchableApp>,
    favorites: Set<String>,
    onLaunch: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showDrawer by remember { mutableStateOf(false) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(30_000)
        }
    }
    val filtered = apps.filter { it.label.contains(query, ignoreCase = true) }
        .sortedWith(compareByDescending<LaunchableApp> { it.packageName in favorites }.thenBy { it.label.lowercase() })
    val displayed = if (showDrawer || query.isNotBlank()) filtered else {
        val pinned = filtered.filter { it.packageName in favorites }
        if (pinned.isNotEmpty()) pinned.take(12) else filtered.take(8)
    }
    val date = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))
    val time = now.format(DateTimeFormatter.ofPattern("HH:mm"))

    Column(Modifier.fillMaxSize().background(NovaSurface)) {
        Column(
            Modifier.fillMaxWidth()
                .background(NovaInk, RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                .padding(horizontal = 22.dp, vertical = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("NOVA", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                    Text("A tua experiência começa aqui.", color = Color(0xFFBBD2F5), fontSize = 13.sp)
                }
                Icon(Icons.Default.Widgets, contentDescription = "NOVA", tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text(time, color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Light)
            Text(date.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                color = Color(0xFFBBD2F5), fontSize = 13.sp)
            Spacer(Modifier.height(18.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it; showDrawer = true },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("Pesquisar aplicações…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = NovaBlue,
                    unfocusedBorderColor = Color.Transparent
                )
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (showDrawer) "Todas as aplicações" else "Aplicações favoritas",
                fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NovaInk,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { showDrawer = !showDrawer; query = "" }) {
                Text(if (showDrawer) "Início" else "Ver todas")
            }
        }
        if (displayed.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("Nenhuma aplicação encontrada.", color = Color.Gray)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                contentPadding = PaddingValues(bottom = 18.dp)
            ) {
                items(displayed, key = { it.packageName }) { app ->
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Image(
                                bitmap = app.icon.toBitmap().asImageBitmap(),
                                contentDescription = app.label,
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                                    .clickable { onLaunch(app.packageName) }
                            )
                            IconButton(
                                onClick = { onToggleFavorite(app.packageName) },
                                modifier = Modifier.size(25.dp).offset(x = 8.dp, y = (-8).dp)
                            ) {
                                Icon(
                                    if (app.packageName in favorites) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = if (app.packageName in favorites) "Remover dos favoritos" else "Adicionar aos favoritos",
                                    tint = if (app.packageName in favorites) Color(0xFFFFB300) else Color(0xFF7890AD),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(7.dp))
                        Text(
                            app.label, color = NovaInk, fontSize = 11.sp, maxLines = 1,
                            modifier = Modifier.clickable { onLaunch(app.packageName) }
                        )
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)
                .clip(CircleShape).background(Color.White).padding(14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("NOVA MOBILE OS", color = NovaBlue, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text("Build 002", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

private fun Drawable.toBitmap(): Bitmap {
    val width = intrinsicWidth.coerceAtLeast(1)
    val height = intrinsicHeight.coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    setBounds(0, 0, width, height)
    draw(Canvas(bitmap))
    return bitmap
}
