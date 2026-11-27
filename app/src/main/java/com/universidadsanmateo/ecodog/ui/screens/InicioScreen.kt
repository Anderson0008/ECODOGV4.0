package com.universidadsanmateo.ecodog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.universidadsanmateo.ecodog.ui.components.TarjetaEco
import com.universidadsanmateo.ecodog.ui.components.Titulo

private val pasos = listOf(
    "1. Dona" to "Registra el material reciclable que quieres entregar.",
    "2. Recogemos" to "Programamos la recolección en tu hogar o empresa.",
    "3. Construimos" to "El material se convierte en casas para perros."
)

@Composable
fun InicioScreen(onVerCatalogo: () -> Unit, onDonar: () -> Unit, onVerHistorial: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Titulo("ECODOG")
        Text(
            "Casas para perros hechas con materiales reciclables.",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onVerCatalogo, modifier = Modifier.fillMaxWidth()) {
            Text("Ver catálogo")
        }
        OutlinedButton(onClick = onDonar, modifier = Modifier.fillMaxWidth()) {
            Text("Donar material")
        }
        TextButton(onClick = onVerHistorial, modifier = Modifier.fillMaxWidth()) {
            Text("Mis pedidos y donaciones")
        }
        Text("¿Cómo funciona?", style = MaterialTheme.typography.titleLarge)
        pasos.forEach { (titulo, texto) ->
            TarjetaEco {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(texto)
            }
        }
    }
}
