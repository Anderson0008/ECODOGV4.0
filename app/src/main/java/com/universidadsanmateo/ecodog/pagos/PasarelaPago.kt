package com.universidadsanmateo.ecodog.pagos

/** Un dato que la pasarela le pide al usuario. */
data class CampoPago(
    val clave: String,
    val etiqueta: String,
    val formato: Regex,
    val error: String,
    val numerico: Boolean = false
)

sealed interface ResultadoPago {
    data class Aprobado(val referencia: String) : ResultadoPago
    data class Rechazado(val motivo: String) : ResultadoPago
}

/** Interfaz objetivo (Target) del patrón Adapter: lo único que conoce la app. */
interface PasarelaPago {
    val nombre: String
    val ayuda: String
    val campos: List<CampoPago>
    fun pagar(monto: Int, datos: Map<String, String>): ResultadoPago
}
