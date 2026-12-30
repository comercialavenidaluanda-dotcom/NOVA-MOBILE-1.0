package com.nova.mobile

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Sos
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun NovaLifeDashboard(onBack: () -> Unit) {
    val context = LocalContext.current
    var wellbeing by remember { mutableStateOf("Ainda não indicado") }
    var city by remember { mutableStateOf("Luanda") }
    var climateNote by remember { mutableStateOf("A previsão meteorológica será apresentada quando o fornecedor de clima estiver configurado.") }

    Column(
        Modifier.fillMaxSize()
            .background(Color(0xFFF3F7FD))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color(0xFF10213D))
            }
            Column(Modifier.weight(1f)) {
                Text("NOVA LIFE", color = Color(0xFF10213D), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("Segurança, bem-estar e ligação ao teu dia", color = Color(0xFF64748B), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(14.dp))

        LifeFeatureCard(
            title = "NOVA SOS",
            subtitle = "Acesso rápido ao marcador de emergência do Android. Confirma sempre o número local antes de ligar.",
            accent = Color(0xFFB42318),
            icon = { Icon(Icons.Default.Sos, contentDescription = null, tint = Color(0xFFB42318)) }
        ) {
            Button(
                onClick = {
                    try { context.startActivity(Intent(Intent.ACTION_DIAL)) } catch (_: Exception) { }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB42318))
            ) { Text("Abrir marcador do telefone") }
            Text("O NOVA não envia alertas nem contacta serviços de emergência automaticamente.", color = Color(0xFF64748B), fontSize = 11.sp)
        }

        LifeFeatureCard(
            title = "NOVA SAFETY",
            subtitle = "Acesso às definições de segurança e emergência do dispositivo.",
            accent = Color(0xFF1769E0),
            icon = { Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = Color(0xFF1769E0)) }
        ) {
            OutlinedButton(onClick = {
                try { context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) } catch (_: Exception) { }
            }) { Text("Abrir definições de segurança") }
        }

        LifeFeatureCard(
            title = "NOVA WELLBEING",
            subtitle = "Registo voluntário do teu estado diário. Não é uma avaliação nem um diagnóstico clínico.",
            accent = Color(0xFF16835D),
            icon = { Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFF16835D)) }
        ) {
            Text("Como te sentes neste momento?", color = Color(0xFF10213D), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Bem", "Normal", "Cansado").forEach { option ->
                    FilterChip(
                        selected = wellbeing == option,
                        onClick = { wellbeing = option },
                        label = { Text(option) }
                    )
                }
            }
            Text("Registo desta sessão: $wellbeing", color = Color(0xFF64748B), fontSize = 11.sp)
            Text("Dados de saúde e sensores ainda não estão ligados.", color = Color(0xFF64748B), fontSize = 11.sp)
        }

        LifeFeatureCard(
            title = "NOVA CLIMATE",
            subtitle = "Localização escolhida manualmente para preparar a consulta meteorológica.",
            accent = Color(0xFFB7791F),
            icon = { Icon(Icons.Default.WbSunny, contentDescription = null, tint = Color(0xFFB7791F)) }
        ) {
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("Cidade") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text("Local seleccionado: $city", color = Color(0xFF10213D), fontSize = 12.sp)
            Text(climateNote, color = Color(0xFF64748B), fontSize = 11.sp)
        }

        LifeFeatureCard(
            title = "NOVA WEARABLE",
            subtitle = "Preparação para relógios Wear OS e integração autorizada com dados compatíveis.",
            accent = Color(0xFF6554C0),
            icon = { Icon(Icons.Default.Watch, contentDescription = null, tint = Color(0xFF6554C0)) }
        ) {
            Text("Estado: relógio ainda não ligado", color = Color(0xFF10213D), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text("A ligação ao relógio, notificações e Health Connect serão activadas numa etapa própria. A compatibilidade depende do modelo e da versão do relógio.", color = Color(0xFF64748B), fontSize = 11.sp)
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "Privacidade: as funcionalidades de localização, saúde e partilha de emergência exigirão autorização explícita. Nenhuma monitorização oculta é efectuada.",
            color = Color(0xFF64748B), fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
        )
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun LifeFeatureCard(
    title: String,
    subtitle: String,
    accent: Color,
    icon: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).background(accent.copy(alpha = 0.10f), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) { icon() }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(title, color = Color(0xFF10213D), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(subtitle, color = Color(0xFF64748B), fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}
