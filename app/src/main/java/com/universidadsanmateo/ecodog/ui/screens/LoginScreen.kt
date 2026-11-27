package com.universidadsanmateo.ecodog.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.universidadsanmateo.ecodog.ui.components.CampoTexto
import com.universidadsanmateo.ecodog.ui.components.Titulo

@Composable
fun LoginScreen(
    onIngresar: (String, String, (Boolean) -> Unit) -> Unit,
    onSesionIniciada: () -> Unit,
    onCrearCuenta: () -> Unit
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var errorCorreo by rememberSaveable { mutableStateOf<String?>(null) }
    var errorClave by rememberSaveable { mutableStateOf<String?>(null) }

    fun validar(): Boolean {
        errorCorreo = if (Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()) null
        else "Escribe un correo válido"
        errorClave = if (clave.isNotEmpty()) null else "Escribe tu contraseña"
        return errorCorreo == null && errorClave == null
    }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Titulo("ECODOG")
        Text("Inicia sesión para continuar", color = MaterialTheme.colorScheme.onSurfaceVariant)

        CampoTexto(
            valor = correo,
            onCambio = { correo = it; errorCorreo = null },
            etiqueta = "Correo electrónico",
            error = errorCorreo,
            teclado = KeyboardType.Email
        )
        CampoTexto(
            valor = clave,
            onCambio = { clave = it; errorClave = null },
            etiqueta = "Contraseña",
            error = errorClave,
            teclado = KeyboardType.Password,
            transformacion = PasswordVisualTransformation()
        )

        Button(
            onClick = {
                if (!validar()) return@Button
                onIngresar(correo.trim(), clave) { valido ->
                    if (valido) onSesionIniciada() else errorClave = "Correo o contraseña incorrectos"
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Ingresar") }

        OutlinedButton(onClick = onCrearCuenta, modifier = Modifier.fillMaxWidth()) {
            Text("Crear cuenta")
        }
    }
}
