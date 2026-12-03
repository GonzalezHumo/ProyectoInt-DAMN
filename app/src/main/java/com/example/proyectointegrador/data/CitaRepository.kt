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
    private val bitacoraDao: BitacoraDao   // para guardar los movimientos importantes
) {
    val citas: Flow<List<Cita>> = dao.obtenerTodas()

    // Comisiones por empleada; se recalculan solas cuando cambian las citas o los servicios
    val comisiones: Flow<List<Comision>> =
        combine(dao.obtenerTodas(), servicioDao.obtenerTodos()) { citas, servicios ->
            calcularComisiones(citas, servicios)
        }

    // Guarda una cita nueva o editada, pero antes revisa empalmes.
    // Regresa null si se guardó, o un mensaje si alguna empleada ya está ocupada.
    suspend fun guardar(cita: Cita): String? {
        val empalme = buscarEmpalme(cita)
        if (empalme != null) return empalme
        val conClienta = cita.copy(clientaId = idDeClienta(cita))
        if (cita.id == 0) {
            dao.insertar(conClienta)
            registrar(TipoMovimiento.CITA_CREADA, "${cita.nombreClienta}: ${cita.fecha} ${cita.hora} con ${cita.estilista}")
        } else {
            val anterior = dao.obtenerPorId(cita.id)
            dao.actualizar(conClienta)
            if (anterior != null && (anterior.fecha != cita.fecha || anterior.hora != cita.hora)) {
                registrar(
                    TipoMovimiento.CITA_REPROGRAMADA,
                    "${cita.nombreClienta}: de ${anterior.fecha} ${anterior.hora} a ${cita.fecha} ${cita.hora}"
                )
            } else {
                registrar(TipoMovimiento.CITA_EDITADA, "${cita.nombreClienta}: ${cita.fecha} ${cita.hora}")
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

    suspend fun eliminar(cita: Cita) {
        dao.eliminar(cita)
        registrar(TipoMovimiento.CITA_ELIMINADA, "${cita.nombreClienta}: ${cita.fecha} ${cita.hora}")
    }

    // Para cambiar estatus (no revisa empalmes)
    suspend fun actualizar(cita: Cita) = dao.actualizar(cita)

    suspend fun cambiarEstatus(cita: Cita, estatus: String) {
        dao.actualizar(cita.copy(estatus = estatus))
        registrar(
            TipoMovimiento.CAMBIO_ESTATUS,
            "${cita.nombreClienta} (${cita.fecha} ${cita.hora}): ${cita.estatus} -> $estatus"
        )
    }

    // Cierra la cita y guarda el % de comisión que tiene el servicio en este momento.
    // Así, si después cambia el catálogo, esta cita conserva su comisión.
    suspend fun cerrar(cita: Cita) {
        val servicios = servicioDao.obtenerTodos().first()
        dao.actualizar(cita.copy(porcentajeComision = porcentajeDeCita(cita, servicios)))
        registrar(
            TipoMovimiento.CITA_CERRADA,
            "${cita.nombreClienta}: total $${"%.2f".format(cita.totalACobrar())}"
        )
    }

    private suspend fun registrar(tipo: TipoMovimiento, descripcion: String) =
        bitacoraDao.insertar(Bitacora.de(tipo, descripcion))

    // Regla de negocio: una empleada no puede tener dos citas que se crucen en el tiempo
    private suspend fun buscarEmpalme(cita: Cita): String? {
        val servicios = servicioDao.obtenerTodos().first()
        val inicio = aMinutos(cita.hora)
        val fin = inicio + duracion(cita, servicios)
        val empleadas = cita.estilista.split(", ")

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
        }
        return null
    }

    // Regla de negocio de comisiones:
    // - solo cuentan las citas finalizadas
    // - el precio y la propina se reparten en partes iguales entre las que atendieron
    // - el % sale del catálogo; si la cita tiene varios servicios se usa el promedio
    private fun calcularComisiones(citas: List<Cita>, servicios: List<Servicio>): List<Comision> {
        val ventas = mutableMapOf<String, Double>()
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
            for (nombre in empleadas) {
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
                propinas = propinas[nombre] ?: 0.0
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