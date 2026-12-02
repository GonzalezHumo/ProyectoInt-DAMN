package com.example.proyectointegrador

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.proyectointegrador.presentation.CierreScreen
import com.example.proyectointegrador.presentation.ComprobanteScreen
import com.example.proyectointegrador.presentation.FormularioScreen
import com.example.proyectointegrador.presentation.ListaScreen
import com.example.proyectointegrador.presentation.MovimientoScreen
import com.example.proyectointegrador.presentation.ProductoFormScreen
import com.example.proyectointegrador.presentation.ProductosScreen
import com.example.proyectointegrador.presentation.ComisionesScreen
import com.example.proyectointegrador.presentation.CatalogoScreen
import com.example.proyectointegrador.presentation.EmpleadaFormScreen
import com.example.proyectointegrador.presentation.ServicioFormScreen
import com.example.proyectointegrador.ui.theme.ProyectoIntegradorTheme
import com.example.proyectointegrador.viewmodel.CatalogoViewModel
import com.example.proyectointegrador.viewmodel.CitaViewModel
import com.example.proyectointegrador.viewmodel.ProductoViewModel

class MainActivity : ComponentActivity() {

    private val viewModel by viewModels<CitaViewModel>()
    private val productoViewModel by viewModels<ProductoViewModel>()
    private val catalogoViewModel by viewModels<CatalogoViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProyectoIntegradorTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "lista") {
                    composable("lista") {
                        ListaScreen(
                            viewModel = viewModel,
                            onAgregar = {
                                viewModel.citaEnEdicion = null   // cita nueva: formulario vacío
                                navController.navigate("formulario")
                            },
                            onEditar = { navController.navigate("formulario") },
                            onCerrar = { navController.navigate("cierre") },
                            onComprobante = { navController.navigate("comprobante") },
                            onComisiones = { navController.navigate("comisiones") },
                            onProductos = { navController.navigate("productos") },
                            onCatalogo = { navController.navigate("catalogo") }
                        )
                    }
                    composable("catalogo") {
                        val empleadas by catalogoViewModel.todasLasEmpleadas.collectAsState(initial = emptyList())
                        val servicios by catalogoViewModel.todosLosServicios.collectAsState(initial = emptyList())
                        CatalogoScreen(
                            empleadas = empleadas,
                            servicios = servicios,
                            onNuevaEmpleada = {
                                catalogoViewModel.empleadaEnEdicion = null
                                navController.navigate("empleada_form")
                            },
                            onEditarEmpleada = { empleada ->
                                catalogoViewModel.empleadaEnEdicion = empleada
                                navController.navigate("empleada_form")
                            },
                            onNuevoServicio = {
                                catalogoViewModel.servicioEnEdicion = null
                                navController.navigate("servicio_form")
                            },
                            onEditarServicio = { servicio ->
                                catalogoViewModel.servicioEnEdicion = servicio
                                navController.navigate("servicio_form")
                            },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                    composable("empleada_form") {
                        EmpleadaFormScreen(catalogoViewModel.empleadaEnEdicion) { empleada ->
                            catalogoViewModel.guardarEmpleada(empleada)
                            navController.popBackStack()
                        }
                    }
                    composable("servicio_form") {
                        ServicioFormScreen(catalogoViewModel.servicioEnEdicion) { servicio ->
                            catalogoViewModel.guardarServicio(servicio)
                            navController.popBackStack()
                        }
                    }
                    composable("formulario") {
                        // Empleadas y servicios vienen de la base de datos
                        val empleadas by catalogoViewModel.empleadasActivas.collectAsState(initial = emptyList())
                        val servicios by catalogoViewModel.serviciosActivos.collectAsState(initial = emptyList())
                        FormularioScreen(
                            citaEnEdicion = viewModel.citaEnEdicion,
                            empleadas = empleadas,
                            servicios = servicios
                        ) { cita ->
                            // El repositorio revisa empalmes antes de guardar
                            viewModel.guardar(
                                cita,
                                onGuardada = { navController.popBackStack() },
                                onEmpalme = { mensaje ->
                                    Toast.makeText(applicationContext, mensaje, Toast.LENGTH_LONG).show()
                                }
                            )
                        }
                    }
                    composable("cierre") {
                        // La cita que se va a cerrar viene de la variable del ViewModel
                        viewModel.citaEnEdicion?.let { cita ->
                            CierreScreen(cita) { citaCerrada ->
                                viewModel.cerrar(citaCerrada)
                                navController.popBackStack()
                            }
                        }
                    }
                    composable("comprobante") {
                        viewModel.citaEnEdicion?.let { cita ->
                            ComprobanteScreen(cita) { navController.popBackStack() }
                        }
                    }
                    composable("comisiones") {
                        // Las comisiones llegan ya calculadas desde el repositorio
                        val comisiones by viewModel.comisiones.collectAsState(initial = emptyList())
                        ComisionesScreen(comisiones) { navController.popBackStack() }
                    }
                    composable("productos") {
                        ProductosScreen(
                            viewModel = productoViewModel,
                            onAgregar = {
                                productoViewModel.productoEnEdicion = null   // producto nuevo
                                navController.navigate("producto_form")
                            },
                            onEditar = { navController.navigate("producto_form") },
                            onEntrada = { navController.navigate("entrada") },
                            onVenta = { navController.navigate("venta") },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                    composable("producto_form") {
                        ProductoFormScreen(productoViewModel.productoEnEdicion) { producto ->
                            if (productoViewModel.productoEnEdicion == null) productoViewModel.guardar(producto)
                            else productoViewModel.actualizar(producto)
                            navController.popBackStack()
                        }
                    }
                    composable("entrada") {
                        // El producto elegido viene de la variable del ViewModel
                        productoViewModel.productoEnEdicion?.let { producto ->
                            MovimientoScreen(producto, esEntrada = true) { cantidad, costo ->
                                productoViewModel.registrarEntrada(producto, cantidad, costo) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                    composable("venta") {
                        productoViewModel.productoEnEdicion?.let { producto ->
                            MovimientoScreen(producto, esEntrada = false) { cantidad, _ ->
                                // El repositorio revisa que alcancen las piezas
                                productoViewModel.registrarVenta(
                                    producto,
                                    cantidad,
                                    onListo = { navController.popBackStack() },
                                    onError = { mensaje ->
                                        Toast.makeText(applicationContext, mensaje, Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}