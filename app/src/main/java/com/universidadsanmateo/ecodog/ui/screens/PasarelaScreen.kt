package com.universidadsanmateo.ecodog.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.universidadsanmateo.ecodog.data.cop
import com.universidadsanmateo.ecodog.pagos.PasarelaPago
import com.universidadsanmateo.ecodog.ui.components.BotonVolver
import com.universidadsanmateo.ecodog.ui.components.CampoTexto
import com.universidadsanmateo.ecodog.ui.components.Titulo
import com.universidadsanmateo.ecodog.viewmodel.EstadoPago

/** Pasarela ficticia. Los datos de pago no se guardan (por eso usa remember y no rememberSaveable). */
@Composable
fun PasarelaScreen(
    pasarela: PasarelaPago,
    total: Int,
    estado: EstadoPago,
    onPagar: (Map<String, String>) -> Unit,
    onVerPedido: () -> Unit,
    onVolver: () -> Unit
) {
    var datos by remember { mutableStateOf(emptyMap<String, String>()) }
    var intento by remember { mutableStateOf(false) }
    val procesando = estado == EstadoPago.Procesando

    BackHandler(enabled = procesando) { }

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Titulo(pasarela.nombre)
        Text("PASARELA FICTICIA. No ingreses datos reales.", color = MaterialTheme.colorScheme.error)

        if (estado is EstadoPago.Aprobado) {
            Text("Pago aprobado", style = MaterialTheme.typography.titleLarge)
            Text("Referencia: ${estado.referencia}")
            Text("Valor: ${estado.total.cop()}")
            Button(onClick = onVerPedido, modifier = Modifier.fillMaxWidth()) { Text("Ver mi pedido") }
        } else {
            if (!procesando) BotonVolver(onVolver)
            Text("Total: ${total.cop()}", style = MaterialTheme.typography.titleLarge)
            Text(pasarela.ayuda, style = MaterialTheme.typography.bodySmall)
            pasarela.campos.forEach { campo ->
                val valor = datos[campo.clave].orEmpty()
                CampoTexto(
                    valor = valor,
                    onCambio = { datos = datos + (campo.clave to it) },
                    etiqueta = campo.etiqueta,
                    error = campo.error.takeIf { intento && !campo.formato.matches(valor) },
                    teclado = if (campo.numerico) KeyboardType.Number else KeyboardType.Text
                )
            }
            if (estado is EstadoPago.Rechazado) {
                Text("Pago rechazado: ${estado.motivo}", color = MaterialTheme.colorScheme.error)
            }
            if (procesando) {
                CircularProgressIndicator()
                Text("Procesando pago...")
            } else {
                Button(
                    onClick = {
                        intento = true
                        if (pasarela.campos.all { it.formato.matches(datos[it.clave].orEmpty()) }) {
                            onPagar(datos)
                        }
                    },
                    enabled = total > 0,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Pagar") }
            }
        }
    }
}
