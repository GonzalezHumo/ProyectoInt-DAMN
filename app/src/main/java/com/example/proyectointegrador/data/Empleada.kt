package com.example.proyectointegrador.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "empleadas")
data class Empleada(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val modulos: Set<Modulo>,       // módulos que atiende; se guarda con Convertidores
    val activa: Boolean = true      // si deja de trabajar se desactiva en lugar de borrarla
)