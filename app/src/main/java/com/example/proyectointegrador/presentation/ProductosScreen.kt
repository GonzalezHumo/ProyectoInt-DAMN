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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.CategoriaProducto
import com.example.proyectointegrador.data.Producto
import com.example.proyectointegrador.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductosScreen(
    viewModel: ProductoViewModel,
    onAgregar: () -> Unit,
    onEditar: () -> Unit,
    onEntrada: () -> Unit,
    onVenta: () -> Unit,
    onHistorial: () -> Unit,
    onInsumos: () -> Unit,
    onRentar: () -> Unit,
    onRentas: () -> Unit,
    onVolver: () -> Unit
) {
    // Cada vez que Room cambia, esta lista se actualiza sola. Los insumos van en su propia pantalla
    val todos by viewModel.productos.collectAsState(initial = emptyList())
    val productos = todos.filter { !it.esInsumo() }
    val invertido by viewModel.invertidoDelMes.collectAsState(initial = 0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Productos") },
                // Flecha para regresar a la pantalla anterior
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                actions = {
                    // Mismo color que el título para que se vean sobre la barra
                    val colorBoton = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    TextButton(onClick = onRentas, colors = colorBoton) { Text("Rentas") }
                    TextButton(onClick = onInsumos, colors = colorBoton) { Text("Insumos") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAgregar) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo producto")
            }
        }
    ) { paddingValues ->
        if (productos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Aún no hay productos. ¡Agrega uno!")
            }
        } else {
            // Cuántos productos tienen las existencias iguales o por debajo de su mínimo
            val bajos = productos.count { it.existencias <= it.stockMinimo }

            Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                Text(
                    "Invertido en entradas este mes: $${"%.2f".format(invertido)}",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                if (bajos > 0) {
                    Text(
                        "⚠ $bajos producto(s) con stock bajo",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(productos, key = { it.id }) { producto ->
                        ProductoItem(
                            producto = producto,
                            onEditar = {
                                viewModel.productoEnEdicion = producto
                                onEditar()
                            },
                            onEntrada = {
                                viewModel.productoEnEdicion = producto
                                onEntrada()
                            },
                            onVenta = {
                                viewModel.productoEnEdicion = producto
                                onVenta()
                            },
                            onHistorial = {
                                viewModel.productoEnEdicion = producto
                                onHistorial()
                            },
                            onRentar = {
                                viewModel.productoEnEdicion = producto
                                onRentar()
                            },
                            onEliminar = { viewModel.eliminar(producto) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductoItem(
    producto: Producto,
    onEditar: () -> Unit,
    onEntrada: () -> Unit,
    onVenta: () -> Unit,
    onHistorial: () -> Unit,
    onRentar: () -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (producto.marca.isBlank()) producto.categoria else "${producto.categoria} · ${producto.marca}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onEditar) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar producto")
                }
                IconButton(onClick = onEliminar) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar producto")
                }
            }
            Text("Precio: $${"%.2f".format(producto.precioVenta)}  |  Costo: $${"%.2f".format(producto.costo)}")
            Text("Existencias: ${producto.existencias} (mínimo ${producto.stockMinimo})")

            // Aviso cuando las piezas llegan al mínimo o están por debajo
            if (producto.existencias <= producto.stockMinimo) {
                Text(
                    "¡Stock bajo!",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.titleSmall
                )
            }

            // Botones para sumar (entrada) o descontar (venta) piezas
            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = onEntrada) { Text("Entrada") }
                Button(onClick = onVenta) { Text("Venta") }
            }
            Row(
                modifier = Modifier.padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(onClick = onHistorial) { Text("Historial") }
                // Solo los tocados y accesorios de decoración se rentan
                if (producto.categoria == CategoriaProducto.TOCADO.texto) {
                    OutlinedButton(onClick = onRentar) { Text("Rentar") }
                }
            }
        }
    }
}
