package com.example.proyectointegrador.data

class ProductoRepository(
    private val dao: ProductoDao,
    private val bitacoraDao: BitacoraDao   // para guardar cambios de precio y de inventario
) {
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
        registrar(
            TipoMovimiento.ENTRADA_PRODUCTO,
            "${actual.nombre}: +$cantidad pza a $${"%.2f".format(costo)} c/u"
        )
    }

    private suspend fun registrar(tipo: TipoMovimiento, descripcion: String) =
        bitacoraDao.insertar(Bitacora.de(tipo, descripcion))
}