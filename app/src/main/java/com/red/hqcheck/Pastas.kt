package com.red.hqcheck

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

private fun r(s: String) = Regex(s, RegexOption.IGNORE_CASE)

// a ordem importa: a primeira regra que combinar decide a pasta
private val regras = listOf(
    "Universos alternativos" to r("ultimate|2099|zombies|1602|what if|old man logan|mc2|noir|age of apocalypse"),
    "Grandes eventos" to r("secret wars|secret invasion|civil war|infinity|house of m\\b|annihilation|onslaught|world war hulk|siege|fear itself|avengers vs|age of ultron|secret empire|war of the realms|empyre|king in black|judgment day|blood hunt|under doom"),
    "Quarteto Fantástico" to r("fantastic four"),
    "Vingadores" to r("avengers"),
    "X-Men" to r("x-men|x-force|x-factor|wolverine|new mutants"),
    "Homem-Aranha" to r("spider-man|spider man"),
    "Hulk" to r("\\bhulk"),
    "Thor" to r("\\bthor\\b|journey into mystery"),
    "Homem de Ferro" to r("iron man|tales of suspense"),
    "Capitão América" to r("captain america"),
    "Demolidor" to r("daredevil")
)
private const val OUTRAS = "Outras séries"

private fun pasta(hq: Hq) = regras.firstOrNull { it.second.containsMatchIn(hq.categoria) }?.first ?: OUTRAS

@Composable
fun Guia(hqs: List<Hq>, vm: HqViewModel) {
    var aberta by rememberSaveable { mutableStateOf<String?>(null) }
    val grupos = remember(hqs) { hqs.groupBy(::pasta) }
    val atual = aberta
    if (atual == null) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items((regras.map { it.first } + OUTRAS).filter { it in grupos }) { nome ->
                val lista = grupos.getValue(nome)
                Card(Modifier.fillMaxWidth().clickable { aberta = nome }) {
                    Column(Modifier.padding(16.dp)) {
                        Text("📁 $nome", style = MaterialTheme.typography.titleLarge)
                        Text("${lista.count { it.status == 2 }} de ${lista.size} lidas")
                    }
                }
            }
        }
    } else {
        BackHandler { aberta = null }
        val lista = grupos[atual].orEmpty()
        Column {
            TextButton(onClick = { aberta = null }) { Text("← $atual") }
            val posicao = rememberLazyListState(lista.indexOfFirst { it.status != 2 }.coerceAtLeast(0))
            LazyColumn(state = posicao, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(lista, key = { it.titulo }) { h -> Item(h) { vm.marcar(it, (it.status + 1) % 3) } }
            }
        }
    }
}
