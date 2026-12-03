package com.example.proyectointegrador.data

// Categorías de producto. "texto" es lo que se guarda en la base y se muestra en pantalla.
enum class CategoriaProducto(val texto: String) {
    SHAMPOO("Shampoo/Acondicionador"),
    ACCESORIO("Accesorio"),                         // peines, ligas, pinzas: solo se venden
    TOCADO("Tocado o accesorio de decoración"),     // tocados, broches, diademas: se venden o se rentan (RF12)
    SNACK("Snack"),
    INSUMO("Insumo")      // lo que se gasta en los servicios: tinte, acetona, algodón...
}