package com.example.proyectointegrador.data

import kotlinx.coroutines.flow.Flow

// Puerta de entrada al catálogo del salón: empleadas y servicios
class CatalogoRepository(
    private val empleadaDao: EmpleadaDao,
    private val servicioDao: ServicioDao,
    private val bitacoraDao: BitacoraDao,  // para guardar los cambios de precio
    private val estacionDao: EstacionDao
) {
    val estacionesActivas: Flow<List<Estacion>> = estacionDao.obtenerActivas()
    val todasLasEstaciones: Flow<List<Estacion>> = estacionDao.obtenerTodas()

    suspend fun guardarEstacion(estacion: Estacion) =
        if (estacion.id == 0) estacionDao.insertar(estacion) else estacionDao.actualizar(estacion)

    val empleadasActivas: Flow<List<Empleada>> = empleadaDao.obtenerActivas()
    val todasLasEmpleadas: Flow<List<Empleada>> = empleadaDao.obtenerTodas()

    val serviciosActivos: Flow<List<Servicio>> = servicioDao.obtenerActivos()
    val todosLosServicios: Flow<List<Servicio>> = servicioDao.obtenerTodos()

    suspend fun guardarEmpleada(empleada: Empleada) =
        if (empleada.id == 0) empleadaDao.insertar(empleada) else empleadaDao.actualizar(empleada)

    suspend fun guardarServicio(servicio: Servicio) {
        if (servicio.id == 0) {
            servicioDao.insertar(servicio)
            return
        }
        val anterior = servicioDao.obtenerPorId(servicio.id)
        servicioDao.actualizar(servicio)
        if (anterior != null &&
            (anterior.precioBase != servicio.precioBase || anterior.porcentajeComision != servicio.porcentajeComision)
        ) {
            bitacoraDao.insertar(
                Bitacora.de(
                    TipoMovimiento.CAMBIO_PRECIO,
                    "${servicio.nombre}: precio $${"%.2f".format(anterior.precioBase)} -> $${"%.2f".format(servicio.precioBase)}, " +
                            "comisión ${(anterior.porcentajeComision * 100).toInt()}% -> ${(servicio.porcentajeComision * 100).toInt()}%"
                )
            )
        }
    }
}