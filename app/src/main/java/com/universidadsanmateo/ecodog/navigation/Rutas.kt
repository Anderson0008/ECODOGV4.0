package com.universidadsanmateo.ecodog.navigation

/** Destinos de la app. */
object Rutas {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val INICIO = "inicio"
    const val CATALOGO = "catalogo"
    const val CARRITO = "carrito"
    const val DONAR = "donar"
    const val INFO = "info"
    const val PAGOS = "pagos"
    const val HISTORIAL = "historial"
    const val MAPA = "mapa"

    const val ARG_METODO = "metodo"
    const val PASARELA = "pasarela/{$ARG_METODO}"

    fun pasarela(metodo: Int) = "pasarela/$metodo"

    const val ARG_PRODUCTO = "productoId"
    const val DETALLE = "detalle/{$ARG_PRODUCTO}"

    fun detalle(productoId: Int) = "detalle/$productoId"
}
