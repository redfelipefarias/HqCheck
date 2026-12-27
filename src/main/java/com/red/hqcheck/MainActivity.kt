package com.red.hqcheck

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
                Raiz()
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
            listOf("Ler agora", "Guia").forEachIndexed { i, nome ->
                NavigationBarItem(selected = aba == i, onClick = { aba = i },
                    icon = { Text(listOf("📖", "📚")[i]) }, label = { Text(nome) })
            }
        }
    }) { p ->
        Box(Modifier.padding(p).padding(16.dp).fillMaxSize()) {
            if (aba == 0) Agora(hqs, vm) else Guia(hqs, vm)
        }
    }
}

@Composable
fun Agora(hqs: List<Hq>, vm: HqViewModel) {
    val lidas = hqs.count { it.status == 2 }
    val proxima = hqs.firstOrNull { it.status != 2 }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Próxima leitura", style = MaterialTheme.typography.headlineMedium)
        if (proxima != null) {
            Item(proxima) { vm.marcar(it, 1) }
            Button(onClick = { vm.marcar(proxima, 2) }, modifier = Modifier.fillMaxWidth()) { Text("Marcar como lida") }
        }
        Text("$lidas de ${hqs.size} lidas")
        LinearProgressIndicator(progress = { if (hqs.isEmpty()) 0f else lidas.toFloat() / hqs.size }, modifier = Modifier.fillMaxWidth())
        Text(vm.aviso)
        TextButton(onClick = { vm.sair() }) { Text("Sair da conta") }
    }
}

@Composable
fun Guia(hqs: List<Hq>, vm: HqViewModel) {
    val posicao = rememberLazyListState(hqs.indexOfFirst { it.status != 2 }.coerceAtLeast(0))
    LazyColumn(state = posicao, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(hqs, key = { it.titulo }) { h -> Item(h) { vm.marcar(it, (it.status + 1) % 3) } }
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
