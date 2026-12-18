package fr.chavignon.ateliers

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object PdfSharing {
    fun share(context: Context, item: SavedActivity) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(63, 58, 54) }
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        paint.textSize = 25f
        canvas.drawText(item.title.take(42), 297f, 105f, paint)
        paint.textSize = 14f
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        canvas.drawText(item.date, 297f, 135f, paint)

        val isColoring = item.type == "Coloriage"
        if (isColoring) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 3f
            canvas.drawCircle(297f, 390f, 110f, paint)
            canvas.drawCircle(250f, 350f, 35f, paint)
            canvas.drawCircle(345f, 350f, 35f, paint)
            canvas.drawArc(245f, 370f, 350f, 455f, 10f, 160f, false, paint)
            canvas.drawLine(297f, 280f, 297f, 240f, paint)
            canvas.drawCircle(297f, 225f, 18f, paint)
            paint.style = Paint.Style.FILL
            paint.textSize = 16f
            canvas.drawText("À toi de mettre de la couleur !", 297f, 555f, paint)
        } else {
            paint.textSize = 17f
            val lines = item.body.split("\n")
            var y = 230f
            lines.take(24).forEach { line ->
                canvas.drawText(line.take(65), 297f, y, paint)
                y += 28f
            }
            paint.textSize = 13f
            canvas.drawText("Correction : ${item.answer.take(70)}", 297f, 700f, paint)
        }

        paint.textSize = 16f
        paint.typeface = Typeface.create("sans-serif", Typeface.BOLD)
        canvas.drawText("Périscolaire de CHAVIGNON", 297f, 790f, paint)
        document.finishPage(page)

        val directory = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(directory, "activite_${item.id}.pdf")
        file.outputStream().use { document.writeTo(it) }
        document.close()

        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_SUBJECT, item.title)
            putExtra(Intent.EXTRA_TEXT, "Activité du Périscolaire de CHAVIGNON")
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Partager l'activité"))
    }
}
