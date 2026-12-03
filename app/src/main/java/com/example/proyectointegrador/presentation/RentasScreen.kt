package com.example.proyectointegrador.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Renta
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Rentas de accesorios: las pendientes primero (RF12)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentasScreen(rentas: List<Renta>, onDevolver: (Renta) -> Unit, onVolver: () -> Unit) {
    val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    val hoy = formato.parse(formato.format(Date()))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rentas de accesorios") },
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
        if (rentas.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Todavía no hay rentas. Se registran desde Productos, en los tocados")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentPadding = PaddingValues(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(rentas, key = { it.id }) { renta ->
                    // Atrasada: no se ha devuelto y ya pasó la fecha acordada
                    val atrasada = !renta.devuelto &&
                            (formato.parse(renta.fechaDevolucion)?.before(hoy) ?: false)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(renta.nombreProducto, style = MaterialTheme.typography.titleMedium)
                            Text("Clienta: ${renta.nombreClienta} - ${renta.celular}")
                            Text("Precio: $${"%.2f".format(renta.precio)}")
                            Text("Entrega: ${renta.fechaEntrega}")
                            Text("Devolución: ${renta.fechaDevolucion}")
                            when {
                                renta.devuelto -> Text(
                                    "Devuelto el ${renta.fechaDevuelto}",
                                    color = MaterialTheme.colorScheme.primary
                                )
                                atrasada -> Text(
                                    "¡Atrasada!",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }
                            if (!renta.devuelto) {
                                Button(onClick = { onDevolver(renta) }) { Text("Marcar como devuelto") }
                            }
                        }
                    }
                }
            }
        }
    }
}
