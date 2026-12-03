package com.example.proyectointegrador.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Usuarios del sistema (RF20). La contraseña nunca se guarda tal cual (RNF01).
@Entity(tableName = "usuarios", indices = [Index(value = ["usuario"], unique = true)])
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val usuario: String,
    val nombre: String,
    val hash: String,           // contraseña cifrada con PBKDF2
    val sal: String,            // valor aleatorio distinto para cada usuario
    val rol: String,            // texto de Rol
    val empleada: String = "",  // si es estilista, su nombre como aparece en las citas
    val activo: Boolean = true
) {
    fun rolEnum() = Rol.deTexto(rol)
}
