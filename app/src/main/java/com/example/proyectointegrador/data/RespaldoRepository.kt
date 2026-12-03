package com.example.proyectointegrador.data

import android.content.Context
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Copia y restauración del archivo de la base de datos (RNF07)
class RespaldoRepository(private val context: Context) {
    private val carpeta = File(context.filesDir, "respaldos").apply { mkdirs() }

    // Respaldos guardados en la app, el más reciente primero
    fun respaldos(): List<File> =
        carpeta.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()

    fun crearRespaldo(): File {
        val db = AppDatabase.getDatabase(context)
        // Pasa lo pendiente del diario (WAL) al archivo principal para que la copia quede completa
        db.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { it.moveToFirst() }
        val nombre = "respaldo_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date()) + ".db"
        val destino = File(carpeta, nombre)
        context.getDatabasePath(AppDatabase.NOMBRE).copyTo(destino, overwrite = true)
        // Solo se guardan los últimos respaldos para no llenar el teléfono
        respaldos().drop(MAXIMO).forEach { it.delete() }
        return destino
    }

    fun exportar(archivo: File, salida: OutputStream) {
        archivo.inputStream().use { it.copyTo(salida) }
    }

    // Reemplaza la base actual con la del archivo. Regresa un mensaje si el archivo no es un respaldo válido.
    fun restaurar(entrada: InputStream): String? {
        val bytes = entrada.use { it.readBytes() }
        // Todo archivo de SQLite empieza con este texto
        if (bytes.size < 16 || String(bytes, 0, 15) != "SQLite format 3") {
            return "El archivo no es un respaldo de la app"
        }
        AppDatabase.cerrar()
        val destino = context.getDatabasePath(AppDatabase.NOMBRE)
        File(destino.path + "-wal").delete()
        File(destino.path + "-shm").delete()
        destino.writeBytes(bytes)
        return null
    }

    companion object {
        private const val MAXIMO = 7
    }
}
