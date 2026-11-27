package com.universidadsanmateo.ecodog.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

private val BOGOTA = LatLng(4.7110, -74.0721)

/**
 * Mapa a pantalla completa para elegir el punto de recolección.
 * Se toca el mapa para colocar el marcador y se confirma con el botón.
 * Va en un diálogo para que el gesto del mapa no choque con el scroll del formulario.
 */
@Composable
fun SelectorUbicacion(
    inicial: LatLng?,
    onConfirmar: (LatLng) -> Unit,
    onCerrar: () -> Unit
) {
    var elegido by remember { mutableStateOf(inicial) }
    val camara = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(inicial ?: BOGOTA, if (inicial != null) 16f else 11f)
    }

    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
                Text(
                    "Toca el mapa para marcar dónde recogemos el material",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp)
                )
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = camara,
                        onMapClick = { elegido = it }
                    ) {
                        elegido?.let { punto ->
                            val estado = remember(punto) { MarkerState(position = punto) }
                            Marker(state = estado, title = "Punto de recolección")
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(onClick = onCerrar, modifier = Modifier.weight(1f)) {
                        Text("Cancelar")
                    }
                    Button(
                        onClick = { elegido?.let(onConfirmar) },
                        enabled = elegido != null,
                        modifier = Modifier.weight(1f)
                    ) { Text("Confirmar") }
                }
            }
        }
    }
}
