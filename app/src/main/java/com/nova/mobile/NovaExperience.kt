package com.nova.mobile

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ExperienceInk = Color(0xFF10213D)
private val ExperienceSurface = Color(0xFFF3F7FD)

@Composable
internal fun NovaPersonalizationScreen(
    onBack: () -> Unit,
    onAccentChange: (String) -> Unit,
    onWallpaperChange: (String) -> Unit,
    onWidgetsChange: (Boolean, Boolean) -> Unit
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nova_experience", 0) }
    var accent by remember { mutableStateOf(prefs.getString("accent", "#1769E0") ?: "#1769E0") }
    var wallpaper by remember { mutableStateOf(prefs.getString("wallpaper", "blue") ?: "blue") }
    var language by remember { mutableStateOf(prefs.getString("language", "pt") ?: "pt") }
    var showClock by remember { mutableStateOf(prefs.getBoolean("widget_clock", true)) }
    var showShortcuts by remember { mutableStateOf(prefs.getBoolean("widget_shortcuts", true)) }
    val accents = listOf("#1769E0", "#0F766E", "#6D4AFF", "#D97706", "#C2415C")
    val wallpapers = listOf("blue", "midnight", "ocean", "light")
    val wallpaperLabels = mapOf("blue" to "Azul NOVA", "midnight" to "Noite", "ocean" to "Oceano", "light" to "Claro")
    val languages = listOf(
        "pt" to "Português",
        "en" to "English",
        "fr" to "Français",
        "es" to "Español",
        "de" to "Deutsch",
        "it" to "Italiano",
        "nl" to "Nederlands",
        "ru" to "Русский",
        "zh" to "中文",
        "ja" to "日本語",
        "ko" to "한국어",
        "ar" to "العربية",
        "hi" to "हिन्दी",
        "sw" to "Kiswahili",
        "tr" to "Türkçe",
        "id" to "Bahasa Indonesia",
        "bn" to "বাংলা",
        "ur" to "اردو",
        "uk" to "Українська",
        "pl" to "Polski"
    )

    Column(Modifier.fillMaxSize().background(ExperienceSurface).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = ExperienceInk) }
            Column {
                Text("NOVA PERSONALIZE", color = ExperienceInk, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Text("20 idiomas disponíveis nas preferências; tradução integral em implementação", color = Color.Gray, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = Color(0xFF1769E0))
                            Spacer(Modifier.width(8.dp))
                            Text("Cor de destaque", color = ExperienceInk, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            accents.forEach { value ->
                                val color = Color(android.graphics.Color.parseColor(value))
                                Box(
                                    Modifier.size(38.dp).background(color, RoundedCornerShape(13.dp))
                                        .clickable {
                                            accent = value
                                            prefs.edit().putString("accent", value).apply()
                                            onAccentChange(value)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (accent == value) Text("✓", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Papel de parede", color = ExperienceInk, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        wallpapers.forEach { value ->
                            Row(
                                Modifier.fillMaxWidth().clickable {
                                    wallpaper = value
                                    prefs.edit().putString("wallpaper", value).apply()
                                    onWallpaperChange(value)
                                }.padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = wallpaper == value, onClick = {
                                    wallpaper = value
                                    prefs.edit().putString("wallpaper", value).apply()
                                    onWallpaperChange(value)
                                })
                                Text(wallpaperLabels[value] ?: value, color = ExperienceInk)
                            }
                        }
                        Text("Os temas são guardados neste dispositivo.", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Idioma preferido · 20 opções", color = ExperienceInk, fontWeight = FontWeight.Bold)
                        languages.forEach { (code, label) ->
                            Row(Modifier.fillMaxWidth().clickable {
                                language = code
                                prefs.edit().putString("language", code).apply()
                            }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = language == code, onClick = {
                                    language = code
                                    prefs.edit().putString("language", code).apply()
                                })
                                Text(label, color = ExperienceInk)
                            }
                        }
                        Text("A escolha fica guardada neste dispositivo. A tradução integral de todos os ecrãs será concluída numa etapa própria.", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
            item {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Widgets do ecrã inicial", color = ExperienceInk, fontWeight = FontWeight.Bold)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Relógio e data", Modifier.weight(1f), color = ExperienceInk)
                            Switch(checked = showClock, onCheckedChange = {
                                showClock = it
                                prefs.edit().putBoolean("widget_clock", it).apply()
                                onWidgetsChange(it, showShortcuts)
                            })
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Atalhos rápidos", Modifier.weight(1f), color = ExperienceInk)
                            Switch(checked = showShortcuts, onCheckedChange = {
                                showShortcuts = it
                                prefs.edit().putBoolean("widget_shortcuts", it).apply()
                                onWidgetsChange(showClock, it)
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun NovaAssistantScreen(onBack: () -> Unit, apps: List<LaunchableApp>) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val matches = remember(query, apps) {
        if (query.isBlank()) emptyList() else apps.filter {
            it.label.contains(query.trim(), ignoreCase = true)
        }.take(8)
    }
    Column(Modifier.fillMaxSize().background(ExperienceSurface).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = ExperienceInk) }
            Column {
                Text("NOVA AI", color = ExperienceInk, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Assistente local do dispositivo", color = Color.Gray, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(18.dp))
        Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color(0xFF1769E0), modifier = Modifier.size(30.dp))
                Spacer(Modifier.height(8.dp))
                Text("Como posso ajudar?", color = ExperienceInk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Procura aplicações instaladas ou abre rapidamente as definições do telefone.", color = Color.Gray, fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    label = { Text("Escreve o nome de uma aplicação") }
                )
                Spacer(Modifier.height(8.dp))
                if (matches.isEmpty() && query.isNotBlank()) {
                    Text("Não encontrei uma aplicação com esse nome.", color = Color.Gray, fontSize = 12.sp)
                }
                matches.forEach { app ->
                    TextButton(
                        onClick = {
                            context.packageManager.getLaunchIntentForPackage(app.packageName)?.let { intent -> context.startActivity(intent) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Abrir ${app.label}") }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(14.dp)) {
                Text("Acções rápidas", color = ExperienceInk, fontWeight = FontWeight.Bold)
                OutlinedButton(onClick = {
                    try { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) } catch (_: Exception) { }
                }, modifier = Modifier.fillMaxWidth()) { Text("Abrir definições de Wi-Fi") }
                OutlinedButton(onClick = {
                    try { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) } catch (_: Exception) { }
                }, modifier = Modifier.fillMaxWidth()) { Text("Abrir definições de Bluetooth") }
            }
        }
        Spacer(Modifier.weight(1f))
        Text("Esta versão executa acções locais. Respostas generativas e serviços de IA na nuvem ainda não estão ligados.", color = Color.Gray, fontSize = 11.sp)
    }
}
