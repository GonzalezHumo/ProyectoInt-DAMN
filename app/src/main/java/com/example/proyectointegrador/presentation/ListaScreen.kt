package com.example.proyectointegrador.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Cita
import com.example.proyectointegrador.data.Estacion
import com.example.proyectointegrador.data.Rol
import com.example.proyectointegrador.data.EstatusCita
import com.example.proyectointegrador.viewmodel.CitaViewModel

// Los estatus salen del enum EstatusCita; así se escriben en un solo lugar
private val estatusOpciones = EstatusCita.entries.map { it.texto }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaScreen(
    viewModel: CitaViewModel,
    estaciones: List<Estacion>,     // para mostrar el nombre de la estación de cada cita
    rol: Rol,
    empleada: String,               // si es estilista, solo ve sus citas
    nombreUsuario: String,
    onUsuarios: () -> Unit,
    onRespaldo: () -> Unit,
    onCerrarSesion: () -> Unit,
    onAgregar: () -> Unit,
    onEditar: () -> Unit,
    onCerrar: () -> Unit,
    onComprobante: () -> Unit,
    onComisiones: () -> Unit,
    onProductos: () -> Unit,
    onCatalogo: () -> Unit,
    onClientas: () -> Unit,
    onBitacora: () -> Unit,
    onCalendario: () -> Unit,
    onReportes: () -> Unit,
    onReprogramar: () -> Unit
) {
    // Cada vez que Room cambia, esta lista se actualiza sola
    val todas by viewModel.citas.collectAsState(initial = emptyList())
    // La estilista consulta solo su agenda (RNF02)
    val citas = if (rol == Rol.ESTILISTA) todas.filter { empleada in it.estilista.split(", ") } else todas

    var menuFiltro by remember { mutableStateOf(false) }
    var filtro by remember { mutableStateOf("Todas") }

    // Se filtra la lista que viene de Room, igual que en MiniProyecto02
    val citasVisibles = if (filtro == "Todas") citas else citas.filter { it.estatus == filtro }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (filtro == "Todas") "RAM Beauty" else "RAM Beauty - $filtro")
                        Text("$nombreUsuario · ${rol.texto}", style = MaterialTheme.typography.bodySmall)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    // Cada rol ve solo los botones que le corresponden
                    if (rol.operaCaja) {
                        IconButton(onClick = onClientas) {
                            Icon(Icons.Default.Person, contentDescription = "Clientas")
                        }
                    }
                    if (rol.administra) {
                        IconButton(onClick = onCatalogo) {
                            Icon(Icons.Default.People, contentDescription = "Catálogo")
                        }
                    }
                    IconButton(onClick = onComisiones) {
                        Icon(Icons.Default.AttachMoney, contentDescription = "Comisiones")
                    }
                    if (rol.operaCaja) {
                        IconButton(onClick = onProductos) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Productos")
                        }
                    }
                    IconButton(onClick = { menuFiltro = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Filtrar")
                    }
                    DropdownMenu(
                        expanded = menuFiltro,
                        onDismissRequest = { menuFiltro = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Calendario") },
                            onClick = { menuFiltro = false; onCalendario() }
                        )
                        if (rol.administra) {
                            DropdownMenuItem(
                                text = { Text("Reportes") },
                                onClick = { menuFiltro = false; onReportes() }
                            )
                            DropdownMenuItem(
                                text = { Text("Bitácora") },
                                onClick = { menuFiltro = false; onBitacora() }
                            )
                            DropdownMenuItem(
                                text = { Text("Usuarios") },
                                onClick = { menuFiltro = false; onUsuarios() }
                            )
                            DropdownMenuItem(
                                text = { Text("Respaldo") },
                                onClick = { menuFiltro = false; onRespaldo() }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Cerrar sesión") },
                            onClick = { menuFiltro = false; onCerrarSesion() }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Ver todas") },
                            onClick = { filtro = "Todas"; menuFiltro = false }
                        )
                        estatusOpciones.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text("Ver: $opcion") },
                                onClick = { filtro = opcion; menuFiltro = false }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (rol.operaCaja) {
                FloatingActionButton(onClick = onAgregar) {
                    Icon(Icons.Default.Add, contentDescription = "Nueva cita")
                }
            }
        }
    ) { paddingValues ->
        if (citasVisibles.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (filtro == "Todas") "Aún no hay citas. ¡Agrega una!"
                    else "No hay citas con estatus $filtro"
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(citasVisibles, key = { it.id }) { cita ->
                    CitaItem(
                        cita = cita,
                        nombreEstacion = estaciones.firstOrNull { it.id == cita.estacionId }?.nombre,
                        puedeOperar = rol.operaCaja,
                        veCelular = rol.veCelular,
                        onCambiarEstatus = { viewModel.cambiarEstatus(cita, it) },
                        onEditar = {
                            viewModel.citaEnEdicion = cita
                            onEditar()
                        },
                        onCerrar = {
                            viewModel.citaEnEdicion = cita
                            onCerrar()
                        },
                        onComprobante = {
                            viewModel.citaEnEdicion = cita
                            onComprobante()
                        },
                        onReprogramar = {
                            viewModel.citaEnEdicion = cita
                            onReprogramar()
                        },
                        onCancelar = { motivo -> viewModel.cancelar(cita, motivo) }
                    )
                }
            }
        }
    }
}

@Composable
fun CitaItem(
    cita: Cita,
    nombreEstacion: String?,
    puedeOperar: Boolean,           // la estilista solo consulta
    veCelular: Boolean,             // el celular solo lo ve el personal autorizado (RNF09)
    onCambiarEstatus: (String) -> Unit,
    onEditar: () -> Unit,
    onCerrar: () -> Unit,
    onComprobante: () -> Unit,
    onReprogramar: () -> Unit,
    onCancelar: (String) -> Unit
) {
    var menuEstatus by remember { mutableStateOf(false) }
    var dialogoCancelar by remember { mutableStateOf(false) }
    val abierta = EstatusCita.estaAbierta(cita.estatus) && puedeOperar

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(cita.nombreClienta, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${cita.fecha} - ${cita.hora}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // Solo las citas abiertas se pueden editar; las demás ya no cambian
                if (abierta) {
                    IconButton(onClick = onEditar) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar cita")
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Servicios: ${cita.servicio}")
            Text("Atiende: ${cita.estilista}")
            if (nombreEstacion != null) {
                Text("Estación: $nombreEstacion")
            }
            if (veCelular) {
                Text("Celular: ${cita.celular}")
            }

            // Solo una cita abierta puede cambiar de estatus; Finalizada se pone al cerrarla
            if (abierta) {
                Box {
                    Text(
                        "Estatus: ${cita.estatus} (toca para cambiar)",
                        modifier = Modifier.clickable { menuEstatus = true }
                    )
                    DropdownMenu(
                        expanded = menuEstatus,
                        onDismissRequest = { menuEstatus = false }
                    ) {
                        EstatusCita.manuales.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion) },
                                onClick = {
                                    menuEstatus = false
                                    // Cancelar siempre pide el motivo
                                    if (opcion == EstatusCita.CANCELADA.texto) dialogoCancelar = true
                                    else onCambiarEstatus(opcion)
                                }
                            )
                        }
                    }
                }
            } else {
                Text("Estatus: ${cita.estatus}")
            }

            if (cita.estatus == EstatusCita.CANCELADA.texto && cita.motivoCancelacion.isNotBlank()) {
                Text("Motivo: ${cita.motivoCancelacion}", color = MaterialTheme.colorScheme.error)
            }

            // Resumen de cobro: solo cuando la cita ya está finalizada
            if (cita.estatus == EstatusCita.FINALIZADA.texto) {
                val descuento = cita.descuentoAnticipo()
                val total = cita.totalACobrar()

                Spacer(modifier = Modifier.height(4.dp))
                if (cita.nota.isNotBlank()) {
                    Text("Nota: ${cita.nota}")
                }
                Text("Precio final: $${"%.2f".format(cita.precioFinal)}")
                if (cita.anticipo) {
                    Text("Anticipo del ${cita.fechaAnticipo}: -$${"%.2f".format(descuento)}")
                }
                Text("Propina: $${"%.2f".format(cita.propina)}")
                if (cita.totalProductos > 0) {
                    Text("Productos: $${"%.2f".format(cita.totalProductos)}")
                }
                Text(
                    "Total a cobrar: $${"%.2f".format(total)}",
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(onClick = onComprobante) {
                    Text("Ver comprobante")
                }
            }

            if (abierta) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onCerrar) {
                        Text("Cerrar cita")
                    }
                    OutlinedButton(onClick = onReprogramar) {
                        Text("Reprogramar")
                    }
                }
                TextButton(onClick = { dialogoCancelar = true }) {
                    Text("Cancelar cita", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (dialogoCancelar) {
        DialogoCancelar(
            onConfirmar = { motivo ->
                dialogoCancelar = false
                onCancelar(motivo)
            },
            onDescartar = { dialogoCancelar = false }
        )
    }
}

@Composable
private fun DialogoCancelar(onConfirmar: (String) -> Unit, onDescartar: () -> Unit) {
    var motivo by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDescartar,
        title = { Text("Cancelar cita") },
        text = {
            OutlinedTextField(
                value = motivo,
                onValueChange = { motivo = it },
                label = { Text("Motivo de la cancelación") }
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirmar(motivo.trim()) }, enabled = motivo.isNotBlank()) {
                Text("Cancelar cita")
            }
        },
        dismissButton = {
            TextButton(onClick = onDescartar) {
                Text("Regresar")
            }
        }
    )
}
