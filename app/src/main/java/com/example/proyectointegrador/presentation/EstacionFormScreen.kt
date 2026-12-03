package com.example.proyectointegrador.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.example.proyectointegrador.data.Estacion
import com.example.proyectointegrador.data.Modulo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstacionFormScreen(estacionEnEdicion: Estacion?, onGuardar: (Estacion) -> Unit) {
    val context = LocalContext.current

    var nombre by remember { mutableStateOf(estacionEnEdicion?.nombre ?: "") }
    var modulo by remember { mutableStateOf(estacionEnEdicion?.modulo) }
    var activa by remember { mutableStateOf(estacionEnEdicion?.activa ?: true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (estacionEnEdicion == null) "Nueva estación" else "Editar estación") },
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
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre (ej. Silla de cabello 1)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            CustomSpinner(
                etiqueta = "Módulo",
                opciones = Modulo.entries.map { it.nombre },
                seleccionado = modulo?.nombre ?: "",
                onSeleccion = { texto -> modulo = Modulo.entries.first { it.nombre == texto } }
            )
            Spacer(modifier = Modifier.height(8.dp))

            CustomSwitch(
                texto = "Activa (aparece al agendar citas)",
                checked = activa,
                onCheckedChange = { activa = it }
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val elegido = modulo
                    when {
                        nombre.isBlank() ->
                            Toast.makeText(context, "Escribe el nombre", Toast.LENGTH_SHORT).show()
                        elegido == null ->
                            Toast.makeText(context, "Elige el módulo", Toast.LENGTH_SHORT).show()
                        else -> onGuardar(
                            Estacion(
                                id = estacionEnEdicion?.id ?: 0,
                                nombre = nombre.trim(),
                                modulo = elegido,
                                activa = activa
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
