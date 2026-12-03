package com.example.proyectointegrador.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrador.data.AppDatabase
import com.example.proyectointegrador.data.Bitacora
import com.example.proyectointegrador.data.Cita
import com.example.proyectointegrador.data.Clienta
import com.example.proyectointegrador.data.ClientaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ClientaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = ClientaRepository(db.clientaDao(), db.citaDao(), db.bitacoraDao())

    val clientas = repository.clientas

    // Clienta abierta en el detalle; null significa que es una clienta nueva
    var clientaSeleccionada by mutableStateOf<Clienta?>(null)

    fun historial(clientaId: Int): Flow<List<Cita>> = repository.historial(clientaId)

    fun cambios(clientaId: Int): Flow<List<Bitacora>> = repository.cambios(clientaId)

    fun guardar(clienta: Clienta, onListo: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val error = repository.guardar(clienta)
            if (error == null) onListo() else onError(error)
        }
    }
}
