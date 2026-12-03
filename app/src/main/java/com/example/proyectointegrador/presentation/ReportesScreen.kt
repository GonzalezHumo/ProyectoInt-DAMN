package com.example.proyectointegrador.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Comision
import com.example.proyectointegrador.data.Formatos
import com.example.proyectointegrador.data.Periodo
import com.example.proyectointegrador.data.Reporte
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.util.Date

// Ventas diarias y semanales, ingresos, comisiones y propinas (RF19)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportesScreen(
    reporteDe: (Pair<Date, Date>) -> Flow<Reporte>,
    comisionesDe: (Pair<Date, Date>?) -> Flow<List<Comision>>,
    onVolver: () -> Unit
) {
    var periodo by remember { mutableStateOf<Periodo?>(Periodo.DIA) }
    var fecha by remember { mutableStateOf(Formatos.hoy()) }

    val rango = Formatos.aFecha(fecha)?.let { periodo?.rango(it) }
    val reporteFlow = remember(periodo, fecha) { if (rango == null) flowOf(Reporte()) else reporteDe(rango) }
    val comisionesFlow = remember(periodo, fecha) { comisionesDe(rango) }
    val reporte by reporteFlow.collectAsState(initial = Reporte())
    val comisiones by comisionesFlow.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Reportes") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            SelectorPeriodo(
                periodo = periodo,
                fecha = fecha,
                permitirTodo = false,
                onPeriodo = { periodo = it ?: Periodo.DIA },
                onFecha = { fecha = it }
            )
            Spacer(modifier = Modifier.height(12.dp))

            Seccion("Resumen") {
                Fila("Citas finalizadas", reporte.citasFinalizadas.toString())
                Fila("Servicios", Formatos.pesos(reporte.ingresosServicios))
                Fila("Productos", Formatos.pesos(reporte.ingresosProductos))
                Fila("Rentas de accesorios", Formatos.pesos(reporte.ingresosRentas))
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Fila("Total de ventas", Formatos.pesos(reporte.total()), negritas = true)
                Fila("Propinas", Formatos.pesos(reporte.propinas))
                Fila("Comisiones", Formatos.pesos(comisiones.sumOf { it.comision }))
            }

            Seccion("Ventas por día") {
                if (reporte.ventasPorDia.isEmpty()) Text("Sin ventas en este periodo")
                Barras(reporte.ventasPorDia.map { (dia, monto) -> dia to monto }, enPesos = true)
            }

            Seccion("Servicios más pedidos") {
                if (reporte.serviciosMasPedidos.isEmpty()) Text("Sin servicios en este periodo")
                Barras(reporte.serviciosMasPedidos.map { (nombre, n) -> nombre to n.toDouble() }, enPesos = false)
            }

            Seccion("Productos más vendidos") {
                if (reporte.productosMasVendidos.isEmpty()) Text("Sin ventas de productos en este periodo")
                Barras(reporte.productosMasVendidos.map { (nombre, n) -> nombre to n.toDouble() }, enPesos = false)
            }

            Seccion("Por empleada") {
                if (comisiones.isEmpty()) Text("Sin citas finalizadas en este periodo")
                comisiones.forEach { c ->
                    Text(c.nombre, style = MaterialTheme.typography.titleSmall)
                    Fila("Ventas", Formatos.pesos(c.ventas + c.ventasProductos))
                    Fila("Comisión", Formatos.pesos(c.comision))
                    Fila("Propinas", Formatos.pesos(c.propinas))
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(6.dp))
            contenido()
        }
    }
}

@Composable
private fun Fila(etiqueta: String, valor: String, negritas: Boolean = false) {
    val estilo = if (negritas) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(etiqueta, style = estilo, modifier = Modifier.weight(1f))
        Text(valor, style = estilo)
    }
}

// Gráfica de barras horizontales: el valor más alto ocupa todo el ancho
@Composable
private fun Barras(datos: List<Pair<String, Double>>, enPesos: Boolean) {
    val maximo = datos.maxOfOrNull { it.second }?.takeIf { it > 0 } ?: return
    datos.forEach { (etiqueta, valor) ->
        Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                etiqueta,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.width(90.dp)
            )
            Box(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth((valor / maximo).toFloat().coerceIn(0.03f, 1f))
                        .height(18.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
                )
            }
            Text(
                if (enPesos) Formatos.pesos(valor) else valor.toInt().toString(),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}
