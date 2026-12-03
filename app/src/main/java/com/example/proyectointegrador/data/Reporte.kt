package com.example.proyectointegrador.data

// Resumen de un periodo para la pantalla de reportes (RF19)
data class Reporte(
    val citasFinalizadas: Int = 0,
    val ingresosServicios: Double = 0.0,
    val ingresosProductos: Double = 0.0,
    val ingresosRentas: Double = 0.0,
    val propinas: Double = 0.0,
    val ventasPorDia: List<Pair<String, Double>> = emptyList(),        // fecha y servicios + productos + rentas
    val serviciosMasPedidos: List<Pair<String, Int>> = emptyList(),
    val productosMasVendidos: List<Pair<String, Int>> = emptyList()
) {
    fun total() = ingresosServicios + ingresosProductos + ingresosRentas
}