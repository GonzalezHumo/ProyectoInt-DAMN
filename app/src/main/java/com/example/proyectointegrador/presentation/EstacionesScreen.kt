package com.example.proyectointegrador.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Cita
import com.example.proyectointegrador.data.Estacion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Estaciones libres u ocupadas en un día y hora (RF07)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstacionesScreen(
    consultar: suspend (fecha: String, hora: String) -> List<Pair<Estacion, Cita?>>,
    onVolver: () -> Unit
) {
    var fecha by remember { mutableStateOf(SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())) }
    var hora by remember { mutableStateOf("10:00") }
    var ocupacion by remember { mutableStateOf<List<Pair<Estacion, Cita?>>>(emptyList()) }

    // Se vuelve a consultar cada vez que cambia la fecha o la hora
    LaunchedEffect(fecha, hora) {
        ocupacion = consultar(fecha, hora)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Estaciones") },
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
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(8.dp)) {
            CustomDatePicker(fecha = fecha, onFechaSeleccionada = { fecha = it })
            Spacer(modifier = Modifier.height(8.dp))
            CustomSpinner(
                etiqueta = "Hora",
                opciones = horarios,
                seleccionado = hora,
                onSeleccion = { hora = it }
            )
            Spacer(modifier = Modifier.height(8.dp))

            val libres = ocupacion.count { it.second == null }
            Text("Libres: $libres de ${ocupacion.size}", style = MaterialTheme.typography.titleSmall)

            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ocupacion, key = { it.first.id }) { (estacion, cita) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(estacion.nombre, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    estacion.modulo.nombre,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (cita != null) {
                                    Text("${cita.nombreClienta} con ${cita.estilista} (${cita.hora})")
                                }
                            }
                            if (cita == null) {
                                Text("Libre", color = MaterialTheme.colorScheme.primary)
                            } else {
                                Text("Ocupada", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
