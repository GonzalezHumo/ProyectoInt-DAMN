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
import com.example.proyectointegrador.data.Modulo
import com.example.proyectointegrador.data.Servicio

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicioFormScreen(servicioEnEdicion: Servicio?, onGuardar: (Servicio) -> Unit) {
    val context = LocalContext.current

    var nombre by remember { mutableStateOf(servicioEnEdicion?.nombre ?: "") }
    var modulo by remember { mutableStateOf(servicioEnEdicion?.modulo) }
    var precio by remember { mutableStateOf(servicioEnEdicion?.precioBase?.toString() ?: "") }
    var duracion by remember { mutableStateOf(servicioEnEdicion?.duracionMinutos?.toString() ?: "60") }
    // La comisión se captura como porcentaje (30) y se guarda como fracción (0.30)
    var comision by remember {
        mutableStateOf(((servicioEnEdicion?.porcentajeComision ?: 0.30) * 100).toInt().toString())
    }
    var activo by remember { mutableStateOf(servicioEnEdicion?.activo ?: true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (servicioEnEdicion == null) "Nuevo servicio" else "Editar servicio") },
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
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del servicio") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Se muestran los nombres bonitos ("Uñas") y se guarda el Modulo correspondiente
            CustomSpinner(
                etiqueta = "Módulo",
                opciones = Modulo.entries.map { it.nombre },
                seleccionado = modulo?.nombre ?: "",
                onSeleccion = { elegido -> modulo = Modulo.entries.first { it.nombre == elegido } }
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = precio,
                onValueChange = { precio = it },
                label = { Text("Precio base (MXN)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = duracion,
                onValueChange = { duracion = it },
                label = { Text("Duración (minutos)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = comision,
                onValueChange = { comision = it },
                label = { Text("Comisión (%)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            CustomSwitch(
                texto = "Activo (aparece al agendar citas)",
                checked = activo,
                onCheckedChange = { activo = it }
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val precioNumero = precio.toDoubleOrNull()
                    val duracionNumero = duracion.toIntOrNull()
                    val comisionNumero = comision.toDoubleOrNull()
                    when {
                        nombre.isBlank() ->
                            Toast.makeText(context, "Escribe el nombre", Toast.LENGTH_SHORT).show()
                        modulo == null ->
                            Toast.makeText(context, "Elige el módulo", Toast.LENGTH_SHORT).show()
                        precioNumero == null || precioNumero < 0 ->
                            Toast.makeText(context, "Escribe un precio válido", Toast.LENGTH_SHORT).show()
                        duracionNumero == null || duracionNumero <= 0 ->
                            Toast.makeText(context, "Escribe una duración válida", Toast.LENGTH_SHORT).show()
                        comisionNumero == null || comisionNumero < 0 || comisionNumero > 100 ->
                            Toast.makeText(context, "La comisión debe ser de 0 a 100", Toast.LENGTH_SHORT).show()
                        else -> onGuardar(
                            Servicio(
                                id = servicioEnEdicion?.id ?: 0,   // 0 = nuevo
                                nombre = nombre.trim(),
                                modulo = modulo!!,
                                precioBase = precioNumero,
                                duracionMinutos = duracionNumero,
                                porcentajeComision = comisionNumero / 100,
                                activo = activo
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }
        }
    }
}