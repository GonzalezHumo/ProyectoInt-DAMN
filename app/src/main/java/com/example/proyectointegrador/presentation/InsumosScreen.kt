package com.example.proyectointegrador.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Producto

// Insumos de los servicios, los de mayor consumo del mes primero (RF13, RF14)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsumosScreen(
    insumos: List<Pair<Producto, Int>>,     // insumo y piezas usadas este mes
    onAgregar: () -> Unit,
    onEditar: (Producto) -> Unit,
    onEntrada: (Producto) -> Unit,
    onUsar: (Producto) -> Unit,
    onHistorial: (Producto) -> Unit,
    onVolver: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Insumos") },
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
            FloatingActionButton(onClick = onAgregar) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo insumo")
            }
        }
    ) { paddingValues ->
        if (insumos.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Aún no hay insumos. Agrega uno con la categoría Insumo")
            }
        } else {
            val bajos = insumos.count { (insumo, _) -> insumo.existencias <= insumo.stockMinimo }
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                if (bajos > 0) {
                    Text(
                        "⚠ $bajos insumo(s) por acabarse",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                Text(
                    "Ordenados por consumo de este mes",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyColumn(
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(insumos, key = { it.first.id }) { (insumo, usadas) ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(insumo.nombre, style = MaterialTheme.typography.titleMedium)
                                        if (insumo.marca.isNotBlank()) {
                                            Text(
                                                insumo.marca,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onEditar(insumo) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Editar insumo")
                                    }
                                }
                                Text("Existencias: ${insumo.existencias} (mínimo ${insumo.stockMinimo})")
                                Text("Usadas este mes: $usadas")
                                if (insumo.existencias <= insumo.stockMinimo) {
                                    Text(
                                        "¡Se está acabando!",
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                }
                                Row(
                                    modifier = Modifier.padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(onClick = { onEntrada(insumo) }) { Text("Entrada") }
                                    Button(onClick = { onUsar(insumo) }) { Text("Usar") }
                                    OutlinedButton(onClick = { onHistorial(insumo) }) { Text("Historial") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
