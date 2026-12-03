package com.example.proyectointegrador.data

import android.content.Context

// Recuerda quién inició sesión aunque se cierre la app (SharedPreferences, como en la práctica 05)
class Sesion(context: Context) {
    private val prefs = context.getSharedPreferences("sesion", Context.MODE_PRIVATE)

    fun guardar(usuarioId: Int) = prefs.edit().putInt("usuarioId", usuarioId).apply()

    fun usuarioId(): Int? = prefs.getInt("usuarioId", -1).takeIf { it != -1 }

    fun cerrar() = prefs.edit().remove("usuarioId").apply()

    companion object {
        // Nombre de quien está usando la app; la bitácora lo guarda en cada movimiento
        var nombreActual: String = ""
    }
}
