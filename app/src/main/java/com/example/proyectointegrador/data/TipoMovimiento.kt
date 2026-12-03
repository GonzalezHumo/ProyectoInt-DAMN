package com.example.proyectointegrador.data

// Tipos de movimiento que se guardan en la bitácora (RNF10)
enum class TipoMovimiento(val texto: String) {
    CITA_CREADA("Cita creada"),
    CITA_EDITADA("Cita editada"),
    CITA_REPROGRAMADA("Cita reprogramada"),
    CAMBIO_ESTATUS("Cambio de estatus"),
    CITA_CERRADA("Cita cerrada"),
    CITA_ELIMINADA("Cita eliminada"),
    CAMBIO_PRECIO("Cambio de precio"),
    ENTRADA_PRODUCTO("Entrada de producto"),
    VENTA_PRODUCTO("Venta de producto"),
    AJUSTE_INVENTARIO("Ajuste de inventario")
}
