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

private data class NovaAssistantMessage(val text: String, val fromUser: Boolean)

@Composable
internal fun NovaAssistantScreen(onBack: () -> Unit, apps: List<LaunchableApp>) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf(
            NovaAssistantMessage("Olá! Sou a NOVA IA. Posso ajudar a encontrar aplicações, abrir definições e executar algumas tarefas locais. O que precisas?", false)
        )
    }
    val matches = remember(query, apps) {
        if (query.isBlank()) emptyList() else apps.filter {
            it.label.contains(query.trim(), ignoreCase = true)
        }.take(6)
    }

    fun respond(raw: String) {
        val text = raw.trim()
        if (text.isEmpty()) return
        messages.add(NovaAssistantMessage(text, true))
        query = ""
        val command = text.lowercase()
        val app = apps.firstOrNull {
            command.startsWith("abrir ") && it.label.contains(command.removePrefix("abrir ").trim(), true)
        }
        val reply = when {
            app != null -> {
                val launch = context.packageManager.getLaunchIntentForPackage(app.packageName)
                if (launch != null) {
                    context.startActivity(launch)
                    "A abrir ${app.label}."
                } else "Não consegui abrir ${app.label} neste dispositivo."
            }
            command.contains("wi-fi") || command.contains("wifi") -> {
                context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
                "Abri as definições de Wi-Fi."
            }
            command.contains("bluetooth") -> {
                context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
                "Abri as definições de Bluetooth."
            }
            command.contains("internet") || command.contains("rede móvel") || command.contains("dados móveis") || command.contains("5g") -> {
                context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS))
                "Abri as definições de ligação. A disponibilidade de 4G ou 5G depende do equipamento, cartão SIM, operadora e cobertura."
            }
            command.contains("bateria") -> {
                context.startActivity(Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS))
                "Abri as definições de poupança de bateria."
            }
            command.contains("ajuda") || command.contains("o que sabes") || command.contains("o que podes fazer") ->
                "Nesta versão consigo procurar aplicações e abrir algumas definições do dispositivo. As respostas generativas, voz e ligação a um modelo de IA ainda não estão activadas."
            command.contains("idioma") || command.contains("língua") ->
                "A experiência NOVA está preparada para 20 idiomas. A tradução inteligente e o suporte avançado a línguas nacionais serão desenvolvidos em etapas próprias."
            command.contains("hora") || command.contains("data") ->
                "A data e a hora apresentadas pelo NOVA seguem as definições do teu dispositivo."
            else -> "Ainda não tenho um motor generativo ligado para responder a essa pergunta. Posso, nesta versão, ajudar com aplicações e definições locais. Experimenta «abrir Câmara», «Wi-Fi» ou «Bluetooth»."
        }
        messages.add(NovaAssistantMessage(reply, false))
    }

    Column(Modifier.fillMaxSize().background(ExperienceSurface).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = ExperienceInk)
            }
            Column(Modifier.weight(1f)) {
                Text("NOVA IA", color = ExperienceInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Assistente NOVA • modo local", color = Color.Gray, fontSize = 11.sp)
            }
            Icon(Icons.Default.SmartToy, contentDescription = "NOVA IA", tint = Color(0xFF1769E0), modifier = Modifier.size(28.dp))
        }
        Spacer(Modifier.height(10.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE7F0FF))
        ) {
            Column(Modifier.padding(12.dp)) {
                Text("Assistente em evolução", color = ExperienceInk, fontWeight = FontWeight.SemiBold)
                Text("As acções disponíveis são executadas no próprio telefone. Não é necessário enviar conversas para um servidor nesta versão.", color = Color(0xFF425675), fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 6.dp)
        ) {
            items(messages) { message ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (message.fromUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (message.fromUser) Color(0xFF1769E0) else Color.White,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Text(
                            message.text,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                            color = if (message.fromUser) Color.White else ExperienceInk,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
        if (matches.isNotEmpty()) {
            Text("Aplicações encontradas", color = ExperienceInk, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            matches.forEach { app ->
                TextButton(
                    onClick = {
                        context.packageManager.getLaunchIntentForPackage(app.packageName)?.let { context.startActivity(it) }
                        messages.add(NovaAssistantMessage("A abrir ${app.label}.", false))
                        query = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Abrir ${app.label}") }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AssistChip(onClick = { respond("Wi-Fi") }, label = { Text("Wi-Fi") })
            AssistChip(onClick = { respond("Bluetooth") }, label = { Text("Bluetooth") })
            AssistChip(onClick = { respond("Internet e 5G") }, label = { Text("Rede") })
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Escreve uma mensagem…") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { respond(query) }, enabled = query.isNotBlank()) {
                Text("Enviar")
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            "Versão inicial: comandos locais. IA generativa, voz e modo offline inteligente serão ligados após integração e testes.",
            color = Color.Gray, fontSize = 10.sp
        )
    }
}
