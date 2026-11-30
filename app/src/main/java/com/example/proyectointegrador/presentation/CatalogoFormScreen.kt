package com.example.proyectointegrador.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Empleada
import com.example.proyectointegrador.data.Servicio

// Pantalla de administración del catálogo: empleadas y servicios (RF10)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(
    empleadas: List<Empleada>,
    servicios: List<Servicio>,
    onNuevaEmpleada: () -> Unit,
    onEditarEmpleada: (Empleada) -> Unit,
    onNuevoServicio: () -> Unit,
    onEditarServicio: (Servicio) -> Unit,
    onVolver: () -> Unit
) {
    // 0 = pestaña Empleadas, 1 = pestaña Servicios. rememberSaveable la recuerda al regresar
    var pestana by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Catálogo") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = if (pestana == 0) onNuevaEmpleada else onNuevoServicio) {
                Icon(Icons.Default.Add, contentDescription = "Agregar")
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            TabRow(selectedTabIndex = pestana) {
                Tab(selected = pestana == 0, onClick = { pestana = 0 }, text = { Text("Empleadas") })
                Tab(selected = pestana == 1, onClick = { pestana = 1 }, text = { Text("Servicios") })
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (pestana == 0) {
                    items(empleadas, key = { it.id }) { empleada ->
                        FilaCatalogo(
                            titulo = empleada.nombre,
                            detalle = empleada.modulos.joinToString(", ") { it.nombre },
                            activo = empleada.activa,
                            onClick = { onEditarEmpleada(empleada) }
                        )
                    }
                } else {
                    items(servicios, key = { it.id }) { servicio ->
                        FilaCatalogo(
                            titulo = servicio.nombre,
                            detalle = "${servicio.modulo.nombre} · $${"%.2f".format(servicio.precioBase)}" +
                                    " · ${servicio.duracionMinutos} min" +
                                    " · comisión ${(servicio.porcentajeComision * 100).toInt()}%",
                            activo = servicio.activo,
                            onClick = { onEditarServicio(servicio) }
                        )
                    }
                }
            }
        }
    }
}

// Tarjeta reutilizable para una empleada o un servicio
@Composable
private fun FilaCatalogo(titulo: String, detalle: String, activo: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(
                    detalle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!activo) {
                Text("Inactiva", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}