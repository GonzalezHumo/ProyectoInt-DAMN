package com.example.proyectointegrador.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Cita
import com.example.proyectointegrador.data.EstatusCita
import com.example.proyectointegrador.data.Producto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CierreScreen(
    cita: Cita,
    productos: List<Producto>,                          // productos en venta con existencias
    mensajeError: String?,
    onConfirmar: (Cita, List<Pair<Producto, Int>>) -> Unit
) {
    val context = LocalContext.current

    // Si la cita ya tenía montos, se muestran; si no, los campos arrancan vacíos
    var precio by remember {
        mutableStateOf(if (cita.precioFinal > 0) cita.precioFinal.toString() else "")
    }
    var nota by remember { mutableStateOf(cita.nota) }
    var productoElegido by remember { mutableStateOf("") }
    var cantidadProducto by remember { mutableStateOf("1") }
    var agregados by remember { mutableStateOf(listOf<Pair<Producto, Int>>()) }
    val totalProductos = agregados.sumOf { (p, c) -> p.precioVenta * c }
    var propina by remember {
        mutableStateOf(if (cita.propina > 0) cita.propina.toString() else "")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cerrar cita") },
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
                .verticalScroll(rememberScrollState())
        ) {
            // Datos de la cita, solo para consultar
            Text(cita.nombreClienta, style = MaterialTheme.typography.titleLarge)
            Text("Servicios: ${cita.servicio}")
            Text("Atendió: ${cita.estilista}")
            if (cita.anticipo) {
                Text("Anticipo recibido: $${cita.montoAnticipo} el ${cita.fechaAnticipo}")
            }
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio final") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = propina,
                onValueChange = { propina = it },
                label = { Text("Propina (opcional)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = nota,
                onValueChange = { nota = it },
                label = { Text("Nota de la visita (servicios realizados)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Productos que la clienta compró; se descuentan del inventario al finalizar
            Text("Productos vendidos (opcional)", style = MaterialTheme.typography.titleSmall)
            CustomSpinner(
                etiqueta = "Producto",
                opciones = productos.map { it.nombre },
                seleccionado = productoElegido,
                onSeleccion = { productoElegido = it }
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = cantidadProducto,
                    onValueChange = { cantidadProducto = it },
                    label = { Text("Cantidad") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(onClick = {
                    val producto = productos.firstOrNull { it.nombre == productoElegido }
                    val cantidad = cantidadProducto.toIntOrNull()
                    when {
                        producto == null -> Toast.makeText(context, "Elige un producto", Toast.LENGTH_SHORT).show()
                        cantidad == null || cantidad <= 0 ->
                            Toast.makeText(context, "Escribe una cantidad válida", Toast.LENGTH_SHORT).show()
                        else -> {
                            // Si ya estaba en la lista, se suman las piezas
                            val previo = agregados.firstOrNull { it.first.id == producto.id }?.second ?: 0
                            agregados = agregados.filter { it.first.id != producto.id } + (producto to previo + cantidad)
                            productoElegido = ""
                            cantidadProducto = "1"
                        }
                    }
                }) {
                    Text("Agregar")
                }
            }
            agregados.forEach { (producto, cantidad) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${producto.nombre} x$cantidad: $${"%.2f".format(producto.precioVenta * cantidad)}",
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { agregados = agregados.filter { it.first.id != producto.id } }) {
                        Text("Quitar")
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Vista previa del total, igual que en el comprobante
            val precioVista = precio.toDoubleOrNull() ?: 0.0
            val propinaVista = propina.toDoubleOrNull() ?: 0.0
            Text(
                "Total a cobrar: $${"%.2f".format(precioVista - cita.descuentoAnticipo() + propinaVista + totalProductos)}",
                style = MaterialTheme.typography.titleMedium
            )
            if (mensajeError != null) {
                Text(mensajeError, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val precioNumero = precio.toDoubleOrNull()
                    // Si la propina se deja vacía se toma como 0
                    val propinaNumero = if (propina.isBlank()) 0.0 else propina.toDoubleOrNull()
                    when {
                        precioNumero == null || precioNumero <= 0 ->
                            Toast.makeText(context, "Escribe un precio final válido", Toast.LENGTH_SHORT).show()
                        propinaNumero == null ->
                            Toast.makeText(context, "Escribe una propina válida", Toast.LENGTH_SHORT).show()
                        else -> onConfirmar(
                            cita.copy(
                                precioFinal = precioNumero,
                                propina = propinaNumero,
                                nota = nota.trim(),
                                estatus = EstatusCita.FINALIZADA.texto,
                                totalProductos = totalProductos
                            ),
                            agregados
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Finalizar cita")
            }
        }
    }
}