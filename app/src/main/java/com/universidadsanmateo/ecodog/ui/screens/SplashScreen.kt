package com.universidadsanmateo.ecodog.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.universidadsanmateo.ecodog.ui.components.Titulo
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onTerminar: () -> Unit) {
    val opacidad = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        opacidad.animateTo(1f, tween(900))
        delay(1200)
        onTerminar()
    }

    Column(
        modifier = Modifier.fillMaxSize().alpha(opacidad.value),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🐶", fontSize = 80.sp)
        Titulo("ECODOG")
        Text("Cuidamos tu ciudad, reciclamos contigo", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(32.dp))
        LinearProgressIndicator()
    }
}
