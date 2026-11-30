package com.example.proyectointegrador.data

import androidx.room.TypeConverter

// Room solo sabe guardar textos y números; aquí se le explica
// cómo guardar los tipos propios de la app.
class Convertidores {

    @TypeConverter
    fun moduloATexto(modulo: Modulo): String = modulo.name

    @TypeConverter
    fun textoAModulo(texto: String): Modulo = Modulo.valueOf(texto)

    // Set<Modulo> se guarda como "UNAS,CABELLO"
    @TypeConverter
    fun modulosATexto(modulos: Set<Modulo>): String = modulos.joinToString(",") { it.name }

    @TypeConverter
    fun textoAModulos(texto: String): Set<Modulo> =
        if (texto.isBlank()) emptySet()
        else texto.split(",").map { Modulo.valueOf(it) }.toSet()
}