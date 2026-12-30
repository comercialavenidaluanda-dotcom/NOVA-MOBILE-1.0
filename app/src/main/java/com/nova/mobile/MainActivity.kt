package com.nova.mobile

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

private val NovaBlue = Color(0xFF1769E0)
private val NovaInk = Color(0xFF10213D)
private val NovaSurface = Color(0xFFF3F7FD)

private data class LaunchableApp(
    val label: String,
    val packageName: String,
    val icon: Drawable
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(13, 39, 83)
        window.navigationBarColor = android.graphics.Color.rgb(13, 39, 83)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = NovaBlue, background = NovaSurface, surface = Color.White)) {
                NovaHome(apps = loadApps(), onLaunch = ::launchApp)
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
private fun NovaHome(apps: List<LaunchableApp>, onLaunch: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var showDrawer by remember { mutableStateOf(false) }
    val filtered = apps.filter { it.label.contains(query, ignoreCase = true) }
    val displayed = if (showDrawer || query.isNotBlank()) filtered else filtered.take(8)

    Column(Modifier.fillMaxSize().background(NovaSurface)) {
        Column(
            Modifier.fillMaxWidth()
                .background(NovaInk, RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                .padding(horizontal = 22.dp, vertical = 26.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("NOVA", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                    Text("A tua experiência começa aqui.", color = Color(0xFFBBD2F5), fontSize = 13.sp)
                }
                Icon(Icons.Default.Widgets, contentDescription = "NOVA", tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(22.dp))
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
            Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (showDrawer) "Todas as aplicações" else "Aplicações favoritas", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = NovaInk, modifier = Modifier.weight(1f))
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
                        Modifier.fillMaxWidth().clickable { onLaunch(app.packageName) }.padding(vertical = 12.dp, horizontal = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            bitmap = app.icon.toBitmap().asImageBitmap(),
                            contentDescription = app.label,
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(7.dp))
                        Text(app.label, color = NovaInk, fontSize = 11.sp, maxLines = 1)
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
            Text("Build 001", color = Color.Gray, fontSize = 12.sp)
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
