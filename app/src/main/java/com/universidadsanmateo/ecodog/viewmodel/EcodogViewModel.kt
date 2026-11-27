package com.universidadsanmateo.ecodog.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.universidadsanmateo.ecodog.EcodogApplication
import com.universidadsanmateo.ecodog.data.ItemCarrito
import com.universidadsanmateo.ecodog.data.Producto
import com.universidadsanmateo.ecodog.data.Repositorio
import com.universidadsanmateo.ecodog.data.local.Donacion
import com.universidadsanmateo.ecodog.data.local.Pedido
import com.universidadsanmateo.ecodog.data.local.Usuario
import com.universidadsanmateo.ecodog.observer.EventoEstado
import com.universidadsanmateo.ecodog.observer.ObservadorEstado
import com.universidadsanmateo.ecodog.observer.TipoSeguimiento
import com.universidadsanmateo.ecodog.pagos.PasarelaPago
import com.universidadsanmateo.ecodog.pagos.ResultadoPago
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface EstadoPago {
    data object Inactivo : EstadoPago
    data object Procesando : EstadoPago
    data class Aprobado(val referencia: String, val total: Int) : EstadoPago
    data class Rechazado(val motivo: String) : EstadoPago
}

/** Estado de la interfaz. También es un observador: muestra los avisos dentro de la app. */
@OptIn(ExperimentalCoroutinesApi::class)
class EcodogViewModel(application: Application) : AndroidViewModel(application), ObservadorEstado {

    private val app = application as EcodogApplication
    private val repo = app.repositorio
    private val usuarioId = MutableStateFlow(repo.usuarioId)

    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var carrito by mutableStateOf(repo.leerCarrito())
        private set
    var estadoPago by mutableStateOf<EstadoPago>(EstadoPago.Inactivo)
        private set

    val pedidos = usuarioId.flatMapLatest { repo.dao.pedidos(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList<Pedido>())
    val donaciones = usuarioId.flatMapLatest { repo.dao.donaciones(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList<Donacion>())

    private val canalAvisos = Channel<String>(Channel.BUFFERED)
    val avisos = canalAvisos.receiveAsFlow()

    val sesionIniciada: Boolean get() = repo.usuarioId != Repositorio.SIN_SESION
    val cantidadCarrito: Int get() = carrito.sumOf { it.cantidad }
    val totalCarrito: Int get() = carrito.sumOf { it.producto.precio * it.cantidad }

    init {
        app.sujeto.suscribir(this)
        viewModelScope.launch {
            usuario = repo.dao.usuarioPorId(repo.usuarioId)
            reanudarSeguimientos()
        }
    }

    override fun actualizar(evento: EventoEstado) {
        if (evento.usuarioId == repo.usuarioId) canalAvisos.trySend(evento.mensaje)
    }

    override fun onCleared() {
        app.sujeto.desuscribir(this)
    }

    // ---------- Cuenta ----------
    fun registrar(nombre: String, correo: String, telefono: String, clave: String, alTerminar: (Boolean) -> Unit) {
        viewModelScope.launch { alTerminar(repo.registrar(nombre, correo, telefono, clave)) }
    }

    fun ingresar(correo: String, clave: String, alTerminar: (Boolean) -> Unit) {
        viewModelScope.launch {
            val valido = repo.ingresar(correo, clave)
            if (valido) {
                usuario = repo.dao.usuarioPorId(repo.usuarioId)
                usuarioId.value = repo.usuarioId
                carrito = repo.leerCarrito()
                reanudarSeguimientos()
            }
            alTerminar(valido)
        }
    }

    fun cerrarSesion() {
        repo.usuarioId = Repositorio.SIN_SESION
        usuarioId.value = Repositorio.SIN_SESION
        usuario = null
        carrito = emptyList()
    }

    // ---------- Carrito ----------
    fun agregar(producto: Producto) {
        val existe = carrito.any { it.producto.id == producto.id }
        actualizarCarrito(
            if (existe) carrito.map {
                if (it.producto.id == producto.id) it.copy(cantidad = it.cantidad + 1) else it
            } else carrito + ItemCarrito(producto, 1)
        )
    }

    fun quitar(producto: Producto) {
        actualizarCarrito(
            carrito.map {
                if (it.producto.id == producto.id) it.copy(cantidad = it.cantidad - 1) else it
            }.filter { it.cantidad > 0 }
        )
    }

    fun vaciarCarrito() = actualizarCarrito(emptyList())

    private fun actualizarCarrito(nuevo: List<ItemCarrito>) {
        carrito = nuevo
        repo.guardarCarrito(nuevo)
    }

    // ---------- Pagos ----------
    fun pagar(pasarela: PasarelaPago, datos: Map<String, String>) {
        if (estadoPago == EstadoPago.Procesando || carrito.isEmpty()) return
        estadoPago = EstadoPago.Procesando
        val total = totalCarrito
        val detalle = carrito.joinToString { "${it.cantidad} x ${it.producto.nombre}" }
        viewModelScope.launch {
            delay(1500) // simula el tiempo de respuesta de la pasarela
            estadoPago = when (val resultado = pasarela.pagar(total, datos)) {
                is ResultadoPago.Rechazado -> EstadoPago.Rechazado(resultado.motivo)
                is ResultadoPago.Aprobado -> {
                    val id = repo.dao.insertarPedido(
                        Pedido(
                            usuarioId = repo.usuarioId, fecha = ahora(), detalle = detalle,
                            total = total, metodoPago = pasarela.nombre, referencia = resultado.referencia
                        )
                    )
                    vaciarCarrito()
                    app.seguimiento.seguir(TipoSeguimiento.PEDIDO, id, repo.usuarioId)
                    EstadoPago.Aprobado(resultado.referencia, total)
                }
            }
        }
    }

    fun reiniciarPago() {
        if (estadoPago != EstadoPago.Procesando) estadoPago = EstadoPago.Inactivo
    }

    // ---------- Donaciones ----------
    fun registrarDonacion(donacion: Donacion, alTerminar: () -> Unit) {
        viewModelScope.launch {
            val id = repo.dao.insertarDonacion(
                donacion.copy(usuarioId = repo.usuarioId, fecha = ahora())
            )
            app.seguimiento.seguir(TipoSeguimiento.DONACION, id, repo.usuarioId)
            alTerminar()
        }
    }

    /** Si la app se cerró a mitad de un seguimiento, lo retoma. */
    private suspend fun reanudarSeguimientos() {
        val uid = repo.usuarioId
        if (uid == Repositorio.SIN_SESION) return
        val propiosPedidos = repo.dao.pedidosPendientes(uid, TipoSeguimiento.PEDIDO.estados.lastIndex)
        val propiasDonaciones = repo.dao.donacionesPendientes(uid, TipoSeguimiento.DONACION.estados.lastIndex)
        propiosPedidos.forEach { app.seguimiento.seguir(TipoSeguimiento.PEDIDO, it, uid) }
        propiasDonaciones.forEach { app.seguimiento.seguir(TipoSeguimiento.DONACION, it, uid) }
    }

    private fun ahora(): String =
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
}
