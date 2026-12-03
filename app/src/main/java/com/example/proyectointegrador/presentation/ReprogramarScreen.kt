package com.example.proyectointegrador.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Cita

// Cambia solo la fecha y la hora de una cita (RF05)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReprogramarScreen(
    cita: Cita,
    mensajeError: String?,
    guardando: Boolean,
    onGuardar: (fecha: String, hora: String) -> Unit,
    onVolver: () -> Unit
) {
    var fecha by remember { mutableStateOf(cita.fecha) }
    var hora by remember { mutableStateOf(cita.hora) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reprogramar cita") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(cita.nombreClienta, style = MaterialTheme.typography.titleLarge)
            Text("Servicios: ${cita.servicio}")
            Text("Atiende: ${cita.estilista}")
            Text("Horario actual: ${cita.fecha} - ${cita.hora}")
            Spacer(modifier = Modifier.height(16.dp))

            CustomDatePicker(fecha = fecha, onFechaSeleccionada = { fecha = it })
            Spacer(modifier = Modifier.height(8.dp))
            CustomSpinner(
                etiqueta = "Nueva hora",
                opciones = horarios,
                seleccionado = hora,
                onSeleccion = { hora = it }
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (mensajeError != null) {
                Text(mensajeError, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = { onGuardar(fecha, hora) },
                enabled = !guardando && (fecha != cita.fecha || hora != cita.hora),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar nuevo horario")
            }
        }
    }
}
