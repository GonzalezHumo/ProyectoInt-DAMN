package com.example.proyectointegrador.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Clienta
import com.example.proyectointegrador.data.Producto
import com.example.proyectointegrador.data.Renta
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentaFormScreen(
    producto: Producto,
    clientas: List<Clienta>,
    onGuardar: (Renta) -> Unit
) {
    val context = LocalContext.current
    val hoy = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()) }

    var clientaElegida by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var celular by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var fechaEntrega by remember { mutableStateOf(hoy) }
    var fechaDevolucion by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rentar ${producto.nombre}") },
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
            Text("Piezas disponibles: ${producto.existencias}")
            Spacer(modifier = Modifier.height(8.dp))

            if (clientas.isNotEmpty()) {
                CustomSpinner(
                    etiqueta = "Clienta registrada (opcional)",
                    opciones = clientas.map { "${it.nombre} - ${it.celular}" },
                    seleccionado = clientaElegida,
                    onSeleccion = { opcion ->
                        clientaElegida = opcion
                        clientas.firstOrNull { "${it.nombre} - ${it.celular}" == opcion }?.let {
                            nombre = it.nombre
                            celular = it.celular
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la clienta") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = celular,
                onValueChange = { celular = it },
                label = { Text("Celular") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio de la renta") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text("Fecha de entrega")
            CustomDatePicker(fecha = fechaEntrega, onFechaSeleccionada = { fechaEntrega = it })
            Spacer(modifier = Modifier.height(8.dp))
            Text("Fecha de devolución")
            CustomDatePicker(fecha = fechaDevolucion, onFechaSeleccionada = { fechaDevolucion = it })
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val precioNumero = precio.toDoubleOrNull()
                    when {
                        nombre.isBlank() -> Toast.makeText(context, "Escribe el nombre", Toast.LENGTH_SHORT).show()
                        celular.isBlank() -> Toast.makeText(context, "Escribe el celular", Toast.LENGTH_SHORT).show()
                        precioNumero == null || precioNumero < 0 ->
                            Toast.makeText(context, "Escribe un precio válido", Toast.LENGTH_SHORT).show()
                        fechaDevolucion.isBlank() ->
                            Toast.makeText(context, "Elige la fecha de devolución", Toast.LENGTH_SHORT).show()
                        else -> onGuardar(
                            Renta(
                                productoId = producto.id,
                                nombreProducto = producto.nombre,
                                nombreClienta = nombre.trim(),
                                celular = celular.trim(),
                                precio = precioNumero,
                                fechaEntrega = fechaEntrega,
                                fechaDevolucion = fechaDevolucion
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Registrar renta")
            }
        }
    }
}
