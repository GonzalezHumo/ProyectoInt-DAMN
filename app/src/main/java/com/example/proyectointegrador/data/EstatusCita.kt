package com.example.proyectointegrador.data

// Estados posibles de una cita. "texto" es lo que se guarda en la base y se muestra en pantalla.
enum class EstatusCita(val texto: String) {
    PENDIENTE("Pendiente"),
    CONFIRMADA("Confirmada"),
    EN_ATENCION("En atención"),
    FINALIZADA("Finalizada"),
    CANCELADA("Cancelada"),
    NO_SE_PRESENTO("No se presentó")
}