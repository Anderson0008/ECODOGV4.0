package com.universidadsanmateo.ecodog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.universidadsanmateo.ecodog.data.ItemCarrito
import com.universidadsanmateo.ecodog.data.Producto
import com.universidadsanmateo.ecodog.data.cop
import com.universidadsanmateo.ecodog.ui.components.TarjetaEco
import com.universidadsanmateo.ecodog.ui.components.Titulo

@Composable
fun CarritoScreen(
    lineas: List<ItemCarrito>,
    total: Int,
    onSumar: (Producto) -> Unit,
    onQuitar: (Producto) -> Unit,
    onVaciar: () -> Unit,
    onPagar: () -> Unit
) {
    var confirmarVaciado by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Titulo("Mi carrito")
        if (lineas.isEmpty()) {
            Text("Tu carrito está vacío")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(lineas, key = { it.producto.id }) { item ->
                    TarjetaEco {
                        Text(item.producto.nombre, style = MaterialTheme.typography.titleMedium)
                        Text((item.producto.precio * item.cantidad).cop())
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(onClick = { onQuitar(item.producto) }) { Text("-") }
                            Text("x${item.cantidad}")
                            OutlinedButton(onClick = { onSumar(item.producto) }) { Text("+") }
                        }
                    }
                }
            }
            Text("Total: ${total.cop()}", style = MaterialTheme.typography.titleLarge)
            Button(onClick = onPagar, modifier = Modifier.fillMaxWidth()) { Text("Ir a pagar") }
            OutlinedButton(onClick = { confirmarVaciado = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Vaciar carrito")
            }
        }
    }

    if (confirmarVaciado) {
        AlertDialog(
            onDismissRequest = { confirmarVaciado = false },
            title = { Text("¿Vaciar el carrito?") },
            text = { Text("Se quitarán todos los productos.") },
            confirmButton = {
                TextButton(onClick = { confirmarVaciado = false; onVaciar() }) { Text("Vaciar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarVaciado = false }) { Text("Cancelar") }
            }
        )
    }
}
