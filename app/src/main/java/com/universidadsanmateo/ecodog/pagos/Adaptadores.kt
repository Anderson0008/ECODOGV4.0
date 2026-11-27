package com.universidadsanmateo.ecodog.pagos

private fun referencia(prefijo: String) = "$prefijo-${System.currentTimeMillis() % 1_000_000}"

class TarjetaAdapter(private val sdk: EcoCardSdk = EcoCardSdk()) : PasarelaPago {
    override val nombre = "EcoCard (tarjeta)"
    override val ayuda = "Prueba: 16 dígitos inventados. Si termina en 0000 se rechaza."
    override val campos = listOf(
        CampoPago("numero", "Número de tarjeta", Regex("\\d{16}"), "Son 16 dígitos", true),
        CampoPago("vence", "Vence (MM/AA)", Regex("(0[1-9]|1[0-2])/\\d{2}"), "Formato MM/AA"),
        CampoPago("cvv", "CVV", Regex("\\d{3}"), "Son 3 dígitos", true)
    )

    override fun pagar(monto: Int, datos: Map<String, String>): ResultadoPago {
        val codigo = sdk.cobrar(datos.getValue("numero"), monto * 100L)
        return if (codigo == 200) ResultadoPago.Aprobado(referencia("TC"))
        else ResultadoPago.Rechazado("Tarjeta rechazada (código $codigo)")
    }
}

class TransferenciaAdapter(private val api: BancoDemoApi = BancoDemoApi()) : PasarelaPago {
    override val nombre = "BancoDemo (transferencia)"
    override val ayuda = "Prueba: cualquier usuario inventado. El usuario 'bloqueado' se rechaza."
    override val campos = listOf(
        CampoPago("usuario", "Usuario de prueba", Regex("[A-Za-z0-9]{4,20}"), "De 4 a 20 letras o números")
    )

    override fun pagar(monto: Int, datos: Map<String, String>): ResultadoPago {
        val respuesta = api.transferir(datos + ("valor" to monto.toString()))
        return if (respuesta == "OK") ResultadoPago.Aprobado(referencia("TR"))
        else ResultadoPago.Rechazado(respuesta.removePrefix("ERROR:"))
    }
}

class BilleteraAdapter(private val cliente: BilleteraDogClient = BilleteraDogClient()) : PasarelaPago {
    override val nombre = "BilleteraDog"
    override val ayuda = "Prueba: celular inventado. Más de 500.000 se rechaza."
    override val campos = listOf(
        CampoPago("celular", "Celular", Regex("3\\d{9}"), "10 dígitos, empieza por 3", true)
    )

    override fun pagar(monto: Int, datos: Map<String, String>): ResultadoPago {
        val respuesta = cliente.solicitarCobro(datos.getValue("celular"), monto.toDouble())
        return if (respuesta.aceptada) ResultadoPago.Aprobado(referencia("BD"))
        else ResultadoPago.Rechazado(respuesta.motivo)
    }
}

class ContraEntregaAdapter : PasarelaPago {
    override val nombre = "Contra entrega"
    override val ayuda = "Pagas en efectivo cuando recibas el pedido."
    override val campos = listOf(
        CampoPago("direccion", "Dirección de entrega", Regex(".{5,}"), "Escribe la dirección")
    )

    override fun pagar(monto: Int, datos: Map<String, String>): ResultadoPago =
        ResultadoPago.Aprobado(referencia("CE"))
}

/** Para agregar un método nuevo basta con crear su adaptador y sumarlo aquí. */
object Pasarelas {
    val todas: List<PasarelaPago> =
        listOf(TarjetaAdapter(), TransferenciaAdapter(), BilleteraAdapter(), ContraEntregaAdapter())
}
