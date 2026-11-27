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
import com.universidadsanmateo.ecodog.ui.components.BotonVolver
import com.universidadsanmateo.ecodog.ui.components.CampoTexto
import com.universidadsanmateo.ecodog.ui.components.Casilla
import com.universidadsanmateo.ecodog.ui.components.Titulo

@Composable
fun RegistroScreen(
    onRegistrar: (String, String, String, String, (Boolean) -> Unit) -> Unit,
    onCreada: () -> Unit,
    onVolver: () -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var clave by rememberSaveable { mutableStateOf("") }
    var confirmacion by rememberSaveable { mutableStateOf("") }
    var acepta by rememberSaveable { mutableStateOf(false) }
    var intento by rememberSaveable { mutableStateOf(false) }
    var correoRepetido by rememberSaveable { mutableStateOf(false) }

    val errorNombre = if (nombre.trim().length < 3) "Mínimo 3 letras" else null
    val errorCorreo = if (!Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()) "Correo no válido" else null
    val errorTelefono = if (!telefono.matches(Regex("3\\d{9}"))) "10 dígitos, empieza por 3" else null
    val errorClave = if (clave.length < 8 || clave.none { it.isDigit() } || clave.none { it.isLetter() })
        "Mínimo 8 caracteres, con letras y números" else null
    val errorConfirmacion = if (confirmacion != clave) "Las contraseñas no coinciden" else null
    val valido = listOf(errorNombre, errorCorreo, errorTelefono, errorClave, errorConfirmacion)
        .all { it == null } && acepta

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BotonVolver(onVolver)
        Titulo("Crear cuenta")
        CampoTexto(nombre, { nombre = it }, "Nombre completo", errorNombre.takeIf { intento })
        CampoTexto(
            correo, { correo = it; correoRepetido = false }, "Correo electrónico",
            if (correoRepetido) "Ese correo ya está registrado" else errorCorreo.takeIf { intento },
            KeyboardType.Email
        )
        CampoTexto(telefono, { telefono = it }, "Celular", errorTelefono.takeIf { intento }, KeyboardType.Phone)
        CampoTexto(
            clave, { clave = it }, "Contraseña", errorClave.takeIf { intento },
            KeyboardType.Password, PasswordVisualTransformation()
        )
        CampoTexto(
            confirmacion, { confirmacion = it }, "Confirmar contraseña", errorConfirmacion.takeIf { intento },
            KeyboardType.Password, PasswordVisualTransformation()
        )
        Casilla("Autorizo el tratamiento de mis datos", acepta) { acepta = it }
        if (intento && !acepta) Text("Debes autorizar para continuar")
        Button(
            onClick = {
                intento = true
                if (valido) {
                    onRegistrar(nombre, correo, telefono, clave) { creada ->
                        if (creada) onCreada() else correoRepetido = true
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Registrarme") }
    }
}
