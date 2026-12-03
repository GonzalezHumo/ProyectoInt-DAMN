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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.proyectointegrador.data.Bitacora
import com.example.proyectointegrador.data.Cita
import com.example.proyectointegrador.data.Clienta
import com.example.proyectointegrador.data.EstatusCita
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientaDetalleScreen(
    clienta: Clienta?,          // null = clienta nueva
    historial: List<Cita>,
    cambios: List<Bitacora>,        // movimientos de la bitácora de sus citas
    onGuardar: (Clienta) -> Unit,
    onVolver: () -> Unit
) {
    val context = LocalContext.current

    var nombre by remember { mutableStateOf(clienta?.nombre ?: "") }
    var celular by remember { mutableStateOf(clienta?.celular ?: "") }
    var notas by remember { mutableStateOf(clienta?.notas ?: "") }

    // Lo gastado son las citas finalizadas: precio final, propina y productos
    val finalizadas = historial.filter { it.estatus == EstatusCita.FINALIZADA.texto }
    val gastado = finalizadas.sumOf { it.precioFinal + it.propina + it.totalProductos }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (clienta == null) "Nueva clienta" else clienta.nombre) },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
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
            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Notas (alergias, preferencias)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    when {
                        nombre.isBlank() -> Toast.makeText(context, "Escribe el nombre", Toast.LENGTH_SHORT).show()
                        celular.isBlank() -> Toast.makeText(context, "Escribe el celular", Toast.LENGTH_SHORT).show()
                        else -> onGuardar(
                            Clienta(
                                id = clienta?.id ?: 0,
                                nombre = nombre,
                                celular = celular,
                                notas = notas.trim(),
                                fechaAlta = clienta?.fechaAlta
                                    ?: SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar")
            }

            // Historial: solo cuando la clienta ya existe
            if (clienta != null) {
                Spacer(modifier = Modifier.height(24.dp))
                Text("Historial", style = MaterialTheme.typography.titleLarge)
                Text("Clienta desde: ${clienta.fechaAlta}")
                Text("Citas registradas: ${historial.size}")
                Text("Citas finalizadas: ${finalizadas.size}")
                Text(
                    "Total gastado: $${"%.2f".format(gastado)}",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider()

                if (historial.isEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Todavía no tiene citas")
                }
                historial.forEach { cita ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${cita.fecha} - ${cita.hora}", style = MaterialTheme.typography.titleSmall)
                            Text("Servicios: ${cita.servicio}")
                            Text("Atendió: ${cita.estilista}")
                            Text("Estatus: ${cita.estatus}")
                            if (cita.estatus == EstatusCita.FINALIZADA.texto) {
                                Text("Pagó: $${"%.2f".format(cita.precioFinal + cita.propina + cita.totalProductos)}")
                            }
                            if (cita.motivoCancelacion.isNotBlank()) {
                                Text("Motivo de cancelación: ${cita.motivoCancelacion}")
                            }
                            // Cambios que ha tenido esta cita
                            cambios.filter { it.citaId == cita.id }.forEach { m ->
                                Text(
                                    "${m.fechaHora} - ${m.tipo}: ${m.descripcion}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
