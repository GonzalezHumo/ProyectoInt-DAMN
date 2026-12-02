package com.example.proyectointegrador.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Registro de clientas (RF08). No puede haber dos clientas con el mismo celular.
@Entity(tableName = "clientas", indices = [Index(value = ["celular"], unique = true)])
data class Clienta(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val celular: String,
    val notas: String = "",     // alergias, preferencias, etc.
    val fechaAlta: String       // dd/MM/yyyy
)
