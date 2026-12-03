package com.example.proyectointegrador.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrador.data.AppDatabase
import com.example.proyectointegrador.data.Cita
import com.example.proyectointegrador.data.CitaRepository
import com.example.proyectointegrador.data.Producto
import kotlinx.coroutines.launch
import java.util.Date
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class CitaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = CitaRepository(db.citaDao(), db.servicioDao(), db.clientaDao(), db.bitacoraDao(), db.estacionDao(),
        db.productoDao(), db.ventaProductoDao(), db.movimientoInventarioDao()
    )

    val citas = repository.citas

    // Comisiones ya calculadas por el repositorio
    fun comisiones(rango: Pair<Date, Date>?) = repository.comisiones(rango)

    // Guarda la cita nueva o editada. Si hay empalme, no se guarda y se avisa con el mensaje.
    fun guardar(cita: Cita, onGuardada: () -> Unit, onEmpalme: (String) -> Unit) {
        viewModelScope.launch {
            val empalme = repository.guardar(cita)
            if (empalme == null) onGuardada() else onEmpalme(empalme)
        }
    }

    fun reprogramar(cita: Cita, fecha: String, hora: String, onListo: () -> Unit, onEmpalme: (String) -> Unit) {
        viewModelScope.launch {
            val empalme = repository.reprogramar(cita, fecha, hora)
            if (empalme == null) onListo() else onEmpalme(empalme)
        }
    }

    fun agenda(fecha: String) = repository.agenda(fecha)

    suspend fun ocupacionEstaciones(fecha: String, hora: String) = repository.ocupacionEstaciones(fecha, hora)

    fun cancelar(cita: Cita, motivo: String) {
        viewModelScope.launch { repository.cancelar(cita, motivo) }
    }

    fun cambiarEstatus(cita: Cita, estatus: String) {
        viewModelScope.launch {
            repository.cambiarEstatus(cita, estatus)
        }
    }

    // Cita que se está editando; null significa que el formulario es para una cita nueva
    var citaEnEdicion by mutableStateOf<Cita?>(null)

    fun actualizar(cita: Cita) {
        viewModelScope.launch { repository.actualizar(cita) }
    }

    // Cierra la cita guardando el % de comisión del momento
    fun cerrar(cita: Cita, productos: List<Pair<Producto, Int>>, onListo: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val error = repository.cerrar(cita, productos)
            if (error == null) onListo() else onError(error)
        }
    }

    fun productosDeCita(citaId: Int) = repository.productosDeCita(citaId)
}