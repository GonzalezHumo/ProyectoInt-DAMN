package com.example.proyectointegrador.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrador.data.AppDatabase
import com.example.proyectointegrador.data.Sesion
import com.example.proyectointegrador.data.Usuario
import com.example.proyectointegrador.data.UsuarioRepository
import kotlinx.coroutines.launch

class SesionViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = UsuarioRepository(db.usuarioDao(), db.bitacoraDao())
    private val sesion = Sesion(application)

    var usuario by mutableStateOf<Usuario?>(null)
        private set
    var cargando by mutableStateOf(true)
        private set

    val usuarios = repository.usuarios
    var usuarioEnEdicion by mutableStateOf<Usuario?>(null)

    init {
        // Crea la administradora si no hay usuarios y recupera la sesión guardada
        viewModelScope.launch {
            repository.asegurarAdministradora()
            sesion.usuarioId()?.let { id ->
                usuario = repository.obtenerPorId(id)?.takeIf { it.activo }
            }
            Sesion.nombreActual = usuario?.nombre ?: ""
            cargando = false
        }
    }

    fun login(nombreUsuario: String, contrasena: String, onError: (String) -> Unit) {
        viewModelScope.launch {
            val u = repository.login(nombreUsuario, contrasena)
            if (u == null) {
                onError("Usuario o contraseña incorrectos")
            } else {
                sesion.guardar(u.id)
                Sesion.nombreActual = u.nombre
                usuario = u
            }
        }
    }

    fun cerrarSesion() {
        sesion.cerrar()
        Sesion.nombreActual = ""
        usuario = null
    }

    fun guardarUsuario(u: Usuario, contrasena: String, onListo: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val error = repository.guardar(u, contrasena)
            if (error == null) onListo() else onError(error)
        }
    }
}
