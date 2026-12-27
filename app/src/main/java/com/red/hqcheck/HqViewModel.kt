package com.red.hqcheck

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HqViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = Banco.abrir(app).dao()
    val hqs = dao.todas().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init { viewModelScope.launch { dao.inserir(catalogo) } }

    fun avancar(hq: Hq) = viewModelScope.launch {
        val novo = (hq.status + 1) % 3
        val agora = System.currentTimeMillis()
        dao.atualizar(hq.copy(status = novo, atualizado = agora, lidaEm = if (novo == 2) agora else null))
    }
}
