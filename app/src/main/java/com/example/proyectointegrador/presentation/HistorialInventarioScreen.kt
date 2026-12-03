package com.example.proyectointegrador.presentation

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.MovimientoInventario
import com.example.proyectointegrador.data.Producto
import com.example.proyectointegrador.data.TipoInventario

// Entradas, ventas y usos de un producto con el total invertido (RF15)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialInventarioScreen(
    producto: Producto,
    movimientos: List<MovimientoInventario>,
    onVolver: () -> Unit
) {
    val entradas = movimientos.filter { it.tipo == TipoInventario.ENTRADA.texto }
    val invertido = entradas.sumOf { it.total() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Historial: ${producto.nombre}") },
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
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(12.dp)) {
            if (producto.marca.isNotBlank()) Text("Marca: ${producto.marca}")
            Text("Existencias: ${producto.existencias}")
            Text("Piezas que han entrado: ${entradas.sumOf { it.cantidad }}")
            Text(
                "Total invertido: $${"%.2f".format(invertido)}",
                style = MaterialTheme.typography.titleSmall
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            if (movimientos.isEmpty()) {
                Text("Todavía no hay movimientos")
            }
            LazyColumn(
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(movimientos, key = { it.id }) { m ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${m.tipo} - ${m.fecha}", style = MaterialTheme.typography.titleSmall)
                            Text("${m.cantidad} pza a $${"%.2f".format(m.precioUnitario)} = $${"%.2f".format(m.total())}")
                        }
                    }
                }
            }
        }
    }
}
