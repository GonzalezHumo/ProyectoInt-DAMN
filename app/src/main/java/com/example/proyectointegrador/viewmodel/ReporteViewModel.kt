package com.example.proyectointegrador.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.proyectointegrador.data.AppDatabase
import com.example.proyectointegrador.data.ReporteRepository
import java.util.Date

class ReporteViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = ReporteRepository(db.citaDao(), db.movimientoInventarioDao(), db.productoDao(), db.rentaDao())

    fun reporte(rango: Pair<Date, Date>) = repository.reporte(rango)
}
