package com.universidadsanmateo.ecodog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.universidadsanmateo.ecodog.data.local.Donacion
import com.universidadsanmateo.ecodog.data.local.Pedido
import com.universidadsanmateo.ecodog.data.cop
import com.universidadsanmateo.ecodog.observer.TipoSeguimiento
import com.universidadsanmateo.ecodog.ui.components.BotonVolver
import com.universidadsanmateo.ecodog.ui.components.TarjetaEco
import com.universidadsanmateo.ecodog.ui.components.Titulo

@Composable
fun HistorialScreen(pedidos: List<Pedido>, donaciones: List<Donacion>, onVolver: () -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { BotonVolver(onVolver) }
        item { Titulo("Mi historial") }

        item { Text("Pedidos", style = MaterialTheme.typography.titleLarge) }
        if (pedidos.isEmpty()) item { Text("Aún no tienes pedidos") }
        items(pedidos) { pedido ->
            TarjetaEco {
                Text(pedido.fecha, style = MaterialTheme.typography.titleMedium)
                Text(pedido.detalle)
                Text("${pedido.total.cop()} - ${pedido.metodoPago}")
                Text("Referencia: ${pedido.referencia}")
                Estado(TipoSeguimiento.PEDIDO, pedido.estado)
            }
        }

        item { Text("Donaciones", style = MaterialTheme.typography.titleLarge) }
        if (donaciones.isEmpty()) item { Text("Aún no tienes donaciones") }
        items(donaciones) { donacion ->
            TarjetaEco {
                Text(donacion.fecha, style = MaterialTheme.typography.titleMedium)
                Text("${donacion.material}: ${donacion.kilos} kg")
                Text("${donacion.direccion}, ${donacion.barrio} - ${donacion.franja}")
                if (donacion.latitud != null && donacion.longitud != null) {
                    Text("Ubicación marcada en el mapa")
                }
                Estado(TipoSeguimiento.DONACION, donacion.estado)
            }
        }
    }
}

@Composable
private fun Estado(tipo: TipoSeguimiento, estado: Int) {
    Text("Estado: ${tipo.estados[estado]}", color = MaterialTheme.colorScheme.primary)
    LinearProgressIndicator(
        progress = { (estado + 1f) / tipo.estados.size },
        modifier = Modifier.fillMaxWidth()
    )
}
