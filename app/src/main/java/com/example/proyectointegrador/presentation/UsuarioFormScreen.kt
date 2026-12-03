package com.example.proyectointegrador.presentation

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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Empleada
import com.example.proyectointegrador.data.Rol
import com.example.proyectointegrador.data.Usuario

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsuarioFormScreen(
    usuarioEnEdicion: Usuario?,
    empleadas: List<Empleada>,
    mensajeError: String?,
    onGuardar: (Usuario, contrasena: String) -> Unit
) {
    var usuario by remember { mutableStateOf(usuarioEnEdicion?.usuario ?: "") }
    var nombre by remember { mutableStateOf(usuarioEnEdicion?.nombre ?: "") }
    var contrasena by remember { mutableStateOf("") }
    var rol by remember { mutableStateOf(usuarioEnEdicion?.rolEnum()) }
    var empleada by remember { mutableStateOf(usuarioEnEdicion?.empleada ?: "") }
    var activo by remember { mutableStateOf(usuarioEnEdicion?.activo ?: true) }
    var error by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (usuarioEnEdicion == null) "Nuevo usuario" else "Editar usuario") },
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
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = usuario,
                onValueChange = { usuario = it },
                label = { Text("Usuario para entrar") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = contrasena,
                onValueChange = { contrasena = it },
                label = {
                    Text(if (usuarioEnEdicion == null) "Contraseña" else "Nueva contraseña (vacía = no cambiar)")
                },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            CustomSpinner(
                etiqueta = "Rol",
                opciones = Rol.entries.map { it.texto },
                seleccionado = rol?.texto ?: "",
                onSeleccion = { rol = Rol.deTexto(it) }
            )
            // La estilista se liga con su nombre de empleada para ver solo sus citas y comisiones
            if (rol == Rol.ESTILISTA) {
                Spacer(modifier = Modifier.height(8.dp))
                CustomSpinner(
                    etiqueta = "Empleada",
                    opciones = empleadas.map { it.nombre },
                    seleccionado = empleada,
                    onSeleccion = { empleada = it }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            CustomSwitch(texto = "Activo (puede entrar)", checked = activo, onCheckedChange = { activo = it })
            Spacer(modifier = Modifier.height(16.dp))

            val aviso = error ?: mensajeError
            if (aviso != null) {
                Text(aviso, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    val elegido = rol
                    error = when {
                        nombre.isBlank() -> "Escribe el nombre"
                        usuario.isBlank() -> "Escribe el usuario"
                        usuarioEnEdicion == null && contrasena.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
                        contrasena.isNotEmpty() && contrasena.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
                        elegido == null -> "Elige el rol"
                        elegido == Rol.ESTILISTA && empleada.isBlank() -> "Elige la empleada"
                        else -> null
                    }
                    if (error == null && elegido != null) {
                        onGuardar(
                            Usuario(
                                id = usuarioEnEdicion?.id ?: 0,
                                usuario = usuario,
                                nombre = nombre,
                                hash = usuarioEnEdicion?.hash ?: "",
                                sal = usuarioEnEdicion?.sal ?: "",
                                rol = elegido.texto,
                                empleada = if (elegido == Rol.ESTILISTA) empleada else "",
                                activo = activo
                            ),
                            contrasena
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
