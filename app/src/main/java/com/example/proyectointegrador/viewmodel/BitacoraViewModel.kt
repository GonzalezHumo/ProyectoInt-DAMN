package com.example.proyectointegrador.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.proyectointegrador.data.AppDatabase

class BitacoraViewModel(application: Application) : AndroidViewModel(application) {
    val movimientos = AppDatabase.getDatabase(application).bitacoraDao().obtenerTodos()
}
