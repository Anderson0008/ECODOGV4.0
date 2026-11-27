package com.universidadsanmateo.ecodog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.universidadsanmateo.ecodog.data.Catalogo
import com.universidadsanmateo.ecodog.data.Producto
import com.universidadsanmateo.ecodog.data.cop
import com.universidadsanmateo.ecodog.ui.components.BotonVolver
import com.universidadsanmateo.ecodog.ui.components.Titulo

/** Recibe el id del producto como parámetro de navegación. */
@Composable
fun DetalleScreen(productoId: Int, onAgregar: (Producto, Int) -> Unit, onVolver: () -> Unit) {
    var cantidad by rememberSaveable { mutableIntStateOf(1) }
    val producto = Catalogo.porId(productoId)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        BotonVolver(onVolver)
        if (producto == null) {
            Text("Producto no encontrado")
            return@Column
        }
        Titulo(producto.nombre)
        Text(producto.descripcion)
        Text(producto.precio.cop(), style = MaterialTheme.typography.titleLarge)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedButton(onClick = { cantidad-- }, enabled = cantidad > 1) { Text("-") }
            Text("$cantidad", style = MaterialTheme.typography.titleLarge)
            OutlinedButton(onClick = { cantidad++ }, enabled = cantidad < 10) { Text("+") }
        }
        Button(onClick = { onAgregar(producto, cantidad) }, modifier = Modifier.fillMaxWidth()) {
            Text("Agregar al carrito: ${(producto.precio * cantidad).cop()}")
        }
    }
}
