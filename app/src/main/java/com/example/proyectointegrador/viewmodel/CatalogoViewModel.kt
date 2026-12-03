package com.example.proyectointegrador.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrador.data.AppDatabase
import com.example.proyectointegrador.data.CatalogoRepository
import com.example.proyectointegrador.data.Empleada
import com.example.proyectointegrador.data.Estacion
import com.example.proyectointegrador.data.Servicio
import kotlinx.coroutines.launch

class CatalogoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CatalogoRepository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = CatalogoRepository(db.empleadaDao(), db.servicioDao(), db.bitacoraDao(), db.estacionDao())
    }

    // Para el formulario de citas: solo lo que está activo
    val empleadasActivas = repository.empleadasActivas
    val serviciosActivos = repository.serviciosActivos

    // Para la pantalla de administración: todo
    val todasLasEmpleadas = repository.todasLasEmpleadas
    val todosLosServicios = repository.todosLosServicios

    // Registro que se está editando; null significa que el formulario es para uno nuevo
    var empleadaEnEdicion by mutableStateOf<Empleada?>(null)
    var servicioEnEdicion by mutableStateOf<Servicio?>(null)
    var estacionEnEdicion by mutableStateOf<Estacion?>(null)

    val estacionesActivas = repository.estacionesActivas
    val todasLasEstaciones = repository.todasLasEstaciones

    fun guardarEstacion(estacion: Estacion) {
        viewModelScope.launch { repository.guardarEstacion(estacion) }
    }

    fun guardarEmpleada(empleada: Empleada) {
        viewModelScope.launch { repository.guardarEmpleada(empleada) }
    }

    fun guardarServicio(servicio: Servicio) {
        viewModelScope.launch { repository.guardarServicio(servicio) }
    }
}