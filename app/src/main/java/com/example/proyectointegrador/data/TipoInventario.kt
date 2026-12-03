package com.example.proyectointegrador.data

// Tipos de movimiento del inventario (RF13, RF15)
enum class TipoInventario(val texto: String) {
    ENTRADA("Entrada"),
    VENTA("Venta"),
    USO("Uso en servicio")
}
