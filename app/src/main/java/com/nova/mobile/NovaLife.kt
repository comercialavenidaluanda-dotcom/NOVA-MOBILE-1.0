package com.nova.mobile

import android.Manifest
import android.content.Context
import android.os.Build
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.time.TimeRangeFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import com.google.android.gms.wearable.Wearable

private data class NovaWeather(
    val city: String,
    val temperature: Double,
    val feelsLike: Double,
    val humidity: Int,
    val wind: Double,
    val description: String,
    val high: Double,
    val low: Double,
    val observedAt: String
)

@Composable
internal fun NovaLifeDashboard(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nova_life_private", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var wellbeing by remember { mutableStateOf(prefs.getString("wellbeing", "Ainda não indicado") ?: "Ainda não indicado") }
    var city by remember { mutableStateOf(prefs.getString("climate_city", "Luanda") ?: "Luanda") }
    var contactName by remember { mutableStateOf(prefs.getString("sos_name", "") ?: "") }
    var contactPhone by remember { mutableStateOf(prefs.getString("sos_phone", "") ?: "") }
    var weather by remember { mutableStateOf<NovaWeather?>(null) }
    var weatherMessage by remember { mutableStateOf("Selecciona a cidade e consulta as condições meteorológicas.") }
    var loadingWeather by remember { mutableStateOf(false) }
    var healthMessage by remember { mutableStateOf("Os dados de saúde permanecem no Health Connect e só serão lidos após autorização.") }
    var stepsToday by remember { mutableStateOf<Long?>(null) }
    var loadingHealth by remember { mutableStateOf(false) }
    var watchStatus by remember { mutableStateOf("Ainda não verificado") }
    var watchLastEvent by remember { mutableStateOf(prefs.getString("watch_last_event", "Sem eventos do relógio") ?: "Sem eventos do relógio") }
    var notificationStatus by remember { mutableStateOf("Alertas SOS dependem da permissão de notificações.") }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationStatus = if (granted) "Alertas SOS do relógio autorizados." else "Notificações não autorizadas; os pedidos ficam apenas registados no telefone."
    }
    val stepsPermission = remember { HealthPermission.getReadPermission(StepsRecord::class) }
    val healthPermissionLauncher = rememberLauncherForActivityResult(
        PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (stepsPermission in granted) {
            scope.launch {
                loadingHealth = true
                healthMessage = try {
                    val client = HealthConnectClient.getOrCreate(context)
                    val now = ZonedDateTime.now()
                    val start = now.toLocalDate().atStartOfDay(now.zone).toInstant()
                    val result = client.aggregate(
                        AggregateRequest(
                            metrics = setOf(StepsRecord.COUNT_TOTAL),
                            timeRangeFilter = TimeRangeFilter.between(start, Instant.now())
                        )
                    )
                    stepsToday = result[StepsRecord.COUNT_TOTAL] ?: 0L
                    "Leitura autorizada através do Health Connect."
                } catch (_: Exception) {
                    "Não foi possível ler os passos. Confirma as permissões no Health Connect."
                }
                loadingHealth = false
            }
        } else {
            healthMessage = "Acesso aos passos não autorizado. Podes continuar sem partilhar dados de saúde."
        }
    }

    LaunchedEffect(city) {
        prefs.edit().putString("climate_city", city).apply()
    }

    Column(
        Modifier.fillMaxSize().background(Color(0xFFF3F7FD))
            .verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar", tint = Color(0xFF10213D))
            }
            Column(Modifier.weight(1f)) {
                Text("NOVA LIFE", color = Color(0xFF10213D), fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("Segurança, bem-estar e tecnologia pessoal", color = Color(0xFF64748B), fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(14.dp))

        LifeFeatureCard(
            title = "NOVA SOS",
            subtitle = "Prepara uma mensagem para um contacto de confiança. O utilizador confirma e envia na aplicação de mensagens.",
            accent = Color(0xFFB42318),
            icon = { Icon(Icons.Default.Sos, contentDescription = null, tint = Color(0xFFB42318)) }
        ) {
            OutlinedTextField(contactName, { contactName = it }, label = { Text("Nome do contacto") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(contactPhone, { contactPhone = it }, label = { Text("Número com indicativo") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedButton(
                onClick = {
                    prefs.edit().putString("sos_name", contactName.trim()).putString("sos_phone", contactPhone.trim()).apply()
                },
                enabled = contactName.isNotBlank() && contactPhone.filter { it.isDigit() }.length >= 6,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar contacto neste dispositivo") }
            Button(
                onClick = {
                    val sms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(contactPhone.trim())}"))
                        .putExtra("sms_body", "Preciso de ajuda. Por favor, contacta-me assim que possível.")
                    try { context.startActivity(sms) } catch (_: Exception) {
                        try { context.startActivity(Intent(Intent.ACTION_DIAL)) } catch (_: Exception) { }
                    }
                },
                enabled = contactPhone.filter { it.isDigit() }.length >= 6,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB42318)),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Preparar mensagem SOS") }
            Text("O NOVA não envia SMS automaticamente, não liga silenciosamente e não garante a entrega. A mensagem abre para revisão e envio pelo utilizador.", color = Color(0xFF64748B), fontSize = 11.sp)
        }

        LifeFeatureCard(
            title = "NOVA SAFETY",
            subtitle = "Atalhos para as protecções nativas do Android.",
            accent = Color(0xFF1769E0),
            icon = { Icon(Icons.Default.HealthAndSafety, contentDescription = null, tint = Color(0xFF1769E0)) }
        ) {
            OutlinedButton(onClick = {
                try { context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS)) } catch (_: Exception) { }
            }, modifier = Modifier.fillMaxWidth()) { Text("Definições de segurança") }
            OutlinedButton(onClick = {
                try { context.startActivity(Intent(Settings.ACTION_PRIVACY_SETTINGS)) } catch (_: Exception) { }
            }, modifier = Modifier.fillMaxWidth()) { Text("Definições de privacidade") }
            Text("O NOVA não faz rastreio oculto nem activa sensores sem autorização.", color = Color(0xFF64748B), fontSize = 11.sp)
        }

        LifeFeatureCard(
            title = "NOVA WELLBEING",
            subtitle = "Registo pessoal guardado localmente neste telefone.",
            accent = Color(0xFF16835D),
            icon = { Icon(Icons.Default.Favorite, contentDescription = null, tint = Color(0xFF16835D)) }
        ) {
            Text("Como te sentes hoje?", color = Color(0xFF10213D), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("Bem", "Normal", "Cansado").forEach { option ->
                    FilterChip(selected = wellbeing == option, onClick = {
                        wellbeing = option
                        prefs.edit().putString("wellbeing", option).apply()
                    }, label = { Text(option) })
                }
            }
            Text("Último registo: $wellbeing", color = Color(0xFF64748B), fontSize = 11.sp)
            HorizontalDivider()
            Text("Passos de hoje", color = Color(0xFF10213D), fontWeight = FontWeight.SemiBold)
            if (stepsToday != null) Text("${stepsToday} passos", color = Color(0xFF16835D), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(healthMessage, color = Color(0xFF64748B), fontSize = 11.sp)
            Button(
                onClick = {
                    scope.launch {
                        loadingHealth = true
                        healthMessage = try {
                            val status = HealthConnectClient.getSdkStatus(context)
                            if (status != HealthConnectClient.SDK_AVAILABLE) {
                                "Health Connect não está disponível. Instala ou actualiza a aplicação Health Connect e tenta novamente."
                            } else {
                                val client = HealthConnectClient.getOrCreate(context)
                                val granted = client.permissionController.getGrantedPermissions()
                                if (stepsPermission in granted) {
                                    val now = ZonedDateTime.now()
                                    val start = now.toLocalDate().atStartOfDay(now.zone).toInstant()
                                    val result = client.aggregate(AggregateRequest(setOf(StepsRecord.COUNT_TOTAL), TimeRangeFilter.between(start, Instant.now())))
                                    stepsToday = result[StepsRecord.COUNT_TOTAL] ?: 0L
                                    "Leitura autorizada através do Health Connect."
                                } else {
                                    healthPermissionLauncher.launch(setOf(stepsPermission))
                                    "A aguardar autorização do utilizador no Health Connect."
                                }
                            }
                        } catch (_: Exception) {
                            "Não foi possível consultar o Health Connect neste dispositivo."
                        }
                        loadingHealth = false
                    }
                },
                enabled = !loadingHealth,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (loadingHealth) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Ligar Health Connect / actualizar passos")
            }
            Text("Só é solicitado acesso de leitura aos passos. Não são escritos nem enviados dados de saúde para servidores NOVA.", color = Color(0xFF64748B), fontSize = 11.sp)
        }

        LifeFeatureCard(
            title = "NOVA CLIMATE",
            subtitle = "Previsão meteorológica real por cidade, através da Open-Meteo.",
            accent = Color(0xFFB7791F),
            icon = { Icon(Icons.Default.WbSunny, contentDescription = null, tint = Color(0xFFB7791F)) }
        ) {
            OutlinedTextField(city, { city = it }, label = { Text("Cidade (ex.: Luanda)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    scope.launch {
                        loadingWeather = true
                        weatherMessage = "A consultar a previsão…"
                        try {
                            weather = OpenMeteoClient.forecast(city.trim())
                            weatherMessage = "Dados fornecidos pela Open-Meteo. Actualizado: ${weather?.observedAt ?: "—"}."
                        } catch (e: Exception) {
                            weatherMessage = e.message ?: "Não foi possível obter a previsão. Verifica a cidade e a ligação à Internet."
                        } finally { loadingWeather = false }
                    }
                },
                enabled = city.isNotBlank() && !loadingWeather,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (loadingWeather) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                else Text("Consultar clima")
            }
            weather?.let { w ->
                Text(w.city, color = Color(0xFF10213D), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("${w.temperature.toInt()}°C • ${w.description}", color = Color(0xFF1769E0), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Sensação ${w.feelsLike.toInt()}°C  •  Humidade ${w.humidity}%  •  Vento ${w.wind.toInt()} km/h", color = Color(0xFF53657D), fontSize = 12.sp)
                Text("Hoje: máxima ${w.high.toInt()}°C / mínima ${w.low.toInt()}°C", color = Color(0xFF53657D), fontSize = 12.sp)
            }
            Text(weatherMessage, color = Color(0xFF64748B), fontSize = 11.sp)
            Text("A previsão depende da cobertura e disponibilidade do fornecedor. Não substitui avisos oficiais de emergência.", color = Color(0xFF64748B), fontSize = 11.sp)
        }

        LifeFeatureCard(
            title = "NOVA WEARABLE",
            subtitle = "Preparação para sincronização com relógios Wear OS.",
            accent = Color(0xFF6554C0),
            icon = { Icon(Icons.Default.Watch, contentDescription = null, tint = Color(0xFF6554C0)) }
        ) {
            Text("Estado da ligação: $watchStatus", color = Color(0xFF10213D), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            OutlinedButton(onClick = {
                Wearable.getNodeClient(context).connectedNodes
                    .addOnSuccessListener { nodes ->
                        watchStatus = if (nodes.isEmpty()) "Nenhum relógio Wear OS ligado" else "Ligado a \${nodes.size} dispositivo(s) Wear OS"
                        watchLastEvent = prefs.getString("watch_last_event", "Sem eventos do relógio") ?: "Sem eventos do relógio"
                    }
                    .addOnFailureListener { watchStatus = "Não foi possível consultar o serviço Wear OS" }
            }, modifier = Modifier.fillMaxWidth()) { Text("Verificar ligação ao relógio") }
            Text("Último evento sincronizado: $watchLastEvent", color = Color(0xFF64748B), fontSize = 11.sp)
            if (Build.VERSION.SDK_INT >= 33) {
                OutlinedButton(onClick = {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }, modifier = Modifier.fillMaxWidth()) { Text("Autorizar alertas SOS do relógio") }
            }
            Text(notificationStatus, color = Color(0xFF64748B), fontSize = 11.sp)
            Text("Instala a aplicação NOVA LIFE Watch no relógio Wear OS emparelhado. O relógio pode enviar check-ins e pedidos SOS para o telefone; o SOS abre o marcador nativo e exige acção do utilizador.", color = Color(0xFF64748B), fontSize = 11.sp)
            Text("Apple Watch e relógios proprietários exigem aplicações e SDKs próprios; não são controlados directamente por esta aplicação Android.", color = Color(0xFF64748B), fontSize = 11.sp)
        }
        Spacer(Modifier.height(18.dp))
        Text("Privacidade: o contacto SOS e o registo de bem-estar ficam guardados localmente. A localização não é recolhida. Qualquer partilha futura exigirá consentimento explícito.", color = Color(0xFF64748B), fontSize = 11.sp, modifier = Modifier.padding(4.dp))
        Spacer(Modifier.height(18.dp))
    }
}

private object OpenMeteoClient {
    suspend fun forecast(city: String): NovaWeather = withContext(Dispatchers.IO) {
        require(city.isNotBlank()) { "Indica uma cidade." }
        val geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=${Uri.encode(city)}&count=1&language=pt&format=json"
        val geo = getJson(geoUrl)
        val results = geo.optJSONArray("results") ?: throw IllegalStateException("Cidade não encontrada.")
        if (results.length() == 0) throw IllegalStateException("Cidade não encontrada.")
        val place = results.getJSONObject(0)
        val lat = place.getDouble("latitude")
        val lon = place.getDouble("longitude")
        val label = place.optString("name", city) + (place.optString("country").takeIf { it.isNotBlank() }?.let { ", $it" } ?: "")
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,relative_humidity_2m,apparent_temperature,precipitation,weather_code,wind_speed_10m&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=1"
        val data = getJson(url)
        val current = data.getJSONObject("current")
        val daily = data.getJSONObject("daily")
        val code = current.optInt("weather_code", -1)
        NovaWeather(
            city = label,
            temperature = current.getDouble("temperature_2m"),
            feelsLike = current.getDouble("apparent_temperature"),
            humidity = current.getInt("relative_humidity_2m"),
            wind = current.getDouble("wind_speed_10m"),
            description = weatherDescription(code),
            high = daily.getJSONArray("temperature_2m_max").getDouble(0),
            low = daily.getJSONArray("temperature_2m_min").getDouble(0),
            observedAt = current.optString("time", "agora")
        )
    }

    private fun getJson(address: String): JSONObject {
        val connection = URL(address).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 12000
            connection.readTimeout = 12000
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode != 200) throw IllegalStateException("Fornecedor meteorológico indisponível (HTTP ${connection.responseCode}).")
            return JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        } finally { connection.disconnect() }
    }

    private fun weatherDescription(code: Int): String = when (code) {
        0 -> "Céu limpo"
        1, 2 -> "Pouco nublado"
        3 -> "Nublado"
        45, 48 -> "Nevoeiro"
        51, 53, 55, 56, 57 -> "Chuvisco"
        61, 63, 65, 66, 67 -> "Chuva"
        71, 73, 75, 77 -> "Neve"
        80, 81, 82 -> "Aguaceiros"
        85, 86 -> "Aguaceiros de neve"
        95, 96, 99 -> "Trovoada"
        else -> "Condição não disponível"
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
                Box(Modifier.size(40.dp).background(accent.copy(alpha = 0.10f), RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) { icon() }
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
