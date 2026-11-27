package com.universidadsanmateo.ecodog.data

import java.text.NumberFormat
import java.util.Locale

data class Producto(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val precio: Int,
    val categoria: String
)

data class ItemCarrito(val producto: Producto, val cantidad: Int)

/** Formatea un entero como pesos colombianos. */
fun Int.cop(): String =
    "\$" + NumberFormat.getInstance(Locale.forLanguageTag("es-CO")).format(this) + " COP"
