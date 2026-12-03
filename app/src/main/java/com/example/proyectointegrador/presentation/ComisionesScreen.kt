package com.example.proyectointegrador.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Comision
import com.example.proyectointegrador.data.Formatos
import com.example.proyectointegrador.data.Periodo
import kotlinx.coroutines.flow.Flow
import java.util.Date

// Comisiones y propinas por empleada en un periodo (RF17, RF18)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComisionesScreen(
    soloDe: String?,                // nombre de la estilista; null = todas
    comisionesDe: (Pair<Date, Date>?) -> Flow<List<Comision>>,
    onVolver: () -> Unit
) {
    var periodo by remember { mutableStateOf<Periodo?>(Periodo.SEMANA) }
    var fecha by remember { mutableStateOf(Formatos.hoy()) }

    val rango = Formatos.aFecha(fecha)?.let { periodo?.rango(it) }
    val comisionesFlow = remember(periodo, fecha) { comisionesDe(rango) }
    val todas by comisionesFlow.collectAsState(initial = emptyList())
    val comisiones = if (soloDe == null) todas else todas.filter { it.nombre == soloDe }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Comisiones") },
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
            SelectorPeriodo(
                periodo = periodo,
                fecha = fecha,
                permitirTodo = true,
                onPeriodo = { periodo = it },
                onFecha = { fecha = it }
            )

            if (comisiones.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay citas finalizadas en este periodo")
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(comisiones) { c ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(c.nombre, style = MaterialTheme.typography.titleMedium)
                                Text("Citas atendidas: ${c.citasAtendidas}")
                                Text("Servicios: ${Formatos.pesos(c.ventas)}")
                                if (c.ventasProductos > 0) {
                                    Text("Productos: ${Formatos.pesos(c.ventasProductos)}")
                                }
                                Text(
                                    "Comisión: ${Formatos.pesos(c.comision)}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text("Propinas: ${Formatos.pesos(c.propinas)}")
                                Text(
                                    "Total a pagar: ${Formatos.pesos(c.comision + c.propinas)}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
