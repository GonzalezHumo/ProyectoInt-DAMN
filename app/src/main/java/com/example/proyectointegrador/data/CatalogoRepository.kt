package com.example.proyectointegrador.data

import kotlinx.coroutines.flow.Flow

// Puerta de entrada al catálogo del salón: empleadas y servicios
class CatalogoRepository(
    private val empleadaDao: EmpleadaDao,
    private val servicioDao: ServicioDao
) {
    val empleadasActivas: Flow<List<Empleada>> = empleadaDao.obtenerActivas()
    val todasLasEmpleadas: Flow<List<Empleada>> = empleadaDao.obtenerTodas()

    val serviciosActivos: Flow<List<Servicio>> = servicioDao.obtenerActivos()
    val todosLosServicios: Flow<List<Servicio>> = servicioDao.obtenerTodos()

    suspend fun guardarEmpleada(empleada: Empleada) =
        if (empleada.id == 0) empleadaDao.insertar(empleada) else empleadaDao.actualizar(empleada)

    suspend fun guardarServicio(servicio: Servicio) =
        if (servicio.id == 0) servicioDao.insertar(servicio) else servicioDao.actualizar(servicio)
}