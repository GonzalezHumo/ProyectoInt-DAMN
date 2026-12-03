package com.example.proyectointegrador.viewmodel

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrador.data.RespaldoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class RespaldoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RespaldoRepository(application)

    var respaldos by mutableStateOf(repository.respaldos())
        private set
    var mensaje by mutableStateOf<String?>(null)

    // Copiar archivos no se hace en el hilo principal
    fun crear() {
        viewModelScope.launch {
            val archivo = withContext(Dispatchers.IO) { repository.crearRespaldo() }
            respaldos = repository.respaldos()
            mensaje = "Respaldo creado: ${archivo.name}"
        }
    }

    fun exportar(archivo: File, destino: Uri) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                getApplication<Application>().contentResolver.openOutputStream(destino)?.use {
                    repository.exportar(archivo, it)
                }
            }
            mensaje = "Respaldo guardado"
        }
    }

    fun restaurar(origen: Uri, onListo: () -> Unit) {
        viewModelScope.launch {
            val error = withContext(Dispatchers.IO) {
                val entrada = getApplication<Application>().contentResolver.openInputStream(origen)
                if (entrada == null) "No se pudo leer el archivo" else repository.restaurar(entrada)
            }
            if (error == null) onListo() else mensaje = error
        }
    }
}