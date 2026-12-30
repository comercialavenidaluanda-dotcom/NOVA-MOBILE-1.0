package com.nova.mobile.wear

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.wearable.Wearable

class WearMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var phoneStatus by remember { mutableStateOf("A verificar ligação…") }
            var actionStatus by remember { mutableStateOf("NOVA LIFE Watch") }
            LaunchedEffect(Unit) {
                Wearable.getNodeClient(this@WearMainActivity).connectedNodes
                    .addOnSuccessListener { nodes ->
                        phoneStatus = if (nodes.isEmpty()) "Telefone NOVA não encontrado" else "Telefone ligado (${nodes.size})"
                    }
                    .addOnFailureListener { phoneStatus = "Não foi possível verificar o telefone" }
            }
            MaterialTheme {
                Column(
                    Modifier.fillMaxSize().padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("NOVA LIFE", fontSize = 19.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(phoneStatus, fontSize = 11.sp)
                    Spacer(Modifier.height(10.dp))
                    Button(onClick = {
                        val nodesTask = Wearable.getNodeClient(this@WearMainActivity).connectedNodes
                        nodesTask.addOnSuccessListener { nodes ->
                            if (nodes.isEmpty()) {
                                actionStatus = "Sem telefone emparelhado"
                            } else {
                                nodes.forEach { node ->
                                    Wearable.getMessageClient(this@WearMainActivity)
                                        .sendMessage(node.id, "/nova/watch-sos", "SOS solicitado no relógio".toByteArray())
                                }
                                actionStatus = "A abrir o marcador do relógio"
                            }
                            try { startActivity(Intent(Intent.ACTION_DIAL)) }
                            catch (_: Exception) { actionStatus = "Marcador não disponível neste relógio" }
                        }.addOnFailureListener { actionStatus = "Falha na ligação ao telefone" }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("SOS")
                    }
                    OutlinedButton(onClick = {
                        Wearable.getNodeClient(this@WearMainActivity).connectedNodes.addOnSuccessListener { nodes ->
                            if (nodes.isEmpty()) actionStatus = "Telefone não ligado"
                            else {
                                nodes.forEach { node ->
                                    Wearable.getMessageClient(this@WearMainActivity)
                                        .sendMessage(node.id, "/nova/watch-checkin", "Check-in confirmado no relógio".toByteArray())
                                }
                                actionStatus = "Check-in enviado ao telefone"
                            }
                        }.addOnFailureListener { actionStatus = "Não foi possível sincronizar" }
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text("Estou bem")
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(actionStatus, fontSize = 10.sp)
                    Text("A ligação requer Wear OS e um telefone Android emparelhado.", fontSize = 9.sp)
                }
            }
        }
    }
}
