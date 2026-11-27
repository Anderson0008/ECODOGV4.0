package com.universidadsanmateo.ecodog.observer

enum class TipoSeguimiento(val titulo: String, val estados: List<String>) {
    PEDIDO("Pedido", listOf("Recibido", "En preparación", "En camino", "Entregado")),
    DONACION("Donación", listOf("Recibida", "Programada", "En recolección", "Recogida"))
}

data class EventoEstado(val tipo: TipoSeguimiento, val id: Long, val usuarioId: Long, val estado: Int) {
    val mensaje: String get() = "${tipo.titulo} #$id: ${tipo.estados[estado]}"
}

/** Observador: reacciona cuando cambia un estado. */
fun interface ObservadorEstado {
    fun actualizar(evento: EventoEstado)
}

/** Sujeto observado: mantiene la lista de observadores y les avisa. */
class SujetoEstado {
    private val observadores = mutableListOf<ObservadorEstado>()

    fun suscribir(observador: ObservadorEstado) {
        if (observador !in observadores) observadores.add(observador)
    }

    fun desuscribir(observador: ObservadorEstado) {
        observadores.remove(observador)
    }

    fun notificar(evento: EventoEstado) {
        observadores.toList().forEach { it.actualizar(evento) }
    }
}
