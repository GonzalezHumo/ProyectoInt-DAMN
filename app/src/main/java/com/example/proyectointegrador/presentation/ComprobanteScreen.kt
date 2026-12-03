package com.example.proyectointegrador.presentation

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.data.Cita
import com.example.proyectointegrador.data.GeneradorPdf
import com.example.proyectointegrador.data.VentaProducto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComprobanteScreen(
    cita: Cita,
    productos: List<VentaProducto>,     // productos vendidos en esta cita
    nombreEstacion: String?,
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    // El cálculo vive en Cita, así es igual en la tarjeta, el comprobante y el PDF
    val descuento = cita.descuentoAnticipo()
    val total = cita.totalACobrar()

    // Guardar PDF: Android pregunta dónde guardar el archivo
    val guardarPdf = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use { salida ->
                GeneradorPdf.escribir(salida, cita, productos, nombreEstacion)
            }
            Toast.makeText(context, "PDF guardado", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Comprobante") },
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("RAM Beauty", style = MaterialTheme.typography.headlineSmall)
                    Text("Comprobante de servicio", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Folio: ${GeneradorPdf.folio(cita)}")
                    Text("Fecha: ${cita.fecha} - ${cita.hora}")
                    Text("Clienta: ${cita.nombreClienta}")
                    Text("Servicios: ${cita.servicio}")
                    Text("Atendió: ${cita.estilista}")
                    if (nombreEstacion != null) {
                        Text("Estación: $nombreEstacion")
                    }
                    if (cita.nota.isNotBlank()) {
                        Text("Nota: ${cita.nota}")
                    }
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Servicio: $${"%.2f".format(cita.precioFinal)}")
                    productos.forEach { p ->
                        Text("${p.nombre} x${p.cantidad}: $${"%.2f".format(p.total())}")
                    }
                    if (cita.anticipo) {
                        Text("Anticipo del ${cita.fechaAnticipo}: -$${"%.2f".format(descuento)}")
                    }
                    Text("Propina: $${"%.2f".format(cita.propina)}")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Total pagado: $${"%.2f".format(total)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("¡Gracias por tu visita!", style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { GeneradorPdf.compartir(context, cita, productos, nombreEstacion) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Compartir PDF")
            }
            OutlinedButton(
                onClick = { guardarPdf.launch("comprobante_${GeneradorPdf.folio(cita)}.pdf") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar PDF")
            }
            OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
                Text("Regresar")
            }
        }
    }
}
