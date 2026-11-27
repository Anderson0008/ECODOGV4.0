package com.universidadsanmateo.ecodog.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.universidadsanmateo.ecodog.data.Catalogo
import com.universidadsanmateo.ecodog.data.Producto
import com.universidadsanmateo.ecodog.data.cop
import com.universidadsanmateo.ecodog.ui.components.TarjetaEco
import com.universidadsanmateo.ecodog.ui.components.Titulo

@Composable
fun CatalogoScreen(onVerDetalle: (Int) -> Unit, onAgregar: (Producto) -> Unit) {
    var categoria by rememberSaveable { mutableStateOf(Catalogo.CASAS) }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Titulo("Catálogo", Modifier.padding(top = 20.dp))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Catalogo.categorias.forEach { opcion ->
                FilterChip(
                    selected = categoria == opcion,
                    onClick = { categoria = opcion },
                    label = { Text(opcion) }
                )
            }
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            items(Catalogo.productos.filter { it.categoria == categoria }, key = { it.id }) { producto ->
                TarjetaProducto(
                    producto = producto,
                    onVerDetalle = { onVerDetalle(producto.id) },
                    onAgregar = { onAgregar(producto) }
                )
            }
        }
    }
}

@Composable
private fun TarjetaProducto(producto: Producto, onVerDetalle: () -> Unit, onAgregar: () -> Unit) {
    TarjetaEco {
        Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
        Text(producto.descripcion, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(producto.precio.cop(), color = MaterialTheme.colorScheme.primary)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onVerDetalle) { Text("Ver detalle") }
            Button(onClick = onAgregar) { Text("Agregar") }
        }
    }
}
