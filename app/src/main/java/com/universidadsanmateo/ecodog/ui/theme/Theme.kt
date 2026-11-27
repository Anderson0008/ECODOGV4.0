package com.universidadsanmateo.ecodog.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val Esquema = darkColorScheme(
    primary = VerdeClaro,
    onPrimary = VerdeTexto,
    primaryContainer = VerdeOscuro,
    onPrimaryContainer = TextoClaro,
    secondaryContainer = VerdeOscuro,
    onSecondaryContainer = TextoClaro,
    background = Fondo,
    onBackground = TextoClaro,
    surface = Fondo,
    onSurface = TextoClaro,
    onSurfaceVariant = TextoSuave,
    surfaceContainer = Tarjeta,
    surfaceContainerHigh = Tarjeta,
    surfaceContainerHighest = Tarjeta,
    outline = BordeSuave
)

@Composable
fun EcodogTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, typography = Tipografia, content = content)
}
