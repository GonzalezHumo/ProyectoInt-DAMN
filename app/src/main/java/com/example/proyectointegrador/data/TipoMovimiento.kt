package com.example.proyectointegrador.data

// Tipos de movimiento que se guardan en la bitácora (RNF10)
enum class TipoMovimiento(val texto: String) {
    CITA_CREADA("Cita creada"),
    CITA_EDITADA("Cita editada"),
    CITA_REPROGRAMADA("Cita reprogramada"),
    CAMBIO_ESTATUS("Cambio de estatus"),
    CITA_CERRADA("Cita cerrada"),
    CITA_CANCELADA("Cita cancelada"),
    CAMBIO_PRECIO("Cambio de precio"),
    ENTRADA_PRODUCTO("Entrada de producto"),
    VENTA_PRODUCTO("Venta de producto"),
    USO_INSUMO("Uso de insumo"),
    RENTA_ACCESORIO("Renta de accesorio"),
    DEVOLUCION_ACCESORIO("Devolución de accesorio"),
    CAMBIO_USUARIO("Cambio de usuario"),
    AJUSTE_INVENTARIO("Ajuste de inventario")
}
