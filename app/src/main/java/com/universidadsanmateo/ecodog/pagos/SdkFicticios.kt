package com.universidadsanmateo.ecodog.pagos

/*
 * "Librerías externas" inventadas. Cada una tiene una interfaz distinta,
 * como ocurre con las pasarelas reales. La app no las usa directamente.
 */

class EcoCardSdk {
    /** Devuelve 200 si aprueba y 402 si rechaza. Trabaja en centavos. */
    fun cobrar(numeroTarjeta: String, centavos: Long): Int =
        if (centavos <= 0 || numeroTarjeta.endsWith("0000")) 402 else 200
}

class BancoDemoApi {
    /** Recibe un mapa y responde con texto: "OK" o "ERROR:motivo". */
    fun transferir(datos: Map<String, String>): String =
        if (datos["usuario"] == "bloqueado") "ERROR:Usuario bloqueado" else "OK"
}

data class RespuestaBilletera(val aceptada: Boolean, val motivo: String)

class BilleteraDogClient {
    fun solicitarCobro(celular: String, valor: Double): RespuestaBilletera =
        if (valor > 500_000) RespuestaBilletera(false, "Supera el tope de la billetera (500.000)")
        else RespuestaBilletera(true, "Cobro aceptado para $celular")
}
