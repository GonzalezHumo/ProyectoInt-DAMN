package com.example.proyectointegrador.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Catálogo de servicios (RF10)
@Entity(tableName = "servicios")
data class Servicio(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val modulo: Modulo,
    val precioBase: Double,
    val duracionMinutos: Int,       // sirve para calcular la hora de fin de la cita
    val porcentajeComision: Double, // 0.30 = 30%
    val activo: Boolean = true
)