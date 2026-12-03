package com.example.proyectointegrador.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Registro de movimientos importantes (RNF10)
@Entity(tableName = "bitacora")
data class Bitacora(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fechaHora: String,      // dd/MM/yyyy HH:mm
    val tipo: String,           // texto de TipoMovimiento
    val descripcion: String,
    val usuario: String = "",   // se llenará cuando haya inicio de sesión
    val citaId: Int? = null     // cita a la que pertenece el movimiento, si aplica
) {
    companion object {
        fun de(tipo: TipoMovimiento, descripcion: String, citaId: Int? = null) = Bitacora(
            fechaHora = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date()),
            tipo = tipo.texto,
            descripcion = descripcion,
            usuario = Sesion.nombreActual,
            citaId = citaId
        )
    }
}
