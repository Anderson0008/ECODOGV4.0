package com.universidadsanmateo.ecodog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EcodogDao {
    // Usuarios
    @Insert
    suspend fun insertarUsuario(usuario: Usuario): Long

    @Query("SELECT * FROM usuarios WHERE correo = :correo LIMIT 1")
    suspend fun usuarioPorCorreo(correo: String): Usuario?

    @Query("SELECT * FROM usuarios WHERE id = :id")
    suspend fun usuarioPorId(id: Long): Usuario?

    // Pedidos
    @Insert
    suspend fun insertarPedido(pedido: Pedido): Long

    @Query("SELECT * FROM pedidos WHERE usuarioId = :usuarioId ORDER BY id DESC")
    fun pedidos(usuarioId: Long): Flow<List<Pedido>>

    @Query("SELECT estado FROM pedidos WHERE id = :id")
    suspend fun estadoPedido(id: Long): Int?

    @Query("UPDATE pedidos SET estado = :estado WHERE id = :id")
    suspend fun cambiarEstadoPedido(id: Long, estado: Int)

    @Query("SELECT id FROM pedidos WHERE usuarioId = :usuarioId AND estado < :estadoFinal")
    suspend fun pedidosPendientes(usuarioId: Long, estadoFinal: Int): List<Long>

    // Donaciones
    @Insert
    suspend fun insertarDonacion(donacion: Donacion): Long

    @Query("SELECT * FROM donaciones WHERE usuarioId = :usuarioId ORDER BY id DESC")
    fun donaciones(usuarioId: Long): Flow<List<Donacion>>

    @Query("SELECT estado FROM donaciones WHERE id = :id")
    suspend fun estadoDonacion(id: Long): Int?

    @Query("UPDATE donaciones SET estado = :estado WHERE id = :id")
    suspend fun cambiarEstadoDonacion(id: Long, estado: Int)

    @Query("SELECT id FROM donaciones WHERE usuarioId = :usuarioId AND estado < :estadoFinal")
    suspend fun donacionesPendientes(usuarioId: Long, estadoFinal: Int): List<Long>
}
