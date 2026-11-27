package com.universidadsanmateo.ecodog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng
import com.universidadsanmateo.ecodog.data.local.Donacion
import com.universidadsanmateo.ecodog.ui.components.CampoTexto
import com.universidadsanmateo.ecodog.ui.components.Casilla
import com.universidadsanmateo.ecodog.ui.components.Opciones
import com.universidadsanmateo.ecodog.ui.components.SelectorUbicacion
import com.universidadsanmateo.ecodog.ui.components.TarjetaEco
import com.universidadsanmateo.ecodog.ui.components.Titulo

private val materiales = listOf("Madera", "Plástico", "Cartón", "Metal")
private val condiciones = listOf("Bueno", "Regular")
private val franjas = listOf("Mañana (8-12)", "Tarde (2-6)")

@Composable
fun DonacionScreen(
    nombreInicial: String,
    telefonoInicial: String,
    onEnviar: (Donacion) -> Unit
) {
    var nombre by rememberSaveable(nombreInicial) { mutableStateOf(nombreInicial) }
    var telefono by rememberSaveable(telefonoInicial) { mutableStateOf(telefonoInicial) }
    var material by rememberSaveable { mutableStateOf(materiales.first()) }
    var condicion by rememberSaveable { mutableStateOf(condiciones.first()) }
    var kilos by rememberSaveable { mutableStateOf("") }
    var barrio by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var franja by rememberSaveable { mutableStateOf(franjas.first()) }
    var observaciones by rememberSaveable { mutableStateOf("") }
    var acepta by rememberSaveable { mutableStateOf(false) }
    var intento by rememberSaveable { mutableStateOf(false) }
    var latitud by rememberSaveable { mutableStateOf<Double?>(null) }
    var longitud by rememberSaveable { mutableStateOf<Double?>(null) }
    var mostrarMapa by rememberSaveable { mutableStateOf(false) }
    val ubicacion = if (latitud != null && longitud != null) LatLng(latitud!!, longitud!!) else null

    val peso = kilos.replace(',', '.').toDoubleOrNull()
    val errorNombre = if (nombre.trim().length < 3) "Escribe tu nombre" else null
    val errorTelefono = if (!telefono.matches(Regex("3\\d{9}"))) "10 dígitos, empieza por 3" else null
    val errorPeso = if (peso == null || peso <= 0 || peso > 1000) "Un peso entre 0 y 1000 kg" else null
    val errorBarrio = if (barrio.trim().length < 3) "Escribe el barrio" else null
    val errorDireccion = if (direccion.trim().length < 5) "Escribe la dirección" else null
    val valido = listOf(errorNombre, errorTelefono, errorPeso, errorBarrio, errorDireccion)
        .all { it == null } && acepta

    Column(
        modifier = Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Titulo("Donar material")
        TarjetaEco {
            Text("1. Tus datos", style = MaterialTheme.typography.titleMedium)
            CampoTexto(nombre, { nombre = it }, "Nombre", errorNombre.takeIf { intento })
            CampoTexto(telefono, { telefono = it }, "Celular", errorTelefono.takeIf { intento }, KeyboardType.Phone)
        }
        TarjetaEco {
            Text("2. El material", style = MaterialTheme.typography.titleMedium)
            Opciones(materiales, material) { material = it }
            Text("Estado del material")
            Opciones(condiciones, condicion) { condicion = it }
            CampoTexto(kilos, { kilos = it }, "Peso aproximado (kg)", errorPeso.takeIf { intento }, KeyboardType.Decimal)
        }
        TarjetaEco {
            Text("3. Recolección", style = MaterialTheme.typography.titleMedium)
            CampoTexto(barrio, { barrio = it }, "Barrio", errorBarrio.takeIf { intento })
            CampoTexto(direccion, { direccion = it }, "Dirección", errorDireccion.takeIf { intento })
            Opciones(franjas, franja) { franja = it }
            CampoTexto(observaciones, { observaciones = it.take(120) }, "Observaciones (opcional)")
            Text(
                if (ubicacion != null) "Punto marcado en el mapa" else "Aún no marcas el punto en el mapa (opcional)"
            )
            OutlinedButton(onClick = { mostrarMapa = true }, modifier = Modifier.fillMaxWidth()) {
                Text(if (ubicacion != null) "Cambiar ubicación en el mapa" else "Marcar ubicación en el mapa")
            }
        }
        Casilla("Autorizo que me contacten para la recolección", acepta) { acepta = it }
        if (intento && !valido) Text("Revisa los campos marcados", color = MaterialTheme.colorScheme.error)
        Button(
            onClick = {
                intento = true
                if (valido && peso != null) {
                    onEnviar(
                        Donacion(
                            usuarioId = 0, fecha = "", nombre = nombre.trim(), telefono = telefono,
                            material = material, condicion = condicion, kilos = peso,
                            barrio = barrio.trim(), direccion = direccion.trim(), franja = franja,
                            observaciones = observaciones.trim(),
                            latitud = latitud, longitud = longitud
                        )
                    )
                    kilos = ""
                    observaciones = ""
                    acepta = false
                    intento = false
                    latitud = null
                    longitud = null
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Solicitar recolección") }
    }

    if (mostrarMapa) {
        SelectorUbicacion(
            inicial = ubicacion,
            onConfirmar = { punto ->
                latitud = punto.latitude
                longitud = punto.longitude
                mostrarMapa = false
            },
            onCerrar = { mostrarMapa = false }
        )
    }
}
