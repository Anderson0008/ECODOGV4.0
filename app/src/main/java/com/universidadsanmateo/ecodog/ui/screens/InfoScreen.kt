package com.universidadsanmateo.ecodog.ui.screens

import android.content.ActivityNotFoundException
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.universidadsanmateo.ecodog.ui.components.TarjetaEco
import com.universidadsanmateo.ecodog.ui.components.Titulo

// PENDIENTE: son los enlaces de la versión anterior; cambiarlos por los definitivos
private val enlaces = listOf(
    "Facebook" to "https://www.facebook.com/ecorecolecta",
    "Instagram" to "https://www.instagram.com/ecorecolecta",
    "WhatsApp" to "https://wa.me/5730000000",
    "Sitio web" to "https://www.ecorecolecta.com"
)

@Composable
fun InfoScreen(
    correo: String,
    onCerrarSesion: () -> Unit,
    onMensaje: (String) -> Unit,
    onVerMapa: () -> Unit
) {
    val navegador = LocalUriHandler.current

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Titulo("Conócenos")
        TarjetaEco {
            Text("ECODOG recolecta materiales reciclables para construir casas para perros.")
        }
        TarjetaEco {
            Text("Bogotá, Colombia")
            Text("Tel: +57 300 123 4567")
            Text("contacto@ecodog.com")
        }

        Button(onClick = onVerMapa, modifier = Modifier.fillMaxWidth()) {
            Text("Ver mapa")
        }

        enlaces.forEach { (nombre, url) ->
            OutlinedButton(
                onClick = {
                    try {
                        navegador.openUri(url)
                    } catch (e: ActivityNotFoundException) {
                        onMensaje("No hay una aplicación para abrir el enlace")
                    } catch (e: IllegalArgumentException) {
                        onMensaje("No se pudo abrir el enlace")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(nombre) }
        }
        Text("Sesión: $correo")
        Button(onClick = onCerrarSesion, modifier = Modifier.fillMaxWidth()) {
            Text("Cerrar sesión")
        }
    }
}