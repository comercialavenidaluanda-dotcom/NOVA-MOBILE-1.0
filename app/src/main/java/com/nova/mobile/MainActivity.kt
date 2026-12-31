package com.nova.mobile

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.provider.Settings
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
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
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
import java.net.URL
import org.json.JSONObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Context.novaDataStore by preferencesDataStore(name = "nova_settings")
private val FavoriteAppsKey = stringSetPreferencesKey("favorite_apps")
private val AutoUpdateKey = androidx.datastore.preferences.core.booleanPreferencesKey("auto_update_checks")
private val WifiOnlyKey = androidx.datastore.preferences.core.booleanPreferencesKey("wifi_only_updates")
private val UpdateChannelKey = androidx.datastore.preferences.core.stringPreferencesKey("update_channel")
private val NovaBlue = Color(0xFF1769E0)
private val NovaInk = Color(0xFF10213D)
private val NovaSurface = Color(0xFFF3F7FD)

internal data class LaunchableApp(val label: String, val packageName: String, val icon: Drawable)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(13, 39, 83)
        window.navigationBarColor = android.graphics.Color.rgb(13, 39, 83)
        val apps = loadApps()
        val favorites = applicationContext.novaDataStore.data.map { it[FavoriteAppsKey] ?: emptySet() }
        val settings = applicationContext.novaDataStore.data.map { prefs ->
            Triple(prefs[AutoUpdateKey] ?: true, prefs[WifiOnlyKey] ?: true, prefs[UpdateChannelKey] ?: "Stable")
        }
        setContent {
            val savedFavorites by favorites.collectAsState(initial = emptySet())
            val savedSettings by settings.collectAsState(initial = Triple(true, true, "Stable"))
            MaterialTheme(colorScheme = lightColorScheme(primary = NovaBlue, background = NovaSurface, surface = Color.White)) {
                NovaHome(
                    apps = apps,
                    favorites = savedFavorites,
                    autoUpdate = savedSettings.first,
                    wifiOnly = savedSettings.second,
                    updateChannel = savedSettings.third,
                    onSettingsChange = { auto, wifi, channel ->
                        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                            applicationContext.novaDataStore.edit { prefs ->
                                prefs[AutoUpdateKey] = auto
                                prefs[WifiOnlyKey] = wifi
                                prefs[UpdateChannelKey] = channel
                            }
                        }
                    },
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
    autoUpdate: Boolean,
    wifiOnly: Boolean,
    updateChannel: String,
    onSettingsChange: (Boolean, Boolean, String) -> Unit,
    onLaunch: (String) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showDrawer by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showLife by remember { mutableStateOf(false) }
    var showPersonalization by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val experiencePrefs = remember { context.getSharedPreferences("nova_experience", 0) }
    var showAssistant by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    var showNetwork by remember { mutableStateOf(false) }
    var showSmart by remember { mutableStateOf(false) }
    var showFirstSetup by remember { mutableStateOf(!experiencePrefs.getBoolean("first_setup_completed", false)) }
    var selectedAccent by remember { mutableStateOf(experiencePrefs.getString("accent", "#1769E0") ?: "#1769E0") }
    var wallpaperPreset by remember { mutableStateOf(experiencePrefs.getString("wallpaper", "blue") ?: "blue") }
    var showClockWidget by remember { mutableStateOf(experiencePrefs.getBoolean("widget_clock", true)) }
    var showShortcutWidget by remember { mutableStateOf(experiencePrefs.getBoolean("widget_shortcuts", true)) }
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

    if (showFirstSetup) {
        NovaFirstSetupScreen(
            onComplete = {
                experiencePrefs.edit().putBoolean("first_setup_completed", true).apply()
                showFirstSetup = false
            }
        )
        return
    }

    if (showGuide) {
        NovaUserGuideScreen(onBack = { showGuide = false })
        return
    }

    if (showNetwork) {
        NovaNetworkScreen(onBack = { showNetwork = false })
        return
    }

    if (showSmart) {
        NovaSmartHubScreen(onBack = { showSmart = false })
        return
    }

    if (showPersonalization) {
        NovaPersonalizationScreen(
            onBack = { showPersonalization = false },
            onAccentChange = { selectedAccent = it },
            onWallpaperChange = { wallpaperPreset = it },
            onWidgetsChange = { clock, shortcuts -> showClockWidget = clock; showShortcutWidget = shortcuts }
        )
        return
    }

    if (showAssistant) {
        NovaAssistantScreen(onBack = { showAssistant = false }, apps = apps)
        return
    }

    if (showLife) {
        NovaLifeDashboard(onBack = { showLife = false })
        return
    }

    if (showSettings) {
        NovaSystemSettings(
            autoUpdate = autoUpdate,
            wifiOnly = wifiOnly,
            channel = updateChannel,
            onCheck = { UpdateManifestClient.check(updateChannel) },
            onBack = { showSettings = false },
            onChange = onSettingsChange
        )
        return
    }

    val accentColor = Color(android.graphics.Color.parseColor(selectedAccent))
    val wallpaperColor = when (wallpaperPreset) {
        "midnight" -> Color(0xFFE8EDF7)
        "ocean" -> Color(0xFFE5F4F5)
        "light" -> Color(0xFFFFFFFF)
        else -> NovaSurface
    }
    Column(Modifier.fillMaxSize().background(wallpaperColor)) {
        Column(
            Modifier.fillMaxWidth()
                .background(accentColor, RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                .padding(horizontal = 22.dp, vertical = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("NOVA", color = Color.White, fontSize = 29.sp, fontWeight = FontWeight.Bold)
                    Text("A tua experiência começa aqui.", color = Color(0xFFBBD2F5), fontSize = 13.sp)
                }
                IconButton(onClick = { showSettings = true }) {
                    Icon(Icons.Default.Settings, contentDescription = "Definições", tint = Color.White, modifier = Modifier.size(27.dp))
                }
            }
            if (showClockWidget) {
                Spacer(Modifier.height(18.dp))
                Text(time, color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Light)
                Text(date.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() },
                    color = Color(0xFFBBD2F5), fontSize = 13.sp)
            }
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
        if (showShortcutWidget) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = { openSystemPanel(context, Settings.Panel.ACTION_WIFI, Settings.ACTION_WIFI_SETTINGS) },
                    label = { Text("Wi-Fi") }
                )
                AssistChip(
                    onClick = { openSystemPanel(context, "android.settings.BLUETOOTH_SETTINGS", Settings.ACTION_BLUETOOTH_SETTINGS) },
                    label = { Text("Bluetooth") }
                )
                AssistChip(
                    onClick = { openSystemPanel(context, Settings.Panel.ACTION_INTERNET_CONNECTIVITY, Settings.ACTION_WIRELESS_SETTINGS) },
                    label = { Text("Internet") }
                )
                AssistChip(
                    onClick = { showLife = true },
                    label = { Text("NOVA LIFE") }
                )
                AssistChip(
                    onClick = { showPersonalization = true },
                    label = { Text("Personalizar") }
                )
                AssistChip(
                    onClick = { showAssistant = true },
                    label = { Text("NOVA AI") }
                )
                AssistChip(
                    onClick = { showNetwork = true },
                    label = { Text("Internet / 5G") }
                )
                AssistChip(
                    onClick = { showSmart = true },
                    label = { Text("NOVA SMART") }
                )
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
            TextButton(onClick = { showGuide = true }) { Text("Guia", fontSize = 12.sp) }
            Text("Build 004", color = Color.Gray, fontSize = 12.sp)
        }
    }
}


@Composable
private fun NovaSystemSettings(
    autoUpdate: Boolean,
    wifiOnly: Boolean,
    channel: String,
    onCheck: suspend () -> UpdateCheckResult,
    onBack: () -> Unit,
    onChange: (Boolean, Boolean, String) -> Unit
) {
    var showInfo by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    var checkMessage by remember { mutableStateOf("Ainda não foi efectuada nenhuma verificação.") }
    var remoteVersion by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize().background(NovaSurface).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = NovaInk)
            }
            Text("Definições do sistema", color = NovaInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(18.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(18.dp)) {
                Text("NOVA SYSTEM UPDATE", color = NovaBlue, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Versão instalada: 1.0.3 • Build 004", color = NovaInk, fontSize = 13.sp)
                Text("Canal de actualização: $channel", color = Color.Gray, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Text("Consulta manual do manifesto oficial NOVA através de HTTPS. A instalação do pacote será disponibilizada após assinatura e configuração do canal de distribuição.", color = Color(0xFF53657D), fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                if (remoteVersion.isNotBlank()) Text("Versão publicada: $remoteVersion", color = NovaBlue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(checkMessage, color = Color(0xFF53657D), fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        scope.launch {
                            checking = true
                            checkMessage = "A consultar o servidor NOVA…"
                            remoteVersion = ""
                            try {
                                val result = onCheck()
                                remoteVersion = result.version
                                checkMessage = if (result.versionCode > 4) "Existe uma versão mais recente. A distribuição do pacote será activada após a configuração da assinatura." else "O NOVA Launcher está actualizado."
                            } catch (error: Exception) {
                                checkMessage = "Não foi possível consultar o servidor. Verifica a ligação à Internet e tenta novamente."
                            } finally {
                                checking = false
                            }
                        }
                    },
                    enabled = !checking,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (checking) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    else Text("Procurar actualizações")
                }
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = { showInfo = !showInfo }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (showInfo) "Ocultar informação" else "Como funcionam as actualizações")
                }
                if (showInfo) {
                    Spacer(Modifier.height(8.dp))
                    Text("As actualizações Android serão distribuídas por Google Play ou por instalador Android autorizado. A instalação silenciosa não é permitida numa aplicação comum. As actualizações iOS serão geridas pela App Store.", color = Color(0xFF53657D), fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(18.dp)) {
                Text("Preferências", color = NovaInk, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
                        Text("Procurar actualizações automaticamente", color = NovaInk, fontSize = 13.sp)
                        Text("A verificação automática será activada numa próxima versão", color = Color.Gray, fontSize = 11.sp)
                    }
                    Switch(checked = autoUpdate, onCheckedChange = { onChange(it, wifiOnly, channel) })
                }
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
                        Text("Apenas por Wi-Fi", color = NovaInk, fontSize = 13.sp)
                        Text("Preferir redes Wi-Fi para transferências", color = Color.Gray, fontSize = 11.sp)
                    }
                    Switch(checked = wifiOnly, onCheckedChange = { onChange(autoUpdate, it, channel) })
                }
                HorizontalDivider()
                Text("Canal de versões", color = NovaInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
                listOf("Stable", "Beta").forEach { option ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onChange(autoUpdate, wifiOnly, option) }.padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = channel == option, onClick = { onChange(autoUpdate, wifiOnly, option) })
                        Column {
                            Text(if (option == "Stable") "Estável" else "Beta", color = NovaInk, fontSize = 13.sp)
                            Text(if (option == "Stable") "Versões recomendadas" else "Versões de teste, com possíveis instabilidades", color = Color.Gray, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Text("NOVA MOBILE OS • Definições", color = Color.Gray, fontSize = 11.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}



private fun openSystemPanel(context: Context, panelAction: String, fallbackAction: String) {
    val panelIntent = Intent(panelAction)
    try {
        context.startActivity(panelIntent)
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(fallbackAction))
        } catch (_: Exception) {
            // The Android build or device may not expose this settings destination.
        }
    }
}

private data class UpdateCheckResult(val version: String, val versionCode: Int)

private object UpdateManifestClient {
    private const val MANIFEST_URL = "https://raw.githubusercontent.com/comercialavenidaluanda-dotcom/NOVA-MOBILE-1.0/main/update/manifest.json"

    suspend fun check(channel: String): UpdateCheckResult = withContext(Dispatchers.IO) {
        val connection = URL(MANIFEST_URL).openConnection() as java.net.HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Cache-Control", "no-cache")
            if (connection.responseCode != 200) throw IllegalStateException("Manifest HTTP ${connection.responseCode}")
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val selected = json.getJSONObject(if (channel == "Beta") "beta" else "stable")
            UpdateCheckResult(selected.getString("version"), selected.getInt("versionCode"))
        } finally {
            connection.disconnect()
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
