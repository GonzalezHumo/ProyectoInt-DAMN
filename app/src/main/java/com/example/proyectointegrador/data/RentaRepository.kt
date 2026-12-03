package com.example.proyectointegrador.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RentaRepository(
    private val rentaDao: RentaDao,
    private val productoDao: ProductoDao,
    private val bitacoraDao: BitacoraDao
) {
    val rentas: Flow<List<Renta>> = rentaDao.obtenerTodas()

    // Al rentar baja una pieza; si no hay o no es un tocado, no se puede rentar
    suspend fun rentar(renta: Renta): String? {
        val producto = productoDao.obtenerPorId(renta.productoId) ?: return "El accesorio ya no existe"
        if (producto.categoria != CategoriaProducto.TOCADO.texto) {
            return "Solo los tocados y accesorios de decoración se pueden rentar"
        }
        if (producto.existencias < 1) return "No hay piezas disponibles para rentar"
        productoDao.actualizar(producto.copy(existencias = producto.existencias - 1))
        rentaDao.insertar(renta)
        bitacoraDao.insertar(
            Bitacora.de(
                TipoMovimiento.RENTA_ACCESORIO,
                "${renta.nombreProducto} a ${renta.nombreClienta}, regresa el ${renta.fechaDevolucion}"
            )
        )
        return null
    }

    // Al devolver regresa la pieza al inventario
    suspend fun devolver(renta: Renta) {
        if (renta.devuelto) return
        productoDao.obtenerPorId(renta.productoId)?.let { producto ->
            productoDao.actualizar(producto.copy(existencias = producto.existencias + 1))
        }
        val hoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        rentaDao.actualizar(renta.copy(devuelto = true, fechaDevuelto = hoy))
        bitacoraDao.insertar(
            Bitacora.de(TipoMovimiento.DEVOLUCION_ACCESORIO, "${renta.nombreProducto} de ${renta.nombreClienta}")
        )
    }
}
