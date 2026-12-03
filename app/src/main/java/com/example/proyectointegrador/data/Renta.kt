package com.example.proyectointegrador.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Renta de accesorios para el cabello (RF12)
@Entity(tableName = "rentas")
data class Renta(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val productoId: Int,
    val nombreProducto: String,
    val nombreClienta: String,
    val celular: String,
    val precio: Double,             // lo que se cobra por la renta
    val fechaEntrega: String,       // dd/MM/yyyy
    val fechaDevolucion: String,    // fecha acordada para regresarlo
    val devuelto: Boolean = false,
    val fechaDevuelto: String = ""  // fecha en que realmente lo regresó
)
