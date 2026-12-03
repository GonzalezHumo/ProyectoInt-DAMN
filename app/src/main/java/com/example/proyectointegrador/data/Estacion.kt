package com.example.proyectointegrador.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Estaciones de trabajo del salón (RF07): sillas, mesas y cabinas
@Entity(tableName = "estaciones")
data class Estacion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val modulo: Modulo,         // se guarda con Convertidores
    val activa: Boolean = true
)
