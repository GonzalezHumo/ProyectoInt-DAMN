package com.example.proyectointegrador.data

class ProductoRepository(private val dao: ProductoDao) {
    val productos = dao.obtenerTodos()

    suspend fun guardar(producto: Producto) = dao.insertar(producto)

    suspend fun actualizar(producto: Producto) = dao.actualizar(producto)

    suspend fun eliminar(producto: Producto) = dao.eliminar(producto)

    // Regla de negocio: el inventario nunca puede quedar en negativo.
    // Regresa null si se registró la venta, o un mensaje si no alcanzan las piezas.
    suspend fun registrarVenta(producto: Producto, cantidad: Int): String? {
        val actual = dao.obtenerPorId(producto.id) ?: return "El producto ya no existe"
        if (cantidad > actual.existencias) return "Solo hay ${actual.existencias} piezas"
        dao.actualizar(actual.copy(existencias = actual.existencias - cantidad))
        return null
    }

    // Suma piezas al inventario y actualiza el costo por pieza
    suspend fun registrarEntrada(producto: Producto, cantidad: Int, costo: Double) {
        val actual = dao.obtenerPorId(producto.id) ?: return
        dao.actualizar(actual.copy(existencias = actual.existencias + cantidad, costo = costo))
    }
}