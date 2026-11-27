package com.universidadsanmateo.ecodog.observer

import com.universidadsanmateo.ecodog.data.local.EcodogDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Como no hay servidor, simula el avance de los estados cada pocos segundos,
 * lo guarda en Room y avisa a los observadores. Funciona mientras la app siga viva.
 */
class SeguimientoSimulado(
    private val dao: EcodogDao,
    private val sujeto: SujetoEstado,
    private val scope: CoroutineScope
) {
    private val activos = mutableSetOf<Pair<TipoSeguimiento, Long>>()

    fun seguir(tipo: TipoSeguimiento, id: Long, usuarioId: Long) {
        if (!activos.add(tipo to id)) return
        scope.launch {
            var estado = leer(tipo, id)
            while (estado != null && estado < tipo.estados.lastIndex) {
                delay(INTERVALO_MS)
                estado++
                when (tipo) {
                    TipoSeguimiento.PEDIDO -> dao.cambiarEstadoPedido(id, estado)
                    TipoSeguimiento.DONACION -> dao.cambiarEstadoDonacion(id, estado)
                }
                sujeto.notificar(EventoEstado(tipo, id, usuarioId, estado))
            }
            activos.remove(tipo to id)
        }
    }

    private suspend fun leer(tipo: TipoSeguimiento, id: Long): Int? = when (tipo) {
        TipoSeguimiento.PEDIDO -> dao.estadoPedido(id)
        TipoSeguimiento.DONACION -> dao.estadoDonacion(id)
    }

    private companion object {
        const val INTERVALO_MS = 8_000L
    }
}
