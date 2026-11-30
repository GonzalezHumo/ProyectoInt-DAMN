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
import com.example.proyectointegrador.data.Empleada
import com.example.proyectointegrador.data.Modulo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmpleadaFormScreen(empleadaEnEdicion: Empleada?, onGuardar: (Empleada) -> Unit) {
    val context = LocalContext.current

    var nombre by remember { mutableStateOf(empleadaEnEdicion?.nombre ?: "") }
    var modulos by remember { mutableStateOf(empleadaEnEdicion?.modulos ?: emptySet()) }
    var activa by remember { mutableStateOf(empleadaEnEdicion?.activa ?: true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (empleadaEnEdicion == null) "Nueva empleada" else "Editar empleada") },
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
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Text("Módulos que atiende", style = MaterialTheme.typography.titleSmall)
            // Una casilla por cada módulo del salón
            Modulo.entries.forEach { modulo ->
                CustomCheckbox(
                    texto = modulo.nombre,
                    checked = modulo in modulos,
                    onCheckedChange = { marcado ->
                        modulos = if (marcado) modulos + modulo else modulos - modulo
                    }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            CustomSwitch(
                texto = "Activa (aparece al agendar citas)",
                checked = activa,
                onCheckedChange = { activa = it }
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    when {
                        nombre.isBlank() ->
                            Toast.makeText(context, "Escribe el nombre", Toast.LENGTH_SHORT).show()
                        modulos.isEmpty() ->
                            Toast.makeText(context, "Elige al menos un módulo", Toast.LENGTH_SHORT).show()
                        else -> onGuardar(
                            Empleada(
                                id = empleadaEnEdicion?.id ?: 0,   // 0 = nueva
                                nombre = nombre.trim(),
                                modulos = modulos,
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