package com.example.proyectointegrador.data

// Estados posibles de una cita. "texto" es lo que se guarda en la base y se muestra en pantalla.
enum class EstatusCita(val texto: String) {
    PENDIENTE("Pendiente"),
    CONFIRMADA("Confirmada"),
    EN_ATENCION("En atención"),
    FINALIZADA("Finalizada"),
    CANCELADA("Cancelada"),
    NO_SE_PRESENTO("No se presentó");

    companion object {
        // Los que se pueden elegir en el menú; Finalizada solo se pone al cerrar la cita
        val manuales = entries.filter { it != FINALIZADA }.map { it.texto }

        // Una cita abierta todavía se puede cambiar de estatus o cerrar
        fun estaAbierta(estatus: String) =
            estatus == PENDIENTE.texto || estatus == CONFIRMADA.texto || estatus == EN_ATENCION.texto
    }
}