package com.example.proyectointegrador.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class CitaRepository(
    private val dao: CitaDao,
    private val servicioDao: ServicioDao   // para saber cuánto dura cada servicio
) {
    val citas: Flow<List<Cita>> = dao.obtenerTodas()

    // Guarda una cita nueva o editada, pero antes revisa empalmes.
    // Regresa null si se guardó, o un mensaje si alguna empleada ya está ocupada.
    suspend fun guardar(cita: Cita): String? {
        val empalme = buscarEmpalme(cita)
        if (empalme != null) return empalme
        if (cita.id == 0) dao.insertar(cita) else dao.actualizar(cita)
        return null
    }

    suspend fun eliminar(cita: Cita) = dao.eliminar(cita)

    // Para cambiar estatus o cerrar una cita (no revisa empalmes)
    suspend fun actualizar(cita: Cita) = dao.actualizar(cita)

    // Regla de negocio: una empleada no puede tener dos citas que se crucen en el tiempo
    private suspend fun buscarEmpalme(cita: Cita): String? {
        val servicios = servicioDao.obtenerTodos().first()
        val inicio = aMinutos(cita.hora)
        val fin = inicio + duracion(cita, servicios)
        val empleadas = cita.estilista.split(", ")

        for (otra in dao.citasDelDia(cita.fecha)) {
            if (otra.id == cita.id) continue   // es la misma cita que se está editando
            val otraInicio = aMinutos(otra.hora)
            val otraFin = otraInicio + duracion(otra, servicios)
            val ocupadas = otra.estilista.split(", ").filter { it in empleadas }
            // Dos horarios se cruzan si uno empieza antes de que el otro termine
            if (ocupadas.isNotEmpty() && inicio < otraFin && otraInicio < fin) {
                return "${ocupadas.joinToString(", ")} ya tiene cita el ${otra.fecha} " +
                        "de ${otra.hora} a ${aHora(otraFin)}"
            }
        }
        return null
    }

    // Suma la duración de los servicios de la cita; si no se encuentra uno, cuenta 60 min
    private fun duracion(cita: Cita, servicios: List<Servicio>): Int {
        val total = cita.servicio.split(", ").sumOf { nombre ->
            servicios.firstOrNull { it.nombre == nombre }?.duracionMinutos ?: 60
        }
        return if (total > 0) total else 60
    }

    // "10:30" -> 630 minutos
    private fun aMinutos(hora: String): Int {
        val partes = hora.split(":").mapNotNull { it.trim().toIntOrNull() }
        return if (partes.size == 2) partes[0] * 60 + partes[1] else 0
    }

    // 630 minutos -> "10:30"
    private fun aHora(minutos: Int) = "%02d:%02d".format(minutos / 60, minutos % 60)
}