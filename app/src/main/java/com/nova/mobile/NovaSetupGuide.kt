package com.nova.mobile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val SetupInk = Color(0xFF10213D)
private val SetupBlue = Color(0xFF1769E0)
private val SetupSurface = Color(0xFFF3F7FD)

private val setupLanguages = listOf(
    "pt" to "Português", "en" to "English", "fr" to "Français", "es" to "Español",
    "de" to "Deutsch", "it" to "Italiano", "nl" to "Nederlands", "ru" to "Русский",
    "zh" to "中文", "ja" to "日本語", "ko" to "한국어", "ar" to "العربية",
    "hi" to "हिन्दी", "sw" to "Kiswahili", "tr" to "Türkçe", "id" to "Bahasa Indonesia",
    "bn" to "বাংলা", "ur" to "اردو", "uk" to "Українська", "pl" to "Polski"
)

@Composable
internal fun NovaFirstSetupScreen(onComplete: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nova_experience", 0) }
    var step by remember { mutableIntStateOf(0) }
    var language by remember { mutableStateOf(prefs.getString("language", "pt") ?: "pt") }
    var accent by remember { mutableStateOf(prefs.getString("accent", "#1769E0") ?: "#1769E0") }
    var wallpaper by remember { mutableStateOf(prefs.getString("wallpaper", "blue") ?: "blue") }

    Column(Modifier.fillMaxSize().background(SetupSurface).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("NOVA", color = SetupBlue, fontSize = 27.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.weight(1f))
            Text("CONFIGURAÇÃO INICIAL", color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(18.dp))
        LinearProgressIndicator(progress = { (step + 1) / 4f }, modifier = Modifier.fillMaxWidth(), color = SetupBlue)
        Spacer(Modifier.height(22.dp))
        when (step) {
            0 -> {
                Text("Bem-vindo ao NOVA MOBILE", color = SetupInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                Text("Vamos preparar o teu ecrã inicial em poucos passos. Podes alterar estas escolhas mais tarde nas opções de personalização.", color = Color(0xFF64748B), fontSize = 14.sp)
                Spacer(Modifier.height(20.dp))
                SetupInfoCard(Icons.Default.Tune, "Experiência personalizada", "Organiza as aplicações, escolhe o aspecto do ecrã e configura os atalhos.")
                SetupInfoCard(Icons.Default.Security, "Privacidade primeiro", "As preferências desta configuração ficam guardadas localmente neste dispositivo.")
                SetupInfoCard(Icons.Default.CheckCircle, "Tu decides", "As permissões sensíveis não são activadas automaticamente. Cada acesso será pedido quando utilizares a respectiva função.")
            }
            1 -> {
                Text("Escolhe o teu idioma", color = SetupInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Podes escolher uma das 20 opções disponíveis. A tradução integral de todos os ecrãs será disponibilizada progressivamente.", color = Color(0xFF64748B), fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                setupLanguages.forEach { (code, label) ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = language == code, onClick = { language = code })
                        Text(label, color = SetupInk, modifier = Modifier.weight(1f), fontSize = 14.sp)
                    }
                }
            }
            2 -> {
                Text("Personaliza o teu NOVA", color = SetupInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Selecciona a cor e o fundo. Podes mudar estas opções sempre que quiseres.", color = Color(0xFF64748B), fontSize = 13.sp)
                Spacer(Modifier.height(18.dp))
                Text("Cor de destaque", color = SetupInk, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 12.dp)) {
                    listOf("#1769E0", "#0F766E", "#6D4AFF", "#D97706", "#C2415C").forEach { value ->
                        val selected = accent == value
                        Box(Modifier.size(42.dp).background(Color(android.graphics.Color.parseColor(value)), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                            RadioButton(selected = selected, onClick = { accent = value }, colors = RadioButtonDefaults.colors(selectedColor = Color.White, unselectedColor = Color.White))
                        }
                    }
                }
                Text("Fundo do ecrã", color = SetupInk, fontWeight = FontWeight.Bold)
                listOf("blue" to "Azul NOVA", "midnight" to "Noite", "ocean" to "Oceano", "light" to "Claro").forEach { (value, label) ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = wallpaper == value, onClick = { wallpaper = value })
                        Text(label, color = SetupInk)
                    }
                }
            }
            else -> {
                Text("Segurança e privacidade", color = SetupInk, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text("Antes de começares, conhece alguns pontos importantes:", color = Color(0xFF64748B), fontSize = 13.sp)
                Spacer(Modifier.height(14.dp))
                SetupInfoCard(Icons.Default.Security, "NOVA SOS", "Podes configurar um contacto de confiança no NOVA LIFE. A mensagem é preparada para revisão e envio por ti; não é enviada automaticamente.")
                SetupInfoCard(Icons.Default.Language, "Clima e localização", "A previsão meteorológica utiliza a cidade que indicares. A aplicação não precisa de aceder à tua localização para esta consulta.")
                SetupInfoCard(Icons.Default.CheckCircle, "Saúde e relógio", "A ligação ao Health Connect e ao Wear OS é opcional. As permissões são solicitadas apenas quando iniciares essas funções.")
                Text("Ao concluir, as tuas escolhas ficam guardadas neste dispositivo. Podes rever o guia de utilização no ecrã inicial.", color = Color(0xFF64748B), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            if (step > 0) OutlinedButton(onClick = { step-- }, modifier = Modifier.weight(1f)) { Text("Anterior") }
            Button(
                onClick = {
                    if (step < 3) step++ else {
                        prefs.edit().putString("language", language).putString("accent", accent).putString("wallpaper", wallpaper).putBoolean("first_setup_completed", true).apply()
                        onComplete()
                    }
                },
                modifier = Modifier.weight(1f)
            ) { Text(if (step == 3) "Concluir configuração" else "Continuar") }
        }
        Text("Podes alterar as preferências mais tarde. A configuração não substitui as definições de segurança do Android.", color = Color(0xFF8492A6), fontSize = 10.sp, modifier = Modifier.padding(top = 16.dp))
    }
}

@Composable
internal fun NovaUserGuideScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(SetupSurface).verticalScroll(rememberScrollState()).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = SetupInk) }
            Column {
                Text("Guia de utilização", color = SetupInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Conhece as principais funções do NOVA MOBILE", color = Color(0xFF64748B), fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        GuideCard("1. Ecrã inicial", "Toca no ícone de uma aplicação para a abrir. Usa a pesquisa para encontrar aplicações e a estrela para adicionar ou remover favoritos.")
        GuideCard("2. Internet e 5G", "O NOVA utiliza Wi-Fi, Ethernet e redes móveis disponibilizadas pelo Android, incluindo 2G, 3G, 4G e 5G quando o equipamento, o SIM/eSIM, o tarifário e a cobertura forem compatíveis. Abre Internet / 5G no ecrã inicial para consultar o estado da ligação e aceder às definições.")
        GuideCard("3. Atalhos rápidos", "Os atalhos Wi-Fi, Bluetooth e Internet abrem as definições nativas do Android. O NOVA não altera estas ligações sem a tua confirmação.")
        GuideCard("4. Personalização", "Abre Personalizar para escolher a cor, o fundo, o idioma preferido e mostrar ou ocultar o relógio e os atalhos.")
        GuideCard("5. NOVA AI", "Pesquisa aplicações instaladas e disponibiliza atalhos para Wi-Fi e Bluetooth. Nesta versão, funciona localmente e ainda não é um assistente generativo.")
        GuideCard("6. NOVA LIFE e SOS", "Configura um contacto de confiança, prepara uma mensagem SOS, consulta o clima e regista o teu bem-estar. Revê sempre a mensagem antes de a enviar.")
        GuideCard("7. Saúde e smartwatch", "A ligação ao Health Connect e ao Wear OS é opcional. Autoriza apenas os dados e alertas que pretendes utilizar.")
        GuideCard("8. Actualizações", "Em Definições, consulta o manifesto de versões. A verificação informa sobre versões publicadas; a instalação automática ainda não está disponível.")
        GuideCard("9. Privacidade", "As preferências e os registos locais descritos nas funções permanecem no dispositivo. Não partilhes dados sensíveis e revê as permissões nas definições Android.")
        Spacer(Modifier.height(16.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Voltar ao ecrã inicial") }
    }
}

@Composable
private fun SetupInfoCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, description: String) {
    Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Icon(icon, contentDescription = null, tint = SetupBlue, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = SetupInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(description, color = Color(0xFF64748B), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun GuideCard(title: String, description: String) {
    Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(15.dp)) {
            Text(title, color = SetupInk, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(Modifier.height(5.dp))
            Text(description, color = Color(0xFF64748B), fontSize = 12.sp)
        }
    }
}
