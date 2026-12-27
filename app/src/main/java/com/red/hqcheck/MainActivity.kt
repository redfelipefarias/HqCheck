package com.red.hqcheck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

private val status = listOf("Não lida", "Lendo", "Concluída")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Color(0xFFE53935), background = Color(0xFF101010))) {
                App()
            }
        }
    }
}

@Composable
fun App(vm: HqViewModel = viewModel()) {
    val hqs by vm.hqs.collectAsState()
    var aba by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(bottomBar = {
        NavigationBar {
            listOf("Início", "Biblioteca", "Eventos").forEachIndexed { i, nome ->
                NavigationBarItem(selected = aba == i, onClick = { aba = i },
                    icon = { Text(listOf("🏠", "📚", "⚡")[i]) }, label = { Text(nome) })
            }
        }
    }) { p ->
        Box(Modifier.padding(p).padding(16.dp).fillMaxSize()) {
            when (aba) {
                0 -> Inicio(hqs, vm::avancar)
                1 -> Lista(hqs, vm::avancar)
                else -> Lista(hqs.filter { it.categoria == "Evento" }, vm::avancar)
            }
        }
    }
}

@Composable
fun Inicio(hqs: List<Hq>, tocar: (Hq) -> Unit) {
    val lidas = hqs.count { it.status == 2 }
    val fracao = if (hqs.isEmpty()) 0f else lidas.toFloat() / hqs.size
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Minha biblioteca", style = MaterialTheme.typography.headlineMedium)
        Text("Total: ${hqs.size}\nLidas: $lidas\nNão lidas: ${hqs.size - lidas}")
        Text("Progresso: %.1f%%".format(fracao * 100))
        LinearProgressIndicator(progress = { fracao }, modifier = Modifier.fillMaxWidth())
        Text("Continuar lendo", style = MaterialTheme.typography.titleLarge)
        val lendo = hqs.filter { it.status == 1 }.sortedByDescending { it.atualizado }.take(5)
        if (lendo.isEmpty()) Text("Toque em uma HQ na Biblioteca para começar.")
        lendo.forEach { Item(it, tocar) }
    }
}

@Composable
fun Lista(hqs: List<Hq>, tocar: (Hq) -> Unit) {
    var busca by rememberSaveable { mutableStateOf("") }
    var filtro by rememberSaveable { mutableIntStateOf(-1) }
    Column {
        OutlinedTextField(busca, { busca = it }, Modifier.fillMaxWidth(),
            label = { Text("Buscar nome, ano ou categoria") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (-1..2).forEach { f ->
                FilterChip(filtro == f, { filtro = f }, { Text(if (f < 0) "Todas" else status[f]) })
            }
        }
        val visiveis = hqs.filter {
            (filtro < 0 || it.status == filtro) &&
                "${it.titulo} ${it.ano} ${it.categoria}".contains(busca.trim(), ignoreCase = true)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(visiveis, key = { it.titulo }) { Item(it, tocar) }
        }
    }
}

@Composable
fun Item(hq: Hq, tocar: (Hq) -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { tocar(hq) }) {
        Column(Modifier.padding(12.dp)) {
            Text(hq.titulo, style = MaterialTheme.typography.titleMedium)
            Text("${hq.ano} · ${hq.categoria}")
            Text(status[hq.status], color = when (hq.status) {
                2 -> Color(0xFF66BB6A)
                1 -> MaterialTheme.colorScheme.primary
                else -> Color.Gray
            })
        }
    }
}
