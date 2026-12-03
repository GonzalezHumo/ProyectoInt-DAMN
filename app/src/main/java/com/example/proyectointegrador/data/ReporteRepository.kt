package com.example.proyectointegrador.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Date

class ReporteRepository(
    private val citaDao: CitaDao,
    private val movimientoDao: MovimientoInventarioDao,
    private val productoDao: ProductoDao,
    private val rentaDao: RentaDao
) {
    // Se recalcula solo cuando cambian citas, ventas o rentas
    fun reporte(rango: Pair<Date, Date>): Flow<Reporte> =
        combine(
            citaDao.obtenerTodas(),
            movimientoDao.obtenerTodos(),
            productoDao.obtenerTodos(),
            rentaDao.obtenerTodas()
        ) { citas, movimientos, productos, rentas ->
            val finalizadas = citas.filter {
                it.estatus == EstatusCita.FINALIZADA.texto && Formatos.enRango(it.fecha, rango)
            }
            // Las ventas de productos (en caja o al cerrar una cita) quedan en los movimientos
            val ventas = movimientos.filter {
                it.tipo == TipoInventario.VENTA.texto && Formatos.enRango(it.fecha, rango)
            }
            val rentasDelPeriodo = rentas.filter { Formatos.enRango(it.fechaEntrega, rango) }

            val porDia = (finalizadas.map { it.fecha } + ventas.map { it.fecha } +
                    rentasDelPeriodo.map { it.fechaEntrega })
                .distinct()
                .sortedBy { Formatos.aFecha(it) }
                .map { dia ->
                    dia to (finalizadas.filter { it.fecha == dia }.sumOf { it.precioFinal } +
                            ventas.filter { it.fecha == dia }.sumOf { it.total() } +
                            rentasDelPeriodo.filter { it.fechaEntrega == dia }.sumOf { it.precio })
                }

            val servicios = finalizadas
                .flatMap { it.servicio.split(", ") }
                .filter { it.isNotBlank() }
                .groupingBy { it }.eachCount()
                .toList().sortedByDescending { it.second }

            val productosVendidos = ventas
                .groupBy { v -> productos.firstOrNull { it.id == v.productoId }?.nombre ?: "Producto ${v.productoId}" }
                .map { (nombre, lista) -> nombre to lista.sumOf { it.cantidad } }
                .sortedByDescending { it.second }

            Reporte(
                citasFinalizadas = finalizadas.size,
                ingresosServicios = finalizadas.sumOf { it.precioFinal },
                ingresosProductos = ventas.sumOf { it.total() },
                ingresosRentas = rentasDelPeriodo.sumOf { it.precio },
                propinas = finalizadas.sumOf { it.propina },
                ventasPorDia = porDia,
                serviciosMasPedidos = servicios,
                productosMasVendidos = productosVendidos
            )
        }
}