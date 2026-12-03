package com.example.proyectointegrador.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProductoRepository(
    private val dao: ProductoDao,
    private val bitacoraDao: BitacoraDao,  // para guardar cambios de precio y de inventario
    private val movimientoDao: MovimientoInventarioDao
) {
    fun historial(productoId: Int): Flow<List<MovimientoInventario>> = movimientoDao.deProducto(productoId)

    // Lo invertido en entradas de producto durante el mes actual (RF15)
    val invertidoDelMes: Flow<Double> =
        movimientoDao.porTipoEnMes(TipoInventario.ENTRADA.texto, mesActual()).map { lista -> lista.sumOf { it.total() } }

    // Insumos con las piezas usadas este mes, los de mayor consumo primero (RF13)
    val insumosPorConsumo: Flow<List<Pair<Producto, Int>>> =
        combine(dao.obtenerTodos(), movimientoDao.porTipoEnMes(TipoInventario.USO.texto, mesActual())) { productos, usos ->
            productos.filter { it.esInsumo() }
                .map { insumo -> insumo to usos.filter { it.productoId == insumo.id }.sumOf { it.cantidad } }
                .sortedByDescending { it.second }
        }

    val productos = dao.obtenerTodos()

    suspend fun guardar(producto: Producto) = dao.insertar(producto)

    suspend fun actualizar(producto: Producto) {
        val anterior = dao.obtenerPorId(producto.id)
        dao.actualizar(producto)
        if (anterior == null) return
        if (anterior.precioVenta != producto.precioVenta) {
            registrar(
                TipoMovimiento.CAMBIO_PRECIO,
                "${producto.nombre}: $${"%.2f".format(anterior.precioVenta)} -> $${"%.2f".format(producto.precioVenta)}"
            )
        }
        if (anterior.existencias != producto.existencias) {
            registrar(
                TipoMovimiento.AJUSTE_INVENTARIO,
                "${producto.nombre}: ${anterior.existencias} -> ${producto.existencias} piezas"
            )
        }
    }

    suspend fun eliminar(producto: Producto) {
        dao.eliminar(producto)
        registrar(TipoMovimiento.AJUSTE_INVENTARIO, "Se eliminó el producto ${producto.nombre}")
    }

    // Regla de negocio: el inventario nunca puede quedar en negativo.
    // Regresa null si se registró la venta, o un mensaje si no alcanzan las piezas.
    suspend fun registrarVenta(producto: Producto, cantidad: Int): String? {
        val actual = dao.obtenerPorId(producto.id) ?: return "El producto ya no existe"
        if (cantidad > actual.existencias) return "Solo hay ${actual.existencias} piezas"
        dao.actualizar(actual.copy(existencias = actual.existencias - cantidad))
        guardarMovimiento(actual.id, TipoInventario.VENTA, cantidad, actual.precioVenta)
        registrar(
            TipoMovimiento.VENTA_PRODUCTO,
            "${actual.nombre}: $cantidad pza, quedan ${actual.existencias - cantidad}"
        )
        return null
    }

    // Suma piezas al inventario y actualiza el costo por pieza
    suspend fun registrarEntrada(producto: Producto, cantidad: Int, costo: Double) {
        val actual = dao.obtenerPorId(producto.id) ?: return
        dao.actualizar(actual.copy(existencias = actual.existencias + cantidad, costo = costo))
        guardarMovimiento(actual.id, TipoInventario.ENTRADA, cantidad, costo)
        registrar(
            TipoMovimiento.ENTRADA_PRODUCTO,
            "${actual.nombre}: +$cantidad pza a $${"%.2f".format(costo)} c/u"
        )
    }

    // Uso de un insumo en un servicio: igual que la venta, nunca deja el inventario en negativo
    suspend fun registrarUso(producto: Producto, cantidad: Int): String? {
        val actual = dao.obtenerPorId(producto.id) ?: return "El insumo ya no existe"
        if (cantidad > actual.existencias) return "Solo hay ${actual.existencias} piezas"
        dao.actualizar(actual.copy(existencias = actual.existencias - cantidad))
        guardarMovimiento(actual.id, TipoInventario.USO, cantidad, actual.costo)
        registrar(
            TipoMovimiento.USO_INSUMO,
            "${actual.nombre}: $cantidad pza, quedan ${actual.existencias - cantidad}"
        )
        return null
    }

    private suspend fun guardarMovimiento(productoId: Int, tipo: TipoInventario, cantidad: Int, precio: Double) =
        movimientoDao.insertar(
            MovimientoInventario(
                productoId = productoId,
                tipo = tipo.texto,
                cantidad = cantidad,
                precioUnitario = precio,
                fecha = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
            )
        )

    private fun mesActual() = SimpleDateFormat("MM/yyyy", Locale.getDefault()).format(Date())

    private suspend fun registrar(tipo: TipoMovimiento, descripcion: String) =
        bitacoraDao.insertar(Bitacora.de(tipo, descripcion))
}