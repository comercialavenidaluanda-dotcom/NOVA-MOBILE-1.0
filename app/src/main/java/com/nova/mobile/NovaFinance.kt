package com.nova.mobile

import android.content.Intent
import android.net.Uri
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
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

private data class NovaExpense(val id: String, val title: String, val category: String, val amount: Double, val date: Long)

@Composable
internal fun NovaFinanceScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nova_finance_local", 0) }
    var expenses by remember { mutableStateOf(loadNovaExpenses(prefs.getString("expenses", "[]") ?: "[]")) }
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Alimentação") }
    var showAdd by remember { mutableStateOf(false) }
    var showBudget by remember { mutableStateOf(false) }
    var budget by remember { mutableStateOf(prefs.getString("monthly_budget", "") ?: "") }
    val currency = remember { NumberFormat.getNumberInstance(Locale("pt", "AO")) }
    val total = expenses.sumOf { it.amount }
    fun persist(next: List<NovaExpense>) {
        expenses = next
        prefs.edit().putString("expenses", JSONArray().apply {
            next.forEach { e -> put(JSONObject().apply {
                put("id", e.id); put("title", e.title); put("category", e.category)
                put("amount", e.amount); put("date", e.date)
            }) }
        }.toString()).apply()
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFF3F7FD)).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Voltar") }
            Column {
                Text("NOVA FINANCE", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Color(0xFF10213D))
                Text("Gestão pessoal no dispositivo", fontSize = 11.sp, color = Color.Gray)
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF102F64))) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("Despesas registadas", color = Color(0xFFBBD2F5), fontSize = 12.sp)
                Text("${currency.format(total)} Kz", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("${expenses.size} movimentos guardados neste telefone", color = Color(0xFFBBD2F5), fontSize = 11.sp)
                if (budget.isNotBlank() && budget.toDoubleOrNull() != null) {
                    Spacer(Modifier.height(8.dp))
                    Text("Orçamento definido: ${currency.format(budget.toDouble())} Kz", color = Color.White, fontSize = 12.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showAdd = true }, modifier = Modifier.weight(1f)) { Text("Adicionar despesa") }
            OutlinedButton(onClick = { showBudget = true }, modifier = Modifier.weight(1f)) { Text("Orçamento") }
        }
        Text("Movimentos recentes", fontWeight = FontWeight.Bold, color = Color(0xFF10213D))
        Spacer(Modifier.height(8.dp))
        if (expenses.isEmpty()) {
            Text("Ainda não existem despesas. Adicione o primeiro movimento para começar.", color = Color.Gray, fontSize = 13.sp)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(expenses.sortedByDescending { it.date }, key = { it.id }) { e ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(14.dp)) {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(e.title, color = Color(0xFF10213D), fontWeight = FontWeight.SemiBold)
                                Text(e.category, color = Color.Gray, fontSize = 11.sp)
                            }
                            Text("-${currency.format(e.amount)} Kz", color = Color(0xFFB33B42), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            TextButton(onClick = { persist(expenses.filterNot { it.id == e.id }) }) { Text("Apagar") }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("Afrimoney: a sincronização de movimentos será activada apenas após integração oficial autorizada. Não introduza PIN ou códigos OTP nesta aplicação.", color = Color(0xFF65758B), fontSize = 11.sp)
    }
    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Nova despesa") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Descrição") }, singleLine = true)
                    OutlinedTextField(amount, { amount = it }, label = { Text("Valor em Kz") }, singleLine = true)
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { expanded = true }) { Text(category) }
                        DropdownMenu(expanded, { expanded = false }) {
                            listOf("Alimentação", "Transportes", "Habitação", "Saúde", "Educação", "Comunicações", "Lazer", "Outros").forEach {
                                DropdownMenuItem(text = { Text(it) }, onClick = { category = it; expanded = false })
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = amount.replace(",", ".").toDoubleOrNull()
                    if (title.isNotBlank() && value != null && value > 0) {
                        persist(expenses + NovaExpense(UUID.randomUUID().toString(), title.trim(), category, value, System.currentTimeMillis()))
                        title = ""; amount = ""; showAdd = false
                    }
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancelar") } }
        )
    }
    if (showBudget) {
        AlertDialog(
            onDismissRequest = { showBudget = false },
            title = { Text("Orçamento mensal") },
            text = { OutlinedTextField(budget, { budget = it }, label = { Text("Limite em Kz") }, singleLine = true) },
            confirmButton = {
                TextButton(onClick = {
                    if (budget.isBlank() || budget.replace(",", ".").toDoubleOrNull() != null) {
                        prefs.edit().putString("monthly_budget", budget).apply()
                        showBudget = false
                    }
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { showBudget = false }) { Text("Cancelar") } }
        )
    }
}

private fun loadNovaExpenses(raw: String): List<NovaExpense> = try {
    val array = JSONArray(raw)
    (0 until array.length()).map { i ->
        val o = array.getJSONObject(i)
        NovaExpense(o.getString("id"), o.getString("title"), o.getString("category"), o.getDouble("amount"), o.getLong("date"))
    }
} catch (_: Exception) { emptyList() }
