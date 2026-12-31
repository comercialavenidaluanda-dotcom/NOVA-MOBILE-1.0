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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class NovaSmartFeature(
    val title: String,
    val group: String,
    val description: String,
    val status: String,
    val action: String? = null
)

@Composable
internal fun NovaSmartHubScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf<NovaSmartFeature?>(null) }
    var showFinance by remember { mutableStateOf(false) }
    var showFamily by remember { mutableStateOf(false) }
    val features = remember {
        listOf(
            NovaSmartFeature("Videovigilância e câmaras", "NOVA HOME", "Associar câmaras IP/NVR compatíveis, consultar eventos e gerir alertas.", "Requer câmara/hub e integração do fabricante"),
            NovaSmartFeature("Reconhecimento facial e acessos", "NOVA HOME", "Cadastro consentido de familiares e visitantes, permissões temporárias e registo de acessos.", "Planeado · biometria protegida e segundo factor"),
            NovaSmartFeature("Intrusão, fogo e gás", "NOVA ALERT", "Receber alertas de sensores compatíveis e activar rotinas autorizadas.", "Requer sensores/hub compatíveis"),
            NovaSmartFeature("Alexa e casa inteligente", "NOVA HOME", "Ligar assistentes e dispositivos através de APIs oficiais.", "Requer conta e API do fabricante"),
            NovaSmartFeature("Smart TV e PC", "NOVA CONNECT", "Emparelhar e controlar equipamentos suportados.", "Compatibilidade depende do fabricante"),
            NovaSmartFeature("Anti-roubo e Find My Phone", "NOVA DEVICE GUARD", "Preparar localização, modo perdido e protecção de conta.", "Configuração e permissões necessárias"),
            NovaSmartFeature("Minha Família e GPS", "NOVA FAMILY", "Partilha voluntária de localização, SOS e alertas de locais frequentes.", "Convite e consentimento necessários"),
            NovaSmartFeature("Finanças pessoais", "NOVA FINANCE", "Organizar receitas, despesas, orçamentos e subscrições.", "Gestão local; ligação bancária não activa"),
            NovaSmartFeature("Afrimoney", "NOVA FINANCE", "Consultar movimentos e sincronizar dados por integração oficial.", "A aguardar API/parceria autorizada"),
            NovaSmartFeature("Afri IA Endpoint Protection", "NOVA AI", "Orientação de segurança, prevenção de phishing e verificação de conteúdos seleccionados.", "Protecção avançada em desenvolvimento"),
            NovaSmartFeature("Smartwatch", "NOVA CONNECT", "Sincronizar alertas, SOS e dados de bem-estar com relógios compatíveis.", "Wear OS e SDKs suportados"),
            NovaSmartFeature("Ferramentas SIM Card", "CONECTIVIDADE", "Consultar SIM, operadora e estado da rede.", "Abrir definições Android", Settings.ACTION_NETWORK_OPERATOR_SETTINGS),
            NovaSmartFeature("Rede móvel e SIM", "CONECTIVIDADE", "Gerir dados móveis, SIM/eSIM e preferências da operadora.", "Abrir definições Android", Settings.ACTION_NETWORK_OPERATOR_SETTINGS),
            NovaSmartFeature("Wi-Fi", "CONECTIVIDADE", "Gerir redes sem fios.", "Abrir definições Android", Settings.ACTION_WIFI_SETTINGS),
            NovaSmartFeature("Bluetooth", "CONECTIVIDADE", "Emparelhar acessórios e dispositivos.", "Abrir definições Android", Settings.ACTION_BLUETOOTH_SETTINGS),
            NovaSmartFeature("Ponto de acesso e partilha", "CONECTIVIDADE", "Configurar hotspot e partilha de ligação.", "Abrir definições Android", Settings.ACTION_WIRELESS_SETTINGS),
            NovaSmartFeature("Mais modos de ligação", "CONECTIVIDADE", "NFC, USB, casting e outras opções quando suportadas.", "Abrir definições Android", Settings.ACTION_WIRELESS_SETTINGS),
            NovaSmartFeature("Ecrã e barra dinâmica", "PERSONALIZAÇÃO", "Ajustar brilho, suspensão e opções de visualização.", "Abrir definições Android", Settings.ACTION_DISPLAY_SETTINGS),
            NovaSmartFeature("Notificações", "PERSONALIZAÇÃO", "Controlar notificações e permissões por aplicação.", "Abrir definições Android", Settings.ACTION_APP_NOTIFICATION_SETTINGS),
            NovaSmartFeature("Bateria inteligente", "DISPOSITIVO", "Consultar utilização e gerir poupança de energia.", "Abrir definições Android", Settings.ACTION_BATTERY_SAVER_SETTINGS),
            NovaSmartFeature("Segurança e privacidade", "DISPOSITIVO", "Rever bloqueio, permissões e privacidade.", "Abrir definições Android", Settings.ACTION_SECURITY_SETTINGS),
            NovaSmartFeature("Backup e restauro", "DISPOSITIVO", "Configurar cópias de segurança suportadas pelo Android; SMS e chamadas dependem de permissões e políticas.", "Abrir definições Android", Settings.ACTION_PRIVACY_SETTINGS),
            NovaSmartFeature("Armazenamento", "DISPOSITIVO", "Consultar espaço e gerir armazenamento.", "Abrir definições Android", Settings.ACTION_INTERNAL_STORAGE_SETTINGS),
            NovaSmartFeature("Aplicações", "DISPOSITIVO", "Consultar aplicações instaladas e permissões.", "Abrir definições Android", Settings.ACTION_APPLICATION_SETTINGS),
            NovaSmartFeature("Localização", "DISPOSITIVO", "Gerir localização e permissões de acesso.", "Abrir definições Android", Settings.ACTION_LOCATION_SOURCE_SETTINGS),
            NovaSmartFeature("Acessibilidade", "DISPOSITIVO", "Configurar serviços de acessibilidade do Android.", "Abrir definições Android", Settings.ACTION_ACCESSIBILITY_SETTINGS),
            NovaSmartFeature("Agendar ligar/desligar", "DISPOSITIVO", "Disponibilidade depende do fabricante; uma aplicação comum não liga o telefone quando está totalmente desligado.", "Consultar opções do fabricante"),
            NovaSmartFeature("Bem-estar e segurança física", "NOVA LIFE", "Aceder ao painel NOVA LIFE para SOS e bem-estar.", "Disponível no NOVA LIFE")
        )
    }
    val groups = features.groupBy { it.group }

    if (showFinance) {
        NovaFinanceScreen(onBack = { showFinance = false; selected = null })
        return
    }
    if (showFamily) {
        NovaFamilyScreen(onBack = { showFamily = false; selected = null })
        return
    }

    Column(Modifier.fillMaxSize().background(Color(0xFFF3F7FD)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color(0xFF10213D))
            }
            Column {
                Text("NOVA SMART", color = Color(0xFF10213D), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Centro de dispositivos, segurança e serviços", color = Color.Gray, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        if (selected == null) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                groups.forEach { (group, entries) ->
                    item {
                        Text(group, color = Color(0xFF1769E0), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    items(entries) { feature ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { if (feature.title == "Finanças pessoais") showFinance = true else if (feature.title == "Minha Família e GPS") showFamily = true else selected = feature },
                            shape = RoundedCornerShape(17.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(Modifier.padding(15.dp)) {
                                Text(feature.title, color = Color(0xFF10213D), fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(3.dp))
                                Text(feature.status, color = Color(0xFF65758B), fontSize = 11.sp)
                            }
                        }
                    }
                }
                item {
                    Text(
                        "Nota: os módulos externos só ficam activos depois de ligar equipamentos, APIs e autorizações compatíveis.",
                        color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        } else {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Column(Modifier.padding(18.dp)) {
                    Text(selected!!.group, color = Color(0xFF1769E0), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Text(selected!!.title, color = Color(0xFF10213D), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Text(selected!!.description, color = Color(0xFF43536A), fontSize = 14.sp)
                    Spacer(Modifier.height(16.dp))
                    Text("Estado: ${selected!!.status}", color = Color(0xFF65758B), fontSize = 12.sp)
                    Spacer(Modifier.height(16.dp))
                    if (selected!!.action != null) {
                        Button(
                            onClick = {
                                try { context.startActivity(Intent(selected!!.action)) } catch (_: Exception) { }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Abrir definições do telefone") }
                    }
                    OutlinedButton(onClick = { selected = null }, modifier = Modifier.fillMaxWidth()) {
                        Text("Voltar ao NOVA SMART")
                    }
                }
            }
        }
    }
}
