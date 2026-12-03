package com.example.proyectointegrador.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

// Muestra la pantalla solo si el rol tiene permiso (RNF02)
@Composable
fun Permiso(permitido: Boolean, contenido: @Composable () -> Unit) {
    if (permitido) {
        contenido()
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No tienes permiso para ver esta pantalla")
        }
    }
}
