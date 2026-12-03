package com.example.proyectointegrador

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.proyectointegrador.data.Bitacora
import com.example.proyectointegrador.data.Cita
import com.example.proyectointegrador.data.RespaldoWorker
import com.example.proyectointegrador.data.Rol
import com.example.proyectointegrador.data.Usuario
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.proyectointegrador.presentation.BitacoraScreen
import com.example.proyectointegrador.presentation.CalendarioScreen
import com.example.proyectointegrador.presentation.CierreScreen
import com.example.proyectointegrador.presentation.ClientaDetalleScreen
import com.example.proyectointegrador.presentation.ClientasScreen
import com.example.proyectointegrador.presentation.ComprobanteScreen
import com.example.proyectointegrador.presentation.FormularioScreen
import com.example.proyectointegrador.presentation.HistorialInventarioScreen
import com.example.proyectointegrador.presentation.InsumosScreen
import com.example.proyectointegrador.presentation.ListaScreen
import com.example.proyectointegrador.presentation.MovimientoScreen
import com.example.proyectointegrador.presentation.ProductoFormScreen
import com.example.proyectointegrador.presentation.LoginScreen
import com.example.proyectointegrador.presentation.Permiso
import com.example.proyectointegrador.presentation.ProductosScreen
import com.example.proyectointegrador.presentation.RespaldoScreen
import com.example.proyectointegrador.presentation.UsuarioFormScreen
import com.example.proyectointegrador.presentation.UsuariosScreen
import com.example.proyectointegrador.presentation.ReportesScreen
import com.example.proyectointegrador.presentation.RentaFormScreen
import com.example.proyectointegrador.presentation.RentasScreen
import com.example.proyectointegrador.presentation.ReprogramarScreen
import com.example.proyectointegrador.presentation.ComisionesScreen
import com.example.proyectointegrador.presentation.CatalogoScreen
import com.example.proyectointegrador.presentation.EmpleadaFormScreen
import com.example.proyectointegrador.presentation.EstacionFormScreen
import com.example.proyectointegrador.presentation.EstacionesScreen
import com.example.proyectointegrador.presentation.ServicioFormScreen
import com.example.proyectointegrador.ui.theme.ProyectoIntegradorTheme
import kotlinx.coroutines.flow.flowOf
import com.example.proyectointegrador.viewmodel.BitacoraViewModel
import com.example.proyectointegrador.viewmodel.CatalogoViewModel
import com.example.proyectointegrador.viewmodel.CitaViewModel
import com.example.proyectointegrador.viewmodel.ClientaViewModel
import com.example.proyectointegrador.viewmodel.ProductoViewModel
import com.example.proyectointegrador.viewmodel.RentaViewModel
import com.example.proyectointegrador.viewmodel.RespaldoViewModel
import com.example.proyectointegrador.viewmodel.SesionViewModel
import com.example.proyectointegrador.viewmodel.ReporteViewModel

class MainActivity : ComponentActivity() {

    private val viewModel by viewModels<CitaViewModel>()
    private val productoViewModel by viewModels<ProductoViewModel>()
    private val catalogoViewModel by viewModels<CatalogoViewModel>()
    private val clientaViewModel by viewModels<ClientaViewModel>()
    private val bitacoraViewModel by viewModels<BitacoraViewModel>()
    private val rentaViewModel by viewModels<RentaViewModel>()
    private val reporteViewModel by viewModels<ReporteViewModel>()
    private val sesionViewModel by viewModels<SesionViewModel>()
    private val respaldoViewModel by viewModels<RespaldoViewModel>()

    // Después de restaurar se abre la app de nuevo para que lea la base restaurada
    private fun reiniciarApp() {
        val intent = packageManager.getLaunchIntentForPackage(packageName) ?: return
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        Runtime.getRuntime().exit(0)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Programa el respaldo diario (si ya estaba programado, no hace nada)
        RespaldoWorker.programar(applicationContext)
        setContent {
            ProyectoIntegradorTheme {
                val usuario = sesionViewModel.usuario
                when {
                    // Mientras se revisa si hay una sesión guardada
                    sesionViewModel.cargando -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    // Sin sesión: solo se puede ver el login (RNF01)
                    usuario == null -> LoginScreen { nombre, contrasena, onError ->
                        sesionViewModel.login(nombre, contrasena, onError)
                    }
                    else -> AppConSesion(usuario)
                }
            }
        }
    }

    // Toda la app; cada pantalla revisa el rol de quien inició sesión (RNF02)
    @Composable
    private fun AppConSesion(usuario: Usuario) {
                val rol = usuario.rolEnum()
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "lista") {
                    composable("lista") {
                        val estaciones by catalogoViewModel.todasLasEstaciones.collectAsState(initial = emptyList())
                        ListaScreen(
                            viewModel = viewModel,
                            estaciones = estaciones,
                            rol = rol,
                            empleada = usuario.empleada,
                            nombreUsuario = usuario.nombre,
                            onUsuarios = { navController.navigate("usuarios") },
                            onRespaldo = { navController.navigate("respaldo") },
                            onCerrarSesion = { sesionViewModel.cerrarSesion() },
                            onAgregar = {
                                viewModel.citaEnEdicion = null   // cita nueva: formulario vacío
                                navController.navigate("formulario")
                            },
                            onEditar = { navController.navigate("formulario") },
                            onCerrar = { navController.navigate("cierre") },
                            onComprobante = { navController.navigate("comprobante") },
                            onComisiones = { navController.navigate("comisiones") },
                            onProductos = { navController.navigate("productos") },
                            onCatalogo = { navController.navigate("catalogo") },
                            onClientas = { navController.navigate("clientas") },
                            onBitacora = { navController.navigate("bitacora") },
                            onCalendario = { navController.navigate("calendario") },
                            onReportes = { navController.navigate("reportes") },
                            onReprogramar = { navController.navigate("reprogramar") }
                        )
                    }
                    composable("reprogramar") {
                        Permiso(rol.operaCaja) {
                        var mensajeError by remember { mutableStateOf<String?>(null) }
                        var guardando by remember { mutableStateOf(false) }
                        viewModel.citaEnEdicion?.let { cita ->
                            ReprogramarScreen(
                                cita = cita,
                                mensajeError = mensajeError,
                                guardando = guardando,
                                onGuardar = { fecha, hora ->
                                    guardando = true
                                    mensajeError = null
                                    viewModel.reprogramar(
                                        cita, fecha, hora,
                                        onListo = { navController.popBackStack() },
                                        onEmpalme = { mensaje ->
                                            mensajeError = mensaje
                                            guardando = false
                                        }
                                    )
                                },
                                onVolver = { navController.popBackStack() }
                            )
                        }
                    }
                    }
                    composable("calendario") {
                        val empleadas by catalogoViewModel.empleadasActivas.collectAsState(initial = emptyList())
                        CalendarioScreen(
                            // La estilista solo ve su propia columna
                            empleadas = if (rol == Rol.ESTILISTA) empleadas.filter { it.nombre == usuario.empleada } else empleadas,
                            agenda = { fecha -> viewModel.agenda(fecha) },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                    composable("respaldo") {
                        Permiso(rol.administra) {
                            RespaldoScreen(
                                viewModel = respaldoViewModel,
                                onReiniciar = { reiniciarApp() },
                                onVolver = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("usuarios") {
                        Permiso(rol.administra) {
                            val usuarios by sesionViewModel.usuarios.collectAsState(initial = emptyList())
                            UsuariosScreen(
                                usuarios = usuarios,
                                onNuevo = {
                                    sesionViewModel.usuarioEnEdicion = null
                                    navController.navigate("usuario_form")
                                },
                                onEditar = { u ->
                                    sesionViewModel.usuarioEnEdicion = u
                                    navController.navigate("usuario_form")
                                },
                                onVolver = { navController.popBackStack() }
                            )
                        }
                    }
                    composable("usuario_form") {
                        Permiso(rol.administra) {
                            val empleadas by catalogoViewModel.empleadasActivas.collectAsState(initial = emptyList())
                            var mensajeError by remember { mutableStateOf<String?>(null) }
                            UsuarioFormScreen(sesionViewModel.usuarioEnEdicion, empleadas, mensajeError) { u, contrasena ->
                                sesionViewModel.guardarUsuario(
                                    u, contrasena,
                                    onListo = { navController.popBackStack() },
                                    onError = { mensajeError = it }
                                )
                            }
                        }
                    }
                    composable("bitacora") {
                        Permiso(rol.administra) {
                        val movimientos by bitacoraViewModel.movimientos.collectAsState(initial = emptyList())
                        BitacoraScreen(movimientos) { navController.popBackStack() }
                    }
                    }
                    composable("clientas") {
                        Permiso(rol.operaCaja) {
                        val clientas by clientaViewModel.clientas.collectAsState(initial = emptyList())
                        ClientasScreen(
                            clientas = clientas,
                            onNueva = {
                                clientaViewModel.clientaSeleccionada = null
                                navController.navigate("clienta_detalle")
                            },
                            onAbrir = { clienta ->
                                clientaViewModel.clientaSeleccionada = clienta
                                navController.navigate("clienta_detalle")
                            },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                    }
                    composable("clienta_detalle") {
                        Permiso(rol.operaCaja) {
                        val clienta = clientaViewModel.clientaSeleccionada
                        // remember evita crear una consulta nueva en cada recomposición
                        val historialFlow = remember(clienta?.id) {
                            if (clienta == null) flowOf(emptyList<Cita>()) else clientaViewModel.historial(clienta.id)
                        }
                        val historial by historialFlow.collectAsState(initial = emptyList())
                        val cambiosFlow = remember(clienta?.id) {
                            if (clienta == null) flowOf(emptyList<Bitacora>()) else clientaViewModel.cambios(clienta.id)
                        }
                        val cambios by cambiosFlow.collectAsState(initial = emptyList())
                        ClientaDetalleScreen(
                            clienta = clienta,
                            historial = historial,
                            cambios = cambios,
                            onGuardar = { datos ->
                                clientaViewModel.guardar(
                                    datos,
                                    onListo = { navController.popBackStack() },
                                    onError = { mensaje ->
                                        Toast.makeText(applicationContext, mensaje, Toast.LENGTH_LONG).show()
                                    }
                                )
                            },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                    }
                    composable("catalogo") {
                        Permiso(rol.administra) {
                        val empleadas by catalogoViewModel.todasLasEmpleadas.collectAsState(initial = emptyList())
                        val servicios by catalogoViewModel.todosLosServicios.collectAsState(initial = emptyList())
                        val estaciones by catalogoViewModel.todasLasEstaciones.collectAsState(initial = emptyList())
                        CatalogoScreen(
                            empleadas = empleadas,
                            servicios = servicios,
                            estaciones = estaciones,
                            onNuevaEstacion = {
                                catalogoViewModel.estacionEnEdicion = null
                                navController.navigate("estacion_form")
                            },
                            onEditarEstacion = { estacion ->
                                catalogoViewModel.estacionEnEdicion = estacion
                                navController.navigate("estacion_form")
                            },
                            onVerOcupacion = { navController.navigate("estaciones") },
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
                    }
                    composable("empleada_form") {
                        Permiso(rol.administra) {
                        EmpleadaFormScreen(catalogoViewModel.empleadaEnEdicion) { empleada ->
                            catalogoViewModel.guardarEmpleada(empleada)
                            navController.popBackStack()
                        }
                    }
                    }
                    composable("estacion_form") {
                        Permiso(rol.administra) {
                        EstacionFormScreen(catalogoViewModel.estacionEnEdicion) { estacion ->
                            catalogoViewModel.guardarEstacion(estacion)
                            navController.popBackStack()
                        }
                    }
                    }
                    composable("estaciones") {
                        Permiso(rol.operaCaja) {
                        EstacionesScreen(
                            consultar = { fecha, hora -> viewModel.ocupacionEstaciones(fecha, hora) },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                    }
                    composable("servicio_form") {
                        Permiso(rol.administra) {
                        ServicioFormScreen(catalogoViewModel.servicioEnEdicion) { servicio ->
                            catalogoViewModel.guardarServicio(servicio)
                            navController.popBackStack()
                        }
                    }
                    }
                    composable("formulario") {
                        Permiso(rol.operaCaja) {
                        // Empleadas y servicios vienen de la base de datos
                        val empleadas by catalogoViewModel.empleadasActivas.collectAsState(initial = emptyList())
                        val servicios by catalogoViewModel.serviciosActivos.collectAsState(initial = emptyList())
                        val clientas by clientaViewModel.clientas.collectAsState(initial = emptyList())
                        val estaciones by catalogoViewModel.estacionesActivas.collectAsState(initial = emptyList())
                        // El aviso de empalme se muestra dentro del formulario
                        var mensajeError by remember { mutableStateOf<String?>(null) }
                        var guardando by remember { mutableStateOf(false) }
                        FormularioScreen(
                            citaEnEdicion = viewModel.citaEnEdicion,
                            empleadas = empleadas,
                            servicios = servicios,
                            clientas = clientas,
                            estaciones = estaciones,
                            mensajeError = mensajeError,
                            guardando = guardando
                        ) { cita ->
                            guardando = true
                            mensajeError = null
                            // El repositorio revisa empalmes antes de guardar
                            viewModel.guardar(
                                cita,
                                onGuardada = { navController.popBackStack() },
                                onEmpalme = { mensaje ->
                                    mensajeError = mensaje
                                    guardando = false
                                }
                            )
                        }
                    }
                    }
                    composable("cierre") {
                        Permiso(rol.operaCaja) {
                        // La cita que se va a cerrar viene de la variable del ViewModel
                        val productos by productoViewModel.productos.collectAsState(initial = emptyList())
                        var mensajeError by remember { mutableStateOf<String?>(null) }
                        viewModel.citaEnEdicion?.let { cita ->
                            CierreScreen(
                                cita = cita,
                                productos = productos.filter { !it.esInsumo() && it.existencias > 0 },
                                mensajeError = mensajeError
                            ) { citaCerrada, vendidos ->
                                viewModel.cerrar(
                                    citaCerrada, vendidos,
                                    onListo = { navController.popBackStack() },
                                    onError = { mensajeError = it }
                                )
                            }
                        }
                    }
                    }
                    composable("comprobante") {
                        val estaciones by catalogoViewModel.todasLasEstaciones.collectAsState(initial = emptyList())
                        viewModel.citaEnEdicion?.let { cita ->
                            val productosFlow = remember(cita.id) { viewModel.productosDeCita(cita.id) }
                            val productos by productosFlow.collectAsState(initial = emptyList())
                            ComprobanteScreen(
                                cita = cita,
                                productos = productos,
                                nombreEstacion = estaciones.firstOrNull { it.id == cita.estacionId }?.nombre
                            ) { navController.popBackStack() }
                        }
                    }
                    composable("comisiones") {
                        // Las comisiones llegan ya calculadas desde el repositorio, según el periodo elegido
                        ComisionesScreen(
                            // La estilista solo ve lo suyo
                            soloDe = if (rol == Rol.ESTILISTA) usuario.empleada else null,
                            comisionesDe = { rango -> viewModel.comisiones(rango) },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                    composable("reportes") {
                        Permiso(rol.administra) {
                        ReportesScreen(
                            reporteDe = { rango -> reporteViewModel.reporte(rango) },
                            comisionesDe = { rango -> viewModel.comisiones(rango) },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                    }
                    composable("productos") {
                        Permiso(rol.operaCaja) {
                        ProductosScreen(
                            viewModel = productoViewModel,
                            onAgregar = {
                                productoViewModel.productoEnEdicion = null   // producto nuevo
                                navController.navigate("producto_form")
                            },
                            onEditar = { navController.navigate("producto_form") },
                            onEntrada = { navController.navigate("entrada") },
                            onVenta = { navController.navigate("venta") },
                            onHistorial = { navController.navigate("historial_inventario") },
                            onInsumos = { navController.navigate("insumos") },
                            onRentar = { navController.navigate("renta_form") },
                            onRentas = { navController.navigate("rentas") },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                    }
                    composable("rentas") {
                        Permiso(rol.operaCaja) {
                        val rentas by rentaViewModel.rentas.collectAsState(initial = emptyList())
                        RentasScreen(
                            rentas = rentas,
                            onDevolver = { renta -> rentaViewModel.devolver(renta) },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                    }
                    composable("renta_form") {
                        Permiso(rol.operaCaja) {
                        val clientas by clientaViewModel.clientas.collectAsState(initial = emptyList())
                        productoViewModel.productoEnEdicion?.let { producto ->
                            RentaFormScreen(producto, clientas) { renta ->
                                rentaViewModel.rentar(
                                    renta,
                                    onListo = { navController.popBackStack() },
                                    onError = { mensaje ->
                                        Toast.makeText(applicationContext, mensaje, Toast.LENGTH_LONG).show()
                                    }
                                )
                            }
                        }
                    }
                    }
                    composable("insumos") {
                        Permiso(rol.operaCaja) {
                        val insumos by productoViewModel.insumosPorConsumo.collectAsState(initial = emptyList())
                        InsumosScreen(
                            insumos = insumos,
                            onAgregar = {
                                productoViewModel.productoEnEdicion = null
                                navController.navigate("producto_form")
                            },
                            onEditar = { insumo ->
                                productoViewModel.productoEnEdicion = insumo
                                navController.navigate("producto_form")
                            },
                            onEntrada = { insumo ->
                                productoViewModel.productoEnEdicion = insumo
                                navController.navigate("entrada")
                            },
                            onUsar = { insumo ->
                                productoViewModel.productoEnEdicion = insumo
                                navController.navigate("venta")
                            },
                            onHistorial = { insumo ->
                                productoViewModel.productoEnEdicion = insumo
                                navController.navigate("historial_inventario")
                            },
                            onVolver = { navController.popBackStack() }
                        )
                    }
                    }
                    composable("historial_inventario") {
                        Permiso(rol.operaCaja) {
                        productoViewModel.productoEnEdicion?.let { producto ->
                            val movimientosFlow = remember(producto.id) { productoViewModel.historial(producto.id) }
                            val movimientos by movimientosFlow.collectAsState(initial = emptyList())
                            HistorialInventarioScreen(producto, movimientos) { navController.popBackStack() }
                        }
                    }
                    }
                    composable("producto_form") {
                        Permiso(rol.operaCaja) {
                        ProductoFormScreen(productoViewModel.productoEnEdicion) { producto ->
                            if (productoViewModel.productoEnEdicion == null) productoViewModel.guardar(producto)
                            else productoViewModel.actualizar(producto)
                            navController.popBackStack()
                        }
                    }
                    }
                    composable("entrada") {
                        Permiso(rol.operaCaja) {
                        // El producto elegido viene de la variable del ViewModel
                        productoViewModel.productoEnEdicion?.let { producto ->
                            MovimientoScreen(producto, esEntrada = true) { cantidad, costo ->
                                productoViewModel.registrarEntrada(producto, cantidad, costo) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                    }
                    composable("venta") {
                        Permiso(rol.operaCaja) {
                        productoViewModel.productoEnEdicion?.let { producto ->
                            MovimientoScreen(producto, esEntrada = false) { cantidad, _ ->
                                // El repositorio revisa que alcancen las piezas
                                val onError = { mensaje: String ->
                                    Toast.makeText(applicationContext, mensaje, Toast.LENGTH_SHORT).show()
                                }
                                // Un insumo no se vende: se registra como uso en servicio
                                if (producto.esInsumo()) {
                                    productoViewModel.registrarUso(
                                        producto, cantidad,
                                        onListo = { navController.popBackStack() },
                                        onError = onError
                                    )
                                } else {
                                    productoViewModel.registrarVenta(
                                        producto, cantidad,
                                        onListo = { navController.popBackStack() },
                                        onError = onError
                                    )
                                }
                            }
                        }
                    }
                    }
                }
    }
}
