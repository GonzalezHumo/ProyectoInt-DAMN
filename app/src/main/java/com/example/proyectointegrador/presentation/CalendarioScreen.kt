package com.example.proyectointegrador.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.CitaAgenda
import com.example.proyectointegrador.data.Empleada
import com.example.proyectointegrador.data.EstatusCita
import com.example.proyectointegrador.data.Modulo
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val INICIO_DIA = 9 * 60       // 09:00
private const val FIN_DIA = 20 * 60         // 20:00
private val ALTO_MEDIA_HORA = 40.dp
private val ANCHO_COLUMNA = 130.dp

// Calendario de un día, con una columna por estilista o por módulo (RF06)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarioScreen(
    empleadas: List<Empleada>,
    agenda: (fecha: String) -> Flow<List<CitaAgenda>>,
    onVolver: () -> Unit
) {
    val formato = remember { SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()) }
    var fecha by remember { mutableStateOf(formato.format(Date())) }
    var vista by remember { mutableIntStateOf(0) }   // 0 = por estilista, 1 = por módulo

    val citasFlow = remember(fecha) { agenda(fecha) }
    val citas by citasFlow.collectAsState(initial = emptyList())

    fun moverDia(dias: Int) {
        val cal = Calendar.getInstance()
        cal.time = formato.parse(fecha) ?: Date()
        cal.add(Calendar.DAY_OF_MONTH, dias)
        fecha = formato.format(cal.time)
    }

    // Cada columna es un título con las citas que le tocan
    val columnas: List<Pair<String, List<CitaAgenda>>> =
        if (vista == 0) {
            empleadas.map { e -> e.nombre to citas.filter { e.nombre in it.cita.estilista.split(", ") } }
        } else {
            Modulo.entries.map { m -> m.nombre to citas.filter { m in it.modulos } }
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendario") },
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
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            TabRow(selectedTabIndex = vista) {
                Tab(selected = vista == 0, onClick = { vista = 0 }, text = { Text("Por estilista") })
                Tab(selected = vista == 1, onClick = { vista = 1 }, text = { Text("Por módulo") })
            }

            // Día anterior / elegir día / día siguiente
            Row(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { moverDia(-1) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Día anterior")
                }
                Box(modifier = Modifier.weight(1f)) {
                    CustomDatePicker(fecha = fecha, onFechaSeleccionada = { fecha = it })
                }
                IconButton(onClick = { moverDia(1) }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Día siguiente")
                }
            }
            Text(
                "${citas.size} cita(s) este día",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))

            val altoTotal = ALTO_MEDIA_HORA * ((FIN_DIA - INICIO_DIA) / 30)
            // Las horas quedan fijas a la izquierda; solo las columnas se deslizan de lado
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp)
            ) {
                Column(modifier = Modifier.width(48.dp)) {
                    Spacer(modifier = Modifier.height(28.dp))
                    for (m in INICIO_DIA until FIN_DIA step 30) {
                        Text(
                            "%02d:%02d".format(m / 60, m % 60),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.height(ALTO_MEDIA_HORA)
                        )
                    }
                }
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    columnas.forEach { (titulo, citasColumna) ->
                        val carriles = asignarCarriles(citasColumna)
                        val totalCarriles = (carriles.values.maxOrNull() ?: 0) + 1
                        // Si hay citas que se cruzan, la columna se hace más ancha
                        val anchoColumna = ANCHO_COLUMNA * totalCarriles
                        val anchoCita = ANCHO_COLUMNA

                        Column(modifier = Modifier.width(anchoColumna).padding(horizontal = 2.dp)) {
                            Text(
                                titulo,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.height(28.dp)
                            )
                            // Fondo con una raya por cada media hora; las citas van encima ocupando su duración
                            Box(modifier = Modifier.height(altoTotal).fillMaxWidth()) {
                                for (i in 0 until (FIN_DIA - INICIO_DIA) / 30) {
                                    Box(
                                        modifier = Modifier
                                            .offset(y = ALTO_MEDIA_HORA * i)
                                            .height(ALTO_MEDIA_HORA)
                                            .fillMaxWidth()
                                            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                                    )
                                }
                                citasColumna.forEach { c ->
                                    val desde = (c.inicio - INICIO_DIA).coerceAtLeast(0)
                                    val duracion = (c.fin.coerceAtMost(FIN_DIA) - INICIO_DIA - desde).coerceAtLeast(30)
                                    val carril = carriles[c.cita.id] ?: 0
                                    Column(
                                        modifier = Modifier
                                            .offset(x = anchoCita * carril, y = ALTO_MEDIA_HORA * (desde / 30f))
                                            .height(ALTO_MEDIA_HORA * (duracion / 30f))
                                            .width(anchoCita)
                                            .padding(1.dp)
                                            .background(colorDeEstatus(c.cita.estatus), RoundedCornerShape(6.dp))
                                            .padding(4.dp)
                                    ) {
                                        Text(
                                            c.cita.nombreClienta,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${c.cita.hora} · ${c.cita.servicio}",
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Reparte las citas que se cruzan en carriles para dibujarlas lado a lado.
// Regresa el carril (0, 1, 2...) de cada cita, según su id.
private fun asignarCarriles(citas: List<CitaAgenda>): Map<Int, Int> {
    val finDeCarril = mutableListOf<Int>()     // hora de fin de la última cita de cada carril
    val resultado = mutableMapOf<Int, Int>()
    for (c in citas.sortedBy { it.inicio }) {
        val libre = finDeCarril.indexOfFirst { it <= c.inicio }
        if (libre >= 0) {
            finDeCarril[libre] = c.fin
            resultado[c.cita.id] = libre
        } else {
            finDeCarril.add(c.fin)
            resultado[c.cita.id] = finDeCarril.size - 1
        }
    }
    return resultado
}

// Un color por estatus para distinguir las citas
@Composable
private fun colorDeEstatus(estatus: String): Color = when (estatus) {
    EstatusCita.CONFIRMADA.texto -> MaterialTheme.colorScheme.primaryContainer
    EstatusCita.EN_ATENCION.texto -> MaterialTheme.colorScheme.tertiaryContainer
    EstatusCita.FINALIZADA.texto -> MaterialTheme.colorScheme.surfaceVariant
    else -> MaterialTheme.colorScheme.secondaryContainer
}