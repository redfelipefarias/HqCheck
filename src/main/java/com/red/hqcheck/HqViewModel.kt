package com.red.hqcheck

import android.app.Application
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.net.URLEncoder
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.File
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray

private const val GUIA = "https://raw.githubusercontent.com/redfelipefarias/HqCheck/master/guia.json"

class HqViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = Banco.abrir(app).dao()
    private val arquivo = File(app.filesDir, "guia.json")
    private val guia = MutableStateFlow(listOf<Hq>())
    var aviso by mutableStateOf("Atualizando o guia...")
        private set

    // ordem vem do guia; o progresso vem do banco
    val hqs = combine(guia, dao.todas()) { g, salvas ->
        val porTitulo = salvas.associateBy { it.titulo }
        g.map { porTitulo[it.titulo] ?: it }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val auth = FirebaseAuth.getInstance()
    private var registro: ListenerRegistration? = null

    private fun nuvem() = auth.currentUser?.let {
        FirebaseFirestore.getInstance().collection("usuarios").document(it.uid).collection("progresso")
    }

    // baixa o progresso da conta e acompanha mudanças
    private val aoLogar = FirebaseAuth.AuthStateListener {
        registro?.remove()
        registro = nuvem()?.addSnapshotListener { foto, _ ->
            val salvas = foto?.documentChanges?.mapNotNull { m ->
                val d = m.document
                val titulo = d.getString("titulo") ?: return@mapNotNull null
                Hq(titulo, d.getLong("ano")?.toInt() ?: 0, d.getString("categoria") ?: "",
                    d.getLong("status")?.toInt() ?: 0, d.getLong("atualizado") ?: 0, d.getLong("lidaEm"))
            }.orEmpty()
            viewModelScope.launch { salvas.forEach { hq -> dao.salvar(hq) } }
        }
    }

    fun sair() = viewModelScope.launch {
        registro?.remove()
        dao.limpar()
        auth.signOut()
    }

    override fun onCleared() {
        auth.removeAuthStateListener(aoLogar)
        registro?.remove()
    }

    init {
        auth.addAuthStateListener(aoLogar)
        viewModelScope.launch(Dispatchers.IO) {
            if (arquivo.exists()) runCatching { guia.value = ler(arquivo.readText()) }
            aviso = try {
                val texto = URL(GUIA).openConnection()
                    .apply { connectTimeout = 15000; readTimeout = 30000 }
                    .getInputStream().bufferedReader().readText()
                guia.value = ler(texto)
                arquivo.writeText(texto)
                "Guia atualizado"
            } catch (e: Exception) {
                "Sem atualização (${e.javaClass.simpleName})"
            }
        }
    }

    private fun ler(texto: String): List<Hq> {
        val a = JSONArray(texto)
        return List(a.length()) {
            val h = a.getJSONArray(it)
            Hq(h.getString(0), h.getInt(1), h.getString(2))
        }
    }

    fun marcar(hq: Hq, novo: Int) = viewModelScope.launch {
        val agora = System.currentTimeMillis()
        val salva = hq.copy(status = novo, atualizado = agora, lidaEm = if (novo == 2) agora else null)
        dao.salvar(salva)
        nuvem()?.document(URLEncoder.encode(salva.titulo, "UTF-8"))?.set(salva)
    }
}
