package com.example.proyectointegrador.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CitaRepository(
    private val dao: CitaDao,
    private val servicioDao: ServicioDao,  // para saber cuánto dura cada servicio
    private val clientaDao: ClientaDao,    // para ligar cada cita con su clienta
    private val bitacoraDao: BitacoraDao,  // para guardar los movimientos importantes
    private val estacionDao: EstacionDao,  // para revisar que la estación esté libre
    private val productoDao: ProductoDao,  // para los productos que se venden al cerrar
    private val ventaProductoDao: VentaProductoDao,
    private val movimientoDao: MovimientoInventarioDao
) {
    val citas: Flow<List<Cita>> = dao.obtenerTodas()

    // Citas que ocupan horario en un día, con su hora de fin; se actualiza sola
    fun agenda(fecha: String): Flow<List<CitaAgenda>> =
        combine(dao.obtenerTodas(), servicioDao.obtenerTodos()) { citas, servicios ->
            citas.filter {
                it.fecha == fecha &&
                        it.estatus != EstatusCita.CANCELADA.texto &&
                        it.estatus != EstatusCita.NO_SE_PRESENTO.texto
            }.map { cita ->
                val inicio = aMinutos(cita.hora)
                val modulos = cita.servicio.split(", ").mapNotNull { nombre ->
                    servicios.firstOrNull { it.nombre == nombre }?.modulo
                }.toSet()
                CitaAgenda(cita, inicio, inicio + duracion(cita, servicios), modulos)
            }
        }

    // Comisiones por empleada; se recalculan solas cuando cambian las citas o los servicios
    // Comisiones de las citas del periodo (o de todas si rango es null) (RF17)
    fun comisiones(rango: Pair<Date, Date>?): Flow<List<Comision>> =
        combine(dao.obtenerTodas(), servicioDao.obtenerTodos(), ventaProductoDao.obtenerTodas()) { citas, servicios, ventas ->
            calcularComisiones(citas.filter { rango == null || Formatos.enRango(it.fecha, rango) }, servicios, ventas)
        }

    // Guarda una cita nueva o editada, pero antes revisa empalmes.
    // Regresa null si se guardó, o un mensaje si alguna empleada ya está ocupada.
    suspend fun guardar(cita: Cita): String? {
        val empalme = buscarEmpalme(cita)
        if (empalme != null) return empalme
        val conClienta = cita.copy(clientaId = idDeClienta(cita))
        if (cita.id == 0) {
            val id = dao.insertar(conClienta).toInt()
            registrar(TipoMovimiento.CITA_CREADA, "${cita.nombreClienta}: ${cita.fecha} ${cita.hora} con ${cita.estilista}", id)
        } else {
            val anterior = dao.obtenerPorId(cita.id)
            dao.actualizar(conClienta)
            if (anterior != null && (anterior.fecha != cita.fecha || anterior.hora != cita.hora)) {
                registrar(
                    TipoMovimiento.CITA_REPROGRAMADA,
                    "${cita.nombreClienta}: de ${anterior.fecha} ${anterior.hora} a ${cita.fecha} ${cita.hora}",
                    cita.id
                )
            } else {
                registrar(TipoMovimiento.CITA_EDITADA, "${cita.nombreClienta}: ${cita.fecha} ${cita.hora}", cita.id)
            }
        }
        return null
    }

    // Busca a la clienta por su celular; si todavía no existe, la registra
    private suspend fun idDeClienta(cita: Cita): Int {
        val celular = cita.celular.trim()
        clientaDao.buscarPorCelular(celular)?.let { return it.id }
        val hoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        return clientaDao.insertar(
            Clienta(nombre = cita.nombreClienta.trim(), celular = celular, fechaAlta = hoy)
        ).toInt()
    }

    // Cambia solo fecha y hora; antes revisa empalmes igual que al guardar.
    // Regresa null si se guardó, o el mensaje del empalme.
    suspend fun reprogramar(cita: Cita, fecha: String, hora: String): String? {
        val nueva = cita.copy(fecha = fecha, hora = hora)
        val empalme = buscarEmpalme(nueva)
        if (empalme != null) return empalme
        dao.actualizar(nueva)
        registrar(
            TipoMovimiento.CITA_REPROGRAMADA,
            "${cita.nombreClienta}: de ${cita.fecha} ${cita.hora} a $fecha $hora",
            cita.id
        )
        return null
    }

    // La cita no se borra: queda cancelada con su motivo y libera el horario
    suspend fun cancelar(cita: Cita, motivo: String) {
        dao.actualizar(cita.copy(estatus = EstatusCita.CANCELADA.texto, motivoCancelacion = motivo))
        registrar(
            TipoMovimiento.CITA_CANCELADA,
            "${cita.nombreClienta} (${cita.fecha} ${cita.hora}): $motivo",
            cita.id
        )
    }

    // Para cambiar estatus (no revisa empalmes)
    suspend fun actualizar(cita: Cita) = dao.actualizar(cita)

    suspend fun cambiarEstatus(cita: Cita, estatus: String) {
        dao.actualizar(cita.copy(estatus = estatus))
        registrar(
            TipoMovimiento.CAMBIO_ESTATUS,
            "${cita.nombreClienta} (${cita.fecha} ${cita.hora}): ${cita.estatus} -> $estatus",
            cita.id
        )
    }

    // Cierra la cita y guarda el % de comisión que tiene el servicio en este momento.
    // Así, si después cambia el catálogo, esta cita conserva su comisión.
    // Si se vendieron productos, se descuentan del inventario y quedan ligados a la cita.
    // Regresa null si se cerró, o un mensaje si no alcanzan las piezas de algún producto.
    suspend fun cerrar(cita: Cita, productos: List<Pair<Producto, Int>>): String? {
        // Primero se revisa todo, para no dejar la venta a medias
        for ((producto, cantidad) in productos) {
            val actual = productoDao.obtenerPorId(producto.id) ?: return "${producto.nombre} ya no existe"
            if (cantidad > actual.existencias) return "Solo hay ${actual.existencias} piezas de ${actual.nombre}"
        }
        val hoy = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        for ((producto, cantidad) in productos) {
            val actual = productoDao.obtenerPorId(producto.id) ?: continue
            productoDao.actualizar(actual.copy(existencias = actual.existencias - cantidad))
            ventaProductoDao.insertar(
                VentaProducto(
                    citaId = cita.id,
                    productoId = actual.id,
                    nombre = actual.nombre,
                    cantidad = cantidad,
                    precioUnitario = actual.precioVenta,
                    porcentajeComision = actual.porcentajeComision
                )
            )
            movimientoDao.insertar(
                MovimientoInventario(
                    productoId = actual.id,
                    tipo = TipoInventario.VENTA.texto,
                    cantidad = cantidad,
                    precioUnitario = actual.precioVenta,
                    fecha = hoy
                )
            )
        }
        val servicios = servicioDao.obtenerTodos().first()
        dao.actualizar(cita.copy(porcentajeComision = porcentajeDeCita(cita, servicios)))
        registrar(
            TipoMovimiento.CITA_CERRADA,
            "${cita.nombreClienta}: total $${"%.2f".format(cita.totalACobrar())}",
            cita.id
        )
        return null
    }

    fun productosDeCita(citaId: Int): Flow<List<VentaProducto>> = ventaProductoDao.deCita(citaId)

    private suspend fun registrar(tipo: TipoMovimiento, descripcion: String, citaId: Int) =
        bitacoraDao.insertar(Bitacora.de(tipo, descripcion, citaId))

    // Regla de negocio: una empleada no puede tener dos citas que se crucen en el tiempo
    private suspend fun buscarEmpalme(cita: Cita): String? {
        val servicios = servicioDao.obtenerTodos().first()
        val inicio = aMinutos(cita.hora)
        val fin = inicio + duracion(cita, servicios)
        val empleadas = cita.estilista.split(", ")

        val estacionId = cita.estacionId
        for (otra in dao.citasDelDia(cita.fecha)) {
            if (otra.id == cita.id) continue   // es la misma cita que se está editando
            val otraInicio = aMinutos(otra.hora)
            val otraFin = otraInicio + duracion(otra, servicios)
            val ocupadas = otra.estilista.split(", ").filter { it in empleadas }
            // Dos horarios se cruzan si uno empieza antes de que el otro termine
            if (ocupadas.isNotEmpty() && inicio < otraFin && otraInicio < fin) {
                return "${ocupadas.joinToString(", ")} ya tiene cita el ${otra.fecha} " +
                        "de ${otra.hora} a ${aHora(otraFin)}"
            }
            // Regla de negocio: una estación tampoco puede tener dos citas cruzadas
            if (estacionId != null && otra.estacionId == estacionId && inicio < otraFin && otraInicio < fin) {
                val nombre = estacionDao.obtenerPorId(estacionId)?.nombre ?: "La estación"
                return "$nombre ya está ocupada el ${otra.fecha} de ${otra.hora} a ${aHora(otraFin)}"
            }
        }
        return null
    }

    // Para cada estación activa, la cita que la ocupa en ese día y hora (o null si está libre)
    suspend fun ocupacionEstaciones(fecha: String, hora: String): List<Pair<Estacion, Cita?>> {
        val servicios = servicioDao.obtenerTodos().first()
        val estaciones = estacionDao.obtenerActivas().first()
        val citas = dao.citasDelDia(fecha)
        val momento = aMinutos(hora)
        return estaciones.map { estacion ->
            estacion to citas.firstOrNull { c ->
                val inicio = aMinutos(c.hora)
                c.estacionId == estacion.id && inicio <= momento && momento < inicio + duracion(c, servicios)
            }
        }
    }

    // Regla de negocio de comisiones:
    // - solo cuentan las citas finalizadas
    // - el precio y la propina se reparten en partes iguales entre las que atendieron
    // - el % sale del catálogo; si la cita tiene varios servicios se usa el promedio
    private fun calcularComisiones(
        citas: List<Cita>,
        servicios: List<Servicio>,
        ventasProducto: List<VentaProducto>
    ): List<Comision> {
        val ventas = mutableMapOf<String, Double>()
        val productos = mutableMapOf<String, Double>()
        val comision = mutableMapOf<String, Double>()
        val propinas = mutableMapOf<String, Double>()
        val atendidas = mutableMapOf<String, Int>()

        for (cita in citas.filter { it.estatus == EstatusCita.FINALIZADA.texto }) {
            val empleadas = cita.estilista.split(", ").filter { it.isNotBlank() }
            if (empleadas.isEmpty()) continue
            // Se usa el % guardado al cerrar; si es una cita vieja sin ese dato, el del catálogo
            val porcentaje = if (cita.porcentajeComision > 0) cita.porcentajeComision
            else porcentajeDeCita(cita, servicios)
            val parte = cita.precioFinal / empleadas.size
            // Los productos vendidos en la cita también dejan comisión, con el % de cada producto
            val vendidos = ventasProducto.filter { it.citaId == cita.id }
            val parteProductos = vendidos.sumOf { it.total() } / empleadas.size
            val comisionProductos = vendidos.sumOf { it.total() * it.porcentajeComision } / empleadas.size
            for (nombre in empleadas) {
                productos[nombre] = (productos[nombre] ?: 0.0) + parteProductos
                comision[nombre] = (comision[nombre] ?: 0.0) + comisionProductos
                ventas[nombre] = (ventas[nombre] ?: 0.0) + parte
                comision[nombre] = (comision[nombre] ?: 0.0) + parte * porcentaje
                propinas[nombre] = (propinas[nombre] ?: 0.0) + cita.propina / empleadas.size
                atendidas[nombre] = (atendidas[nombre] ?: 0) + 1
            }
        }

        return ventas.keys.sorted().map { nombre ->
            Comision(
                nombre = nombre,
                citasAtendidas = atendidas[nombre] ?: 0,
                ventas = ventas[nombre] ?: 0.0,
                comision = comision[nombre] ?: 0.0,
                propinas = propinas[nombre] ?: 0.0,
                ventasProductos = productos[nombre] ?: 0.0
            )
        }
    }

    // Promedio del % de comisión de los servicios de la cita; si no se encuentra ninguno, 30%
    private fun porcentajeDeCita(cita: Cita, servicios: List<Servicio>): Double {
        val porcentajes = cita.servicio.split(", ").mapNotNull { nombre ->
            servicios.firstOrNull { it.nombre == nombre }?.porcentajeComision
        }
        return if (porcentajes.isEmpty()) 0.30 else porcentajes.average()
    }

    // Suma la duración de los servicios de la cita; si no se encuentra uno, cuenta 60 min
    private fun duracion(cita: Cita, servicios: List<Servicio>): Int {
        val total = cita.servicio.split(", ").sumOf { nombre ->
            servicios.firstOrNull { it.nombre == nombre }?.duracionMinutos ?: 60
        }
        return if (total > 0) total else 60
    }

    // "10:30" -> 630 minutos
    private fun aMinutos(hora: String): Int {
        val partes = hora.split(":").mapNotNull { it.trim().toIntOrNull() }
        return if (partes.size == 2) partes[0] * 60 + partes[1] else 0
    }

    // 630 minutos -> "10:30"
    private fun aHora(minutos: Int) = "%02d:%02d".format(minutos / 60, minutos % 60)
}