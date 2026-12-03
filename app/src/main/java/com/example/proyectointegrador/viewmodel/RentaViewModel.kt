package com.example.proyectointegrador.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrador.data.AppDatabase
import com.example.proyectointegrador.data.Renta
import com.example.proyectointegrador.data.RentaRepository
import kotlinx.coroutines.launch

class RentaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = RentaRepository(db.rentaDao(), db.productoDao(), db.bitacoraDao())

    val rentas = repository.rentas

    fun rentar(renta: Renta, onListo: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val error = repository.rentar(renta)
            if (error == null) onListo() else onError(error)
        }
    }

    fun devolver(renta: Renta) {
        viewModelScope.launch { repository.devolver(renta) }
    }
}
