package com.example.proyectointegrador.data

import kotlinx.coroutines.flow.Flow

class ClientaRepository(
    private val clientaDao: ClientaDao,
    private val citaDao: CitaDao,
    private val bitacoraDao: BitacoraDao
) {
    val clientas: Flow<List<Clienta>> = clientaDao.obtenerTodas()

    fun historial(clientaId: Int): Flow<List<Cita>> = citaDao.citasDeClienta(clientaId)

    fun cambios(clientaId: Int): Flow<List<Bitacora>> = bitacoraDao.deClienta(clientaId)

    // Regla de negocio: el celular no se repite entre clientas.
    // Regresa null si se guardó, o un mensaje si el celular ya es de otra clienta.
    suspend fun guardar(clienta: Clienta): String? {
        val limpia = clienta.copy(nombre = clienta.nombre.trim(), celular = clienta.celular.trim())
        val otra = clientaDao.buscarPorCelular(limpia.celular)
        if (otra != null && otra.id != limpia.id) return "Ese celular ya es de ${otra.nombre}"
        if (limpia.id == 0) clientaDao.insertar(limpia) else clientaDao.actualizar(limpia)
        return null
    }
}
