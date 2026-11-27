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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.universidadsanmateo.ecodog.data.cop
import com.universidadsanmateo.ecodog.pagos.Pasarelas
import com.universidadsanmateo.ecodog.ui.components.BotonVolver
import com.universidadsanmateo.ecodog.ui.components.Titulo

/** Elegir el método redirige a la pasarela correspondiente. */
@Composable
fun PagosScreen(total: Int, onElegir: (Int) -> Unit, onVolver: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BotonVolver(onVolver)
        Titulo("Medios de pago")
        Text("Total a pagar: ${total.cop()}", style = MaterialTheme.typography.titleLarge)
        Pasarelas.todas.forEachIndexed { indice, pasarela ->
            OutlinedButton(
                onClick = { onElegir(indice) },
                enabled = total > 0,
                modifier = Modifier.fillMaxWidth()
            ) { Text(pasarela.nombre) }
        }
    }
}
