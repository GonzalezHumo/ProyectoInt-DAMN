package com.example.proyectointegrador.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Formatos
import com.example.proyectointegrador.data.Periodo

// Elige el periodo y un día de referencia; se usa en comisiones y reportes.
// periodo = null significa "Todo".
@Composable
fun SelectorPeriodo(
    periodo: Periodo?,
    fecha: String,
    permitirTodo: Boolean,
    onPeriodo: (Periodo?) -> Unit,
    onFecha: (String) -> Unit
) {
    val opciones = Periodo.entries.map { it.texto } + if (permitirTodo) listOf("Todo") else emptyList()
    Column {
        CustomSpinner(
            etiqueta = "Periodo",
            opciones = opciones,
            seleccionado = periodo?.texto ?: "Todo",
            onSeleccion = { texto -> onPeriodo(Periodo.entries.firstOrNull { it.texto == texto }) }
        )
        if (periodo != null) {
            Spacer(modifier = Modifier.height(8.dp))
            CustomDatePicker(fecha = fecha, onFechaSeleccionada = onFecha)
            Formatos.aFecha(fecha)?.let { dia ->
                Text(periodo.descripcion(dia), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
