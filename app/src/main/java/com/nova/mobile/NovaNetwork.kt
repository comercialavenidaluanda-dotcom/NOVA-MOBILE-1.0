package com.nova.mobile

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private data class NovaNetworkState(
    val connected: Boolean,
    val validated: Boolean,
    val transport: String,
    val metered: Boolean
)

private fun readNovaNetworkState(context: Context): NovaNetworkState {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = manager.activeNetwork ?: return NovaNetworkState(false, false, "Sem ligação activa", true)
    val caps = manager.getNetworkCapabilities(network)
        ?: return NovaNetworkState(false, false, "Estado da rede indisponível", true)
    val transport = when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Rede móvel (2G/3G/4G/5G conforme dispositivo e operadora)"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
        else -> "Outra ligação"
    }
    return NovaNetworkState(
        connected = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET),
        validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED),
        transport = transport,
        metered = !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    )
}

@Composable
internal fun NovaNetworkScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var state by remember { mutableStateOf(readNovaNetworkState(context)) }
    LaunchedEffect(Unit) {
        while (true) {
            state = readNovaNetworkState(context)
            delay(5_000)
        }
    }
    Column(
        Modifier.fillMaxSize().background(Color(0xFFF3F7FD))
            .verticalScroll(rememberScrollState()).padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color(0xFF10213D))
            }
            Column {
                Text("Internet e redes móveis", color = Color(0xFF10213D), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Compatibilidade de ligação até 5G", color = Color(0xFF64748B), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (state.transport == "Wi-Fi") Icons.Default.Wifi else Icons.Default.SignalCellularAlt,
                        contentDescription = null, tint = Color(0xFF1769E0), modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(if (state.validated) "Ligação com acesso à Internet" else if (state.connected) "Rede ligada; acesso não confirmado" else "Sem ligação validada",
                            color = Color(0xFF10213D), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(state.transport, color = Color(0xFF64748B), fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                HorizontalDivider()
                Spacer(Modifier.height(10.dp))
                Text("Tipo de rede: ${state.transport}", color = Color(0xFF10213D), fontSize = 13.sp)
                Text(if (state.metered) "A ligação pode consumir dados móveis." else "A rede é identificada como não medida pelo Android.",
                    color = Color(0xFF64748B), fontSize = 12.sp)
                Spacer(Modifier.height(12.dp))
                Button(onClick = {
                    try { context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS)) }
                    catch (_: Exception) { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                }, modifier = Modifier.fillMaxWidth()) { Text("Abrir definições de Internet") }
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(18.dp)) {
                Text("Preparado para 2G, 3G, 4G e 5G", color = Color(0xFF10213D), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(7.dp))
                Text("O NOVA MOBILE utiliza as ligações de Internet disponibilizadas pelo Android e não impõe um limite de geração de rede. Quando o aparelho e a rede suportarem 5G, as aplicações e os serviços compatíveis poderão utilizar essa ligação automaticamente.",
                    color = Color(0xFF53657D), fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                Text("Para ter 5G, precisas de um telemóvel com modem 5G, SIM/eSIM e tarifário compatíveis, cobertura 5G da operadora e 5G activado nas definições do aparelho.",
                    color = Color(0xFF53657D), fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(18.dp)) {
                Text("Dicas para uma ligação melhor", color = Color(0xFF10213D), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("• Se a Internet falhar, confirma os dados móveis ou o Wi-Fi nas definições Android.\n• O modo de poupança de dados pode limitar algumas aplicações.\n• As actualizações podem ser configuradas para utilizar apenas Wi-Fi, para poupar dados móveis.\n• A velocidade e a cobertura dependem da operadora, do tarifário, do equipamento e da zona.",
                    color = Color(0xFF53657D), fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("O NOVA apresenta o transporte de rede indicado pelo Android. Não altera a tecnologia da operadora nem garante cobertura ou velocidade 5G.",
            color = Color(0xFF8492A6), fontSize = 11.sp)
    }
}
