package com.example.proyectointegrador.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectointegrador.data.AppDatabase
import com.example.proyectointegrador.data.Producto
import com.example.proyectointegrador.data.ProductoRepository
import kotlinx.coroutines.launch

class ProductoViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = ProductoRepository(db.productoDao(), db.bitacoraDao(), db.movimientoInventarioDao())

    // Lista reactiva de productos
    val productos = repository.productos
    val invertidoDelMes = repository.invertidoDelMes
    val insumosPorConsumo = repository.insumosPorConsumo

    fun historial(productoId: Int) = repository.historial(productoId)

    // Producto que se está editando; null significa que el formulario es para uno nuevo
    var productoEnEdicion by mutableStateOf<Producto?>(null)

    fun guardar(producto: Producto) {
        viewModelScope.launch { repository.guardar(producto) }
    }

    fun actualizar(producto: Producto) {
        viewModelScope.launch { repository.actualizar(producto) }
    }

    fun eliminar(producto: Producto) {
        viewModelScope.launch { repository.eliminar(producto) }
    }

    // Venta: si no alcanzan las piezas, no se registra y se avisa con el mensaje
    fun registrarVenta(producto: Producto, cantidad: Int, onListo: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val error = repository.registrarVenta(producto, cantidad)
            if (error == null) onListo() else onError(error)
        }
    }

    // Uso de insumo: si no alcanzan las piezas, no se registra y se avisa
    fun registrarUso(producto: Producto, cantidad: Int, onListo: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val error = repository.registrarUso(producto, cantidad)
            if (error == null) onListo() else onError(error)
        }
    }

    fun registrarEntrada(producto: Producto, cantidad: Int, costo: Double, onListo: () -> Unit) {
        viewModelScope.launch {
            repository.registrarEntrada(producto, cantidad, costo)
            onListo()
        }
    }
}