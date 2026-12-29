package com.red.hqcheck

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun Raiz() {
    val auth = FirebaseAuth.getInstance()
    var logado by remember { mutableStateOf(auth.currentUser != null) }
    DisposableEffect(Unit) {
        val ouvinte = FirebaseAuth.AuthStateListener { logado = it.currentUser != null }
        auth.addAuthStateListener(ouvinte)
        onDispose { auth.removeAuthStateListener(ouvinte) }
    }
    Surface(Modifier.fillMaxSize()) { if (logado) App() else Login(auth) }
}

@Composable
fun Login(auth: FirebaseAuth) {
    var email by rememberSaveable { mutableStateOf("") }
    var senha by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf("") }
    val pronto = email.isNotBlank() && senha.length >= 6
    fun falha(e: Exception) { aviso = "Não deu certo: ${e.localizedMessage}" }
    Column(Modifier.safeDrawingPadding().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("CHECK MARVEL", style = MaterialTheme.typography.headlineLarge)
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("E-mail") }, singleLine = true)
        OutlinedTextField(senha, { senha = it }, Modifier.fillMaxWidth(), label = { Text("Senha (mínimo 6)") },
            singleLine = true, visualTransformation = PasswordVisualTransformation())
        Button({ auth.signInWithEmailAndPassword(email.trim(), senha).addOnFailureListener(::falha) },
            Modifier.fillMaxWidth(), enabled = pronto) { Text("Entrar") }
        OutlinedButton({ auth.createUserWithEmailAndPassword(email.trim(), senha).addOnFailureListener(::falha) },
            Modifier.fillMaxWidth(), enabled = pronto) { Text("Criar conta") }
        TextButton({
            auth.sendPasswordResetEmail(email.trim())
                .addOnSuccessListener { aviso = "Se houver conta, o e-mail de recuperação foi enviado." }
                .addOnFailureListener(::falha)
        }, enabled = email.isNotBlank()) { Text("Esqueci minha senha") }
        Text(aviso)
    }
}
