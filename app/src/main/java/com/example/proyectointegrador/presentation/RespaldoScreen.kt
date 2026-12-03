package com.example.proyectointegrador.presentation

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.proyectointegrador.viewmodel.RespaldoViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Respaldo y restauración de la base; solo la administradora entra aquí (RNF07)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RespaldoScreen(viewModel: RespaldoViewModel, onReiniciar: () -> Unit, onVolver: () -> Unit) {
    val formato = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    var confirmar by remember { mutableStateOf(false) }

    // Guardar el último respaldo donde la usuaria elija (Drive, Descargas...)
    val exportar = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        val ultimo = viewModel.respaldos.firstOrNull()
        if (uri != null && ultimo != null) viewModel.exportar(ultimo, uri)
    }
    // Elegir un archivo de respaldo para restaurar
    val restaurar = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.restaurar(uri, onListo = onReiniciar)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Respaldo") },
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
            Text("La app hace un respaldo automático una vez al día y guarda los últimos 7.")
            Spacer(modifier = Modifier.height(16.dp))

            Button(onClick = { viewModel.crear() }, modifier = Modifier.fillMaxWidth()) {
                Text("Crear respaldo ahora")
            }
            OutlinedButton(
                onClick = { viewModel.respaldos.firstOrNull()?.let { exportar.launch(it.name) } },
                enabled = viewModel.respaldos.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar el último respaldo en otro lugar")
            }
            OutlinedButton(onClick = { confirmar = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Restaurar desde un archivo")
            }

            viewModel.mensaje?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Respaldos guardados", style = MaterialTheme.typography.titleMedium)
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            if (viewModel.respaldos.isEmpty()) Text("Todavía no hay respaldos")
            viewModel.respaldos.forEach { archivo ->
                Text(formato.format(Date(archivo.lastModified())), style = MaterialTheme.typography.titleSmall)
                Text(
                    "${archivo.name} · ${archivo.length() / 1024} KB",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }

    // Restaurar reemplaza toda la información actual, por eso se confirma antes
    if (confirmar) {
        AlertDialog(
            onDismissRequest = { confirmar = false },
            title = { Text("Restaurar respaldo") },
            text = { Text("Se reemplazará toda la información actual por la del respaldo y la app se reiniciará.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmar = false
                    restaurar.launch(arrayOf("*/*"))
                }) { Text("Elegir archivo") }
            },
            dismissButton = {
                TextButton(onClick = { confirmar = false }) { Text("Cancelar") }
            }
        )
    }
}
