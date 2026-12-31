package com.nova.mobile

import android.content.Intent
import androidx.compose.foundation.background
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
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private data class NovaFamilyContact(val id: String, val name: String, val phone: String)

@Composable
internal fun NovaFamilyScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nova_family_local", 0) }
    var contacts by remember { mutableStateOf(readNovaFamily(prefs.getString("members", "[]") ?: "[]")) }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    fun save(next: List<NovaFamilyContact>) {
        contacts = next
        prefs.edit().putString("members", JSONArray().apply {
            next.forEach { member -> put(JSONObject().apply {
                put("id", member.id); put("name", member.name); put("phone", member.phone)
            }) }
        }.toString()).apply()
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFF3F7FD)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar") }
            Column {
                Text("NOVA FAMILY", color = Color(0xFF10213D), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Contactos de confiança e convites", color = Color.Gray, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF102F64)), shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("Privacidade familiar", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("Os contactos ficam guardados apenas neste telefone. Não existe ainda partilha de GPS nem acompanhamento remoto. Cada familiar terá de aceitar um convite e activar a partilha numa futura versão ligada a um serviço seguro.", color = Color(0xFFD8E5FA), fontSize = 12.sp)
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Contactos de confiança (${contacts.size})", color = Color(0xFF10213D), fontWeight = FontWeight.Bold)
            Button(onClick = { showAdd = true }) { Text("Adicionar") }
        }
        if (contacts.isEmpty()) {
            Text("Ainda não adicionou familiares. Pode guardar um contacto e preparar um convite.", color = Color.Gray, fontSize = 13.sp)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(contacts, key = { it.id }) { member ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp)) {
                            Text(member.name, color = Color(0xFF10213D), fontWeight = FontWeight.SemiBold)
                            Text(member.phone, color = Color.Gray, fontSize = 12.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = {
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "Olá, estou a preparar o NOVA FAMILY para contactos de confiança. Se quiseres participar, responde a esta mensagem. A partilha de localização só será activada com o teu consentimento explícito.")
                                    }
                                    context.startActivity(Intent.createChooser(send, "Preparar convite NOVA FAMILY"))
                                }) { Text("Preparar convite") }
                                TextButton(onClick = { save(contacts.filterNot { it.id == member.id }) }) { Text("Remover") }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text("SOS e chamadas de emergência devem ser iniciados pelo utilizador. A partilha de localização, alertas de chegada/saída e locais frequentes serão ligados após implementação do backend, autenticação e consentimento de cada membro.", color = Color(0xFF65758B), fontSize = 11.sp)
    }
    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Adicionar contacto familiar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Nome") }, singleLine = true)
                    OutlinedTextField(phone, { phone = it }, label = { Text("Telefone") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        save(contacts + NovaFamilyContact(UUID.randomUUID().toString(), name.trim(), phone.trim()))
                        name = ""; phone = ""; showAdd = false
                    }
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
}

private fun readNovaFamily(raw: String): List<NovaFamilyContact> = try {
    val array = JSONArray(raw)
    (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        NovaFamilyContact(o.getString("id"), o.getString("name"), o.getString("phone"))
    }
} catch (_: Exception) { emptyList() }
