package com.universidadsanmateo.ecodog.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "usuarios", indices = [Index(value = ["correo"], unique = true)])
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val sal: String,
    val hash: String
)

@Entity(tableName = "pedidos")
data class Pedido(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val fecha: String,
    val detalle: String,
    val total: Int,
    val metodoPago: String,
    val referencia: String,
    val estado: Int = 0
)

@Entity(tableName = "donaciones")
data class Donacion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val fecha: String,
    val nombre: String,
    val telefono: String,
    val material: String,
    val condicion: String,
    val kilos: Double,
    val barrio: String,
    val direccion: String,
    val franja: String,
    val observaciones: String,
    val estado: Int = 0,
    val latitud: Double? = null,
    val longitud: Double? = null
)
