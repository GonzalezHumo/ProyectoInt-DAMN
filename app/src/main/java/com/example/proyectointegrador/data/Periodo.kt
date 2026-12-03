package com.example.proyectointegrador.data

import java.util.Calendar
import java.util.Date

// Periodos para comisiones y reportes (RF17, RF19)
enum class Periodo(val texto: String) {
    DIA("Día"),
    SEMANA("Semana"),
    QUINCENA("Quincena"),
    MES("Mes");

    // Inicio y fin (sin incluir) del periodo que contiene la fecha de referencia
    fun rango(referencia: Date): Pair<Date, Date> {
        val cal = Calendar.getInstance().apply {
            time = referencia
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        when (this) {
            DIA -> Unit
            // La semana empieza en lunes (domingo = 1, lunes = 2 en Calendar)
            SEMANA -> cal.add(Calendar.DAY_OF_MONTH, -((cal.get(Calendar.DAY_OF_WEEK) + 5) % 7))
            QUINCENA -> cal.set(Calendar.DAY_OF_MONTH, if (cal.get(Calendar.DAY_OF_MONTH) <= 15) 1 else 16)
            MES -> cal.set(Calendar.DAY_OF_MONTH, 1)
        }
        val inicio = cal.time
        when (this) {
            DIA -> cal.add(Calendar.DAY_OF_MONTH, 1)
            SEMANA -> cal.add(Calendar.DAY_OF_MONTH, 7)
            QUINCENA -> if (cal.get(Calendar.DAY_OF_MONTH) == 1) {
                cal.set(Calendar.DAY_OF_MONTH, 16)
            } else {
                cal.add(Calendar.MONTH, 1)
                cal.set(Calendar.DAY_OF_MONTH, 1)
            }
            MES -> cal.add(Calendar.MONTH, 1)
        }
        return inicio to cal.time
    }

    // Texto como "01/12/2026 al 07/12/2026"
    fun descripcion(referencia: Date): String {
        val (inicio, fin) = rango(referencia)
        val ultimo = Date(fin.time - 24L * 60 * 60 * 1000)
        return if (this == DIA) Formatos.texto(inicio) else "${Formatos.texto(inicio)} al ${Formatos.texto(ultimo)}"
    }
}
