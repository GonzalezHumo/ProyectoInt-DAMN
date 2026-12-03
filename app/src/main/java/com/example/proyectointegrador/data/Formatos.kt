package com.example.proyectointegrador.data

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Pesos mexicanos y fechas locales para todas las pantallas (RNF12)
object Formatos {
    private val pesos = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-MX"))
    private val fecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    // 1250.0 -> "$1,250.00"
    fun pesos(monto: Double): String = pesos.format(monto)

    fun hoy(): String = fecha.format(Date())

    fun texto(dia: Date): String = fecha.format(dia)

    fun aFecha(texto: String): Date? = try {
        fecha.parse(texto)
    } catch (e: Exception) {
        null
    }

    // Si la fecha (dd/MM/yyyy) cae dentro de [inicio, fin)
    fun enRango(texto: String, rango: Pair<Date, Date>): Boolean {
        val dia = aFecha(texto) ?: return false
        return !dia.before(rango.first) && dia.before(rango.second)
    }
}
