package com.example.proyectointegrador.data

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.OutputStream

// Crea el comprobante en PDF y lo comparte (RF16)
object GeneradorPdf {

    fun folio(cita: Cita) = "F-%06d".format(cita.id)

    // Dibuja el comprobante en una hoja tamaño carta y lo escribe en el destino
    fun escribir(salida: OutputStream, cita: Cita, productos: List<VentaProducto>, estacion: String?) {
        val documento = PdfDocument()
        val pagina = documento.startPage(PdfDocument.PageInfo.Builder(612, 792, 1).create())
        val canvas = pagina.canvas
        val titulo = Paint().apply { textSize = 22f; typeface = Typeface.DEFAULT_BOLD }
        val normal = Paint().apply { textSize = 13f }
        val negritas = Paint().apply { textSize = 14f; typeface = Typeface.DEFAULT_BOLD }
        val x = 50f
        var y = 60f
        fun linea(texto: String, paint: Paint = normal, salto: Float = 20f) {
            canvas.drawText(texto, x, y, paint)
            y += salto
        }

        linea("RAM Beauty", titulo, 28f)
        linea("Comprobante de servicio", normal, 30f)
        linea("Folio: ${folio(cita)}")
        linea("Fecha: ${cita.fecha} - ${cita.hora}")
        linea("Clienta: ${cita.nombreClienta}")
        linea("Servicios: ${cita.servicio}")
        linea("Atendió: ${cita.estilista}")
        if (estacion != null) linea("Estación: $estacion")
        if (cita.nota.isNotBlank()) linea("Nota: ${cita.nota}")
        y += 10f
        linea("Servicio: $${"%.2f".format(cita.precioFinal)}")
        productos.forEach { p ->
            linea("${p.nombre} x${p.cantidad}: $${"%.2f".format(p.total())}")
        }
        if (cita.anticipo) linea("Anticipo del ${cita.fechaAnticipo}: -$${"%.2f".format(cita.descuentoAnticipo())}")
        linea("Propina: $${"%.2f".format(cita.propina)}")
        y += 6f
        linea("Total pagado: $${"%.2f".format(cita.totalACobrar())}", negritas, 36f)
        linea("¡Gracias por tu visita!")

        documento.finishPage(pagina)
        documento.writeTo(salida)
        documento.close()
    }

    // Lo guarda en la caché de la app y abre el menú de Android para compartirlo (WhatsApp, correo, Drive...)
    fun compartir(context: Context, cita: Cita, productos: List<VentaProducto>, estacion: String?) {
        val carpeta = File(context.cacheDir, "comprobantes").apply { mkdirs() }
        val archivo = File(carpeta, "comprobante_${folio(cita)}.pdf")
        archivo.outputStream().use { escribir(it, cita, productos, estacion) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Compartir comprobante"))
    }
}
