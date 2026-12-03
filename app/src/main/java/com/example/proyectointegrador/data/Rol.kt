package com.example.proyectointegrador.data

// Roles del sistema y lo que puede hacer cada uno (RF20, RNF02)
enum class Rol(val texto: String) {
    ADMINISTRADORA("Administradora"),
    RECEPCION("Recepcionista o cajera"),
    ESTILISTA("Estilista");

    // Agendar, cobrar, clientas, productos, insumos y rentas
    val operaCaja get() = this != ESTILISTA
    // Catálogo, reportes, bitácora y usuarios
    val administra get() = this == ADMINISTRADORA
    // La estilista no ve el celular de las clientas (RNF09)
    val veCelular get() = this != ESTILISTA

    companion object {
        fun deTexto(texto: String) = entries.firstOrNull { it.texto == texto } ?: ESTILISTA
    }
}
