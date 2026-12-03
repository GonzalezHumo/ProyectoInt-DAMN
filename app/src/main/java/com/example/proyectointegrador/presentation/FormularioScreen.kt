package com.example.proyectointegrador.presentation

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Cita
import com.example.proyectointegrador.data.Clienta
import com.example.proyectointegrador.data.Empleada
import com.example.proyectointegrador.data.Estacion
import com.example.proyectointegrador.data.EstatusCita
import com.example.proyectointegrador.data.Servicio
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Horarios cada media hora, de 09:00 a 19:30
// También la usa ReprogramarScreen
val horarios = (9..19).flatMap { h ->
    listOf("%02d:00".format(h), "%02d:30".format(h))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioScreen(
    citaEnEdicion: Cita?,
    empleadas: List<Empleada>,      // vienen de la tabla empleadas (solo activas)
    servicios: List<Servicio>,      // vienen de la tabla servicios (solo activos)
    clientas: List<Clienta>,        // clientas registradas, para no volver a escribir sus datos
    estaciones: List<Estacion>,     // estaciones activas
    mensajeError: String?,          // empalme que regresó el repositorio
    guardando: Boolean,             // evita guardar dos veces con un doble toque
    onGuardar: (Cita) -> Unit
) {
    val context = LocalContext.current

    val nombresServicios = servicios.map { it.nombre }

    // Empleadas que pueden hacer alguno de los servicios elegidos, según su módulo.
    // Si no se ha elegido servicio, se muestran todas.
    fun empleadasDisponibles(elegidos: List<String>): List<String> {
        val modulos = servicios.filter { it.nombre in elegidos }.map { it.modulo }.toSet()
        return empleadas
            .filter { empleada -> modulos.isEmpty() || empleada.modulos.any { it in modulos } }
            .map { it.nombre }
            .sorted()
    }

    // Si hay una cita en edición, los campos arrancan con sus datos; si no, vacíos
    var clientaElegida by remember { mutableStateOf("") }
    var estacionId by remember { mutableStateOf(citaEnEdicion?.estacionId) }

    // Estaciones del módulo de los servicios elegidos; si no hay servicio, todas
    fun estacionesDisponibles(elegidos: List<String>): List<Estacion> {
        val modulos = servicios.filter { it.nombre in elegidos }.map { it.modulo }.toSet()
        return estaciones.filter { modulos.isEmpty() || it.modulo in modulos }
    }
    var nombre by remember { mutableStateOf(citaEnEdicion?.nombreClienta ?: "") }
    var celular by remember { mutableStateOf(citaEnEdicion?.celular ?: "") }
    var serviciosElegidos by remember {
        mutableStateOf(citaEnEdicion?.servicio?.split(", ")?.filter { it.isNotBlank() } ?: emptyList())
    }
    var empleadasElegidas by remember {
        mutableStateOf(citaEnEdicion?.estilista?.split(", ")?.filter { it.isNotBlank() } ?: emptyList())
    }
    var fecha by remember { mutableStateOf(citaEnEdicion?.fecha ?: "") }
    var hora by remember { mutableStateOf(citaEnEdicion?.hora ?: "") }
    var anticipo by remember { mutableStateOf(citaEnEdicion?.anticipo ?: false) }
    var fechaAnticipo by remember { mutableStateOf(citaEnEdicion?.fechaAnticipo ?: "") }
    var monto by remember {
        mutableStateOf(if (citaEnEdicion != null && citaEnEdicion.anticipo) citaEnEdicion.montoAnticipo.toString() else "")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (citaEnEdicion == null) "Nueva cita" else "Editar cita") },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Al elegir una clienta registrada se llenan su nombre y celular.
            // Si es nueva, se escriben y se registra sola al guardar la cita.
            if (clientas.isNotEmpty()) {
                CustomSpinner(
                    etiqueta = "Clienta registrada (opcional)",
                    opciones = clientas.map { "${it.nombre} - ${it.celular}" },
                    seleccionado = clientaElegida,
                    onSeleccion = { opcion ->
                        clientaElegida = opcion
                        clientas.firstOrNull { "${it.nombre} - ${it.celular}" == opcion }?.let {
                            nombre = it.nombre
                            celular = it.celular
                        }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la clienta") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = celular,
                onValueChange = { celular = it },
                label = { Text("Celular") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))

            CustomSpinnerMultiple(
                etiqueta = "Servicios",
                opciones = nombresServicios,
                seleccionados = serviciosElegidos,
                onCambio = { nuevos ->
                    serviciosElegidos = nuevos
                    // Se quitan las empleadas y la estación que ya no corresponden a los servicios elegidos
                    empleadasElegidas = empleadasElegidas.filter { it in empleadasDisponibles(nuevos) }
                    if (estacionesDisponibles(nuevos).none { it.id == estacionId }) estacionId = null
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            CustomSpinnerMultiple(
                etiqueta = "Atiende",
                opciones = empleadasDisponibles(serviciosElegidos),
                seleccionados = empleadasElegidas,
                onCambio = { empleadasElegidas = it }
            )
            Spacer(modifier = Modifier.height(8.dp))

            CustomSpinner(
                etiqueta = "Estación",
                opciones = estacionesDisponibles(serviciosElegidos).map { it.nombre },
                seleccionado = estaciones.firstOrNull { it.id == estacionId }?.nombre ?: "",
                onSeleccion = { nombreEstacion ->
                    estacionId = estaciones.firstOrNull { it.nombre == nombreEstacion }?.id
                }
            )
            Spacer(modifier = Modifier.height(8.dp))

            CustomDatePicker(
                fecha = fecha,
                onFechaSeleccionada = { fecha = it }
            )
            Spacer(modifier = Modifier.height(8.dp))

            CustomSpinner(
                etiqueta = "Hora",
                opciones = horarios,
                seleccionado = hora,
                onSeleccion = { hora = it }
            )
            Spacer(modifier = Modifier.height(8.dp))

            CustomSwitch(
                texto = "Dejó anticipo",
                checked = anticipo,
                onCheckedChange = {
                    anticipo = it
                    // Por defecto el anticipo se deja hoy; se puede cambiar abajo
                    if (it && fechaAnticipo.isBlank()) {
                        fechaAnticipo = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    }
                }
            )
            if (anticipo) {
                OutlinedTextField(
                    value = monto,
                    onValueChange = { monto = it },
                    label = { Text("Monto del anticipo") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Fecha del anticipo: $fechaAnticipo")
                CustomDatePicker(
                    fecha = fechaAnticipo,
                    onFechaSeleccionada = { fechaAnticipo = it }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (mensajeError != null) {
                Text(mensajeError, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                enabled = !guardando,
                onClick = {
                    val montoNumero = monto.toDoubleOrNull()
                    when {
                        nombre.isBlank() -> Toast.makeText(context, "Escribe el nombre", Toast.LENGTH_SHORT).show()
                        celular.isBlank() -> Toast.makeText(context, "Escribe el celular", Toast.LENGTH_SHORT).show()
                        serviciosElegidos.isEmpty() -> Toast.makeText(context, "Elige al menos un servicio", Toast.LENGTH_SHORT).show()
                        empleadasElegidas.isEmpty() -> Toast.makeText(context, "Elige quién atiende", Toast.LENGTH_SHORT).show()
                        estaciones.isNotEmpty() && estacionId == null -> Toast.makeText(context, "Elige la estación", Toast.LENGTH_SHORT).show()
                        fecha.isBlank() -> Toast.makeText(context, "Elige la fecha", Toast.LENGTH_SHORT).show()
                        hora.isBlank() -> Toast.makeText(context, "Elige la hora", Toast.LENGTH_SHORT).show()
                        anticipo && montoNumero == null -> Toast.makeText(context, "Escribe un monto válido", Toast.LENGTH_SHORT).show()
                        anticipo && fechaAnticipo.isBlank() -> Toast.makeText(context, "Elige la fecha del anticipo", Toast.LENGTH_SHORT).show()
                        else -> onGuardar(
                            Cita(
                                // Si se edita, se conservan el id, el estatus, el precio final y el % de comisión
                                id = citaEnEdicion?.id ?: 0,
                                nombreClienta = nombre,
                                celular = celular,
                                servicio = serviciosElegidos.joinToString(", "),
                                estilista = empleadasElegidas.joinToString(", "),
                                fecha = fecha,
                                hora = hora,
                                anticipo = anticipo,
                                montoAnticipo = if (anticipo) montoNumero ?: 0.0 else 0.0,
                                fechaAnticipo = if (anticipo) fechaAnticipo else "",
                                nota = citaEnEdicion?.nota ?: "",
                                estatus = citaEnEdicion?.estatus ?: EstatusCita.PENDIENTE.texto,
                                precioFinal = citaEnEdicion?.precioFinal ?: 0.0,
                                propina = citaEnEdicion?.propina ?: 0.0,
                                porcentajeComision = citaEnEdicion?.porcentajeComision ?: 0.0,
                                clientaId = citaEnEdicion?.clientaId,
                                motivoCancelacion = citaEnEdicion?.motivoCancelacion ?: "",
                                estacionId = estacionId
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (citaEnEdicion == null) "Guardar cita" else "Guardar cambios")
            }
        }
    }
}